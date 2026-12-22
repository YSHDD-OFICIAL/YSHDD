package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.Song
import com.example.data.model.VideoItem
import com.example.ui.components.AlbumPosterCard
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoCatalogBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongRowCard
import com.example.ui.components.VideoThumbnailCard
import com.example.ui.components.YshddArtwork
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold

@Composable
fun ArtistsScreen(
    artists: List<Artist>,
    usingDemoCatalog: Boolean,
    onOpenArtist: (Artist) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Artistas",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Arquitectura preparada para YSHDD y futuros artistas de la plataforma.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (usingDemoCatalog) {
            item { DemoCatalogBanner() }
        }
        items(artists, key = { it.id }) { artist ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenArtist(artist) },
                shape = RoundedCornerShape(16.dp),
                color = EspressoSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    YshddArtwork(
                        imageUrl = artist.photoUrl,
                        fallbackRes = if (artist.name.equals("YSHDD", ignoreCase = true)) R.drawable.img_hero_yshdd else R.drawable.img_album_obsidian,
                        contentDescription = artist.name,
                        shape = CircleShape,
                        modifier = Modifier.size(68.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = artist.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (artist.verified) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verificado",
                                    tint = SoftGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (artist.demo) DemoBadge()
                        }
                        Text(
                            text = artist.genres.joinToString(" · ").ifBlank { "Urbano" },
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = artist.bio,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtistDetailScreen(
    artist: Artist,
    songs: List<Song>,
    albums: List<Album>,
    videos: List<VideoItem>,
    currentSongId: String?,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavoriteSong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val artistSongs = songs.filter { it.artistId == artist.id || it.artistName.equals(artist.name, ignoreCase = true) }
    val artistAlbums = albums.filter { it.artistId == artist.id || it.artistName.equals(artist.name, ignoreCase = true) }
    val artistVideos = videos.filter { it.artistId == artist.id || it.artistName.equals(artist.name, ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
            ) {
                YshddArtwork(
                    imageUrl = artist.photoUrl,
                    fallbackRes = if (artist.name.equals("YSHDD", ignoreCase = true)) R.drawable.img_hero_yshdd else R.drawable.img_album_obsidian,
                    contentDescription = artist.name,
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ObsidianBlack.copy(alpha = 0.55f),
                                0.6f to ObsidianBlack.copy(alpha = 0.6f),
                                1f to ObsidianBlack
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(start = 10.dp, top = 10.dp)
                        .align(Alignment.TopStart)
                ) {
                    Surface(shape = CircleShape, color = ObsidianBlack.copy(alpha = 0.65f)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = artist.name,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (artist.verified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verificado",
                                tint = SoftGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        if (artist.demo) DemoBadge()
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        artist.genres.forEach { g ->
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = DarkCoffee,
                                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = g,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Biografía")
                Text(
                    text = artist.bio.ifBlank { "Biografía pendiente de publicación en el Panel Admin." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, artist.instagramUrl, "Instagram aún no configurado.") },
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                    ) {
                        Text("Instagram", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, artist.youtubeUrl, "Canal de YouTube aún no configurado.") },
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                    ) {
                        Text("YouTube", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, artist.spotifyUrl, "Perfil de Spotify aún no configurado.") },
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                    ) {
                        Text("Spotify", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (artistSongs.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = "Discografía · Canciones")
                    artistSongs.forEach { song ->
                        SongRowCard(
                            song = song,
                            isCurrent = song.id == currentSongId,
                            isFavorite = favoriteIds.contains("song:${song.id}"),
                            onPlay = { onPlaySong(song, artistSongs) },
                            onToggleFavorite = { onToggleFavoriteSong(song) }
                        )
                    }
                }
            }
        }

        if (artistAlbums.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = "Álbumes y EPs")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        artistAlbums.take(3).forEach { album ->
                            AlbumPosterCard(album = album, onClick = { onOpenAlbum(album) })
                        }
                    }
                }
            }
        }

        if (artistVideos.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = "Videografía")
                    artistVideos.forEach { video ->
                        VideoThumbnailCard(
                            video = video,
                            onOpen = {
                                openExternalUrl(context, video.youtubeUrl, "URL oficial de YouTube pendiente.")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
