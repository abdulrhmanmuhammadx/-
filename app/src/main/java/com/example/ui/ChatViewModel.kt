package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatRepository
import com.example.data.DirectMessage
import com.example.data.GroupMessage
import com.example.data.TeacherThread
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository,
    private val currentUid: String
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private fun <T> unwrapFirestoreFlow(fallback: T): suspend kotlinx.coroutines.flow.FlowCollector<T>.(Throwable) -> Unit = { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        _toastMessage.value = firestoreError?.localizedMessage ?: error.localizedMessage ?: "حدث خطأ في مزامنة المحادثة"
        emit(fallback)
    }

    val groupMessages: StateFlow<List<GroupMessage>> = repository.observeGroupMessages()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myThread: StateFlow<TeacherThread?> = repository.observeMyThread()
        .catch(unwrapFirestoreFlow(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val myDirectMessages: StateFlow<List<DirectMessage>> = repository.observeThreadMessages(currentUid)
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun clearToast() {
        _toastMessage.value = null
    }

    fun markMyThreadRead() {
        viewModelScope.launch {
            repository.markThreadReadByStudent()
        }
    }

    fun sendGroupMessage(senderName: String, senderAvatarUrl: String?, text: String) {
        if (text.isBlank() || _isSending.value) return
        viewModelScope.launch {
            _isSending.value = true
            val res = repository.sendGroupMessage(senderName, senderAvatarUrl, text)
            _isSending.value = false
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر إرسال الرسالة"
            }
        }
    }

    fun deleteGroupMessage(messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteGroupMessage(messageId)
            _toastMessage.value = if (res.isSuccess) "تم حذف الرسالة" else "تعذر حذف الرسالة"
        }
    }

    fun sendStudentDirectMessage(studentName: String, studentAvatarUrl: String?, text: String) {
        if (text.isBlank() || _isSending.value) return
        viewModelScope.launch {
            _isSending.value = true
            val res = repository.sendStudentDirectMessage(studentName, studentAvatarUrl, text)
            _isSending.value = false
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر إرسال سؤالك"
            }
        }
    }

    fun deleteDirectMessage(studentUid: String, messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteDirectMessage(studentUid, messageId)
            _toastMessage.value = if (res.isSuccess) "تم حذف الرسالة" else "تعذر حذف الرسالة"
        }
    }
}
