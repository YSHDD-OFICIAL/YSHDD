package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.firebase.AdminRepository
import com.example.data.firebase.YshddRepository
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.model.UiState
import com.example.player.PlayerViewModel
import com.example.ui.components.FullScreenPlayerOverlay
import com.example.ui.components.MiniMusicPlayerBar
import com.example.ui.components.QuickSectionNavStrip
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AddToPlaylistDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.ArtistDetailScreen
import com.example.ui.screens.ArtistsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GenresScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.state.MusicViewModel
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.YshddMusicTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YshddMusicTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = ObsidianBlack) {
                    YshddRootApp()
                }
            }
        }
    }
}

@Composable
private fun YshddRootApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedYshddShell(user = user)
        }
    }
}

private data class BottomNavItem(
    val section: String,
    val label: String,
    val icon: ImageVector
)

private val primaryNavItems = listOf(
    BottomNavItem("Inicio", "Inicio", Icons.Rounded.Home),
    BottomNavItem("Música", "Música", Icons.Rounded.MusicNote),
    BottomNavItem("Videos", "Videos", Icons.Rounded.PlayCircle),
    BottomNavItem("Buscar", "Buscar", Icons.Rounded.Search),
    BottomNavItem("Mi cuenta", "Cuenta", Icons.Rounded.AccountCircle)
)

