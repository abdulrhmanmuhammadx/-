package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val avatarUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LectureProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lectureId: String = "",
    val completed: Boolean = false,
    val bestScore: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAlarm(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val whenLabel: String = "",
    val triggerEpochMs: Long = 0L,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseConfig(
    @DocumentId val id: String = "",
    val countdownTitle: String = CourseSeedData.DEFAULT_COUNTDOWN_TITLE,
    val countdownTargetEpochMs: Long = CourseSeedData.defaultCountdownEpochMs(),
    val bannerImageUrl: String? = null,
    val bannerCaption: String? = null,
    val cloudflareBaseUrl: String? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LectureOverride(
    @DocumentId val id: String = "",
    val lectureId: String = "",
    val thumbnailUrl: String? = null,
    val videoUrl: String? = null,
    val driveUrl720: String? = null,
    val driveUrl480: String? = null,
    val driveUrl360: String? = null,
    val durationOverride: String? = null,
    val lockedByAdmin: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomSubject(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val yearId: String = "y1",
    val name: String = "",
    val teacher: String = CourseSeedData.TEACHER_NAME,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toSubject(): Subject = Subject(
        id = subjectId.ifBlank { id },
        yearId = yearId,
        name = name,
        teacher = teacher.ifBlank { CourseSeedData.TEACHER_NAME }
    )
}

@Keep
@IgnoreExtraProperties
data class CustomLecture(
    @DocumentId val id: String = "",
    val lectureId: String = "",
    val subjectId: String = "",
    val order: Int = 1,
    val title: String = "",
    val duration: String = "30:00",
    val driveUrl: String? = null,
    val driveUrl720: String? = null,
    val driveUrl480: String? = null,
    val driveUrl360: String? = null,
    val thumbnailUrl: String? = null,
    val lockedByAdmin: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toLecture(): Lecture = Lecture(
        id = lectureId.ifBlank { id },
        subjectId = subjectId,
        order = order,
        title = title,
        duration = duration,
        driveUrl = driveUrl.orEmpty(),
        driveUrl720 = driveUrl720.orEmpty(),
        driveUrl480 = driveUrl480.orEmpty(),
        driveUrl360 = driveUrl360.orEmpty(),
        thumbnailUrl = thumbnailUrl.orEmpty(),
        lockedByAdmin = lockedByAdmin,
        quiz = emptyList()
    )
}

@Keep
@IgnoreExtraProperties
data class LectureComment(
    @DocumentId val id: String = "",
    val lectureId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarUrl: String? = null,
    val authorIsTeacher: Boolean = false,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AcademicYear(
    val id: String,
    val name: String,
    val desc: String
)

data class Subject(
    val id: String,
    val yearId: String,
    val name: String,
    val teacher: String
)

data class QuizQuestion(
    val statement: String,
    val statementIsTrue: Boolean,
    val wrongWord: String = "",
    val correction: String = ""
)

data class Lecture(
    val id: String,
    val subjectId: String,
    val order: Int,
    val title: String,
    val duration: String,
    val driveUrl: String = "",
    val driveUrl720: String = "",
    val driveUrl480: String = "",
    val driveUrl360: String = "",
    val thumbnailUrl: String = "",
    val lockedByAdmin: Boolean = false,
    val quiz: List<QuizQuestion> = emptyList()
)

fun Lecture.withOverride(override: LectureOverride?): Lecture {
    if (override == null) return this
    return copy(
        duration = override.durationOverride?.trim()?.takeIf { it.isNotEmpty() } ?: duration,
        driveUrl = override.videoUrl?.trim()?.takeIf { it.isNotEmpty() } ?: driveUrl,
        driveUrl720 = override.driveUrl720?.trim()?.takeIf { it.isNotEmpty() } ?: driveUrl720,
        driveUrl480 = override.driveUrl480?.trim()?.takeIf { it.isNotEmpty() } ?: driveUrl480,
        driveUrl360 = override.driveUrl360?.trim()?.takeIf { it.isNotEmpty() } ?: driveUrl360,
        thumbnailUrl = override.thumbnailUrl?.trim()?.takeIf { it.startsWith("https://") } ?: thumbnailUrl,
        lockedByAdmin = override.lockedByAdmin
    )
}

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val imageUri: String? = null
)

@Keep
@IgnoreExtraProperties
data class GroupMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarUrl: String? = null,
    val isTeacher: Boolean = false,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeacherThread(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val studentAvatarUrl: String? = null,
    val lastMessage: String = "",
    val lastSenderIsTeacher: Boolean = false,
    val hasUnreadForTeacher: Boolean = false,
    val hasUnreadForStudent: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val isTeacher: Boolean = false,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}
