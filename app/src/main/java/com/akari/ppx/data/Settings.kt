package com.akari.ppx.data

import android.content.Context
import com.akari.ppx.data.Const.CATEGORY_NAMES
import com.akari.ppx.data.Const.CATEGORY_TYPES
import com.akari.ppx.data.Const.CHANNEL_KEY
import com.akari.ppx.data.model.CheckBoxItem
import com.akari.ppx.utils.hideIcon
import com.akari.ppx.utils.FemalePromptColors
import com.akari.ppx.ui.importBackupRequest
import com.akari.ppx.ui.openRuntimeLog

val prefItems: List<List<PrefItem?>> = (0..3).map { index ->
    when (Page.fromIndex(index)) {
        Page.PURITY -> {
            listOf(
                SwitchItem(
                    key = "save_image",
                    title = "图片去水印",
                    summary = "图片/动图无损保存"
                ),
                SwitchItem(
                    key = "save_video",
                    title = "视频去水印",
                    summary = "下载链接重解析为播放链接"
                ),
                SwitchItem(
                    key = "remove_ads",
                    title = "去除广告",
                    summary = "去除启动页/帖子/评论/小程序等广告"
                ),
                SwitchItem(
                    key = "skip_splash",
                    title = "跳过启动展示页",
                    summary = "隐藏启动展示图；开关后先进入一次皮皮虾，下次冷启动生效，初始化时仍可能短暂白屏"
                ),
                SwitchItem(
                    key = "remove_red_dots",
                    title = "去除红点",
                    summary = "去除关注频道/底栏/插眼红点；消息99+开启时保留消息角标"
                ),
                SwitchItem(
                    key = "remove_stories",
                    title = "去除头像列表",
                    summary = "隐藏推荐和关注频道顶部的横向头像栏，切换后重启皮皮虾"
                ),
                SwitchItem(
                    key = "disable_update",
                    title = "屏蔽更新",
                    summary = "不显示更新提示/禁用自动更新"
                ),
                SwitchItem(
                    key = "remove_teenager_dialog",
                    title = "关闭未成年人弹窗",
                    summary = "仍可从设置中进入未成年人模式"
                ),
                SwitchItem(
                    key = "remove_privacy_dialog",
                    title = "关闭个人信息保护指引",
                    summary = "隐藏启动时的个人信息保护指引"
                ),
                SwitchItem(
                    key = "hide_new_medal_popup",
                    title = "关闭新徽章弹窗",
                    summary = "隐藏「获得新徽章」弹窗，开启后重启皮皮虾"
                ),
                SwitchItem(
                    key = "simplify_share",
                    title = "精简分享",
                    summary = "移除分享到QQ/QQ空间/微信/朋友圈"
                ),
                SwitchItem(
                    key = "remove_comments",
                    title = "屏蔽评论（正则表达式，以|分割）",
                    summary = "依据关键词/用户名屏蔽评论"
                ),
                EditItem(
                    key = "remove_comments_keywords",
                    dependency = "remove_comments",
                    title = "关键词",
                    default = """\[((?!b).)*\]|.*送了.*|.*直接送.*|.*已送.*|.*想送.*|.*送|.*必神.*|.*神了.*|.*送神.*|.*神评.*|.*要神.*|冲.*|.*来晚了|.*尊/|.*\uD83D\uDD25.*|.*业绩.*|.*青铜.*|.*白银.*|.*黄金.*|.*钻石.*|.*至尊.*|.*啃|.*冲锋|💎|，|。|走量|""",
                    multi = true
                ),
                EditItem(
                    key = "remove_comments_users",
                    dependency = "remove_comments",
                    title = "用户名",
                    default = """至尊军团.*|散仙阁.*|神评学院.*|""",
                    multi = true
                ),
                SwitchItem(
                    key = "remove_feeds",
                    title = "屏蔽帖子（正则表达式，以|分割）",
                    summary = "依据关键词/用户名屏蔽帖子"
                ),
                EditItem(
                    key = "remove_feeds_keywords",
                    dependency = "remove_feeds",
                    title = "关键词",
                    multi = true
                ),
                EditItem(
                    key = "remove_feeds_users",
                    dependency = "remove_feeds",
                    title = "用户名",
                    multi = true
                ),
                SwitchItem(
                    key = "remove_official_feeds",
                    title = "屏蔽官方账号帖子"
                ),
                SwitchItem(
                    key = "remove_promotional_feeds",
                    title = "屏蔽带货帖子"
                ),
                SwitchItem(
                    key = "remove_live_feeds",
                    title = "屏蔽直播帖子"
                ),
                SwitchItem(
                    key = "remove_avatar_decoration",
                    title = "屏蔽头像挂饰",
                    summary = "移除活动挂饰"
                ),
                SwitchItem(
                    key = "hide_nickname_medals",
                    title = "隐藏帖子和评论的昵称徽章",
                    summary = "隐藏帖子和评论的昵称徽章及他人主页的徽章，切换后重启皮皮虾"
                ),
                SwitchItem(
                    key = "disable_history_items",
                    title = "关闭浏览历史记录",
                    summary = "不再记录浏览历史"
                ),
                SwitchItem(
                    key = "modify_channels",
                    title = "启用自定义频道",
                    summary = "按管理频道中保存的顺序显示，切换后重启皮皮虾"
                ),
                ChannelListItem(
                    key = CHANNEL_KEY,
                    title = "管理频道",
                    dialogTitle = "长按频道进行排序",
                    summary = "选择并排序首页频道。部分版本将图片、文字合并为图文",
                ),
                ListItem(
                    key = "default_channel",
                    title = "默认频道",
                    entries = CATEGORY_NAMES.zip(CATEGORY_TYPES.map { it.toString() }).toMap(),
                    default = "1"
                )
            )
        }
        Page.ASSIST -> {
            listOf(
                SwitchItem(
                    key = "remove_download_restrictions",
                    title = "解除下载限制",
                    summary = "解除无法保存/不显示下载按钮的限制"
                ),
                SwitchItem(
                    key = "show_register_escape_time",
                    title = "个人主页显示注册/出黑屋时间",
                    summary = "点击主页时间将复制到剪贴板"
                ),
                SwitchItem(
                    key = "save_audio",
                    title = "保存音频",
                    summary = "分享->保存音频"
                ),
                SwitchItem(
                    key = "copy_item",
                    title = "复制文字",
                    summary = "分享->复制文字"
                ),
                ListItem(
                    key = "comment_text_color",
                    title = "评论文字颜色",
                    summary = "红色在本机显示；对方需使用兼容客户端。含@或时间链接的评论保留原格式。",
                    entries = mapOf("不处理" to "none", "蓝色" to "blue", "红色" to "red"),
                    default = "none"
                ),
                SwitchItem(
                    key = "unlock_illegal_words",
                    title = "解锁屏蔽词",
                    summary = "允许使用被和谐词语(如\uD83D\uDC02\uD83C\uDF7A等)"
                ),
                SwitchItem(
                    key = "unlock_danmaku",
                    title = "解锁高级弹幕特权",
                    summary = "允许使用彩色弹幕、置顶/置底弹幕"
                ),
                SwitchItem(
                    key = "unlock_highlight",
                    title = "解锁视频亮点功能",
                    summary = "可在评论添加时间传送门"
                ),
                SwitchItem(
                    key = "unlock_search_user_limits",
                    title = "解除搜索用户限制",
                    summary = "允许搜索用户的评论/插眼"
                ),
                SwitchItem(
                    key = "unlock_1080p_limit",
                    title = "解除发帖1080P限制",
                    summary = "发帖时支持1080P以上的视频"
                ),
                SwitchItem(
                    key = "unlock_emoji_limit",
                    title = "解除收藏表情数限制",
                    summary = "支持收藏更多的表情"
                ),
                SwitchItem(
                    key = "enable_custom_emoticon",
                    title = "自定义表情分组",
                    summary = "表情面板底部新增入口，支持多分组与导入导出"
                ),
                SwitchItem(
                    key = "batch_collect_emoticon",
                    title = "长按一键收藏表情",
                    summary = "长按评论表情可一键收藏到官方表情和自定义分组"
                ),
                SwitchItem(
                    key = "enable_custom_video",
                    title = "自定义视频分组",
                    summary = "评论工具栏新增视频库，分享菜单保存无水印视频并显示下载进度"
                ),
                TextItem(
                    key = "storage_dir",
                    title = "自定义数据目录",
                    summary = "设置、表情、视频与备份统一保存在可见的 Android/media 目录，可在此修改",
                    onClick = { com.akari.ppx.ui.showStorageDirDialog(it) }
                ),
                TextItem(
                    key = "export_backup",
                    title = "导出完整备份（设置 + 表情 + 视频）",
                    summary = "ZIP 包含模块设置、表情分组和原文件、视频分组、视频及封面；显示处理进度",
                    onClick = { com.akari.ppx.ui.exportBackup(it) }
                ),
                TextItem(
                    key = "import_backup",
                    title = "导入备份",
                    summary = "从 ZIP 恢复设置和全部媒体，校验后按分组合并；兼容旧 JSON，完成后重启皮皮虾",
                    onClick = { importBackupRequest.get()?.invoke() }
                ),
                SwitchItem(
                    key = "unlock_send_god_limit",
                    title = "解除神评已送满限制",
                    summary = "显示已送满评论的送神入口，结果以服务器为准"
                ),
                SwitchItem(
                    key = CommentGod.BUTTON,
                    title = "显示送神按钮",
                    summary = "在一级评论和评论详情底栏的点赞旁显示送神。开启后重启皮皮虾。"
                ),
                SwitchItem(
                    key = AutoSendGod.ENABLED,
                    title = "自动送神评",
                    summary = "打开评论区时自动送神，每帖在本次运行中最多尝试一次。已有至少 2 条神评时跳过。开启后重启皮皮虾。"
                ),
                ListItem(
                    key = AutoSendGod.MODE,
                    title = "送神目标",
                    entries = mapOf(
                        "第一楼（默认）" to AutoSendGod.FIRST,
                        "点赞最多" to AutoSendGod.MOST_LIKED,
                        "指定楼层" to AutoSendGod.SPECIFIED
                    ),
                    summary = "按首批一级评论计算，点赞相同时取靠前的一楼"
                ),
                EditItem(
                    key = AutoSendGod.FLOOR,
                    title = "送神楼层",
                    default = "1",
                    positiveInteger = true
                ),
                SwitchItem(
                    key = "unlock_video_comment_limit",
                    title = "解除楼中楼视频限制",
                    summary = "楼中楼可以评论视频"
                ),
                SwitchItem(
                    key = "prevent_mistouch",
                    title = "划视频防误触",
                    summary = "左右划视频时不会触发快进快退"
                ),
                SwitchItem(
                    key = "query_danmaku_sender",
                    title = "查询弹幕发送人",
                    summary = "双击弹幕跳转其主页"
                ),
                SwitchItem(
                    key = "enable_female_prompt",
                    title = "开启母虾提示",
                    summary = "评论区的母虾名字使用指定颜色；重启皮皮虾生效"
                ),
                ColorItem(
                    key = "female_prompt_color",
                    title = "母虾提示颜色",
                    default = FemalePromptColors.DEFAULT,
                    dependency = "enable_female_prompt"
                ),
                CheckBoxListItem(
                    key = "enable_double_layout_style",
                    title = "开启双列布局",
                    summary = "指定区域使用双列布局",
                    items = listOf(
                        CheckBoxItem(title = "推荐帖子", key = "bds_default_enable_feed_double_layout_list"),
                        CheckBoxItem(title = "用户全部", key = "bds_enable_double_layout_style_moments_profile"),
                        CheckBoxItem(title = "用户帖子", key = "bds_enable_double_layout_style_contributions_profile"),
                        CheckBoxItem(title = "用户评论", key = "bds_enable_double_layout_style_comments_profile"),
                        CheckBoxItem(title = "用户插眼", key = "bds_enable_double_layout_style_wards_profile"),
                        CheckBoxItem(title = "个人收藏", key = "bds_enable_double_layout_style_collection"),
                        CheckBoxItem(title = "标签话题", key = "bds_enable_double_layout_style_hash_tag"),
                        CheckBoxItem(title = "历史记录", key = "bds_enable_double_layout_style_read_history"),
                    )
                ),
                SwitchItem(
                    key = "enable_digg_sound",
                    title = "开启点赞音效",
                    summary = "点赞时附带音效"
                ),
                SwitchItem(
                    key = "enable_old_god_icon_style",
                    title = "开启旧版神评样式",
                    summary = "不带皮皮虾文字"
                ),
                SwitchItem(
                    key = "enable_show_location_label",
                    title = "发帖显示地点标签",
                    summary = "发帖时可添加地点"
                ),
                SwitchItem(
                    key = "use_feed_footer_new_style",
                    title = "帖子页脚使用新布局",
                    summary = "分享、评论、赞、踩"
                ),
                SwitchItem(
                    key = "show_feed_ward_button",
                    title = "列表常驻插眼按钮",
                    summary = "在首页和个人主页的帖子列表右侧显示插眼，切换后重启皮皮虾"
                ),
                SwitchItem(
                    key = "modify_interaction_style",
                    title = "修改默认交互样式",
                    summary = "修改点赞与点踩的显示样式"
                ),
                ListItem(
                    key = "digg_style",
                    dependency = "modify_interaction_style",
                    title = "点赞样式",
                    entries = mapOf(
                        "默认" to "10",
                        "沙雕" to "50",
                        "握草" to "40",
                        "刺激" to "20",
                        "感动" to "30"
                    )
                ),
                ListItem(
                    key = "diss_style",
                    dependency = "modify_interaction_style",
                    title = "点踩样式",
                    entries = mapOf(
                        "默认" to "10",
                        "咳~忒" to "20",
                        "我打" to "30",
                        "鲲" to "40"
                    )
                ),
                SwitchItem(
                    key = "show_exact_comment_time",
                    title = "显示评论具体时间"
                ),
                EditItem(
                    key = "recent_time_format",
                    dependency = "show_exact_comment_time",
                    title = "近日时间格式（倒序，以|分割）",
                    default = "今天HH点mm分ss秒|昨天HH点mm分ss秒|前天HH点mm分ss秒|",
                    multi = true
                ),
                EditItem(
                    key = "exact_time_format",
                    dependency = "show_exact_comment_time",
                    default = "yyyy-MM-dd HH:mm:ss",
                    title = "之前时间格式"
                ),
                SwitchItem(
                    key = "video_floating_window",
                    title = "小窗模式",
                    summary = "播放视频时回到桌面，继续在小窗播放。需允许皮皮虾显示悬浮窗"
                ),
                SwitchItem(
                    key = "video_clear_screen",
                    title = "播放清屏",
                    summary = "全屏播放时隐藏上下栏，点按暂停后恢复"
                ),
                SwitchItem(
                    key = "keep_video_play_speed",
                    title = "长按视频保持加速",
                    summary = "再次长按取消加速"
                ),
                ListItem(
                    key = "normal_play_speed",
                    title = "全局视频倍速",
                    entries = mapOf(
                        "0.1X" to "0.1",
                        "0.25X" to "0.25",
                        "0.5X" to "0.5",
                        "0.75X" to "0.75",
                        "1.0X" to "1.0",
                        "1.25X" to "1.25",
                        "1.5X" to "1.5",
                        "1.75X" to "1.75",
                        "2.0X" to "2.0",
                        "2.5X" to "2.5",
                        "3.0X" to "3.0"
                    ),
                    default = "1.0"
                ),
                ListItem(
                    key = "pressed_play_speed",
                    title = "长按视频倍速",
                    entries = mapOf(
                        "0.1X" to "0.1",
                        "0.25X" to "0.25",
                        "0.5X" to "0.5",
                        "0.75X" to "0.75",
                        "1.0X" to "1.0",
                        "1.25X" to "1.25",
                        "1.5X" to "1.5",
                        "1.75X" to "1.75",
                        "2.0X" to "2.0",
                        "2.5X" to "2.5",
                        "3.0X" to "3.0"
                    ),
                    default = "2.0"
                )
            )
        }
        Page.AUTO -> {
            listOf(
                SwitchItem(
                    key = "auto_browse",
                    title = "自动切换下一条"
                ),
                EditItem(
                    key = "auto_browse_frequency",
                    dependency = "auto_browse",
                    title = "频率设置(ms)",
                    default = "3000"
                ),
                SwitchItem(
                    key = "video_delay_handoff",
                    dependency = "auto_browse",
                    title = "视频播放完再切换"
                ),
                SwitchItem(
                    key = "auto_digg",
                    title = "自动点赞",
                    summary = "自动切换时赞成功不显示（实际已赞）"
                ),
                SwitchItem(
                    key = "digg_pause_after_frequent",
                    dependency = "auto_digg",
                    title = "点赞频繁后暂停自动切换"
                ),
                SwitchItem(
                    key = "auto_diss",
                    title = "自动点踩",
                    summary = "自动切换时踩成功不显示（实际已踩）"
                ),
                SwitchItem(
                    key = "diss_pause_after_frequent",
                    dependency = "auto_diss",
                    title = "点踩频繁后暂停自动切换",
                ),
                SwitchItem(
                    key = "auto_comment",
                    title = "自动评论"
                ),
                EditItem(
                    key = "comment_text",
                    dependency = "auto_comment",
                    title = "评论内容"
                ),
                ListItem(
                    key = "auto_comment_condition",
                    dependency = "auto_comment",
                    title = "评论条件",
                    entries = mapOf(
                        "无条件" to "0",
                        "为帖子点赞时" to "1",
                    ),
                    default = "1"
                ),
                SwitchItem(
                    key = "auto_comment_digg",
                    title = "自动评论点赞",
                    summary = "评论时为自己点赞"
                ),
                SwitchItem(
                    key = "auto_ward",
                    title = "自动插眼"
                ),
                ListItem(
                    key = "auto_ward_condition",
                    dependency = "auto_ward",
                    title = "插眼条件",
                    entries = mapOf(
                        "为帖子点赞时" to "0",
                        "为帖子评论时" to "1",
                        "为评论送神时" to "2"
                    )
                ),
                SwitchItem(
                    key = "auto_send_god",
                    dependency = "unlock_send_god_limit",
                    title = "自动为已送满的评论送神"
                ),
                ListItem(
                    key = "auto_send_god_time_limit",
                    dependency = "auto_send_god",
                    title = "评论时间",
                    entries = mapOf(
                        "半小时内" to "1800",
                        "1小时内" to "3600",
                        "6小时内" to "21600",
                        "12小时内" to "43200",
                        "一天内" to "86400",
                        "三天内" to "259200",
                        "七天内" to "604800",
                        "半个月内" to "1296000",
                        "一个月内" to "2592000",
                        "半年内" to "15552000",
                        "一年内" to "31104000"
                    ),
                    default = "86400"
                ),
                SwitchItem(
                    key = "modify_share_counts",
                    title = "自动刷转发次数",
                    summary = "转发一次后转发次数+100（每日上限）"
                )
            )
        }
        Page.MISC -> {
            listOf(
                SwitchItem(
                    key = "hide_icon",
                    title = "隐藏桌面图标",
                    onClick = ::hideIcon
                ),
                ItemDivider,
                TextItem(
                    key = "runtime_log",
                    title = "运行日志",
                    summary = "查看模块加载、设置读取与功能执行记录",
                    onClick = { openRuntimeLog(it) }
                ),
                ItemDivider,
                SwitchItem(
                    key = "remove_bottom_view",
                    title = "去除底栏",
                    summary = "隐藏首页底部导航，横滑切换频道时保持隐藏"
                ),
                SwitchItem(
                    key = "remove_welfare_entry",
                    title = "隐藏底栏福利入口",
                    summary = "隐藏底栏中的福利中心入口"
                ),
                SwitchItem(
                    key = "remove_publish_button",
                    title = "去除发布按钮"
                ),
                SwitchItem(
                    key = "hide_home_search_entry",
                    title = "隐藏首页搜索入口",
                    summary = "隐藏首页右上角的放大镜图标，切换后重启皮皮虾"
                ),
                SwitchItem(
                    key = "hide_home_game_entry",
                    title = "隐藏游戏入口",
                    summary = "隐藏首页右上角的小游戏图标，切换后重启皮皮虾"
                ),
                SwitchItem(
                    key = "hide_coin_float_ball",
                    title = "隐藏金币悬浮球",
                    summary = "隐藏首页、帖子详情和全屏视频等页面的金币及红包悬浮球，切换后重启皮皮虾"
                ),
                SwitchItem(
                    key = "hide_bottom_topic_tab",
                    title = "隐藏话题栏位"
                ),
                SwitchItem(
                    key = "hide_bottom_message_tab",
                    title = "隐藏消息栏位"
                ),
                SwitchItem(
                    key = "remove_detail_bottom_view",
                    title = "去除评论页底栏",
                    summary = "会同时隐藏详情页底部的回复输入框和操作栏；需要底部回复入口时请关闭，重启皮皮虾生效"
                ),
                ItemDivider,
                SwitchItem(
                    key = "show_mine_settings_entry",
                    title = "显示我的页-设置入口",
                    summary = "在皮友助手下方显示独立的设置横行，隐藏更多功能后仍可打开皮皮虾设置；重启皮皮虾生效"
                ),
                SwitchItem(
                    key = "hide_mine_pet_entry",
                    title = "隐藏我的页-宠物乐园",
                    summary = "隐藏我的页顶部「进入宠物乐园」横幅"
                ),
                SwitchItem(
                    key = "hide_mine_history_entry",
                    title = "隐藏我的页-历史记录",
                    summary = "隐藏我的页「历史记录」整行"
                ),
                SwitchItem(
                    key = "hide_mine_welfare_entry",
                    title = "隐藏我的页-福利中心",
                    summary = "隐藏我的页「福利中心」整行"
                ),
                SwitchItem(
                    key = "hide_mine_create_center",
                    title = "隐藏我的页-创作中心",
                    summary = "隐藏我的页「创作中心」整行"
                ),
                SwitchItem(
                    key = "hide_mine_more_functions",
                    title = "隐藏我的页-更多功能",
                    summary = "隐藏我的页「更多功能」整块（神评鉴定 / 设置）"
                ),
                ItemDivider,
                SwitchItem(
                    key = "customize",
                    title = "开启自定义"
                ),
                SwitchItem(
                    key = "modify_message_counts",
                    title = "消息99+",
                    summary = "仅修改本机显示，优先于去除红点；重启皮皮虾生效"
                ),
                SwitchItem(
                    key = "enter_black_house",
                    dependency = "customize",
                    title = "进小黑屋"
                ),
                ListItem(
                    key = "certify_type",
                    dependency = "customize",
                    title = "认证类型",
                    entries = mapOf(
                        "无" to "0",
                        "黄V认证" to "1",
                        "官方认证" to "2",
                        "橙V认证" to "3"
                    )
                ),
                EditItem(
                    key = "certify_desc",
                    dependency = "customize",
                    title = "认证描述"
                ),
                EditItem(
                    key = "username",
                    dependency = "customize",
                    title = "用户名"
                ),
                EditItem(
                    key = "description",
                    dependency = "customize",
                    title = "个性签名"
                ),
                EditItem(
                    key = "like_count",
                    dependency = "customize",
                    title = "获赞"
                ),
                EditItem(
                    key = "followers_count",
                    dependency = "customize",
                    title = "粉丝"
                ),
                EditItem(
                    key = "following_count",
                    dependency = "customize",
                    title = "关注"
                ),
                EditItem(
                    key = "point",
                    dependency = "customize",
                    title = "积分"
                )
            )
        }
        else -> {
            listOf()
        }
    }
} .mapIndexed { index, items ->
    if (index != 1) items else {
        val video = items.first { it is SwitchItem && it.key == "unlock_video_comment_limit" }
        items.filter { it !== video }.toMutableList().apply {
            add(indexOfFirst { it is ListItem && it.key == "comment_text_color" } + 1, video)
        }
    }
}