@Composable
private fun AuthenticatedYshddShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val musicViewModel: MusicViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MusicViewModel(
                    repository = YshddRepository(db),
                    adminRepository = AdminRepository(db),
                    currentUserId = user.uid,
                    currentUser = user
                )
            }
        }
    )

    val playerViewModel: PlayerViewModel = viewModel(key = "player_${user.uid}")

    val songs by musicViewModel.songs.collectAsStateWithLifecycle()
    val albums by musicViewModel.albums.collectAsStateWithLifecycle()
    val videos by musicViewModel.videos.collectAsStateWithLifecycle()
    val artists by musicViewModel.artists.collectAsStateWithLifecycle()
    val genres by musicViewModel.genres.collectAsStateWithLifecycle()
    val releases by musicViewModel.releases.collectAsStateWithLifecycle()
    val playlists by musicViewModel.playlists.collectAsStateWithLifecycle()
    val favoriteIds by musicViewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoritesState by musicViewModel.favoritesState.collectAsStateWithLifecycle()
    val profile by musicViewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by musicViewModel.isAdmin.collectAsStateWithLifecycle()
    val usingDemoCatalog by musicViewModel.usingDemoCatalog.collectAsStateWithLifecycle()
    val isBusy by musicViewModel.isBusy.collectAsStateWithLifecycle()
    val message by musicViewModel.message.collectAsStateWithLifecycle()
    val allUsersState by musicViewModel.allUsersState.collectAsStateWithLifecycle()

    val rawSongs by musicViewModel.rawSongsList.collectAsStateWithLifecycle()
    val rawAlbums by musicViewModel.rawAlbumsList.collectAsStateWithLifecycle()
    val rawVideos by musicViewModel.rawVideosList.collectAsStateWithLifecycle()
    val rawArtists by musicViewModel.rawArtistsList.collectAsStateWithLifecycle()
    val rawGenres by musicViewModel.rawGenresList.collectAsStateWithLifecycle()
    val rawReleases by musicViewModel.rawReleasesList.collectAsStateWithLifecycle()

    val playerState by playerViewModel.state.collectAsStateWithLifecycle()

    val favoritesList = (favoritesState as? UiState.Success)?.data.orEmpty()
    val usersList = (allUsersState as? UiState.Success)?.data.orEmpty()

    var activeSection by remember { mutableStateOf("Inicio") }
    var genreFilter by remember { mutableStateOf<String?>(null) }
    var selectedArtist by remember { mutableStateOf<Artist?>(null) }
    var selectedAlbum by remember { mutableStateOf<Album?>(null) }
    var selectedPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var songForPlaylistDialog by remember { mutableStateOf<Song?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message!!)
            musicViewModel.clearMessage()
        }
    }

    if (activeSection != "Inicio" && !showAdminPanel && selectedArtist == null && selectedAlbum == null && selectedPlaylist == null && !playerState.playerExpanded) {
        BackHandler { activeSection = "Inicio" }
    }
    if (playerState.playerExpanded) {
        BackHandler { playerViewModel.setExpanded(false) }
    }

    val navigateToSection: (String) -> Unit = { sec ->
        selectedArtist = null
        selectedAlbum = null
        selectedPlaylist = null
        showAdminPanel = false
        activeSection = sec
    }

    val toggleSongFavorite: (Song) -> Unit = { song ->
        musicViewModel.toggleFavorite("song", song.id, song.title, song.artistName, song.coverUrl)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail && !showAdminPanel && !playerState.playerExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CarbonSurface.copy(alpha = 0.96f))
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        if (playerState.currentSong != null) {
                            val current = playerState.currentSong!!
                            MiniMusicPlayerBar(
                                playerState = playerState,
                                isFavorite = favoriteIds.contains("song:${current.id}"),
                                onExpand = { playerViewModel.setExpanded(true) },
                                onPlayPause = { playerViewModel.togglePlayPause() },
                                onNext = { playerViewModel.skipNext() },
                                onToggleFavorite = { toggleSongFavorite(current) }
                            )
                        }
                        NavigationBar(
                            containerColor = CarbonSurface,
                            tonalElevation = 0.dp
                        ) {
                            primaryNavItems.forEach { item ->
                                val selected = activeSection == item.section ||
                                    (item.section == "Música" && activeSection in listOf("Géneros", "Álbumes")) ||
                                    (item.section == "Mi cuenta" && activeSection in listOf("Playlists", "Favoritos", "Artistas"))
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToSection(item.section) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = SoftGold,
                                        indicatorColor = SoftGold,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !showAdminPanel && !playerState.playerExpanded) {
                    NavigationRail(
                        containerColor = CarbonSurface,
                        modifier = Modifier.fillMaxHeight().statusBarsPadding()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg),
                            contentDescription = "YSHDD Music",
                            modifier = Modifier.size(40.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.size(16.dp))
                        primaryNavItems.forEach { item ->
                            val selected = activeSection == item.section
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToSection(item.section) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = SoftGold,
                                    indicatorColor = SoftGold
                                )
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    when {
                        showAdminPanel && isAdmin -> {
                            AdminPanelScreen(
                                songs = rawSongs,
                                albums = rawAlbums,
                                videos = rawVideos,
                                artists = rawArtists,
                                genres = rawGenres,
                                playlists = playlists,
                                releases = rawReleases,
                                users = usersList,
                                isBusy = isBusy,
                                onBack = { showAdminPanel = false },
                                onSeedDemo = { musicViewModel.seedDemoCatalog() },
                                onSaveSong = { s, n -> musicViewModel.saveSong(s, n) },
                                onSaveAlbum = { a, n -> musicViewModel.saveAlbum(a, n) },
                                onSaveVideo = { v, n -> musicViewModel.saveVideo(v, n) },
                                onSaveArtist = { ar, n -> musicViewModel.saveArtist(ar, n) },
                                onSaveGenre = { g, n -> musicViewModel.saveGenre(g, n) },
                                onSaveRelease = { r, n -> musicViewModel.saveRelease(r, n) },
                                onTogglePlaylistFeatured = { pl ->
                                    musicViewModel.saveAdminPlaylist(pl.copy(featured = !pl.featured))
                                },
                                onDeleteItem = { col, id -> musicViewModel.deleteCatalogItem(col, id) },
                                onToggleUserRole = { u ->
                                    val next = if (u.role == "admin") "user" else "admin"
                                    musicViewModel.updateUserRole(u.userId.ifBlank { u.id }, next)
                                }
                            )
                        }

                        selectedArtist != null -> {
                            ArtistDetailScreen(
                                artist = selectedArtist!!,
                                songs = songs,
                                albums = albums,
                                videos = videos,
                                currentSongId = playerState.currentSong?.id,
                                favoriteIds = favoriteIds,
                                onBack = { selectedArtist = null },
                                onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                onToggleFavoriteSong = toggleSongFavorite,
                                onOpenAlbum = { al -> selectedArtist = null; selectedAlbum = al }
                            )
                        }

                        selectedAlbum != null -> {
                            AlbumDetailScreen(
                                album = selectedAlbum!!,
                                songs = songs,
                                currentSongId = playerState.currentSong?.id,
                                favoriteIds = favoriteIds,
                                onBack = { selectedAlbum = null },
                                onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                onToggleFavoriteSong = toggleSongFavorite,
                                onAddSongToPlaylist = { songForPlaylistDialog = it }
                            )
                        }

                        selectedPlaylist != null -> {
                            PlaylistDetailScreen(
                                playlist = selectedPlaylist!!,
                                songs = songs,
                                currentSongId = playerState.currentSong?.id,
                                favoriteIds = favoriteIds,
                                onBack = { selectedPlaylist = null },
                                onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                onToggleFavoriteSong = toggleSongFavorite
                            )
                        }

                        else -> {
                            // Encabezado superior con marca y franja rápida a las 10 secciones
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                                    contentDescription = "Logo YSHDD",
                                    modifier = Modifier.size(34.dp).clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.brand_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ChampagneGold
                                    )
                                )
                                Spacer(Modifier.weight(1f))
                                if (isAdmin) {
                                    IconButton(onClick = { showAdminPanel = true }) {
                                        Icon(
                                            imageVector = Icons.Rounded.AdminPanelSettings,
                                            contentDescription = "Panel administrativo",
                                            tint = SoftGold
                                        )
                                    }
                                }
                                IconButton(onClick = { navigateToSection("Favoritos") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = "Favoritos",
                                        tint = if (activeSection == "Favoritos") SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { navigateToSection("Playlists") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.LibraryMusic,
                                        contentDescription = "Playlists",
                                        tint = if (activeSection == "Playlists") SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            QuickSectionNavStrip(
                                activeSection = activeSection,
                                onSelect = { navigateToSection(it) },
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            Box(modifier = Modifier.weight(1f)) {
                                when (activeSection) {
                                    "Inicio" -> HomeScreen(
                                        songs = songs,
                                        albums = albums,
                                        videos = videos,
                                        artists = artists,
                                        releases = releases,
                                        usingDemoCatalog = usingDemoCatalog,
                                        currentSongId = playerState.currentSong?.id,
                                        favoriteIds = favoriteIds,
                                        onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                        onToggleFavoriteSong = toggleSongFavorite,
                                        onAddSongToPlaylist = { songForPlaylistDialog = it },
                                        onOpenAlbum = { selectedAlbum = it },
                                        onOpenArtist = { selectedArtist = it },
                                        onNavigateSection = navigateToSection
                                    )

                                    "Música" -> MusicScreen(
                                        songs = songs,
                                        genres = genres,
                                        initialGenreFilter = genreFilter,
                                        usingDemoCatalog = usingDemoCatalog,
                                        currentSongId = playerState.currentSong?.id,
                                        favoriteIds = favoriteIds,
                                        onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                        onToggleFavoriteSong = toggleSongFavorite,
                                        onAddSongToPlaylist = { songForPlaylistDialog = it },
                                        onClearGenreFilter = { genreFilter = null }
                                    )

                                    "Géneros" -> GenresScreen(
                                        genres = genres,
                                        songs = songs,
                                        onSelectGenre = { g ->
                                            genreFilter = g.name
                                            activeSection = "Música"
                                        }
                                    )

                                    "Videos" -> VideosScreen(
                                        videos = videos,
                                        usingDemoCatalog = usingDemoCatalog
                                    )

                                    "Artistas" -> ArtistsScreen(
                                        artists = artists,
                                        usingDemoCatalog = usingDemoCatalog,
                                        onOpenArtist = { selectedArtist = it }
                                    )

                                    "Álbumes" -> AlbumsScreen(
                                        albums = albums,
                                        usingDemoCatalog = usingDemoCatalog,
                                        onOpenAlbum = { selectedAlbum = it }
                                    )

                                    "Playlists" -> PlaylistsScreen(
                                        playlists = playlists,
                                        currentUserId = user.uid,
                                        onOpenPlaylist = { selectedPlaylist = it },
                                        onCreatePlaylist = { t, d, priv -> musicViewModel.createPlaylist(t, d, priv) },
                                        onDeletePlaylist = { musicViewModel.deletePlaylist(it) }
                                    )

                                    "Favoritos" -> FavoritesScreen(
                                        favorites = favoritesList,
                                        songs = songs,
                                        currentSongId = playerState.currentSong?.id,
                                        onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                        onRemoveFavorite = { fav ->
                                            musicViewModel.toggleFavorite(fav.targetType, fav.targetId, fav.title, fav.subtitle, fav.coverUrl)
                                        }
                                    )

                                    "Buscar" -> SearchScreen(
                                        songs = songs,
                                        albums = albums,
                                        artists = artists,
                                        videos = videos,
                                        genres = genres,
                                        currentSongId = playerState.currentSong?.id,
                                        favoriteIds = favoriteIds,
                                        onPlaySong = { s, q -> playerViewModel.playSong(s, q) },
                                        onToggleFavoriteSong = toggleSongFavorite,
                                        onOpenAlbum = { selectedAlbum = it },
                                        onOpenArtist = { selectedArtist = it },
                                        onSelectGenre = { g ->
                                            genreFilter = g.name
                                            activeSection = "Música"
                                        }
                                    )

                                    "Mi cuenta" -> AccountScreen(
                                        profile = profile,
                                        userEmail = user.email ?: "",
                                        userDisplayName = user.displayName ?: "",
                                        userPhotoUrl = user.photoUrl?.toString() ?: "",
                                        isAdmin = isAdmin,
                                        favoritesCount = favoritesList.size,
                                        playlistsCount = playlists.count { it.ownerId == user.uid },
                                        onOpenAdminPanel = { if (isAdmin) showAdminPanel = true },
                                        onOpenFavorites = { navigateToSection("Favoritos") },
                                        onOpenPlaylists = { navigateToSection("Playlists") },
                                        onSignOut = {
                                            signOutUser(credentialManager, scope)
                                        }
                                    )
                                }
                            }

                            if (useRail && playerState.currentSong != null) {
                                val current = playerState.currentSong!!
                                MiniMusicPlayerBar(
                                    playerState = playerState,
                                    isFavorite = favoriteIds.contains("song:${current.id}"),
                                    onExpand = { playerViewModel.setExpanded(true) },
                                    onPlayPause = { playerViewModel.togglePlayPause() },
                                    onNext = { playerViewModel.skipNext() },
                                    onToggleFavorite = { toggleSongFavorite(current) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = playerState.playerExpanded && playerState.currentSong != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            val current = playerState.currentSong
            if (current != null) {
                FullScreenPlayerOverlay(
                    playerState = playerState,
                    isFavorite = favoriteIds.contains("song:${current.id}"),
                    onCollapse = { playerViewModel.setExpanded(false) },
                    onPlayPause = { playerViewModel.togglePlayPause() },
                    onNext = { playerViewModel.skipNext() },
                    onPrevious = { playerViewModel.skipPrevious() },
                    onSeek = { playerViewModel.seekTo(it) },
                    onVolumeChange = { playerViewModel.setVolume(it) },
                    onToggleFavorite = { toggleSongFavorite(current) },
                    onSelectQueueSong = { playerViewModel.playSong(it, playerState.queue) },
                    onRemoveFromQueue = { playerViewModel.removeFromQueue(it) }
                )
            }
        }
    }

    songForPlaylistDialog?.let { song ->
        AddToPlaylistDialog(
            song = song,
            playlists = playlists,
            currentUserId = user.uid,
            onSelect = { pl ->
                musicViewModel.addSongToPlaylist(pl, song)
                songForPlaylistDialog = null
            },
            onDismiss = { songForPlaylistDialog = null }
        )
    }
}
