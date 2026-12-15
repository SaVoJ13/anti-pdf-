package com.savoj.volumpdf.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** R-2: три вкладки, NavigationRail ≥ 600 dp, вкладка «Налаштування» (перенесені дії меню «⋮»). */
class SettingsTabTest {
    private val resDir: File = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }
    private fun text(path: String) = File(resDir, path).readText()

    @Test
    fun `navigation menu has library tools and settings`() {
        val m = text("menu/menu_main_bottom.xml")
        listOf("nav_library", "nav_tools", "nav_settings").forEach { assertTrue(it, m.contains("@+id/$it")) }
    }

    @Test
    fun `wide layout uses navigation rail with the same ids`() {
        val rail = text("layout-w600dp/activity_main.xml")
        assertTrue(rail.contains("NavigationRailView"))
        listOf("bottomNavigation", "viewPager", "bannerContainer", "bannerHost", "toolbar", "mainContent")
            .forEach { assertTrue("нема $it в rail-розмітці", rail.contains("@+id/$it")) }
        assertTrue(text("layout/activity_main.xml").contains("BottomNavigationView"))
    }

    @Test
    fun `settings screen has all moved actions`() {
        val s = text("layout/fragment_settings.xml")
        listOf("themeSegments", "themeSystem", "themeLight", "themeDark", "rowClearHistory", "rowPrivacyPolicy",
            "rowPrivacySettings", "rowOnboarding", "rowLicenses", "rowVersion").forEach { assertTrue(it, s.contains("@+id/$it")) }
        assertFalse("у Налаштуваннях не має бути банера", s.contains("bannerContainer"))
    }

    @Test
    fun `moved actions are gone from the overflow menu but search and filter stay`() {
        val m = text("menu/menu_main.xml")
        listOf("action_clear_history", "action_theme", "action_licenses", "action_privacy_policy", "action_privacy_settings")
            .forEach { assertFalse(it, m.contains("@+id/$it")) }
        assertTrue(m.contains("@+id/action_search"))
        assertTrue(m.contains("@+id/action_filter_sort"))
    }

    @Test
    fun `version row shows real version name without up-to-date claim`() {
        val src = File(resDir, "../java/com/savoj/volumpdf/ui/main/SettingsFragment.kt").readText()
        assertTrue(src.contains("BuildConfig.VERSION_NAME"))
        listOf("values", "values-uk", "values-de", "values-ru", "values-es").forEach {
            assertFalse(text("$it/strings.xml").contains("Up to date", ignoreCase = true))
        }
    }

    @Test
    fun `main activity still recreates itself when crossing the wide layout threshold`() {
        val src = File(resDir, "../java/com/savoj/volumpdf/ui/main/MainActivity.kt").readText()
        assertTrue(src.contains("override fun onConfigurationChanged"))
        assertTrue(src.contains("WIDE_LAYOUT_DP) != wideLayout"))
        assertTrue(src.contains("recreate()"))
    }
}
