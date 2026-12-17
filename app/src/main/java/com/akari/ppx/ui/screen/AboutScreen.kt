package com.akari.ppx.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akari.ppx.BuildConfig.VERSION_NAME
import com.akari.ppx.R
import com.akari.ppx.data.Const.GITHUB_REPO
import com.akari.ppx.data.Prefs
import com.akari.ppx.ui.AssistantUpdateState
import com.akari.ppx.ui.UpdateLinks
import com.akari.ppx.utils.VersionChecker
import com.akari.ppx.utils.openBrowser
import com.akari.ppx.utils.openProjectPage
import kotlinx.coroutines.launch

@Composable
internal fun AboutScreen(isActive: Boolean, updates: AssistantUpdateState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sync by Prefs.syncStatus
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colors.primary.copy(alpha = .09f), MaterialTheme.shapes.large)
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.icon), null, Modifier.size(60.dp).clip(RoundedCornerShape(16.dp)))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("皮友助手", style = MaterialTheme.typography.h5, fontWeight = FontWeight.Bold)
                Text("版本 $VERSION_NAME", style = MaterialTheme.typography.body2, color = muted)
            }
        }
        SettingsPanel {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("软件更新", fontWeight = FontWeight.SemiBold)
                    updates.message?.let { Text(it, style = MaterialTheme.typography.body2, color = muted) }
                }
                Button(onClick = { scope.launch { updates.check(manual = true) } }, enabled = !updates.checking,
                    modifier = Modifier.heightIn(min = 48.dp), shape = CircleShape, elevation = null) {
                    Text(if (updates.checking) "检查中…" else "检查更新")
                }
            }
            if (updates.release != null) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Divider(color = line)
                    UpdateLinks()
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("项目入口", fontWeight = FontWeight.SemiBold)
            SettingsPanel {
                AboutLinkRow("项目主页", Icons.Outlined.Home) { context.openProjectPage() }
                Divider(Modifier.padding(horizontal = 16.dp), color = line)
                AboutLinkRow("GitHub 仓库", Icons.Outlined.Build) { context.openBrowser("https://github.com/$GITHUB_REPO") }
                Divider(Modifier.padding(horizontal = 16.dp), color = line)
                AboutLinkRow("酷安主页", Icons.Outlined.Person) {
                    val url = "https://www.coolapk.com/u/270261"
                    openExternal(context, url, "com.coolapk.market", url)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("运行环境", fontWeight = FontWeight.SemiBold)
            SettingsPanel {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text((if (isActive) "模块已启用" else "模块未启用") + " · 皮皮虾 ${VersionChecker.targetVersion}",
                        fontWeight = FontWeight.SemiBold)
                    Text("适配皮皮虾 ${VersionChecker.supportedVersionLabel}", style = MaterialTheme.typography.body2, color = muted)
                    Text("设置同步：$sync", style = MaterialTheme.typography.body2, color = muted)
                    Text("在 LSPosed 中启用皮友助手，勾选皮皮虾。修改设置后请强行停止皮皮虾，再重新打开。",
                        style = MaterialTheme.typography.body2, color = muted)
                }
            }
        }
        Text("由我的馬眼会发光（vs2pk0）维护，基于 Secack / Akari 的开源项目继续开发。\n原项目 © 2020–2022 Secack，遵循 GPL-3.0 许可证。",
            style = MaterialTheme.typography.caption, color = muted, modifier = Modifier.padding(bottom = 20.dp))
    }
}

@Composable
private fun AboutLinkRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
        .heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(32.dp).background(MaterialTheme.colors.primary.copy(alpha = .09f),
            RoundedCornerShape(9.dp)).padding(6.dp), tint = MaterialTheme.colors.primary)
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.body2)
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.size(17.dp), tint = muted)
    }
}
