package com.auramusic.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.auramusic.app.AuraApplication
import com.auramusic.app.data.models.LyricLine
import com.auramusic.app.data.models.PlayerBackdropMode
import com.auramusic.app.data.models.Song
import com.auramusic.app.i18n.LocalAuraStrings
import com.auramusic.app.playback.PlaybackState
import com.auramusic.app.ui.components.AuraCover
import com.auramusic.app.ui.components.AuraPlayerBackdrop
import com.auramusic.app.ui.components.CoverVisualData
import com.auramusic.app.ui.components.Eyebrow
import com.auramusic.app.ui.theme.MonoLabel
import com.auramusic.app.utils.formatDuration

/**
 * Reproductor "Estudio" (estilo por defecto).
 *
 * Jerarquía clara de arriba abajo: de dónde suena → portada → título → línea de tiempo →
 * transporte → herramientas. Sin halos ni tarjetas: el color lo pone la portada a través
 * del fondo, y el único elemento sólido es el botón de reproducir.
 */
@Composable
internal fun StudioPlayerLayout(
    song: Song,
    nextSong: Song?,
    playbackState: PlaybackState,
    visualData: CoverVisualData,
    backdropMode: PlayerBackdropMode,
    progress: Float,
    totalSeconds: Long,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCycleStyle: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onSeek: (Float) -> Unit,
    onBackClick: () -> Unit,
    onLyricsClick: () -> Unit,
    onQueueClick: () -> Unit,
    onAudioLabClick: () -> Unit,
    onOptionsClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAuraStrings.current
    val onBlur = backdropMode == PlayerBackdropMode.SOFT_BLUR &&
        MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fg = if (onBlur) Color(0xFFF4EFE6) else MaterialTheme.colorScheme.onBackground
    val fgMuted = fg.copy(alpha = 0.62f)
    val accent = MaterialTheme.colorScheme.primary

    // Letras: sólo la línea activa, como subtítulo bajo los controles.
    var lyrics by remember(song.id) { mutableStateOf<List<LyricLine>>(emptyList()) }
    LaunchedEffect(song.id) {
        lyrics = runCatching { AuraApplication.repository.fetchSyncedLyrics(song) }.getOrDefault(emptyList())
    }
    val livePos = playbackState.currentPositionMs + playbackState.lyricsOffsetMs
    val activeLine = remember(lyrics, livePos / 250) {
        if (lyrics.isEmpty()) null
        else lyrics.lastOrNull { it.timeMs <= livePos + 300L }?.text?.takeIf { it.isNotBlank() }
    }

    var dismissDrag by remember { mutableFloatStateOf(0f) }
    var coverDrag by remember(song.id) { mutableFloatStateOf(0f) }
    val coverScale by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "coverScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { translationY = dismissDrag.coerceAtLeast(0f) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dismissDrag = 0f },
                    onVerticalDrag = { _, dy -> dismissDrag = (dismissDrag + dy).coerceAtLeast(0f) },
                    onDragEnd = {
                        if (dismissDrag > 160f) onBackClick()
                        dismissDrag = 0f
                    },
                    onDragCancel = { dismissDrag = 0f }
                )
            }
    ) {
        AuraPlayerBackdrop(
            mode = backdropMode,
            visualData = visualData,
            isPlaying = playbackState.isPlaying,
            haloCenterYFraction = 0.3f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            // ── Barra superior ───────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick, modifier = Modifier.offset(x = (-12).dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Cerrar", tint = fg, modifier = Modifier.size(28.dp))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Eyebrow(strings.playingFrom, color = fgMuted)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = song.album?.takeIf { it.isNotBlank() } ?: song.artist,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { onOptionsClick(song) }, modifier = Modifier.offset(x = 12.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = fg)
                }
            }

            // ── Portada ──────────────────────────────────────────────────
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val side: Dp = minOf(maxWidth, maxHeight - 16.dp)
                Box(
                    modifier = Modifier
                        .size(side)
                        .graphicsLayer {
                            scaleX = coverScale
                            scaleY = coverScale
                            translationX = (coverDrag * 0.3f).coerceIn(-80f, 80f)
                            rotationZ = (coverDrag * 0.004f).coerceIn(-2f, 2f)
                        }
                        .shadow(28.dp, RoundedCornerShape(8.dp), ambientColor = Color.Black, spotColor = Color.Black)
                        .clip(RoundedCornerShape(8.dp))
                        .pointerInput(song.id) {
                            detectHorizontalDragGestures(
                                onDragStart = { coverDrag = 0f },
                                onHorizontalDrag = { change, dx ->
                                    change.consume()
                                    coverDrag += dx
                                },
                                onDragEnd = {
                                    if (coverDrag < -110f) onNext() else if (coverDrag > 110f) onPrevious()
                                    coverDrag = 0f
                                },
                                onDragCancel = { coverDrag = 0f }
                            )
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = { onToggleFavorite() })
                        }
                ) {
                    AuraCover(
                        thumbnailUrl = song.thumbnailUrl,
                        id = song.id,
                        title = song.title,
                        artist = song.artist,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // ── Título y favorito ────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = fg,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(initialDelayMillis = 2000)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = fgMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.offset(x = 10.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                        tint = if (isFavorite) accent else fg,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // ── Línea de tiempo ──────────────────────────────────────────
            TimelineScrubber(
                progress = progress,
                durationMs = totalSeconds * 1000L,
                trackColor = fg.copy(alpha = 0.18f),
                fillColor = fg,
                onSeek = onSeek
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDuration((progress * totalSeconds).toLong()),
                    style = MonoLabel,
                    color = fgMuted,
                    modifier = Modifier.widthIn(min = 44.dp)
                )
                Text(
                    text = playbackState.streamQualityLabel.replace("•", "·"),
                    style = MonoLabel.copy(fontSize = MonoLabel.fontSize * 0.92f),
                    color = fgMuted.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "-" + formatDuration((totalSeconds - (progress * totalSeconds).toLong()).coerceAtLeast(0)),
                    style = MonoLabel,
                    color = fgMuted,
                    textAlign = TextAlign.End,
                    modifier = Modifier.widthIn(min = 44.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            // ── Transporte ───────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToggleGlyph(Icons.Default.Shuffle, "Aleatorio", playbackState.isShuffleEnabled, fg, accent, onShuffle)
                IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = fg, modifier = Modifier.size(38.dp))
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(fg)
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    val iconTint = if (fg.luminance() > 0.5f) Color(0xFF12110F) else Color.White
                    if (playbackState.isLoading) {
                        CircularProgressIndicator(color = iconTint, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
                    } else {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (playbackState.isPlaying) "Pausar" else "Reproducir",
                            tint = iconTint,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = fg, modifier = Modifier.size(38.dp))
                }
                ToggleGlyph(Icons.Default.Repeat, "Repetir", playbackState.isRepeatEnabled, fg, accent, onRepeat)
            }

            Spacer(Modifier.height(18.dp))

            // ── Subtítulo: letra activa o siguiente pista ────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = if (activeLine != null) onLyricsClick else onQueueClick),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activeLine ?: nextSong?.let { "${strings.upNext}: ${it.title} — ${it.artist}" } ?: "",
                    transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                    label = "lyricTicker"
                ) { line ->
                    Text(
                        text = line,
                        style = if (activeLine != null) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
                        else MaterialTheme.typography.bodySmall,
                        color = if (activeLine != null) fg.copy(alpha = 0.9f) else fgMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // ── Herramientas ─────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                ToolButton(Icons.Outlined.Lyrics, strings.lyrics.lowercase().replaceFirstChar { it.uppercase() }, fgMuted, onLyricsClick, Modifier.weight(1f))
                ToolButton(Icons.Outlined.Tune, "AudioLab", fgMuted, onAudioLabClick, Modifier.weight(1f))
                ToolButton(Icons.Outlined.Palette, "Estilo", fgMuted, onCycleStyle, Modifier.weight(1f))
                ToolButton(Icons.AutoMirrored.Filled.QueueMusic, strings.queue, fgMuted, onQueueClick, Modifier.weight(1f))
            }
        }
    }
}

