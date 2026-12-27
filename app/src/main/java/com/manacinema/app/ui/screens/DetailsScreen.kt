package com.manacinema.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.manacinema.app.core.UiState
import com.manacinema.app.core.UrlValidator
import com.manacinema.app.data.model.CatalogDetails
import com.manacinema.app.data.model.CatalogItem
import com.manacinema.app.data.model.EpisodeInfo
import com.manacinema.app.data.model.StreamOption
import com.manacinema.app.ui.components.ManaBrandLogo
import com.manacinema.app.ui.components.ManaErrorState
import com.manacinema.app.ui.components.PosterCard
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaHighlightCyan
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSuccess
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaSurfaceElevated
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary
import com.manacinema.app.ui.theme.ManaWarning

private enum class DetailsTab(val label: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Rounded.Info),
    EPISODES("Episodes", Icons.Rounded.Layers),
    CAST("Cast & Crew", Icons.Rounded.People),
    RELATED("More Like This", Icons.Rounded.Widgets),
}

@Composable
fun DetailsScreen(
    fallbackItem: CatalogItem,
    detailsState: UiState<CatalogDetails>,
    seasonEpisodes: List<EpisodeInfo>,
    streams: List<StreamOption>,
    isLoadingStreams: Boolean,
    isInWatchlist: Boolean,
    isDownloadAllowed: Boolean,
    onBack: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleWatchlist: (CatalogItem) -> Unit,
    onSeasonSelected: (CatalogItem, String) -> Unit,
    onEpisodePlay: (CatalogItem, EpisodeInfo) -> Unit,
    onPlayStream: (CatalogItem, StreamOption) -> Unit,
    onDownloadStream: (CatalogItem, StreamOption) -> Unit,
    onRelatedClick: (CatalogItem) -> Unit,
    onRetry: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val details = (detailsState as? UiState.Success)?.data
    val item = details?.item ?: fallbackItem

    var activeTab by remember { mutableStateOf(DetailsTab.OVERVIEW) }
    var synopsisExpanded by remember { mutableStateOf(false) }
    var selectedSeason by remember(details) {
        mutableStateOf(details?.seasons?.firstOrNull()?.seasonNumber ?: "1")
    }

    val openSafeUrl: (String) -> Unit = { rawUrl ->
        if (UrlValidator.isSafeExternalUrl(rawUrl)) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)))
            } catch (_: Exception) {
                onMessage("No compatible player or browser found for this URL.")
            }
        } else {
            onMessage("Blocked insecure or unsupported playback link.")
        }
    }

    val shareItem: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, "Watch ${item.title} on Mana Cinema!")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share ${item.title}"))
    }

    val downloadableStreams = streams.filter { isDownloadAllowed && it.downloadable && UrlValidator.isSafeHttpsUrl(it.downloadUrl) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ManaBackground),
        contentPadding = PaddingValues(bottom = 48.dp),
    ) {
        // Hero Header matching Details reference
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
            ) {
                val heroImg = item.backdropUrl.ifBlank { item.posterUrl }
                if (heroImg.isNotBlank()) {
                    AsyncImage(
                        model = heroImg,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF420C16), ManaBackground))),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.65f),
                                0.35f to Color.Transparent,
                                0.72f to Color.Black.copy(alpha = 0.82f),
                                1.0f to ManaBackground,
                            )
                        ),
                )

                // Top compact navigation bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                    }
                    ManaBrandLogo(size = 26.dp, showWordmark = true)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Rounded.Search, "Search", tint = Color.White)
                    }
                }

                // Title & metadata overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.sourceName.ifBlank { "Mana Cinema" },
                        style = MaterialTheme.typography.labelLarge,
                        color = ManaHighlightCyan,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (item.certification.isNotBlank()) MetaChip(item.certification)
                        if (item.year.isNotBlank()) MetaChip(item.year)
                        if (item.runtime.isNotBlank()) MetaChip(item.runtime)
                        if (item.quality.isNotBlank()) MetaChip(item.quality, ManaPrimary)
                    }
                    if (item.rating.isNotBlank() || details?.communityVerdict?.isNotBlank() == true) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (item.rating.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = ManaWarning, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(item.rating, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            if (!details?.communityVerdict.isNullOrBlank()) {
                                Text(details!!.communityVerdict, color = ManaSuccess, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Action row: Watch Now | Download (policy-gated) | My List | Share
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {
                        val firstStream = streams.firstOrNull { it.url.isNotBlank() }
                        if (firstStream != null) {
                            onPlayStream(item, firstStream)
                            openSafeUrl(firstStream.url)
                        } else if (!details?.trailerUrl.isNullOrBlank()) {
                            openSafeUrl(details!!.trailerUrl)
                        } else {
                            onMessage("No authorized playback stream returned yet.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ManaPrimary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("details_watch_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Watch Now", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                if (downloadableStreams.isNotEmpty()) {
                    Surface(
                        color = ManaSurfaceElevated,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ManaBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onDownloadStream(item, downloadableStreams.first()) }
                            .testTag("details_download_button"),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Download, "Download", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Download", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Surface(
                    color = ManaSurfaceElevated,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (isInWatchlist) ManaPrimary else ManaBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleWatchlist(item) }
                        .testTag("details_mylist_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (isInWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                            "My List",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isInWatchlist) "Saved" else "List", color = Color.White, fontSize = 13.sp)
                    }
                }

                Surface(
                    color = ManaSurfaceElevated,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ManaBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = shareItem)
                        .testTag("details_share_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Share, "Share", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Loading / Error indicator for rich details
        if (detailsState is UiState.Loading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(color = ManaPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Fetching details & authorized streams...", color = ManaTextSecondary, fontSize = 13.sp)
                }
            }
        } else if (detailsState is UiState.Error) {
            item {
                ManaErrorState(detailsState.message, onRetry = onRetry)
            }
        }

        // Tabs matching reference
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DetailsTab.entries) { tab ->
                    val selected = activeTab == tab
                    Surface(
                        color = if (selected) ManaPrimary else ManaSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (selected) ManaPrimary else ManaBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeTab = tab },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(tab.icon, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(tab.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        when (activeTab) {
            DetailsTab.OVERVIEW -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Poster + synopsis card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(106.dp)
                                    .aspectRatio(2f / 3f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ManaSurfaceElevated)
                                    .border(1.dp, ManaBorder, RoundedCornerShape(12.dp)),
                            ) {
                                if (item.posterUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = item.posterUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Overview", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = item.synopsis.ifBlank { "No synopsis provided by the selected source." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ManaTextSecondary,
                                    maxLines = if (synopsisExpanded) 20 else 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.synopsis.length > 120) {
                                    Row(
                                        modifier = Modifier
                                            .clickable { synopsisExpanded = !synopsisExpanded }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            if (synopsisExpanded) "Show less" else "Read more",
                                            color = ManaPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Icon(
                                            if (synopsisExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                            null,
                                            tint = ManaPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Metadata rows
                        Surface(
                            color = ManaSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ManaBorder),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MetaRow("Release Date", details?.releaseDate?.ifBlank { item.year }.orEmpty())
                                MetaRow("Duration", item.runtime)
                                MetaRow("Languages", item.languages.joinToString(", "))
                                MetaRow("Certification", item.certification)
                                MetaRow("Director", details?.director.orEmpty())
                                MetaRow("Provider", item.sourceName)
                            }
                        }

                        // Genres chips
                        if (item.genres.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Genres", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(item.genres) { genre -> MetaChip(genre) }
                                }
                            }
                        }

                        // Watch Online + Authorized Download panels
                        StreamAndDownloadSection(
                            streams = streams,
                            isLoading = isLoadingStreams,
                            isDownloadAllowed = isDownloadAllowed,
                            onPlay = { s ->
                                onPlayStream(item, s)
                                openSafeUrl(s.url)
                            },
                            onDownload = { s -> onDownloadStream(item, s) },
                        )
                    }
                }
            }

            DetailsTab.EPISODES -> {
                item {
                    val seasons = details?.seasons.orEmpty()
                    if (seasons.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(seasons) { s ->
                                val active = selectedSeason == s.seasonNumber
                                Surface(
                                    color = if (active) ManaPrimary else ManaSurface,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedSeason = s.seasonNumber
                                            onSeasonSelected(item, s.seasonNumber)
                                        },
                                ) {
                                    Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                        Text(s.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
                if (seasonEpisodes.isEmpty()) {
                    item {
                        Text(
                            text = "No episode list available for this title.",
                            color = ManaTextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    items(seasonEpisodes, key = { it.episodeId }) { ep ->
                        Surface(
                            color = ManaSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ManaBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                                .clickable { onEpisodePlay(item, ep) },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 76.dp, height = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ManaSurfaceElevated),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (ep.thumbnailUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = ep.thumbnailUrl,
                                            contentDescription = ep.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "E${ep.episodeNumber} • ${ep.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ManaTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (ep.duration.isNotBlank()) {
                                        Text(ep.duration, style = MaterialTheme.typography.labelSmall, color = ManaTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DetailsTab.CAST -> {
                item {
                    val cast = details?.cast.orEmpty()
                    if (cast.isEmpty()) {
                        Text(
                            text = "Cast metadata was not supplied by this provider.",
                            color = ManaTextSecondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(cast) { member ->
                                Column(
                                    modifier = Modifier.width(96.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ManaSurfaceElevated)
                                            .border(1.dp, ManaBorder, RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (member.imageUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = member.imageUrl,
                                                contentDescription = member.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            Icon(Icons.Rounded.People, null, tint = ManaTextSecondary)
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        member.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = ManaTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (member.role.isNotBlank()) {
                                        Text(
                                            member.role,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ManaTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DetailsTab.RELATED -> {
                item {
                    val related = details?.relatedItems.orEmpty()
                    if (related.isEmpty()) {
                        Text(
                            text = "No related titles returned by this provider.",
                            color = ManaTextSecondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(related, key = { it.canonicalId }) { rel ->
                                PosterCard(item = rel, onClick = { onRelatedClick(rel) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamAndDownloadSection(
    streams: List<StreamOption>,
    isLoading: Boolean,
    isDownloadAllowed: Boolean,
    onPlay: (StreamOption) -> Unit,
    onDownload: (StreamOption) -> Unit,
) {
    Surface(
        color = ManaSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ManaPrimary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Watch Online", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
            if (isLoading) {
                CircularProgressIndicator(color = ManaPrimary, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else if (streams.isEmpty()) {
                Text(
                    "No authorized playback links returned for this selection.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ManaTextSecondary,
                )
            } else {
                streams.forEach { stream ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ManaSurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stream.server, style = MaterialTheme.typography.titleSmall, color = ManaTextPrimary)
                            Text(
                                listOf(stream.quality, stream.language, stream.type).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Authorized HTTPS stream" },
                                style = MaterialTheme.typography.labelSmall,
                                color = ManaTextSecondary,
                            )
                        }
                        if (stream.url.isNotBlank()) {
                            Button(
                                onClick = { onPlay(stream) },
                                colors = ButtonDefaults.buttonColors(containerColor = ManaPrimary),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                            ) {
                                Text("Play", color = Color.White, fontSize = 12.sp)
                            }
                        }
                        if (isDownloadAllowed && stream.downloadable && UrlValidator.isSafeHttpsUrl(stream.downloadUrl)) {
                            IconButton(onClick = { onDownload(stream) }) {
                                Icon(Icons.Rounded.Download, "Download ${stream.quality}", tint = ManaHighlightCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaChip(text: String, borderColor: Color = ManaBorder) {
    Surface(
        color = ManaSurfaceElevated,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = ManaTextPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ManaTextSecondary,
            modifier = Modifier.width(108.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ManaTextPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}
