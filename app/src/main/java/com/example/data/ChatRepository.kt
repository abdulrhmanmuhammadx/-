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

class ChatRepository(private val db: FirebaseFirestore) {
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

    fun observeGroupMessages(): Flow<List<GroupMessage>> = flow {
        val uid = requireUserId()
        val path = "groupMessages"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(100)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(GroupMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    suspend fun sendGroupMessage(
        senderName: String,
        senderAvatarUrl: String?,
        rawText: String
    ): Result<Unit> {
        val cleanText = rawText.trim().take(1500)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("اكتب رسالة أولاً"))
        var path = "groupMessages"
        return try {
            val uid = requireUserId()
            val id = "gm_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val ref = db.collection("groupMessages").document(id)
            path = ref.path
            val payload = mutableMapOf<String, Any>(
                "senderId" to uid,
                "senderName" to senderName.trim().ifEmpty { "طالب" }.take(80),
                "isTeacher" to false,
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val safeAvatar = senderAvatarUrl?.trim()?.take(1000)?.takeIf { it.startsWith("https://") }
            if (safeAvatar != null) payload["senderAvatarUrl"] = safeAvatar
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGroupMessage(messageId: String): Result<Unit> {
        val path = "groupMessages/$messageId"
        return try {
            requireUserId()
            db.collection("groupMessages").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeMyThread(): Flow<TeacherThread?> = flow {
        val uid = requireUserId()
        val path = "teacherThreads/$uid"
        emitAll(
            db.collection("teacherThreads").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(TeacherThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { e ->
                    handleStreamError(e, OperationType.GET, path, uid)
                    throw e
                }
        )
    }

    fun observeThreadMessages(studentUid: String): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        val path = "teacherThreads/$studentUid/messages"
        emitAll(
            db.collection("teacherThreads").document(studentUid).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(100)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                }
                .catch { e ->
                    handleStreamError(e, OperationType.LIST, path, uid)
                    throw e
                }
        )
    }

    suspend fun sendStudentDirectMessage(
        studentName: String,
        studentAvatarUrl: String?,
        rawText: String
    ): Result<Unit> {
        val cleanText = rawText.trim().take(1500)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("اكتب سؤالك أولاً"))
        var path = "teacherThreads"
        return try {
            val uid = requireUserId()
            val threadRef = db.collection("teacherThreads").document(uid)
            val msgId = "dm_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val msgRef = threadRef.collection("messages").document(msgId)
            path = threadRef.path

            val safeName = studentName.trim().ifEmpty { "طالب" }.take(80)
            val safeAvatar = studentAvatarUrl?.trim()?.take(1000)?.takeIf { it.startsWith("https://") }
            val existing = threadRef.get().await()

            val batch = db.batch()
            if (!existing.exists()) {
                val createPayload = mutableMapOf<String, Any>(
                    "studentId" to uid,
                    "studentName" to safeName,
                    "lastMessage" to cleanText.take(300),
                    "lastSenderIsTeacher" to false,
                    "hasUnreadForTeacher" to true,
                    "hasUnreadForStudent" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeAvatar != null) createPayload["studentAvatarUrl"] = safeAvatar
                batch.set(threadRef, createPayload)
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "studentName" to safeName,
                    "lastMessage" to cleanText.take(300),
                    "lastSenderIsTeacher" to false,
                    "hasUnreadForTeacher" to true,
                    "hasUnreadForStudent" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeAvatar != null) updatePayload["studentAvatarUrl"] = safeAvatar
                batch.update(threadRef, updatePayload)
            }

            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "senderName" to safeName,
                    "isTeacher" to false,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markThreadReadByStudent(): Result<Unit> {
        var path = "teacherThreads"
        return try {
            val uid = requireUserId()
            val threadRef = db.collection("teacherThreads").document(uid)
            path = threadRef.path
            val snap = threadRef.get().await()
            if (snap.exists() && snap.getBoolean("hasUnreadForStudent") == true) {
                threadRef.update(
                    mapOf(
                        "hasUnreadForStudent" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDirectMessage(studentUid: String, messageId: String): Result<Unit> {
        val path = "teacherThreads/$studentUid/messages/$messageId"
        return try {
            requireUserId()
            db.collection("teacherThreads").document(studentUid)
                .collection("messages").document(messageId)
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
