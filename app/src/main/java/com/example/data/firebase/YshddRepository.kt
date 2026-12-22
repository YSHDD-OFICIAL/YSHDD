package com.example.data.firebase

import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.FavoriteItem
import com.example.data.model.Genre
import com.example.data.model.Playlist
import com.example.data.model.Release
import com.example.data.model.Song
import com.example.data.model.UserProfile
import com.example.data.model.VideoItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

class YshddRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Debes iniciar sesión con Google antes de acceder a Firestore.")
        }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(path: String, op: OperationType, expectedUid: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(fsError ?: error, op, path)
            }
            throw error
        }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<UserProfile> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "La sesión cambió durante la sincronización." }
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            val isBootstrap = user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true) && user.isEmailVerified
            if (!snap.exists()) {
                val role = if (isBootstrap) "admin" else "user"
                val displayName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "Oyente YSHDD").take(80)
                val email = (user.email ?: "").take(120)
                val photoUrl = (user.photoUrl?.toString() ?: "").take(500)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "photoUrl" to photoUrl,
                    "role" to role,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                Result.success(
                    UserProfile(
                        id = uid,
                        userId = uid,
                        displayName = displayName,
                        email = email,
                        photoUrl = photoUrl,
                        role = role
                    )
                )
            } else {
                val profile = snap.toObject(UserProfile::class.java, estimate)
                    ?: UserProfile(id = uid, userId = uid, role = if (isBootstrap) "admin" else "user")
                val effectiveProfile = if (isBootstrap && profile.role != "admin") {
                    profile.copy(role = "admin")
                } else profile
                Result.success(effectiveProfile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, estimate) }
                .logFirestoreErrors("users/$userId", OperationType.GET, uid)
        )
    }

    fun observeArtists(isAdmin: Boolean = false): Flow<List<Artist>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) db.collection("artists")
        else db.collection("artists").whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(Artist::class.java, estimate) }
                .logFirestoreErrors("artists", OperationType.LIST, uid)
        )
    }

    fun observeGenres(isAdmin: Boolean = false): Flow<List<Genre>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) db.collection("genres")
        else db.collection("genres").whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(Genre::class.java, estimate).sortedBy { it.orderIndex } }
                .logFirestoreErrors("genres", OperationType.LIST, uid)
        )
    }

    fun observeAlbums(isAdmin: Boolean = false): Flow<List<Album>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) db.collection("albums")
        else db.collection("albums").whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(Album::class.java, estimate) }
                .logFirestoreErrors("albums", OperationType.LIST, uid)
        )
    }

    fun observeSongs(isAdmin: Boolean = false): Flow<List<Song>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) db.collection("songs")
        else db.collection("songs").whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(Song::class.java, estimate) }
                .logFirestoreErrors("songs", OperationType.LIST, uid)
        )
    }

    fun observeVideos(isAdmin: Boolean = false): Flow<List<VideoItem>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) db.collection("videos")
        else db.collection("videos").whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(VideoItem::class.java, estimate) }
                .logFirestoreErrors("videos", OperationType.LIST, uid)
        )
    }

    fun observePublicPlaylists(): Flow<List<Playlist>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("playlists").whereEqualTo("visibility", "public")
                .snapshots()
                .map { it.toObjects(Playlist::class.java, estimate) }
                .logFirestoreErrors("playlists", OperationType.LIST, uid)
        )
    }

    fun observeMyPlaylists(userId: String): Flow<List<Playlist>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("playlists").whereEqualTo("ownerId", userId)
                .snapshots()
                .map { it.toObjects(Playlist::class.java, estimate) }
                .logFirestoreErrors("playlists", OperationType.LIST, uid)
        )
    }

    fun observeReleases(isAdmin: Boolean = false): Flow<List<Release>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) db.collection("releases")
        else db.collection("releases").whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(Release::class.java, estimate) }
                .logFirestoreErrors("releases", OperationType.LIST, uid)
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { it.toObjects(FavoriteItem::class.java, estimate) }
                .logFirestoreErrors("users/$userId/favorites", OperationType.LIST, uid)
        )
    }

    suspend fun toggleFavorite(
        targetId: String,
        targetType: String,
        title: String,
        subtitle: String,
        coverUrl: String,
        isCurrentlyFavorite: Boolean
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Inicia sesión para guardar favoritos."))
        val safeDocId = "${targetType}_${targetId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val path = "users/$uid/favorites/$safeDocId"
        return try {
            val ref = db.collection("users").document(uid).collection("favorites").document(safeDocId)
            if (isCurrentlyFavorite) {
                ref.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "targetId" to targetId.take(128),
                    "targetType" to targetType.take(16),
                    "title" to title.trim().ifBlank { "Sin título" }.take(140),
                    "subtitle" to subtitle.trim().take(140),
                    "coverUrl" to coverUrl.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createPlaylist(
        title: String,
        description: String,
        visibility: String,
        songIds: List<String> = emptyList(),
        coverUrl: String = "",
        demo: Boolean = false,
        featured: Boolean = false
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Inicia sesión para crear playlists."))
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("El título es obligatorio."))
        val ref = db.collection("playlists").document()
        return try {
            val payload = mapOf(
                "ownerId" to uid,
                "title" to cleanTitle.take(100),
                "description" to description.trim().take(500),
                "coverUrl" to coverUrl.trim().take(500),
                "visibility" to if (visibility == "private") "private" else "public",
                "songIds" to songIds.distinct().take(200),
                "demo" to demo,
                "featured" to featured,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun addSongToPlaylist(playlist: Playlist, songId: String): Result<Unit> {
        val path = "playlists/${playlist.id}"
        return try {
            requireUserId()
            require(playlist.id.isNotBlank()) { "Playlist inválida." }
            val updatedIds = (playlist.songIds + songId).distinct().take(200)
            db.collection("playlists").document(playlist.id).update(
                mapOf(
                    "songIds" to updatedIds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlaylist(playlistId: String): Result<Unit> {
        val path = "playlists/$playlistId"
        return try {
            requireUserId()
            require(playlistId.isNotBlank()) { "ID inválido." }
            db.collection("playlists").document(playlistId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
