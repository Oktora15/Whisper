package com.whisper.anonchat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whisper.anonchat.ui.theme.DeepViolet
import com.whisper.anonchat.ui.theme.NeonPink
import com.whisper.anonchat.ui.theme.NeonPurple
import com.whisper.anonchat.viewmodel.WhisperViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendAnonymousMessageScreen(
    username: String,
    viewModel: WhisperViewModel,
    onBack: () -> Unit
) {
    val recipient = viewModel.getUserByUsername(username)
    val currentUser by viewModel.currentUser.collectAsState()

    var messageText by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(true) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(NeonPink, NeonPurple, DeepViolet)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(padding)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Recipient Avatar & Title
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(NeonPink),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (recipient?.username?.take(1) ?: "W").uppercase(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Kirim pesan ke @${recipient?.username ?: username}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Kirim pertanyaan atau pesan rahasia...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Message Input Box (NGL Style Text Area)
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Katakan sesuatu yang jujur... 🤫") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mode Selector (Anonymous vs Identified)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isAnonymous) "🤫 Mode Anonim" else "👤 Dengan Identitas",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isAnonymous) NeonPink else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAnonymous) "Penerima tidak tahu siapa kamu" else "Nama akunmu akan ditampilkan",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Switch(
                            checked = !isAnonymous,
                            onCheckedChange = { checked ->
                                isAnonymous = !checked
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonPink)
                        )
                    }

                    if (!isAnonymous && currentUser == null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ Anda harus login terlebih dahulu untuk mengirim dengan identitas.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Send Button
                    Button(
                        onClick = {
                            if (messageText.isNotBlank() && recipient != null) {
                                if (!isAnonymous && currentUser == null) return@Button
                                viewModel.sendMessage(
                                    receiverId = recipient.userId,
                                    content = messageText.trim(),
                                    isAnonymous = isAnonymous
                                )
                                showSuccessDialog = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                        enabled = messageText.isNotBlank() && (isAnonymous || currentUser != null)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kirim Pesan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                messageText = ""
            },
            title = { Text("Pesan Terkirim! 🎉") },
            text = { Text("Pesan rahasiamu berhasil dikirim ke @${recipient?.username}. Mereka tidak akan tahu siapa pengirimnya (jika anonim).") },
            confirmButton = {
                Button(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("Selesai")
                }
            }
        )
    }
}
