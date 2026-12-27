package com.example.data.api

import com.example.data.model.AdapterType
import com.example.data.model.CatalogDetails
import com.example.data.model.CatalogItem
import com.example.data.model.EpisodeInfo
import com.example.data.model.HomeFeed
import com.example.data.model.StreamOption

data class AdapterHealthResult(
    val ok: Boolean,
    val httpCode: Int,
    val latencyMs: Long,
    val summary: String,
    val schemaVerified: Boolean,
)

interface CatalogueProviderAdapter {
    val providerId: String
    val displayName: String
    val adapterType: AdapterType
    val baseUrl: String

    suspend fun fetchHome(): Result<HomeFeed>
    suspend fun fetchOttCatalog(slug: String): Result<List<CatalogItem>>
    suspend fun fetchDetails(contentUrl: String, fallbackItem: CatalogItem? = null): Result<CatalogDetails>
    suspend fun fetchEpisodes(contentUrl: String, season: String): Result<List<EpisodeInfo>>
    suspend fun fetchStreams(contentUrl: String, episodeId: String): Result<List<StreamOption>>
    suspend fun search(query: String): Result<List<CatalogItem>>
    suspend fun healthCheck(): AdapterHealthResult
}
