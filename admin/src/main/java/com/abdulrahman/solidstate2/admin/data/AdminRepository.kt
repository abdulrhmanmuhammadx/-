package com.abdulrahman.solidstate2.admin.data

import android.content.Context
import com.abdulrahman.solidstate2.admin.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminRepository(context: Context) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )
    private val auth = Firebase.auth

    private fun requireAdminUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("يجب تسجيل الدخول أولاً.")

    private fun safeId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}"

    // --- Streams ---

    fun observeCourseConfig(): Flow<CourseConfig?> =
        db.collection("courseConfig").document("main")
            .snapshots()
            .map { it.toObject(CourseConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeCustomSubjects(): Flow<List<CustomSubject>> =
        db.collection("customSubjects")
            .snapshots()
            .map { snap ->
                snap.toObjects(CustomSubject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.yearId }, { it.name }))
            }

    fun observeCustomLectures(): Flow<List<CustomLecture>> =
        db.collection("customLectures")
            .snapshots()
            .map { snap ->
                snap.toObjects(CustomLecture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.subjectId }, { it.order }))
            }

    fun observeLectureOverrides(): Flow<List<LectureOverride>> =
        db.collection("lectureOverrides")
            .snapshots()
            .map { snap ->
                snap.toObjects(LectureOverride::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeLectureComments(lectureId: String): Flow<List<LectureComment>> =
        db.collection("lectureComments").document(lectureId).collection("items")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(LectureComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeGroupMessages(): Flow<List<GroupMessage>> =
        db.collection("groupMessages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(GroupMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeAllThreads(): Flow<List<TeacherThread>> =
        db.collection("teacherThreads")
            .snapshots()
            .map { snap ->
                snap.toObjects(TeacherThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
            }

    fun observeThreadMessages(studentUid: String): Flow<List<DirectMessage>> =
        db.collection("teacherThreads").document(studentUid).collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    // --- Writes (strictly matching firestore.rules allowed keys) ---

    suspend fun saveCourseConfig(
        countdownTitle: String,
        countdownTargetEpochMs: Long,
        bannerCaption: String?,
        bannerImageUrl: String?,
        cloudflareBaseUrl: String?
    ) {
        val data = hashMapOf<String, Any?>(
            "countdownTitle" to countdownTitle.trim().take(120),
            "countdownTargetEpochMs" to countdownTargetEpochMs.coerceAtLeast(0L),
            "bannerCaption" to bannerCaption?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
            "bannerImageUrl" to bannerImageUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "cloudflareBaseUrl" to cloudflareBaseUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("courseConfig").document("main").set(data).await()
    }

    suspend fun saveSubject(
        existingId: String?,
        yearId: String,
        name: String,
        teacher: String
    ) {
        val id = existingId?.takeIf { it.isNotBlank() } ?: safeId("subj")
        val data = hashMapOf<String, Any>(
            "subjectId" to id,
            "yearId" to yearId.trim().take(40),
            "name" to name.trim().take(100),
            "teacher" to teacher.trim().ifBlank { AdminCatalog.TEACHER_NAME }.take(80),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("customSubjects").document(id).set(data).await()
    }

    suspend fun deleteSubject(subjectId: String) {
        db.collection("customSubjects").document(subjectId).delete().await()
    }

    suspend fun saveCustomLecture(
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
    ) {
        val id = existingId?.takeIf { it.isNotBlank() } ?: safeId("lec")
        val data = hashMapOf<String, Any?>(
            "lectureId" to id,
            "subjectId" to subjectId.trim().take(128),
            "order" to order.coerceIn(1, 500),
            "title" to title.trim().take(160),
            "duration" to duration.trim().ifBlank { "30 دقيقة" }.take(40),
            "driveUrl" to driveUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "driveUrl720" to driveUrl720?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "driveUrl480" to driveUrl480?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "driveUrl360" to driveUrl360?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "thumbnailUrl" to thumbnailUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "lockedByAdmin" to lockedByAdmin,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("customLectures").document(id).set(data).await()
    }

    suspend fun deleteCustomLecture(lectureId: String) {
        db.collection("customLectures").document(lectureId).delete().await()
    }

    suspend fun saveLectureOverride(
        lectureId: String,
        videoUrl: String?,
        driveUrl720: String?,
        driveUrl480: String?,
        driveUrl360: String?,
        thumbnailUrl: String?,
        durationOverride: String?,
        lockedByAdmin: Boolean
    ) {
        val data = hashMapOf<String, Any?>(
            "lectureId" to lectureId.trim().take(128),
            "videoUrl" to videoUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "driveUrl720" to driveUrl720?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "driveUrl480" to driveUrl480?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "driveUrl360" to driveUrl360?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "thumbnailUrl" to thumbnailUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
            "durationOverride" to durationOverride?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
            "lockedByAdmin" to lockedByAdmin,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("lectureOverrides").document(lectureId).set(data).await()
    }

    suspend fun deleteLectureComment(lectureId: String, commentId: String) {
        db.collection("lectureComments").document(lectureId)
            .collection("items").document(commentId).delete().await()
    }

    suspend fun postTeacherComment(lectureId: String, text: String) {
        val uid = requireAdminUid()
        val id = safeId("cmt")
        val data = hashMapOf<String, Any?>(
            "lectureId" to lectureId,
            "authorId" to uid,
            "authorName" to AdminCatalog.TEACHER_NAME,
            "authorAvatarUrl" to auth.currentUser?.photoUrl?.toString(),
            "authorIsTeacher" to true,
            "text" to text.trim().take(1000),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("lectureComments").document(lectureId)
            .collection("items").document(id).set(data).await()
    }

    suspend fun sendGroupTeacherMessage(text: String) {
        val uid = requireAdminUid()
        val id = safeId("gmsg")
        val data = hashMapOf<String, Any?>(
            "senderId" to uid,
            "senderName" to AdminCatalog.TEACHER_NAME,
            "senderAvatarUrl" to auth.currentUser?.photoUrl?.toString(),
            "isTeacher" to true,
            "text" to text.trim().take(1500),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("groupMessages").document(id).set(data).await()
    }

    suspend fun deleteGroupMessage(messageId: String) {
        db.collection("groupMessages").document(messageId).delete().await()
    }

    suspend fun markThreadRead(thread: TeacherThread) {
        if (!thread.hasUnreadForTeacher) return
        val data = hashMapOf<String, Any?>(
            "studentName" to thread.studentName,
            "studentAvatarUrl" to thread.studentAvatarUrl,
            "lastMessage" to thread.lastMessage,
            "lastSenderIsTeacher" to thread.lastSenderIsTeacher,
            "hasUnreadForTeacher" to false,
            "hasUnreadForStudent" to thread.hasUnreadForStudent,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("teacherThreads").document(thread.studentId).update(data).await()
    }

    suspend fun sendTeacherReply(thread: TeacherThread, text: String) {
        val uid = requireAdminUid()
        val clean = text.trim().take(1500)
        if (clean.isEmpty()) return
        val msgId = safeId("dmsg")
        val msgData = hashMapOf<String, Any>(
            "senderId" to uid,
            "senderName" to AdminCatalog.TEACHER_NAME,
            "isTeacher" to true,
            "text" to clean,
            "createdAt" to FieldValue.serverTimestamp()
        )
        val threadRef = db.collection("teacherThreads").document(thread.studentId)
        val threadUpdate = hashMapOf<String, Any?>(
            "studentName" to thread.studentName,
            "studentAvatarUrl" to thread.studentAvatarUrl,
            "lastMessage" to clean.take(300),
            "lastSenderIsTeacher" to true,
            "hasUnreadForTeacher" to false,
            "hasUnreadForStudent" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        threadRef.collection("messages").document(msgId).set(msgData).await()
        threadRef.update(threadUpdate).await()
    }

    suspend fun deleteDirectMessage(studentUid: String, messageId: String) {
        db.collection("teacherThreads").document(studentUid)
            .collection("messages").document(messageId).delete().await()
    }

    suspend fun deleteThread(studentUid: String) {
        db.collection("teacherThreads").document(studentUid).delete().await()
    }
}
