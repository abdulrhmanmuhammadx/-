package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StudentRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول عبر Google أولاً.")

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, uid: String?) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && (uid == null || auth.currentUser?.uid == uid)) {
            handleFirestoreError(ex, op, path)
        }
    }

    fun observeProfile(): Flow<StudentProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e ->
                    handleStreamError(e, OperationType.GET, path, uid)
                    throw e
                }
        )
    }

    fun observeProgress(): Flow<List<LectureProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/progress"
        emitAll(
            db.collection("users").document(uid).collection("progress")
                .snapshots()
                .map { snap -> snap.toObjects(LectureProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    fun observeNotes(): Flow<List<StudentNote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    fun observeAlarms(): Flow<List<ExamAlarm>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/alarms"
        emitAll(
            db.collection("users").document(uid).collection("alarms")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExamAlarm::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    fun observeCourseConfig(): Flow<CourseConfig?> = flow {
        val uid = requireUserId()
        val path = "courseConfig/main"
        emitAll(
            db.collection("courseConfig").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CourseConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { e ->
                    handleStreamError(e, OperationType.GET, path, uid)
                    throw e
                }
        )
    }

    fun observeLectureOverrides(): Flow<List<LectureOverride>> = flow {
        val uid = requireUserId()
        val path = "lectureOverrides"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LectureOverride::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    fun observeCustomSubjects(): Flow<List<CustomSubject>> = flow {
        val uid = requireUserId()
        val path = "customSubjects"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomSubject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    fun observeCustomLectures(): Flow<List<CustomLecture>> = flow {
        val uid = requireUserId()
        val path = "customLectures"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomLecture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.order }
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    fun observeLectureComments(lectureId: String): Flow<List<LectureComment>> = flow {
        val uid = requireUserId()
        val safeId = lectureId.trim().take(128)
        val path = "lectureComments/$safeId/items"
        emitAll(
            db.collection("lectureComments").document(safeId).collection("items")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LectureComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String, email: String?, avatarUrl: String?): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            val cleanName = displayName.trim().ifEmpty { "طالب" }.take(80)
            val cleanEmail = email?.trim()?.take(120)?.takeIf { it.isNotEmpty() }
            val cleanAvatar = avatarUrl?.trim()?.take(1000)?.takeIf { it.startsWith("https://") }
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "avatarUrl" to cleanAvatar,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val update = mapOf(
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(update).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markLectureComplete(lectureId: String, scoreOverride: Int? = null): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/progress/$lectureId"
        return try {
            val uid = requireUserId()
            val safeId = lectureId.trim().take(128)
            require(safeId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "معرّف المحاضرة غير صالح." }
            val ref = db.collection("users").document(uid).collection("progress").document(safeId)
            path = ref.path
            val existing = ref.get().await()
            val prevScore = (existing.getLong("bestScore") ?: 0L).toInt().coerceIn(0, 100)
            val newScore = maxOf(prevScore, (scoreOverride ?: prevScore).coerceIn(0, 100))
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "lectureId" to safeId,
                    "completed" to true,
                    "bestScore" to newScore,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val prevCompleted = existing.getBoolean("completed") ?: false
                ref.update(
                    mapOf(
                        "completed" to (prevCompleted || scoreOverride == null),
                        "bestScore" to newScore,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuizScore(lectureId: String, scorePct: Int): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/progress/$lectureId"
        return try {
            val uid = requireUserId()
            val safeId = lectureId.trim().take(128)
            val bounded = scorePct.coerceIn(0, 100)
            val ref = db.collection("users").document(uid).collection("progress").document(safeId)
            path = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "lectureId" to safeId,
                        "completed" to false,
                        "bestScore" to bounded,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevBest = (existing.getLong("bestScore") ?: 0L).toInt().coerceIn(0, 100)
                ref.update(
                    mapOf(
                        "bestScore" to maxOf(prevBest, bounded),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addNote(title: String, body: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/notes"
        return try {
            val uid = requireUserId()
            val safeTitle = title.trim().ifEmpty { "ملاحظة دراسية" }.take(100)
            val safeBody = body.trim().take(4000)
            val id = "n_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val ref = db.collection("users").document(uid).collection("notes").document(id)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "body" to safeBody,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notes").document(noteId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addAlarm(name: String, whenLabel: String, triggerEpochMs: Long): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/alarms"
        return try {
            val uid = requireUserId()
            val safeName = name.trim().ifEmpty { "تذكير الامتحان النظري" }.take(100)
            val safeWhen = whenLabel.trim().ifEmpty { "تذكير" }.take(120)
            val id = "al_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val ref = db.collection("users").document(uid).collection("alarms").document(id)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "whenLabel" to safeWhen,
                    "triggerEpochMs" to triggerEpochMs.coerceAtLeast(0L),
                    "enabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAlarm(alarmId: String, enabled: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/alarms/$alarmId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("alarms").document(alarmId)
            path = ref.path
            ref.update(
                mapOf(
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAlarm(alarmId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/alarms/$alarmId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("alarms").document(alarmId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addLectureComment(
        lectureId: String,
        authorName: String,
        authorAvatarUrl: String?,
        rawText: String
    ): Result<Unit> {
        val safeLectureId = lectureId.trim().take(128)
        val cleanText = rawText.trim().take(1000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("اكتب تعليقك أولاً"))
        var path = "lectureComments/$safeLectureId/items"
        return try {
            val uid = requireUserId()
            val id = "lc_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val ref = db.collection("lectureComments").document(safeLectureId).collection("items").document(id)
            path = ref.path
            val payload = mapOf(
                "lectureId" to safeLectureId,
                "authorId" to uid,
                "authorName" to authorName.trim().ifEmpty { "طالب" }.take(80),
                "authorAvatarUrl" to authorAvatarUrl?.trim()?.take(1000)?.takeIf { it.startsWith("https://") },
                "authorIsTeacher" to false,
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLectureComment(lectureId: String, commentId: String): Result<Unit> {
        val safeLectureId = lectureId.trim().take(128)
        val path = "lectureComments/$safeLectureId/items/$commentId"
        return try {
            requireUserId()
            db.collection("lectureComments").document(safeLectureId)
                .collection("items").document(commentId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