enum class Page(val index: Int) {
    PURITY(0),
    ASSIST(1),
    AUTO(2),
    MISC(3);

    companion object {
        fun fromIndex(index: Int) = values().find { page -> page.index == index }
    }
}

sealed interface PrefItem

class TextItem(
    val key: String = "",
    val title: String,
    val summary: String? = null,
    val onClick: (Context) -> Unit = { }
) : PrefItem

class SwitchItem(
    val key: String,
    val title: String,
    val summary: String? = null,
    val dependency: String? = null,
    val onClick: (Context, Boolean) -> Unit = { _, _ -> }
) : PrefItem

class EditItem(
    val key: String,
    val title: String,
    val default: String = "",
    val multi: Boolean = false,
    val dependency: String? = null,
    val positiveInteger: Boolean = false
) : PrefItem

class ListItem(
    val key: String,
    val title: String,
    val entries: Map<String, String>,
    val default: String = entries.values.first(),
    val summary: String? = null,
    val dependency: String? = null
) : PrefItem

class ColorItem(
    val key: String,
    val title: String,
    val default: String,
    val dependency: String? = null
) : PrefItem

class CheckBoxListItem(
    val key: String,
    val title: String,
    val summary: String? = null,
    val items: List<CheckBoxItem>,
    val dependency: String? = null
) : PrefItem

