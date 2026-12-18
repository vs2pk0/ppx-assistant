@file:Suppress("unused")

package com.akari.ppx.xp.hook.assist

import com.akari.ppx.data.XPrefs
import com.akari.ppx.data.model.CheckBoxItem
import com.akari.ppx.utils.check
import com.akari.ppx.utils.fromJsonList
import com.akari.ppx.utils.hookBeforeMethod
import com.akari.ppx.utils.setSettingKeyValue
import com.akari.ppx.xp.hook.BaseHook

private const val DOUBLE_FEED = "bds_default_enable_feed_double_layout_list"
private const val SINGLE = 1
private const val DOUBLE = 2

class LayoutHook : BaseHook {
    override fun onHook() {
        val pref = XPrefs<String>("enable_double_layout_style")
        pref.check("") { return }
        val settings = pref.fromJsonList<CheckBoxItem>().associate { it.key to it.checked }
        setSettingKeyValue { settings[it] }
        if (settings[DOUBLE_FEED] == true) hookDoubleFeed()
    }

    private fun hookDoubleFeed() {
        val feed = hostClass("com.sup.superb.feedui.view.FeedListFragment")
        val immersive = feed.getMethod("isImmersiveChannel")
        val style = feed.getMethod("getListLayoutStyle")
        // The setter is inherited from BaseFeedFragment and also runs on unrelated pages.
        // FeedDockerDataProvider cannot create a player for an immersive two-column item.
        feed.hookBeforeMethod("n_", Int::class.java) { param ->
            val fragment = param.thisObject
            if (!feed.isInstance(fragment)) return@hookBeforeMethod
            param.args[0] = feedLayoutStyle(param.args[0] as Int, immersive.invoke(fragment) == true)
        }

        // The optional feed reranker assumes a LinearLayoutManager on scroll and refresh.
        feed.getDeclaredMethod("Y").takeIf { it.returnType == Boolean::class.java }?.hookBeforeMethod { param ->
            if (style.invoke(param.thisObject) == DOUBLE) param.result = false
        }

        // Look up the host's RecyclerView methods once, outside the scroll callback.
        val recycler = feed.getMethod("l")
        val manager = recycler.returnType.getMethod("getLayoutManager")
        val grid = hostClass("androidx.recyclerview.widget.StaggeredGridLayoutManager")
        val first = grid.getMethod("findFirstVisibleItemPositions", IntArray::class.java)
        val last = grid.getMethod("findLastVisibleItemPositions", IntArray::class.java)
        val adapter = feed.getMethod("m")
        val count = adapter.returnType.getMethod("getItemCount")
        val cell = adapter.returnType.getMethod("a", Int::class.java)
        feed.getDeclaredMethod("ax").takeIf { it.returnType == List::class.java }?.hookBeforeMethod { param ->
            val fragment = param.thisObject
            if (style.invoke(fragment) != DOUBLE) return@hookBeforeMethod
            // Never enter the host's single-column cast, even if the view is being recreated.
            param.result = emptyList<Any>()
            val layout = manager.invoke(recycler.invoke(fragment))
            if (!grid.isInstance(layout)) return@hookBeforeMethod
            val items = adapter.invoke(fragment)
            val range = visibleFeedRange(
                first.invoke(layout, null) as IntArray,
                last.invoke(layout, null) as IntArray,
                count.invoke(items) as Int
            )
            param.result = range.mapNotNull { cell.invoke(items, it) }
        }
    }
}

internal fun feedLayoutStyle(requested: Int, immersive: Boolean): Int =
    if (immersive && requested == DOUBLE) SINGLE else requested

// Each span reports its own bounds. Empty spans and positions removed during refresh are invalid.
internal fun visibleFeedRange(first: IntArray, last: IntArray, count: Int): IntRange {
    if (count <= 0) return IntRange.EMPTY
    val start = first.filter { it >= 0 }.minOrNull() ?: return IntRange.EMPTY
    val end = last.maxOrNull() ?: return IntRange.EMPTY
    return start..minOf(end, count - 1)
}
