package com.example.media

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object EncryptedVideoVault {
    private const val KEY_ALIAS = "solidstate_video_vault_key"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH = 12
    private const val TAG_BITS = 128

    private fun vaultDir(context: Context): File =
        File(context.applicationContext.filesDir, "encrypted_videos").apply { mkdirs() }

    private fun tempPlayDir(context: Context): File =
        File(context.applicationContext.cacheDir, "vault_play").apply { mkdirs() }

    private fun safeKey(lectureId: String, qualityKey: String): String {
        val cleanId = lectureId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val cleanQ = qualityKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return "${cleanId}_${cleanQ}.enc"
    }

    private fun encryptedFile(context: Context, lectureId: String, qualityKey: String): File =
        File(vaultDir(context), safeKey(lectureId, qualityKey))

    fun findDownloadedQuality(context: Context, lectureId: String): String? {
        val cleanId = lectureId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val match = vaultDir(context).listFiles()
            ?.firstOrNull { it.name.startsWith("${cleanId}_") && it.name.endsWith(".enc") && it.length() > IV_LENGTH + 32 }
            ?: return null
        return match.name.removePrefix("${cleanId}_").removeSuffix(".enc")
    }

    fun getEncryptedSizeMb(context: Context, lectureId: String, qualityKey: String): Double {
        val f = encryptedFile(context, lectureId, qualityKey)
        return if (f.exists()) f.length() / (1024.0 * 1024.0) else 0.0
    }

    fun isDownloaded(context: Context, lectureId: String, qualityKey: String): Boolean {
        val f = encryptedFile(context, lectureId, qualityKey)
        return f.exists() && f.length() > IV_LENGTH + 32
    }

    fun deleteEncrypted(context: Context, lectureId: String) {
        val cleanId = lectureId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        vaultDir(context).listFiles()
            ?.filter { it.name.startsWith("${cleanId}_") }
            ?.forEach { runCatching { it.delete() } }
        clearTempPlayback(context, lectureId)
    }

    fun clearTempPlayback(context: Context, lectureId: String) {
        val cleanId = lectureId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        tempPlayDir(context).listFiles()
            ?.filter { it.name.startsWith("${cleanId}_") }
            ?.forEach { runCatching { it.delete() } }
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    suspend fun downloadAndEncrypt(
        context: Context,
        lectureId: String,
        qualityKey: String,
        sourceUrl: String,
        driveFileId: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val target = encryptedFile(context, lectureId, qualityKey)
        val partial = File(target.parentFile, "${target.name}.part")
        try {
            if (sourceUrl.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("لا يوجد رابط تحميل متاح لهذا الفيديو"))
            }

            val conn = openFollowingRedirects(sourceUrl, driveFileId)
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("تعذر التحميل (رمز $code)"))
                }
                val contentType = conn.contentType.orEmpty().lowercase()
                if (contentType.contains("text/html")) {
                    return@withContext Result.failure(
                        IllegalStateException("تأكد من ضبط صلاحية الملف في Google Drive إلى: أي شخص لديه الرابط")
                    )
                }

                val totalBytes = conn.contentLengthLong
                val secretKey = getOrCreateKey()
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                val iv = cipher.iv

                conn.inputStream.use { input ->
                    FileOutputStream(partial).use { rawOut ->
                        // Store random 12-byte GCM IV at start of encrypted blob
                        rawOut.write(iv)
                        CipherOutputStream(rawOut, cipher).use { encOut ->
                            val buffer = ByteArray(16 * 1024)
                            var copied = 0L
                            var lastPct = -1
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                encOut.write(buffer, 0, read)
                                copied += read
                                if (totalBytes > 0L) {
                                    val pct = ((copied * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        onProgress(pct)
                                    }
                                }
                            }
                            encOut.flush()
                        }
                    }
                }

                if (target.exists()) target.delete()
                if (!partial.renameTo(target)) {
                    partial.copyTo(target, overwrite = true)
                    partial.delete()
                }
                onProgress(100)
                Result.success(target)
            } finally {
                conn.disconnect()
            }
        } catch (e: CancellationException) {
            partial.delete()
            throw e
        } catch (e: Exception) {
            partial.delete()
            Result.failure(e)
        }
    }

    suspend fun decryptToTempPlayback(
        context: Context,
        lectureId: String,
        qualityKey: String
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val enc = encryptedFile(context, lectureId, qualityKey)
            if (!enc.exists() || enc.length() <= IV_LENGTH) {
                return@withContext Result.failure(IllegalStateException("الملف المشفر غير موجود"))
            }
            val cleanId = lectureId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val tempOut = File(tempPlayDir(context), "${cleanId}_${qualityKey}.mp4")

            val secretKey = getOrCreateKey()
            FileInputStream(enc).use { rawIn ->
                val iv = ByteArray(IV_LENGTH)
                val ivRead = rawIn.read(iv)
                if (ivRead != IV_LENGTH) {
                    return@withContext Result.failure(IllegalStateException("ملف مشفر تالف"))
                }
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(TAG_BITS, iv))
                CipherInputStream(rawIn, cipher).use { decIn ->
                    FileOutputStream(tempOut).use { out ->
                        decIn.copyTo(out, bufferSize = 16 * 1024)
                    }
                }
            }
            Result.success(tempOut)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun openFollowingRedirects(initialUrl: String, driveFileId: String): HttpURLConnection {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 20_000
                readTimeout = 45_000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android) SolidStateStudent/1.0")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) return openRaw(currentUrl)
                currentUrl = loc
                redirects++
                continue
            }
            // If Drive returned HTML confirmation page, extract confirm/uuid URL
            val type = conn.contentType.orEmpty().lowercase()
            if (code == 200 && type.contains("text/html") && driveFileId.isNotEmpty() && redirects < 4) {
                val html = runCatching {
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }.getOrDefault("")
                conn.disconnect()
                val uuidMatch = Regex("name=\"uuid\"\\s+value=\"([^\"]+)\"").find(html)
                if (uuidMatch != null) {
                    val uuid = uuidMatch.groupValues[1]
                    currentUrl = "https://drive.usercontent.google.com/download?id=$driveFileId&export=download&confirm=t&uuid=$uuid"
                    redirects++
                    continue
                }
                return openRaw(currentUrl)
            }
            return conn
        }
        return openRaw(currentUrl)
    }

    private fun openRaw(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 20_000
            readTimeout = 45_000
        }
}