class ChannelListItem(
    val key: String,
    val title: String,
    val dialogTitle: String = title,
    val summary: String? = null,
    val dependency: String? = null
) : PrefItem

object ItemDivider : PrefItem

// 分类只组织展示，保持原有配置键与 Hook 配置兼容。
data class SettingsSection(val title: String, val items: List<PrefItem>)

data class SettingsCategory(
    val title: String,
    val description: String,
    val sections: List<SettingsSection>
) {
    val items: List<PrefItem> get() = sections.flatMap { it.items }
}

fun PrefItem.settingKey(): String = when (this) {
    is TextItem -> key
    is SwitchItem -> key
    is EditItem -> key
    is ListItem -> key
    is ColorItem -> key
    is CheckBoxListItem -> key
    is ChannelListItem -> key
    else -> ""
}

val settingsCategories: List<SettingsCategory> by lazy {
    val all = prefItems.flatten().filterNotNull().filter {
        it !== ItemDivider && AutomationAvailability.isSettingAvailable(it.settingKey())
    }
    val byKey = all.associateBy { it.settingKey() }
    fun section(title: String, vararg keys: String) = SettingsSection(
        title, keys.map { byKey.getValue(it) }
    )
    listOf(
        SettingsCategory("首页与导航", "频道、底栏、红点", listOf(
            section("频道与布局", "modify_channels", CHANNEL_KEY, "default_channel", "enable_double_layout_style"),
            section("首页入口", "hide_home_search_entry", "remove_stories", "hide_home_game_entry", "hide_coin_float_ball"),
            section("底部导航", "remove_bottom_view", "hide_bottom_topic_tab", "hide_bottom_message_tab", "remove_welfare_entry", "remove_publish_button"),
            section("红点与角标", "remove_red_dots", "modify_message_counts")
        )),
        SettingsCategory("帖子与过滤", "广告、关键词、插眼", listOf(
            section("广告过滤", "remove_ads"),
            section("帖子过滤", "remove_feeds", "remove_feeds_keywords", "remove_feeds_users", "remove_official_feeds", "remove_promotional_feeds", "remove_live_feeds"),
            section("帖子操作栏", "use_feed_footer_new_style", "show_feed_ward_button", "modify_interaction_style", "digg_style", "diss_style", "enable_digg_sound")
        )),
        SettingsCategory("评论与发布", "送神、评论样式、发帖", listOf(
            section("评论过滤", "remove_comments", "remove_comments_keywords", "remove_comments_users"),
            section("评论显示", "remove_detail_bottom_view", "enable_old_god_icon_style", "enable_female_prompt", "female_prompt_color", "show_exact_comment_time", "recent_time_format", "exact_time_format"),
            section("评论功能", "comment_text_color", "unlock_illegal_words", "unlock_video_comment_limit", "unlock_highlight", "unlock_send_god_limit", CommentGod.BUTTON),
            section("自动送神评", AutoSendGod.ENABLED, AutoSendGod.MODE, AutoSendGod.FLOOR),
            section("发帖功能", "unlock_1080p_limit", "enable_show_location_label")
        )),
        SettingsCategory("视频与弹幕", "小窗、清屏、倍速", listOf(
            section("播放画面", "video_floating_window", "video_clear_screen"),
            section("播放与手势", "normal_play_speed", "pressed_play_speed", "keep_video_play_speed", "prevent_mistouch"),
            section("弹幕功能", "unlock_danmaku", "query_danmaku_sender")
        )),
        SettingsCategory("下载与分享", "去水印、保存、转发", listOf(
            section("下载与保存", "remove_download_restrictions", "save_image", "save_video", "save_audio"),
            section("分享面板", "copy_item", "simplify_share")
        )),
        SettingsCategory("表情与视频", "自定义分组、收藏", listOf(
            section("分组与收藏", "enable_custom_emoticon", "batch_collect_emoticon", "unlock_emoji_limit"),
            section("自定义视频", "enable_custom_video")
        )),
        SettingsCategory("个人资料", "我的页面、用户信息", listOf(
            section("我的页入口", "show_mine_settings_entry", "hide_mine_pet_entry", "hide_mine_history_entry", "hide_mine_welfare_entry", "hide_mine_create_center", "hide_mine_more_functions"),
            section("用户信息", "show_register_escape_time", "unlock_search_user_limits", "remove_avatar_decoration", "hide_nickname_medals"),
            section("本机资料自定义", "customize", "username", "description", "certify_type", "certify_desc", "like_count", "followers_count", "following_count", "point", "enter_black_house")
        )),
        SettingsCategory("启动与隐私", "开屏、弹窗、浏览记录", listOf(
            section("启动与提示", "skip_splash", "remove_teenager_dialog", "remove_privacy_dialog", "hide_new_medal_popup", "disable_update"),
            section("浏览记录", "disable_history_items")
        )),
        SettingsCategory("模块与备份", "备份恢复、存储目录、桌面图标与日志", listOf(
            section("数据与备份", "storage_dir", "export_backup", "import_backup"),
            section("模块设置", "hide_icon", "runtime_log")
        ))
    )
}
