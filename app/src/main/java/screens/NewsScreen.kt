package screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import data.RetrofitInstance
import data.RssItem
import kotlinx.coroutines.launch
import android.util.Log
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var articles by remember { mutableStateOf<List<RssItem>>(emptyList()) }     // Lists of news to display
    var isLoading by remember { mutableStateOf(false) }     // Show spinner while fetching data

    val disasterKeywords = listOf(
        "flood",
        "typhoon",
        "storm",
        "earthquake",
        "landslide",
        "eruption",
        "alert",
        "evacuation"
    )

    // Function to fetch news
    fun fetchNews() {
        scope.launch {
            try {
                isLoading = true
                val response = RetrofitInstance.api.getFeed()
                val allArticles = response.channel?.items ?: emptyList()
                Log.d("NEWS_DEBUG", "Total Articles: ${allArticles.size}") // for debugging qwq

                // Function to filter disaster articles (all articles for now)
                articles = allArticles
                /* if gusto mag filter parse this to allArticles:

                .filter { item ->
                disasterKeywords.any { keyword ->
                    item.title?.contains(keyword, ignoreCase = true) == true
                }
            }

            */

                isLoading = false
            } catch (e: Exception) {
                e.printStackTrace()
                isLoading = false
            }
        }
    }

    // Load news
    LaunchedEffect(Unit) {
        fetchNews()
    }

    // Scaffold for top bar, announcement section,  and layout of the contents
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("News Feed") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(
                        onClick = { fetchNews() },
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {

            // call announcements section
            AnnouncementsSection()

            Spacer(modifier = Modifier.height(16.dp))

            Divider()

            Spacer(modifier = Modifier.height(16.dp))

            // Heading
            Text(
                text = "Latest Disaster Updates",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(articles) { article ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                    article.link?.let { url ->
                                        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                                        context.startActivity(intent)
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {

                                Text(
                                    text = article.title ?: "",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = article.pubDate ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementsSection() {

    Column {

        Text(
            text = "Announcements",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {

                Text(
                    text = "Advisory Title",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Sample advisory from the admin side. :3 hard-coded nga lang..."
                )
            }
        }
    }
}