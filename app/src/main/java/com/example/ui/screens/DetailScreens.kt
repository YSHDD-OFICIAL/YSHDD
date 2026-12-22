package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Album
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.ui.components.DemoBadge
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
fun AlbumDetailScreen(
    album: Album,
    songs: List<Song>,
    currentSongId: String?,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavoriteSong: (Song) -> Unit,
    onAddSongToPlaylist: (Song) -> Unit
) {
    BackHandler(onBack = onBack)
    val albumSongs = songs.filter { it.albumId == album.id || it.albumTitle.equals(album.title, ignoreCase = true) }
        .ifEmpty { songs.take(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Álbum", style = MaterialTheme.typography.titleMedium, color = SoftGold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                YshddArtwork(
                    imageUrl = album.coverUrl,
                    fallbackRes = artworkForIndex(album.id),
                    contentDescription = album.title,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(130.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = DarkCoffee) {
                            Text(
                                album.albumType.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (album.demo) DemoBadge()
                    }
                    Text(album.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("${album.artistName} · ${album.genreName}", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                    if (album.releaseDate.isNotBlank()) {
                        Text(album.releaseDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (album.description.isNotBlank()) {
            item {
                Text(album.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Button(
                onClick = { albumSongs.firstOrNull()?.let { onPlaySong(it, albumSongs) } },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Reproducir proyecto", fontWeight = FontWeight.Bold)
            }
        }
        items(albumSongs, key = { it.id }) { song ->
            SongRowCard(
                song = song,
                isCurrent = song.id == currentSongId,
                isFavorite = favoriteIds.contains("song:${song.id}"),
                onPlay = { onPlaySong(song, albumSongs) },
                onToggleFavorite = { onToggleFavoriteSong(song) },
                onAddToPlaylist = { onAddSongToPlaylist(song) }
            )
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    songs: List<Song>,
    currentSongId: String?,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavoriteSong: (Song) -> Unit
) {
    BackHandler(onBack = onBack)
    val plSongs = playlist.songIds.mapNotNull { id -> songs.firstOrNull { it.id == id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Playlist", style = MaterialTheme.typography.titleMedium, color = SoftGold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                YshddArtwork(
                    imageUrl = playlist.coverUrl,
                    fallbackRes = artworkForIndex(playlist.id),
                    contentDescription = playlist.title,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(116.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (playlist.demo) DemoBadge()
                    Text(playlist.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("${plSongs.size} pistas · ${if (playlist.visibility == "private") "Privada" else "Pública"}", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                    if (playlist.description.isNotBlank()) {
                        Text(playlist.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (plSongs.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Playlist vacía",
                    subtitle = "Usa el botón '+' en cualquier canción para agregarla a esta lista.",
                    icon = Icons.Rounded.LibraryMusic
                )
            }
        } else {
            item {
                Button(
                    onClick = { onPlaySong(plSongs.first(), plSongs) },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Reproducir todo", fontWeight = FontWeight.Bold)
                }
            }
            items(plSongs, key = { it.id }) { song ->
                SongRowCard(
                    song = song,
                    isCurrent = song.id == currentSongId,
                    isFavorite = favoriteIds.contains("song:${song.id}"),
                    onPlay = { onPlaySong(song, plSongs) },
                    onToggleFavorite = { onToggleFavoriteSong(song) }
                )
            }
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    song: Song,
    playlists: List<Playlist>,
    currentUserId: String,
    onSelect: (Playlist) -> Unit,
    onDismiss: () -> Unit
) {
    val myPlaylists = playlists.filter { it.ownerId == currentUserId }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text("Añadir a playlist", color = ChampagneGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(song.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (myPlaylists.isEmpty()) {
                    Text(
                        "No tienes playlists propias todavía. Ve a la sección Playlists para crear una.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    myPlaylists.forEach { pl ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(pl) },
                            shape = RoundedCornerShape(10.dp),
                            color = DarkCoffee,
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pl.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("${pl.songIds.size} pistas", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}
