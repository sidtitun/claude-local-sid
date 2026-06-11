package com.interviewace.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.interviewace.app.ui.ChatScreen
import com.interviewace.app.ui.HomeScreen
import com.interviewace.app.ui.SetupScreen
import com.interviewace.app.viewmodel.InterviewViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val viewModel: InterviewViewModel = viewModel()
                    val state by viewModel.state.collectAsState()
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = if (state.hasApiKey) "home" else "setup",
                    ) {
                        composable("setup") {
                            SetupScreen(onSave = { key ->
                                viewModel.saveApiKey(key)
                                navController.navigate("home") { popUpTo("setup") { inclusive = true } }
                            })
                        }
                        composable("home") {
                            HomeScreen(
                                config = state.config,
                                onConfigChange = viewModel::updateConfig,
                                onStart = {
                                    viewModel.startInterview()
                                    navController.navigate("chat")
                                },
                            )
                        }
                        composable("chat") {
                            ChatScreen(
                                state = state,
                                onSend = viewModel::sendAnswer,
                                onFinish = viewModel::finishInterview,
                                onRestart = { navController.popBackStack("home", inclusive = false) },
                            )
                        }
                    }
                }
            }
        }
    }
}
