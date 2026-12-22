package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.Release
import com.example.data.model.Song
import com.example.data.model.VideoItem
import com.example.ui.components.AlbumPosterCard
import com.example.ui.components.ArtistAvatarCard
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoCatalogBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongRowCard
import com.example.ui.components.VideoThumbnailCard
import com.example.ui.components.YshddArtwork
import com.example.ui.components.artworkForIndex
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold

@Composable
fun HomeScreen(
    songs: List<Song>,
    albums: List<Album>,
    videos: List<VideoItem>,
    artists: List<Artist>,
    releases: List<Release>,
    usingDemoCatalog: Boolean,
    currentSongId: String?,
    favoriteIds: Set<String>,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavoriteSong: (Song) -> Unit,
    onAddSongToPlaylist: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onNavigateSection: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val featuredArtist = artists.firstOrNull { it.featured } ?: artists.firstOrNull()
    val featuredRelease = releases.firstOrNull { it.status == "featured" } ?: releases.firstOrNull()
    val upcomingReleases = releases.filter { it.status == "upcoming" }.ifEmpty { releases }
    val featuredAlbums = albums.filter { it.featured }.ifEmpty { albums }
    val featuredVideos = videos.filter { it.featured }.ifEmpty { videos }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Hero destacado de YSHDD
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_yshdd),
                    contentDescription = "Imagen destacada de YSHDD",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ObsidianBlack.copy(alpha = 0.25f),
                                0.5f to ObsidianBlack.copy(alpha = 0.58f),
                                1f to ObsidianBlack
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = DarkCoffee.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = SoftGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "ARTISTA PRINCIPAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                        if (usingDemoCatalog || featuredArtist?.demo == true) {
                            DemoBadge("PLANTILLA")
                        }
                    }

                    Text(
                        text = featuredArtist?.name ?: "YSHDD",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Plataforma musical y audiovisual urbana · Escalable para nuevos artistas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val first = songs.firstOrNull()
                                if (first != null) onPlaySong(first, songs)
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftGold,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier.testTag("hero_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Escuchar",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (featuredArtist != null) onOpenArtist(featuredArtist)
                                else onNavigateSection("Artistas")
                            },
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "Ver perfil",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }
        }

        if (usingDemoCatalog) {
            item {
                DemoCatalogBanner(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // Lanzamiento principal
        if (featuredRelease != null) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = stringResource(R.string.home_featured_release))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DarkCoffee,
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YshddArtwork(
                                imageUrl = featuredRelease.coverUrl,
                                fallbackRes = artworkForIndex(featuredRelease.id),
                                contentDescription = featuredRelease.title,
                                modifier = Modifier.size(92.dp),
                                shape = RoundedCornerShape(14.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SoftGold.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = featuredRelease.releaseType.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftGold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (featuredRelease.demo) DemoBadge()
                                }
                                Text(
                                    text = featuredRelease.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${featuredRelease.artistName} · ${featuredRelease.expectedDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = featuredRelease.description,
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

        // Canciones recientes
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = stringResource(R.string.home_recent_songs),
                    actionLabel = "Ver todas",
                    onAction = { onNavigateSection("Música") }
                )
                songs.take(4).forEach { song ->
                    SongRowCard(
                        song = song,
                        isCurrent = song.id == currentSongId,
                        isFavorite = favoriteIds.contains("song:${song.id}"),
                        onPlay = { onPlaySong(song, songs) },
                        onToggleFavorite = { onToggleFavoriteSong(song) },
                        onAddToPlaylist = { onAddSongToPlaylist(song) }
                    )
                }
            }
        }

        // Álbumes destacados
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_featured_albums),
                    actionLabel = "Ver todos",
                    onAction = { onNavigateSection("Álbumes") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredAlbums, key = { it.id }) { album ->
                        AlbumPosterCard(
                            album = album,
                            onClick = { onOpenAlbum(album) }
                        )
                    }
                }
            }
        }

        // Videoclips destacados
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_featured_videos),
                    actionLabel = "Ver todos",
                    onAction = { onNavigateSection("Videos") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredVideos, key = { it.id }) { video ->
                        VideoThumbnailCard(
                            video = video,
                            onOpen = {
                                openExternalUrl(
                                    context,
                                    video.youtubeUrl,
                                    "Video DEMO: el administrador puede agregar la URL oficial de YouTube."
                                )
                            },
                            modifier = Modifier.width(270.dp)
                        )
                    }
                }
            }
        }

        // Artistas recomendados
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_recommended_artists),
                    actionLabel = "Directorio",
                    onAction = { onNavigateSection("Artistas") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(artists, key = { it.id }) { artist ->
                        ArtistAvatarCard(
                            artist = artist,
                            onClick = { onOpenArtist(artist) }
                        )
                    }
                }
            }
        }

        // Próximos lanzamientos
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = stringResource(R.string.home_upcoming_releases))
                upcomingReleases.forEach { rel ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EspressoSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateSection("Música") }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DarkCoffee,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = SoftGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = rel.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (rel.demo) DemoBadge()
                                }
                                Text(
                                    text = "${rel.artistName} · ${rel.releaseType} · ${rel.expectedDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold
                                )
                                if (rel.description.isNotBlank()) {
                                    Text(
                                        text = rel.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
