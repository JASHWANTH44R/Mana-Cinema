package com.manacinema.app.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val role: String = "USER",
    val status: String = "ACTIVE",
    val membership: String = "FREE",
    val preferredLanguage: String = "English",
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ApiSourceConfig(
    @DocumentId val id: String = "",
    val name: String = "",
    val adapterType: String = AdapterType.CUSTOM_REST.name,
    val baseUrl: String = "",
    val enabled: Boolean = true,
    val priority: Long = 10L,
    val categories: List<String> = listOf("MOVIES", "SERIES"),
    val healthStatus: String = "UNKNOWN",
    val lastLatencyMs: Long = 0L,
    val lastError: String = "",
    val lastCheckedAt: Timestamp? = null,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VisibilityPolicy(
    @DocumentId val id: String = "",
    val globalHidden: Boolean = false,
    val hiddenCategories: List<String> = emptyList(),
    val generation: Long = 1L,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VisibilityOverride(
    @DocumentId val id: String = "",
    val canonicalKey: String = "",
    val providerId: String = "",
    val contentUrl: String = "",
    val title: String = "",
    val type: String = ContentType.MOVIE.name,
    val status: String = "PUBLISHED", // PUBLISHED | HIDDEN | DRAFT
    val policyGeneration: Long = 1L,
    val featured: Boolean = false,
    val customPosterUrl: String = "",
    val customBackdropUrl: String = "",
    val customSynopsis: String = "",
    val customQuality: String = "",
    val customLanguage: String = "",
    val genres: List<String> = emptyList(),
    val downloadable: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DownloadPolicyConfig(
    @DocumentId val id: String = "",
    val enabled: Boolean = true,
    val moviesEnabled: Boolean = true,
    val seriesEnabled: Boolean = true,
    val animeEnabled: Boolean = true,
    val maxConcurrent: Long = 3L,
    val maxFileSizeGb: Long = 5L,
    val blockedSourceIds: List<String> = emptyList(),
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val latestVersion: String = "1.0.0",
    val minSupportedVersion: String = "1.0.0",
    val forceUpdate: Boolean = false,
    val updateMessage: String = "",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "Scheduled maintenance in progress. Please check back shortly.",
    val scheduledDowntime: String = "",
    val timezone: String = "UTC",
    val statusMessage: String = "All services operational",
    val releaseRepoUrl: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WatchlistEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val canonicalId: String = "",
    val providerId: String = "",
    val contentUrl: String = "",
    val title: String = "",
    val type: String = ContentType.MOVIE.name,
    val posterUrl: String = "",
    val year: String = "",
    val rating: String = "",
    val quality: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WatchProgressEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val canonicalId: String = "",
    val providerId: String = "",
    val contentUrl: String = "",
    val title: String = "",
    val type: String = ContentType.MOVIE.name,
    val posterUrl: String = "",
    val episodeTag: String = "",
    val progressPercent: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DownloadTaskRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val canonicalId: String = "",
    val providerId: String = "",
    val title: String = "",
    val type: String = ContentType.MOVIE.name,
    val quality: String = "",
    val fileSizeLabel: String = "",
    val status: String = "QUEUED", // QUEUED | DOWNLOADING | PAUSED | COMPLETED | FAILED | CANCELLED
    val progressPercent: Long = 0L,
    val downloadManagerId: Long = -1L,
    val localFileName: String = "",
    val errorMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotificationRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val audience: String = "ALL", // ALL | FREE | PREMIUM
    val scheduledFor: String = "",
    val status: String = "SENT", // SENT | SCHEDULED
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val target: String = "",
    val outcome: String = "SUCCESS", // SUCCESS | DENIED | FAILED
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ApiHealthCheckRecord(
    @DocumentId val id: String = "",
    val sourceId: String = "",
    val sourceName: String = "",
    val status: String = "UNKNOWN", // ONLINE | DEGRADED | OFFLINE
    val httpCode: Long = 0L,
    val latencyMs: Long = 0L,
    val summary: String = "",
    val checkedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
