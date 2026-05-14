package screens

import android.util.Log
import com.example.evac.ui.theme.danger
import com.example.evac.ui.theme.bgdanger
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CheckCircle
import com.google.maps.android.compose.MapProperties
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay


// Imports from different files
import algorithms.Node
import algorithms.AStar
import algorithms.Graph
import algorithms.Heuristic
import algorithms.GraphBuilder
import algorithms.HazardDecisionModel
import algorithms.HazardReport
import algorithms.YKSP
import com.example.evac.Sb_VM
import com.example.evac.EvacuationCenter
import navigation.createUserMarker

// Location access permission imports
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Warning
import androidx.core.content.ContextCompat

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.BitmapDescriptorFactory

// finds the index position of the node closest to the user in the route list
fun <T> List<T>.indexOfMinBy(selector: (T) -> Double): Int {
    if (isEmpty()) return -1
    var minIndex = 0
    var minValue = selector(this[0])
    for (i in 1 until size) {
        val value = selector(this[i])
        if (value < minValue) { // calculates distance for each node
            minValue = value
            //  if closer node found, minIndex updated
            minIndex = i
        }
    }
    return minIndex
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(vm: Sb_VM) {

    // STATES
    val context = LocalContext.current
    // Bool for when dialog box appears for no route available to the user
    var showNoRouteDialog by remember { mutableStateOf(false) }
    // Centers the user camera once
    var hasCenteredOnUser by remember { mutableStateOf(false) }
    // Route to be drawn
    var remainingRoute by remember { mutableStateOf<List<Node>>(emptyList()) }
    // Bool for when dialog box appears for user arriving at destination
    var showArrivedDialog by remember { mutableStateOf(false) }
    // Bool for when user has arrived at destination
    var hasArrived by remember { mutableStateOf(false) }

    // PERMISSIONS
    // Track permission state
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasLocationPermission = isGranted }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // USER LOCATION
    //Remembers user's location
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Automatically updates user location
    DisposableEffect(hasLocationPermission) {
        if (!hasLocationPermission) return@DisposableEffect onDispose {}

        val locationRequest = com.google.android.gms.location.LocationRequest
            .Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L) // updates every 2 seconds
            .setMinUpdateDistanceMeters(2f) // only updates if moved 2 meters
            .build()

        val locationCallback = object : com.google.android.gms.location.LocationCallback() {
            override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                result.lastLocation?.let {
                    userLocation = LatLng(it.latitude, it.longitude)
                }
            }
        }

        // fusedLocationClient is Google's location service that combines GPS, Wi-Fi, and cell tower data for the most accurate location
        fusedLocationClient.requestLocationUpdates(
            locationRequest, // passes rules in val locationRequest
            locationCallback, // passes function locationCallback
            android.os.Looper.getMainLooper() // tells which thread to deliver location updates
        )

        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback) //  cleanup
        }
    }


    // Public lat and long of user's location
    val userLat = userLocation?.latitude
    val userLng = userLocation?.longitude

    // COMPASS
    // userBearing using device rotation sensor to show which way user is facing on map
    var userBearing by remember { mutableFloatStateOf(0f) }
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    DisposableEffect(Unit) {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                userBearing = Math.toDegrees(orientation[0].toDouble()).toFloat()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) } // cleanup on exit
    }

    // CAMERA
    // To remember camera position / default map view
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(14.6090, 120.9900), 13f) }

    // Move camera once user location is found
    LaunchedEffect(userLocation) {
        userLocation?.let { location ->
            repeat(5) { attempt ->
                try {
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(location, 15f))
                    vm.loadNearestCenters(location.latitude, location.longitude)
                    return@repeat
                } catch (e: Exception) {
                    Log.e("MapScreen", "Error moving camera to user location", e)
                    delay(500)
                }
            }
        }
    }

    // GRAPH
    // Calls GraphBuilder to build graph from JSON and remembers
    var graph by remember { mutableStateOf<Graph?>(null) }
    // Called in background thread to prevent UI freeze
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            graph = GraphBuilder.buildFromAssets(context, "quezon_city_map_05_11_26_pt2.json")
        }
    }

    // VIEWMODEL
    // Collect centers from ViewModel
    val centers by vm.centers.collectAsState()

    // UI
    // Bottom Sheet State
    val scaffoldState = rememberBottomSheetScaffoldState()
    val coroutineScope = rememberCoroutineScope()

    // Tracks which center the user selected
    var selectedCenter by remember { mutableStateOf<EvacuationCenter?>(null) }

    // Tracks which route the user selected out of the three given by YKSP
    var selectedRoute by remember { mutableStateOf<List<Node>>(emptyList()) }

    // Tracks which sheet is showing "centers" or "routes"
    var sheetContent by remember { mutableStateOf("centers") }

    // Tracks if hazard sheet is showing
    var showHazardSheet by remember { mutableStateOf(false) }

    // Hazard decision model
    val hazardModel = remember { HazardDecisionModel(thresholdP = 15.0) } // Threshold value
    var totalPenalty by remember { mutableStateOf(0.0) }
    var showRerouteDialog by remember { mutableStateOf(false) }
    var avoidNodes by remember { mutableStateOf<Set<Long>>(emptySet()) }

    // Track nearest route node to user for hazard reporting
    val nearestRouteNode = remember(userLocation, selectedRoute) {
        val userLat = userLocation?.latitude ?: return@remember null
        val userLng = userLocation?.longitude ?: return@remember null
        selectedRoute.minByOrNull {
            Heuristic.haversine(it, Node(0L, userLat, userLng))
        }
    }

    // Show loading screen while graph builds
    if (graph == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Route Trimming
    LaunchedEffect(selectedRoute) {
        remainingRoute = selectedRoute
    }

    LaunchedEffect(userLocation, selectedRoute) {
        val userLat = userLocation?.latitude ?: return@LaunchedEffect
        val userLng = userLocation?.longitude ?: return@LaunchedEffect

        if (selectedRoute.isEmpty()) return@LaunchedEffect

        // Find index of nearest node to user on the route
        val nearestIndex = selectedRoute.indexOfMinBy {
            Heuristic.haversine(it, Node(0L, userLat, userLng))
        }

        // Only keep nodes from nearest point onwards
        remainingRoute = if (nearestIndex >= 0) {
            selectedRoute.subList(nearestIndex, selectedRoute.size)
        } else {
            selectedRoute
        }
    }

    //  ROUTE
    // Creates route based on user location, destination, and graph
    val route = remember(graph, userLocation, avoidNodes) {

        val currentGraph = graph

        if (userLat == null || userLng == null || currentGraph == null) return@remember emptyList()

        val startNode = listOf(50.0, 75.0, 100.0, 150.0, 200.0)
            .firstNotNullOfOrNull { radius ->
                currentGraph.nodes.values
                    .filter { Heuristic.haversine(it, Node(0L, userLat, userLng)) < radius }
                    .minByOrNull { Heuristic.haversine(it, Node(0L, userLat, userLng)) }
            }

        val endNode = currentGraph.nodes.values.minByOrNull {
            Heuristic.haversine(it, Node(0L, 14.637823153484838, 121.03742050571512))
        }

        if (startNode != null && endNode != null) {
            AStar().findPath(currentGraph, startNode, endNode, avoidNodes)
        } else {
            emptyList()
        }
    }

    val kRoutes = remember(graph, userLocation, selectedCenter) {

        val currentGraph = graph
        val center = selectedCenter

        if (userLat == null || userLng == null || currentGraph == null || center == null)
            return@remember emptyList()

        val startNode = listOf(50.0, 75.0, 100.0, 150.0, 200.0)
            .firstNotNullOfOrNull { radius ->
                currentGraph.nodes.values
                    .filter { Heuristic.haversine(it, Node(0L, userLat, userLng)) < radius }
                    .minByOrNull { Heuristic.haversine(it, Node(0L, userLat, userLng)) }
            }

        val endNode = currentGraph.nodes.values.minByOrNull {
            Heuristic.haversine(it, Node(0L, center.lat, center.lng))
        }

        if (startNode != null && endNode != null) {
            val result = YKSP().findKShortestPaths(currentGraph, startNode, endNode, k = 3)
            if (result.isEmpty()) {
                showNoRouteDialog = true // show dialog if initial route fails
            }
            result
        } else {
            showNoRouteDialog = true // show dialog if initial route fails
            emptyList()
        }
    }

    // Call loadNearestCenters when user location is available
    LaunchedEffect(userLocation) {
        if (userLat != null && userLng != null) {
            vm.loadNearestCenters(userLat, userLng) //  passes user coords to ViewModel
        }
    }

    // Move camera to user location when it's available
    LaunchedEffect(userLocation) {
        // Makes sure center camera only once
        if(!hasCenteredOnUser) {
            userLocation?.let {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(it, 15f)
                )
                hasCenteredOnUser = true
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // ── ARRIVAL DETECTION ─────────────────────────
    LaunchedEffect(userLocation, selectedRoute) {
        val userLat = userLocation?.latitude ?: return@LaunchedEffect
        val userLng = userLocation?.longitude ?: return@LaunchedEffect

        if (selectedRoute.isEmpty() || hasArrived) return@LaunchedEffect

        val destination = selectedRoute.last()
        val distanceToDestination = Heuristic.haversine(
            destination,
            Node(0L, userLat, userLng)
        )

        // Trigger arrival if within 20 meters of destination
        if (distanceToDestination < 20.0) {
            hasArrived = true
            showArrivedDialog = true
        }
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 50.dp,
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (sheetContent) {

                    // CENTERS LIST
                    "centers" -> {
                        Text(
                            text = "Nearby Evacuation Centers",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (centers.isEmpty()) {
                            Text(
                                text = "Looking for nearby centers...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            centers.take(3).forEach { center ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    onClick = {
                                        selectedCenter = center
                                        selectedRoute = emptyList() // reset route
                                        sheetContent = "routes"
                                        coroutineScope.launch {
                                            scaffoldState.bottomSheetState.expand()
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = center.name,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Text(
                                                text = center.address,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ROUTES LIST
                    "routes" -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                sheetContent = "centers"
                                selectedCenter = null
                                selectedRoute = emptyList()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text(
                                text = selectedCenter?.name ?: "Routes",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val routeColors = listOf("Shortest", "2nd Shortest", "3rd Shortest")
                        val routeColorValues = listOf(
                            androidx.compose.ui.graphics.Color.Red,
                            androidx.compose.ui.graphics.Color.Blue,
                            androidx.compose.ui.graphics.Color.Green
                        )

                        if (kRoutes.isEmpty()) {
                            Text(
                                text = "Calculating routes...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            kRoutes.take(3).forEachIndexed { index, route ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    onClick = {
                                        selectedRoute = route
                                        coroutineScope.launch {
                                            scaffoldState.bottomSheetState.partialExpand()
                                        }
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedRoute == route)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            // Color indicator
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .background(
                                                        routeColorValues[index],
                                                        shape = androidx.compose.foundation.shape.CircleShape
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = routeColors[index],
                                                    style = MaterialTheme.typography.bodyLarge
                                                )
                                                Text(
                                                    text = routeDistanceKm(route),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                        if (selectedRoute == route) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize().padding(bottom = 50.dp),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(minZoomPreference = 13f)
            ) {
                // User marker
                userLocation?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = "You are here",
                        flat = true,
                        rotation = userBearing,
                        icon = createUserMarker()
                    )
                }

                // Evacuation center markers
                centers.take(3).forEach { center ->
                    Marker(
                        state = MarkerState(position = LatLng(center.lat, center.lng)),
                        title = center.name,
                        icon = BitmapDescriptorFactory.defaultMarker(
                            if (center == selectedCenter) BitmapDescriptorFactory.HUE_RED
                            else BitmapDescriptorFactory.HUE_GREEN // selected center turns red
                        )
                    )
                }

                // Draw all 3 routes faintly when no route selected
                if (selectedRoute.isEmpty()) {
                    kRoutes.forEachIndexed { index, route ->
                        val colors = listOf(
                            androidx.compose.ui.graphics.Color.Red,
                            androidx.compose.ui.graphics.Color.Blue,
                            androidx.compose.ui.graphics.Color.Green
                        )
                        if (route.isNotEmpty()) {
                            Polyline(
                                points = route.map { LatLng(it.lat, it.lng) },
                                color = colors[index].copy(alpha = 0.4f), // faint
                                width = 12f
                            )
                        }
                    }
                }

                // Draw selected route boldly
                if (selectedRoute.isNotEmpty()) {
                    Polyline(
                        points = selectedRoute.map { LatLng(it.lat, it.lng) },
                        color = androidx.compose.ui.graphics.Color.DarkGray,
                        width = 20f
                    )
                    // Destination marker on selected center
                    selectedCenter?.let {
                        Marker(
                            state = MarkerState(position = LatLng(it.lat, it.lng)),
                            title = it.name
                        )
                    }
                }
            }
            // Progress bar for Hazard level
            if (totalPenalty > 0 && selectedRoute.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hazardModel.penaltyProgress() > 0.7f)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Hazard Level",
                            style = MaterialTheme.typography.labelSmall
                        )
                        LinearProgressIndicator(
                            progress = { hazardModel.penaltyProgress() },
                            modifier = Modifier
                                .width(150.dp)
                                .padding(vertical = 4.dp),
                            color = if (hazardModel.penaltyProgress() > 0.7f)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${totalPenalty.toInt()} / ${hazardModel.threshold.toInt()}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // Recenter button
            FloatingActionButton(
                onClick = {
                    userLocation?.let {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(it, 17f))
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 100.dp, start = 14.dp)
                    .size(40.dp),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Go to my location",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Hazard button
            if(selectedRoute.isNotEmpty()){
                FloatingActionButton(
                    onClick = { showHazardSheet = true},
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 150.dp, end = 14.dp)
                        .size(50.dp),
                    containerColor = bgdanger
                ) {
                    Icon(
                        imageVector = Icons.Default.ReportProblem,
                        contentDescription = "Report Hazard",
                        tint = danger,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            if (showHazardSheet) {
                HazardReportSheet(
                    onDismiss = { showHazardSheet = false },
                    onHazardSelected = { hazard ->
                        val report = HazardReport(
                            hazardLabel = hazard.label,
                            weightMultiplier = hazard.weightMultiplier,
                            nodeId = nearestRouteNode?.id ?: 0L
                        )

                        val needsReroute = hazardModel.addHazard(report)
                        totalPenalty = hazardModel.totalPenalty

                        if (needsReroute) {
                            showRerouteDialog = true
                        }
                    }
                )
            }

            if (showRerouteDialog) {
                AlertDialog(
                    onDismissRequest = { showRerouteDialog = false },
                    title = { Text("Rerouting Required") },
                    text = {
                        Text(
                            "Too many hazards detected on your current route. " +
                                    "A safer route will be calculated."
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            // Apply hazardous nodes and trigger reroute
                            avoidNodes = hazardModel.getHazardousNodes()

                            // Recalculate route directly using A* avoiding hazardous nodes
                            val currentGraph = graph

                            if (userLat != null && userLng != null && currentGraph != null) {
                                val startNode = listOf(50.0, 75.0, 100.0, 150.0, 200.0)
                                    .firstNotNullOfOrNull { radius ->
                                        currentGraph.nodes.values
                                            .filter {
                                                Heuristic.haversine(it, Node(0L, userLat, userLng)) < radius
                                            }
                                            .minByOrNull {
                                                Heuristic.haversine(it, Node(0L, userLat, userLng))
                                            }
                                    }

                                // Use selected center as destination if available, otherwise use default
                                val destLat = selectedCenter?.lat ?: 14.637823153484838
                                val destLng = selectedCenter?.lng ?: 121.03742050571512

                                val endNode = currentGraph.nodes.values.minByOrNull {
                                    Heuristic.haversine(it, Node(0L, destLat, destLng))
                                }

                                if (startNode != null && endNode != null) {
                                    // Run A* with hazardous nodes excluded
                                    val newRoute = AStar().findPath(currentGraph, startNode, endNode, avoidNodes)
                                    if (newRoute.isNotEmpty()) {
                                        selectedRoute = newRoute // updates the drawn route
                                    } else {
                                        showNoRouteDialog = true // show dialog if reroute fails
                                    }
                                }
                            }

                            hazardModel.reset()
                            totalPenalty = 0.0
                            showRerouteDialog = false
                        }) {
                            Text("Find Safer Route")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = {
                            showRerouteDialog = false
                        }) {
                            Text("Stay on Route")
                        }
                    }
                )
            }

            if (showNoRouteDialog) {
                AlertDialog(
                    onDismissRequest = { showNoRouteDialog = false },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text("No Route Available")
                        }
                    },
                    text = {
                        Text(
                            "A route to your destination could not be found. " +
                                    "This may be due to:\n\n" +
                                    "• Destination is unreachable\n" +
                                    "• Outside the coverage area\n\n")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                // Reset everything and let user try again
                                selectedRoute = emptyList()
                                selectedCenter = null
                                avoidNodes = emptySet()
                                hazardModel.reset()
                                totalPenalty = 0.0
                                sheetContent = "centers"
                                showNoRouteDialog = false
                            }
                        ) {
                            Text("Try Again")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(onClick = { showNoRouteDialog = false }) {
                            Text("Dismiss")
                        }
                    }
                )
            }

            if (showArrivedDialog) {
                AlertDialog(
                    onDismissRequest = { },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("You Have Arrived!")
                        }
                    },
                    text = {
                        Text(
                            "You have reached ${selectedCenter?.name ?: "your destination"}. " +
                                    "Please follow instructions from evacuation personnel."
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                // Reset everything after arrival
                                showArrivedDialog = false
                                hasArrived = false
                                selectedRoute = emptyList()
                                remainingRoute = emptyList()
                                selectedCenter = null
                                avoidNodes = emptySet()
                                hazardModel.reset()
                                totalPenalty = 0.0
                                sheetContent = "centers"
                            }
                        ) {
                            Text("Done")
                        }
                    }
                )
            }

        }
    }
}

fun routeDistanceKm(route: List<Node>): String {
    var total = 0.0
    for (i in 0 until route.size - 1) {
        total += Heuristic.haversine(route[i], route[i + 1])
    }
    return "%.2f km".format(total / 1000)
}