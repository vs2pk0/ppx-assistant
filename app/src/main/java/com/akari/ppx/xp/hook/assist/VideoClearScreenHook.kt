package com.akari.ppx.xp.hook.assist

import android.app.Activity
import android.view.View
import androidx.core.view.isInvisible
import com.akari.ppx.utils.callMethodOrNull
import com.akari.ppx.utils.hookAfterMethod
import com.akari.ppx.xp.hook.SwitchHook
import java.lang.ref.WeakReference

@Suppress("unused")
class VideoClearScreenHook : SwitchHook("video_clear_screen"), View.OnAttachStateChangeListener {
    private var playing = WeakReference<View>(null)
    private var current = WeakReference<View>(null)
    private val hidden = mutableListOf<WeakReference<View>>()
    private val ids by lazy { hostClass("com.sup.android.superb.R\$id") }
    private fun id(name: String) = runCatching { ids.getField(name).getInt(null) }.getOrDefault(View.NO_ID)
    private val immersive by lazy { id("feedui_immersive_main_root_view") }
    private val commentVideo by lazy { id("video_comment_video_view") }
    private val feedBars by lazy { listOf(id("tab_container"), id("superb_bottom_bar_layout")) }
    private val landscapeBars by lazy { listOf(id("exit_full_screen"), id("timeline_layout_root")) }
    private val commentBars by lazy {
        listOf(id("video_toolbar_back"), id("video_toolbar_save"), id("video_toolbar_live_wallpaper"), id("video_black_comment"))
    }

    override fun onHook() {
        val type = hostClass(VIDEO_VIEW)
        type.getDeclaredMethod("setPlayState", Int::class.java).hookAfterMethod { param ->
            val video = param.thisObject as View
            when (param.args[0]) {
                PLAYING -> {
                    playing = WeakReference(video)
                    refresh(video)
                }
                COMPLETED -> video.postDelayed({
                    if (video.callMethodOrNull("getPlayState") == COMPLETED) restore(video)
                }, 600)
                -1, 0, PAUSED -> {
                    if (playing.get() === video) playing.clear()
                    restore(video)
                }
            }
        }
        // Returning from an already playing overlay need not emit a second PLAYING event.
        Activity::class.java.hookAfterMethod("onWindowFocusChanged", Boolean::class.java) { param ->
            if (param.args[0] == true) {
                val root = (param.thisObject as Activity).window.decorView
                playing.get()?.takeIf { it.rootView === root }?.let(::refresh)
            }
        }
        // Entering or leaving landscape moves the player container without changing play state.
        for (method in listOf("h", "i")) {
            type.hookAfterMethod(method) { refresh(it.thisObject as View) }
        }
    }

    private fun refresh(video: View) {
        video.post {
            if (!video.onScreen() || video.callMethodOrNull("getPlayState") != PLAYING) return@post
            current.get()?.let(::restore)
            val container = video.callMethodOrNull("getVideoContainerView") as? View ?: return@post
            val landscape = container.parent !== video && container.isAttachedToWindow
            val bars = when {
                landscape -> landscapeBars
                video.id != View.NO_ID && video.id == commentVideo -> commentBars
                immersive != View.NO_ID && generateSequence(video) { it.parent as? View }.any { it.id == immersive } -> feedBars
                else -> return@post // Ordinary inline posts must leave the home navigation alone.
            }
            val root = if (landscape) container else video.rootView
            for (id in bars) {
                if (id == View.NO_ID) continue
                val bar = root.findViewById<View>(id) ?: continue
                if (bar.visibility != View.VISIBLE) continue
                hidden += WeakReference(bar)
                bar.visibility = View.INVISIBLE
            }
            if (hidden.isNotEmpty()) {
                current = WeakReference(video)
                video.addOnAttachStateChangeListener(this)
            }
        }
    }

    private fun restore(video: View) {
        if (current.get() !== video) return
        video.removeOnAttachStateChangeListener(this)
        current.clear()
        // Keep GONE if the host or the permanent bottom-bar switch has since hidden it.
        hidden.forEach { ref -> ref.get()?.takeIf { it.isInvisible }?.isInvisible = false }
        hidden.clear()
    }

    override fun onViewAttachedToWindow(view: View) = Unit
    override fun onViewDetachedFromWindow(view: View) = restore(view)
}
