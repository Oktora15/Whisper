package com.whisper.anonchat.viewmodel

import androidx.lifecycle.ViewModel
import com.whisper.anonchat.data.Message
import com.whisper.anonchat.data.Report
import com.whisper.anonchat.data.User
import com.whisper.anonchat.data.WhisperRepository
import kotlinx.coroutines.flow.StateFlow

class WhisperViewModel : ViewModel() {
    private val repository = WhisperRepository()

    val users: StateFlow<List<User>> = repository.users
    val currentUser: StateFlow<User?> = repository.currentUser
    val messages: StateFlow<List<Message>> = repository.messages
    val reports: StateFlow<List<Report>> = repository.reports

    fun login(username: String): Boolean {
        return repository.login(username)
    }

    fun register(username: String, email: String): User {
        return repository.register(username, email)
    }

    fun logout() {
        repository.logout()
    }

    fun sendMessage(receiverId: String, content: String, isAnonymous: Boolean) {
        val current = currentUser.value
        repository.sendMessage(
            receiverId = receiverId,
            content = content,
            isAnonymous = isAnonymous,
            senderId = current?.userId
        )
    }

    fun markAsRead(messageId: String) {
        repository.markAsRead(messageId)
    }

    fun deleteMessage(messageId: String) {
        repository.deleteMessage(messageId)
    }

    fun reportMessage(messageId: String, reason: String) {
        val current = currentUser.value ?: return
        repository.reportMessage(messageId, current.userId, reason)
    }

    fun updateReportStatus(reportId: String, status: String) {
        repository.updateReportStatus(reportId, status)
    }

    fun getUserByUsername(username: String): User? {
        return repository.getUserByUsername(username)
    }
}
