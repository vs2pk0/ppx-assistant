package com.akari.ppx.ui.screen

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.datastore.preferences.core.stringPreferencesKey
import com.akari.ppx.data.*
import com.akari.ppx.data.model.CheckBoxItem
import com.akari.ppx.ui.widget.*
import com.akari.ppx.utils.fromJsonList
import com.akari.ppx.utils.get
import com.akari.ppx.utils.splitByOr
import com.akari.ppx.utils.toJson

@Composable
fun PreferenceItem(
    preference: Preference.PreferenceItem<*>,
) {
    val prefs by Prefs.dsData.collectAsState(initial = null)
    val context = LocalContext.current
    when (preference) {
        is Preference.PreferenceItem.TextPreference -> {
            TextPreferenceWidget(
                preference = preference,
                onClick = { preference.onClick(context) }
            )
        }
        is Preference.PreferenceItem.SwitchPreference -> {
            val enabled by Prefs.dataStore.get(preference.key, false).value.flow.collectAsState(initial = false)
            SwitchPreferenceWidget(
                preference = preference,
                value = enabled,
                onValueChange = { newValue ->
                    Prefs.set(preference.key, newValue)
                    preference.onClick(context, newValue)
                }
            )
            if (enabled && preference.key == "video_floating_window") {
                TextButton(onClick = { openOverlaySettings(context) }, modifier = Modifier.padding(start = 12.dp)) {
                    Text("设置皮皮虾悬浮窗权限")
                }
            }
        }
        is Preference.PreferenceItem.ListPreference -> {
            ListPreferenceWidget(
                preference = preference,
                value = prefs?.get(stringPreferencesKey(preference.key)) ?: run {
                    Prefs.get<String>(preference.key) ?: run {
                        Prefs.set(preference.key, preference.default)
                    }
                    preference.default
                },
                onValueChange = { newValue ->
                    Prefs.set(preference.key, newValue)
                }
            )
        }
        is Preference.PreferenceItem.EditPreference -> {
            EditPreferenceWidget(
                preference = preference,
                value = prefs?.get(stringPreferencesKey(preference.key)) ?: run {
                    Prefs.get<String>(preference.key) ?: run {
                        Prefs.set(preference.key, preference.default)
                    }
                    preference.default
                },
                default = preference.default,
                summary = { v, m -> if (m) "共${v.splitByOr().size}条数据" else "${if (v.isBlank()) "" else "当前："}$v" },
                onValueChange = { newValue ->
                    Prefs.set(preference.key, newValue)
                }
            )
        }
        is Preference.PreferenceItem.CheckboxListPreference -> {
            val raw = prefs?.get(stringPreferencesKey(preference.key)) ?: Prefs.get<String>(preference.key)
            val items = androidx.compose.runtime.remember(raw) {
                raw?.fromJsonList<CheckBoxItem>()?.toMutableStateList() ?: preference.items.toMutableStateList()
            }
            CheckBoxListPreferenceWidget(
                preference = preference,
                items = items,
                onDismiss = {
                    Prefs.set(preference.key, items.toJson())
                }
            )
        }
        is Preference.PreferenceItem.ChannelListPreference -> {
            val raw = prefs?.get(stringPreferencesKey(preference.key)) ?: Prefs.get<String>(preference.key)
            val channelItems = androidx.compose.runtime.remember(raw) {
                readChannelPreferences(raw).toMutableStateList()
            }
            ChannelListPreferenceWidget(
                preference = preference,
                items = channelItems,
                onDismiss = {
                    Prefs.set(preference.key, channelItems.toJson())
                }
            )
        }
    }
}

