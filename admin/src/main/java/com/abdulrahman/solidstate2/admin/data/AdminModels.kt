package com.abdulrahman.solidstate2.admin.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CourseConfig(
    @DocumentId val id: String = "",
    val countdownTitle: String = "الامتحانات النظرية — الفصل الثاني",
    val countdownTargetEpochMs: Long = System.currentTimeMillis() + 18L * 86_400_000L,
    val bannerImageUrl: String? = null,
    val bannerCaption: String? = null,
    val cloudflareBaseUrl: String? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomSubject(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val yearId: String = "y1",
    val name: String = "",
    val teacher: String = "المدرس عبد الرحمن محمد",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomLecture(
    @DocumentId val id: String = "",
    val lectureId: String = "",
    val subjectId: String = "",
    val order: Int = 1,
    val title: String = "",
    val duration: String = "30 دقيقة",
    val driveUrl: String? = null,
    val driveUrl720: String? = null,
    val driveUrl480: String? = null,
    val driveUrl360: String? = null,
    val thumbnailUrl: String? = null,
    val lockedByAdmin: Boolean = false,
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

data class SeedLectureRef(
    val id: String,
    val subjectId: String,
    val order: Int,
    val title: String,
    val duration: String
)

object AdminCatalog {
    const val TEACHER_NAME = "المدرس عبد الرحمن محمد"
    const val ADMIN_EMAIL = "abdulrhmanmuhammadaii@gmail.com"

    val years: List<Pair<String, String>> = listOf(
        "y1" to "السنة الأولى",
        "y2" to "السنة الثانية",
        "y3" to "السنة الثالثة",
        "y4" to "السنة الرابعة"
    )

    val seedSubjects: List<Pair<String, String>> = listOf(
        "s_ss2" to "فيزياء الجسم الصلب (2)",
        "s_qm" to "ميكانيك الكم (2)"
    )

    val seedLectures: List<SeedLectureRef> = listOf(
        SeedLectureRef("l1", "s_ss2", 1, "المحاضرة الأولى — الحركة الإلكترونية والعزوم المغناطيسية", "28 دقيقة"),
        SeedLectureRef("l2", "s_ss2", 2, "المحاضرة الثانية — تردد لارمور والمغناطيسية العكسية", "34 دقيقة"),
        SeedLectureRef("l3", "s_ss2", 3, "المحاضرة الثالثة — لانجفان وكوري وكوري-فايس", "39 دقيقة"),
        SeedLectureRef("l4", "s_ss2", 4, "المحاضرتان 6 و7 — فايس، نيل، والفريّتية", "41 دقيقة"),
        SeedLectureRef("l5", "s_ss2", 5, "المحاضرتان 8 و9 — الناقلية الفائقة وأثر مايسنر", "45 دقيقة"),
        SeedLectureRef("l6", "s_ss2", 6, "المحاضرتان 12 و13 — نظرية BCS ونفق جوزيفسون", "38 دقيقة")
    )
}
