package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GlassSoundEngine
import com.example.data.CourseConfig
import com.example.data.CustomLecture
import com.example.data.CustomSubject
import com.example.data.ExamAlarm
import com.example.data.LectureComment
import com.example.data.LectureOverride
import com.example.data.LectureProgress
import com.example.data.PreferencesRepository
import com.example.data.StudentNote
import com.example.data.StudentProfile
import com.example.data.StudentRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(
    private val repository: StudentRepository,
    private val prefs: PreferencesRepository,
    initialDisplayName: String,
    initialEmail: String?,
    initialAvatarUrl: String?
) : ViewModel() {

    private fun <T> unwrapFirestoreFlow(fallback: T): suspend kotlinx.coroutines.flow.FlowCollector<T>.(Throwable) -> Unit = { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        _toastMessage.value = firestoreError?.localizedMessage ?: error.localizedMessage ?: "حدث خطأ في الاتصال بالخادم"
        emit(fallback)
    }

    val profile: StateFlow<StudentProfile?> = repository.observeProfile()
        .catch(unwrapFirestoreFlow(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val progressList: StateFlow<List<LectureProgress>> = repository.observeProgress()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notes: StateFlow<List<StudentNote>> = repository.observeNotes()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val alarms: StateFlow<List<ExamAlarm>> = repository.observeAlarms()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val courseConfig: StateFlow<CourseConfig?> = repository.observeCourseConfig()
        .catch(unwrapFirestoreFlow(null))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val lectureOverrides: StateFlow<List<LectureOverride>> = repository.observeLectureOverrides()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customSubjects: StateFlow<List<CustomSubject>> = repository.observeCustomSubjects()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customLectures: StateFlow<List<CustomLecture>> = repository.observeCustomLectures()
        .catch(unwrapFirestoreFlow(emptyList()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val uiSoundEnabled: StateFlow<Boolean> = prefs.uiSoundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val localAvatarUri: StateFlow<String?> = prefs.localAvatarUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.uiSoundEnabled.collect { enabled ->
                GlassSoundEngine.enabled = enabled
            }
        }
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName, initialEmail, initialAvatarUrl)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun toggleUiSound() {
        val next = !uiSoundEnabled.value
        GlassSoundEngine.enabled = next
        viewModelScope.launch {
            prefs.setUiSoundEnabled(next)
        }
        if (next) GlassSoundEngine.play(com.example.audio.GlassSoundType.ALARM)
    }

    fun setLocalAvatarUri(uri: String?) {
        viewModelScope.launch {
            prefs.setLocalAvatarUri(uri)
            _toastMessage.value = "تم تحديث صورتك الشخصية"
        }
    }

    fun markLectureComplete(lectureId: String) {
        viewModelScope.launch {
            val res = repository.markLectureComplete(lectureId)
            _toastMessage.value = if (res.isSuccess) {
                "أحسنت! تم إكمال المحاضرة وفتح التالية"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ التقدم"
            }
        }
    }

    fun saveQuizScore(lectureId: String, scorePct: Int) {
        viewModelScope.launch {
            val res = repository.saveQuizScore(lectureId, scorePct)
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ نتيجة الاختبار"
            }
        }
    }

    fun addNote(title: String, body: String) {
        if (title.isBlank() && body.isBlank()) {
            _toastMessage.value = "اكتب عنواناً أو محتوى للملاحظة أولاً"
            return
        }
        viewModelScope.launch {
            val res = repository.addNote(title, body)
            _toastMessage.value = if (res.isSuccess) "تم حفظ الملاحظة" else "تعذر حفظ الملاحظة"
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val res = repository.deleteNote(noteId)
            if (res.isFailure) _toastMessage.value = "تعذر حذف الملاحظة"
        }
    }

    fun addAlarm(name: String, whenLabel: String, triggerEpochMs: Long) {
        val finalName = name.trim().ifEmpty { "تذكير الامتحان النظري" }
        viewModelScope.launch {
            val res = repository.addAlarm(finalName, whenLabel, triggerEpochMs)
            _toastMessage.value = if (res.isSuccess) "تم حفظ المنبه: $finalName" else "تعذر حفظ المنبه"
        }
    }

    fun toggleAlarm(alarmId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleAlarm(alarmId, enabled)
        }
    }

    fun deleteAlarm(alarmId: String) {
        viewModelScope.launch {
            val res = repository.deleteAlarm(alarmId)
            if (res.isSuccess) _toastMessage.value = "تم حذف المنبه"
        }
    }

    fun observeLectureComments(lectureId: String): kotlinx.coroutines.flow.Flow<List<LectureComment>> =
        repository.observeLectureComments(lectureId)
            .catch(unwrapFirestoreFlow(emptyList()))

    fun addLectureComment(
        lectureId: String,
        authorName: String,
        authorAvatarUrl: String?,
        text: String
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val res = repository.addLectureComment(
                lectureId = lectureId,
                authorName = authorName,
                authorAvatarUrl = authorAvatarUrl,
                rawText = text
            )
            _toastMessage.value = if (res.isSuccess) "تم نشر تعليقك" else "تعذر نشر التعليق"
        }
    }

    fun deleteLectureComment(lectureId: String, commentId: String) {
        viewModelScope.launch {
            val res = repository.deleteLectureComment(lectureId, commentId)
            if (res.isFailure) _toastMessage.value = "تعذر حذف التعليق"
        }
    }
}
