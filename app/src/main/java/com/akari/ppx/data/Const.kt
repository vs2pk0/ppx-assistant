package com.akari.ppx.data

import com.akari.ppx.data.model.ChannelItem

object Const {
    const val APP_NAME = "皮友助手"
    const val TARGET_APP_ID = "com.sup.android.superb"
    const val PREFS_NAME = "settings"
    const val SETTINGS_REVISION = "settings_revision"
    const val CACHE_NAME = ".cache620v2"
    /** Shared folder owned by the host app; visible over USB / file managers. */
    const val SHARED_ROOT = "/storage/emulated/0/Android/media/$TARGET_APP_ID/$APP_NAME"
    const val CP_URI = "content://${com.akari.ppx.BuildConfig.APPLICATION_ID}.CP/"
    const val TAB_SCHEMA = "akari://open_zs"
    const val PROJECT_PAGE_URI = "https://mount.sb996.cn/software/ppx-assistant"
    const val GITHUB_REPO = "vs2pk0/ppx-assistant"
    const val QUARK_DRIVE = "https://pan.quark.cn/s/544e1bcce493"
    const val MOBILE_DRIVE = "https://yun.139.com/shareweb/#/w/i/2zwSkxsemeT7n"
    const val CHANNEL_KEY = "channels"
    const val MERGED_MEDIA_CHANNEL = 5
    const val ALLOW_STARTUP_HINT = "请给予助手后台运行权限，否则功能将不会生效"
    const val UNINSTALL_HINT = "请卸载第三方模块后重新启动"
    val CATEGORY_NAMES = arrayOf("关注", "推荐", "视频", "虾聊", "颜值", "真香", "汽车", "图文", "图片", "文字", "游戏", "小康")
    val CATEGORY_TYPES = arrayOf(2, 1, 4, 52, 48, 27, 28, MERGED_MEDIA_CHANNEL, 10, 11, 16, 111)
    val CHANNEL_DEFAULT = CATEGORY_NAMES.zip(CATEGORY_TYPES).map {
        ChannelItem(
            name = it.first,
            type = it.second,
            checked = true
        )
    }
}
