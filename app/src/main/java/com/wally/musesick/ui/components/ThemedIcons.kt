package com.wally.musesick.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import com.wally.musesick.R
import com.wally.musesick.model.AppTheme
import com.wally.musesick.ui.theme.LocalAppTheme

/**
 * Returns the Kenji Golden Retriever themed vector drawable resource ID for a given [ImageVector],
 * or null if no custom Kenji mapping is needed.
 */
@DrawableRes
fun kenjiIconResFor(imageVector: ImageVector): Int? {
    return when (imageVector) {
        Icons.Default.Home, Icons.Rounded.Home -> R.drawable.ic_kenji_home
        Icons.Default.Search, Icons.Rounded.Search -> R.drawable.ic_kenji_search
        Icons.AutoMirrored.Filled.QueueMusic, Icons.AutoMirrored.Rounded.QueueMusic,
        Icons.AutoMirrored.Rounded.FormatListBulleted -> R.drawable.ic_kenji_playlists
        Icons.Default.PlayArrow, Icons.Rounded.PlayArrow -> R.drawable.ic_kenji_play
        Icons.Default.Pause, Icons.Rounded.Pause -> R.drawable.ic_kenji_pause
        Icons.Default.FastForward, Icons.Rounded.FastForward,
        Icons.Default.SkipNext, Icons.Rounded.SkipNext -> R.drawable.ic_kenji_next
        Icons.Default.FastRewind, Icons.Rounded.FastRewind,
        Icons.Default.SkipPrevious, Icons.Rounded.SkipPrevious -> R.drawable.ic_kenji_prev
        Icons.Default.Favorite, Icons.Rounded.Favorite -> R.drawable.ic_kenji_heart
        Icons.Default.FavoriteBorder, Icons.Rounded.FavoriteBorder, Icons.Outlined.FavoriteBorder -> R.drawable.ic_kenji_heart_outline
        Icons.Default.Add, Icons.Rounded.Add -> R.drawable.ic_kenji_add
        Icons.Default.Shuffle, Icons.Rounded.Shuffle -> R.drawable.ic_kenji_shuffle
        Icons.Default.Repeat, Icons.Rounded.Repeat,
        Icons.Default.RepeatOne, Icons.Rounded.RepeatOne -> R.drawable.ic_kenji_repeat
        Icons.Default.Download, Icons.Rounded.Download -> R.drawable.ic_kenji_download
        Icons.Default.PhoneAndroid -> R.drawable.ic_kenji_device
        Icons.Default.Cloud -> R.drawable.ic_kenji_cloud
        Icons.Default.Refresh, Icons.Rounded.Refresh -> R.drawable.ic_kenji_refresh
        Icons.Default.MoreVert, Icons.Rounded.MoreVert, Icons.Default.MoreHoriz -> R.drawable.ic_kenji_more
        Icons.Default.MusicNote, Icons.Rounded.MusicNote,
        Icons.Default.Album -> R.drawable.ic_kenji_music_note
        Icons.Default.Share, Icons.Rounded.Share,
        Icons.Rounded.Speaker -> R.drawable.ic_kenji_share
        Icons.Default.Lyrics, Icons.Rounded.Lyrics,
        Icons.Default.ChatBubbleOutline, Icons.Rounded.ChatBubbleOutline -> R.drawable.ic_kenji_lyrics
        Icons.Default.VolumeUp, Icons.Rounded.VolumeUp,
        Icons.AutoMirrored.Rounded.VolumeUp -> R.drawable.ic_kenji_volume_up
        Icons.Default.VolumeOff, Icons.Rounded.VolumeOff,
        Icons.AutoMirrored.Rounded.VolumeMute -> R.drawable.ic_kenji_volume_off
        Icons.Default.Timer, Icons.Rounded.Timer,
        Icons.Default.History -> R.drawable.ic_kenji_timer
        Icons.Default.ThumbDown, Icons.Outlined.ThumbDown, Icons.Rounded.ThumbDown -> R.drawable.ic_kenji_thumb_down
        Icons.Default.Pets, Icons.Default.Person -> R.drawable.ic_kenji_theme
        Icons.AutoMirrored.Filled.ArrowBack, Icons.AutoMirrored.Rounded.ArrowBack, Icons.Rounded.ArrowBack -> R.drawable.ic_kenji_back_arrow
        else -> null
    }
}

/**
 * Returns the Aqua from KonoSuba themed vector drawable resource ID for a given [ImageVector],
 * or null if no custom Aqua mapping is needed.
 */
