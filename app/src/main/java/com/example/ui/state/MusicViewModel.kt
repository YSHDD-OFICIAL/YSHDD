package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AdminRepository
import com.example.data.firebase.YshddRepository
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.DemoCatalog
import com.example.data.model.FavoriteItem
import com.example.data.model.Genre
import com.example.data.model.Playlist
import com.example.data.model.Release
import com.example.data.model.Song
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VideoItem
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MusicViewModel(
    private val repository: YshddRepository,
    val adminRepository: AdminRepository,
    private val currentUserId: String,
    private val currentUser: FirebaseUser?
) : ViewModel() {

    private val isBootstrapAdmin: Boolean =
        currentUser?.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true) &&
            (currentUser?.isEmailVerified == true)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    val isAdmin: StateFlow<Boolean> = _userProfile
        .map { isBootstrapAdmin || it?.role == "admin" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isBootstrapAdmin)

    private fun <T> Flow<List<T>>.toUiState(label: String): StateFlow<UiState<List<T>>> =
        map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.localizedMessage ?: "Error al cargar $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val rawArtists = repository.observeArtists(isBootstrapAdmin).toUiState("artistas")
    private val rawGenres = repository.observeGenres(isBootstrapAdmin).toUiState("géneros")
    private val rawAlbums = repository.observeAlbums(isBootstrapAdmin).toUiState("álbumes")
    private val rawSongs = repository.observeSongs(isBootstrapAdmin).toUiState("canciones")
    private val rawVideos = repository.observeVideos(isBootstrapAdmin).toUiState("videos")
    private val rawReleases = repository.observeReleases(isBootstrapAdmin).toUiState("lanzamientos")
    private val rawPublicPlaylists = repository.observePublicPlaylists().toUiState("playlists públicas")
    private val rawMyPlaylists = repository.observeMyPlaylists(currentUserId).toUiState("mis playlists")

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
        repository.observeFavorites(currentUserId).toUiState("favoritos")

    val allUsersState: StateFlow<UiState<List<UserProfile>>> =
        if (isBootstrapAdmin) adminRepository.observeAllUsers().toUiState("usuarios")
        else MutableStateFlow(UiState.Success(emptyList()))

    val artists: StateFlow<List<Artist>> = rawArtists.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.ifEmpty { DemoCatalog.artists }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.artists)

    val genres: StateFlow<List<Genre>> = rawGenres.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.ifEmpty { DemoCatalog.genres }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.genres)

    val albums: StateFlow<List<Album>> = rawAlbums.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.ifEmpty { DemoCatalog.albums }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.albums)

    val songs: StateFlow<List<Song>> = rawSongs.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.ifEmpty { DemoCatalog.songs }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.songs)

    val videos: StateFlow<List<VideoItem>> = rawVideos.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.ifEmpty { DemoCatalog.videos }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.videos)

    val releases: StateFlow<List<Release>> = rawReleases.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.ifEmpty { DemoCatalog.releases }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.releases)

    val playlists: StateFlow<List<Playlist>> = combine(rawPublicPlaylists, rawMyPlaylists) { pub, mine ->
        val pubList = (pub as? UiState.Success)?.data.orEmpty()
        val myList = (mine as? UiState.Success)?.data.orEmpty()
        val merged = (myList + pubList).distinctBy { it.id }
        merged.ifEmpty { DemoCatalog.playlists }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalog.playlists)

    val usingDemoCatalog: StateFlow<Boolean> = combine(rawSongs, rawAlbums, rawArtists) { s, a, ar ->
        val hasSongs = (s as? UiState.Success)?.data?.isNotEmpty() == true
        val hasAlbums = (a as? UiState.Success)?.data?.isNotEmpty() == true
        val hasArtists = (ar as? UiState.Success)?.data?.isNotEmpty() == true
        !(hasSongs || hasAlbums || hasArtists)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val favoriteIds: StateFlow<Set<String>> = favoritesState.map { state ->
        (state as? UiState.Success)?.data?.map { "${it.targetType}:${it.targetId}" }?.toSet().orEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val isLoadingCatalog: StateFlow<Boolean> = combine(rawSongs, rawArtists, rawGenres) { s, a, g ->
        s is UiState.Loading || a is UiState.Loading || g is UiState.Loading
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val catalogError: StateFlow<String?> = combine(rawSongs, rawArtists, rawVideos) { s, a, v ->
        (s as? UiState.Error)?.message
            ?: (a as? UiState.Error)?.message
            ?: (v as? UiState.Error)?.message
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val rawSongsList: StateFlow<List<Song>> = rawSongs.map { (it as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    val rawAlbumsList: StateFlow<List<Album>> = rawAlbums.map { (it as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    val rawVideosList: StateFlow<List<VideoItem>> = rawVideos.map { (it as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    val rawArtistsList: StateFlow<List<Artist>> = rawArtists.map { (it as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    val rawGenresList: StateFlow<List<Genre>> = rawGenres.map { (it as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    val rawReleasesList: StateFlow<List<Release>> = rawReleases.map { (it as? UiState.Success)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        if (currentUser != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(currentUser)
                    .onSuccess { _userProfile.value = it }
                    .onFailure { _message.value = "Perfil sincronizado localmente (${it.localizedMessage})" }
            }
            viewModelScope.launch {
                repository.observeUserProfile(currentUserId)
                    .catch { e ->
                        if (e is CancellationException) throw e
                        Log.w(TAG, "Profile observe warning", e)
                    }
                    .collect { profile ->
                        if (profile != null) {
                            _userProfile.value = if (isBootstrapAdmin && profile.role != "admin") {
                                profile.copy(role = "admin")
                            } else profile
                        }
                    }
            }
        }
    }

    fun isFavorite(targetType: String, targetId: String): Boolean =
        favoriteIds.value.contains("$targetType:$targetId")

    fun toggleFavorite(targetType: String, targetId: String, title: String, subtitle: String, coverUrl: String) {
        viewModelScope.launch {
            val currentlyFav = isFavorite(targetType, targetId)
            repository.toggleFavorite(targetId, targetType, title, subtitle, coverUrl, currentlyFav)
                .onSuccess { added ->
                    _message.value = if (added) "Agregado a Favoritos" else "Eliminado de Favoritos"
                }
                .onFailure { _message.value = it.localizedMessage ?: "No se pudo actualizar favoritos" }
        }
    }

    fun createPlaylist(title: String, description: String, isPrivate: Boolean, initialSongIds: List<String> = emptyList()) {
        runAction("Playlist creada") {
            repository.createPlaylist(
                title = title,
                description = description,
                visibility = if (isPrivate) "private" else "public",
                songIds = initialSongIds,
                featured = false
            )
        }
    }

    fun addSongToPlaylist(playlist: Playlist, song: Song) {
        if (playlist.ownerId == "system_demo") {
            _message.value = "Crea una playlist propia para añadir canciones."
            return
        }
        runAction("Añadida a '${playlist.title}'") {
            repository.addSongToPlaylist(playlist, song.id)
        }
    }

    fun deletePlaylist(playlistId: String) {
        runAction("Playlist eliminada") {
            repository.deletePlaylist(playlistId)
        }
    }

    fun seedDemoCatalog() = runAction("Plantilla DEMO publicada en Cloud Firestore") {
        adminRepository.seedDemoCatalog()
    }

    fun saveSong(song: Song, isNew: Boolean) = runAction(if (isNew) "Canción creada" else "Canción actualizada") {
        adminRepository.saveSong(song, isNew)
    }

    fun saveAlbum(album: Album, isNew: Boolean) = runAction(if (isNew) "Álbum creado" else "Álbum actualizado") {
        adminRepository.saveAlbum(album, isNew)
    }

    fun saveVideo(video: VideoItem, isNew: Boolean) = runAction(if (isNew) "Video guardado" else "Video actualizado") {
        adminRepository.saveVideo(video, isNew)
    }

    fun saveArtist(artist: Artist, isNew: Boolean) = runAction(if (isNew) "Artista guardado" else "Artista actualizado") {
        adminRepository.saveArtist(artist, isNew)
    }

    fun saveGenre(genre: Genre, isNew: Boolean) = runAction(if (isNew) "Género guardado" else "Género actualizado") {
        adminRepository.saveGenre(genre, isNew)
    }

    fun saveRelease(release: Release, isNew: Boolean) = runAction(if (isNew) "Lanzamiento guardado" else "Lanzamiento actualizado") {
        adminRepository.saveRelease(release, isNew)
    }

    fun saveAdminPlaylist(playlist: Playlist) = runAction("Playlist administrativa guardada") {
        adminRepository.saveAdminPlaylist(playlist)
    }

    fun deleteCatalogItem(collection: String, id: String) = runAction("Elemento eliminado") {
        adminRepository.deleteDocument(collection, id)
    }

    fun updateUserRole(targetUid: String, newRole: String) = runAction("Permiso de usuario actualizado") {
        adminRepository.updateUserRole(targetUid, newRole)
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            block()
                .onSuccess { _message.value = successMessage }
                .onFailure { _message.value = it.localizedMessage ?: "Error en la operación" }
            _isBusy.value = false
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        private const val TAG = "MusicViewModel"
    }
}
