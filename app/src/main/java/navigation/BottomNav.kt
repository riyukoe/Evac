package navigation

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*


sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {

    object Map : BottomNavItem(
        "map",
        Icons.Default.LocationOn,
        "Map"
    )

    object Emergency : BottomNavItem(
        "emergency",
        Icons.Default.Warning,
        "Emergency"
    )

    object News : BottomNavItem(
        "news",
        Icons.Default.Article,
        "News"
    )

    object Account : BottomNavItem(
        "account",
        Icons.Default.Person,
        "Account"
    )
}
