package com.whisper.anonchat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whisper.anonchat.ui.theme.DeepViolet
import com.whisper.anonchat.ui.theme.NeonPink
import com.whisper.anonchat.ui.theme.NeonPurple
import com.whisper.anonchat.viewmodel.WhisperViewModel

@Composable
fun LoginScreen(
    viewModel: WhisperViewModel,
    onLoginSuccess: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(DeepViolet, Color(0xFF0F051D))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // App Logo / Title
                Text(
                    text = "💬 Whisper",
                    fontSize = 32.sp,
                    fontWeight = Bold,
                    color = NeonPink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Kirim & Terima Pesan Anonim",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Mode Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    TabButton(
                        text = "Login",
                        selected = !isRegisterMode,
                        modifier = Modifier.weight(1f)
                    ) {
                        isRegisterMode = false
                        errorMessage = null
                    }
                    TabButton(
                        text = "Daftar",
                        selected = isRegisterMode,
                        modifier = Modifier.weight(1f)
                    ) {
                        isRegisterMode = true
                        errorMessage = null
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it; errorMessage = null },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                if (isRegisterMode) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it; errorMessage = null },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (usernameInput.isBlank()) {
                            errorMessage = "Username tidak boleh kosong"
                            return@Button
                        }
                        if (isRegisterMode) {
                            if (emailInput.isBlank()) {
                                errorMessage = "Email tidak boleh kosong"
                                return@Button
                            }
                            viewModel.register(usernameInput.trim(), emailInput.trim())
                            onLoginSuccess()
                        } else {
                            val success = viewModel.login(usernameInput.trim())
                            if (success) {
                                onLoginSuccess()
                            } else {
                                errorMessage = "Username tidak ditemukan. Coba: anisa, najwa, saharani"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPink
                    )
                ) {
                    Text(
                        text = if (isRegisterMode) "Daftar Sekarang" else "Masuk",
                        fontSize = 16.sp,
                        fontWeight = Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quick Demo Accounts
                Text(
                    text = "Akun Demo Cepat (Tap untuk login):",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("anisa", "najwa", "saharani").forEach { demoUser ->
                        OutlinedButton(
                            onClick = {
                                viewModel.login(demoUser)
                                onLoginSuccess()
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(demoUser, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) NeonPink else Color.Transparent
    val textColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = textColor,
                fontWeight = if (selected) Bold else FontWeight.Normal,
                fontSize = 14.sp
            )
        }
    }
}
val Bold = FontWeight.Bold
