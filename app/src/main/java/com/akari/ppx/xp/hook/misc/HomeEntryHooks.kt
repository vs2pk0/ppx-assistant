@file:Suppress("unused")

package com.akari.ppx.xp.hook.misc

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.akari.ppx.utils.findClass
import com.akari.ppx.utils.hookAfterAllMethods
import com.akari.ppx.utils.hookAfterMethod
import com.akari.ppx.utils.hookBeforeMethod
import com.akari.ppx.xp.Init.cl
import com.akari.ppx.xp.hook.SwitchHook

/**
 * The bottom bar is built by MainBottomBarController and later re-shaped by a
 * server-driven tab config that swaps indicator views by position, so specs are
 * hidden at their common source instead: the indicator factory b.a(...) is the
 * only place that creates a tab view, and it receives the spec tag (args[1])
 * plus the resolved label (args[2]).
 */
internal fun hideBottomTabs(vararg tags: String) {
    "com.sup.android.base.main.bottom.b".findClass(cl).hookAfterMethod(
        "a",
        android.content.Context::class.java,
        String::class.java,
        String::class.java,
        Int::class.javaPrimitiveType
    ) { param ->
        val tag = param.args[1]?.toString()
        val label = param.args[2]?.toString()
        if (tag in tags || label in tags) {
            (param.result as? View)?.visibility = View.GONE
        }
    }
}

class TopicTabHook : SwitchHook("hide_bottom_topic_tab") {
    // Slot two is "discovery" (话题) or "task" (福利中心) depending on the host's
    // coin-system flag, so both tags hide the same position.
    override fun onHook() = hideBottomTabs("discovery", "task", "话题", "福利", "福利中心")
}

class MessageTabHook : SwitchHook("hide_bottom_message_tab") {
    override fun onHook() = hideBottomTabs("message", "消息")
}

private fun onHomeHeaderCreated(onCreated: (View) -> Unit) {
    "com.sup.superb.feedui.view.tabv2.FeedTabFragmentV2".findClass(cl).hookAfterMethod(
        "onCreateView",
        LayoutInflater::class.java,
        ViewGroup::class.java,
        Bundle::class.java
    ) { param ->
        (param.result as? View)?.let(onCreated)
    }
}

class HomeSearchEntryHook : SwitchHook("hide_home_search_entry") {
    override fun onHook() {
        val searchId = "com.sup.android.superb.R\$id".findClass(cl).getField("tab_search_view").getInt(null)
        onHomeHeaderCreated { header ->
            header.findViewById<View>(searchId)?.visibility = View.GONE
        }
    }
}

class HomeGameEntryHook : SwitchHook("hide_home_game_entry") {
    override fun onHook() {
        val ids = "com.sup.android.superb.R\$id".findClass(cl)
        val gameIds = listOf("tab_mini_game_icon_vs", "tab_mini_game_icon").map {
            ids.getField(it).getInt(null)
        }
        onHomeHeaderCreated { header ->
            // Remove the slot before MiniGameHelper can inflate it in onActivityCreated.
            for (id in gameIds) {
                val entry = header.findViewById<View>(id) ?: continue
                (entry.parent as? ViewGroup)?.removeView(entry)
            }
        }
    }
}

class CoinFloatBallHook : SwitchHook("hide_coin_float_ball") {
    override fun onHook() {
        // Hide the floating views without interrupting the host's task setup.
        for ((service, tag) in listOf(
            "MoneyExcitingService" to "view_tag_money_icon",
            "IntegralService" to "video_channel_float_window"
        )) {
            val name = "com.sup.android.m_integral.$service"
            val type = runCatching { name.findClass(cl) }.getOrNull() ?: continue
            type.hookAfterAllMethods("addCoinVideoFloatView") { param ->
                val container = param.args.firstOrNull() as? ViewGroup ?: return@hookAfterAllMethods
                container.findViewWithTag<View>(tag)?.visibility = View.GONE
            }
        }

        // Feeds, post details and video players all create the reading reward through this factory.
        val durationService = "com.sup.superb.m_duration.DurationServiceImpl".findClass(cl)
        val createOverlay = durationService.getDeclaredMethod("getDragRewardVideoLayout", Context::class.java)
        val dispatchTouchEvent = createOverlay.returnType.getDeclaredMethod("dispatchTouchEvent", MotionEvent::class.java)
        createOverlay.hookAfterMethod { param ->
            val overlay = param.result as? View ?: return@hookAfterMethod
            // The host measures and re-shows the container when switching pages.
            overlay.alpha = 0f
            overlay.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        dispatchTouchEvent.hookBeforeMethod { param ->
            // The drag container otherwise consumes touches even when transparent.
            if ((param.thisObject as View).alpha == 0f) param.result = false
        }
    }
}
