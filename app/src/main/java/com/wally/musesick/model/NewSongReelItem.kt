package com.wally.musesick.model

data class NewSongReelItem(
    val track: Track,
    val videoId: String? = null,
    val videoTitle: String? = null,
    val streamUrl: String? = null,
    val streamResolvedAtMs: Long = 0L,
    val bestPartStartMs: Long = 0L,
    val bestPartEndMs: Long = 30_000L,
    val bestPartLabel: String = "",
    val durationMs: Long = 0L,
    val isResolving: Boolean = false,
    val resolveFailed: Boolean = false
)
