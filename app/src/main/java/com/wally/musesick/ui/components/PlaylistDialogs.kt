package com.wally.musesick.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.Track
import com.wally.musesick.model.YouTubePlaylistData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlaylistSheet(
    initialTrack: Track? = null,
    onCreatePlaylist: (title: String, imageUri: Uri?) -> Unit,
    onImportJson: (String) -> Unit,
    isImportingYtPlaylist: Boolean = false,
    ytPlaylistPreview: YouTubePlaylistData? = null,
    ytPlaylistImportError: String? = null,
    onFetchYtPlaylist: (String) -> Unit = {},
    onConfirmImportYtPlaylist: (customTitle: String?) -> Unit = {},
    onClearYtPreview: () -> Unit = {},
    onDismiss: () -> Unit,
    isCustomImageTheme: Boolean = false,
    customThemeImagePath: String? = null,
    customThemeImageRes: Int? = null,
    ambientBrush: Brush? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var title by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showYtImportDialog by remember { mutableStateOf(false) }

    val dynamicAccent = MaterialTheme.colorScheme.primary

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    val context = LocalContext.current

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                    ?: return@rememberLauncherForActivityResult
                onImportJson(json)
                onDismiss()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (showYtImportDialog) {
        var ytUrl by remember { mutableStateOf("") }
        var customTitle by remember(ytPlaylistPreview) { mutableStateOf(ytPlaylistPreview?.title ?: "") }
        val clipboardManager = LocalClipboardManager.current

        AlertDialog(
            onDismissRequest = {
                showYtImportDialog = false
                onClearYtPreview()
            },
            containerColor = AppleMenuBg,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "Import YouTube Playlist",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Paste a YouTube Music or YouTube playlist link to import its tracks into a new playlist.",
                        fontSize = 13.5.sp,
                        color = AppleMenuMutedText
                    )

                    OutlinedTextField(
                        value = ytUrl,
                        onValueChange = { ytUrl = it },
                        placeholder = { Text("Paste playlist link or ID...", color = AppleMenuMutedText) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = appleMenuTextFieldColors(),
                        trailingIcon = {
                            IconButton(onClick = {
                                val clip = clipboardManager.getText()?.text
                                if (!clip.isNullOrBlank()) {
                                    ytUrl = clip.trim()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = dynamicAccent
                                )
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { onFetchYtPlaylist(ytUrl) },
                            enabled = ytUrl.isNotBlank() && !isImportingYtPlaylist,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = dynamicAccent,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            if (isImportingYtPlaylist) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Fetching...")
                            } else {
                                Text("Fetch Playlist", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (!ytPlaylistImportError.isNullOrBlank()) {
                        Text(
                            text = ytPlaylistImportError,
                            fontSize = 12.5.sp,
                            color = AppleMenuDestructiveRed
                        )
                    }

                    if (ytPlaylistPreview != null) {
                        AppleMenuGroup {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AppleMenuCardBg)
                                        .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!ytPlaylistPreview.thumbnailUrl.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = ytPlaylistPreview.thumbnailUrl,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                            contentDescription = null,
                                            tint = dynamicAccent
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ytPlaylistPreview.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ytPlaylistPreview.tracks.size} songs · ${ytPlaylistPreview.author ?: "YouTube"}",
                                        fontSize = 12.5.sp,
                                        color = AppleMenuMutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = customTitle,
                            onValueChange = { customTitle = it },
                            label = { Text("Playlist Title (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = appleMenuTextFieldColors()
                        )
                    }
                }
            },
            confirmButton = {
                if (ytPlaylistPreview != null) {
                    Button(
                        onClick = {
                            onConfirmImportYtPlaylist(customTitle)
                            showYtImportDialog = false
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = dynamicAccent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Import (${ytPlaylistPreview.tracks.size} songs)", fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showYtImportDialog = false
                        onClearYtPreview()
                    }
                ) {
                    Text("Cancel", color = AppleMenuMutedText)
                }
            }
        )
    }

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
                .padding(top = 6.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppleMenuHeader(
                title = "New Playlist",
                subtitle = "Create a playlist or import songs",
                onClose = onDismiss
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Cover Image Picker
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppleMenuCardBg)
                    .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(16.dp))
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (selectedImageUri != null) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Playlist Cover",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(dynamicAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Photo",
                                tint = dynamicAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add Photo",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = dynamicAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Details Section
            AppleMenuSectionHeader(
                title = "DETAILS",
                modifier = Modifier.align(Alignment.Start)
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Playlist Name") },
                placeholder = { Text("e.g. Heavy Prog, Late Night Chill", color = AppleMenuMutedText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = appleMenuTextFieldColors()
            )

            if (initialTrack != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AppleMenuGroup {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppleMenuIconBadge(
                            icon = Icons.AutoMirrored.Filled.QueueMusic,
                            iconTint = dynamicAccent
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Adding: ${initialTrack.title}",
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Import Options Section (grouped Apple Settings style)
            AppleMenuSectionHeader(
                title = "IMPORT",
                modifier = Modifier.align(Alignment.Start)
            )
            AppleMenuGroup {
                AppleMenuRow(
                    icon = Icons.Default.FileUpload,
                    iconTint = dynamicAccent,
                    title = "Import from JSON File",
                    showChevron = true,
                    onClick = { jsonImportLauncher.launch("application/json") }
                )
                AppleMenuInsetDivider()
                AppleMenuRow(
                    icon = Icons.Default.Link,
                    iconTint = dynamicAccent,
                    title = "Import from YouTube Music URL",
                    showChevron = true,
                    onClick = { showYtImportDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.5.dp, AppleMenuHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AppleMenuCardBg,
                        contentColor = Color.White
                    )
                ) {
                    Text("Cancel", fontWeight = FontWeight.Medium)
                }

                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreatePlaylist(title.trim(), selectedImageUri)
                            onDismiss()
                        }
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dynamicAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Create", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExistingPlaylistSheet(
    playlists: List<Playlist>,
    track: Track,
    onSelectPlaylist: (Playlist) -> Unit,
    onCreateNewClick: () -> Unit,
    onDismiss: () -> Unit,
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
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 6.dp, bottom = 24.dp)
        ) {
            AppleMenuHeader(
                title = "Add to Playlist",
                subtitle = track.title,
                onClose = onDismiss
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppleMenuGroup {
                AppleMenuRow(
                    icon = Icons.Default.Add,
                    iconTint = dynamicAccent,
                    title = "New Playlist",
                    subtitle = "Create with custom photo",
                    showChevron = true,
                    onClick = onCreateNewClick
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            AppleMenuSectionHeader("YOUR PLAYLISTS")

            if (playlists.isEmpty()) {
                AppleMenuGroup {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No existing playlists yet.",
                            fontSize = 14.sp,
                            color = AppleMenuMutedText
                        )
                    }
                }
            } else {
                AppleMenuGroup {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        itemsIndexed(playlists, key = { _, it -> it.id }) { index, playlist ->
                            val alreadyInPlaylist = playlist.tracks.any { it.id == track.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectPlaylist(playlist)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AppleMenuCardBg)
                                        .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!playlist.imageUri.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = playlist.imageUri,
                                            contentDescription = playlist.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                            contentDescription = null,
                                            tint = dynamicAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = playlist.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${playlist.tracks.size} songs",
                                        fontSize = 12.5.sp,
                                        color = AppleMenuMutedText
                                    )
                                }

                                if (alreadyInPlaylist) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Added",
                                        tint = dynamicAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (index < playlists.lastIndex) {
                                AppleMenuInsetDivider(startPadding = 72.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlaylistSheet(
    playlist: Playlist,
    onSave: (title: String, newImageUri: Uri?, removeImage: Boolean) -> Unit,
    onDismiss: () -> Unit,
    isCustomImageTheme: Boolean = false,
    customThemeImagePath: String? = null,
    customThemeImageRes: Int? = null,
    ambientBrush: Brush? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var title by remember(playlist) { mutableStateOf(playlist.title) }
    var selectedImageUri by remember(playlist) { mutableStateOf<Uri?>(null) }
    var removeImage by remember(playlist) { mutableStateOf(false) }

    val dynamicAccent = MaterialTheme.colorScheme.primary

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            removeImage = false
        }
    }

    val hasCustomImage = (!removeImage && (selectedImageUri != null || !playlist.imageUri.isNullOrEmpty()))
    val isChanged = title.trim() != playlist.title || selectedImageUri != null || removeImage
    val isValid = title.isNotBlank() && isChanged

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
                .padding(top = 6.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppleMenuHeader(
                title = "Edit Playlist",
                subtitle = "Update cover photo or title",
                onClose = onDismiss
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Cover Image Picker
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppleMenuCardBg)
                    .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(16.dp))
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                when {
                    selectedImageUri != null -> {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Playlist Cover",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    !removeImage && !playlist.imageUri.isNullOrEmpty() -> {
                        AsyncImage(
                            model = playlist.imageUri,
                            contentDescription = "Playlist Cover",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(dynamicAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Add Photo",
                                    tint = dynamicAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Choose Photo",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = dynamicAccent
                            )
                        }
                    }
                }

                if (hasCustomImage) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.85f))
                            .border(0.5.dp, AppleMenuHairline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Change photo",
                            tint = dynamicAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { photoPickerLauncher.launch("image/*") }
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = dynamicAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasCustomImage) "Change Photo" else "Add Photo",
                        color = dynamicAccent,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (hasCustomImage) {
                    TextButton(
                        onClick = {
                            selectedImageUri = null
                            removeImage = true
                        }
                    ) {
                        Text(
                            text = "Remove Photo",
                            color = AppleMenuDestructiveRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AppleMenuSectionHeader(
                title = "PLAYLIST NAME",
                modifier = Modifier.align(Alignment.Start)
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Playlist Name") },
                placeholder = { Text("Enter playlist name", color = AppleMenuMutedText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = appleMenuTextFieldColors()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.5.dp, AppleMenuHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AppleMenuCardBg,
                        contentColor = Color.White
                    )
                ) {
                    Text("Cancel", fontWeight = FontWeight.Medium)
                }

                Button(
                    onClick = {
                        if (isValid) {
                            onSave(title.trim(), selectedImageUri, removeImage)
                            onDismiss()
                        }
                    },
                    enabled = isValid,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dynamicAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Save", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}


