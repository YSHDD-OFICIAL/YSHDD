package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.VIDEO_CATEGORIES
import com.example.data.model.VideoItem
import com.example.ui.components.DemoCatalogBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.VideoThumbnailCard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold

@Composable
fun VideosScreen(
    videos: List<VideoItem>,
    usingDemoCatalog: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val filtered = remember(videos, selectedCategory) {
        if (selectedCategory == null) videos
        else videos.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Videos y Audiovisual",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Integración con enlaces oficiales de YouTube por categoría.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (usingDemoCatalog) {
            item { DemoCatalogBanner() }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SoftGold,
                        selectedLabelColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(50.dp)
                )
                VIDEO_CATEGORIES.forEach { cat ->
                    val sel = selectedCategory == cat
                    FilterChip(
                        selected = sel,
                        onClick = { selectedCategory = if (sel) null else cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SoftGold,
                            selectedLabelColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(50.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Sin videos en esta categoría",
                    subtitle = "El administrador puede vincular enlaces de YouTube para '${selectedCategory ?: "Videos"}' desde el Panel Admin.",
                    icon = Icons.Rounded.VideoLibrary
                )
            }
        } else {
            items(filtered, key = { it.id }) { video ->
                VideoThumbnailCard(
                    video = video,
                    onOpen = {
                        openExternalUrl(
                            context,
                            video.youtubeUrl,
                            "Espacio DEMO: aún no se ha vinculado una URL oficial de YouTube."
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
