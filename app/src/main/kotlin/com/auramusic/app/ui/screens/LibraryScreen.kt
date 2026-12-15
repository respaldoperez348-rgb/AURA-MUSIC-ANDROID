package com.auramusic.app.ui.screens

import com.auramusic.app.ui.components.CoverShape
import com.auramusic.app.ui.components.TrackRow
import com.auramusic.app.ui.components.SectionHeader
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.auramusic.app.ui.theme.MonoLabel
import com.auramusic.app.ui.components.Hairline
import com.auramusic.app.ui.components.AuraGutter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auramusic.app.data.models.Album
import com.auramusic.app.data.models.Song
import com.auramusic.app.data.repository.UserPlaylist
import com.auramusic.app.i18n.LocalAuraStrings
import com.auramusic.app.ui.components.AuraCover


@Composable
fun LibraryScreen(
    favoritesCount: Int,
    followingCount: Int,
    albumsCount: Int,
    downloadsCount: Int,
    playlistsCount: Int,
    offlineMode: Boolean = false,
    userPlaylists: List<UserPlaylist> = emptyList(),
    recentAlbums: List<Album>,
    recentFavorites: List<Song> = emptyList(),
    onAlbumClick: (Album) -> Unit,
    onPlaylistClick: (UserPlaylist) -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onSongOptionsClick: (Song) -> Unit = {},
    onCategoryClick: (String) -> Unit,
    onCreatePlaylist: (String) -> Unit = {},
    onImportClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    onToggleOfflineMode: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAuraStrings.current
    val primaryColor = MaterialTheme.colorScheme.primary

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Nueva playlist", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Ej. Mix Nocturno") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPlaylistName.isNotBlank()) {
                            onCreatePlaylist(newPlaylistName.trim())
                            newPlaylistName = ""
                            showCreatePlaylistDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Crear", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 185.dp)
    ) {
        // Cabecera: título en serif y acciones como glifos simples
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = AuraGutter, end = 8.dp, top = 22.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.library,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showCreatePlaylistDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva playlist", tint = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = onToggleOfflineMode) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = strings.offlineMode,
                        tint = if (offlineMode) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(onClick = onStatsClick) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = strings.statsRecap,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            if (offlineMode) {
                Text(
                    text = strings.offlineModeActive,
                    style = MaterialTheme.typography.bodySmall,
                    color = primaryColor,
                    modifier = Modifier.padding(horizontal = AuraGutter)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Índice de la biblioteca: filas con contador a la derecha, separadas por líneas finas
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Hairline(modifier = Modifier.padding(horizontal = AuraGutter))
                LibraryIndexRow(Icons.Default.Favorite, strings.favorites, favoritesCount.toString(), primaryColor) { onCategoryClick("Favorito") }
                LibraryIndexRow(Icons.Default.Download, strings.downloaded, downloadsCount.toString()) { onCategoryClick("Descargados") }
                LibraryIndexRow(Icons.AutoMirrored.Filled.PlaylistPlay, strings.playlists, playlistsCount.toString()) { onCategoryClick("Playlist") }
                LibraryIndexRow(Icons.Default.Album, strings.albums, albumsCount.toString()) { onCategoryClick("Álbumes") }
                LibraryIndexRow(Icons.Default.People, strings.following, followingCount.toString()) { onCategoryClick("Seguidos") }
                LibraryIndexRow(Icons.Default.Folder, strings.localMusic, strings.localFormatHint, onClick = onImportClick)
            }
        }

        // Importar: enlace de texto, sin banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onImportClick() }
                    .padding(horizontal = AuraGutter, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.importMusic,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.importSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Playlists del usuario: fundas cuadradas en fila
        if (userPlaylists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.yourPlaylists,
                    actionLabel = strings.seeAll,
                    onAction = { onCategoryClick("Playlist") }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = AuraGutter),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(userPlaylists, key = { "pl_card_${it.id}" }) { playlist ->
                        Column(
                            modifier = Modifier
                                .width(128.dp)
                                .clickable { onPlaylistClick(playlist) }
                        ) {
                            val coverUrl = playlist.songs.firstOrNull()?.thumbnailUrl.orEmpty()
                            Box(
                                modifier = Modifier
                                    .size(128.dp)
                                    .clip(CoverShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                if (coverUrl.isNotBlank()) {
                                    AuraCover(
                                        thumbnailUrl = coverUrl,
                                        id = playlist.id,
                                        title = playlist.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = playlist.title.take(1).uppercase(),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = playlist.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.songsCount(playlist.songs.size),
                                style = MonoLabel,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Añadidos recientemente
        item {
            SectionHeader(title = strings.recentlyAdded)
        }

        if (recentAlbums.isEmpty() && recentFavorites.isEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = AuraGutter)) {
                    Text(
                        text = strings.emptyLibraryTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.emptyLibrarySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(recentAlbums, key = { "lib_alb_${it.id}" }) { album ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAlbumClick(album) }
                        .padding(horizontal = AuraGutter, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AuraCover(
                        thumbnailUrl = album.thumbnailUrl,
                        id = album.id,
                        title = album.title,
                        artist = album.artist,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CoverShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = album.title,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOfNotNull(strings.albums, album.artist.takeIf { it.isNotBlank() }).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            items(recentFavorites.take(5), key = { "lib_fav_${it.id}" }) { song ->
                TrackRow(
                    song = song,
                    onClick = { onSongClick(song) },
                    onOptionsClick = { onSongOptionsClick(song) }
                )
            }
        }
    }
}

@Composable
private fun LibraryIndexRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    meta: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = AuraGutter, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = meta,
                style = MonoLabel.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
        Hairline(modifier = Modifier.padding(horizontal = AuraGutter))
    }
}
