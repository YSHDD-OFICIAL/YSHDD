package com.example.data.model

/**
 * Plantilla de demostración claramente identificada.
 * NO contiene canciones ni lanzamientos reales inventados de YSHDD.
 * Se muestra únicamente cuando Cloud Firestore aún no tiene registros publicados
 * y el administrador puede publicarla o reemplazarla con datos reales desde el Panel Admin.
 */
object DemoCatalog {

    val genres: List<Genre> = listOf(
        Genre("genre_trap", "Trap", "Bases graves, hi-hats y atmósferas oscuras", "#D4AF6A", 1L),
        Genre("genre_drill", "Drill", "Patrones percusivos 808 deslizantes y cadencia urbana", "#C09A56", 2L),
        Genre("genre_drill_cristiano", "Drill cristiano", "Estética drill con mensaje de fe y propósito", "#E7CB91", 3L),
        Genre("genre_hiphop", "Hip-hop", "Ritmos clásicos, lírica y narrativa callejera", "#B0894D", 4L),
        Genre("genre_rap_latino", "Rap latino", "Barras en español con sello contemporáneo", "#9C7B40", 5L),
        Genre("genre_cristiana_urbana", "Música cristiana urbana", "Fusión urbana con contenido edificante", "#D9BA7C", 6L),
        Genre("genre_bachadrill", "Bachadrill", "Cuerdas tropicales fusionadas con percusión drill", "#C79C5B", 7L),
        Genre("genre_detroit", "Detroit", "Bajos marcados, tempo directo y flow minimalista", "#A88446", 8L),
        Genre("genre_edm", "EDM", "Electrónica, sintetizadores amplios y energía de escenario", "#DFC384", 9L),
        Genre("genre_instrumentales", "Instrumentales", "Beats y pistas listas para escucha y referencia", "#8D6D38", 10L),
        Genre("genre_otros", "Otros géneros", "Experimentos sonoros, colaboraciones y nuevas categorías", "#7A6238", 11L)
    )

    val artists: List<Artist> = listOf(
        Artist(
            id = "artist_yshdd",
            name = "YSHDD",
            bio = "Perfil principal preparado para la biografía oficial de YSHDD. El administrador puede editar historia, géneros, redes y fotografía desde el Panel Admin.",
            photoUrl = "",
            genres = listOf("Trap", "Drill cristiano", "Hip-hop", "Bachadrill"),
            instagramUrl = "",
            youtubeUrl = "",
            spotifyUrl = "",
            verified = true,
            demo = true,
            published = true,
            featured = true
        ),
        Artist(
            id = "artist_invitado_demo",
            name = "[DEMO] Artista Invitado",
            bio = "Espacio de plantilla para demostrar que la arquitectura de YSHDD Music soporta múltiples artistas, discografías independientes y videografías propias.",
            photoUrl = "",
            genres = listOf("Rap latino", "EDM"),
            instagramUrl = "",
            youtubeUrl = "",
            spotifyUrl = "",
            verified = false,
            demo = true,
            published = true,
            featured = false
        )
    )

    val albums: List<Album> = listOf(
        Album(
            id = "album_demo_01",
            title = "[DEMO] Espacio de Álbum 01",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            genreId = "genre_trap",
            genreName = "Trap",
            releaseDate = "DEMO",
            description = "Contenedor de demostración para un álbum oficial. Sin lanzamientos reales.",
            coverUrl = "",
            albumType = "album",
            demo = true,
            featured = true,
            published = true
        ),
        Album(
            id = "album_demo_02",
            title = "[DEMO] Espacio de EP 02",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            genreId = "genre_drill_cristiano",
            genreName = "Drill cristiano",
            releaseDate = "DEMO",
            description = "Plantilla de EP configurable desde el Panel Administrativo.",
            coverUrl = "",
            albumType = "ep",
            demo = true,
            featured = true,
            published = true
        )
    )

