package com.akari.ppx.xp.hook.assist

import android.graphics.Rect
import android.view.View

// SupVideoView.setPlayState reports actual playback, including pauses from outside the touch listener.
internal const val VIDEO_VIEW = "com.sup.android.supvideoview.videoview.SupVideoView"
internal const val PLAYING = 3
internal const val PAUSED = 4
internal const val COMPLETED = 5

internal fun View.onScreen() = isShown && isAttachedToWindow && getGlobalVisibleRect(Rect())
