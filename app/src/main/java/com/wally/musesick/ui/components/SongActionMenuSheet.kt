package com.wally.musesick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wally.musesick.model.Track

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongActionMenuSheet(
    track: Track,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToExistingPlaylist: () -> Unit,
    onAddToNewPlaylist: () -> Unit,
    onDismiss: () -> Unit,
    isDownloaded: Boolean = false,
    downloadProgress: Float? = null,
    onDownload: () -> Unit = {},
    onRemoveDownload: () -> Unit = {},
    isCustomImageTheme: Boolean = false,
    customThemeImagePath: String? = null,
    customThemeImageRes: Int? = null,
    ambientBrush: Brush? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppleMenuBg,
        contentColor = Color.White,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { AppleMenuDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppleMenuBg)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = 24.dp)
        ) {
            AppleMenuGroup {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppleMenuCardBg)
                            .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!track.thumbnailUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = track.thumbnailUrl,
                                contentDescription = track.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            NothingFormatBadge(
                                label = track.audioFormat.label,
                                isHighlighted = track.isLocal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${track.artist} · ${track.audioFormat.label}",
                            fontSize = 13.sp,
                            color = AppleMenuMutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AppleMenuSectionHeader("PLAYBACK")
            AppleMenuGroup {
                AppleMenuRow(
                    icon = Icons.Default.PlayArrow,
                    iconTint = dynamicAccent,
                    title = "Play Now",
                    onClick = {
                        onPlayNow()
                        onDismiss()
                    }
                )
                AppleMenuInsetDivider()
                AppleMenuRow(
                    icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                    iconTint = dynamicAccent,
                    title = "Play Next",
                    onClick = {
                        onPlayNext()
                        onDismiss()
                    }
                )
                AppleMenuInsetDivider()
                AppleMenuRow(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    iconTint = dynamicAccent,
                    title = "Add to Queue",
                    onClick = {
                        onAddToQueue()
                        onDismiss()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AppleMenuSectionHeader("PLAYLISTS")
            AppleMenuGroup {
                AppleMenuRow(
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    iconTint = dynamicAccent,
                    title = "Add to Existing Playlist",
                    showChevron = true,
                    onClick = onAddToExistingPlaylist
                )
                AppleMenuInsetDivider()
                AppleMenuRow(
                    icon = Icons.Default.Add,
                    iconTint = dynamicAccent,
                    title = "Add to New Playlist",
                    showChevron = true,
                    onClick = onAddToNewPlaylist
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AppleMenuSectionHeader("OFFLINE")
            AppleMenuGroup {
                when {
                    isDownloaded -> {
                        AppleMenuRow(
                            icon = Icons.Default.CheckCircle,
                            iconTint = dynamicAccent,
                            title = "Downloaded",
                            trailingValue = "Remove",
                            onClick = {
                                onRemoveDownload()
                                onDismiss()
                            }
                        )
                    }
                    downloadProgress != null -> {
                        AppleMenuRow(
                            icon = Icons.Default.Downloading,
                            iconTint = dynamicAccent,
                            title = "Downloading",
                            trailingValue = "${(downloadProgress * 100).toInt()}%",
                            isLoading = true,
                            onClick = {}
                        )
                    }
                    else -> {
                        AppleMenuRow(
                            icon = Icons.Default.Download,
                            iconTint = dynamicAccent,
                            title = "Download Song",
                            onClick = {
                                onDownload()
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}


