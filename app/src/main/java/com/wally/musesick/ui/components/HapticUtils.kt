package com.wally.musesick.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

enum class AppHapticKind {
    /** Ultra-light tick for tabs, chips, switches, page settles, and subtle list taps */
    TICK,
    /** Crisp subtle tap for transport controls, cards, buttons, and menu actions */
    CLICK,
    /** Toggle enabled / confirmation accent */
    TOGGLE_ON,
    /** Toggle disabled / deselection accent */
    TOGGLE_OFF,
    /** Scrubbing step tick along sliders */
    SEGMENT_TICK,
    /** Long-press menu trigger */
    LONG_PRESS
}

object AppHapticsState {
    @Volatile
    var enabled: Boolean = true
}

class AppHaptics(private val view: View) {
    fun perform(kind: AppHapticKind = AppHapticKind.TICK) {
        if (!AppHapticsState.enabled) return
        val constant = when (kind) {
            AppHapticKind.TICK -> HapticFeedbackConstants.CLOCK_TICK
            AppHapticKind.CLICK -> HapticFeedbackConstants.CONTEXT_CLICK
            AppHapticKind.TOGGLE_ON ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.TOGGLE_ON
                } else {
                    HapticFeedbackConstants.CONTEXT_CLICK
                }
            AppHapticKind.TOGGLE_OFF ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.TOGGLE_OFF
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                }
            AppHapticKind.SEGMENT_TICK ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.SEGMENT_TICK
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                }
            AppHapticKind.LONG_PRESS -> HapticFeedbackConstants.LONG_PRESS
        }
        runCatching { view.performHapticFeedback(constant) }
    }

    inline fun trigger(kind: AppHapticKind = AppHapticKind.TICK, action: () -> Unit) {
        perform(kind)
        action()
    }
}

@Composable
fun rememberAppHaptics(): AppHaptics {
    val view = LocalView.current
    return remember(view) { AppHaptics(view) }
}
