package com.savoj.volumpdf.ui.reader

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.savoj.volumpdf.VolumPdfApp
import com.savoj.volumpdf.core.pdf.model.FormField
import com.savoj.volumpdf.core.pdf.model.FormFieldUpdate
import com.savoj.volumpdf.data.db.RecentDocument
import com.savoj.volumpdf.data.db.copy
import com.savoj.volumpdf.data.repository.DocumentRepository
import com.savoj.volumpdf.util.ImageRotationHelper
import com.savoj.volumpdf.util.RecentsOpenTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReaderViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository: DocumentRepository = (application as VolumPdfApp).repository

    private val _document = MutableStateFlow<RecentDocument?>(null)
    val document: StateFlow<RecentDocument?> = _document.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    @Volatile
    private var pendingPageCount: Int = 0

    @Volatile
    private var pendingPageProgress: Int? = null

    /** Документа не було в «Останніх» до цього відкриття (потрібно, щоб не стирати давній запис через разовий збій). */
    @Volatile
    private var openedAsNew = false
    private var recordJob: Job? = null

    /**
     * Перше відкриття завершилось помилкою «файл пошкоджено/порожній»: прибираємо щойно створений запис з «Останніх»,
     * щоб не лишався мертвий рядок. Давній запис (документ вже відкривався раніше) не чіпаємо.
     */
    fun dropFailedFirstOpen(uri: Uri, cause: Throwable) {
        val uriString = uri.toString()
        viewModelScope.launch {
            recordJob?.join() // прапорець виставляє recordJob: читаємо його лише після завершення запису
            RecentsOpenTracker.dropIfFirstOpenFailed(repository, uriString, openedAsNew, cause)
        }
    }

    /** Чи було це відкриття першим (документа не було в «Останніх»): потрібно для «Спробувати ще». Читати після помилки відкриття. */
    fun wasOpenedAsNew(): Boolean = openedAsNew

    /**
     * [openedAsNewHint]: відповідь, визначена ДО запису в «Останні» (екран, що відкриває читач, уже міг записати документ);
     * `null` означає, що документ ще не записаний, і відповідь визначається тут перед записом.
     */
    fun initDocument(uri: Uri, titleHint: String?, openedAsNewHint: Boolean? = null) {
        val uriString = uri.toString()
        val prevUri = savedStateHandle.get<String>(KEY_URI)
        if (prevUri != uriString) {
            viewerOpened = false
            progressSuppressed = true
            pendingPageCount = 0
            pendingPageProgress = null
        }
        savedStateHandle[KEY_URI] = uriString
        loadPending(uriString)

        recordJob = viewModelScope.launch {
            val record = RecentsOpenTracker.record(
                repository,
                getApplication(),
                uri,
                pageCountOverride = pendingPageCount,
                knownNew = openedAsNewHint
            )
            openedAsNew = record.openedAsNew
            var doc = record.document
            val countOverride = pendingPageCount
            if (countOverride > 0 && doc.pageCount != countOverride) {
                doc = doc.copy(pageCount = countOverride)
                repository.saveDocument(doc)
            }
            val progressOverride = pendingPageProgress
            if (progressOverride != null &&
                ReadingProgressLogic.shouldRecordPage(progressOverride, doc.lastPageRead, doc.pageCount)
            ) {
                doc = doc.copy(
                    lastPageRead = progressOverride,
                    lastOpenedTimestamp = System.currentTimeMillis()
                )
                repository.updateReadingProgress(doc.uri, progressOverride)
            }
            pendingPageCount = 0
            pendingPageProgress = null
            _document.value = doc
            _isFavorite.value = doc.isFavorite
        }
    }

    fun toggleFavorite() {
        val currentDoc = _document.value ?: return
        viewModelScope.launch {
            val newFav = repository.toggleFavorite(currentDoc.uri)
            _isFavorite.value = newFav
            _document.value = (_document.value ?: currentDoc).copy(isFavorite = newFav)
        }
    }

    /**
     * Поки переглядач відкриває документ (і відновлює збережену сторінку) або перезавантажується після збереження,
     * він на мить показує сторінку 0; такий стан не можна записувати як «остання прочитана сторінка».
     */
    @Volatile
    var progressSuppressed: Boolean = true

    private val progressLock = Any()
    private var pendingProgressToSave: Pair<String, Int>? = null
    private var progressWriteJob: kotlinx.coroutines.Job? = null

    fun updatePageProgress(page: Int) {
        if (progressSuppressed || !viewerOpened) return
        val currentDoc = _document.value
        if (currentDoc == null) {
            if (page >= 0) pendingPageProgress = page
            return
        }
        if (!ReadingProgressLogic.shouldRecordPage(page, currentDoc.lastPageRead, currentDoc.pageCount)) return
        val updated = currentDoc.copy(
            lastPageRead = page,
            lastOpenedTimestamp = System.currentTimeMillis()
        )
        _document.value = updated
        enqueueProgressSave(updated.uri, page)
    }

    private fun enqueueProgressSave(uri: String, page: Int) {
        synchronized(progressLock) {
            pendingProgressToSave = uri to page
            if (progressWriteJob?.isActive == true) return
            progressWriteJob = viewModelScope.launch {
                withContext(NonCancellable) {
                    while (true) {
                        val next = synchronized(progressLock) {
                            pendingProgressToSave.also { pendingProgressToSave = null }
                        } ?: break
                        repository.updateReadingProgress(next.first, next.second)
                    }
                }
            }
        }
    }

    fun updatePageCount(totalCount: Int) {
        if (totalCount <= 0) return
        val currentDoc = _document.value
        if (currentDoc == null) {
            pendingPageCount = totalCount
            return
        }
        if (currentDoc.pageCount != totalCount) {
            val updated = currentDoc.copy(pageCount = totalCount)
            _document.value = updated
            viewModelScope.launch {
                repository.saveDocument(updated)
            }
        }
    }

    /**
     * Пароль документа (етап 3e): ЛИШЕ в пам'яті цього ViewModel. Ніколи не потрапляє в SavedStateHandle, PendingStore,
     * логи, файли чи Bundle; очищається, коли ViewModel знищується (документ закрито); після завершення процесу
     * запитується знову.
     */
    @Volatile
    var documentPassword: String? = null

    /** Переглядач уже відкрив документ (потрібно моделі доступу: null без пароля після відкриття = файл вимагає пароль). */
    @Volatile
    var viewerOpened: Boolean = false

    override fun onCleared() {
        documentPassword = null
        super.onCleared()
    }

    // --- режим «Поставити»: незбережені об'єкти й вибір інструмента ---------------------------------
    // Об'єкти переживають поворот і завершення процесу (SavedStateHandle). Виділення та історія
    // скасування живуть лише в пам'яті й скидаються після успішного збереження.

    // Штрихи й підписи завеликі для Bundle (TransactionTooLarge), тому ВЕСЬ стан незбережених об'єктів лежить у
    // файлі приватного сховища (PendingStore); у SavedStateHandle лишається лише ключ документа й дрібні налаштування.
    private val store = PendingStore(java.io.File(application.filesDir, "pending"))
    private var documentKey: String? = null

    private val _editor = MutableStateFlow(PlaceEditor.initial(emptyList()))
    val editor: StateFlow<PlaceEditorState> = _editor.asStateFlow()

    /**
     * Незбережені значення полів форми (ім'я → String/Boolean): лише відмінні від файла; частина того самого
     * незбереженого стану, що й об'єкти (переживає поворот і am kill), але НЕ входить в історію undo.
     */
    private val _formEdits = MutableStateFlow<Map<String, Any>>(emptyMap())
    val formEdits: StateFlow<Map<String, Any>> = _formEdits.asStateFlow()

    /** Поля форми з файла (extractFormFields); порожній список — немає форми або ще не прочитано. */
    private val _formFields = MutableStateFlow<List<FormField>>(emptyList())
    val formFields: StateFlow<List<FormField>> = _formFields.asStateFlow()

    /** Є що зберігати: об'єкти АБО форми. */
    val hasUnsaved: StateFlow<Boolean> = combine(_editor, _formEdits) { e, f ->
        FormEditing.hasUnsaved(e.items.size, f)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Нові поля з файла; записи, що збіглися з файлом, прибираються. */
    fun setFormFields(fields: List<FormField>) {
        _formFields.value = fields
        if (fields.isNotEmpty()) {
            val pruned = FormEditing.prune(fields, _formEdits.value)
            if (pruned != _formEdits.value) { _formEdits.value = pruned; persistNow() }
        }
    }

    /** Шторка «Застосувати»: [entered] — усі значення зі шторки; у незбережене потрапляє лише відмінне від файла. */
    fun applyFormEntered(entered: Map<String, Any>) {
        val next = FormEditing.applyEntered(_formFields.value, _formEdits.value, entered)
        if (next == _formEdits.value) return
        _formEdits.value = next
        persistNow()
    }

    fun resetFormEdits() {
        if (_formEdits.value.isEmpty()) return
        _formEdits.value = emptyMap()
        persistNow()
    }

    /** Усе незбережене: об'єкти, виділення, історія й форми (після збереження чи «Відкинути»). */
    fun clearAllPending() {
        _formEdits.value = emptyMap()
        clearPending()
        persistNow()
    }

    /** true, коли незбережене з файлу прочитано (або його немає). */
    private val _pendingLoaded = MutableStateFlow(false)
    val pendingLoaded: StateFlow<Boolean> = _pendingLoaded.asStateFlow()

    private fun loadPending(key: String) {
        if (documentKey == key) return
        documentKey = key
        _pendingLoaded.value = false
        viewModelScope.launch {
          PendingLoadGuard.run(
            onFailure = { android.util.Log.w(TAG, "Pending restore failed: ${it.javaClass.simpleName}") },
            markLoaded = { _pendingLoaded.value = true }
          ) {
            var restoredForms: List<FormFieldUpdate> = emptyList()
            val items = withContext(Dispatchers.IO) {
                val state = try {
                    store.loadState(key) { version, shortKey ->
                        android.util.Log.w(TAG, PendingStore.rejectMessage(version, shortKey))
                    }
                } catch (_: Exception) { null }
                val loaded = state?.items ?: emptyList()
                restoredForms = state?.forms ?: emptyList()
                for (p in loaded) {
                    if (p.tool != PlaceTool.SIGNATURE && p.tool != PlaceTool.IMAGE) continue
                    val f = store.imageFile(key, p.id)
                    val bmp = try { android.graphics.BitmapFactory.decodeFile(f.path) } catch (_: Throwable) { null }
                    if (bmp != null) {
                        originalBitmaps[p.id] = bmp
                        if (p.rotationDeg != 0 && p.tool == PlaceTool.IMAGE) {
                            signatureBitmaps[p.id] = ImageRotationHelper.rotate(bmp, p.rotationDeg)
                        } else {
                            signatureBitmaps[p.id] = bmp
                        }
                    }
                }
                // Підпис чи зображення без картинки показати й зберегти не вдасться — такий об'єкт відкидаємо.
                loaded.filter { (it.tool != PlaceTool.SIGNATURE && it.tool != PlaceTool.IMAGE) || signatureBitmaps.containsKey(it.id) }
            }
            if (_editor.value.items.isEmpty() && items.isNotEmpty()) _editor.value = PlaceEditor.initial(items)
            if (_formEdits.value.isEmpty() && restoredForms.isNotEmpty()) {
                // Типи значень збережено у файлі; відновлені записи без поля у файлі відкинемо в setFormFields.
                _formEdits.value = FormEditing.toMap(restoredForms)
                if (_formFields.value.isNotEmpty()) _formEdits.value = FormEditing.prune(_formFields.value, _formEdits.value)
            }
          }
        }
    }

    /** Застосовує перехід стану; зберігає список об'єктів у файл, якщо він змінився. */
    fun edit(transform: (PlaceEditorState) -> PlaceEditorState) {
        val old = _editor.value
        val new = transform(old)
        if (new == old) return
        _editor.value = new
        if (new.items != old.items) persistNow()
    }

    private val persistLock = Any()
    private class Snapshot(val items: List<PendingMarkup>, val forms: List<FormFieldUpdate>)
    private var latestSnapshot: Snapshot? = null
    private var writer: kotlinx.coroutines.Job? = null

    /** Запис у фоні; кілька швидких змін (слайдер, перетягування) зливаються в останній знімок. */
    private fun persistNow() {
        val key = documentKey ?: return
        synchronized(persistLock) {
            latestSnapshot = Snapshot(_editor.value.items, FormEditing.toList(_formEdits.value))
            if (writer?.isActive == true) return
            writer = viewModelScope.launch(Dispatchers.IO) {
                while (true) {
                    val snap = synchronized(persistLock) { latestSnapshot.also { latestSnapshot = null } } ?: break
                    try {
                        store.save(key, snap.items, snap.forms) { id, target ->
                            val bmp = originalBitmaps[id] ?: signatureBitmaps[id]
                            if (bmp != null) target.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                        }
                    } catch (_: Exception) {
                        // Диск повний чи інша помилка: незбережене лишається в пам'яті, застосунок не падає.
                    }
                }
            }
        }
    }

    fun addPending(item: PendingMarkup) = edit { PlaceEditor.add(it, item) }

    /** Очищає все: об'єкти, виділення, історію (після збереження чи відкидання). */
    fun clearPending() {
        edit { PlaceEditor.reset() }
        signatureBitmaps.clear()
        originalBitmaps.clear()
    }

    /** Картинки підписів та зображень поставлених об'єктів за id (актуальні з урахуванням повороту). */
    val signatureBitmaps = java.util.concurrent.ConcurrentHashMap<String, android.graphics.Bitmap>()

    /** Оригінальні бітмапи зображень до повороту (для збереження якості при поворотах 90/180/270). */
    val originalBitmaps = java.util.concurrent.ConcurrentHashMap<String, android.graphics.Bitmap>()

    /** Створений, але ще не поставлений підпис: наступний тап по сторінці ставить його (лише в пам'яті). */
    var armedSignature: android.graphics.Bitmap? = null

    var placeModeActive: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_PLACE_MODE) ?: false
        set(value) { savedStateHandle[KEY_PLACE_MODE] = value }

    /**
     * Ознака «чекаю місце для копії» (Д1, шлях am kill): лише булеве значення. Без пароля, значень форм і назв документів.
     * Скидається після будь-якого завершення вибору/збереження.
     */
    var awaitingCopyLocation: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_AWAITING_COPY) ?: false
        set(value) { savedStateHandle[KEY_AWAITING_COPY] = value }

    /**
     * D6: стан нижньої панелі (режим і останній інструмент кожного режиму). Переживає поворот (SavedStateHandle) і
     * пам'ятається в межах сеансу застосунку ([EditBarMemory]) — наступний документ відкривається з тим самим інструментом.
     */
    var editBar: EditBarState
        get() {
            val mode = savedStateHandle.get<String>(KEY_EDIT_MODE)?.let { n -> EditMode.values().firstOrNull { it.name == n } }
            val fill = savedStateHandle.get<String>(KEY_FILL_TOOL)?.let { n -> BarTool.values().firstOrNull { it.name == n } }
            val draw = savedStateHandle.get<String>(KEY_DRAW_TOOL)?.let { n -> BarTool.values().firstOrNull { it.name == n } }
            if (mode == null || fill == null || draw == null) return EditBarMemory.state
            return EditBarState(mode, fill, draw)
        }
        set(value) {
            savedStateHandle[KEY_EDIT_MODE] = value.mode.name
            savedStateHandle[KEY_FILL_TOOL] = value.fillTool.name
            savedStateHandle[KEY_DRAW_TOOL] = value.drawTool.name
            EditBarMemory.state = value
        }

    /** Інструмент сторінки: виводиться з [editBar]; запис ззовні панелі (підпис, зображення, вікно тексту) узгоджує панель. */
    var placeTool: PlaceTool
        get() = EditToolbarLogic.placeToolOf(editBar.active)
        set(value) {
            if (placeTool != value || value == PlaceTool.IMAGE) editBar = EditToolbarLogic.fromPlaceTool(editBar, value)
        }

    /** Активна кнопка — хайлайтер (окремі товщина й колір). */
    private val highlighterActive: Boolean get() = editBar.active == BarTool.HIGHLIGHTER

    var placeColor: Int
        get() = savedStateHandle.get<Int>(KEY_COLOR) ?: DEFAULT_PLACE_COLOR
        set(value) { savedStateHandle[KEY_COLOR] = value }

    /** Колір фону шрифту для текстових об'єктів (`0` = без фону / прозорий). */
    var placeTextBgColor: Int
        get() = savedStateHandle.get<Int>(KEY_TEXT_BG_COLOR) ?: 0
        set(value) { savedStateHandle[KEY_TEXT_BG_COLOR] = value }

    /** Розмір окремо для ✓/✗, тексту й штриха (товщина, pt). */
    private fun sizeKey(tool: PlaceTool) = when (tool) {
        PlaceTool.TEXT -> KEY_TEXT_SIZE
        PlaceTool.INK -> if (highlighterActive) KEY_HL_WIDTH else KEY_INK_WIDTH
        PlaceTool.SIGNATURE -> KEY_SIGNATURE_WIDTH
        else -> KEY_MARK_SIZE
    }

    fun placeSize(tool: PlaceTool): Float {
        val fallback = if (tool == PlaceTool.INK && highlighterActive) EditToolbarLogic.DEFAULT_HIGHLIGHTER_WIDTH_PT
        else PlaceMarkupLogic.defaultSize(tool)
        return PlaceMarkupLogic.clampSize(tool, savedStateHandle.get<Float>(sizeKey(tool)) ?: fallback)
    }

    fun setPlaceSize(tool: PlaceTool, value: Float) {
        savedStateHandle[sizeKey(tool)] = PlaceMarkupLogic.clampSize(tool, value)
    }

    /** Тип ручки (D6): ручка чи маркер (обидва непрозорі); хайлайтер — окрема кнопка панелі. Товщина — [placeSize] (INK). */
    var inkPreset: InkPreset
        get() = savedStateHandle.get<String>(KEY_INK_PRESET)
            ?.let { name -> InkPreset.values().firstOrNull { it.name == name } }
            ?.takeIf { it != InkPreset.HIGHLIGHTER } ?: InkPreset.PEN
        set(value) { savedStateHandle[KEY_INK_PRESET] = value.name }

    /** Колір хайлайтера (RGB; альфа штриха — [EditToolbarLogic.HIGHLIGHTER_ALPHA]). */
    var highlighterColor: Int
        get() = savedStateHandle.get<Int>(KEY_HL_COLOR) ?: EditToolbarLogic.DEFAULT_HIGHLIGHTER_COLOR
        set(value) { savedStateHandle[KEY_HL_COLOR] = value }

    /** «Випрямлення ліній» пера: майже прямий штрих стає відрізком ([InkStraighten]); лише вигляд, формат не змінюється. */
    var straightenInk: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_STRAIGHTEN) ?: false
        set(value) { savedStateHandle[KEY_STRAIGHTEN] = value }

    /** Колір нових штрихів: ручка/маркер — колір палітри непрозорий; хайлайтер — свій колір напівпрозорий. */
    fun newInkColor(): Int = EditToolbarLogic.inkColor(editBar.active, placeColor, highlighterColor)

    /** Колір, який показує й змінює картка для поточного інструмента (без виділення). */
    var toolColor: Int
        get() = if (highlighterActive) highlighterColor else placeColor
        set(value) { if (highlighterActive) highlighterColor = value else placeColor = value }

    companion object {
        private const val TAG = "ReaderViewModel"
        private const val KEY_URI = "saved_document_uri"
        private const val KEY_PLACE_MODE = "place_mode"
        private const val KEY_AWAITING_COPY = "awaiting_copy_location"
        private const val KEY_EDIT_MODE = "edit_bar_mode"
        private const val KEY_FILL_TOOL = "edit_bar_fill_tool"
        private const val KEY_DRAW_TOOL = "edit_bar_draw_tool"
        private const val KEY_HL_WIDTH = "place_highlighter_width"
        private const val KEY_HL_COLOR = "place_highlighter_color"
        private const val KEY_COLOR = "place_color"
        private const val KEY_TEXT_BG_COLOR = "place_text_bg_color"
        private const val KEY_TEXT_SIZE = "place_text_size"
        private const val KEY_MARK_SIZE = "place_mark_size"
        private const val KEY_INK_WIDTH = "place_ink_width"
        private const val KEY_SIGNATURE_WIDTH = "place_signature_width"
        private const val KEY_INK_PRESET = "place_ink_preset"
        private const val KEY_STRAIGHTEN = "place_straighten_ink"
        const val DEFAULT_PLACE_COLOR = 0xFFD32F2F.toInt()
    }
}

/** Пам'ять панелі редагування в межах сеансу застосунку (процесу): лише режим і інструменти, без даних документа. */
object EditBarMemory {
    @Volatile
    var state: EditBarState = EditBarState()
}
