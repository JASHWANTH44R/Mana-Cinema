package com.manacinema.app.data.model

import androidx.annotation.Keep
import java.util.Locale

enum class ContentType(val label: String) {
    MOVIE("Movie"),
    SERIES("Series"),
    ANIME("Anime"),
    LIVE_TV("Live TV");

    companion object {
        fun fromRaw(raw: String?): ContentType {
            val v = raw.orEmpty().lowercase(Locale.US)
            return when {
                v.contains("anime") -> ANIME
                v.contains("live") -> LIVE_TV
                v.contains("series") || v.contains("show") || v.contains("tv") || v.contains("season") || v.contains("episode") -> SERIES
                else -> MOVIE
            }
        }
    }
}

enum class AdapterType(val label: String) {
    CINEDHEU("CineDheu / MovieLinkBD"),
    MOVIEBOX("MovieBox Compatible"),
    CUSTOM_REST("Custom HTTPS REST");

    companion object {
        fun fromRaw(raw: String?): AdapterType {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CUSTOM_REST
        }
    }
}

@Keep
data class CatalogItem(
    val canonicalId: String,
    val providerId: String,
    val providerContentId: String,
    val contentUrl: String,
    val sourceName: String,
    val title: String,
    val type: ContentType = ContentType.MOVIE,
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val year: String = "",
    val genres: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val quality: String = "",
    val rating: String = "",
    val synopsis: String = "",
    val runtime: String = "",
    val certification: String = "",
    val uploadTime: String = "",
    val views: String = "",
    val seasonTag: String = "",
    val episodeTag: String = "",
    val pinned: Boolean = false,
    val tmdbId: String? = null,
    val visibilityStatus: String = "PUBLISHED",
    val downloadable: Boolean = false,
    val provenanceSources: List<String> = emptyList(),
)

@Keep
data class CastMember(
    val name: String,
    val role: String = "",
    val imageUrl: String = "",
)

@Keep
data class EpisodeInfo(
    val episodeId: String,
    val title: String,
    val episodeNumber: String = "",
    val seasonNumber: String = "1",
    val thumbnailUrl: String = "",
    val duration: String = "",
    val contentUrl: String = "",
    val downloadable: Boolean = false,
)

@Keep
data class SeasonInfo(
    val seasonNumber: String,
    val label: String,
    val episodes: List<EpisodeInfo> = emptyList(),
)

@Keep
data class StreamOption(
    val server: String,
    val language: String = "",
    val quality: String = "",
    val type: String = "",
    val url: String = "",
    val externalAudio: String = "",
    val subtitles: String = "",
    val downloadable: Boolean = false,
    val downloadUrl: String = "",
    val fileSizeLabel: String = "",
)

@Keep
data class CatalogDetails(
    val item: CatalogItem,
    val releaseDate: String = "",
    val director: String = "",
    val studios: List<String> = emptyList(),
    val communityVerdict: String = "",
    val cast: List<CastMember> = emptyList(),
    val screenshots: List<String> = emptyList(),
    val seasons: List<SeasonInfo> = emptyList(),
    val relatedItems: List<CatalogItem> = emptyList(),
    val trailerUrl: String = "",
    val streams: List<StreamOption> = emptyList(),
)

@Keep
data class OttPlatform(
    val slug: String,
    val name: String,
    val imageUrl: String = "",
    val providerId: String = "",
)

@Keep
data class HomeSection(
    val id: String,
    val title: String,
    val items: List<CatalogItem>,
    val ranked: Boolean = false,
)

@Keep
data class SourceDiagnostic(
    val sourceId: String,
    val sourceName: String,
    val ok: Boolean,
    val latencyMs: Long,
    val itemCount: Int,
    val message: String,
)

@Keep
data class HomeFeed(
    val featured: List<CatalogItem> = emptyList(),
    val ottPlatforms: List<OttPlatform> = emptyList(),
    val sections: List<HomeSection> = emptyList(),
    val allItems: List<CatalogItem> = emptyList(),
    val genres: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val diagnostics: List<SourceDiagnostic> = emptyList(),
    val isPartialFailure: Boolean = false,
)

object CanonicalIdBuilder {
    fun build(
        tmdbId: String?,
        title: String,
        year: String,
        type: ContentType,
        providerId: String,
    ): String {
        val cleanTmdb = tmdbId?.trim().orEmpty()
        if (cleanTmdb.isNotEmpty() && cleanTmdb.all { it.isDigit() }) {
            return "tmdb_$cleanTmdb"
        }
        val normTitle = title.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
        val normYear = year.filter { it.isDigit() }.take(4)
        val normProvider = providerId.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").take(18)
        return listOf(normTitle, normYear, type.name.lowercase(Locale.US), normProvider)
            .filter { it.isNotEmpty() }
            .joinToString("_")
            .ifBlank { "item_${providerId.hashCode().toUInt()}" }
    }
}