@DrawableRes
fun aquaIconResFor(imageVector: ImageVector): Int? {
    return when (imageVector) {
        Icons.Default.Home, Icons.Rounded.Home -> R.drawable.ic_aqua_home
        Icons.Default.Search, Icons.Rounded.Search -> R.drawable.ic_aqua_search
        Icons.AutoMirrored.Filled.QueueMusic, Icons.AutoMirrored.Rounded.QueueMusic,
        Icons.AutoMirrored.Rounded.FormatListBulleted -> R.drawable.ic_aqua_playlists
        Icons.Default.PlayArrow, Icons.Rounded.PlayArrow -> R.drawable.ic_aqua_play
        Icons.Default.Pause, Icons.Rounded.Pause -> R.drawable.ic_aqua_pause
        Icons.Default.FastForward, Icons.Rounded.FastForward,
        Icons.Default.SkipNext, Icons.Rounded.SkipNext -> R.drawable.ic_aqua_next
        Icons.Default.FastRewind, Icons.Rounded.FastRewind,
        Icons.Default.SkipPrevious, Icons.Rounded.SkipPrevious -> R.drawable.ic_aqua_prev
        Icons.Default.Favorite, Icons.Rounded.Favorite -> R.drawable.ic_aqua_heart
        Icons.Default.FavoriteBorder, Icons.Rounded.FavoriteBorder, Icons.Outlined.FavoriteBorder -> R.drawable.ic_aqua_heart_outline
        Icons.Default.Add, Icons.Rounded.Add -> R.drawable.ic_aqua_add
        Icons.Default.Shuffle, Icons.Rounded.Shuffle -> R.drawable.ic_aqua_shuffle
        Icons.Default.Repeat, Icons.Rounded.Repeat,
        Icons.Default.RepeatOne, Icons.Rounded.RepeatOne -> R.drawable.ic_aqua_repeat
        Icons.Default.Download, Icons.Rounded.Download -> R.drawable.ic_aqua_download
        Icons.Default.PhoneAndroid -> R.drawable.ic_aqua_device
        Icons.Default.Cloud -> R.drawable.ic_aqua_cloud
        Icons.Default.Refresh, Icons.Rounded.Refresh -> R.drawable.ic_aqua_refresh
        Icons.Default.MoreVert, Icons.Rounded.MoreVert, Icons.Default.MoreHoriz -> R.drawable.ic_aqua_more
        Icons.Default.MusicNote, Icons.Rounded.MusicNote,
        Icons.Default.Album -> R.drawable.ic_aqua_music_note
        Icons.Default.Share, Icons.Rounded.Share,
        Icons.Rounded.Speaker -> R.drawable.ic_aqua_share
        Icons.Default.Lyrics, Icons.Rounded.Lyrics,
        Icons.Default.ChatBubbleOutline, Icons.Rounded.ChatBubbleOutline -> R.drawable.ic_aqua_lyrics
        Icons.Default.VolumeUp, Icons.Rounded.VolumeUp,
        Icons.AutoMirrored.Rounded.VolumeUp -> R.drawable.ic_aqua_volume_up
        Icons.Default.VolumeOff, Icons.Rounded.VolumeOff,
        Icons.AutoMirrored.Rounded.VolumeMute -> R.drawable.ic_aqua_volume_off
        Icons.Default.Timer, Icons.Rounded.Timer,
        Icons.Default.History -> R.drawable.ic_aqua_timer
        Icons.Default.ThumbDown, Icons.Outlined.ThumbDown, Icons.Rounded.ThumbDown -> R.drawable.ic_aqua_thumb_down
        Icons.Default.WaterDrop, Icons.Default.Person -> R.drawable.ic_aqua_theme
        Icons.AutoMirrored.Filled.ArrowBack, Icons.AutoMirrored.Rounded.ArrowBack, Icons.Rounded.ArrowBack -> R.drawable.ic_aqua_back_arrow
        else -> null
    }
}

/**
 * Renders the theme's custom vector icon when [LocalAppTheme] is [AppTheme.KENJI] or
 * [AppTheme.AQUA] and a mapping exists; otherwise renders the standard Material [imageVector] icon.
 */
@Composable
fun ThemedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    val customRes = when (LocalAppTheme.current) {
        AppTheme.KENJI -> kenjiIconResFor(imageVector)
        AppTheme.AQUA -> aquaIconResFor(imageVector)
        else -> null
    }
    if (customRes != null) {
        Icon(
            painter = painterResource(id = customRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    } else {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    }
}
