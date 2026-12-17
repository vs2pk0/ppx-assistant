package com.akari.ppx.xp.hook.assist

import android.app.Activity
import android.app.ActivityManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.SurfaceTexture
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.akari.ppx.utils.Log
import kotlin.math.abs
import kotlin.math.roundToInt

/** Only owns the small window and its surface. The host owns the video and the player. */
internal class FloatingVideoWindow(
    private val owner: Activity,
    videoWidth: Int,
    videoHeight: Int,
    private val onReady: (Surface) -> Unit,
    private val onClose: () -> Unit,
    private val onToggle: () -> Unit
) : TextureView.SurfaceTextureListener {
    private val context = owner.applicationContext
    private val manager = context.getSystemService(WindowManager::class.java)
    private val metrics = context.resources.displayMetrics
    private fun dp(value: Int) = (value * metrics.density).roundToInt()
    private val root = FrameLayout(context)
    private val playIcon = ImageView(context).apply {
        setImageResource(android.R.drawable.ic_media_play)
        setColorFilter(Color.WHITE)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(0x66000000)
        }
        visibility = View.GONE
    }
    private var surface: Surface? = null
    private val params = WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        format = PixelFormat.TRANSLUCENT
        gravity = Gravity.TOP or Gravity.START
        val ratio = if (videoWidth > 0 && videoHeight > 0) videoWidth.toFloat() / videoHeight else 16f / 9
        val maxWidth = minOf(dp(if (ratio < 1) 164 else 246), metrics.widthPixels - dp(24))
        val maxHeight = minOf(dp(292), metrics.heightPixels - dp(76))
        width = minOf(maxWidth, (maxHeight * ratio).roundToInt())
        height = (width / ratio).roundToInt()
        x = metrics.widthPixels - width - dp(12)
        y = dp(64)
        title = "皮友助手小窗"
    }

    fun show() {
        root.background = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = dp(14).toFloat()
        }
        root.clipToOutline = true
        root.keepScreenOn = true
        root.contentDescription = "轻触暂停或继续，拖动小窗"
        root.addView(TextureView(context).also { it.surfaceTextureListener = this })
        root.addView(playIcon, FrameLayout.LayoutParams(dp(42), dp(42), Gravity.CENTER))
        root.setOnClickListener { onToggle() }
        enableDrag()
        button("↗", "返回皮皮虾", Gravity.START) {
            runCatching {
                val tasks = context.getSystemService(ActivityManager::class.java).appTasks
                @Suppress("DEPRECATION")
                tasks.first { it.taskInfo?.id == owner.taskId }.moveToFront()
            }.onFailure { Log.e(it) }
        }
        button("×", "关闭小窗", Gravity.END, onClose)
        manager.addView(root, params)
    }

    fun showPlaying(playing: Boolean) {
        root.keepScreenOn = playing
        playIcon.visibility = if (playing) View.GONE else View.VISIBLE
        root.contentDescription = if (playing) "暂停播放，可拖动小窗" else "继续播放，可拖动小窗"
    }

    private fun button(symbol: String, label: String, side: Int, action: () -> Unit) {
        val button = TextView(context).apply {
            text = symbol
            contentDescription = label
            gravity = Gravity.CENTER
            textSize = 23f
            setTextColor(Color.WHITE)
            setShadowLayer(dp(3).toFloat(), 0f, 1f, Color.BLACK)
            setOnClickListener { action() }
        }
        root.addView(button, FrameLayout.LayoutParams(dp(42), dp(42), Gravity.TOP or side))
    }

    @android.annotation.SuppressLint("ClickableViewAccessibility") // ACTION_UP delegates taps to performClick.
    private fun enableDrag() {
        val threshold = ViewConfiguration.get(context).scaledTouchSlop
        var startX = 0f
        var startY = 0f
        var left = 0
        var top = 0
        var dragging = false
        root.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX
                    startY = event.rawY
                    left = params.x
                    top = params.y
                    dragging = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    if (abs(dx) > threshold || abs(dy) > threshold) dragging = true
                    if (dragging) {
                        params.x = (left + dx.roundToInt()).coerceIn(0, maxOf(0, metrics.widthPixels - params.width))
                        params.y = (top + dy.roundToInt()).coerceIn(0, maxOf(0, metrics.heightPixels - params.height))
                        runCatching { manager.updateViewLayout(root, params) }.onFailure { onClose() }
                    }
                }
                MotionEvent.ACTION_UP -> if (!dragging) view.performClick()
            }
            true
        }
    }

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        val output = Surface(texture)
        surface = output
        onReady(output)
    }

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        onClose()
        surface?.release()
        surface = null
        return true
    }

    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = Unit

    fun dismiss() {
        runCatching { manager.removeView(root) }
        surface?.release()
        surface = null
    }
}
