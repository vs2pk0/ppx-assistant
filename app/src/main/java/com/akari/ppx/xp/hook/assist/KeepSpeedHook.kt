@file:Suppress("unused")

package com.akari.ppx.xp.hook.assist

import com.akari.ppx.utils.findClass
import com.akari.ppx.utils.hookAfterMethod
import com.akari.ppx.utils.hookBeforeMethod
import com.akari.ppx.xp.Init.cl
import com.akari.ppx.xp.hook.SwitchHook
import java.util.Collections
import java.util.WeakHashMap

class KeepSpeedHook : SwitchHook("keep_video_play_speed") {
    private enum class PressState { PRESSED, KEEPING_SPEED, RESTORE_ON_RELEASE }

    override fun onHook() {
        val controller = "com.sup.superb.video.controllerlayer.i".findClass(cl)
        val speedMethods = controller.declaredMethods.filter {
            it.parameterCount == 0 && it.returnType == Boolean::class.javaPrimitiveType
        }.associateBy { it.name }
        // Older hosts use H/J. On newer hosts J only hides the controls.
        val (startName, endName) = if ("H" in speedMethods && "J" in speedMethods) {
            "H" to "J"
        } else {
            "I" to "K"
        }
        val start = checkNotNull(speedMethods[startName])
        val end = checkNotNull(speedMethods[endName])
        val states = Collections.synchronizedMap(WeakHashMap<Any, PressState>())

        start.hookBeforeMethod { param ->
            val layer = param.thisObject ?: return@hookBeforeMethod
            if (states[layer] == PressState.KEEPING_SPEED && isViewHolderGesture()) {
                // Keep the original speed saved by the host for the second release.
                states[layer] = PressState.RESTORE_ON_RELEASE
                param.result = true
            }
        }
        start.hookAfterMethod { param ->
            val layer = param.thisObject ?: return@hookAfterMethod
            if (param.result == true && states[layer] == null && isViewHolderGesture()) {
                states[layer] = PressState.PRESSED
            }
        }
        end.hookBeforeMethod { param ->
            val layer = param.thisObject ?: return@hookBeforeMethod
            val state = states[layer] ?: return@hookBeforeMethod
            if (state != PressState.RESTORE_ON_RELEASE && isViewHolderGesture()) {
                states[layer] = PressState.KEEPING_SPEED
                param.result = true
            } else {
                states.remove(layer)
            }
        }
        controller.hookBeforeMethod("f", Int::class.java) { param ->
            val state = param.args[0]
            if (state == 0 || state == 5) {
                param.thisObject?.let(states::remove)
            }
        }
        controller.hookBeforeMethod("a") { param ->
            param.thisObject?.let(states::remove)
        }
    }

    private fun isViewHolderGesture() = Thread.currentThread().stackTrace.any {
        it.className.startsWith("com.sup.superb.video.viewholder.")
    }
}
