package com.akari.ppx.utils

import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

class AssistantUpdatesTest {
    @Test fun comparesNumericVersions() {
        assertTrue(AssistantUpdates.isNewer("v0.0.10", "0.0.9"))
        assertTrue(AssistantUpdates.isNewer("v0.1.0", "0.0.4"))
        assertFalse(AssistantUpdates.isNewer("v0.0.4", "0.0.4"))
        assertFalse(AssistantUpdates.isNewer("v0.0.3", "0.0.4"))
        assertFalse(AssistantUpdates.isNewer("v0.0.4.0", "0.0.4"))
    }

    @Test fun ignoresNonReleaseVersionTags() {
        assertFalse(AssistantUpdates.isNewer("v0.1.0-beta", "0.0.4"))
        assertFalse(AssistantUpdates.isNewer("latest", "0.0.4"))
        assertFalse(AssistantUpdates.isNewer("", "0.0.4"))
    }

    @Test fun usesGitHubTagAndMarkdownEvenWhenTitleDiffers() {
        val json = JsonParser.parseString(
            """{"tag_name":"v0.0.23","name":"皮友助手 新版","body":"## 新增小窗","draft":false,"prerelease":false}"""
        ).asJsonObject
        assertEquals(AssistantRelease("0.0.23", "## 新增小窗"), AssistantUpdates.parseRelease(json))
        json.addProperty("draft", true)
        assertNull(AssistantUpdates.parseRelease(json))
        json.addProperty("draft", false)
        json.addProperty("prerelease", true)
        assertNull(AssistantUpdates.parseRelease(json))
    }

    @Test fun acceptsMissingNotesButRejectsAnInvalidTagWithNumericTitle() {
        val json = JsonParser.parseString("""{"tag_name":"v0.0.23","name":"0.0.24","body":null}""").asJsonObject
        assertEquals(AssistantRelease("0.0.23", "此版本暂无更新说明。"), AssistantUpdates.parseRelease(json))
        json.addProperty("tag_name", "v0.0.23-beta")
        assertNull(AssistantUpdates.parseRelease(json))
    }

    @Test fun readsModuleRepoTagFormats() {
        assertEquals("0.0.7", AssistantUpdates.releaseVersion("20261010-0.0.7", null))
        assertEquals("0.0.7", AssistantUpdates.releaseVersion("v0.0.7", null))
        assertEquals("0.0.7", AssistantUpdates.releaseVersion("0.0.7", ""))
    }

    @Test fun rejectsNonVersionTags() {
        assertNull(AssistantUpdates.releaseVersion("latest", null))
        assertNull(AssistantUpdates.releaseVersion("20261010-beta", null))
        assertNull(AssistantUpdates.releaseVersion("", null))
    }
}
