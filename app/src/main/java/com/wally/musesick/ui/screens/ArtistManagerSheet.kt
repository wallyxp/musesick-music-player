package com.wally.musesick.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wally.musesick.model.Artist
import com.wally.musesick.ui.components.AppleMenuBg
import com.wally.musesick.ui.components.AppleMenuCardBg
import com.wally.musesick.ui.components.AppleMenuDestructiveRed
import com.wally.musesick.ui.components.AppleMenuDragHandle
import com.wally.musesick.ui.components.AppleMenuGroup
import com.wally.musesick.ui.components.AppleMenuHairline
import com.wally.musesick.ui.components.AppleMenuHeader
import com.wally.musesick.ui.components.AppleMenuInsetDivider
import com.wally.musesick.ui.components.AppleMenuMutedText
import com.wally.musesick.ui.components.AppleMenuSectionHeader
import com.wally.musesick.ui.components.appleMenuTextFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistManagerSheet(
    artists: List<Artist>,
    onToggleArtist: (Artist) -> Unit,
    onAddArtist: (String) -> Unit,
    onRemoveArtist: (Artist) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var newArtistName by remember { mutableStateOf("") }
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
                .padding(top = 6.dp, bottom = 20.dp)
                .fillMaxHeight(0.85f)
        ) {
            AppleMenuHeader(
                title = "Customize Artists",
                subtitle = "Choose artists to display or add your favorites",
                onClose = onDismiss
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newArtistName,
                    onValueChange = { newArtistName = it },
                    placeholder = { Text("Add artist (e.g. Periphery)", color = AppleMenuMutedText) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = appleMenuTextFieldColors()
                )
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (newArtistName.isNotBlank()) {
                            onAddArtist(newArtistName.trim())
                            newArtistName = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dynamicAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            AppleMenuSectionHeader("ARTISTS")

            AppleMenuGroup(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(
                        items = artists,
                        key = { _, it -> it.id },
                        contentType = { _, _ -> "artist" }
                    ) { index, artist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleArtist(artist) }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(AppleMenuCardBg)
                                    .border(0.5.dp, AppleMenuHairline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!artist.thumbnailUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = artist.thumbnailUrl,
                                        contentDescription = artist.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = dynamicAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = artist.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!artist.subtitle.isNullOrEmpty()) {
                                    Text(
                                        text = artist.subtitle,
                                        fontSize = 12.5.sp,
                                        color = AppleMenuMutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (artist.isCustom) {
                                IconButton(onClick = { onRemoveArtist(artist) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove",
                                        tint = AppleMenuDestructiveRed
                                    )
                                }
                            }

                            Checkbox(
                                checked = artist.isVisible,
                                onCheckedChange = { onToggleArtist(artist) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = dynamicAccent,
                                    uncheckedColor = AppleMenuMutedText,
                                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                        if (index < artists.lastIndex) {
                            AppleMenuInsetDivider(startPadding = 68.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = dynamicAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Save & Apply", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}


