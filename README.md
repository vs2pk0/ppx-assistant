# 皮友助手

皮友助手是基于 LSPosed 的皮皮虾增强模块。可以从皮皮虾「我的」页进入助手，按功能分类浏览或直接搜索设置。

## 最近更新

- 0.0.25 新增皮皮虾 6.7.1 适配，确保评论区送神、自动送神评与常驻插眼等全部功能在新版宿主中正常生效。
- 0.0.24 修复推荐页开启双列布局后，点开视频黑屏、快速滑动时偶发闪退的问题。返回推荐页后仍保持双列。
- 0.0.23 新增皮皮虾 6.7.0 适配。首页改为分类卡片，保留功能搜索，底部可选择赞助方式。
- 在「视频与弹幕 → 播放画面」中可分别开启「小窗模式」和「播放清屏」。这两项默认关闭。
- 打开助手时会检查 GitHub 正式版，也可以在「关于我们」手动检查。有新版时，弹窗会显示更新说明和两个网盘入口。

## 主要功能

- **首页与评论**　调整频道和底栏，屏蔽广告，按关键词或用户过滤帖子和评论。
- **送神与插眼**　在评论区显示星标送神按钮，已送神时以粉色标记。支持自动给首楼、首批评论中点赞最多的一楼或指定楼层送神，也可在首页和他人主页的帖子里常驻插眼按钮。
- **媒体与播放**　保存图片、去水印视频和音频，调整视频播放倍速。分享时可将文字、图片或视频带到发帖编辑页。
- **表情与视频收藏**　分组管理和预览自定义表情、视频，一次导入全部官方收藏表情。保存自定义视频时会显示进度。
- **备份与恢复**　用 ZIP 导出和恢复模块设置、表情原图、视频及封面。

## 界面截图

<p>
  <img src="docs/screenshots/home-0.0.23.webp" alt="首页与功能分类" width="235">
  <img src="docs/screenshots/support-0.0.23.webp" alt="首页底部的赞助入口" width="235">
</p>
<p>
  <img src="docs/screenshots/playback-0.0.23.webp" alt="小窗模式与播放清屏开关" width="235">
  <img src="docs/screenshots/about-0.0.23.webp" alt="检查更新与项目主页" width="235">
</p>

## 安装与使用

安装 APK 后，在 LSPosed 中启用「皮友助手」并勾选「皮皮虾」作用域。修改开关后，强行停止并重新打开皮皮虾使设置生效。

适配皮皮虾 6.2.0、6.5.0、6.5.5、6.6.1、6.6.5、6.7.0 和 6.7.1。支持 LSPosed 1.9.x 旧版入口及支持 libxposed API 102 的现代框架。

- **小窗模式**　允许「皮皮虾」显示悬浮窗。在视频播放中回到桌面即可继续观看。拖动小窗可调整位置，轻触暂停或继续，左上角返回皮皮虾，右上角关闭。
- **播放清屏**　在视频频道全屏播放时收起顶部频道栏与底部导航，暂停后重新显示。普通列表保留导航。

[项目主页](https://mount.sb996.cn/software/ppx-assistant) · [GitHub 正式版](https://github.com/vs2pk0/ppx-assistant/releases/latest) · [夸克网盘](https://pan.quark.cn/s/544e1bcce493) · [中国移动网盘](https://yun.139.com/shareweb/#/w/i/2zwSkxsemeT7n)

## 赞赏支持

如果皮友助手用得顺手，欢迎支持后续维护和版本适配。[在爱发电支持 Mount](https://afdian.com/a/mount-sb996)

<p>
  <img src="app/src/main/res/drawable-nodpi/donate_wechat.png" alt="微信赞赏收款码" width="185">
  <img src="app/src/main/res/drawable-nodpi/donate_alipay.jpg" alt="支付宝赞赏收款码" width="185">
</p>

本项目基于 [Secack/ppx](https://github.com/Secack/ppx) 继续维护，采用 [GPL-3.0](LICENSE) 许可证。[问题反馈](https://github.com/vs2pk0/ppx-assistant/issues)