/** Línea de tiempo fina que engorda al tocarla; arrastre con vista previa antes de buscar. */
@Composable
internal fun TimelineScrubber(
    progress: Float,
    trackColor: Color,
    fillColor: Color,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 0L,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val shown = if (dragging) dragFraction else progress.coerceIn(0f, 1f)
    val thickness by animateFloatAsState(if (dragging) 7f else 3.5f, tween(160), label = "scrubThick")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(durationMs) {
                detectTapGestures { pos ->
                    onSeek((pos.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(durationMs) {
                detectHorizontalDragGestures(
                    onDragStart = { pos ->
                        dragging = true
                        dragFraction = (pos.x / size.width).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        onSeek(dragFraction)
                        dragging = false
                    },
                    onDragCancel = { dragging = false }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
            val y = size.height / 2f
            val stroke = thickness * density / 2f
            drawLine(trackColor, Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
            if (shown > 0f) {
                drawLine(fillColor, Offset(0f, y), Offset(size.width * shown, y), stroke, StrokeCap.Round)
            }
            val knob = if (dragging) 7.dp.toPx() else 5.dp.toPx()
            drawCircle(fillColor, radius = knob, center = Offset(size.width * shown, y))
        }
    }
}

@Composable
private fun ToggleGlyph(
    icon: ImageVector,
    label: String,
    active: Boolean,
    fg: Color,
    accent: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = label, tint = if (active) accent else fg.copy(alpha = 0.62f), modifier = Modifier.size(22.dp))
        }
        Box(
            Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color.Transparent)
        )
    }
}

@Composable
private fun ToolButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
