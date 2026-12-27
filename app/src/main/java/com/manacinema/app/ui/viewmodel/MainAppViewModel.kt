package com.manacinema.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manacinema.app.core.UiState
import com.manacinema.app.data.api.AdapterHealthResult
import com.manacinema.app.data.api.CatalogueAggregatorRepository
import com.manacinema.app.data.model.ApiHealthCheckRecord
import com.manacinema.app.data.model.ApiSourceConfig
import com.manacinema.app.data.model.AppConfig
import com.manacinema.app.data.model.AppNotificationRecord
import com.manacinema.app.data.model.AuditLogEntry
import com.manacinema.app.data.model.CatalogDetails
import com.manacinema.app.data.model.CatalogItem
import com.manacinema.app.data.model.ContentType
import com.manacinema.app.data.model.DownloadPolicyConfig
import com.manacinema.app.data.model.DownloadTaskRecord
import com.manacinema.app.data.model.EpisodeInfo
import com.manacinema.app.data.model.HomeFeed
import com.manacinema.app.data.model.SourceDiagnostic
import com.manacinema.app.data.model.StreamOption
import com.manacinema.app.data.model.UserProfile
import com.manacinema.app.data.model.VisibilityOverride
import com.manacinema.app.data.model.VisibilityPolicy
import com.manacinema.app.data.model.WatchProgressEntry
import com.manacinema.app.data.model.WatchlistEntry
import com.manacinema.app.data.repository.DownloadRepository
import com.manacinema.app.data.repository.FirestoreRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val TAG = "MainAppVM"

