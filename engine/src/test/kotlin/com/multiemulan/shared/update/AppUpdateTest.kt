package com.multiemulan.shared.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {
    private val hash = "a".repeat(64)
    private val json = """
        [
          {"tag_name":"v0.14.0","name":"MulTiEmu-Lan 0.14.0","body":"Notas\nnuevas","draft":false,"prerelease":true,
           "html_url":"https://github.com/x/y/releases/tag/v0.14.0",
           "assets":[
             {"name":"MulTiEmu-Lan-0.14.0-android.apk","state":"uploaded","size":123,
              "browser_download_url":"https://github.com/x/y/releases/download/v0.14.0/MulTiEmu-Lan-0.14.0-android.apk",
              "digest":"sha256:$hash"},
             {"name":"MulTiEmu-Lan-0.14.0-pc.zip","state":"uploaded","size":456,
              "browser_download_url":"https://github.com/x/y/releases/download/v0.14.0/MulTiEmu-Lan-0.14.0-pc.zip"}
           ]},
          {"tag_name":"v0.15.0","draft":true,"assets":[]},
          {"tag_name":"v0.13.0","draft":false,"prerelease":false,"assets":[]},
          {"tag_name":"nightly","draft":false,"assets":[]}
        ]
    """.trimIndent()

    @Test
    fun comparesVersionsNumerically() {
        assertTrue(AppUpdate.isNewer("0.14.0", "0.13.0"))
        assertTrue(AppUpdate.isNewer("v0.10.0", "0.9.0"))
        assertTrue(AppUpdate.isNewer("1.0", "0.99.9"))
        assertFalse(AppUpdate.isNewer("0.13.0", "0.13.0"))
        assertFalse(AppUpdate.isNewer("0.12.9", "0.13.0"))
        assertFalse(AppUpdate.isNewer("nightly", "0.1.0"))
        assertFalse(AppUpdate.isNewer("0.2.0", "?"))
    }

    @Test
    fun skipsDraftsAndUnversionedTags() {
        assertEquals(listOf("v0.14.0", "v0.13.0"), AppUpdate.parseReleases(json).map { it.tag })
    }

    @Test
    fun picksNewestReleaseWithAFileForThisPlatform() {
        val releases = AppUpdate.parseReleases(json)
        assertEquals("0.14.0", AppUpdate.newest(releases, "0.13.0", AppUpdate.ANDROID_SUFFIX)?.version)
        assertEquals("0.14.0", AppUpdate.newest(releases, "0.13.0", AppUpdate.PC_SUFFIX)?.version)
        assertNull(AppUpdate.newest(releases, "0.14.0", AppUpdate.ANDROID_SUFFIX))
        assertNull(AppUpdate.newest(releases, "0.13.0", "-linux.tar"))
    }

    @Test
    fun readsAssetsAndDigest() {
        val release = AppUpdate.parseReleases(json).first()
        assertEquals("Notas\nnuevas", release.notes)
        assertEquals(hash, release.asset(AppUpdate.ANDROID_SUFFIX)?.sha256)
        assertNull(release.asset(AppUpdate.PC_SUFFIX)?.sha256)
        assertEquals(456L, release.asset(AppUpdate.PC_SUFFIX)?.size)
    }

    @Test
    fun jsonHandlesEscapesAndNesting() {
        assertEquals("a\nA\"b", MiniJson.parse("\"a\\n\\u0041\\\"b\""))
        val map = MiniJson.parse("""{"a":[1,2.5,true,null],"b":{"c":"d"}}""") as Map<*, *>
        assertEquals(listOf(1L, 2.5, true, null), map["a"])
        assertEquals("d", (map["b"] as Map<*, *>)["c"])
    }
}
