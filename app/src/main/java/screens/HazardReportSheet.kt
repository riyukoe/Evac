package screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

data class HazardCategory(
    val label: String,
    val icon: ImageVector,
    val weightMultiplier: Double // affects routing weight
)

val hazardCategories = listOf(
    HazardCategory("Flood\n(Above the Ankle)",    Icons.Default.Water,          2.0),
    HazardCategory("Flood\n(Above the Knee)",     Icons.Default.Water,          7.0),
    HazardCategory("Flood\n(Above the Waist)",    Icons.Default.Water,          15.0),
    HazardCategory("Road\nBlocked",     Icons.Default.Block,          999.0),
    HazardCategory("Fire\nNearby",      Icons.Default.LocalFireDepartment, 8.0),
    HazardCategory("Heavy\nCrowd",      Icons.Default.Groups,         3.0),
    HazardCategory("Unsafe\nArea",      Icons.Default.GppBad,         6.0)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazardReportSheet(
    onDismiss: () -> Unit,
    onHazardSelected: (HazardCategory) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "What do you see?",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hazard Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(hazardCategories) { hazard ->
                    HazardItem(
                        hazard = hazard,
                        onClick = {
                            onHazardSelected(hazard)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HazardItem(
    hazard: HazardCategory,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circle background for icon
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = hazard.icon,
                    contentDescription = hazard.label,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = hazard.label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}