class MainAppViewModel(
    private val currentUser: FirebaseUser,
    private val firestoreRepo: FirestoreRepository,
    private val aggregatorRepo: CatalogueAggregatorRepository,
    private val downloadRepo: DownloadRepository,
) : ViewModel() {

    val uid: String = currentUser.uid

    private val _isAdminVerified = MutableStateFlow(
        FirestoreRepository.isVerifiedBootstrapAdmin(currentUser)
    )
    val isAdminVerified: StateFlow<Boolean> = _isAdminVerified.asStateFlow()

    private val _adminCheckDetail = MutableStateFlow(
        if (_isAdminVerified.value) "Verified via bootstrap admin account." else "Checking admin access..."
    )
    val adminCheckDetail: StateFlow<String> = _adminCheckDetail.asStateFlow()

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _apiSources = MutableStateFlow<List<ApiSourceConfig>>(emptyList())
    val apiSources: StateFlow<List<ApiSourceConfig>> = _apiSources.asStateFlow()

    private val _visibilityPolicy = MutableStateFlow(VisibilityPolicy(id = "global"))
    val visibilityPolicy: StateFlow<VisibilityPolicy> = _visibilityPolicy.asStateFlow()

    private val _visibilityOverrides = MutableStateFlow<List<VisibilityOverride>>(emptyList())
    val visibilityOverrides: StateFlow<List<VisibilityOverride>> = _visibilityOverrides.asStateFlow()

    private val _downloadPolicy = MutableStateFlow(DownloadPolicyConfig(id = "global"))
    val downloadPolicy: StateFlow<DownloadPolicyConfig> = _downloadPolicy.asStateFlow()

    private val _appConfig = MutableStateFlow(AppConfig(id = "global"))
    val appConfig: StateFlow<AppConfig> = _appConfig.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotificationRecord>>(emptyList())
    val notifications: StateFlow<List<AppNotificationRecord>> = _notifications.asStateFlow()

    private val _watchlist = MutableStateFlow<List<WatchlistEntry>>(emptyList())
    val watchlist: StateFlow<List<WatchlistEntry>> = _watchlist.asStateFlow()

    private val _watchProgress = MutableStateFlow<List<WatchProgressEntry>>(emptyList())
    val watchProgress: StateFlow<List<WatchProgressEntry>> = _watchProgress.asStateFlow()

    private val _downloads = MutableStateFlow<List<DownloadTaskRecord>>(emptyList())
    val downloads: StateFlow<List<DownloadTaskRecord>> = _downloads.asStateFlow()

    // Admin-only collections (subscribed ONLY after server verification)
    private val _allUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val allUsers: StateFlow<List<UserProfile>> = _allUsers.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    private val _healthChecks = MutableStateFlow<List<ApiHealthCheckRecord>>(emptyList())
    val healthChecks: StateFlow<List<ApiHealthCheckRecord>> = _healthChecks.asStateFlow()

    // Catalogue states
    private val _homeFeedState = MutableStateFlow<UiState<HomeFeed>>(UiState.Loading)
    val homeFeedState: StateFlow<UiState<HomeFeed>> = _homeFeedState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<UiState<List<CatalogItem>>>(UiState.Success(emptyList()))
    val searchState: StateFlow<UiState<List<CatalogItem>>> = _searchState.asStateFlow()

    private val _searchDiagnostics = MutableStateFlow<List<SourceDiagnostic>>(emptyList())
    val searchDiagnostics: StateFlow<List<SourceDiagnostic>> = _searchDiagnostics.asStateFlow()

    private val _ottTitle = MutableStateFlow("")
    val ottTitle: StateFlow<String> = _ottTitle.asStateFlow()

    private val _ottState = MutableStateFlow<UiState<List<CatalogItem>>>(UiState.Success(emptyList()))
    val ottState: StateFlow<UiState<List<CatalogItem>>> = _ottState.asStateFlow()

    private val _selectedItem = MutableStateFlow<CatalogItem?>(null)
    val selectedItem: StateFlow<CatalogItem?> = _selectedItem.asStateFlow()

    private val _detailsState = MutableStateFlow<UiState<CatalogDetails>>(UiState.Loading)
    val detailsState: StateFlow<UiState<CatalogDetails>> = _detailsState.asStateFlow()

    private val _selectedSeasonEpisodes = MutableStateFlow<List<EpisodeInfo>>(emptyList())
    val selectedSeasonEpisodes: StateFlow<List<EpisodeInfo>> = _selectedSeasonEpisodes.asStateFlow()

    private val _episodeStreams = MutableStateFlow<List<StreamOption>>(emptyList())
    val episodeStreams: StateFlow<List<StreamOption>> = _episodeStreams.asStateFlow()

    private val _isLoadingStreams = MutableStateFlow(false)
    val isLoadingStreams: StateFlow<Boolean> = _isLoadingStreams.asStateFlow()

    private val _showProvenance = MutableStateFlow(false)
    val showProvenance: StateFlow<Boolean> = _showProvenance.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _testingSourceIds = MutableStateFlow<Set<String>>(emptySet())
    val testingSourceIds: StateFlow<Set<String>> = _testingSourceIds.asStateFlow()

    private var searchJob: Job? = null
    private var adminJobsStarted = false

    init {
        bootstrap()
    }

    private fun bootstrap() {
        if (_isAdminVerified.value) {
            startAdminStreams()
        }
        viewModelScope.launch {
            firestoreRepo.ensureUserProfile(currentUser)
        }
        viewModelScope.launch {
            val result = firestoreRepo.verifyAdminStatus(currentUser, forceRefreshToken = false)
            _adminCheckDetail.value = result.detail
            if (result.isAdmin) {
                _isAdminVerified.value = true
                startAdminStreams()
            }
        }
        firestoreRepo.observeAdminDocExists(uid).collectSafely("adminDoc") { exists ->
            if (exists) {
                _isAdminVerified.value = true
                _adminCheckDetail.value = "Verified via /admins/$uid."
                startAdminStreams()
            }
        }
        startUserStreams()
        refreshHomeFeed()
    }

    fun recheckAdminAccess() {
        viewModelScope.launch {
            _adminCheckDetail.value = "Checking admin access..."
            val result = firestoreRepo.verifyAdminStatus(currentUser, forceRefreshToken = true)
            _adminCheckDetail.value = result.detail
            if (result.isAdmin) {
                _isAdminVerified.value = true
                startAdminStreams()
                emitMessage("Admin Console unlocked.")
            } else {
                emitMessage(result.detail)
            }
        }
    }

    private fun <T> Flow<T>.collectSafely(label: String, onValue: (T) -> Unit) {
        viewModelScope.launch {
            this@collectSafely
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Stream $label error: ${(firestoreError ?: error).message}")
                }
                .collectLatest { value -> onValue(value) }
        }
    }

    private fun startUserStreams() {
        firestoreRepo.observeUserProfile(uid).collectSafely("profile") { _userProfile.value = it }
        firestoreRepo.observeApiSources(uid).collectSafely("apiSources") { sources ->
            val changed = sources != _apiSources.value
            _apiSources.value = sources
            if (changed) refreshHomeFeed(silent = _homeFeedState.value is UiState.Success)
        }
        firestoreRepo.observeVisibilityPolicy(uid).collectSafely("visibilityPolicy") { policy ->
            val changed = policy.generation != _visibilityPolicy.value.generation ||
                policy.globalHidden != _visibilityPolicy.value.globalHidden ||
                policy.hiddenCategories != _visibilityPolicy.value.hiddenCategories
            _visibilityPolicy.value = policy
            if (changed) refreshHomeFeed(silent = _homeFeedState.value is UiState.Success)
        }
        firestoreRepo.observeVisibilityOverrides(uid).collectSafely("overrides") { list ->
            val changed = list != _visibilityOverrides.value
            _visibilityOverrides.value = list
            if (changed && _homeFeedState.value is UiState.Success) refreshHomeFeed(silent = true)
        }
        firestoreRepo.observeDownloadPolicy(uid).collectSafely("downloadPolicy") { _downloadPolicy.value = it }
        firestoreRepo.observeAppConfig(uid).collectSafely("appConfig") { _appConfig.value = it }
        firestoreRepo.observeNotifications(uid).collectSafely("notifications") { _notifications.value = it }
        firestoreRepo.observeWatchlist(uid).collectSafely("watchlist") { _watchlist.value = it }
        firestoreRepo.observeWatchProgress(uid).collectSafely("watchProgress") { _watchProgress.value = it }
        firestoreRepo.observeDownloads(uid).collectSafely("downloads") { _downloads.value = it }
    }

    private fun startAdminStreams() {
        if (adminJobsStarted) return
        adminJobsStarted = true
        firestoreRepo.observeAllUsers(uid).collectSafely("allUsers") { _allUsers.value = it }
        firestoreRepo.observeAuditLogs(uid).collectSafely("auditLogs") { _auditLogs.value = it }
        firestoreRepo.observeHealthChecks(uid).collectSafely("healthChecks") { _healthChecks.value = it }
    }

    fun setAdminMode(enabled: Boolean) {
        if (enabled && !_isAdminVerified.value) {
            emitMessage("Admin access requires server-verified privileges.")
            return
        }
        _isAdminMode.value = enabled
    }

    fun toggleShowProvenance() {
        _showProvenance.value = !_showProvenance.value
    }

    fun effectiveApiSources(): List<ApiSourceConfig> = aggregatorRepo.effectiveSources(_apiSources.value)

    fun isDownloadAllowed(item: CatalogItem, stream: StreamOption? = null): Boolean {
        return downloadRepo.isDownloadAllowed(_downloadPolicy.value, item, stream)
    }

    fun isInWatchlist(canonicalId: String): Boolean {
        return _watchlist.value.any { it.canonicalId == canonicalId }
    }

    fun catalogContextSummary(): String {
        val feed = (_homeFeedState.value as? UiState.Success)?.data ?: return ""
        return feed.allItems.take(15).joinToString("; ") { item ->
            "${item.title} (${item.type.label}${if (item.year.isNotBlank()) ", ${item.year}" else ""})"
        }
    }

    fun refreshHomeFeed(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _homeFeedState.value = UiState.Loading
            try {
                val overrideMap = _visibilityOverrides.value.associateBy { it.canonicalKey }
                val feed = aggregatorRepo.fetchUnifiedHome(
                    configuredSources = _apiSources.value,
                    policy = _visibilityPolicy.value,
                    overrides = overrideMap,
                )
                if (feed.allItems.isEmpty() && feed.diagnostics.any { !it.ok } && !silent) {
                    val reason = feed.diagnostics.firstOrNull { !it.ok }?.message ?: "Unable to load catalogue"
                    _homeFeedState.value = UiState.Error(reason)
                } else {
                    _homeFeedState.value = UiState.Success(feed)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!silent) {
                    _homeFeedState.value = UiState.Error(e.localizedMessage ?: "Failed to load catalogue.")
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchState.value = UiState.Success(emptyList())
            _searchDiagnostics.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            delay(380L)
            _searchState.value = UiState.Loading
            try {
                val overrideMap = _visibilityOverrides.value.associateBy { it.canonicalKey }
                val (items, diags) = aggregatorRepo.searchUnified(
                    query = query.trim(),
                    configuredSources = _apiSources.value,
                    policy = _visibilityPolicy.value,
                    overrides = overrideMap,
                )
                _searchDiagnostics.value = diags
                if (items.isEmpty() && diags.isNotEmpty() && diags.all { !it.ok }) {
                    _searchState.value = UiState.Error(diags.first().message)
                } else {
                    _searchState.value = UiState.Success(items)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _searchState.value = UiState.Error(e.localizedMessage ?: "Search failed.")
            }
        }
    }

    fun openOttFilter(slug: String, name: String) {
        _ottTitle.value = name
        viewModelScope.launch {
            _ottState.value = UiState.Loading
            val overrideMap = _visibilityOverrides.value.associateBy { it.canonicalKey }
            aggregatorRepo.fetchOttCatalog(slug, _apiSources.value, _visibilityPolicy.value, overrideMap)
                .onSuccess { list -> _ottState.value = UiState.Success(list) }
                .onFailure { err -> _ottState.value = UiState.Error(err.localizedMessage ?: "Unable to load $name.") }
        }
    }

    fun openItemDetails(item: CatalogItem) {
        _selectedItem.value = item
        _selectedSeasonEpisodes.value = emptyList()
        _episodeStreams.value = emptyList()
        _detailsState.value = UiState.Loading
        viewModelScope.launch {
            val overrideMap = _visibilityOverrides.value.associateBy { it.canonicalKey }
            if (item.contentUrl.isBlank()) {
                _detailsState.value = UiState.Success(CatalogDetails(item = item))
                return@launch
            }
            aggregatorRepo.fetchDetails(item, _apiSources.value, _visibilityPolicy.value, overrideMap)
                .onSuccess { details ->
                    _detailsState.value = UiState.Success(details)
                    _selectedSeasonEpisodes.value = details.seasons.firstOrNull()?.episodes.orEmpty()
                    _episodeStreams.value = details.streams
                }
                .onFailure { err ->
                    // Show rich fallback from catalog item metadata with clear error note instead of blank screen
                    _detailsState.value = UiState.Error(err.localizedMessage ?: "Provider details unavailable.")
                }
        }
    }

    fun loadEpisodesForSeason(item: CatalogItem, season: String) {
        viewModelScope.launch {
            aggregatorRepo.fetchEpisodes(item, season, _apiSources.value)
                .onSuccess { eps -> _selectedSeasonEpisodes.value = eps }
                .onFailure { err -> emitMessage("Failed to load season $season: ${err.localizedMessage}") }
        }
    }

    fun loadStreamsForEpisode(item: CatalogItem, episodeId: String) {
        viewModelScope.launch {
            _isLoadingStreams.value = true
            aggregatorRepo.fetchStreams(item, episodeId, _apiSources.value)
                .onSuccess { streams ->
                    _episodeStreams.value = streams
                    if (streams.isEmpty()) emitMessage("No authorized streams returned by provider.")
                }
                .onFailure { err -> emitMessage("Stream lookup failed: ${err.localizedMessage}") }
            _isLoadingStreams.value = false
        }
    }

    fun toggleWatchlist(item: CatalogItem) {
        val saved = isInWatchlist(item.canonicalId)
        viewModelScope.launch {
            firestoreRepo.toggleWatchlist(uid, item, saved)
                .onSuccess { nowSaved ->
                    emitMessage(if (nowSaved) "Added to My List" else "Removed from My List")
                }
                .onFailure { emitMessage("Could not update My List: ${it.localizedMessage}") }
        }
    }

    fun recordPlaybackStart(item: CatalogItem, episodeTag: String = "") {
        viewModelScope.launch {
            firestoreRepo.saveWatchProgress(uid, item, episodeTag, percent = 12)
        }
    }

    fun startAuthorizedDownload(item: CatalogItem, stream: StreamOption) {
        val result = downloadRepo.enqueueAuthorizedDownload(item, stream, _downloadPolicy.value)
        result.onSuccess { record ->
            viewModelScope.launch {
                firestoreRepo.upsertDownloadTask(uid, "${item.canonicalId}_${stream.quality}", record)
                emitMessage("Download queued: ${item.title}")
            }
        }.onFailure { err ->
            emitMessage(err.message ?: "Download unavailable.")
        }
    }

    fun refreshDownloadStatuses() {
        viewModelScope.launch {
            _downloads.value.forEach { task ->
                if (task.downloadManagerId > 0L && task.status in listOf("QUEUED", "DOWNLOADING", "PAUSED")) {
                    val progress = downloadRepo.queryDownloadProgress(task.downloadManagerId)
                    if (progress != null && (progress.first != task.status || progress.second != task.progressPercent)) {
                        firestoreRepo.upsertDownloadTask(
                            uid,
                            task.id,
                            task.copy(status = progress.first, progressPercent = progress.second),
                        )
                    }
                }
            }
        }
    }

    fun removeDownload(task: DownloadTaskRecord) {
        downloadRepo.cancelSystemDownload(task.downloadManagerId)
        viewModelScope.launch {
            firestoreRepo.deleteDownloadTask(uid, task.id)
                .onSuccess { emitMessage("Removed download: ${task.title}") }
        }
    }

    fun savePreferences(displayName: String, preferredLanguage: String, notificationsEnabled: Boolean) {
        viewModelScope.launch {
            firestoreRepo.updateUserPreferences(uid, displayName, preferredLanguage, notificationsEnabled)
                .onSuccess { emitMessage("Preferences saved.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save preferences.") }
        }
    }

    // --- Admin Actions ---
    fun saveApiSource(source: ApiSourceConfig, isNew: Boolean) {
        viewModelScope.launch {
            firestoreRepo.saveApiSource(source, isNew)
                .onSuccess { emitMessage("Saved API source: ${source.name}") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save API source.") }
        }
    }

    fun deleteApiSource(source: ApiSourceConfig) {
        viewModelScope.launch {
            firestoreRepo.deleteApiSource(source.id, source.name)
                .onSuccess { emitMessage("Deleted ${source.name}") }
                .onFailure { emitMessage(it.localizedMessage ?: "Delete failed.") }
        }
    }

    fun testApiSource(source: ApiSourceConfig, onComplete: ((AdapterHealthResult) -> Unit)? = null) {
        viewModelScope.launch {
            _testingSourceIds.value = _testingSourceIds.value + source.id
            val result = aggregatorRepo.testSource(source)
            _testingSourceIds.value = _testingSourceIds.value - source.id
            firestoreRepo.recordApiHealthCheck(
                sourceId = source.id,
                sourceName = source.name,
                ok = result.ok,
                httpCode = result.httpCode,
                latencyMs = result.latencyMs,
                summary = result.summary,
            )
            emitMessage("${source.name}: ${result.summary}")
            onComplete?.invoke(result)
        }
    }

    fun applyBulkVisibility(globalHidden: Boolean, hiddenCategories: List<String>, label: String) {
        viewModelScope.launch {
            val nextGen = _visibilityPolicy.value.generation + 1L
            val nextPolicy = _visibilityPolicy.value.copy(
                globalHidden = globalHidden,
                hiddenCategories = hiddenCategories,
                generation = nextGen,
            )
            firestoreRepo.saveVisibilityPolicy(nextPolicy, label)
                .onSuccess { emitMessage("Visibility policy updated (gen $nextGen).") }
                .onFailure { emitMessage(it.localizedMessage ?: "Policy update failed.") }
        }
    }

    fun saveContentOverride(item: VisibilityOverride) {
        viewModelScope.launch {
            val withGen = item.copy(policyGeneration = _visibilityPolicy.value.generation)
            firestoreRepo.saveVisibilityOverride(withGen)
                .onSuccess { emitMessage("Updated ${item.title} (${item.status})") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save content item.") }
        }
    }

    fun saveDownloadPolicy(policy: DownloadPolicyConfig) {
        viewModelScope.launch {
            firestoreRepo.saveDownloadPolicy(policy)
                .onSuccess { emitMessage("Download policy saved & synced.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save download policy.") }
        }
    }

    fun saveAppConfig(config: AppConfig) {
        viewModelScope.launch {
            firestoreRepo.saveAppConfig(config)
                .onSuccess { emitMessage("App configuration saved.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save app config.") }
        }
    }

    fun updateUserStatus(targetUid: String, status: String, membership: String) {
        viewModelScope.launch {
            firestoreRepo.updateUserStatusAdmin(targetUid, status, membership)
                .onSuccess { emitMessage("Updated user status to $status.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to update user.") }
        }
    }

    fun sendNotification(title: String, message: String, audience: String, scheduledFor: String) {
        viewModelScope.launch {
            firestoreRepo.publishNotification(title, message, audience, scheduledFor)
                .onSuccess { emitMessage("Notification published to $audience.") }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to publish notification.") }
        }
    }

    fun itemsByType(type: ContentType): List<CatalogItem> {
        val feed = (_homeFeedState.value as? UiState.Success)?.data ?: return emptyList()
        return feed.allItems.filter { it.type == type }
    }

    fun emitMessage(msg: String) {
        _snackbarEvents.tryEmit(msg)
    }
}
