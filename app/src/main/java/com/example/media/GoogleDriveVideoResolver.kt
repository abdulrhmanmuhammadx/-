package com.example.media

import com.example.data.Lecture

data class VideoQualityOption(
    val key: String,
    val label: String,
    val rawUrl: String,
    val resolved: ResolvedDriveVideo
)

data class ResolvedDriveVideo(
    val rawInput: String,
    val driveFileId: String,
    val directStreamUrl: String,
    val embedPreviewUrl: String,
    val externalUrl: String,
    val isGoogleDrive: Boolean
) {
    val hasAnySource: Boolean get() = directStreamUrl.isNotBlank() || embedPreviewUrl.isNotBlank() || externalUrl.isNotBlank()
}

object GoogleDriveVideoResolver {
    private val driveFilePathRegex = Regex("/file/d/([a-zA-Z0-9_-]{15,60})")
    private val driveIdParamRegex = Regex("[?&]id=([a-zA-Z0-9_-]{15,60})")
    private val bareDriveIdRegex = Regex("^[a-zA-Z0-9_-]{20,60}$")

    fun extractDriveFileId(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        driveFilePathRegex.find(trimmed)?.let { return it.groupValues[1] }
        if (trimmed.contains("drive.google.com") || trimmed.contains("drive.usercontent.google.com")) {
            driveIdParamRegex.find(trimmed)?.let { return it.groupValues[1] }
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://") && bareDriveIdRegex.matches(trimmed)) {
            return trimmed
        }
        return ""
    }

    fun resolve(videoInput: String?): ResolvedDriveVideo {
        val raw = videoInput?.trim().orEmpty()
        if (raw.isEmpty()) {
            return ResolvedDriveVideo("", "", "", "", "", false)
        }

        val fileId = extractDriveFileId(raw)
        if (fileId.isNotEmpty()) {
            return ResolvedDriveVideo(
                rawInput = raw,
                driveFileId = fileId,
                directStreamUrl = "https://drive.usercontent.google.com/download?id=$fileId&export=download&confirm=t",
                embedPreviewUrl = "https://drive.google.com/file/d/$fileId/preview",
                externalUrl = "https://drive.google.com/file/d/$fileId/view",
                isGoogleDrive = true
            )
        }

        if (raw.startsWith("https://")) {
            val lower = raw.lowercase().substringBefore('?')
            val direct = lower.endsWith(".mp4") || lower.endsWith(".m3u8") || lower.endsWith(".webm") || lower.endsWith(".mov")
            return ResolvedDriveVideo(
                rawInput = raw,
                driveFileId = "",
                directStreamUrl = if (direct) raw else "",
                embedPreviewUrl = "",
                externalUrl = raw,
                isGoogleDrive = false
            )
        }

        return ResolvedDriveVideo(raw, "", "", "", "", false)
    }

    fun buildQualityOptions(lecture: Lecture): List<VideoQualityOption> {
        val candidates = listOf(
            Triple("1080p", "1080p (عالية)", lecture.driveUrl),
            Triple("720p", "720p (متوسطة)", lecture.driveUrl720),
            Triple("480p", "480p (اقتصادية)", lecture.driveUrl480),
            Triple("360p", "360p (خفيفة)", lecture.driveUrl360)
        )
        return candidates.mapNotNull { (key, label, url) ->
            val resolved = resolve(url)
            if (resolved.hasAnySource) VideoQualityOption(key, label, url.trim(), resolved) else null
        }
    }
}
