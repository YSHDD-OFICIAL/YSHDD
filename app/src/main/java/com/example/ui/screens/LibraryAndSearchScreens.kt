package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.FavoriteItem
import com.example.data.model.Genre
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.model.UserProfile
import com.example.data.model.VideoItem
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateView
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
fun PlaylistsScreen(
    playlists: List<Playlist>,
    currentUserId: String,
    onOpenPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: (title: String, desc: String, isPrivate: Boolean) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Playlists",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Selecciones curadas y listas personales en la nube.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack),
                    modifier = Modifier.testTag("create_playlist_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nueva")
                }
            }
        }

        if (playlists.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Aún no hay playlists",
                    subtitle = "Crea tu primera playlist personalizada para guardar tus pistas.",
                    icon = Icons.Rounded.LibraryMusic
                )
            }
        } else {
            items(playlists, key = { it.id }) { pl ->
                val isOwner = pl.ownerId == currentUserId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPlaylist(pl) },
                    shape = RoundedCornerShape(16.dp),
                    color = EspressoSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        YshddArtwork(
                            imageUrl = pl.coverUrl,
                            fallbackRes = artworkForIndex(pl.id),
                            contentDescription = pl.title,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(62.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = pl.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (pl.demo) DemoBadge()
                            }
                            Text(
                                text = "${pl.songIds.size} pistas · ${if (pl.visibility == "private") "Privada" else "Pública"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold
                            )
                            if (pl.description.isNotBlank()) {
                                Text(
                                    text = pl.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isOwner) {
                            IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Eliminar playlist",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var isPrivate by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = EspressoSurface,
            title = { Text("Crear playlist", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nombre de la playlist") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Descripción") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Solo visible para mí", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreatePlaylist(title, desc, isPrivate)
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
                ) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    songs: List<Song>,
    currentSongId: String?,
    onPlaySong: (Song, List<Song>) -> Unit,
    onRemoveFavorite: (FavoriteItem) -> Unit,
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
                    text = "Favoritos",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Sincronizados con tu cuenta en Cloud Firestore.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (favorites.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Tu lista está vacía",
                    subtitle = "Toca el icono de corazón en cualquier canción para guardarla aquí.",
                    icon = Icons.Rounded.FavoriteBorder
                )
            }
        } else {
            items(favorites, key = { it.id }) { fav ->
                val linkedSong = if (fav.targetType == "song") songs.firstOrNull { it.id == fav.targetId } else null
                if (linkedSong != null) {
                    SongRowCard(
                        song = linkedSong,
                        isCurrent = linkedSong.id == currentSongId,
                        isFavorite = true,
                        onPlay = { onPlaySong(linkedSong, songs) },
                        onToggleFavorite = { onRemoveFavorite(fav) }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EspressoSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            YshddArtwork(
                                imageUrl = fav.coverUrl,
                                fallbackRes = artworkForIndex(fav.targetId),
                                contentDescription = fav.title,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(50.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fav.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text("${fav.subtitle} · ${fav.targetType.uppercase()}", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                            }
                            IconButton(onClick = { onRemoveFavorite(fav) }) {
                                Icon(Icons.Rounded.Favorite, contentDescription = "Quitar de favoritos", tint = SoftGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    videos: List<VideoItem>,
    genres: List<Genre>,
    currentSongId: String?,
    favoriteIds: Set<String>,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleFavoriteSong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onSelectGenre: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val matchingSongs = remember(songs, q) {
        if (q.isEmpty()) songs.take(3)
        else songs.filter {
            it.title.lowercase().contains(q) ||
                it.artistName.lowercase().contains(q) ||
                it.genreName.lowercase().contains(q) ||
                it.albumTitle.lowercase().contains(q)
        }
    }
    val matchingArtists = remember(artists, q) {
        if (q.isEmpty()) artists
        else artists.filter { it.name.lowercase().contains(q) || it.genres.any { g -> g.lowercase().contains(q) } }
    }
    val matchingAlbums = remember(albums, q) {
        if (q.isEmpty()) emptyList()
        else albums.filter { it.title.lowercase().contains(q) || it.artistName.lowercase().contains(q) }
    }
    val matchingVideos = remember(videos, q) {
        if (q.isEmpty()) emptyList()
        else videos.filter { it.title.lowercase().contains(q) || it.category.lowercase().contains(q) }
    }
    val matchingGenres = remember(genres, q) {
        if (q.isEmpty()) genres.take(6)
        else genres.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Buscar",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SoftGold) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        if (matchingSongs.isNotEmpty()) {
            item { SectionHeader(title = if (q.isEmpty()) "Sugerencias" else "Canciones (${matchingSongs.size})") }
            items(matchingSongs, key = { "s_${it.id}" }) { song ->
                SongRowCard(
                    song = song,
                    isCurrent = song.id == currentSongId,
                    isFavorite = favoriteIds.contains("song:${song.id}"),
                    onPlay = { onPlaySong(song, songs) },
                    onToggleFavorite = { onToggleFavoriteSong(song) }
                )
            }
        }

        if (matchingArtists.isNotEmpty()) {
            item { SectionHeader(title = "Artistas (${matchingArtists.size})") }
            items(matchingArtists, key = { "a_${it.id}" }) { artist ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenArtist(artist) },
                    shape = RoundedCornerShape(12.dp),
                    color = EspressoSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        YshddArtwork(
                            imageUrl = artist.photoUrl,
                            fallbackRes = artworkForIndex(artist.id),
                            contentDescription = artist.name,
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(artist.name, style = MaterialTheme.typography.titleMedium)
                            Text(artist.genres.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = SoftGold)
                        }
                    }
                }
            }
        }

        if (matchingAlbums.isNotEmpty()) {
            item { SectionHeader(title = "Álbumes (${matchingAlbums.size})") }
            items(matchingAlbums, key = { "al_${it.id}" }) { album ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAlbum(album) },
                    shape = RoundedCornerShape(12.dp),
                    color = EspressoSurface
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        YshddArtwork(
                            imageUrl = album.coverUrl,
                            fallbackRes = artworkForIndex(album.id),
                            contentDescription = album.title,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(44.dp)
                        )
                        Column {
                            Text(album.title, style = MaterialTheme.typography.titleMedium)
                            Text(album.artistName, style = MaterialTheme.typography.bodySmall, color = SoftGold)
                        }
                    }
                }
            }
        }

        if (matchingVideos.isNotEmpty()) {
            item { SectionHeader(title = "Videos (${matchingVideos.size})") }
            items(matchingVideos, key = { "v_${it.id}" }) { video ->
                VideoThumbnailCard(
                    video = video,
                    onOpen = { openExternalUrl(context, video.youtubeUrl) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (matchingGenres.isNotEmpty()) {
            item { SectionHeader(title = "Géneros") }
            items(matchingGenres, key = { "g_${it.id}" }) { genre ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectGenre(genre) },
                    shape = RoundedCornerShape(12.dp),
                    color = DarkCoffee,
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(genre.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                        Text(genre.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (q.isNotEmpty() && matchingSongs.isEmpty() && matchingArtists.isEmpty() && matchingAlbums.isEmpty() && matchingVideos.isEmpty() && matchingGenres.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Sin resultados para \"$query\"",
                    subtitle = "Prueba buscando por título, artista, álbum o género musical.",
                    icon = Icons.Rounded.Search
                )
            }
        }
    }
}

@Composable
fun AccountScreen(
    profile: UserProfile?,
    userEmail: String,
    userDisplayName: String,
    userPhotoUrl: String,
    isAdmin: Boolean,
    favoritesCount: Int,
    playlistsCount: Int,
    onOpenAdminPanel: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Mi cuenta",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkCoffee,
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (userPhotoUrl.isNotBlank()) {
                        YshddArtwork(
                            imageUrl = userPhotoUrl,
                            fallbackRes = R.drawable.img_app_icon_fg,
                            contentDescription = "Avatar de cuenta",
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = EspressoSurface,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = SoftGold, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Usuario YSHDD" },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail.ifBlank { "Cuenta Google verificada" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = if (isAdmin) SoftGold.copy(alpha = 0.2f) else EspressoSurface,
                            border = BorderStroke(1.dp, if (isAdmin) SoftGold else MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = if (isAdmin) "ADMINISTRADOR VERIFICADO" else "ROL: OYENTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAdmin) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenFavorites),
                    shape = RoundedCornerShape(14.dp),
                    color = EspressoSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("$favoritesCount", style = MaterialTheme.typography.headlineMedium, color = SoftGold)
                        Text("Favoritos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenPlaylists),
                    shape = RoundedCornerShape(14.dp),
                    color = EspressoSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("$playlistsCount", style = MaterialTheme.typography.headlineMedium, color = SoftGold)
                        Text("Playlists", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Panel administrativo privado
        item {
            if (isAdmin) {
                Button(
                    onClick = onOpenAdminPanel,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("open_admin_panel_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Abrir Panel Administrativo",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EspressoSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "La gestión del catálogo y publicación de contenido está reservada al administrador autorizado.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EspressoSurface,
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Estado de almacenamiento",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ChampagneGold
                        )
                        Text(
                            text = stringResource(R.string.storage_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.auth_sign_out), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
