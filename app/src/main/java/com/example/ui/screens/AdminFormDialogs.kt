package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.Genre
import com.example.data.model.RELEASE_TYPES
import com.example.data.model.Release
import com.example.data.model.Song
import com.example.data.model.VIDEO_CATEGORIES
import com.example.data.model.VideoItem
import com.example.ui.components.YshddArtwork
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EspressoSurface
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold

@Composable
fun SongFormDialog(
    initial: Song?,
    artists: List<Artist>,
    genres: List<Genre>,
    albums: List<Album>,
    onSave: (Song, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var artistName by remember { mutableStateOf(initial?.artistName ?: artists.firstOrNull()?.name ?: "YSHDD") }
    var artistId by remember { mutableStateOf(initial?.artistId ?: artists.firstOrNull()?.id ?: "artist_yshdd") }
    var albumTitle by remember { mutableStateOf(initial?.albumTitle ?: albums.firstOrNull()?.title ?: "") }
    var albumId by remember { mutableStateOf(initial?.albumId ?: albums.firstOrNull()?.id ?: "") }
    var genreName by remember { mutableStateOf(initial?.genreName ?: genres.firstOrNull()?.name ?: "Trap") }
    var genreId by remember { mutableStateOf(initial?.genreId ?: genres.firstOrNull()?.id ?: "") }
    var releaseDate by remember { mutableStateOf(initial?.releaseDate ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var coverUrl by remember { mutableStateOf(initial?.coverUrl ?: "") }
    var audioUrl by remember { mutableStateOf(initial?.audioUrl ?: "") }
    var externalUrl by remember { mutableStateOf(initial?.externalUrl ?: "") }
    var durationStr by remember { mutableStateOf((initial?.durationSeconds ?: 180L).toString()) }
    var demo by remember { mutableStateOf(initial?.demo ?: false) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var localPreviewUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) localPreviewUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text(if (initial == null) "Nueva canción" else "Editar canción", color = ChampagneGold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(artistName, { artistName = it }, label = { Text("Artista") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    genres.take(8).forEach { g ->
                        FilterChip(
                            selected = genreName == g.name,
                            onClick = { genreName = g.name; genreId = g.id },
                            label = { Text(g.name) }
                        )
                    }
                }
                OutlinedTextField(albumTitle, { albumTitle = it }, label = { Text("Álbum") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(releaseDate, { releaseDate = it }, label = { Text("Fecha de publicación") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(coverUrl, { coverUrl = it }, label = { Text("URL HTTPS de portada") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Text("Previsualizar imagen local")
                    }
                    if (localPreviewUri != null) {
                        YshddArtwork(localPreviewUri!!, R.drawable.img_album_obsidian, "Vista previa", shape = RoundedCornerShape(8.dp), modifier = Modifier.size(40.dp))
                    }
                }
                Text(
                    "Nota: la imagen local es solo vista previa; Firebase Storage no está activo, guarda una URL HTTPS autorizada.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(audioUrl, { audioUrl = it }, label = { Text("URL HTTPS de audio (MP3/AAC)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(externalUrl, { externalUrl = it }, label = { Text("Enlace externo (Spotify/YouTube)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(durationStr, { durationStr = it.filter(Char::isDigit) }, label = { Text("Duración (segundos)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ToggleRow("Etiquetar como DEMO", demo) { demo = it }
                ToggleRow("Destacar en Inicio", featured) { featured = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = Song(
                        id = initial?.id ?: "",
                        title = title,
                        artistId = artistId,
                        artistName = artistName,
                        albumId = albumId,
                        albumTitle = albumTitle,
                        genreId = genreId,
                        genreName = genreName,
                        releaseDate = releaseDate,
                        description = description,
                        coverUrl = coverUrl,
                        audioUrl = audioUrl,
                        externalUrl = externalUrl,
                        durationSeconds = durationStr.toLongOrNull() ?: 180L,
                        demo = demo,
                        featured = featured,
                        published = true
                    )
                    onSave(saved, initial == null)
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun AlbumFormDialog(
    initial: Album?,
    onSave: (Album, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var artistName by remember { mutableStateOf(initial?.artistName ?: "YSHDD") }
    var genreName by remember { mutableStateOf(initial?.genreName ?: "Trap") }
    var releaseDate by remember { mutableStateOf(initial?.releaseDate ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var coverUrl by remember { mutableStateOf(initial?.coverUrl ?: "") }
    var albumType by remember { mutableStateOf(initial?.albumType ?: "album") }
    var demo by remember { mutableStateOf(initial?.demo ?: false) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text(if (initial == null) "Nuevo álbum / EP" else "Editar álbum", color = ChampagneGold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(artistName, { artistName = it }, label = { Text("Artista") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(genreName, { genreName = it }, label = { Text("Género principal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("album", "ep", "single").forEach { t ->
                        FilterChip(selected = albumType == t, onClick = { albumType = t }, label = { Text(t.uppercase()) })
                    }
                }
                OutlinedTextField(releaseDate, { releaseDate = it }, label = { Text("Fecha de lanzamiento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(coverUrl, { coverUrl = it }, label = { Text("URL HTTPS portada") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                ToggleRow("Etiquetar como DEMO", demo) { demo = it }
                ToggleRow("Destacar en Inicio", featured) { featured = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Album(
                            id = initial?.id ?: "",
                            title = title,
                            artistId = initial?.artistId ?: "artist_yshdd",
                            artistName = artistName,
                            genreName = genreName,
                            releaseDate = releaseDate,
                            description = description,
                            coverUrl = coverUrl,
                            albumType = albumType,
                            demo = demo,
                            featured = featured,
                            published = true
                        ),
                        initial == null
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun VideoFormDialog(
    initial: VideoItem?,
    onSave: (VideoItem, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var artistName by remember { mutableStateOf(initial?.artistName ?: "YSHDD") }
    var category by remember { mutableStateOf(initial?.category ?: VIDEO_CATEGORIES.first()) }
    var youtubeUrl by remember { mutableStateOf(initial?.youtubeUrl ?: "") }
    var thumbnailUrl by remember { mutableStateOf(initial?.thumbnailUrl ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var releaseDate by remember { mutableStateOf(initial?.releaseDate ?: "") }
    var demo by remember { mutableStateOf(initial?.demo ?: false) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text(if (initial == null) "Nuevo video" else "Editar video", color = ChampagneGold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(artistName, { artistName = it }, label = { Text("Artista") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VIDEO_CATEGORIES.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(youtubeUrl, { youtubeUrl = it }, label = { Text("Enlace oficial de YouTube") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(thumbnailUrl, { thumbnailUrl = it }, label = { Text("URL HTTPS miniatura") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(releaseDate, { releaseDate = it }, label = { Text("Fecha") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                ToggleRow("Etiquetar como DEMO", demo) { demo = it }
                ToggleRow("Destacar en Inicio", featured) { featured = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        VideoItem(
                            id = initial?.id ?: "",
                            title = title,
                            artistId = initial?.artistId ?: "artist_yshdd",
                            artistName = artistName,
                            category = category,
                            youtubeUrl = youtubeUrl,
                            thumbnailUrl = thumbnailUrl,
                            description = description,
                            releaseDate = releaseDate,
                            demo = demo,
                            featured = featured,
                            published = true
                        ),
                        initial == null
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun ArtistFormDialog(
    initial: Artist?,
    onSave: (Artist, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var bio by remember { mutableStateOf(initial?.bio ?: "") }
    var photoUrl by remember { mutableStateOf(initial?.photoUrl ?: "") }
    var genresCsv by remember { mutableStateOf(initial?.genres?.joinToString(", ") ?: "Trap, Drill cristiano") }
    var instagramUrl by remember { mutableStateOf(initial?.instagramUrl ?: "") }
    var youtubeUrl by remember { mutableStateOf(initial?.youtubeUrl ?: "") }
    var spotifyUrl by remember { mutableStateOf(initial?.spotifyUrl ?: "") }
    var verified by remember { mutableStateOf(initial?.verified ?: true) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text(if (initial == null) "Nuevo artista" else "Editar artista", color = ChampagneGold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre artístico *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bio, { bio = it }, label = { Text("Biografía") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(genresCsv, { genresCsv = it }, label = { Text("Géneros (separados por coma)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(photoUrl, { photoUrl = it }, label = { Text("URL HTTPS fotografía") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(instagramUrl, { instagramUrl = it }, label = { Text("Instagram URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(youtubeUrl, { youtubeUrl = it }, label = { Text("YouTube URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(spotifyUrl, { spotifyUrl = it }, label = { Text("Spotify URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ToggleRow("Verificado", verified) { verified = it }
                ToggleRow("Artista principal en Inicio", featured) { featured = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val genresList = genresCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(15)
                    onSave(
                        Artist(
                            id = initial?.id ?: "",
                            name = name,
                            bio = bio,
                            photoUrl = photoUrl,
                            genres = genresList,
                            instagramUrl = instagramUrl,
                            youtubeUrl = youtubeUrl,
                            spotifyUrl = spotifyUrl,
                            verified = verified,
                            demo = false,
                            published = true,
                            featured = featured
                        ),
                        initial == null
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun GenreFormDialog(
    initial: Genre?,
    nextOrder: Long,
    onSave: (Genre, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var accentHex by remember { mutableStateOf(initial?.accentHex ?: "#D4AF6A") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text(if (initial == null) "Nueva categoría musical" else "Editar género", color = ChampagneGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre del género *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(accentHex, { accentHex = it }, label = { Text("Color acento (#RRGGBB)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Genre(
                            id = initial?.id ?: "",
                            name = name,
                            description = description,
                            accentHex = accentHex,
                            orderIndex = initial?.orderIndex ?: nextOrder,
                            published = true
                        ),
                        initial == null
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun ReleaseFormDialog(
    initial: Release?,
    onSave: (Release, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var artistName by remember { mutableStateOf(initial?.artistName ?: "YSHDD") }
    var releaseType by remember { mutableStateOf(initial?.releaseType ?: RELEASE_TYPES.first()) }
    var expectedDate by remember { mutableStateOf(initial?.expectedDate ?: "") }
    var coverUrl by remember { mutableStateOf(initial?.coverUrl ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "featured") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EspressoSurface,
        title = { Text(if (initial == null) "Nuevo lanzamiento" else "Editar lanzamiento", color = ChampagneGold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(artistName, { artistName = it }, label = { Text("Artista") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RELEASE_TYPES.forEach { t ->
                        FilterChip(selected = releaseType == t, onClick = { releaseType = t }, label = { Text(t) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("featured" to "Destacado", "upcoming" to "Próximo", "released" to "Publicado").forEach { (k, lbl) ->
                        FilterChip(selected = status == k, onClick = { status = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(expectedDate, { expectedDate = it }, label = { Text("Fecha esperada") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(coverUrl, { coverUrl = it }, label = { Text("URL HTTPS portada") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Release(
                            id = initial?.id ?: "",
                            title = title,
                            artistId = initial?.artistId ?: "artist_yshdd",
                            artistName = artistName,
                            releaseType = releaseType,
                            expectedDate = expectedDate,
                            description = description,
                            coverUrl = coverUrl,
                            status = status,
                            demo = false,
                            published = true
                        ),
                        initial == null
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = ObsidianBlack)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
