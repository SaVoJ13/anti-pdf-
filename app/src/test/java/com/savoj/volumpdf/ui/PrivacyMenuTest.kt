package com.savoj.volumpdf.ui

import com.savoj.volumpdf.BuildConfig
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Пункти меню конфіденційності й URL політики (одна константа в BuildConfig). */
class PrivacyMenuTest {

    private val resDir: File = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }

    @Test
    fun `settings tab has privacy policy and privacy settings rows`() {
        val xml = File(resDir, "layout/fragment_settings.xml").readText()
        assertTrue(xml.contains("@+id/rowPrivacyPolicy"))
        assertTrue(xml.contains("@+id/rowPrivacySettings"))
    }

    @Test
    fun `privacy policy url is an https link`() {
        assertTrue(BuildConfig.PRIVACY_POLICY_URL.startsWith("https://"))
    }

    @Test
    fun `manifest disables backup and adds no new permissions`() {
        val xml = File(resDir, "../AndroidManifest.xml").readText()
        assertTrue(xml.contains("android:allowBackup=\"false\""))
        val perms = Regex("<uses-permission[^>]*android:name=\"([^\"]+)\"").findAll(xml).map { it.groupValues[1] }.toList()
        assertTrue("лише INTERNET: $perms", perms == listOf("android.permission.INTERNET"))
    }
}
