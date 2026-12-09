package com.akari.ppx.ui

import android.text.method.LinkMovementMethod
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.akari.ppx.BuildConfig
import com.akari.ppx.utils.AssistantRelease
import com.akari.ppx.utils.AssistantUpdates
import com.akari.ppx.utils.openProjectPage
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.MarkwonConfiguration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AssistantUpdateState {
    var checking by mutableStateOf(false)
        private set
    var release by mutableStateOf<AssistantRelease?>(null)

    suspend fun check(manual: Boolean, notify: (String) -> Unit) {
        if (checking) return
        checking = true
        try {
            val latest = withContext(Dispatchers.IO) { AssistantUpdates.latest() }
            if (latest != null && AssistantUpdates.isNewer(latest.version, BuildConfig.VERSION_NAME)) {
                release = latest
            } else if (manual) notify("暂无更新")
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            if (manual) notify("检查更新失败，请稍后重试")
        } finally {
            checking = false
        }
    }
}

@Composable
fun rememberAssistantUpdateCheck(): Pair<Boolean, () -> Unit> {
    val context = LocalContext.current
    val state = remember { AssistantUpdateState() }
    val scope = rememberCoroutineScope()
    val notify: (String) -> Unit = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    LaunchedEffect(Unit) { state.check(false, notify) }
    state.release?.let { release ->
        AlertDialog(
            onDismissRequest = { state.release = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("发现新版本 ${release.version}", fontWeight = FontWeight.Bold)
                    Text(
                        "当前版本 ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.72f)
                    )
                }
            },
            text = {
                ReleaseMarkdown(release.notes)
            },
            confirmButton = {
                Button(onClick = { context.openProjectPage() }) { Text("下载") }
            },
            dismissButton = { TextButton(onClick = { state.release = null }) { Text("暂不更新") } }
        )
    }
    return state.checking to { scope.launch { state.check(true, notify) }; Unit }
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
        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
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
