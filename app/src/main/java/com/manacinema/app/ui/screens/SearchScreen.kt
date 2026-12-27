package com.manacinema.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.manacinema.app.core.UiState
import com.manacinema.app.data.model.CatalogItem
import com.manacinema.app.data.model.SourceDiagnostic
import com.manacinema.app.ui.components.ManaErrorState
import com.manacinema.app.ui.components.ManaLoadingView
import com.manacinema.app.ui.components.PosterCard
import com.manacinema.app.ui.components.StatusPill
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaHighlightCyan
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSuccess
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary

@Composable
fun SearchScreen(
    query: String,
    searchState: UiState<List<CatalogItem>>,
    diagnostics: List<SourceDiagnostic>,
    showProvenance: Boolean,
    onQueryChange: (String) -> Unit,
    onToggleProvenance: () -> Unit,
    onBack: () -> Unit,
    onItemClick: (CatalogItem) -> Unit,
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
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search movies, series, anime...", color = ManaTextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = ManaPrimary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, "Clear search", tint = ManaTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ManaSurface,
                    unfocusedContainerColor = ManaSurface,
                    focusedBorderColor = ManaPrimary,
                    unfocusedBorderColor = ManaBorder,
                    focusedTextColor = ManaTextPrimary,
                    unfocusedTextColor = ManaTextPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("search_input"),
            )
        }

        // Source diagnostics & provenance toggle
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                FilterChip(
                    selected = showProvenance,
                    onClick = onToggleProvenance,
                    label = { Text("Show Sources") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ManaHighlightCyan.copy(alpha = 0.2f),
                        selectedLabelColor = ManaHighlightCyan,
                    ),
                )
            }
            items(diagnostics) { diag ->
                StatusPill(
                    label = "${diag.sourceName}: ${if (diag.ok) "${diag.itemCount} • ${diag.latencyMs}ms" else "ERR"}",
                    color = if (diag.ok) ManaSuccess else ManaPrimary,
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        when (searchState) {
            is UiState.Loading -> ManaLoadingView("Searching enabled sources...")
            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ManaErrorState(searchState.message, onRetry = { onQueryChange(query) })
            }
            is UiState.Success -> {
                val results = searchState.data
                if (query.trim().length < 2) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("Unified Catalogue Search", style = MaterialTheme.typography.titleLarge, color = ManaTextPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Type at least 2 characters to search across all enabled API providers with deduplication.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ManaTextSecondary,
                        )
                    }
                } else if (results.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No matching visible titles found for \"$query\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ManaTextSecondary,
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(results, key = { it.canonicalId }) { item ->
                            PosterCard(
                                item = item,
                                onClick = { onItemClick(item) },
                                showProvenance = showProvenance,
                            )
                        }
                    }
                }
            }
        }
    }
}
