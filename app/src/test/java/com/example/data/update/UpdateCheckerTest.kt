package com.example.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateCheckerTest {

    @Test
    fun parseLatestRelease_validJsonWithApkAsset_returnsReleaseInfo() {
        val json = """
            {
              "tag_name": "v1.2.3",
              "assets": [
                {
                  "name": "checksums.txt",
                  "browser_download_url": "https://example.com/checksums.txt"
                },
                {
                  "name": "pace-1.2.3.apk",
                  "browser_download_url": "https://github.com/owner/repo/releases/download/v1.2.3/pace-1.2.3.apk"
                }
              ]
            }
        """.trimIndent()

        val release = UpdateChecker.parseLatestRelease(json)
        assertNotNull(release)
        assertEquals("1.2.3", release?.versionName)
        assertEquals(
            "https://github.com/owner/repo/releases/download/v1.2.3/pace-1.2.3.apk",
            release?.apkDownloadUrl,
        )
    }

    @Test
    fun parseLatestRelease_missingApkOrHttpUrl_returnsNull() {
        val noApk = """{"tag_name": "v1.0.0", "assets": [{"name": "notes.txt", "browser_download_url": "https://example.com/notes.txt"}]}"""
        val insecureApk = """{"tag_name": "v1.0.0", "assets": [{"name": "app.apk", "browser_download_url": "http://example.com/app.apk"}]}"""
        val badTag = """{"tag_name": "nightly", "assets": [{"name": "app.apk", "browser_download_url": "https://example.com/app.apk"}]}"""

        assertNull(UpdateChecker.parseLatestRelease(noApk))
        assertNull(UpdateChecker.parseLatestRelease(insecureApk))
        assertNull(UpdateChecker.parseLatestRelease(badTag))
        assertNull(UpdateChecker.parseLatestRelease("not json"))
    }

    @Test
    fun isNewerVersion_comparesSemVerProperly() {
        assertTrue(UpdateChecker.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(UpdateChecker.isNewerVersion("v1.1.0", "1.0.9"))
        assertTrue(UpdateChecker.isNewerVersion("2.0.0", "1.99.99"))

        assertFalse(UpdateChecker.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(UpdateChecker.isNewerVersion("v1.0.0", "1.0.1"))
        assertFalse(UpdateChecker.isNewerVersion("0.9.9", "1.0.0"))
        assertFalse(UpdateChecker.isNewerVersion("invalid", "1.0.0"))
    }
}
