package com.savoj.volumpdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Правило AdMob ID (рішення Власника 2026-12-04, варіант А): бойові ID лише з -Pproduction=true і лише в release;
 * без прапорця всі збірки тестові, admob.properties не читається; прапорець + QA-копія => збірка падає.
 * Повна матриця перевіряється юніт-тестами логіки: buildSrc/src/test/.../AdmobIdPolicyTest.java
 * (./gradlew -p buildSrc test). Цей тест читає вихідний код (сканер) і стежить, щоб Gradle-скрипти
 * брали ID лише через AdmobIdPolicy, а в репозиторії не було бойових ID. Фактичні маніфест і BuildConfig
 * перевіряють задачі :app:verifyAdmob<Variant>Manifest і :core-ads:verifyAdmob<Variant>AdUnits.
 * (Попередній контракт «немає файла => тестові, файл є => бойові навіть без прапорця» замінено, DECISIONS.md 2026-12-04.)
 */
class AdmobReleaseFallbackPolicyTest {

    private val testPublisher = "ca-app-pub-3940256099942544"

    private val repoRoot: File = listOf(File(".."), File(".")).first { File(it, "settings.gradle.kts").isFile }

    private fun text(path: String): String {
        val f = File(repoRoot, path)
        assertTrue("нема ${f.path}", f.isFile)
        return f.readText(Charsets.UTF_8)
    }

    private val policyPath = "buildSrc/src/main/java/com/savoj/volumpdf/buildlogic/AdmobIdPolicy.java"

    @Test
    fun `without production flag every variant uses test ids and the file is not read`() {
        val policy = text(policyPath)
        val select = policy.substringAfter("public static AdmobIds select(").substringBefore("public static void requireNotQaCopy(")
        assertTrue(select.contains("if (!productionFlag || !release) {"))
        assertTrue("без прапорця має повертатися TEST до читання файла",
            select.indexOf("return TEST;") in 0 until select.indexOf("readProduction("))
        // Скрипти беруть ID лише через AdmobIdPolicy і самі admob.properties не розбирають.
        listOf("build.gradle.kts", "app/build.gradle.kts", "core-ads/build.gradle.kts").forEach { path ->
            val gradle = text(path)
            assertFalse("$path не має читати ключів admob.* напряму", gradle.contains("getProperty(\"admob."))
            assertFalse("$path не має старої карти rootProject.extra[\"admob\"]", gradle.contains("extra[\"admob\"]"))
        }
        assertTrue(text("app/build.gradle.kts").contains("AdmobIdPolicy.select(admobProduction"))
        assertTrue(text("core-ads/build.gradle.kts").contains("AdmobIdPolicy.select(admobProduction"))
    }

    @Test
    fun `production flag fails without file and with a qa copy`() {
        val policy = text(policyPath)
        assertTrue(policy.contains("-Pproduction=true, але немає admob.properties"))
        assertTrue(policy.contains("-Pproduction=true, але в admob.properties тестові ID Google."))
        assertTrue(policy.contains("Бойова реклама в QA-копії заборонена"))
        val app = text("app/build.gradle.kts")
        assertTrue("finalizeDsl має забороняти прапорець із applicationIdSuffix",
            app.contains("finalizeDsl") && app.contains("AdmobIdPolicy.requireNotQaCopy("))
    }

    @Test
    fun `admob properties is ignored by git and only the example is tracked`() {
        val ignored = text(".gitignore").lines().map { it.trim() }
        assertTrue("admob.properties має бути в .gitignore", ignored.contains("admob.properties"))
        assertFalse("admob.properties не має лежати в репозиторії", File(repoRoot, "admob.properties").isFile && !ignored.contains("admob.properties"))
        val example = text("admob.properties.example")
        assertTrue(example.lines().filter { it.startsWith("admob.") }.all { it.substringAfter('=').isBlank() })
    }

    @Test
    fun `source code has no non-test ad mob ids`() {
        val idRe = Regex("""ca-app-pub-(\d{16})[~/]\d{10}""")
        val dirs = listOf("app/src", "core-ads/src", "core-pdf/src", "buildSrc/src/main")
        val offenders = ArrayList<String>()
        dirs.forEach { d ->
            File(repoRoot, d).walkTopDown()
                .filter { it.isFile && it.extension in setOf("kt", "java", "xml", "kts", "properties", "json") }
                .forEach { f ->
                    idRe.findAll(f.readText(Charsets.UTF_8)).forEach { m ->
                        if (m.groupValues[1] != testPublisher.removePrefix("ca-app-pub-")) offenders += "${f.path}: ${m.value}"
                    }
                }
        }
        assertEquals("бойові ID у коді: $offenders", emptyList<String>(), offenders)
        val gradle = text("build.gradle.kts") + text("app/build.gradle.kts") + text("core-ads/build.gradle.kts") +
            text("buildSrc/build.gradle.kts")
        idRe.findAll(gradle).forEach { assertEquals(testPublisher.removePrefix("ca-app-pub-"), it.groupValues[1]) }
    }
}
