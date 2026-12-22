package com.example.data.firebase

import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.DemoCatalog
import com.example.data.model.Genre
import com.example.data.model.Playlist
import com.example.data.model.Release
import com.example.data.model.Song
import com.example.data.model.UserProfile
import com.example.data.model.VIDEO_CATEGORIES
import com.example.data.model.VideoItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireAdminSession(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) throw IllegalStateException("Se requiere sesión autenticada.")
        return uid
    }

    private suspend fun executeWrite(op: OperationType, path: String, block: suspend () -> Unit): Result<Unit> =
        try {
            requireAdminSession()
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val uid = requireAdminSession()
        emitAll(
            db.collection("users").snapshots()
                .map { it.toObjects(UserProfile::class.java, estimate) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "users")
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserRole(targetUid: String, newRole: String): Result<Unit> {
        val role = if (newRole == "admin") "admin" else "user"
        val path = "users/$targetUid"
        return executeWrite(OperationType.UPDATE, path) {
            db.collection("users").document(targetUid).update(
                mapOf(
                    "role" to role,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun saveSong(song: Song, isNew: Boolean): Result<Unit> {
        val cleanTitle = song.title.trim()
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("El título de la canción es obligatorio."))
        val docRef = if (isNew || song.id.isBlank()) db.collection("songs").document() else db.collection("songs").document(song.id)
        return executeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val base = mutableMapOf<String, Any>(
                "title" to cleanTitle.take(120),
                "artistId" to song.artistId.ifBlank { "artist_yshdd" }.take(128),
                "artistName" to song.artistName.ifBlank { "YSHDD" }.take(80),
                "albumId" to song.albumId.take(128),
                "albumTitle" to song.albumTitle.take(120),
                "genreId" to song.genreId.take(128),
                "genreName" to song.genreName.take(60),
                "releaseDate" to song.releaseDate.take(40),
                "description" to song.description.take(800),
                "coverUrl" to song.coverUrl.take(500),
                "audioUrl" to song.audioUrl.take(500),
                "externalUrl" to song.externalUrl.take(500),
                "durationSeconds" to song.durationSeconds.coerceIn(0L, 3600L),
                "demo" to song.demo,
                "featured" to song.featured,
                "published" to song.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || song.id.isBlank()) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
            } else {
                docRef.update(base).await()
            }
        }
    }

    suspend fun saveAlbum(album: Album, isNew: Boolean): Result<Unit> {
        val cleanTitle = album.title.trim()
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("El título del álbum es obligatorio."))
        val docRef = if (isNew || album.id.isBlank()) db.collection("albums").document() else db.collection("albums").document(album.id)
        val validType = if (album.albumType in listOf("album", "ep", "single")) album.albumType else "album"
        return executeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val base = mutableMapOf<String, Any>(
                "title" to cleanTitle.take(120),
                "artistId" to album.artistId.ifBlank { "artist_yshdd" }.take(128),
                "artistName" to album.artistName.ifBlank { "YSHDD" }.take(80),
                "genreId" to album.genreId.take(128),
                "genreName" to album.genreName.take(60),
                "releaseDate" to album.releaseDate.take(40),
                "description" to album.description.take(800),
                "coverUrl" to album.coverUrl.take(500),
                "albumType" to validType,
                "demo" to album.demo,
                "featured" to album.featured,
                "published" to album.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || album.id.isBlank()) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
            } else {
                docRef.update(base).await()
            }
        }
    }

    suspend fun saveVideo(video: VideoItem, isNew: Boolean): Result<Unit> {
        val cleanTitle = video.title.trim()
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("El título del video es obligatorio."))
        val docRef = if (isNew || video.id.isBlank()) db.collection("videos").document() else db.collection("videos").document(video.id)
        val validCategory = if (video.category in VIDEO_CATEGORIES) video.category else VIDEO_CATEGORIES.first()
        return executeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val base = mutableMapOf<String, Any>(
                "title" to cleanTitle.take(140),
                "artistId" to video.artistId.ifBlank { "artist_yshdd" }.take(128),
                "artistName" to video.artistName.ifBlank { "YSHDD" }.take(80),
                "category" to validCategory,
                "youtubeUrl" to video.youtubeUrl.take(500),
                "thumbnailUrl" to video.thumbnailUrl.take(500),
                "description" to video.description.take(800),
                "releaseDate" to video.releaseDate.take(40),
                "demo" to video.demo,
                "featured" to video.featured,
                "published" to video.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || video.id.isBlank()) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
            } else {
                docRef.update(base).await()
            }
        }
    }

    suspend fun saveArtist(artist: Artist, isNew: Boolean): Result<Unit> {
        val cleanName = artist.name.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("El nombre del artista es obligatorio."))
        val docRef = if (isNew || artist.id.isBlank()) db.collection("artists").document() else db.collection("artists").document(artist.id)
        return executeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val base = mutableMapOf<String, Any>(
                "name" to cleanName.take(80),
                "bio" to artist.bio.take(1000),
                "photoUrl" to artist.photoUrl.take(500),
                "genres" to artist.genres.take(15),
                "instagramUrl" to artist.instagramUrl.take(300),
                "youtubeUrl" to artist.youtubeUrl.take(300),
                "spotifyUrl" to artist.spotifyUrl.take(300),
                "verified" to artist.verified,
                "demo" to artist.demo,
                "published" to artist.published,
                "featured" to artist.featured,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || artist.id.isBlank()) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
            } else {
                docRef.update(base).await()
            }
        }
    }

    suspend fun saveGenre(genre: Genre, isNew: Boolean): Result<Unit> {
        val cleanName = genre.name.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("El nombre del género es obligatorio."))
        val docRef = if (isNew || genre.id.isBlank()) db.collection("genres").document() else db.collection("genres").document(genre.id)
        return executeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val base = mutableMapOf<String, Any>(
                "name" to cleanName.take(60),
                "description" to genre.description.take(250),
                "accentHex" to genre.accentHex.ifBlank { "#D4AF6A" }.take(16),
                "orderIndex" to genre.orderIndex.coerceIn(0L, 999L),
                "published" to genre.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || genre.id.isBlank()) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
            } else {
                docRef.update(base).await()
            }
        }
    }

    suspend fun saveRelease(release: Release, isNew: Boolean): Result<Unit> {
        val cleanTitle = release.title.trim()
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("El título del lanzamiento es obligatorio."))
        val docRef = if (isNew || release.id.isBlank()) db.collection("releases").document() else db.collection("releases").document(release.id)
        val validType = if (release.releaseType in listOf("Sencillo", "Álbum", "EP", "Videoclip", "Estreno")) release.releaseType else "Sencillo"
        val validStatus = if (release.status in listOf("upcoming", "featured", "released")) release.status else "upcoming"
        return executeWrite(if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path) {
            val base = mutableMapOf<String, Any>(
                "title" to cleanTitle.take(120),
                "artistId" to release.artistId.ifBlank { "artist_yshdd" }.take(128),
                "artistName" to release.artistName.ifBlank { "YSHDD" }.take(80),
                "releaseType" to validType,
                "expectedDate" to release.expectedDate.take(60),
                "description" to release.description.take(800),
                "coverUrl" to release.coverUrl.take(500),
                "status" to validStatus,
                "demo" to release.demo,
                "published" to release.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || release.id.isBlank()) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base).await()
            } else {
                docRef.update(base).await()
            }
        }
    }

    suspend fun saveAdminPlaylist(playlist: Playlist): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Inicia sesión para gestionar playlists."))
        val docRef = if (playlist.id.isBlank()) db.collection("playlists").document() else db.collection("playlists").document(playlist.id)
        return executeWrite(OperationType.WRITE, docRef.path) {
            if (playlist.id.isBlank()) {
                docRef.set(
                    mapOf(
                        "ownerId" to uid,
                        "title" to playlist.title.trim().ifBlank { "Playlist YSHDD" }.take(100),
                        "description" to playlist.description.trim().take(500),
                        "coverUrl" to playlist.coverUrl.trim().take(500),
                        "visibility" to if (playlist.visibility == "private") "private" else "public",
                        "songIds" to playlist.songIds.distinct().take(200),
                        "demo" to playlist.demo,
                        "featured" to playlist.featured,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to playlist.title.trim().ifBlank { "Playlist YSHDD" }.take(100),
                        "description" to playlist.description.trim().take(500),
                        "coverUrl" to playlist.coverUrl.trim().take(500),
                        "visibility" to if (playlist.visibility == "private") "private" else "public",
                        "songIds" to playlist.songIds.distinct().take(200),
                        "demo" to playlist.demo,
                        "featured" to playlist.featured,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun deleteDocument(collection: String, documentId: String): Result<Unit> {
        val path = "$collection/$documentId"
        return executeWrite(OperationType.DELETE, path) {
            db.collection(collection).document(documentId).delete().await()
        }
    }

    /**
     * Publica explícitamente la plantilla DEMO identificada en Cloud Firestore.
     * Solo ejecutable por el administrador verificado.
     */
    suspend fun seedDemoCatalog(): Result<Unit> = executeWrite(OperationType.WRITE, "seed_demo") {
        val batch = db.batch()
        val now = FieldValue.serverTimestamp()

        DemoCatalog.genres.forEach { g ->
            batch.set(
                db.collection("genres").document(g.id),
                mapOf(
                    "name" to g.name,
                    "description" to g.description,
                    "accentHex" to g.accentHex,
                    "orderIndex" to g.orderIndex,
                    "published" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
        }
        DemoCatalog.artists.forEach { a ->
            batch.set(
                db.collection("artists").document(a.id),
                mapOf(
                    "name" to a.name,
                    "bio" to a.bio,
                    "photoUrl" to a.photoUrl,
                    "genres" to a.genres,
                    "instagramUrl" to a.instagramUrl,
                    "youtubeUrl" to a.youtubeUrl,
                    "spotifyUrl" to a.spotifyUrl,
                    "verified" to a.verified,
                    "demo" to true,
                    "published" to true,
                    "featured" to a.featured,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
        }
        DemoCatalog.albums.forEach { al ->
            batch.set(
                db.collection("albums").document(al.id),
                mapOf(
                    "title" to al.title,
                    "artistId" to al.artistId,
                    "artistName" to al.artistName,
                    "genreId" to al.genreId,
                    "genreName" to al.genreName,
                    "releaseDate" to al.releaseDate,
                    "description" to al.description,
                    "coverUrl" to al.coverUrl,
                    "albumType" to al.albumType,
                    "demo" to true,
                    "featured" to al.featured,
                    "published" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
        }
        DemoCatalog.songs.forEach { s ->
            batch.set(
                db.collection("songs").document(s.id),
                mapOf(
                    "title" to s.title,
                    "artistId" to s.artistId,
                    "artistName" to s.artistName,
                    "albumId" to s.albumId,
                    "albumTitle" to s.albumTitle,
                    "genreId" to s.genreId,
                    "genreName" to s.genreName,
                    "releaseDate" to s.releaseDate,
                    "description" to s.description,
                    "coverUrl" to s.coverUrl,
                    "audioUrl" to s.audioUrl,
                    "externalUrl" to s.externalUrl,
                    "durationSeconds" to s.durationSeconds,
                    "demo" to true,
                    "featured" to s.featured,
                    "published" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
        }
        DemoCatalog.videos.forEach { v ->
            batch.set(
                db.collection("videos").document(v.id),
                mapOf(
                    "title" to v.title,
                    "artistId" to v.artistId,
                    "artistName" to v.artistName,
                    "category" to v.category,
                    "youtubeUrl" to v.youtubeUrl,
                    "thumbnailUrl" to v.thumbnailUrl,
                    "description" to v.description,
                    "releaseDate" to v.releaseDate,
                    "demo" to true,
                    "featured" to v.featured,
                    "published" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
        }
        DemoCatalog.releases.forEach { r ->
            batch.set(
                db.collection("releases").document(r.id),
                mapOf(
                    "title" to r.title,
                    "artistId" to r.artistId,
                    "artistName" to r.artistName,
                    "releaseType" to r.releaseType,
                    "expectedDate" to r.expectedDate,
                    "description" to r.description,
                    "coverUrl" to r.coverUrl,
                    "status" to r.status,
                    "demo" to true,
                    "published" to true,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
        }
        batch.commit().await()
    }
}
