package com.akari.ppx.xp.hook.assist

import android.app.Activity
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Surface
import android.view.SurfaceView
import android.view.View
import android.widget.Toast
import com.akari.ppx.utils.Log
import com.akari.ppx.utils.callMethod
import com.akari.ppx.utils.callMethodOrNull
import com.akari.ppx.utils.hookAfterMethod
import com.akari.ppx.utils.hookBeforeMethod
import com.akari.ppx.xp.hook.SwitchHook
import java.lang.ref.WeakReference

@Suppress("unused")
class FloatingVideoHook : SwitchHook("video_floating_window") {
    private var playing = WeakReference<View>(null)
    private var session: Playback? = null

    override fun onHook() {
        val type = hostClass(VIDEO_VIEW)
        type.getDeclaredMethod("setPlayState", Int::class.java).hookAfterMethod { param ->
            val video = param.thisObject as View
            val state = param.args[0] as Int
            if (state == PLAYING) {
                playing = WeakReference(video)
            } else if (playing.get() === video) {
                playing.clear()
            }
            session?.takeIf { it.video === video }?.onStateChanged(state)
        }
        // 6.7.0 releases the paused player during onStop. Defer only this video's
        // background release until it is either returned to its page or closed.
        type.getDeclaredMethod("b", Boolean::class.java).hookBeforeMethod { param ->
            val active = session ?: return@hookBeforeMethod
            if (param.thisObject === active.video && active.deferRelease(param.args[0] as Boolean)) {
                param.result = null
            }
        }
        // A regular onPause (e.g. a permission dialog or locking the phone) must not start playback.
        Activity::class.java.hookBeforeMethod("onUserLeaveHint") {
            val activity = it.thisObject as Activity
            val video = playing.get() ?: return@hookBeforeMethod
            if (session != null || activity.isFinishing || activity.isChangingConfigurations ||
                video.rootView !== activity.window.decorView || !video.onScreen()
            ) return@hookBeforeMethod
            val player = video.callMethodOrNull("getPlayer") ?: return@hookBeforeMethod
            if (player.callMethodOrNull("isPlaying") != true) return@hookBeforeMethod
            if (!Settings.canDrawOverlays(activity)) {
                Toast.makeText(activity, "请在系统设置中允许皮皮虾显示悬浮窗", Toast.LENGTH_LONG).show()
                return@hookBeforeMethod
            }
            session = Playback(activity, video, player).also { activity.application.registerActivityLifecycleCallbacks(it) }
        }
    }

    /** Keep the original player and its playback position. Only its output surface changes. */
    private inner class Playback(
        val owner: Activity,
        val video: View,
        val player: Any
    ) : Application.ActivityLifecycleCallbacks {
        private var window: FloatingVideoWindow? = null
        private var output: Surface? = null
        private var deferred: Boolean? = null
        private val main = Handler(Looper.getMainLooper())
        private val screenOff = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = finish(pause = true)
        }

        private fun valid() = !owner.isFinishing && !owner.isDestroyed && !owner.isChangingConfigurations &&
            owner.getSystemService(PowerManager::class.java).isInteractive &&
            video.callMethodOrNull("getPlayer") === player

        fun deferRelease(async: Boolean): Boolean {
            if (output != null || !valid() || !video.isAttachedToWindow) return false
            deferred = async
            return true
        }

        fun onStateChanged(state: Int) {
            when (state) {
                0 -> finish(pause = false) // Already being released by the host.
                -1 -> main.post { finish(pause = true) }
                2 -> output?.takeIf { it.isValid }?.let { player.callMethodOrNull("setSurface", it) }
                PLAYING, PAUSED -> window?.showPlaying(state == PLAYING)
                COMPLETED -> main.postDelayed({
                    // The feed normally loops on the same player just after completion.
                    if (session === this && video.callMethodOrNull("getPlayState") == COMPLETED) finish(pause = true)
                }, 600)
            }
        }

        override fun onActivityStopped(activity: Activity) {
            if (activity !== owner) return
            // Let the feed finish its normal background pause before handing the surface over.
            main.post {
                if (session !== this || window != null) return@post
                if (!valid()) return@post finish(pause = true)
                runCatching {
                    val display = video.callMethod("getVideoDisplayView") as View
                    window = FloatingVideoWindow(owner, display.width, display.height,
                        onReady = ::bind, onClose = { finish(pause = true) },
                        onToggle = {
                            video.callMethodOrNull(if (player.callMethodOrNull("isPlaying") == true) "l" else "k")
                        })
                    owner.registerReceiver(screenOff, IntentFilter(Intent.ACTION_SCREEN_OFF))
                    window?.show()
                }.onFailure(::failed)
            }
        }

        private fun bind(surface: Surface) {
            if (session !== this || !valid()) return finish(pause = true)
            runCatching {
                player.callMethod("setSurface", surface)
                output = surface
                video.callMethod("k")
                Log.i("小窗开始播放")
            }.onFailure(::failed)
        }

        private fun failed(error: Throwable) {
            Log.e(error)
            finish(pause = true)
        }

        fun finish(pause: Boolean) {
            if (session !== this) return
            session = null
            main.removeCallbacksAndMessages(null)
            owner.application.unregisterActivityLifecycleCallbacks(this)
            if (window != null) runCatching { owner.unregisterReceiver(screenOff) }
            if (output != null && video.callMethodOrNull("getPlayer") === player) {
                if (pause) video.callMethodOrNull("l")
                // The host recreates a destroyed SurfaceView itself when returning to the foreground.
                val display = video.callMethodOrNull("getVideoDisplayView")
                if (display is SurfaceView && display.holder.surface.isValid) {
                    player.callMethodOrNull("setSurfaceHolder", display.holder)
                } else {
                    val surface = display?.callMethodOrNull("getSurface") as? Surface
                    if (surface?.isValid == true) player.callMethodOrNull("setSurface", surface)
                }
            }
            window?.dismiss()
            output = null
            window = null
            if (pause && video.callMethodOrNull("getPlayer") === player) {
                deferred?.let { video.callMethodOrNull("b", it) }
            }
        }

        override fun onActivityResumed(activity: Activity) = finish(pause = activity !== owner)
        override fun onActivityDestroyed(activity: Activity) {
            if (activity === owner) finish(pause = true)
        }
        override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
    }
}
