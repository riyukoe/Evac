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

@Composable
fun NewsScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var articles by remember { mutableStateOf<List<RssItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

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

    fun fetchNews() {
        scope.launch {
            try {
                isLoading = true
                val response = RetrofitInstance.api.getFeed()
                val allArticles = response.channel?.items ?: emptyList()
                Log.d("NEWS_DEBUG", "Total Articles: ${allArticles.size}")

                // FILTER DISASTER ARTICLES
                articles = allArticles

                isLoading = false
            } catch (e: Exception) {
                e.printStackTrace()
                isLoading = false
            }
        }
    }

    // Load on first launch
    LaunchedEffect(Unit) {
        fetchNews()
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // 🔄 Refresh Button
        Button(
            onClick = { fetchNews() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text("Refresh News")
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.padding(16.dp)
            )
        }

        LazyColumn {
            items(articles) { article ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable {
                            article.link?.let { url ->
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = article.title ?: "No Title",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = article.pubDate ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}