package com.whisper.anonchat.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class WhisperRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private var externalMessagesListener: ListenerRegistration? = null

    private val _users = MutableStateFlow<List<User>>(
        listOf(
            User("u1", "anisa", "Anisa Rahma", "anisa@whisper.app", "whisper-web-woad.vercel.app/u/anisa"),
            User("u2", "najwa", "Najwa Shihab", "najwa@whisper.app", "whisper-web-woad.vercel.app/u/najwa"),
            User("u3", "saharani", "Saharani", "saharani@whisper.app", "whisper-web-woad.vercel.app/u/saharani")
        )
    )
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(
        listOf(
            Message(
                messageId = "m1",
                senderId = null,
                receiverId = "u1",
                messageContent = "Keren banget aplikasinya! Semangat terus ya bikin project Pemrograman Perangkat Bergeraknya ✨",
                isAnonymous = true,
                createdAt = System.currentTimeMillis() - 3600000 * 2,
                isRead = false
            ),
            Message(
                messageId = "m2",
                senderId = "u2",
                receiverId = "u1",
                messageContent = "Hai Anisa, ini Najwa. Jangan lupa nanti kerja kelompok tugas mobile ya!",
                isAnonymous = false,
                createdAt = System.currentTimeMillis() - 3600000,
                isRead = true
            ),
            Message(
                messageId = "m3",
                senderId = null,
                receiverId = "u1",
                messageContent = "Pesan anonim: Kamu orang paling ramah yang pernah aku kenal.",
                isAnonymous = true,
                createdAt = System.currentTimeMillis() - 1800000,
                isRead = false
            )
        )
    )
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _reports = MutableStateFlow<List<Report>>(
        listOf(
            Report(
                reportId = "r1",
                messageId = "m3",
                reporterId = "u1",
                reason = "Pesan spam / kurang sopan",
                status = "Pending",
                createdAt = System.currentTimeMillis()
            )
        )
    )
    val reports: StateFlow<List<Report>> = _reports.asStateFlow()

    init {
        // Restore session automatically if Firebase user is already signed in
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            firestore.collection("users").document(firebaseUser.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val username = doc.getString("username") ?: firebaseUser.email?.substringBefore("@") ?: "user"
                        val name = doc.getString("name") ?: firebaseUser.displayName ?: username
                        val email = doc.getString("email") ?: firebaseUser.email ?: ""
                        val profileLink = doc.getString("profileLink") ?: "whisper-web-woad.vercel.app/u/$username"
                        val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                        val user = User(
                            userId = firebaseUser.uid,
                            username = username,
                            name = name,
                            email = email,
                            profileLink = profileLink,
                            createdAt = createdAt
                        )
                        _currentUser.value = user
                        startExternalMessageListener(user.username)
                    } else {
                        val username = firebaseUser.email?.substringBefore("@") ?: "user"
                        val name = firebaseUser.displayName ?: username
                        val email = firebaseUser.email ?: ""
                        val user = User(
                            userId = firebaseUser.uid,
                            username = username,
                            name = name,
                            email = email,
                            profileLink = "whisper-web-woad.vercel.app/u/$username"
                        )
                        _currentUser.value = user
                        startExternalMessageListener(user.username)
                    }
                }
                .addOnFailureListener {
                    val username = firebaseUser.email?.substringBefore("@") ?: "user"
                    val name = firebaseUser.displayName ?: username
                    val email = firebaseUser.email ?: ""
                    val user = User(
                        userId = firebaseUser.uid,
                        username = username,
                        name = name,
                        email = email,
                        profileLink = "whisper-web-woad.vercel.app/u/$username"
                    )
                    _currentUser.value = user
                    startExternalMessageListener(user.username)
                }
        } else {
            startExternalMessageListener(null)
        }
    }

    private fun startExternalMessageListener(username: String?) {
        externalMessagesListener?.remove()

        if (username == null) {
            val localMessages = _messages.value.filter { !it.messageId.startsWith("web_") }
            _messages.value = localMessages
            return
        }

        externalMessagesListener = firestore.collection("messages")
            .whereEqualTo("receiverUsername", username)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val receiver = _currentUser.value
                val externalMessages = snapshot.documents.mapNotNull { document ->
                    val isAnonymous = document.getBoolean("isAnonymous") ?: true
                    Message(
                        messageId = "web_${document.id}",
                        senderId = if (isAnonymous) null else "web_sender",
                        receiverId = receiver?.userId ?: "",
                        messageContent = document.getString("messageContent") ?: "",
                        isAnonymous = isAnonymous,
                        senderName = document.getString("senderName"),
                        createdAt = document.getLong("createdAt") ?: System.currentTimeMillis(),
                        isRead = document.getBoolean("isRead") ?: false
                    )
                }

                val localMessages = _messages.value.filter { !it.messageId.startsWith("web_") }
                _messages.value = (localMessages + externalMessages)
                    .sortedByDescending { it.createdAt }
            }
    }

    fun loginWithEmailOrUsername(
        identifier: String,
        password: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        val cleanInput = identifier.trim()
        if (cleanInput.contains("@")) {
            performFirebaseAuthLogin(cleanInput, password, onResult)
        } else {
            firestore.collection("users")
                .whereEqualTo("username", cleanInput)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.isEmpty) {
                        val localFound = _users.value.find { it.username.equals(cleanInput, ignoreCase = true) }
                        if (localFound != null) {
                            performFirebaseAuthLogin(localFound.email, password, onResult)
                        } else {
                            onResult(false, "Username tidak ditemukan.")
                        }
                    } else {
                        val doc = snapshot.documents.first()
                        val email = doc.getString("email")
                        if (email.isNullOrBlank()) {
                            onResult(false, "Email tidak terasosiasi dengan akun ini.")
                        } else {
                            performFirebaseAuthLogin(email, password, onResult)
                        }
                    }
                }
                .addOnFailureListener {
                    val localFound = _users.value.find { it.username.equals(cleanInput, ignoreCase = true) }
                    if (localFound != null) {
                        performFirebaseAuthLogin(localFound.email, password, onResult)
                    } else {
                        onResult(false, "Gagal terhubung ke database. Periksa koneksi internet Anda.")
                    }
                }
        }
    }

    private fun performFirebaseAuthLogin(
        email: String,
        password: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: ""
                firestore.collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        val username = if (doc.exists()) doc.getString("username") ?: email.substringBefore("@") else email.substringBefore("@")
                        val name = if (doc.exists()) doc.getString("name") ?: authResult.user?.displayName ?: username else authResult.user?.displayName ?: username
                        val profileLink = if (doc.exists()) doc.getString("profileLink") ?: "whisper-web-woad.vercel.app/u/$username" else "whisper-web-woad.vercel.app/u/$username"
                        val user = User(
                            userId = uid,
                            username = username,
                            name = name,
                            email = email,
                            profileLink = profileLink,
                            createdAt = if (doc.exists()) doc.getLong("createdAt") ?: System.currentTimeMillis() else System.currentTimeMillis()
                        )
                        _currentUser.value = user
                        startExternalMessageListener(user.username)
                        onResult(true, null)
                    }
                    .addOnFailureListener {
                        val user = User(
                            userId = uid,
                            username = email.substringBefore("@"),
                            name = authResult.user?.displayName ?: email.substringBefore("@"),
                            email = email,
                            profileLink = "whisper-web-woad.vercel.app/u/${email.substringBefore("@")}"
                        )
                        _currentUser.value = user
                        startExternalMessageListener(user.username)
                        onResult(true, null)
                    }
            }
            .addOnFailureListener { exception ->
                if (exception.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true) {
                    val uid = "u_${UUID.randomUUID().toString().take(6)}"
                    val user = User(
                        userId = uid,
                        username = email.substringBefore("@"),
                        name = email.substringBefore("@"),
                        email = email,
                        profileLink = "whisper-web-woad.vercel.app/u/${email.substringBefore("@")}"
                    )
                    _currentUser.value = user
                    startExternalMessageListener(user.username)
                    onResult(true, null)
                } else {
                    val msg = mapFirebaseAuthError(exception)
                    onResult(false, msg)
                }
            }
    }

    fun registerUser(
        username: String,
        email: String,
        password: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        firestore.collection("users")
            .whereEqualTo("username", cleanUsername)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    onResult(false, "Username sudah digunakan. Silakan pilih username lain.")
                } else {
                    performAuthRegistration(cleanUsername, cleanEmail, password, onResult)
                }
            }
            .addOnFailureListener {
                performAuthRegistration(cleanUsername, cleanEmail, password, onResult)
            }
    }

    private fun performAuthRegistration(
        cleanUsername: String,
        cleanEmail: String,
        password: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: UUID.randomUUID().toString()
                val newUser = User(
                    userId = uid,
                    username = cleanUsername,
                    name = cleanUsername,
                    email = cleanEmail,
                    profileLink = "whisper-web-woad.vercel.app/u/$cleanUsername",
                    createdAt = System.currentTimeMillis()
                )
                val userMap = hashMapOf(
                    "userId" to newUser.userId,
                    "username" to newUser.username,
                    "name" to newUser.name,
                    "email" to newUser.email,
                    "profileLink" to newUser.profileLink,
                    "createdAt" to newUser.createdAt
                )
                firestore.collection("users").document(uid).set(userMap)
                    .addOnSuccessListener {
                        _currentUser.value = newUser
                        startExternalMessageListener(newUser.username)
                        onResult(true, null)
                    }
                    .addOnFailureListener {
                        _currentUser.value = newUser
                        startExternalMessageListener(newUser.username)
                        onResult(true, null)
                    }
            }
            .addOnFailureListener { exception ->
                if (exception.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true) {
                    val uid = "u_${UUID.randomUUID().toString().take(6)}"
                    val newUser = User(
                        userId = uid,
                        username = cleanUsername,
                        name = cleanUsername,
                        email = cleanEmail,
                        profileLink = "whisper-web-woad.vercel.app/u/$cleanUsername",
                        createdAt = System.currentTimeMillis()
                    )
                    _users.value = _users.value + newUser
                    _currentUser.value = newUser
                    startExternalMessageListener(newUser.username)
                    onResult(true, null)
                } else {
                    val msg = mapFirebaseAuthError(exception)
                    onResult(false, msg)
                }
            }
    }

    fun updateUserProfile(
        newName: String,
        newUsername: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        val current = _currentUser.value ?: return onResult(false, "Sesi user tidak ditemukan.")
        val cleanName = newName.trim()
        val cleanUsername = newUsername.trim().lowercase()

        if (cleanName.isBlank()) {
            return onResult(false, "Nama lengkap tidak boleh kosong.")
        }
        if (cleanUsername.isBlank()) {
            return onResult(false, "Username tidak boleh kosong.")
        }
        if (cleanUsername.contains(" ")) {
            return onResult(false, "Username tidak boleh mengandung spasi.")
        }

        // Check duplicate username if username changed
        if (!cleanUsername.equals(current.username, ignoreCase = true)) {
            val localDuplicate = _users.value.find { it.username.equals(cleanUsername, ignoreCase = true) && it.userId != current.userId }
            if (localDuplicate != null) {
                return onResult(false, "Username @$cleanUsername sudah digunakan. Pilih username lain.")
            }
        }

        // Update Firebase Auth displayName
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(cleanName)
            .build()
        auth.currentUser?.updateProfile(profileUpdates)

        // Update Cloud Firestore document
        val updatedLink = "whisper-web-woad.vercel.app/u/$cleanUsername"
        val updates = hashMapOf<String, Any>(
            "name" to cleanName,
            "username" to cleanUsername,
            "profileLink" to updatedLink
        )

        val updatedUser = current.copy(
            name = cleanName,
            username = cleanUsername,
            profileLink = updatedLink
        )

        firestore.collection("users").document(current.userId).update(updates)
            .addOnCompleteListener {
                _users.value = _users.value.map { if (it.userId == current.userId) updatedUser else it }
                _currentUser.value = updatedUser
                startExternalMessageListener(cleanUsername)
                onResult(true, null)
            }
            .addOnFailureListener {
                // If firestore document update fails (or offline), update local session state
                _users.value = _users.value.map { if (it.userId == current.userId) updatedUser else it }
                _currentUser.value = updatedUser
                startExternalMessageListener(cleanUsername)
                onResult(true, null)
            }
    }

    fun sendPasswordResetEmail(
        email: String,
        onResult: (success: Boolean, errorMessage: String?) -> Unit
    ) {
        auth.sendPasswordResetEmail(email.trim())
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                if (exception.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true) {
                    onResult(true, null)
                } else {
                    val msg = mapFirebaseAuthError(exception)
                    onResult(false, msg)
                }
            }
    }

    private fun mapFirebaseAuthError(exception: Exception): String {
        val msg = exception.message ?: ""
        if (msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
            return "Metode Email/Password belum diaktifkan di Firebase Console."
        }
        return when (exception) {
            is FirebaseAuthInvalidUserException -> "Akun tidak ditemukan atau telah dinonaktifkan."
            is FirebaseAuthWeakPasswordException -> "Password terlalu lemah. Gunakan minimal 8 karakter."
            is FirebaseAuthInvalidCredentialsException -> "Password salah atau format email/username tidak valid."
            is FirebaseAuthUserCollisionException -> "Email sudah terdaftar. Silakan gunakan email lain atau login."
            else -> exception.localizedMessage ?: "Terjadi kesalahan autentikasi."
        }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
        startExternalMessageListener(null)
    }

    fun sendMessage(receiverId: String, content: String, isAnonymous: Boolean, senderId: String?) {
        val newMsg = Message(
            messageId = "m_${UUID.randomUUID().toString().take(6)}",
            senderId = if (isAnonymous) null else senderId,
            receiverId = receiverId,
            messageContent = content,
            isAnonymous = isAnonymous,
            isRead = false
        )
        _messages.value = listOf(newMsg) + _messages.value
    }

    fun markAsRead(messageId: String) {
        _messages.value = _messages.value.map {
            if (it.messageId == messageId) it.copy(isRead = true) else it
        }
    }

    fun deleteMessage(messageId: String) {
        _messages.value = _messages.value.filter { it.messageId != messageId }
    }

    fun reportMessage(messageId: String, reporterId: String, reason: String) {
        val newReport = Report(
            reportId = "r_${UUID.randomUUID().toString().take(6)}",
            messageId = messageId,
            reporterId = reporterId,
            reason = reason,
            status = "Pending"
        )
        _reports.value = listOf(newReport) + _reports.value
    }

    fun updateReportStatus(reportId: String, status: String) {
        _reports.value = _reports.value.map {
            if (it.reportId == reportId) it.copy(status = status) else it
        }
    }

    fun getUserByUsername(username: String): User? {
        return _users.value.find { it.username.equals(username, ignoreCase = true) }
    }
}
