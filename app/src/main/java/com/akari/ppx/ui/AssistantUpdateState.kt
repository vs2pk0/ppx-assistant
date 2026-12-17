package com.akari.ppx.ui

import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.akari.ppx.BuildConfig
import com.akari.ppx.R
import com.akari.ppx.data.Const
import com.akari.ppx.ui.screen.line
import com.akari.ppx.ui.screen.muted
import com.akari.ppx.utils.*
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AssistantUpdateState(
    private val installed: String = BuildConfig.VERSION_NAME,
    private val latest: suspend () -> AssistantRelease? = { withContext(Dispatchers.IO) { AssistantUpdates.latest() } }
) {
    var checking by mutableStateOf(false)
        private set
    var release by mutableStateOf<AssistantRelease?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var prompt by mutableStateOf(false)
        private set

    fun dismiss() { prompt = false }

    suspend fun check(manual: Boolean) {
        if (checking) return
        checking = true
        try {
            val found = latest()
            release = found?.takeIf { AssistantUpdates.isNewer(it.version, installed) }
            prompt = release != null
            message = when {
                prompt -> "发现新版本 ${release?.version}"
                !manual -> null
                found == null -> "暂无正式版本"
                else -> "当前已是最新版本"
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            if (manual) message = "检查失败，请稍后重试"
        } finally {
            checking = false
        }
    }
}

@Composable
internal fun rememberAssistantUpdateCheck(): AssistantUpdateState {
    val state = remember { AssistantUpdateState() }
    LaunchedEffect(state) { state.check(manual = false) }
    state.release?.takeIf { state.prompt }?.let { release ->
        AlertDialog(
            onDismissRequest = state::dismiss,
            title = { Text("发现新版本 ${release.version}", fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("当前版本 ${BuildConfig.VERSION_NAME}，请选择下载方式。", color = muted)
                    UpdateLinks()
                    ReleaseMarkdown(release.notes)
                }
            },
            confirmButton = { TextButton(onClick = state::dismiss) { Text("稍后再说") } },
            shape = MaterialTheme.shapes.large
        )
    }
    return state
}

@Composable
internal fun UpdateLinks() {
    DownloadRow("夸克网盘", R.drawable.ic_quark_drive, Const.QUARK_DRIVE)
    Divider(color = line)
    DownloadRow("中国移动网盘", R.drawable.ic_china_mobile_drive, Const.MOBILE_DRIVE)
}

@Composable
private fun DownloadRow(title: String, logo: Int, url: String) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { context.openBrowser(url) }.heightIn(min = 54.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Image(painterResource(logo), null, Modifier.size(30.dp))
        Text(title, Modifier.weight(1f), fontWeight = FontWeight.Medium)
        TextButton(onClick = {
            clipboard.setText(AnnotatedString(url))
            context.showToast("已复制${title}链接")
        }) { Text("复制链接") }
    }
}

@Composable
private fun ReleaseMarkdown(notes: String) {
    val context = LocalContext.current
    val markwon = remember(context) {
        Markwon.builder(context)
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                    builder.linkResolver { view, _ -> view.context.openProjectPage() }
                }
            })
            .build()
    }
    val rendered = remember(markwon, notes) { markwon.toMarkdown(notes) }
    val textColor = MaterialTheme.colors.onSurface.toArgb()
    val linkColor = MaterialTheme.colors.primary.toArgb()
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { TextView(it).apply {
            textSize = 14f
            setTextIsSelectable(true)
            movementMethod = LinkMovementMethod.getInstance()
        } },
        update = { view ->
            view.setTextColor(textColor)
            view.setLinkTextColor(linkColor)
            markwon.setParsedMarkdown(view, rendered)
        }
    )
}
