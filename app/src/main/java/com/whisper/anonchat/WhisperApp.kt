package com.whisper.anonchat

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.whisper.anonchat.ui.screens.*
import com.whisper.anonchat.viewmodel.WhisperViewModel

@Composable
fun WhisperApp(intent: Intent? = null) {
    val navController = rememberNavController()
    val viewModel: WhisperViewModel = viewModel()
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(intent) {
        intent?.let(navController::handleDeepLink)
    }

    val startDestination = if (currentUser != null) "home" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateRegister = {
                    navController.navigate("register")
                },
                onNavigateForgotPassword = {
                    navController.navigate("forgot_password")
                }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate("home") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onNavigateLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable("forgot_password") {
            ForgotPasswordScreen(
                viewModel = viewModel,
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateInbox = { navController.navigate("inbox") },
                onNavigateSend = { username -> navController.navigate("send/$username") },
                onNavigateAdmin = { navController.navigate("admin") },
                onNavigateWebView = { navController.navigate("webview") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable("inbox") {
            InboxScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onMessageClick = { messageId -> navController.navigate("message_detail/$messageId") }
            )
        }
        composable("webview") {
            WebViewScreen(
                initialUrl = "https://whisper-web-woad.vercel.app/",
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "message_detail/{messageId}",
            arguments = listOf(navArgument("messageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val messageId = backStackEntry.arguments?.getString("messageId") ?: ""
            MessageDetailScreen(
                messageId = messageId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "send/{username}",
            arguments = listOf(navArgument("username") { type = NavType.StringType }),
            deepLinks = listOf(
                navDeepLink { uriPattern = "whisper://u/{username}" },
                navDeepLink { uriPattern = "https://whisper-web-woad.vercel.app/u/{username}" }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username") ?: "anisa"
            SendAnonymousMessageScreen(
                username = username,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("admin") {
            AdminScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
