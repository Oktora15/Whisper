package com.whisper.anonchat.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.whisper.anonchat.ui.screens.*
import com.whisper.anonchat.ui.theme.WhisperTheme
import com.whisper.anonchat.viewmodel.WhisperViewModel

@Preview(name = "Login Screen Preview", showBackground = true, backgroundColor = 0xFF0F051D)
@Composable
fun LoginScreenPreview() {
    WhisperTheme {
        LoginScreen(
            viewModel = WhisperViewModel(),
            onLoginSuccess = {},
            onNavigateRegister = {},
            onNavigateForgotPassword = {}
        )
    }
}

@Preview(name = "Register Screen Preview", showBackground = true, backgroundColor = 0xFF0F051D)
@Composable
fun RegisterScreenPreview() {
    WhisperTheme {
        RegisterScreen(
            viewModel = WhisperViewModel(),
            onRegisterSuccess = {},
            onNavigateLogin = {}
        )
    }
}

@Preview(name = "Forgot Password Screen Preview", showBackground = true, backgroundColor = 0xFF0F051D)
@Composable
fun ForgotPasswordScreenPreview() {
    WhisperTheme {
        ForgotPasswordScreen(
            viewModel = WhisperViewModel(),
            onBackToLogin = {}
        )
    }
}

@Preview(name = "Home Screen Preview", showBackground = true, backgroundColor = 0xFF0F051D)
@Composable
fun HomeScreenPreview() {
    WhisperTheme {
        HomeScreen(
            viewModel = WhisperViewModel(),
            onNavigateInbox = {},
            onNavigateSend = {},
            onNavigateAdmin = {},
            onNavigateWebView = {},
            onLogout = {}
        )
    }
}

@Preview(name = "Send Anonymous Message Preview", showBackground = true, backgroundColor = 0xFFFF2D55)
@Composable
fun SendAnonymousMessagePreview() {
    WhisperTheme {
        SendAnonymousMessageScreen(
            username = "anisa",
            viewModel = WhisperViewModel(),
            onBack = {}
        )
    }
}
