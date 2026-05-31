package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.utils.TtsCoordinator
import com.example.ui.viewmodel.MymchtViewModel

class MainActivity : ComponentActivity() {

    private lateinit var ttsCoordinator: TtsCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Native Speech Synthesis Engine
        ttsCoordinator = TtsCoordinator(this) {}

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val viewModel: MymchtViewModel = viewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(
                                viewModel = viewModel,
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                },
                                onNavigateToDashboard = {
                                    navController.navigate("dashboard") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("login") {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            HomeDashboardScreen(
                                viewModel = viewModel,
                                onNavigateToComposer = { navController.navigate("composer") },
                                onNavigateToVoice = { navController.navigate("voice") },
                                onNavigateToDaily = { navController.navigate("daily") },
                                onNavigateToFavorites = { navController.navigate("favorites") },
                                onNavigateToProfile = { navController.navigate("profile") },
                                onNavigateToSubscription = { navController.navigate("subscription") },
                                onNavigateToResult = { navController.navigate("result") }
                            )
                        }
                        composable("composer") {
                            MessageComposerScreen(
                                viewModel = viewModel,
                                onNavigateToResult = { navController.navigate("result") },
                                onNavigateToMood = { navController.navigate("mood") },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("mood") {
                            MoodSelectionScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("result") {
                            AiResultScreen(
                                viewModel = viewModel,
                                tts = ttsCoordinator,
                                onNavigateToVoice = { navController.navigate("voice") },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("voice") {
                            VoiceGeneratorScreen(
                                viewModel = viewModel,
                                tts = ttsCoordinator,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("daily") {
                            DailyContentScreen(
                                viewModel = viewModel,
                                onNavigateToResult = { navController.navigate("result") },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("favorites") {
                            FavoritesScreen(
                                viewModel = viewModel,
                                tts = ttsCoordinator,
                                onNavigateToResult = { navController.navigate("result") },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                viewModel = viewModel,
                                onNavigateToSubscription = { navController.navigate("subscription") },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("subscription") {
                            SubscriptionScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Cut speaking immediately when user leaves application
        ttsCoordinator.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsCoordinator.shutdown()
    }
}
