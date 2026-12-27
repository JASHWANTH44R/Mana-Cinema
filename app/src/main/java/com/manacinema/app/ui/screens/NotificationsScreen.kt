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
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.manacinema.app.data.model.AppNotificationRecord
import com.manacinema.app.ui.components.StatusPill
import com.manacinema.app.ui.components.healthColor
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary

@Composable
fun NotificationsScreen(
    notifications: List<AppNotificationRecord>,
    onBack: () -> Unit,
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
            Text("Notifications", style = MaterialTheme.typography.headlineMedium, color = ManaTextPrimary)
        }

        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.NotificationsNone, null, tint = ManaTextSecondary, modifier = Modifier.size(44.dp))
                    Text("All Caught Up", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
                    Text("Release alerts and admin announcements will appear here.", style = MaterialTheme.typography.bodySmall, color = ManaTextSecondary)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Surface(
                        color = ManaSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ManaBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, color = ManaTextPrimary, modifier = Modifier.weight(1f))
                                StatusPill(notif.status, healthColor(notif.status))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(notif.message, style = MaterialTheme.typography.bodySmall, color = ManaTextSecondary)
                            Spacer(Modifier.height(6.dp))
                            Text("Audience: ${notif.audience}", style = MaterialTheme.typography.labelSmall, color = ManaTextSecondary)
                        }
                    }
                }
            }
        }
    }
}
