package com.akari.ppx.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akari.ppx.R
import com.akari.ppx.data.Prefs
import com.akari.ppx.data.SettingsCategory
import com.akari.ppx.data.settingsCategories
import com.akari.ppx.utils.VersionChecker
import com.akari.ppx.utils.openBrowser
import com.akari.ppx.utils.showToast
import com.akari.ppx.utils.startPPX
import kotlinx.coroutines.launch

internal val muted @Composable get() = MaterialTheme.colors.onSurface.copy(alpha = .72f)
internal val line @Composable get() = MaterialTheme.colors.onSurface.copy(alpha = .12f)

@Composable
internal fun SettingsPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, border = BorderStroke(1.dp, line)) {
        Column(content = content)
    }
}

@Composable
internal fun SettingsTopBar(title: String, back: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 70.dp).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = back) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "返回") }
        Text(title, Modifier.semantics { heading() }, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun SettingsHome(
    active: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    state: LazyListState,
    open: (String) -> Unit
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 70.dp).padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text("皮友助手", Modifier.weight(1f).semantics { heading() }, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        OutlinedButton(
            onClick = { open("关于我们") }, shape = CircleShape, border = BorderStroke(1.dp, line),
            modifier = Modifier.heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            Icon(Icons.Outlined.Info, null, Modifier.size(17.dp))
            Spacer(Modifier.width(5.dp))
            Text("关于我们", fontSize = 13.sp)
        }
    }
    val focus = LocalFocusManager.current
    PreferenceScreen(null, state, query.trim()) {
        // Keep the first item stable so clearing a search also brings the status card back.
        item("search") {
            if (query.isBlank()) {
                ConnectionCard(active)
                Spacer(Modifier.height(16.dp))
            }
            OutlinedTextField(
                value = query, onValueChange = onQuery, singleLine = true, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索功能") }, shape = MaterialTheme.shapes.medium,
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = muted) },
                trailingIcon = if (query.isEmpty()) null else {
                    { IconButton(onClick = { onQuery(""); focus.clearFocus() }) { Icon(Icons.Outlined.Close, "清除搜索") } }
                },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    backgroundColor = MaterialTheme.colors.surface, unfocusedBorderColor = line, placeholderColor = muted
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() })
            )
        }
        if (query.isBlank()) {
            item("categories") { CategoryGrid(open) }
            item("sponsor") { SponsorCard() }
        }
    }
}

@Composable
private fun ConnectionCard(active: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var opening by remember { mutableStateOf(false) }
    val version = VersionChecker.targetVersion
    val host = when (version) {
        "(未知)" -> "未检测到皮皮虾"
        in VersionChecker.supportedVersions -> "皮皮虾 $version · 已适配"
        else -> "皮皮虾 $version · 暂未适配"
    }
    val start = MaterialTheme.colors.primary.copy(alpha = .09f)
    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
        .background(Brush.horizontalGradient(listOf(start, Color(0x16FF9448))))
        .border(1.dp, start, MaterialTheme.shapes.large).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(8.dp).background(if (active) Color(0xFF36855C) else Color(0xFFB26B2C), CircleShape))
                Text(if (active) "模块已启用" else "等待框架启用", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Text(host, color = muted, fontSize = 13.sp)
            Text(if (active) "修改后请强行停止再打开皮皮虾" else "请在 LSPosed 勾选皮皮虾", color = muted, fontSize = 12.sp)
        }
        Column(Modifier.clip(MaterialTheme.shapes.small).clickable(role = Role.Button, enabled = !opening) {
            opening = true
            scope.launch {
                try {
                    Prefs.flush()
                    startPPX(context) { context.showToast("无法打开皮皮虾") }
                } catch (_: Exception) {
                    context.showToast("设置同步失败，请重试")
                } finally {
                    opening = false
                }
            }
        }.padding(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.icon), null, Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)))
            Text("打开皮皮虾", Modifier.padding(top = 4.dp), color = MaterialTheme.colors.primary, fontSize = 12.sp)
        }
    }
}

private data class Tile(val icon: ImageVector, val tint: Color)

private fun SettingsCategory.tile() = when (title) {
    "首页与导航" -> Tile(Icons.Outlined.Home, Color(0xFFA32457))
    "帖子与过滤" -> Tile(Icons.AutoMirrored.Outlined.List, Color(0xFF69469A))
    "评论与发布" -> Tile(Icons.Outlined.Edit, Color(0xFF965318))
    "视频与弹幕" -> Tile(Icons.Outlined.PlayArrow, Color(0xFF256442))
    "下载与分享" -> Tile(Icons.Outlined.Share, Color(0xFF215D91))
    "表情与视频" -> Tile(Icons.Outlined.Face, Color(0xFF9A4255))
    "个人资料" -> Tile(Icons.Outlined.Person, Color(0xFF246563))
    "启动与隐私" -> Tile(Icons.Outlined.Lock, Color(0xFF725284))
    else -> Tile(Icons.Outlined.Settings, Color(0xFF555D76))
}

@Composable
private fun CategoryGrid(open: (String) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 300.dp && LocalDensity.current.fontScale < 1.35f) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("功能分类", Modifier.semantics { heading() }, fontWeight = FontWeight.SemiBold)
            settingsCategories.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { category ->
                        val (icon, tint) = category.tile()
                        val light = MaterialTheme.colors.isLight
                        val ink = if (light) tint else lerp(tint, Color.White, .58f)
                        val color = lerp(MaterialTheme.colors.surface, tint, if (light) .11f else .29f)
                        Surface(
                            onClick = { open(category.title) }, modifier = Modifier.weight(1f).fillMaxHeight(),
                            shape = MaterialTheme.shapes.large, color = color, contentColor = MaterialTheme.colors.onSurface
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(icon, null, Modifier.size(38.dp).background(MaterialTheme.colors.surface.copy(alpha = .75f),
                                        RoundedCornerShape(13.dp)).padding(8.dp), tint = ink)
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(20.dp), tint = ink)
                                }
                                Text(category.title, Modifier.padding(top = 5.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(category.description, color = ink, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SponsorCard() {
    val context = LocalContext.current
    var donation by rememberSaveable { mutableStateOf<Boolean?>(null) }
    donation?.let { DonationDialog(it) { donation = null } }
    SettingsPanel {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.FavoriteBorder, null, Modifier.size(34.dp)
                .background(MaterialTheme.colors.primary.copy(alpha = .09f), MaterialTheme.shapes.small).padding(7.dp),
                tint = MaterialTheme.colors.primary)
            Text("赞助皮友助手", Modifier.weight(1f).padding(start = 8.dp), fontWeight = FontWeight.SemiBold)
            TextButton(onClick = { context.openBrowser("https://afdian.com/a/mount-sb996") }) { Text("爱发电") }
        }
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (wechat in listOf(false, true)) {
                val color = if (wechat) Color(0xFF1E7954) else Color(0xFF1766A7)
                Button(onClick = { donation = wechat }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = MaterialTheme.shapes.small, elevation = null,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = color.copy(alpha = .10f),
                        contentColor = if (MaterialTheme.colors.isLight) color else lerp(color, Color.White, .65f)
                    )) {
                    Text(if (wechat) "微信支付" else "支付宝", Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(18.dp))
                }
            }
        }
    }
}
