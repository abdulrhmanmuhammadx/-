package com.abdulrahman.solidstate2.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdulrahman.solidstate2.admin.data.AdminRepository
import com.abdulrahman.solidstate2.admin.data.CourseConfig
import com.abdulrahman.solidstate2.admin.data.CustomLecture
import com.abdulrahman.solidstate2.admin.data.CustomSubject
import com.abdulrahman.solidstate2.admin.data.DirectMessage
import com.abdulrahman.solidstate2.admin.data.GroupMessage
import com.abdulrahman.solidstate2.admin.data.LectureComment
import com.abdulrahman.solidstate2.admin.data.LectureOverride
import com.abdulrahman.solidstate2.admin.data.TeacherThread
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(private val repo: AdminRepository) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    val courseConfig: StateFlow<CourseConfig?> = repo.observeCourseConfig()
        .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل إعدادات المنصة") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customSubjects: StateFlow<List<CustomSubject>> = repo.observeCustomSubjects()
        .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل المواد") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customLectures: StateFlow<List<CustomLecture>> = repo.observeCustomLectures()
        .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل المحاضرات") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lectureOverrides: StateFlow<List<LectureOverride>> = repo.observeLectureOverrides()
        .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل تعديلات المحاضرات") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupMessages: StateFlow<List<GroupMessage>> = repo.observeGroupMessages()
        .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل المحادثة الجماعية") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val threads: StateFlow<List<TeacherThread>> = repo.observeAllThreads()
        .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل رسائل الطلاب") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedThread = MutableStateFlow<TeacherThread?>(null)
    val selectedThread: StateFlow<TeacherThread?> = _selectedThread.asStateFlow()

    private val _threadMessages = MutableStateFlow<List<DirectMessage>>(emptyList())
    val threadMessages: StateFlow<List<DirectMessage>> = _threadMessages.asStateFlow()
    private var threadJob: Job? = null

    private val _commentsLectureId = MutableStateFlow<String?>(null)
    val commentsLectureId: StateFlow<String?> = _commentsLectureId.asStateFlow()

    private val _lectureComments = MutableStateFlow<List<LectureComment>>(emptyList())
    val lectureComments: StateFlow<List<LectureComment>> = _lectureComments.asStateFlow()
    private var commentsJob: Job? = null

    private fun postOk(msg: String) {
        _isError.value = false
        _statusMessage.value = msg
    }

    private fun postError(msg: String) {
        _isError.value = true
        _statusMessage.value = msg
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun selectThread(thread: TeacherThread?) {
        _selectedThread.value = thread
        threadJob?.cancel()
        if (thread == null) {
            _threadMessages.value = emptyList()
            return
        }
        viewModelScope.launch {
            runCatching { repo.markThreadRead(thread) }
        }
        threadJob = viewModelScope.launch {
            repo.observeThreadMessages(thread.studentId)
                .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل المحادثة") }
                .collect { _threadMessages.value = it }
        }
    }

    fun openComments(lectureId: String?) {
        _commentsLectureId.value = lectureId
        commentsJob?.cancel()
        if (lectureId == null) {
            _lectureComments.value = emptyList()
            return
        }
        commentsJob = viewModelScope.launch {
            repo.observeLectureComments(lectureId)
                .catch { e -> postError(e.localizedMessage ?: "تعذر تحميل التعليقات") }
                .collect { _lectureComments.value = it }
        }
    }

    fun saveCourseConfig(
        countdownTitle: String,
        countdownTargetEpochMs: Long,
        bannerCaption: String?,
        bannerImageUrl: String?,
        cloudflareBaseUrl: String?
    ) = viewModelScope.launch {
        if (countdownTitle.isBlank()) {
            postError("أدخل عنوان العد التنازلي.")
            return@launch
        }
        runCatching {
            repo.saveCourseConfig(countdownTitle, countdownTargetEpochMs, bannerCaption, bannerImageUrl, cloudflareBaseUrl)
        }.onSuccess { postOk("تم حفظ الإعدادات والخبر بنجاح.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حفظ الإعدادات.") }
    }

    fun saveSubject(existingId: String?, yearId: String, name: String, teacher: String) = viewModelScope.launch {
        if (name.isBlank()) {
            postError("أدخل اسم المادة.")
            return@launch
        }
        runCatching { repo.saveSubject(existingId, yearId, name, teacher) }
            .onSuccess { postOk("تم حفظ المادة بنجاح.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حفظ المادة.") }
    }

    fun deleteSubject(subjectId: String) = viewModelScope.launch {
        runCatching { repo.deleteSubject(subjectId) }
            .onSuccess { postOk("تم حذف المادة.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حذف المادة.") }
    }

    fun saveCustomLecture(
        existingId: String?,
        subjectId: String,
        order: Int,
        title: String,
        duration: String,
        driveUrl: String?,
        driveUrl720: String?,
        driveUrl480: String?,
        driveUrl360: String?,
        thumbnailUrl: String?,
        lockedByAdmin: Boolean
    ) = viewModelScope.launch {
        if (title.isBlank()) {
            postError("أدخل عنوان المحاضرة.")
            return@launch
        }
        runCatching {
            repo.saveCustomLecture(
                existingId, subjectId, order, title, duration,
                driveUrl, driveUrl720, driveUrl480, driveUrl360, thumbnailUrl, lockedByAdmin
            )
        }.onSuccess { postOk("تم حفظ المحاضرة بنجاح.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حفظ المحاضرة.") }
    }

    fun deleteCustomLecture(lectureId: String) = viewModelScope.launch {
        runCatching { repo.deleteCustomLecture(lectureId) }
            .onSuccess { postOk("تم حذف المحاضرة.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حذف المحاضرة.") }
    }

    fun saveLectureOverride(
        lectureId: String,
        videoUrl: String?,
        driveUrl720: String?,
        driveUrl480: String?,
        driveUrl360: String?,
        thumbnailUrl: String?,
        durationOverride: String?,
        lockedByAdmin: Boolean
    ) = viewModelScope.launch {
        runCatching {
            repo.saveLectureOverride(
                lectureId, videoUrl, driveUrl720, driveUrl480, driveUrl360, thumbnailUrl, durationOverride, lockedByAdmin
            )
        }.onSuccess { postOk("تم تحديث المحاضرة.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر تحديث المحاضرة.") }
    }

    fun postTeacherComment(lectureId: String, text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        runCatching { repo.postTeacherComment(lectureId, text) }
            .onSuccess { postOk("تم إرسال رد الأستاذ.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر إرسال التعليق.") }
    }

    fun deleteLectureComment(lectureId: String, commentId: String) = viewModelScope.launch {
        runCatching { repo.deleteLectureComment(lectureId, commentId) }
            .onSuccess { postOk("تم حذف التعليق.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حذف التعليق.") }
    }

    fun sendGroupMessage(text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        runCatching { repo.sendGroupTeacherMessage(text) }
            .onSuccess { postOk("تم إرسال الرسالة للمجموعة.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر إرسال الرسالة.") }
    }

    fun deleteGroupMessage(messageId: String) = viewModelScope.launch {
        runCatching { repo.deleteGroupMessage(messageId) }
            .onSuccess { postOk("تم حذف الرسالة.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حذف الرسالة.") }
    }

    fun sendDirectReply(thread: TeacherThread, text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        runCatching { repo.sendTeacherReply(thread, text) }
            .onSuccess { postOk("تم إرسال الرد للطالب.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر إرسال الرد.") }
    }

    fun deleteDirectMessage(studentUid: String, messageId: String) = viewModelScope.launch {
        runCatching { repo.deleteDirectMessage(studentUid, messageId) }
            .onSuccess { postOk("تم حذف الرسالة.") }
            .onFailure { postError(it.localizedMessage ?: "تعذر حذف الرسالة.") }
    }

    fun deleteThread(studentUid: String) = viewModelScope.launch {
        runCatching { repo.deleteThread(studentUid) }
            .onSuccess {
                if (_selectedThread.value?.studentId == studentUid) selectThread(null)
                postOk("تم حذف المحادثة.")
            }
            .onFailure { postError(it.localizedMessage ?: "تعذر حذف المحادثة.") }
    }
}
