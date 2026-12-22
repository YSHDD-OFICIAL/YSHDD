package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.Genre
import com.example.data.model.Playlist
import com.example.data.model.Release
import com.example.data.model.Song
import com.example.data.model.UserProfile
import com.example.data.model.VideoItem
import com.example.ui.components.DemoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold

@Composable
fun AdminPanelScreen(
    songs: List<Song>,
    albums: List<Album>,
    videos: List<VideoItem>,
    artists: List<Artist>,
    genres: List<Genre>,
    playlists: List<Playlist>,
    releases: List<Release>,
    users: List<UserProfile>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSeedDemo: () -> Unit,
    onSaveSong: (Song, Boolean) -> Unit,
    onSaveAlbum: (Album, Boolean) -> Unit,
    onSaveVideo: (VideoItem, Boolean) -> Unit,
    onSaveArtist: (Artist, Boolean) -> Unit,
    onSaveGenre: (Genre, Boolean) -> Unit,
    onSaveRelease: (Release, Boolean) -> Unit,
    onTogglePlaylistFeatured: (Playlist) -> Unit,
    onDeleteItem: (collection: String, id: String) -> Unit,
    onToggleUserRole: (UserProfile) -> Unit
) {
    BackHandler(onBack = onBack)

    val tabs = listOf("Canciones", "Álbumes", "Videos", "Artistas", "Géneros", "Lanzamientos", "Playlists", "Usuarios")
    var selectedTab by remember { mutableStateOf(tabs.first()) }

    var editingSong by remember { mutableStateOf<Pair<Song?, Boolean>?>(null) }
    var editingAlbum by remember { mutableStateOf<Pair<Album?, Boolean>?>(null) }
    var editingVideo by remember { mutableStateOf<Pair<VideoItem?, Boolean>?>(null) }
    var editingArtist by remember { mutableStateOf<Pair<Artist?, Boolean>?>(null) }
    var editingGenre by remember { mutableStateOf<Pair<Genre?, Boolean>?>(null) }
    var editingRelease by remember { mutableStateOf<Pair<Release?, Boolean>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Panel Administrativo", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold)
                Text("Solo administrador verificado", style = MaterialTheme.typography.labelSmall, color = SoftGold)
            }
            if (selectedTab != "Usuarios" && selectedTab != "Playlists") {
                Button(
                    onClick = {
                        when (selectedTab) {
                            "Canciones" -> editingSong = null to true
                            "Álbumes" -> editingAlbum = null to true
                            "Videos" -> editingVideo = null to true
                            "Artistas" -> editingArtist = null to true
                            "Géneros" -> editingGenre = null to true
                            "Lanzamientos" -> editingRelease = null to true
                        }
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack),
                    modifier = Modifier.padding(end = 8.dp).testTag("admin_add_item_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Agregar")
                }
            }
        }

        // Honest Firebase Storage status + Demo Seeder
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = DarkCoffee,
            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.storage_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onSeedDemo,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().testTag("seed_demo_catalog_button")
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Publicar plantilla DEMO en Firestore", color = ChampagneGold)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEach { tab ->
                val sel = selectedTab == tab
                FilterChip(
                    selected = sel,
                    onClick = { selectedTab = tab },
                    label = { Text(tab) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SoftGold,
                        selectedLabelColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(50.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                "Canciones" -> {
                    if (songs.isEmpty()) item { AdminEmptyHint("Aún no hay canciones reales en Firestore.") }
                    items(songs, key = { it.id }) { s ->
                        AdminItemRow(
                            title = s.title,
                            subtitle = "${s.artistName} · ${s.genreName}",
                            isDemo = s.demo,
                            badge = if (s.featured) "DESTACADA" else null,
                            onEdit = { editingSong = s to false },
                            onDelete = { onDeleteItem("songs", s.id) }
                        )
                    }
                }
                "Álbumes" -> {
                    if (albums.isEmpty()) item { AdminEmptyHint("Aún no hay álbumes en Firestore.") }
                    items(albums, key = { it.id }) { a ->
                        AdminItemRow(
                            title = a.title,
                            subtitle = "${a.artistName} · ${a.albumType.uppercase()}",
                            isDemo = a.demo,
                            badge = if (a.featured) "DESTACADO" else null,
                            onEdit = { editingAlbum = a to false },
                            onDelete = { onDeleteItem("albums", a.id) }
                        )
                    }
                }
                "Videos" -> {
                    if (videos.isEmpty()) item { AdminEmptyHint("Aún no hay videos en Firestore.") }
                    items(videos, key = { it.id }) { v ->
                        AdminItemRow(
                            title = v.title,
                            subtitle = "${v.category} · ${if (v.youtubeUrl.isNotBlank()) "Con enlace YT" else "Sin URL"}",
                            isDemo = v.demo,
                            badge = if (v.featured) "DESTACADO" else null,
                            onEdit = { editingVideo = v to false },
                            onDelete = { onDeleteItem("videos", v.id) }
                        )
                    }
                }
                "Artistas" -> {
                    if (artists.isEmpty()) item { AdminEmptyHint("Aún no hay artistas en Firestore.") }
                    items(artists, key = { it.id }) { ar ->
                        AdminItemRow(
                            title = ar.name,
                            subtitle = ar.genres.joinToString(" · "),
                            isDemo = ar.demo,
                            badge = if (ar.featured) "PRINCIPAL" else null,
                            onEdit = { editingArtist = ar to false },
                            onDelete = { onDeleteItem("artists", ar.id) }
                        )
                    }
                }
                "Géneros" -> {
                    if (genres.isEmpty()) item { AdminEmptyHint("Aún no hay géneros en Firestore.") }
                    items(genres, key = { it.id }) { g ->
                        AdminItemRow(
                            title = g.name,
                            subtitle = g.description,
                            isDemo = false,
                            badge = g.accentHex,
                            onEdit = { editingGenre = g to false },
                            onDelete = { onDeleteItem("genres", g.id) }
                        )
                    }
                }
                "Lanzamientos" -> {
                    if (releases.isEmpty()) item { AdminEmptyHint("Aún no hay lanzamientos en Firestore.") }
                    items(releases, key = { it.id }) { r ->
                        AdminItemRow(
                            title = r.title,
                            subtitle = "${r.releaseType} · ${r.expectedDate}",
                            isDemo = r.demo,
                            badge = r.status.uppercase(),
                            onEdit = { editingRelease = r to false },
                            onDelete = { onDeleteItem("releases", r.id) }
                        )
                    }
                }
                "Playlists" -> {
                    if (playlists.isEmpty()) item { AdminEmptyHint("Aún no hay playlists registradas.") }
                    items(playlists, key = { it.id }) { pl ->
                        AdminItemRow(
                            title = pl.title,
                            subtitle = "${pl.songIds.size} pistas · ${pl.visibility}",
                            isDemo = pl.demo,
                            badge = if (pl.featured) "DESTACADA" else null,
                            onEdit = if (pl.ownerId != "system_demo") ({ onTogglePlaylistFeatured(pl) }) else null,
                            onDelete = if (pl.ownerId != "system_demo") ({ onDeleteItem("playlists", pl.id) }) else null
                        )
                    }
                }
                "Usuarios" -> {
                    if (users.isEmpty()) item { AdminEmptyHint("No hay usuarios adicionales registrados todavía.") }
                    items(users, key = { it.id }) { u ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EspressoSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                    Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    Text("Rol actual: ${u.role.uppercase()}", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                                }
                                OutlinedButton(
                                    onClick = { onToggleUserRole(u) },
                                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        if (u.role == "admin") "Hacer oyente" else "Hacer admin",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingSong?.let { (item, _) ->
        SongFormDialog(item, artists, genres, albums, onSave = { s, isNew ->
            onSaveSong(s, isNew); editingSong = null
        }, onDismiss = { editingSong = null })
    }
    editingAlbum?.let { (item, _) ->
        AlbumFormDialog(item, onSave = { a, isNew ->
            onSaveAlbum(a, isNew); editingAlbum = null
        }, onDismiss = { editingAlbum = null })
    }
    editingVideo?.let { (item, _) ->
        VideoFormDialog(item, onSave = { v, isNew ->
            onSaveVideo(v, isNew); editingVideo = null
        }, onDismiss = { editingVideo = null })
    }
    editingArtist?.let { (item, _) ->
        ArtistFormDialog(item, onSave = { ar, isNew ->
            onSaveArtist(ar, isNew); editingArtist = null
        }, onDismiss = { editingArtist = null })
    }
    editingGenre?.let { (item, _) ->
        GenreFormDialog(item, nextOrder = (genres.size + 1).toLong(), onSave = { g, isNew ->
            onSaveGenre(g, isNew); editingGenre = null
        }, onDismiss = { editingGenre = null })
    }
    editingRelease?.let { (item, _) ->
        ReleaseFormDialog(item, onSave = { r, isNew ->
            onSaveRelease(r, isNew); editingRelease = null
        }, onDismiss = { editingRelease = null })
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    isDemo: Boolean,
    badge: String?,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EspressoSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isDemo) DemoBadge()
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!badge.isNullOrBlank()) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = SoftGold)
                }
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun AdminEmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 20.dp)
    )
}
