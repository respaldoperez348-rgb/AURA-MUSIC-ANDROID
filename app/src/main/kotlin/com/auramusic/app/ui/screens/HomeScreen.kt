package com.auramusic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auramusic.app.data.models.Album
import com.auramusic.app.data.models.Artist
import com.auramusic.app.data.models.Song
import com.auramusic.app.i18n.LocalAuraStrings
import com.auramusic.app.ui.components.AuraCover
import com.auramusic.app.ui.components.AuraGutter
import com.auramusic.app.ui.components.CoverShape
import com.auramusic.app.ui.components.Eyebrow
import com.auramusic.app.ui.components.Hairline
import com.auramusic.app.ui.components.NowPlayingBars
import com.auramusic.app.ui.components.RankNumeral
import com.auramusic.app.ui.components.SectionHeader
import com.auramusic.app.ui.components.TextTabs
import com.auramusic.app.ui.components.TrackRow
import com.auramusic.app.ui.theme.MonoLabel
import com.auramusic.app.utils.formatDuration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    userName: String?,
    userAvatarUrl: String = "",
    currentAppIcon: String = "GOLD",
    currentPlayingSong: Song? = null,
    isPlaying: Boolean = false,
    quickPicks: List<Song>,
    topTracks: List<Song>,
    popularArtists: List<Artist>,
    featuredAlbums: List<Album>,
    trendingSongs: List<Song>,
    onSongClick: (Song) -> Unit,
    onTogglePlayPause: () -> Unit = {},
    onArtistClick: (Artist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onSongOptionsClick: (Song) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAuraStrings.current

    val moods = remember { listOf("Para ti", "Energía", "Chill", "Workout", "Focus", "Noche") }
    var selectedMood by rememberSaveable { mutableStateOf("Para ti") }
    var showAllArtists by rememberSaveable { mutableStateOf(false) }

    val moodOffset = moods.indexOf(selectedMood).coerceAtLeast(0)
    val rotatedQuickPicks = remember(quickPicks, moodOffset) {
        if (quickPicks.size <= 1 || moodOffset == 0) quickPicks
        else {
            val shift = (moodOffset * 3) % quickPicks.size
            quickPicks.drop(shift) + quickPicks.take(shift)
        }
    }

    val leadSong = currentPlayingSong ?: rotatedQuickPicks.firstOrNull()
    val leadIsCurrent = currentPlayingSong != null
    val pickPool = remember(rotatedQuickPicks, leadSong) {
        rotatedQuickPicks.filter { it.id != leadSong?.id }.take(12)
    }
    val recentSongs = remember(topTracks, rotatedQuickPicks) {
        (topTracks + rotatedQuickPicks).distinctBy { it.id }.take(10)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 196.dp)
    ) {
        // ── Cabecera: fecha + saludo ───────────────────────────────────────
        item(key = "header") {
            HomeHeader(
                userName = userName,
                avatarUrl = userAvatarUrl,
                onProfileClick = onProfileClick
            )
        }

        item(key = "moods") {
            Spacer(Modifier.height(14.dp))
            TextTabs(
                tabs = moods,
                selected = selectedMood,
                onSelect = { selectedMood = it }
            )
        }

        // ── Pieza principal: lo que suena o una sugerencia para empezar ───
        if (leadSong != null) {
            item(key = "lead") {
                LeadTrack(
                    song = leadSong,
                    label = if (leadIsCurrent) strings.nowPlaying else strings.startHere,
                    isCurrent = leadIsCurrent,
                    isPlaying = leadIsCurrent && isPlaying,
                    onOpen = { onSongClick(leadSong) },
                    onPlayPause = {
                        if (leadIsCurrent) onTogglePlayPause() else onSongClick(leadSong)
                    }
                )
            }
        }

        // ── Selección rápida: columnas de 4 filas que se deslizan ─────────
        if (pickPool.isNotEmpty()) {
            item(key = "picks") {
                SectionHeader(title = strings.quickPicks)
                val pages = remember(pickPool) { pickPool.chunked(4) }
                val pager = rememberPagerState(pageCount = { pages.size })
                HorizontalPager(
                    state = pager,
                    pageSize = PageSize.Fill,
                    contentPadding = PaddingValues(end = 36.dp),
                    verticalAlignment = Alignment.Top
                ) { page ->
                    Column {
                        pages[page].forEach { song ->
                            TrackRow(
                                song = song,
                                isCurrent = currentPlayingSong?.id == song.id,
                                isPlaying = isPlaying,
                                onClick = { onSongClick(song) },
                                onOptionsClick = { onSongOptionsClick(song) }
                            )
                        }
                    }
                }
            }
        }

        // ── Historial reciente: fundas en fila ────────────────────────────
        if (recentSongs.isNotEmpty()) {
            item(key = "recent") {
                SectionHeader(title = strings.recentHistory)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = AuraGutter),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(recentSongs, key = { "rec_${it.id}" }) { song ->
                        SleeveTile(
                            title = song.title,
                            subtitle = song.artist,
                            thumbnailUrl = song.thumbnailUrl,
                            id = song.id,
                            artist = song.artist,
                            isCurrent = currentPlayingSong?.id == song.id,
                            isPlaying = isPlaying,
                            onClick = { onSongClick(song) }
                        )
                    }
                }
            }
        }

        // ── Más escuchados: ranking con numerales grandes ─────────────────
        item(key = "top_header") {
            SectionHeader(title = strings.mostListened)
        }
        if (topTracks.isEmpty()) {
            item(key = "top_empty") {
                Text(
                    text = strings.emptyTopTracksHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = AuraGutter)
                )
            }
        } else {
            itemsIndexed(topTracks.take(5), key = { _, s -> "top_${s.id}" }) { idx, song ->
                RankedRow(
                    rank = idx + 1,
                    song = song,
                    isCurrent = currentPlayingSong?.id == song.id,
                    isPlaying = isPlaying,
                    onClick = { onSongClick(song) },
                    onOptionsClick = { onSongOptionsClick(song) }
                )
            }
        }

        // ── Artistas ──────────────────────────────────────────────────────
        if (popularArtists.isNotEmpty()) {
            item(key = "artists") {
                SectionHeader(
                    title = strings.popularArtists,
                    actionLabel = if (showAllArtists) strings.showLess else strings.seeAll,
                    onAction = { showAllArtists = !showAllArtists }
                )
                if (showAllArtists) {
                    Column(
                        modifier = Modifier.padding(horizontal = AuraGutter),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        popularArtists.chunked(4).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { artist ->
                                    ArtistDisc(
                                        artist = artist,
                                        onClick = { onArtistClick(artist) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = AuraGutter),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(popularArtists, key = { "art_${it.id}" }) { artist ->
                            ArtistDisc(
                                artist = artist,
                                onClick = { onArtistClick(artist) },
                                modifier = Modifier.width(88.dp)
                            )
                        }
                    }
                }
            }
        }

        // ── Álbumes ───────────────────────────────────────────────────────
        if (featuredAlbums.isNotEmpty()) {
            item(key = "albums") {
                SectionHeader(title = strings.featuredAlbums)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = AuraGutter),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featuredAlbums, key = { "alb_${it.id}" }) { album ->
                        SleeveTile(
                            title = album.title,
                            subtitle = listOfNotNull(album.artist.takeIf { it.isNotBlank() }, album.year)
                                .joinToString(" · "),
                            thumbnailUrl = album.thumbnailUrl,
                            id = album.id,
                            artist = album.artist,
                            width = 148,
                            onClick = { onAlbumClick(album) }
                        )
                    }
                }
            }
        }

        // ── Tendencias ────────────────────────────────────────────────────
        if (trendingSongs.isNotEmpty()) {
            item(key = "trend_header") {
                SectionHeader(title = strings.globalTrends)
            }
            itemsIndexed(trendingSongs, key = { idx, s -> "trend_${idx}_${s.id}" }) { index, song ->
                TrackRow(
                    song = song,
                    index = index + 1,
                    isCurrent = currentPlayingSong?.id == song.id,
                    isPlaying = isPlaying,
                    onClick = { onSongClick(song) },
                    onOptionsClick = { onSongOptionsClick(song) }
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    userName: String?,
    avatarUrl: String,
    onProfileClick: () -> Unit,
) {
    val strings = LocalAuraStrings.current
    val now = remember { LocalDateTime.now() }
    val locale = Locale.getDefault()
    val dateLine = remember(now, locale) {
        val day = now.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).trimEnd('.')
        val date = now.format(DateTimeFormatter.ofPattern("d MMM", locale)).trimEnd('.')
        "$day · $date"
    }
    val greeting = when (now.hour) {
        in 5..11 -> strings.greetMorning
        in 12..19 -> strings.greetAfternoon
        else -> strings.greetEvening
    }
    val firstName = userName?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AuraGutter, end = AuraGutter, top = 18.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Eyebrow(dateLine)
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (firstName != null) "$greeting,\n$firstName" else greeting,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl.isNotBlank()) {
                AuraCover(
                    thumbnailUrl = avatarUrl,
                    title = userName.orEmpty(),
                    isArtist = true,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (firstName != null) {
                Text(
                    text = firstName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = strings.settings,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LeadTrack(
    song: Song,
    label: String,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onOpen: () -> Unit,
    onPlayPause: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 22.dp)
    ) {
        Hairline(modifier = Modifier.padding(horizontal = AuraGutter))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(horizontal = AuraGutter, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuraCover(
                thumbnailUrl = song.thumbnailUrl,
                id = song.id,
                title = song.title,
                artist = song.artist,
                modifier = Modifier
                    .size(124.dp)
                    .shadow(12.dp, CoverShape, clip = false)
                    .clip(CoverShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCurrent) {
                        NowPlayingBars(isPlaying = isPlaying, size = 10.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Eyebrow(label, color = if (isCurrent) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    if (song.durationSeconds > 0) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = formatDuration(song.durationSeconds),
                            style = MonoLabel,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Hairline(modifier = Modifier.padding(horizontal = AuraGutter))
    }
}

@Composable
private fun SleeveTile(
    title: String,
    subtitle: String,
    thumbnailUrl: String,
    id: String,
    artist: String,
    onClick: () -> Unit,
    width: Int = 132,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
) {
    Column(
        modifier = Modifier
            .width(width.dp)
            .clickable(onClick = onClick)
    ) {
        Box {
            AuraCover(
                thumbnailUrl = thumbnailUrl,
                id = id,
                title = title,
                artist = artist,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(CoverShape),
                contentScale = ContentScale.Crop
            )
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    NowPlayingBars(isPlaying = isPlaying, size = 11.dp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RankedRow(
    rank: Int,
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = AuraGutter, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RankNumeral(rank = rank, highlighted = isCurrent, modifier = Modifier.width(34.dp))
        AuraCover(
            thumbnailUrl = song.thumbnailUrl,
            id = song.id,
            title = song.title,
            artist = song.artist,
            modifier = Modifier
                .size(52.dp)
                .clip(CoverShape),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isCurrent) {
                    NowPlayingBars(isPlaying = isPlaying, size = 10.dp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(onClick = onOptionsClick) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Más opciones",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ArtistDisc(
    artist: Artist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        AuraCover(
            thumbnailUrl = artist.thumbnailUrl,
            id = artist.id,
            title = artist.name,
            isArtist = true,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, fontSize = 12.5.sp),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** Fila de canción con ranking opcional. Se mantiene por compatibilidad con otras pantallas. */
@Composable
fun SongListRow(
    rank: Int? = null,
    song: Song,
    isCurrent: Boolean = false,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TrackRow(
        song = song,
        index = rank,
        isCurrent = isCurrent,
        onClick = onClick,
        onOptionsClick = onOptionsClick,
        modifier = modifier
    )
}
