package com.auramusic.app.data.models

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val artistId: String? = null,
    val album: String? = null,
    val albumId: String? = null,
    val thumbnailUrl: String,
    val durationSeconds: Long = 0,
    val streamUrl: String? = null,
    val localFilePath: String? = null,
    val isFavorite: Boolean = false,
)

data class Artist(
    val id: String,
    val name: String,
    val thumbnailUrl: String,
    val monthlyListeners: String? = null,
    val bio: String? = null,
    val isFollowing: Boolean = false,
    val topSongs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val singles: List<Album> = emptyList(),
    val relatedArtists: List<Artist> = emptyList(),
)

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val year: String? = null,
    val thumbnailUrl: String,
    val songCount: Int = 0,
    val songs: List<Song> = emptyList(),
)

data class LyricLine(
    val timeMs: Long,
    val text: String,
)

enum class AppTheme(val title: String, val subtitle: String) {
    LIGHT("Claro", "Fondo luminoso, limpio y elegante"),
    DARK("Carbón Estudio", "Negro carbón (#121212) con tarjetas en gris profundo (#181818)"),
    AMOLED("Negro Puro AMOLED", "Negro absoluto (#000000) de alto contraste"),
    MIDNIGHT_VIOLET("Pizarra Nocturna", "Carbón neutro (#121214) con capas grises (#1C1C21)"),
    CYBER_CARBON("Hi-Fi Pizarra", "Azul pizarra técnico (#0F172A) ideal para estudio y ecualizador"),
    WARM_ESPRESSO("Café Nocturno", "Tonos cálidos oscuros para sesiones largas"),
    AUTO("Automático", "Sigue la configuración del sistema")
}

enum class AccentColor(val hex: Long, val displayName: String) {
    VIOLET(0xFF9D8CF5, "Violeta"),
    GOLD(0xFFE9B04C, "Ámbar AURA"),
    CYAN(0xFF67C3D6, "Cian"),
    BLUE(0xFF6B95EE, "Azul"),
    TEAL(0xFF4CC38A, "Verde"),
    ORANGE(0xFFEF7A43, "Naranja"),
    CRIMSON(0xFFE5534B, "Rojo"),
    SAKURA(0xFFEE93B5, "Rosa"),
    LAVENDER(0xFFC3A0EA, "Lavanda"),
    LIME(0xFFB9D14A, "Lima"),
    COPPER(0xFFC98A5E, "Cobre"),
    GRAPHITE(0xFFBDB6A9, "Grafito")
}

enum class AudioQualityOption {
    AUTO,
    STANDARD,
    HIGH
}

enum class LyricsDisplayMode {
    CENTERED,
    WITH_CONTROLS,
    HIDDEN
}

enum class PlayerBackdropMode(val title: String, val subtitle: String) {
    AURA_HALO("Halo AURA", "Luz cromática focalizada detrás de la carátula"),
    SOFT_BLUR("Desenfoque Total", "Fondo suave cubierto por la carátula desenfocada"),
    SOLID("Sólido / Mate", "Fondo limpio sin desenfoque para ahorrar batería")
}

enum class PlayerStyleMode(val title: String, val subtitle: String) {
    STUDIO_HALO("Studio Halo", "Halo AURA + onda acústica interactiva"),
    FULL_BLEED("Inmersivo Full-Bleed", "Portada de borde a borde con transición difuminada"),
    EDITORIAL_CURVO("Editorial Curvo", "Corte curvo con letra gigante en vivo y botones flotantes"),
    VINILO_ESTUDIO("Tocadiscos Vinilo", "Vinilo giratorio con brazo de aguja, controles laterales y siguiente pista"),
    RELOJ_AMBIENTE("Letras y Reloj", "Portada dual: muestra la letra en vivo y al deslizar revela el reloj gigante")
}

enum class ArtistFeedMode(val title: String, val subtitle: String) {
    MORE_ARTISTS("Más variedad de artistas", "Prioriza descubrir más artistas distintos sin repetir tantas canciones del mismo"),
    FULL_ARTIST("Toda la música por artista", "Muestra el catálogo amplio de cada artista sin limitar repeticiones")
}

enum class NavBarStyle(val title: String, val subtitle: String) {
    FLOATING("Flotante", "Cápsula flotante en cristal esmerilado con botón de búsqueda separado"),
    NORMAL("Normal", "Barra clásica de ancho completo anclada abajo con íconos y etiquetas")
}

enum class AppLanguageOption(val tag: String, val displayName: String, val nativeName: String) {
    SYSTEM("system", "Automático", "Sistema"),
    ES("es", "Español", "Español"),
    EN("en", "Inglés", "English"),
    PT("pt", "Portugués", "Português"),
    FR("fr", "Francés", "Français")
}

data class ListeningStats(
    val totalPlays: Int = 0,
    val totalMinutes: Int = 0,
    val topSongs: List<Pair<Song, Int>> = emptyList(),
    val topArtists: List<Pair<String, Int>> = emptyList(),
)

data class UserSettings(
    val theme: AppTheme = AppTheme.DARK,
    val accentColor: AccentColor = AccentColor.GOLD,
    val audioQuality: AudioQualityOption = AudioQualityOption.HIGH,
    val defaultShuffle: Boolean = false,
    val continuousPlayback: Boolean = true,
    val lyricsMode: LyricsDisplayMode = LyricsDisplayMode.CENTERED,
    val playerBackdropMode: PlayerBackdropMode = PlayerBackdropMode.SOFT_BLUR,
    val playerStyleMode: PlayerStyleMode = PlayerStyleMode.STUDIO_HALO,
    val dynamicSystemBackdrop: Boolean = true,
    val language: AppLanguageOption = AppLanguageOption.SYSTEM,
    val offlineMode: Boolean = false,
    val crossfadeSeconds: Int = 0,
    val artistFeedMode: ArtistFeedMode = ArtistFeedMode.MORE_ARTISTS,
    val navBarStyle: NavBarStyle = NavBarStyle.FLOATING,
    val fastPlaybackStart: Boolean = true,
    val playbackNotifications: Boolean = true,
    val newMusicNotifications: Boolean = false,
    val appUpdateNotifications: Boolean = true,
)
