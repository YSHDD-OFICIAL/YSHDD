package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_BOOTSTRAP_EMAIL = "estebanpotosi2005@gmail.com"

val VIDEO_CATEGORIES = listOf(
    "Videoclips oficiales",
    "Visualizers",
    "Lyric videos",
    "Shorts",
    "Reels",
    "Detrás de cámaras",
    "Estrenos"
)

val RELEASE_TYPES = listOf(
    "Sencillo",
    "Álbum",
    "EP",
    "Videoclip",
    "Estreno"
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val targetId: String = "",
    val targetType: String = "song",
    val title: String = "",
    val subtitle: String = "",
    val coverUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Artist(
    @DocumentId val id: String = "",
    val name: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val genres: List<String> = emptyList(),
    val instagramUrl: String = "",
    val youtubeUrl: String = "",
    val spotifyUrl: String = "",
    val verified: Boolean = false,
    val demo: Boolean = false,
    val published: Boolean = true,
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Genre(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val accentHex: String = "#D4AF6A",
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Album(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistId: String = "",
    val artistName: String = "",
    val genreId: String = "",
    val genreName: String = "",
    val releaseDate: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val albumType: String = "album",
    val demo: Boolean = false,
    val featured: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Song(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistId: String = "",
    val artistName: String = "",
    val albumId: String = "",
    val albumTitle: String = "",
    val genreId: String = "",
    val genreName: String = "",
    val releaseDate: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val audioUrl: String = "",
    val externalUrl: String = "",
    val durationSeconds: Long = 0L,
    val demo: Boolean = false,
    val featured: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistId: String = "",
    val artistName: String = "",
    val category: String = "Videoclips oficiales",
    val youtubeUrl: String = "",
    val thumbnailUrl: String = "",
    val description: String = "",
    val releaseDate: String = "",
    val demo: Boolean = false,
    val featured: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Playlist(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val visibility: String = "public",
    val songIds: List<String> = emptyList(),
    val demo: Boolean = false,
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Release(
    @DocumentId val id: String = "",
    val title: String = "",
    val artistId: String = "",
    val artistName: String = "",
    val releaseType: String = "Sencillo",
    val expectedDate: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val status: String = "upcoming",
    val demo: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
