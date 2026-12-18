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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NetworkCell
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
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

fun metroIconFor(imageVector: ImageVector): ImageVector {
    return when (imageVector) {
        Icons.Default.Home, Icons.Rounded.Home -> Icons.Outlined.Home
        Icons.Default.Search, Icons.Rounded.Search -> Icons.Outlined.Search
        Icons.AutoMirrored.Filled.QueueMusic, Icons.AutoMirrored.Rounded.QueueMusic,
        Icons.AutoMirrored.Rounded.FormatListBulleted -> Icons.AutoMirrored.Outlined.QueueMusic
        Icons.Default.PlayArrow, Icons.Rounded.PlayArrow -> Icons.Outlined.PlayArrow
        Icons.Default.Pause, Icons.Rounded.Pause -> Icons.Outlined.Pause
        Icons.Default.FastForward, Icons.Rounded.FastForward -> Icons.Outlined.FastForward
        Icons.Default.FastRewind, Icons.Rounded.FastRewind -> Icons.Outlined.FastRewind
        Icons.Default.SkipNext, Icons.Rounded.SkipNext -> Icons.Outlined.SkipNext
        Icons.Default.SkipPrevious, Icons.Rounded.SkipPrevious -> Icons.Outlined.SkipPrevious
        Icons.Default.Shuffle, Icons.Rounded.Shuffle -> Icons.Outlined.Shuffle
        Icons.Default.Repeat, Icons.Rounded.Repeat -> Icons.Outlined.Repeat
        Icons.Default.FavoriteBorder, Icons.Rounded.FavoriteBorder -> Icons.Outlined.FavoriteBorder
        Icons.Default.Share, Icons.Rounded.Share -> Icons.Outlined.Share
        Icons.Default.Download, Icons.Rounded.Download -> Icons.Outlined.Download
        Icons.Default.Add, Icons.Rounded.Add -> Icons.Outlined.Add
        Icons.Rounded.Close -> Icons.Outlined.Close
        Icons.Default.MoreVert, Icons.Rounded.MoreVert -> Icons.Outlined.MoreVert
        Icons.Default.MoreHoriz -> Icons.Outlined.MoreHoriz
        Icons.Default.Refresh, Icons.Rounded.Refresh -> Icons.Outlined.Refresh
        Icons.Default.MusicNote, Icons.Rounded.MusicNote -> Icons.Outlined.MusicNote
        Icons.Default.Album -> Icons.Outlined.Album
        Icons.Default.Person -> Icons.Outlined.Person
        Icons.Default.History -> Icons.Outlined.History
        Icons.Default.Timer, Icons.Rounded.Timer -> Icons.Outlined.Timer
        Icons.Default.ThumbDown, Icons.Rounded.ThumbDown -> Icons.Outlined.ThumbDown
        Icons.Default.Sync -> Icons.Outlined.Sync
        Icons.Default.Palette -> Icons.Outlined.Palette
        Icons.Default.AutoAwesome -> Icons.Outlined.AutoAwesome
        Icons.Default.Wifi -> Icons.Outlined.Wifi
        Icons.Default.NetworkCell -> Icons.Outlined.NetworkCell
        Icons.Default.SystemUpdate -> Icons.Outlined.SystemUpdate
        Icons.Default.Edit -> Icons.Outlined.Edit
        Icons.Default.BarChart -> Icons.Outlined.BarChart
        Icons.Default.Schedule -> Icons.Outlined.Schedule
        Icons.Default.WaterDrop -> Icons.Outlined.WaterDrop
        Icons.Default.Pets -> Icons.Outlined.Pets
        Icons.Default.Wallpaper -> Icons.Outlined.Wallpaper
        Icons.Default.GridView -> Icons.Outlined.GridView
        Icons.Default.AddPhotoAlternate -> Icons.Outlined.AddPhotoAlternate
        Icons.Rounded.ChevronRight -> Icons.AutoMirrored.Outlined.KeyboardArrowRight
        Icons.Default.Check, Icons.Rounded.Check -> Icons.Outlined.Check
        Icons.Default.Close -> Icons.Outlined.Close
        Icons.Default.Delete -> Icons.Outlined.Delete
        Icons.Default.Link -> Icons.Outlined.Link
        Icons.Default.PersonAdd -> Icons.Outlined.PersonAdd
        Icons.Default.Settings -> Icons.Outlined.Settings
        Icons.Default.FolderOpen -> Icons.Outlined.FolderOpen
        Icons.Default.VolumeUp, Icons.Rounded.VolumeUp, Icons.AutoMirrored.Rounded.VolumeUp -> Icons.AutoMirrored.Outlined.VolumeUp
        Icons.Default.VolumeOff, Icons.Rounded.VolumeOff, Icons.AutoMirrored.Rounded.VolumeMute -> Icons.AutoMirrored.Outlined.VolumeOff
        Icons.AutoMirrored.Filled.ArrowBack, Icons.AutoMirrored.Rounded.ArrowBack, Icons.Rounded.ArrowBack -> Icons.AutoMirrored.Outlined.ArrowBack
        else -> imageVector
    }
}

/**
 * Renders the theme's custom vector icon when [LocalAppTheme] is [AppTheme.KENJI],
 * [AppTheme.AQUA], or [AppTheme.METRO], otherwise renders the standard Material [imageVector] icon.
 */
@Composable
fun ThemedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    val activeTheme = LocalAppTheme.current
    val customRes = when (activeTheme) {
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
            imageVector = if (activeTheme == AppTheme.METRO) metroIconFor(imageVector) else imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    }
}
