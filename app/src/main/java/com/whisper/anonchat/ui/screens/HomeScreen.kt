package com.whisper.anonchat.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whisper.anonchat.ui.theme.DeepViolet
import com.whisper.anonchat.ui.theme.NeonPink
import com.whisper.anonchat.ui.theme.NeonPurple
import com.whisper.anonchat.viewmodel.WhisperViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WhisperViewModel,
    onNavigateInbox: () -> Unit,
    onNavigateSend: (String) -> Unit,
    onNavigateAdmin: () -> Unit,
    onNavigateWebView: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var copiedMessage by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val userMessages = messages.filter { it.receiverId == currentUser?.userId }
    val unreadCount = userMessages.count { !it.isRead }

    val displayName = currentUser?.name?.takeIf { it.isNotBlank() } ?: currentUser?.username ?: "Guest"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Whisper Dashboard", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.background, DeepViolet)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Header Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(NeonPink),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (displayName.take(1)).uppercase(),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = displayName,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "@${currentUser?.username ?: "guest"}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = NeonPink
                        )
                        Text(
                            text = currentUser?.email ?: "",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Profile Link Box
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Tautan Profil Anda:",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = "https://${currentUser?.profileLink ?: "whisper-web-woad.vercel.app/u/user"}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = NeonPink
                                    )
                                }
                                IconButton(onClick = {
                                    val link = "https://${currentUser?.profileLink ?: ""}"
                                    clipboardManager.setText(AnnotatedString(link))
                                    copiedMessage = true
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link", tint = NeonPink)
                                }
                            }
                        }

                        if (copiedMessage) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tautan berhasil disalin!", fontSize = 12.sp, color = Color(0xFF4CD964))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Edit Profile & Share Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEditProfileDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Profil")
                            }

                            Button(
                                onClick = {
                                    val link = "https://${currentUser?.profileLink ?: ""}"
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "Kirim aku pesan anonim di Whisper! $link")
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, null)
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPink)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bagikan")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Cards Row (Inbox & Admin)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Inbox Card
                    Card(
                        onClick = onNavigateInbox,
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            Column(modifier = Modifier.align(Alignment.TopStart)) {
                                Icon(Icons.Default.Inbox, contentDescription = null, tint = NeonPink)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Kotak Masuk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            if (unreadCount > 0) {
                                Badge(
                                    modifier = Modifier.align(Alignment.TopEnd),
                                    containerColor = NeonPink
                                ) {
                                    Text("$unreadCount baru", color = Color.White)
                                }
                            }
                        }
                    }

                    // Admin Panel Card
                    Card(
                        onClick = onNavigateAdmin,
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = NeonPurple)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Panel Admin", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Test Public Profile Link Button (Simulate NGL visitor view)
                Button(
                    onClick = {
                        currentUser?.username?.let { onNavigateSend(it) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Halaman Kirim Pesan (NGL Mode)")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onNavigateWebView,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = NeonPink)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Web View")
                }
            }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        EditProfileDialog(
            currentName = currentUser?.name?.takeIf { it.isNotBlank() } ?: currentUser?.username ?: "",
            currentUsername = currentUser?.username ?: "",
            onDismiss = { showEditProfileDialog = false },
            onSave = { newName, newUsername ->
                viewModel.updateUserProfile(newName, newUsername) { success, errorMsg ->
                    if (success) {
                        Toast.makeText(context, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        showEditProfileDialog = false
                    } else {
                        Toast.makeText(context, errorMsg ?: "Gagal memperbarui profil.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
fun EditProfileDialog(
    currentName: String,
    currentUsername: String,
    onDismiss: () -> Unit,
    onSave: (newName: String, newUsername: String) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    var usernameInput by remember { mutableStateOf(currentUsername) }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Edit Profil Whisper",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Perbarui Nama Lengkap dan Username Anda:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        dialogError = null
                    },
                    label = { Text("Nama Lengkap") },
                    leadingIcon = {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = NeonPink)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isSaving
                )

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = {
                        usernameInput = it
                        dialogError = null
                    },
                    label = { Text("Username") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = NeonPink)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isSaving
                )

                if (dialogError != null) {
                    Text(
                        text = dialogError!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = nameInput.trim()
                    val cleanUsername = usernameInput.trim().lowercase()

                    if (cleanName.isBlank()) {
                        dialogError = "Nama lengkap tidak boleh kosong"
                        return@Button
                    }
                    if (cleanUsername.isBlank()) {
                        dialogError = "Username tidak boleh kosong"
                        return@Button
                    }
                    if (cleanUsername.contains(" ")) {
                        dialogError = "Username tidak boleh mengandung spasi"
                        return@Button
                    }

                    isSaving = true
                    onSave(cleanName, cleanUsername)
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
        }
    )
}
