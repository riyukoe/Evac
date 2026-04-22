package screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import com.google.maps.android.compose.MapProperties
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import algorithms.Node
import algorithms.AStar
import algorithms.Heuristic
import algorithms.GraphBuilder

// Location access permission imports
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen() {

    val context = LocalContext.current

    // Track permission state
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
    }

    //Remembers user's location
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // To remember camera position / default map view
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(14.6090, 120.9900),
            13f)
    }

    // Calls GraphBuilder to build graph from JSON and remembers
    val graph = remember {
        val g = GraphBuilder.buildFromAssets(context, "quezon_city_map.json")
        g
    }

    // Get user location once permission is granted
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->
                location?.let {
                    userLocation = LatLng(it.latitude, it.longitude)
                }
            }
        }
    }

    // Move camera to user location when it's available
    LaunchedEffect(userLocation) {
        userLocation?.let {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(it, 15f)
            )
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Bottom Sheet State
    val scaffoldState = rememberBottomSheetScaffoldState()
    val coroutineScope = rememberCoroutineScope()

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 50.dp, // Height when collapsed

        // BOTTOM SHEET CONTENT GOES HERE
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                Text(
                    text = "All map content goes here :3",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Where would you like to go?", style = MaterialTheme.typography.bodySmall)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            scaffoldState.bottomSheetState.expand()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sample Button")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            scaffoldState.bottomSheetState.partialExpand()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sample Button 2")
                }
            }
        }
    ) {

        val route = remember(graph, userLocation) {

            val userLat = userLocation?.latitude
            val userLng = userLocation?.longitude

            Log.d("ROUTE_DEBUG", "User location: $userLat, $userLng") // check user location

            if (userLat == null || userLng == null) return@remember emptyList()

            val startNode = listOf(50.0, 75.0, 100.0, 150.0, 200.0)
                .firstNotNullOfOrNull { radius ->
                    graph.nodes.values.filter { node ->
                // Only consider nodes within ~100 meters
                Heuristic.haversine(node, Node(0L, userLat, userLng)) < radius
            }.minByOrNull {
                Heuristic.haversine(it, Node(0L, userLat, userLng))
            }}

            val endNode = graph.nodes.values.minByOrNull {
                Heuristic.haversine(it, Node(0L, 14.637823153484838, 121.03742050571512))
            }

            Log.d("ROUTE_DEBUG", "Start node: $startNode") // check start node
            Log.d("ROUTE_DEBUG", "End node: $endNode")     // check end node

            if (startNode != null && endNode != null) {
                val result = AStar().findPath(graph, startNode, endNode)
                Log.d("ROUTE_DEBUG", "Route size: ${result.size}") // check if path found
                result
            } else {
                Log.d("ROUTE_DEBUG", "Start or end node is null")
                emptyList()
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
        // Google Map
            GoogleMap(
                modifier = Modifier.fillMaxSize().padding(bottom = 50.dp) ,
                cameraPositionState = cameraPositionState,
                properties = MapProperties(minZoomPreference = 13f)
            ) {

                // User location marker
                userLocation?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = "You are here"
                    )
                }

                //Outputs temporary route
                if (route.isNotEmpty()) {

                    Marker(
                        state = MarkerState(position = LatLng(route.last().lat, route.last().lng)),
                        title = "Destination"
                    )

                    Polyline(
                        points = route.map { LatLng(it.lat, it.lng) },
                        color = androidx.compose.ui.graphics.Color.DarkGray,
                        width = 20f
                    )
                }
            }

            // Recenter button overlaid on the map
            FloatingActionButton(
                onClick = {
                    userLocation?.let {
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(it, 17f)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd) // bottom right corner
                    .padding(bottom = 150.dp, end = 14.dp) // bottom to adjust height; end to adjust to the right
                    .size(40.dp), // sits above bottom sheet
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Go to my location",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}