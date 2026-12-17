package com.akari.ppx.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.akari.ppx.BuildConfig.APPLICATION_ID
import com.akari.ppx.data.FrameworkScopeState
import com.akari.ppx.data.HookStatusImpl
import com.akari.ppx.data.settingsCategories
import com.akari.ppx.ui.screen.AboutScreen
import com.akari.ppx.ui.screen.PreferenceScreen
import com.akari.ppx.ui.screen.SettingsHome
import com.akari.ppx.ui.screen.SettingsTopBar
import com.akari.ppx.ui.theme.BaseTheme

class MainActivity : ComponentActivity() {
    private val isActiveState = mutableStateOf(false)
    private val scopeListener = object : FrameworkScopeState.Listener {
        override fun onStateChanged(active: Boolean?) {
            runOnUiThread {
                isActiveState.value = active ?: isLegacyHookActive()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isActiveState.value = isModuleActive()
        setContent {
            BaseTheme {
                rememberBackupImporter()
                val dark = isSystemInDarkTheme()
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
                SettingsContent(isActiveState.value)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isActiveState.value = isModuleActive()
    }

    override fun onStart() {
        super.onStart()
        FrameworkScopeState.addListener(scopeListener)
    }

    override fun onStop() {
        FrameworkScopeState.removeListener(scopeListener)
        super.onStop()
    }

    companion object {
        fun isModuleActive(): Boolean {
            FrameworkScopeState.isTargetAppScoped()?.let { return it }
            return isLegacyHookActive()
        }

        private fun isLegacyHookActive(): Boolean = HookStatusImpl.sLegacyHookMode

        operator fun invoke(context: Context) = Intent().also {
            ComponentName(APPLICATION_ID, this::class.java.name.split("$")[0]).let(it::setComponent)
        }.let { context.startActivity(it) }
    }
}

@Composable
private fun SettingsContent(active: Boolean) {
    val updates = rememberAssistantUpdateCheck()
    var page by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val homeList = rememberLazyListState()
    val focus = LocalFocusManager.current
    val back = {
        focus.clearFocus()
        if (page != null) page = null else query = ""
    }
    BackHandler(page != null || query.isNotEmpty(), onBack = back)

    Surface(Modifier.fillMaxSize(), color = androidx.compose.material.MaterialTheme.colors.background) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 660.dp).fillMaxSize()) {
                val selected = settingsCategories.indexOfFirst { it.title == page }
                if (page == null) {
                    SettingsHome(active, query, { query = it }, homeList) {
                        focus.clearFocus()
                        page = it
                    }
                } else {
                    SettingsTopBar(requireNotNull(page), back)
                    if (selected >= 0) PreferenceScreen(selected, rememberLazyListState())
                    else AboutScreen(active, updates)
                }
            }
        }
    }
}
