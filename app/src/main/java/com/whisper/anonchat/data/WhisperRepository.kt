package com.whisper.anonchat.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.UUID

class WhisperRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private var externalMessagesListener: ListenerRegistration? = null

    private val _users = MutableStateFlow<List<User>>(
        listOf(
            User("u1", "anisa", "anisa@whisper.app", "whisper-web-woad.vercel.app/u/anisa"),
            User("u2", "najwa", "najwa@whisper.app", "whisper-web-woad.vercel.app/u/najwa"),
            User("u3", "saharani", "saharani@whisper.app", "whisper-web-woad.vercel.app/u/saharani")
        )
    )
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(_users.value.first())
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

    init {
        startExternalMessageListener(_currentUser.value?.username)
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

    fun login(username: String): Boolean {
        val found = _users.value.find { it.username.equals(username, ignoreCase = true) }
        if (found != null) {
            _currentUser.value = found
            startExternalMessageListener(found.username)
            return true
        }
        return false
    }

    fun register(username: String, email: String): User {
        val newUserId = "u_${UUID.randomUUID().toString().take(6)}"
        val newUser = User(
            userId = newUserId,
            username = username,
            email = email,
            profileLink = "whisper-web-woad.vercel.app/u/$username"
        )
        _users.value = _users.value + newUser
        _currentUser.value = newUser
        startExternalMessageListener(newUser.username)
        return newUser
    }

    fun logout() {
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
