package se.android.savehub.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage

import kotlinx.coroutines.launch
import org.json.JSONObject
import se.android.savehub.data.SavedItem
import se.android.savehub.viewmodel.SaveViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DetailScreen(navController: NavController, itemId: Long) {
    val viewModel: SaveViewModel = viewModel()
    var item by remember { mutableStateOf<SavedItem?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(itemId) {
        scope.launch {
            item = viewModel.getItemById(itemId)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (item == null) {
            Text("Loading...")
        } else {
            val metadata = item?.metadata?.let { JSONObject(it) }
            Text(
                text = metadata?.getString("title") ?: "Untitled",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Saved on: ${
                    Instant.ofEpochMilli(item?.timestamp ?: 0)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                }",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "URL: ${item?.content}",
                style = MaterialTheme.typography.bodyMedium
            )
            metadata?.getString("description")?.takeIf { it.isNotEmpty() }?.let {
                Text(
                    text = "Description: $it",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            metadata?.getString("imagePath")?.takeIf { it.isNotEmpty() }?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    modifier = Modifier.size(200.dp)
                )
            }
            Button(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }
    }
}