private fun openOverlaySettings(context: Context) {
    val app = "package:${Const.TARGET_APP_ID}".toUri()
    runCatching {
        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, app))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Toast.makeText(context, "请在列表中选择「皮皮虾」，允许显示悬浮窗", Toast.LENGTH_LONG).show()
        }
    }.recoverCatching {
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
    }.onFailure {
        Toast.makeText(context, "请在系统设置中允许皮皮虾显示悬浮窗", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun PreferenceScreen(
    index: Int?,
    state: LazyListState,
    query: String = "",
    header: LazyListScope.() -> Unit = {}
) {
    val categories = when {
        index != null -> listOf(settingsCategories[index])
        query.isNotBlank() -> settingsCategories
        else -> emptyList()
    }
    val prefs by Prefs.dsData.collectAsState(initial = null)
    val showSendGodFloor = prefs?.get(stringPreferencesKey(AutoSendGod.MODE)) == AutoSendGod.SPECIFIED
    val sections = categories.flatMap { category ->
        category.sections.map { section ->
            section.copy(
                title = if (query.isBlank()) section.title else "${category.title} · ${section.title}",
                items = section.items.filter { item ->
                    if (item.settingKey() == AutoSendGod.FLOOR && !showSendGodFloor) return@filter false
                    query.isBlank() || when (item) {
                        is SwitchItem -> "${item.title} ${item.summary.orEmpty()}".contains(query, true)
                        is TextItem -> "${item.title} ${item.summary.orEmpty()}".contains(query, true)
                        is EditItem -> item.title.contains(query, true)
                        is ListItem -> item.title.contains(query, true)
                        is ColorItem -> item.title.contains(query, true)
                        is CheckBoxListItem -> item.title.contains(query, true)
                        is ChannelListItem -> item.title.contains(query, true)
                        else -> false
                    }
                }
            )
        }
    }.filter { it.items.isNotEmpty() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = state,
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        header()
        if (query.isNotBlank() && sections.isEmpty()) {
            item { Text("没有找到相关功能", color = muted) }
        }
        sections.forEach { section ->
            item(key = "section:${section.title}") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(section.title, Modifier.padding(start = 2.dp), fontWeight = FontWeight.SemiBold)
                    SettingsPanel {
                        section.items.forEachIndexed { i, item ->
                            if (i != 0) Divider(Modifier.padding(horizontal = 16.dp), color = line)
                            androidx.compose.runtime.key(item.settingKey()) { SettingRow(item) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingRow(item: PrefItem) {
    when (item) {
        is ColorItem -> {
            val prefs by Prefs.dsData.collectAsState(initial = null)
            ColorPreferenceWidget(
                preference = item,
                value = prefs?.get(stringPreferencesKey(item.key)) ?: item.default,
                onValueChange = { Prefs.set(item.key, it) }
            )
        }
        is TextItem -> {
            PreferenceItem(
                Preference.PreferenceItem.TextPreference(
                    title = item.title,
                    summary = item.summary,
                    onClick = item.onClick
                )
            )
        }
        is SwitchItem -> {
            PreferenceItem(
                Preference.PreferenceItem.SwitchPreference(
                    key = item.key,
                    title = item.title,
                    summary = item.summary,
                    dependency = item.dependency,
                    onClick = item.onClick
                )
            )
        }
        is EditItem -> {
            PreferenceItem(
                Preference.PreferenceItem.EditPreference(
                    key = item.key,
                    title = item.title,
                    default = item.default,
                    multi = item.multi,
                    positiveInteger = item.positiveInteger,
                    dependency = item.dependency
                )
            )
        }
        is ListItem -> {
            PreferenceItem(
                Preference.PreferenceItem.ListPreference(
                    key = item.key,
                    title = item.title,
                    default = item.default,
                    entries = item.entries,
                    summary = item.summary,
                    dependency = item.dependency
                )
            )
        }
        is CheckBoxListItem -> {
            PreferenceItem(
                Preference.PreferenceItem.CheckboxListPreference(
                    key = item.key,
                    title = item.title,
                    summary = item.summary,
                    items = item.items,
                    dependency = item.dependency
                )
            )
        }
        is ChannelListItem -> {
            PreferenceItem(
                Preference.PreferenceItem.ChannelListPreference(
                    key = item.key,
                    title = item.title,
                    dialogTitle = item.dialogTitle,
                    summary = item.summary,
                    dependency = item.dependency
                )
            )
        }
        ItemDivider -> Divider()
    }
}
