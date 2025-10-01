package se.android.savehub.ui.screens


import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.json.JSONObject
import se.android.savehub.data.SavedItem
import se.android.savehub.ui.theme.DarkBackground
import se.android.savehub.ui.theme.DarkSurfaceVariant
import se.android.savehub.ui.theme.LightBackground
import se.android.savehub.ui.theme.LightSurfaceVariant
import se.android.savehub.ui.theme.SaveHubTheme
import se.android.savehub.viewmodel.SaveState
import se.android.savehub.viewmodel.SaveViewModel
import se.android.savehub.viewmodel.ThemeViewModel
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import se.android.savehub.R
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavController) {
    val themeViewModel: ThemeViewModel = viewModel()
    val viewModel: SaveViewModel = viewModel()
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("savehub_prefs", Context.MODE_PRIVATE)
    val userId by remember { mutableStateOf(sharedPrefs.getLong("userId", 1L)) }
    val items by produceState<List<SavedItem>>(initialValue = emptyList(), key1 = searchQuery, key2 = userId) {
        Log.d("MainScreen", "Fetching items for userId: $userId")
        val flow = if (searchQuery.isEmpty()) viewModel.getSavedItems(userId) else viewModel.searchItems(userId, searchQuery)
        flow.collectLatest {
            Log.d("MainScreen", "Items loaded: ${it.size}, items: $it")
            value = it
        }
    }
    val saveState by viewModel.saveState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Debug: Check all items in database
    LaunchedEffect(true) { // Csak egyszer fusson
        scope.launch {
            val allItems = viewModel.repository.getAllItems()
            Log.d("MainScreen", "All items in DB: $allItems")
        }
    }

    SaveHubTheme(darkTheme = themeViewModel.isDarkTheme.value) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("SaveHub") },
                    actions = {
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Text("+", color = MaterialTheme.colorScheme.onPrimary)
                }
            },
            containerColor = if (themeViewModel.isDarkTheme.value) DarkBackground else LightBackground
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(if (themeViewModel.isDarkTheme.value) DarkBackground else LightBackground)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search", color = MaterialTheme.colorScheme.onSurface) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .background(if (themeViewModel.isDarkTheme.value) DarkSurfaceVariant else LightSurfaceVariant, RoundedCornerShape(8.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
                if (saveState is SaveState.Error) {
                    Text(
                        text = (saveState as SaveState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Text(
                    text = "Debug: items count = ${items.size}, userId = $userId",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
                if (items.isEmpty()) {
                    Text(
                        text = "No items saved",
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    LazyColumn {
                        items(items) { item ->
                            val metadata = item.metadata?.let { JSONObject(it) }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (themeViewModel.isDarkTheme.value) DarkSurfaceVariant else LightSurfaceVariant
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                onClick = { navController.navigate("detail/${item.id}") }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth()
                                ) {
                                    metadata?.getString("imagePath")?.takeIf { it.isNotEmpty() }?.let {
                                        AsyncImage(
                                            model = File(it).toUri(),
                                            contentDescription = null,
                                            modifier = Modifier.size(50.dp)
                                        )
                                    } ?: Image(
                                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                        contentDescription = null,
                                        modifier = Modifier.size(50.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = metadata?.getString("title") ?: "Untitled",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = Instant.ofEpochMilli(item.timestamp)
                                                .atZone(ZoneId.systemDefault())
                                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                                            style = MaterialTheme.typography.bodySmall,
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
    }

    if (showAddDialog) {
        AddContentDialog(onDismiss = { showAddDialog = false }, onSave = { url ->
            viewModel.saveWebItem(userId, url)
            showAddDialog = false
        })
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    SaveHubTheme {
        MainScreen(rememberNavController())
    }
}

/*import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.collectLatest
import org.json.JSONObject
import se.android.savehub.data.SavedItem
import se.android.savehub.viewmodel.SaveViewModel

@Composable
fun MainScreen(navController: NavController) {
    val viewModel: SaveViewModel = viewModel()
    var searchQuery by remember { mutableStateOf("") }
    val items by produceState<List<SavedItem>>(initialValue = emptyList(), key1 = searchQuery) {
        // Assume userId = 1; in real, get from session
        val flow = if (searchQuery.isEmpty()) viewModel.getSavedItems(1) else viewModel.searchItems(1, searchQuery)
        flow.collectLatest { value = it }
    }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TextField(value = searchQuery, onValueChange = { searchQuery = it }, label = { Text("Search") })
            if (items.isEmpty()) {
                Text("No items saved")
            } else {
                LazyColumn {
                    items(items) { item ->
                        val metadata = item.metadata?.let { JSONObject(it) }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { navController.navigate("detail/${item.id}") }
                        ) {
                            Row {
                                metadata?.getString("imagePath")?.let {
                                    AsyncImage(model = it, contentDescription = null, modifier = Modifier.size(50.dp))
                                }
                                Column {
                                    Text(metadata?.getString("title") ?: "Untitled")
                                    Text(item.timestamp.toString())
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContentDialog(onDismiss = { showAddDialog = false }, onSave = { url ->
            viewModel.saveWebItem(1, url) // userId = 1
            showAddDialog = false
        })
    }
}*/