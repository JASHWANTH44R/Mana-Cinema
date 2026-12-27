package com.manacinema.app.data.repository

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.manacinema.app.core.UrlValidator
import com.manacinema.app.data.model.CatalogItem
import com.manacinema.app.data.model.ContentType
import com.manacinema.app.data.model.DownloadPolicyConfig
import com.manacinema.app.data.model.DownloadTaskRecord
import com.manacinema.app.data.model.StreamOption

class DownloadRepository(
    private val context: Context,
) {
    fun isDownloadAllowed(
        policy: DownloadPolicyConfig,
        item: CatalogItem,
        stream: StreamOption?,
    ): Boolean {
        if (!policy.enabled) return false
        if (policy.blockedSourceIds.contains(item.providerId)) return false
        val categoryAllowed = when (item.type) {
            ContentType.MOVIE -> policy.moviesEnabled
            ContentType.SERIES -> policy.seriesEnabled
            ContentType.ANIME -> policy.animeEnabled
            ContentType.LIVE_TV -> false
        }
        if (!categoryAllowed) return false
        if (stream != null) {
            return stream.downloadable && UrlValidator.isSafeHttpsUrl(stream.downloadUrl)
        }
        return item.downloadable
    }

    fun enqueueAuthorizedDownload(
        item: CatalogItem,
        stream: StreamOption,
        policy: DownloadPolicyConfig,
    ): Result<DownloadTaskRecord> {
        if (!isDownloadAllowed(policy, item, stream)) {
            return Result.failure(IllegalStateException("Downloads are disabled or not authorized for this item."))
        }
        val url = stream.downloadUrl
        if (!UrlValidator.isSafeHttpsUrl(url)) {
            return Result.failure(IllegalArgumentException("Invalid or insecure download URL."))
        }
        return try {
            val safeName = item.title.replace(Regex("[^a-zA-Z0-9._\\- ]"), "").trim().take(48).ifBlank { "mana_cinema" }
            val qualityTag = stream.quality.replace(Regex("[^a-zA-Z0-9]"), "").ifBlank { "hd" }
            val fileName = "${safeName}_${qualityTag}.mp4"
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(item.title)
                .setDescription("Mana Cinema • ${stream.quality.ifBlank { "Standard" }}")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                // Scoped app-private external files dir (requires zero broad storage permissions)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_MOVIES, fileName)

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = dm.enqueue(request)

            Result.success(
                DownloadTaskRecord(
                    canonicalId = item.canonicalId,
                    providerId = item.providerId,
                    title = item.title,
                    type = item.type.name,
                    quality = stream.quality.ifBlank { "Auto" },
                    fileSizeLabel = stream.fileSizeLabel,
                    status = "DOWNLOADING",
                    progressPercent = 5L,
                    downloadManagerId = downloadId,
                    localFileName = fileName,
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun cancelSystemDownload(downloadManagerId: Long) {
        if (downloadManagerId <= 0L) return
        try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.remove(downloadManagerId)
        } catch (_: Exception) {
        }
    }

    fun queryDownloadProgress(downloadManagerId: Long): Pair<String, Long>? {
        if (downloadManagerId <= 0L) return null
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val query = DownloadManager.Query().setFilterById(downloadManagerId)
            dm.query(query)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val downloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val dmStatus = if (statusIdx >= 0) cursor.getInt(statusIdx) else DownloadManager.STATUS_PENDING
                val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx) else 0L
                val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else -1L
                val percent = if (total > 0) ((downloaded * 100L) / total).coerceIn(0L, 100L) else 0L
                val mappedStatus = when (dmStatus) {
                    DownloadManager.STATUS_SUCCESSFUL -> "COMPLETED"
                    DownloadManager.STATUS_RUNNING -> "DOWNLOADING"
                    DownloadManager.STATUS_PAUSED -> "PAUSED"
                    DownloadManager.STATUS_FAILED -> "FAILED"
                    else -> "QUEUED"
                }
                mappedStatus to if (mappedStatus == "COMPLETED") 100L else percent
            }
        } catch (_: Exception) {
            null
        }
    }
}
