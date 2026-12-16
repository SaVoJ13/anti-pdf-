package com.savoj.volumpdf.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** М1/М2/М3/М5: видимість кнопки «Редагувати», пунктів меню ⋮ та розмітка читача без нижньої панелі. */
class ReaderChromeLogicTest {

    private val resDir: File = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }
    private val android = "http://schemas.android.com/apk/res/android"

    private fun parse(path: String) =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder().parse(File(resDir, path))

    private fun ids(path: String): List<String> {
        val all = parse(path).getElementsByTagName("*")
        return (0 until all.length).map { (all.item(it) as Element).getAttributeNS(android, "id") }.filter { it.isNotEmpty() }
    }

    @Test
    fun `edit fab is shown only in plain reading`() {
        assertTrue(ReaderChromeLogic.showEditFab(placeMode = false, openFailed = false, searchActive = false))
        assertFalse(ReaderChromeLogic.showEditFab(placeMode = true, openFailed = false, searchActive = false))
        assertFalse(ReaderChromeLogic.showEditFab(placeMode = false, openFailed = true, searchActive = false))
        assertFalse(ReaderChromeLogic.showEditFab(placeMode = false, openFailed = false, searchActive = true))
    }

    @Test
    fun `reading menu has no search no add and no edit duplicates`() {
        val m = ReaderChromeLogic.menuState(placeMode = false, hasUnsaved = true, formFieldCount = 0, readOnlyDocument = false, openFailed = false)
        assertFalse("пошук лише лупа в пігулці", m.searchInOverflow)
        assertFalse("«+» перенесено в «Сторінки й файл»", m.add)
        assertFalse(m.placeSave)
        assertTrue("тема читання в меню ⋮", m.readingTheme)
        assertTrue(m.documentActions)
        assertFalse(m.forms)
        assertTrue("R1: «Зберегти копію» видно в читанні для будь-якого відкритого документа", m.saveCopy)
        assertTrue("R1: «Друкувати» у меню ⋮", m.print)
    }

    @Test
    fun `theme and pages are toolbar icons only while reading`() {
        assertTrue(ReaderChromeLogic.menuState(false, false, 0, false, false).quickIcons)
        assertFalse(ReaderChromeLogic.menuState(true, false, 0, false, false).quickIcons)
        assertFalse(ReaderChromeLogic.menuState(false, false, 0, false, true).quickIcons)
    }

    @Test
    fun `edit button shares the pill row only when both fit`() {
        assertTrue(ReaderChromeLogic.fabSharesRow(390, pillWidth = 200, fabWidth = 140, edge = 16, gap = 8))
        assertFalse(ReaderChromeLogic.fabSharesRow(360, pillWidth = 200, fabWidth = 140, edge = 16, gap = 8))
        assertFalse(ReaderChromeLogic.fabSharesRow(390, pillWidth = 0, fabWidth = 140, edge = 16, gap = 8))
    }

    @Test
    fun `forms stay reachable when the document has fields`() {
        assertTrue(ReaderChromeLogic.menuState(false, false, 3, false, false).forms)
        assertTrue(ReaderChromeLogic.menuState(true, false, 1, false, false).forms)
        assertFalse(ReaderChromeLogic.menuState(false, false, 0, false, false).forms)
    }

    @Test
    fun `place mode keeps save add and search in the top bar`() {
        // D6 (рішення Власника 2026-12-03): окремої ✓ «Готово» поруч із «Зберегти» немає — вихід стрілкою «←».
        val clean = ReaderChromeLogic.menuState(true, false, 0, false, false)
        assertTrue(clean.add)
        assertTrue("у режимі «Редагувати» пігулки немає, пошук у меню ⋮", clean.searchInOverflow)
        assertTrue("R1: «Зберегти» у режимі «Редагувати» видно завжди", clean.placeSave)
        assertFalse("R1: без змін «Зберегти» неактивне", clean.placeSaveEnabled)
        val dirty = ReaderChromeLogic.menuState(true, true, 0, false, false)
        assertTrue(dirty.placeSave)
        assertTrue("R1: зі змінами «Зберегти» активне", dirty.placeSaveEnabled)
        assertTrue("тема читання не зникає в режимі «Редагувати»", clean.readingTheme)
    }

    @Test
    fun `save copy is shown for every open document in reading and place mode`() {
        // R1: раніше saveCopy = readOnly && !placeMode; тепер постійний пункт ⋮ (рішення Власника 2026-11-24)
        for (place in listOf(false, true)) for (ro in listOf(false, true)) for (unsaved in listOf(false, true)) {
            assertTrue(ReaderChromeLogic.menuState(place, unsaved, 0, ro, false).saveCopy)
        }
    }

    @Test
    fun `print is shown for open documents in reading and place mode but not on open failure`() {
        for (place in listOf(false, true)) for (ro in listOf(false, true)) {
            assertTrue(ReaderChromeLogic.menuState(place, false, 0, ro, false).print)
        }
        assertFalse(ReaderChromeLogic.menuState(false, false, 0, false, true).print)
        assertFalse(ReaderChromeLogic.menuState(true, true, 0, false, true).print)
    }

    @Test
    fun `place save is never enabled outside place mode`() {
        assertFalse(ReaderChromeLogic.menuState(false, true, 0, false, false).placeSaveEnabled)
        assertFalse(ReaderChromeLogic.menuState(false, true, 0, false, false).placeSave)
    }

    @Test
    fun `save copy after save changes launches only when saved in place`() {
        assertTrue("збережено на місці: документ той самий", ReaderChromeLogic.shouldLaunchCopyAfterSave("content://a/1", "content://a/1"))
        assertFalse("збережено в нову копію: документ змінився", ReaderChromeLogic.shouldLaunchCopyAfterSave("content://a/1", "content://b/2"))
        assertFalse("документа немає", ReaderChromeLogic.shouldLaunchCopyAfterSave(null, null))
    }

    @Test
    fun `menu order puts print and save copy after share and before pages and file`() {
        val order = ids("menu/menu_reader.xml").map { it.removePrefix("@+id/") }
        fun at(n: String) = order.indexOf(n).also { assertTrue("$n є в меню", it >= 0) }
        val expected = listOf("action_toggle_favorite", "action_share", "action_print", "action_save_copy",
            "action_tools", "action_organize_pages", "action_details", "action_reading_theme")
        assertTrue("усі очікувані пункти є в меню", order.containsAll(expected))
        assertEquals(expected, expected.sortedBy { at(it) })
        listOf("action_search", "action_forms", "action_place_save", "action_add").forEach { at(it) }
        // D6: окремої ✓ «Готово» поруч із «Зберегти» немає
        assertFalse("action_place_done" in order)
    }

    @Test
    fun `open failure hides every document action`() {
        val m = ReaderChromeLogic.menuState(placeMode = false, hasUnsaved = true, formFieldCount = 5, readOnlyDocument = true, openFailed = true)
        assertEquals(ReaderChromeLogic.MenuState(false, false, false, false, false, false, false, false, false, false), m)
    }

    @Test
    fun `reader layout has no bottom bar and one edit fab with a description`() {
        val layoutIds = ids("layout/activity_reader.xml")
        assertFalse("нижньої панелі читача більше немає", layoutIds.contains("@+id/bottomActionBar"))
        assertEquals("одна плаваюча кнопка", 1, layoutIds.count { it == "@+id/fabReaderEdit" })
        assertFalse("меню нижньої панелі прибрано", File(resDir, "menu/menu_reader_bottom.xml").exists())
        val all = parse("layout/activity_reader.xml").getElementsByTagName("*")
        val fab = (0 until all.length).map { all.item(it) as Element }.first { it.getAttributeNS(android, "id") == "@+id/fabReaderEdit" }
        assertEquals("@string/reader_edit_fab_desc", fab.getAttributeNS(android, "contentDescription"))
        assertEquals("@string/action_place", fab.getAttributeNS(android, "tooltipText"))
    }

    @Test
    fun `top menu has theme once and neither bottom duplicates nor edit item`() {
        val menuIds = ids("menu/menu_reader.xml")
        assertEquals(1, menuIds.count { it == "@+id/action_reading_theme" })
        assertEquals(0, menuIds.count { it == "@+id/action_reading_theme_overflow" })
        assertEquals("«Редагувати» — плаваюча кнопка", 0, menuIds.count { it == "@+id/action_place" })
        assertEquals(1, menuIds.count { it == "@+id/action_search" })
        assertEquals(1, menuIds.count { it == "@+id/action_tools" })
        assertEquals(1, menuIds.count { it == "@+id/action_forms" })
        val all = parse("menu/menu_reader.xml").getElementsByTagName("item")
        val byId = (0 until all.length).map { all.item(it) as Element }.associateBy { it.getAttributeNS(android, "id") }
        val theme = byId.getValue("@+id/action_reading_theme")
        assertEquals("за замовчуванням у ⋮; іконку в читанні вмикає quickIcons", "never", theme.getAttributeNS("http://schemas.android.com/apk/res-auto", "showAsAction"))
        assertNotNull(byId["@+id/action_add"])
        assertNull(byId["@+id/action_place"])
        assertEquals("false", byId.getValue("@+id/action_add").getAttributeNS(android, "visible"))
    }

    @Test
    fun `sheet still offers add page image file and scan`() {
        val text = File(listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory },
            "com/savoj/volumpdf/ui/reader/ReaderToolsBottomSheetDialogFragment.kt").readText()
        listOf("ADD_PAGE", "ADD_IMAGE", "INSERT_FILE", "SCAN", "ORGANIZE_PAGES").forEach {
            assertTrue("шторка має $it", text.contains("action = ReaderToolAction.$it"))
        }
    }

    @Test
    fun `closing search from any source brings the fab and pill back`() {
        // відкрито пошук: ховаються; закрито (кнопка «Закрити» панелі, Back, хрестик): повертаються
        var applied = false
        fun step(current: Boolean): Boolean {
            val refresh = ReaderChromeLogic.needsChromeRefresh(applied, current)
            if (refresh) applied = current
            return refresh
        }
        assertFalse("нічого не змінилось", step(false))
        assertTrue("пошук відкрито", step(true))
        assertFalse(ReaderChromeLogic.showEditFab(placeMode = false, openFailed = false, searchActive = applied))
        assertFalse("стан стабільний", step(true))
        assertTrue("пошук закрито власною кнопкою панелі", step(false))
        assertTrue(ReaderChromeLogic.showEditFab(placeMode = false, openFailed = false, searchActive = applied))
    }

    @Test
    fun `search state never revives the fab in place mode or after open failure`() {
        assertFalse(ReaderChromeLogic.showEditFab(placeMode = true, openFailed = false, searchActive = false))
        assertFalse(ReaderChromeLogic.showEditFab(placeMode = false, openFailed = true, searchActive = false))
    }

    private fun str(dir: String, name: String): String {
        val all = parse("$dir/strings.xml").getElementsByTagName("string")
        return (0 until all.length).map { all.item(it) as Element }.first { it.getAttribute("name") == name }.textContent
    }

    @Test
    fun `owner wording - plus is Insert and unsaved question offers Save or Do not save in 5 languages`() {
        // Рішення Власника 2026-12-03 (D6): «+» = «Вставити»; питання про незбережене — «Зберегти / Не зберігати»
        val insert = mapOf("values" to "Insert", "values-uk" to "Вставити", "values-de" to "Einfügen",
            "values-ru" to "Вставить", "values-es" to "Insertar")
        val noSave = mapOf("values" to "Don\\'t save", "values-uk" to "Не зберігати", "values-de" to "Nicht speichern",
            "values-ru" to "Не сохранять", "values-es" to "No guardar")
        insert.forEach { (d, v) -> assertEquals(d, v, str(d, "action_add")) }
        noSave.forEach { (d, v) -> assertEquals(d, v, str(d, "place_discard")) }
        assertEquals("Зберегти", str("values-uk", "action_save"))
        // QA Н-6: кнопка постійної панелі незбереженого стирає все одразу — лишає «Відкинути», не «Не зберігати»
        assertEquals("Відкинути", str("values-uk", "unsaved_bar_discard"))
        assertTrue(File(resDir, "layout/activity_reader.xml").readText()
            .substringAfter("@+id/btnUnsavedDiscard").substringBefore("/>").contains("@string/unsaved_bar_discard"))
    }

    @Test
    fun `back arrow in edit mode asks only when there are unsaved objects`() {
        assertEquals(ReaderChromeLogic.LeaveEdit.NOT_EDITING, ReaderChromeLogic.leaveEdit(placeMode = false, pendingItems = 3))
        assertEquals(ReaderChromeLogic.LeaveEdit.EXIT, ReaderChromeLogic.leaveEdit(placeMode = true, pendingItems = 0))
        assertEquals(ReaderChromeLogic.LeaveEdit.ASK, ReaderChromeLogic.leaveEdit(placeMode = true, pendingItems = 1))
    }

    @Test
    fun `leaving edit mode runs exit, question or action in the right order`() {
        // QA Н-9: поведінка, а не текст коду — які дії й у якому порядку виконує вихід
        fun run(placeMode: Boolean, items: Int): List<String> {
            val calls = mutableListOf<String>()
            ReaderChromeLogic.runLeaveEdit(placeMode, items,
                exitEdit = { calls += "exit" }, ask = { calls += "ask" }, then = { calls += "then" })
            return calls
        }
        assertEquals(listOf("then"), run(placeMode = false, items = 2))
        assertEquals(listOf("exit", "then"), run(placeMode = true, items = 0))
        assertEquals("з незбереженим лише питання; дію виконає діалог", listOf("ask"), run(placeMode = true, items = 1))
    }

    @Test
    fun `unsaved question has Save, Do not save and Cancel and the back arrow uses it in edit mode`() {
        val src = File(listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory },
            "com/savoj/volumpdf/ui/reader/ReaderActivity.kt").readText()
        val dialog = src.substringAfter("private fun showUnsavedDialog").substringBefore(".showTracked()")
        assertTrue(dialog.contains("setPositiveButton(R.string.action_save)"))
        assertTrue(dialog.contains("setNegativeButton(R.string.place_discard)"))
        assertTrue("скасування лишає в редагуванні", dialog.contains("setNeutralButton(R.string.action_cancel, null)"))
        val home = src.substringAfter("android.R.id.home ->").substringBefore("true")
        assertTrue(home.contains("if (viewModel.placeModeActive) leavePlaceThen"))
        // «←» і «Назад» ідуть через runLeaveEdit (його поведінку перевіряє тест вище)
        val leave = src.substringAfter("private fun leavePlaceThen").substringBefore("private fun exitReaderThen")
        assertTrue(leave.contains("ReaderChromeLogic.runLeaveEdit("))
        assertTrue(leave.contains("ask = { showUnsavedDialog(action) }"))
    }

    @Test
    fun `bar buttons use the whole slot as touch target without enlarging icons`() {
        // кнопки панелі без полів і відступів: уся ширина й висота 56 dp — ціль дотику, іконка не збільшується
        val theme = File(resDir, "values/themes.xml").readText()
        val style = theme.substringAfter("name=\"Widget.VolumPdf.BarSlot\"").substringBefore("</style>")
        assertTrue(style.contains("\"android:layout_height\">56dp"))
        assertTrue(style.contains("\"android:scaleType\">center"))
        assertFalse(style.contains("margin") || style.contains("padding"))
        val bar = File(resDir, "layout/activity_reader.xml").readText()
            .substringAfter("android:id=\"@+id/placeToolBar\"").substringBefore("</LinearLayout>")
        assertFalse("між кнопками немає полів", bar.contains("layout_margin") || bar.contains("android:padding"))
    }

    @Test
    fun `insert menu has short noun labels in 5 languages and keeps shared tool strings`() {
        // Рішення Власника 2026-12-03: меню «+» («Вставити») — коротко, без дієслова «Додати»
        val expected = mapOf(
            "values" to listOf("Image", "Blank page", "Pages from file", "Scan with camera"),
            "values-uk" to listOf("Зображення", "Порожня сторінка", "Сторінки з файлу", "Скан із камери"),
            "values-de" to listOf("Bild", "Leere Seite", "Seiten aus Datei", "Scan mit Kamera"),
            "values-ru" to listOf("Изображение", "Пустая страница", "Страницы из файла", "Скан с камеры"),
            "values-es" to listOf("Imagen", "Página en blanco", "Páginas de un archivo", "Escaneo con la cámara"))
        val keys = listOf("insert_menu_image", "insert_menu_blank_page", "insert_menu_pages_from_file", "insert_menu_scan")
        expected.forEach { (d, v) -> keys.zip(v).forEach { (k, value) -> assertEquals("$d/$k", value, str(d, k)) } }
        val src = File(listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory },
            "com/savoj/volumpdf/ui/reader/ReaderActivity.kt").readText()
        val menu = src.substringAfter("private fun showAddMenu()").substringBefore("popup.setOnMenuItemClickListener")
        keys.forEach { assertTrue(it, menu.contains("R.string.$it")) }
        // спільні рядки шторки інструментів і екрана сканування не змінені
        assertEquals("Додати зображення", str("values-uk", "action_add_image"))
        assertEquals("Додати файл", str("values-uk", "tool_insert_file"))
        assertEquals("Сканувати документ", str("values-uk", "tool_scan_title"))
    }

    @Test
    fun `edit mode shows original page colours and reading restores the chosen theme`() {
        ReadingTheme.entries.forEach {
            assertEquals(ReadingTheme.DAY, ReadingThemeLogic.effectiveTheme(it, placeMode = true))
            assertEquals(it, ReadingThemeLogic.effectiveTheme(it, placeMode = false))
        }
    }

    @Test
    fun `style badge mirrors what the parameter card changes`() {
        val size: (PlaceTool) -> Float = { 14f }
        val red = 0xFFFF0000.toInt()
        listOf(BarTool.TEXT, BarTool.CHECK, BarTool.CROSS, BarTool.PEN, BarTool.HIGHLIGHTER).forEach {
            assertEquals(StyleBadge(red, 14f), EditToolbarLogic.styleBadge(it, null, red, size))
        }
        listOf(BarTool.SIGNATURE, BarTool.SELECT, BarTool.ERASER).forEach {
            assertNull(EditToolbarLogic.styleBadge(it, null, red, size))
        }
    }
}
