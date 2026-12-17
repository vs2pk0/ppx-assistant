package com.akari.ppx.utils

import com.akari.ppx.data.Const.GITHUB_REPO
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.HttpURLConnection
import java.net.URL

data class AssistantRelease(val version: String, val notes: String)

object AssistantUpdates {
    private const val API = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"
    private val numericVersion = Regex("[0-9]+([.][0-9]+)*")

    private fun plainVersion(value: String) = value.trim().removePrefix("v").takeIf(numericVersion::matches)

    fun isNewer(candidate: String, current: String): Boolean {
        fun parts(value: String) = plainVersion(value)?.split('.')?.map { it.toBigInteger() }
        val next = parts(candidate) ?: return false
        val installed = parts(current) ?: return false
        for (index in 0 until maxOf(next.size, installed.size)) {
            val comparison = (next.getOrNull(index) ?: java.math.BigInteger.ZERO)
                .compareTo(installed.getOrNull(index) ?: java.math.BigInteger.ZERO)
            if (comparison != 0) return comparison > 0
        }
        return false
    }

    /** 优先使用 GitHub 的版本标签，兼容旧仓库的日期前缀。 */
    fun releaseVersion(tag: String, name: String?): String? {
        if (tag.isBlank()) return plainVersion(name.orEmpty())
        return plainVersion(tag.trim().replaceFirst(Regex("^[0-9]{8}-"), ""))
    }

    internal fun parseRelease(json: JsonObject): AssistantRelease? {
        if (json.get("draft")?.asBoolean == true || json.get("prerelease")?.asBoolean == true) return null
        fun text(key: String) = json.get(key)?.takeUnless { it.isJsonNull }?.asString.orEmpty()
        val version = releaseVersion(text("tag_name"), text("name")) ?: return null
        return AssistantRelease(version, text("body").ifBlank { "此版本暂无更新说明。" })
    }

    fun latest(): AssistantRelease? {
        val connection = URL(API).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "Piyou-Assistant")
            kotlin.check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
            return connection.inputStream.bufferedReader().use { parseRelease(JsonParser.parseReader(it).asJsonObject) }
        } finally {
            connection.disconnect()
        }
    }
}