    val songs: List<Song> = listOf(
        Song(
            id = "song_demo_01",
            title = "[DEMO] Maqueta Sonora 01",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            albumId = "album_demo_01",
            albumTitle = "[DEMO] Espacio de Álbum 01",
            genreId = "genre_trap",
            genreName = "Trap",
            releaseDate = "DEMO",
            description = "Pista de demostración con audio sintetizado ambiental para probar el reproductor persistente. No es una canción real de YSHDD.",
            coverUrl = "",
            audioUrl = "",
            externalUrl = "",
            durationSeconds = 90L,
            demo = true,
            featured = true,
            published = true
        ),
        Song(
            id = "song_demo_02",
            title = "[DEMO] Base Instrumental 02",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            albumId = "album_demo_02",
            albumTitle = "[DEMO] Espacio de EP 02",
            genreId = "genre_drill_cristiano",
            genreName = "Drill cristiano",
            releaseDate = "DEMO",
            description = "Referencia temporal para demostrar cola de reproducción, progreso y favoritos.",
            coverUrl = "",
            audioUrl = "",
            externalUrl = "",
            durationSeconds = 110L,
            demo = true,
            featured = false,
            published = true
        ),
        Song(
            id = "song_demo_03",
            title = "[DEMO] Estructura Bachadrill 03",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            albumId = "album_demo_01",
            albumTitle = "[DEMO] Espacio de Álbum 01",
            genreId = "genre_bachadrill",
            genreName = "Bachadrill",
            releaseDate = "DEMO",
            description = "Espacio listo para vincular una URL de audio HTTPS autorizada.",
            coverUrl = "",
            audioUrl = "",
            externalUrl = "",
            durationSeconds = 100L,
            demo = true,
            featured = false,
            published = true
        ),
        Song(
            id = "song_demo_04",
            title = "[DEMO] Sesión Detroit 04",
            artistId = "artist_invitado_demo",
            artistName = "[DEMO] Artista Invitado",
            albumId = "album_demo_02",
            albumTitle = "[DEMO] Espacio de EP 02",
            genreId = "genre_detroit",
            genreName = "Detroit",
            releaseDate = "DEMO",
            description = "Ejemplo de catálogo multi-artista dentro de la misma plataforma.",
            coverUrl = "",
            audioUrl = "",
            externalUrl = "",
            durationSeconds = 85L,
            demo = true,
            featured = false,
            published = true
        )
    )

    val videos: List<VideoItem> = listOf(
        VideoItem(
            id = "video_demo_01",
            title = "[DEMO] Espacio Videoclip Oficial",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            category = "Videoclips oficiales",
            youtubeUrl = "",
            thumbnailUrl = "",
            description = "Espacio preparado para enlazar un videoclip oficial de YouTube.",
            releaseDate = "DEMO",
            demo = true,
            featured = true,
            published = true
        ),
        VideoItem(
            id = "video_demo_02",
            title = "[DEMO] Espacio Visualizer",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            category = "Visualizers",
            youtubeUrl = "",
            thumbnailUrl = "",
            description = "Plantilla de visualizer audiovisual editable desde administración.",
            releaseDate = "DEMO",
            demo = true,
            featured = false,
            published = true
        ),
        VideoItem(
            id = "video_demo_03",
            title = "[DEMO] Espacio Lyric Video",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            category = "Lyric videos",
            youtubeUrl = "",
            thumbnailUrl = "",
            description = "Plantilla para lyric videos oficiales con enlace a YouTube.",
            releaseDate = "DEMO",
            demo = true,
            featured = false,
            published = true
        ),
        VideoItem(
            id = "video_demo_04",
            title = "[DEMO] Espacio Detrás de Cámaras",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            category = "Detrás de cámaras",
            youtubeUrl = "",
            thumbnailUrl = "",
            description = "Contenido audiovisual de estudio configurable por el administrador.",
            releaseDate = "DEMO",
            demo = true,
            featured = false,
            published = true
        )
    )

    val playlists: List<Playlist> = listOf(
        Playlist(
            id = "playlist_demo_editorial",
            ownerId = "system_demo",
            title = "[DEMO] Selección Inicial YSHDD",
            description = "Playlist de demostración que muestra cómo se agrupan pistas en la plataforma.",
            coverUrl = "",
            visibility = "public",
            songIds = listOf("song_demo_01", "song_demo_02", "song_demo_03"),
            demo = true,
            featured = true
        )
    )

    val releases: List<Release> = listOf(
        Release(
            id = "release_demo_featured",
            title = "[DEMO] Próximo Lanzamiento Principal",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            releaseType = "Sencillo",
            expectedDate = "Fecha por confirmar",
            description = "Espacio reservado para anunciar el próximo lanzamiento oficial de YSHDD. No representa un anuncio real.",
            coverUrl = "",
            status = "featured",
            demo = true,
            published = true
        ),
        Release(
            id = "release_demo_upcoming",
            title = "[DEMO] Nuevo Proyecto Audiovisual",
            artistId = "artist_yshdd",
            artistName = "YSHDD",
            releaseType = "Videoclip",
            expectedDate = "Próximamente",
            description = "Configura fechas, portadas y descripciones reales desde el Panel Admin.",
            coverUrl = "",
            status = "upcoming",
            demo = true,
            published = true
        )
    )
}
