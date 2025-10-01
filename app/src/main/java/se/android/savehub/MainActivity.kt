package se.android.savehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import se.android.savehub.ui.screens.DetailScreen
import se.android.savehub.ui.screens.LoginScreen
import se.android.savehub.ui.screens.MainScreen
import se.android.savehub.ui.screens.RegisterScreen
import se.android.savehub.ui.screens.SettingsScreen
import se.android.savehub.ui.theme.SaveHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SaveHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(navController = navController)
                        }
                        composable("register") {
                            RegisterScreen(navController = navController)
                        }
                        composable("main") {
                            MainScreen(navController = navController)
                        }
                        composable("detail/{itemId}") { backStackEntry ->
                            val itemId =
                                backStackEntry.arguments?.getString("itemId")?.toLong() ?: 0L
                            DetailScreen(navController = navController, itemId = itemId)
                        }
                        composable("settings") {
                            SettingsScreen(navController = navController)
                        }
                    }
                }
                /*SaveHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(navController = navController)
                        }
                        composable("register") {
                            RegisterScreen(navController = navController)
                        }
                        composable("main") {
                            MainScreen(navController = navController)
                        }
                        composable("detail/{itemId}") { backStackEntry ->
                            val itemId = backStackEntry.arguments?.getString("itemId")?.toLong() ?: 0L
                            DetailScreen(itemId = itemId, navController = navController)
                        }
                    }
                }
            }*/
            }
        }
    }
}

