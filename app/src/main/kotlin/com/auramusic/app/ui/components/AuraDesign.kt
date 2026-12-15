package com.auramusic.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auramusic.app.data.models.Song
import com.auramusic.app.ui.theme.AuraFonts
import com.auramusic.app.ui.theme.EyebrowLabel
import com.auramusic.app.ui.theme.MonoLabel
import com.auramusic.app.utils.formatDuration

/** Margen lateral único para toda la app: alinea títulos, filas y carruseles. */
val AuraGutter = 20.dp

/** Radio de las portadas cuadradas. Pequeño a propósito: se lee como una funda real. */
val CoverShape = RoundedCornerShape(4.dp)

/** Línea divisoria de 1px con la tinta del tema. */
@Composable
fun Hairline(modifier: Modifier = Modifier, alpha: Float = 0.08f) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = alpha))
    )
}

/** Rótulo pequeño en mono y versalitas. */
@Composable
fun Eyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text.uppercase(),
        style = EyebrowLabel,
        color = color,
        maxLines = 1,
        modifier = modifier
    )
}

/**
 * Encabezado de sección editorial: título en serif a la izquierda,
 * acción opcional en texto a la derecha, alineados por la línea base.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = AuraGutter, end = AuraGutter - 8.dp, top = 28.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (caption != null) {
                Eyebrow(caption)
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

/**
 * Indicador de "sonando ahora": tres barras de altura irregular.
 * Se congela (sin animación) cuando la reproducción está en pausa.
 */
@Composable
fun NowPlayingBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 14.dp,
) {
    val transition = rememberInfiniteTransition(label = "npBars")
    val a by transition.animateFloat(0.25f, 1f, infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "a")
    val b by transition.animateFloat(0.9f, 0.3f, infiniteRepeatable(tween(560, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    val c by transition.animateFloat(0.4f, 0.85f, infiniteRepeatable(tween(350, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "c")
    val heights = if (isPlaying) floatArrayOf(a, b, c) else floatArrayOf(0.35f, 0.6f, 0.45f)

    Canvas(modifier = modifier.size(size)) {
        val barW = this.size.width / 5f
        heights.forEachIndexed { i, h ->
            val barH = this.size.height * h
            drawRoundRect(
                color = color,
                topLeft = Offset(i * barW * 2f, this.size.height - barH),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 3f)
            )
        }
    }
}

/**
 * Fila de canción estándar. Numeración opcional en mono, portada pequeña,
 * título + "artista · duración". La canción en curso muestra el indicador
 * animado en lugar del número.
 */
@Composable
fun TrackRow(
    song: Song,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int? = null,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    showCover: Boolean = true,
    showDuration: Boolean = true,
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = AuraGutter, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (index != null) {
            Box(modifier = Modifier.width(30.dp), contentAlignment = Alignment.CenterStart) {
                if (isCurrent) {
                    NowPlayingBars(isPlaying = isPlaying, size = 13.dp)
                } else {
                    Text(
                        text = index.toString().padStart(2, '0'),
                        style = MonoLabel.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
        if (showCover) {
            AuraCover(
                thumbnailUrl = song.thumbnailUrl,
                id = song.id,
                title = song.title,
                artist = song.artist,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CoverShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (isCurrent) accent else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(1.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index == null && isCurrent) {
                    NowPlayingBars(isPlaying = isPlaying, size = 10.dp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (showDuration && song.durationSeconds > 0) {
                    Text(
                        text = " · " + formatDuration(song.durationSeconds),
                        style = MonoLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1
                    )
                }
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

/**
 * Pestañas de texto con subrayado corto en el acento. Sustituye a los chips en píldora.
 */
@Composable
fun TextTabs(
    tabs: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = AuraGutter - 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        itemsIndexed(tabs) { _, tab ->
            val isSel = tab == selected
            val underline by animateDpAsState(if (isSel) 16.dp else 0.dp, tween(220), label = "tabLine")
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 2.dp, vertical = 6.dp)
                    .padding(end = 14.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = tab,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isSel) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .width(underline)
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

/** Número grande en serif para rankings ("1", "2"...). */
@Composable
fun RankNumeral(rank: Int, highlighted: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = rank.toString(),
        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AuraFonts.Display),
        color = if (highlighted) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.32f),
        modifier = modifier
    )
}
