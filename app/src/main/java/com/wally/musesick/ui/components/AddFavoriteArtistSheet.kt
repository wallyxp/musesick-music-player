package com.wally.musesick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFavoriteArtistSheet(
    favoriteArtists: List<Artist>,
    searchResults: List<Artist>,
    isSearching: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onAddFavorite: (Artist) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onDismiss: () -> Unit,
    isCustomImageTheme: Boolean = false,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var searchQuery by remember { mutableStateOf("") }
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
                title = "Favourite Artists",
                subtitle = "Keep your favourite artists one tap away",
                onClose = onDismiss
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    onSearchQueryChange(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search artist by name...", color = AppleMenuMutedText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = dynamicAccent
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            onSearchQueryChange("")
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = AppleMenuMutedText
                            )
                        }
                    }
                },
                colors = appleMenuTextFieldColors()
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isSearching -> {
                    AppleMenuGroup {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = dynamicAccent)
                        }
                    }
                }
                searchQuery.isNotBlank() -> {
                    AppleMenuSectionHeader("SEARCH RESULTS")
                    if (searchResults.isEmpty()) {
                        AppleMenuGroup {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No artists found for \"$searchQuery\"",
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
                                    .heightIn(max = 380.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                itemsIndexed(searchResults, key = { _, a -> a.id }) { index, artist ->
                                    val isFav = favoriteArtists.any { it.id == artist.id }
                                    ArtistFavoriteRowItem(
                                        artist = artist,
                                        isFavorite = isFav,
                                        onToggle = {
                                            if (isFav) {
                                                onRemoveFavorite(artist.id)
                                            } else {
                                                onAddFavorite(artist)
                                            }
                                        }
                                    )
                                    if (index < searchResults.lastIndex) {
                                        AppleMenuInsetDivider(startPadding = 72.dp)
                                    }
                                }
                            }
                        }
                    }
                }
                favoriteArtists.isNotEmpty() -> {
                    AppleMenuSectionHeader("CURRENT FAVOURITES (${favoriteArtists.size})")
                    AppleMenuGroup {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 380.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            itemsIndexed(favoriteArtists, key = { _, a -> a.id }) { index, artist ->
                                ArtistFavoriteRowItem(
                                    artist = artist,
                                    isFavorite = true,
                                    onToggle = { onRemoveFavorite(artist.id) }
                                )
                                if (index < favoriteArtists.lastIndex) {
                                    AppleMenuInsetDivider(startPadding = 72.dp)
                                }
                            }
                        }
                    }
                }
                else -> {
                    AppleMenuGroup {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(dynamicAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = dynamicAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No Favourite Artists Yet",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Search above to add artists to your collection",
                                    fontSize = 13.sp,
                                    color = AppleMenuMutedText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtistFavoriteRowItem(
    artist: Artist,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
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
                    modifier = Modifier.size(22.dp)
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
            Text(
                text = "Artist",
                fontSize = 12.5.sp,
                color = AppleMenuMutedText
            )
        }

        IconButton(
            onClick = onToggle,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                tint = if (isFavorite) dynamicAccent else AppleMenuMutedText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

