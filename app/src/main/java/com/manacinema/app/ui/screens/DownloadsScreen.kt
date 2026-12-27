package com.manacinema.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.manacinema.app.data.model.DownloadPolicyConfig
import com.manacinema.app.data.model.DownloadTaskRecord
import com.manacinema.app.ui.components.StatusPill
import com.manacinema.app.ui.components.healthColor
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSuccess
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaSurfaceElevated
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary
import com.manacinema.app.ui.theme.ManaWarning

@Composable
fun DownloadsScreen(
    downloads: List<DownloadTaskRecord>,
    policy: DownloadPolicyConfig,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRemove: (DownloadTaskRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ManaBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = ManaTextPrimary)
            }
            Text(
                text = "Downloads",
                style = MaterialTheme.typography.headlineMedium,
                color = ManaTextPrimary,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onRefresh) {
                Icon(Icons.Rounded.Refresh, "Refresh download status", tint = ManaTextPrimary)
            }
        }

        // Live download policy banner
        Surface(
            color = ManaSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (policy.enabled) ManaSuccess.copy(alpha = 0.4f) else ManaWarning.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Download Policy", style = MaterialTheme.typography.titleSmall, color = ManaTextPrimary)
                    Text(
                        text = if (policy.enabled) {
                            "Movies: ${if (policy.moviesEnabled) "On" else "Off"} • Series: ${if (policy.seriesEnabled) "On" else "Off"} • Anime: ${if (policy.animeEnabled) "On" else "Off"}"
                        } else {
                            "Downloads are currently paused globally by policy."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ManaTextSecondary,
                    )
                }
                StatusPill(
                    label = if (policy.enabled) "Active" else "Paused",
                    color = if (policy.enabled) ManaSuccess else ManaWarning,
                )
            }
        }

        if (downloads.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(32.dp),
                ) {
                    Icon(Icons.Rounded.Download, null, tint = ManaTextSecondary, modifier = Modifier.size(44.dp))
                    Text("No Downloads Yet", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
                    Text(
                        "Only authorized downloadable titles permitted by Mana Cinema's policy can be saved offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ManaTextSecondary,
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(downloads, key = { it.id }) { task ->
                    Surface(
                        color = ManaSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ManaBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = ManaTextPrimary)
                                    Text(
                                        listOf(task.type, task.quality, task.fileSizeLabel).filter { it.isNotBlank() }.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ManaTextSecondary,
                                    )
                                }
                                StatusPill(task.status, healthColor(task.status))
                                IconButton(onClick = { onRemove(task) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Remove download", tint = ManaPrimary)
                                }
                            }
                            if (task.status in listOf("QUEUED", "DOWNLOADING", "PAUSED")) {
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (task.progressPercent / 100f).coerceIn(0f, 1f) },
                                    color = ManaPrimary,
                                    trackColor = ManaSurfaceElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                )
                            }
                            if (task.errorMessage.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(task.errorMessage, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFB4AB))
                            }
                        }
                    }
                }
            }
        }
    }
}
