package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Album
import com.example.data.model.Genre
import com.example.data.model.Song
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoCatalogBanner
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SongRowCard
import com.example.ui.components.YshddArtwork
import com.example.ui.components.artworkForIndex
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold

@Composable
fun MusicScreen(
    songs: List<Song>,
    genres: List<Genre>,
    initialGenreFilter: String?,
    usingDemoCatalog: Boolean,
    currentSongId: String?,
    favoriteIds: Set<String>,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavoriteSong: (Song) -> Unit,
    onAddSongToPlaylist: (Song) -> Unit,
    onClearGenreFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGenre by remember(initialGenreFilter) { mutableStateOf(initialGenreFilter) }
    val filteredSongs = remember(songs, selectedGenre) {
        if (selectedGenre.isNullOrBlank()) songs
        else songs.filter { it.genreName.equals(selectedGenre, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Música",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Sencillos, pistas y maquetas filtrables por género musical.",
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
                    selected = selectedGenre == null,
                    onClick = {
                        selectedGenre = null
                        onClearGenreFilter()
                    },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SoftGold,
                        selectedLabelColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(50.dp)
                )
                genres.forEach { genre ->
                    val isSel = selectedGenre.equals(genre.name, ignoreCase = true)
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedGenre = if (isSel) null else genre.name },
                        label = { Text(genre.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SoftGold,
                            selectedLabelColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(50.dp)
                    )
                }
            }
        }

        if (filteredSongs.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Sin canciones en este género",
                    subtitle = "El administrador puede publicar nuevas pistas en '$selectedGenre' desde el Panel Admin.",
                    icon = Icons.Rounded.MusicNote
                )
            }
        } else {
            items(filteredSongs, key = { it.id }) { song ->
                SongRowCard(
                    song = song,
                    isCurrent = song.id == currentSongId,
                    isFavorite = favoriteIds.contains("song:${song.id}"),
                    onPlay = { onPlaySong(song, filteredSongs) },
                    onToggleFavorite = { onToggleFavoriteSong(song) },
                    onAddToPlaylist = { onAddSongToPlaylist(song) }
                )
            }
        }
    }
}

@Composable
fun GenresScreen(
    genres: List<Genre>,
    songs: List<Song>,
    onSelectGenre: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Géneros musicales",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${genres.size} categorías independientes · Extensible desde administración.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 140.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(genres, key = { it.id }) { genre ->
                val count = songs.count { it.genreName.equals(genre.name, ignoreCase = true) }
                val accent = parseSafeColor(genre.accentHex, SoftGold)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
                        .clickable { onSelectGenre(genre) },
                    shape = RoundedCornerShape(16.dp),
                    color = EspressoSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accent.copy(alpha = 0.2f),
                                        DarkCoffee.copy(alpha = 0.9f),
                                        EspressoSurface
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ObsidianBlack.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "$count PISTAS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = genre.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = genre.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumsScreen(
    albums: List<Album>,
    usingDemoCatalog: Boolean,
    onOpenAlbum: (Album) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Álbumes y EPs",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Discografía ordenada con portadas y detalles de cada proyecto.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (usingDemoCatalog) {
            DemoCatalogBanner(modifier = Modifier.padding(bottom = 12.dp))
        }
        if (albums.isEmpty()) {
            EmptyStateView(
                title = "Sin álbumes publicados",
                subtitle = "Crea álbumes o EPs desde el Panel Admin.",
                icon = Icons.Rounded.Album
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 140.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(albums, key = { it.id }) { album ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAlbum(album) },
                        shape = RoundedCornerShape(16.dp),
                        color = EspressoSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            ) {
                                YshddArtwork(
                                    imageUrl = album.coverUrl,
                                    fallbackRes = artworkForIndex(album.id),
                                    contentDescription = album.title,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (album.demo) {
                                    DemoBadge(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    )
                                }
                            }
                            Text(
                                text = album.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${album.artistName} · ${album.albumType.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun parseSafeColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}
