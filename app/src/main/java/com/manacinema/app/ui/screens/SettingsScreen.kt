package com.manacinema.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.manacinema.app.BuildConfig
import com.manacinema.app.data.model.AppConfig
import com.manacinema.app.data.model.CatalogItem
import com.manacinema.app.data.model.ContentType
import com.manacinema.app.data.model.UserProfile
import com.manacinema.app.data.model.WatchlistEntry
import com.manacinema.app.ui.components.PosterCard
import com.manacinema.app.ui.components.StatusPill
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaHighlightCyan
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSuccess
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaSurfaceElevated
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary

@Composable
fun SettingsScreen(
    userProfile: UserProfile?,
    accountUid: String,
    fallbackEmail: String,
    emailVerified: Boolean,
    fallbackName: String,
    fallbackPhoto: String?,
    isAdminVerified: Boolean,
    adminCheckDetail: String,
    appConfig: AppConfig,
    watchlist: List<WatchlistEntry>,
    onOpenAdminPanel: () -> Unit,
    onRecheckAdminAccess: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenNotifications: () -> Unit,
    onItemClick: (CatalogItem) -> Unit,
    onSavePreferences: (String, String, Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showPrefsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showVersionDialog by remember { mutableStateOf(false) }
    var showAdminDiagDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ManaBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Settings & Account", style = MaterialTheme.typography.headlineMedium, color = ManaTextPrimary)
        }

        // Profile Card
        item {
            Surface(
                color = ManaSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ManaBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val photo = userProfile?.photoUrl?.ifBlank { fallbackPhoto.orEmpty() } ?: fallbackPhoto.orEmpty()
                    if (photo.isNotBlank()) {
                        AsyncImage(
                            model = photo,
                            contentDescription = "User avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ManaPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                (userProfile?.displayName ?: fallbackName).take(1).uppercase().ifBlank { "M" },
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            userProfile?.displayName?.ifBlank { fallbackName } ?: fallbackName,
                            style = MaterialTheme.typography.titleMedium,
                            color = ManaTextPrimary,
                        )
                        Text(
                            userProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = ManaTextSecondary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                label = if (isAdminVerified) "Verified Admin" else (userProfile?.membership ?: "FREE"),
                                color = if (isAdminVerified) ManaPrimary else ManaHighlightCyan,
                            )
                            StatusPill(
                                label = userProfile?.status ?: "ACTIVE",
                                color = if ((userProfile?.status ?: "ACTIVE") == "ACTIVE") ManaSuccess else ManaPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Server-Verified Admin Console Entry (ONLY shown for verified admins!)
        if (isAdminVerified) {
            item {
                Surface(
                    color = Color(0xFF28080F),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ManaPrimary.copy(alpha = 0.7f)),
                    onClick = onOpenAdminPanel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_admin_console_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, null, tint = ManaPrimary, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Console", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                "Manage API sources, visibility, downloads & users",
                                style = MaterialTheme.typography.labelSmall,
                                color = ManaTextSecondary,
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = ManaPrimary)
                    }
                }
            }
        }

        // My List horizontal preview
        if (watchlist.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Bookmark, null, tint = ManaPrimary, modifier = Modifier.size(18.dp))
                        Text("My List (${watchlist.size})", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(watchlist, key = { it.canonicalId }) { entry ->
                            val item = CatalogItem(
                                canonicalId = entry.canonicalId,
                                providerId = entry.providerId,
                                providerContentId = entry.canonicalId,
                                contentUrl = entry.contentUrl,
                                sourceName = "My List",
                                title = entry.title,
                                type = ContentType.fromRaw(entry.type),
                                posterUrl = entry.posterUrl,
                                year = entry.year,
                                rating = entry.rating,
                                quality = entry.quality,
                            )
                            PosterCard(item = item, onClick = { onItemClick(item) }, cardWidth = 104.dp)
                        }
                    }
                }
            }
        }

        // Settings Menu Rows
        item {
            SettingsRow(Icons.Rounded.Download, "Downloads", "Manage authorized offline titles", onClick = onOpenDownloads)
        }
        item {
            SettingsRow(Icons.Rounded.Notifications, "Notifications", "Announcements & release updates", onClick = onOpenNotifications)
        }
        item {
            SettingsRow(
                Icons.Rounded.Translate,
                "Language & Preferences",
                userProfile?.preferredLanguage ?: "English",
                onClick = { showPrefsDialog = true },
            )
        }
        item {
            SettingsRow(Icons.Rounded.PrivacyTip, "Privacy Policy & Terms", "Authorized source & data usage policy", onClick = { showPrivacyDialog = true })
        }
        item {
            SettingsRow(
                Icons.Rounded.Info,
                "App Version & Updates",
                "v${BuildConfig.VERSION_NAME} • Latest: v${appConfig.latestVersion}",
                onClick = { showVersionDialog = true },
            )
        }
        if (!isAdminVerified) {
            item {
                SettingsRow(
                    Icons.Rounded.VerifiedUser,
                    "Account UID & Admin Check",
                    "View UID or recheck server-verified admin access",
                    onClick = { showAdminDiagDialog = true },
                )
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, ManaPrimary.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ExitToApp, null, tint = ManaPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = ManaPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showPrefsDialog) {
        var name by remember { mutableStateOf(userProfile?.displayName ?: fallbackName) }
        var lang by remember { mutableStateOf(userProfile?.preferredLanguage ?: "English") }
        var notif by remember { mutableStateOf(userProfile?.notificationsEnabled ?: true) }
        AlertDialog(
            onDismissRequest = { showPrefsDialog = false },
            containerColor = ManaSurfaceElevated,
            title = { Text("Language & Preferences", color = ManaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(value = lang, onValueChange = { lang = it }, label = { Text("Preferred Language") }, singleLine = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Notifications", color = ManaTextPrimary)
                        Switch(
                            checked = notif,
                            onCheckedChange = { notif = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = ManaPrimary),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePreferences(name, lang, notif)
                        showPrefsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ManaPrimary),
                ) { Text("Save", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showPrefsDialog = false }) { Text("Cancel", color = ManaTextSecondary) }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = ManaSurfaceElevated,
            title = { Text("Privacy & Content Policy", color = ManaTextPrimary) },
            text = {
                Text(
                    "Mana Cinema authenticates users via Google Sign-In and isolates personal data (watchlist, progress, downloads) per account in Cloud Firestore. Playback and downloads are strictly limited to authorized HTTPS provider links. AI concierge messages transmit minimal catalogue context without personal secrets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ManaTextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("OK", color = ManaPrimary) }
            },
        )
    }

    if (showVersionDialog) {
        AlertDialog(
            onDismissRequest = { showVersionDialog = false },
            containerColor = ManaSurfaceElevated,
            title = { Text("Mana Cinema v${BuildConfig.VERSION_NAME}", color = ManaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Latest published version: v${appConfig.latestVersion}", color = ManaTextPrimary, style = MaterialTheme.typography.bodySmall)
                    Text("Minimum supported: v${appConfig.minSupportedVersion}", color = ManaTextSecondary, style = MaterialTheme.typography.bodySmall)
                    Text("Status: ${appConfig.statusMessage}", color = ManaSuccess, style = MaterialTheme.typography.bodySmall)
                    if (appConfig.updateMessage.isNotBlank()) {
                        Text(appConfig.updateMessage, color = ManaTextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    if (appConfig.releaseRepoUrl.isNotBlank()) {
                        Text("Release repo: ${appConfig.releaseRepoUrl}", color = ManaHighlightCyan, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVersionDialog = false }) { Text("Close", color = ManaPrimary) }
            },
        )
    }

    if (showAdminDiagDialog) {
        val dbId = context.getString(com.manacinema.app.R.string.firestore_database_id)
        AlertDialog(
            onDismissRequest = { showAdminDiagDialog = false },
            containerColor = ManaSurfaceElevated,
            title = { Text("Account UID & Admin Check", color = ManaTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Email: ${fallbackEmail.ifBlank { "(none)" }}",
                        color = ManaTextPrimary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        "Email verified: $emailVerified",
                        color = if (emailVerified) ManaSuccess else ManaPrimary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        "UID: $accountUid",
                        color = ManaHighlightCyan,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Text(
                        "Firestore DB: $dbId",
                        color = ManaTextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    if (adminCheckDetail.isNotBlank()) {
                        Text(
                            "Status: $adminCheckDetail",
                            color = ManaTextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText("Mana Cinema UID", accountUid))
                            onCopyMessage("UID copied to clipboard.")
                        },
                        border = BorderStroke(1.dp, ManaBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = ManaTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Copy UID", color = ManaTextPrimary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRecheckAdminAccess()
                        showAdminDiagDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ManaPrimary),
                ) { Text("Recheck Now", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showAdminDiagDialog = false }) { Text("Close", color = ManaTextSecondary) }
            },
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        color = ManaSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ManaBorder),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, null, tint = ManaPrimary, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = ManaTextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = ManaTextSecondary)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = ManaTextSecondary)
        }
    }
}
