package com.manacinema.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.manacinema.app.R
import com.manacinema.app.core.attemptAutoSignIn
import com.manacinema.app.core.onGoogleSignInClicked
import com.manacinema.app.ui.theme.DisplayFontFamily
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaHighlightCyan
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaTextMuted
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ManaBackground)
            .background(
                Brush.radialGradient(
                    colors = listOf(ManaPrimary.copy(alpha = 0.28f), Color.Transparent),
                    radius = 900f,
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(12.dp))

            // User-approved Mana Cinema logo
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = ManaBackground,
                border = BorderStroke(1.5.dp, ManaPrimary.copy(alpha = 0.55f)),
                shadowElevation = 18.dp,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mana_cinema_logo),
                    contentDescription = "Mana Cinema Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(116.dp),
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = ManaTextPrimary)) { append("Mana ") }
                        withStyle(SpanStyle(color = ManaPrimary)) { append("Cinema") }
                    },
                    fontFamily = DisplayFontFamily,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Unified movies, series, anime, AI concierge & real-time cloud sync.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ManaTextSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            Surface(
                color = ManaSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ManaBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AuthFeatureRow(Icons.Rounded.MovieFilter, "Live Multi-Source Catalogue", ManaHighlightCyan)
                    AuthFeatureRow(Icons.Rounded.AutoAwesome, "Gemini Cinema Concierge", ManaPrimary)
                    AuthFeatureRow(Icons.Rounded.Sync, "Cloud Watchlist & Policy Sync", Color(0xFF22C55E))
                    AuthFeatureRow(Icons.Rounded.Lock, "Server-Verified Admin Routing", Color(0xFFF59E0B))
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = ManaPrimary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ManaPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFD6DC),
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        },
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ManaTextPrimary,
                    contentColor = Color(0xFF0A0A0C),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = ManaPrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = "Sign in with Google",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }

            Text(
                text = "By continuing you agree to Mana Cinema's privacy terms. Authentication uses Google Sign-In via Android Credential Manager.",
                style = MaterialTheme.typography.labelSmall,
                color = ManaTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    label: String,
    accent: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = ManaTextPrimary,
        )
        Spacer(Modifier.width(4.dp))
    }
}
