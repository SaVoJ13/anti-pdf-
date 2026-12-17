package com.savoj.volumpdf.ui.tools.picker

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.savoj.volumpdf.R
import com.savoj.volumpdf.core.pdf.PageOperationsEngine
import com.savoj.volumpdf.core.pdf.PdfBoxPageOperationsEngine
import com.savoj.volumpdf.core.pdf.model.PdfOperationResult
import com.savoj.volumpdf.ui.common.PdfPageRenderer
import com.savoj.volumpdf.ui.tools.PreviewTempFiles
import com.savoj.volumpdf.util.ErrorMessages
import com.savoj.volumpdf.util.SafUtils
import com.savoj.volumpdf.util.UserMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface PickerOutcome {
    data object Idle : PickerOutcome
    data object Working : PickerOutcome
    /** Результат записано у тимчасовий файл; його показує екран перегляду. */
    data class Ready(val file: File, val pages: Int, val originalBytes: Long) : PickerOutcome
    data class Failed(val message: UserMessage) : PickerOutcome
}

/** Вибір сторінок на мініатюрах для «Розділити», «Повернути», «Видалити» (R-6). Операції ті самі, що й раніше. */
class PagePickerViewModel @JvmOverloads constructor(
    application: Application,
    private val engine: PageOperationsEngine = PdfBoxPageOperationsEngine()
) : AndroidViewModel(application) {

    private var renderer: PdfPageRenderer? = null

    private val _pageCount = MutableStateFlow(0)
    val pageCount: StateFlow<Int> = _pageCount.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _selected = MutableStateFlow<Set<Int>>(emptySet())
    val selected: StateFlow<Set<Int>> = _selected.asStateFlow()

    private val _angle = MutableStateFlow(90)
    val angle: StateFlow<Int> = _angle.asStateFlow()

    private val _outcome = MutableStateFlow<PickerOutcome>(PickerOutcome.Idle)
    val outcome: StateFlow<PickerOutcome> = _outcome.asStateFlow()

    private val cache = object : LruCache<Int, Bitmap>(60) {}

    fun load(uri: Uri) {
        if (renderer != null || _loading.value) return
        _loading.value = true
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { PdfPageRenderer.open(getApplication(), uri) }
            if (r == null) {
                _outcome.value = PickerOutcome.Failed(UserMessage(R.string.err_open_pdf))
            } else {
                renderer = r
                _pageCount.value = r.pageCount
            }
            _loading.value = false
        }
    }

    fun thumbnail(index: Int, callback: (Bitmap?) -> Unit) {
        cache.get(index)?.let { callback(it); return }
        val r = renderer ?: return callback(null)
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { r.render(index, THUMB_WIDTH) }
            if (bmp != null) cache.put(index, bmp)
            callback(bmp)
        }
    }

    fun toggle(index: Int) { _selected.value = PagePickerLogic.toggle(_selected.value, index) }
    fun selectAll() { _selected.value = PagePickerLogic.all(_pageCount.value) }
    fun clearSelection() { _selected.value = emptySet() }
    fun setAngle(degrees: Int) { if (PagePickerLogic.validAngle(degrees)) _angle.value = degrees }

    fun consumeOutcome() {
        if (_outcome.value !is PickerOutcome.Working) _outcome.value = PickerOutcome.Idle
    }

    fun run(mode: PickerMode, source: Uri) {
        val total = _pageCount.value
        val chosen = PagePickerLogic.sortedIndices(_selected.value)
        if (!PagePickerLogic.canRun(mode, chosen.size, total) || _outcome.value is PickerOutcome.Working) return
        _outcome.value = PickerOutcome.Working
        val app = getApplication<Application>()
        val degrees = _angle.value
        viewModelScope.launch {
            val target = withContext(Dispatchers.IO) { PreviewTempFiles.create(app) }
            val out = Uri.fromFile(target)
            val result: PdfOperationResult = try {
                when (mode) {
                    PickerMode.SPLIT -> {
                        var last: PdfOperationResult = PdfOperationResult.Error(IllegalStateException("empty"), "")
                        engine.extractPages(app, source, chosen, out).collect { if (it !is PdfOperationResult.Progress) last = it }
                        last
                    }
                    PickerMode.ROTATE -> engine.rotatePages(app, source, chosen, degrees, out)
                    PickerMode.DELETE -> engine.deletePages(app, source, chosen, out)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                PreviewTempFiles.deleteQuietly(app, target)
                throw e
            } catch (e: Throwable) {
                PdfOperationResult.Error(e, e.message.orEmpty())
            }
            when (result) {
                is PdfOperationResult.Success -> {
                    val size = SafUtils.queryFileSize(app, source)
                    _outcome.value = PickerOutcome.Ready(target, result.pagesCount, size)
                }
                is PdfOperationResult.Error -> {
                    PreviewTempFiles.deleteQuietly(app, target)
                    ErrorMessages.report("PagePickerVM", result.cause)
                    _outcome.value = PickerOutcome.Failed(ErrorMessages.forFailure(result.cause))
                }
                is PdfOperationResult.Progress -> Unit
            }
        }
    }

    override fun onCleared() {
        renderer?.close()
        cache.evictAll()
    }

    companion object { const val THUMB_WIDTH = 300 }
}
