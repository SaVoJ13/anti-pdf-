package com.savoj.volumpdf.ui.tools

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.savoj.volumpdf.VolumPdfApp
import com.savoj.volumpdf.core.pdf.PageOperationsEngine
import com.savoj.volumpdf.core.pdf.PdfBoxPageOperationsEngine
import com.savoj.volumpdf.core.pdf.model.CompressionLevel
import com.savoj.volumpdf.core.pdf.model.PdfOperationResult
import com.savoj.volumpdf.data.repository.DocumentRepository
import com.savoj.volumpdf.util.PageRangeParser
import com.savoj.volumpdf.util.SafUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.savoj.volumpdf.R
import com.savoj.volumpdf.util.ErrorMessages
import com.savoj.volumpdf.util.UserMessage

sealed interface OperationUiState {
    data object Idle : OperationUiState
    data class Loading(val currentStep: Int, val totalSteps: Int) : OperationUiState
    data class Success(
        val outputUri: Uri,
        val pagesCount: Int,
        val originalSizeBytes: Long = 0L,
        val newSizeBytes: Long = 0L
    ) : OperationUiState
    data class Error(val message: UserMessage) : OperationUiState
}

class ToolsViewModel @JvmOverloads constructor(
    application: Application,
    /** Рушій операцій; у юніт-тестах підміняється підробкою. */
    private val engine: PageOperationsEngine = PdfBoxPageOperationsEngine()
) : AndroidViewModel(application) {

    private val repository: DocumentRepository by lazy { (application as VolumPdfApp).repository }

    private val _selectedFiles = MutableStateFlow<List<SelectedFileItem>>(emptyList())
    val selectedFiles: StateFlow<List<SelectedFileItem>> = _selectedFiles.asStateFlow()

    private val _uiState = MutableStateFlow<OperationUiState>(OperationUiState.Idle)
    val uiState: StateFlow<OperationUiState> = _uiState.asStateFlow()

    var sourceDocumentPages: Int = 0
        private set

    /**
     * R-6: `true`, коли результат пишеться у тимчасовий файл для перегляду. Тоді його не заносимо в недавні
     * й не просимо дозвіл на URI: це зробить [recordSavedResult] після «Зберегти».
     */
    var previewMode: Boolean = false

    private val _mergeTotalPages = MutableStateFlow(0)
    /** Сума сторінок вибраних файлів для «Злити»; 0, якщо кількість хоча б одного невідома. */
    val mergeTotalPages: StateFlow<Int> = _mergeTotalPages.asStateFlow()
    private val pageCountCache = HashMap<Uri, Int>()

    private fun recomputeMergePages() {
        val files = _selectedFiles.value
        if (files.all { it.isImage }) {
            // Зображення чи порожній список: кількість не потрібна, перехід на інший потік зайвий.
            _mergeTotalPages.value = 0
            return
        }
        viewModelScope.launch {
            val total = try {
                withContext(Dispatchers.IO) {
                    PreviewFlowLogic.totalPages(files.map { f ->
                        if (f.isImage) 0 else synchronized(pageCountCache) {
                            pageCountCache.getOrPut(f.uri) { SafUtils.queryPageCount(getApplication(), f.uri) }
                        }
                    })
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Throwable) {
                0 // кількість невідома: інструмент працює старим способом
            }
            if (files === _selectedFiles.value) _mergeTotalPages.value = total
        }
    }

    /** Після збереження з екрана перегляду: недавні документи й постійний дозвіл на файл. */
    fun recordSavedResult(context: Context, uri: Uri, pages: Int) {
        viewModelScope.launch {
            SafUtils.takePersistableUriPermissionSafe(context, uri)
            repository.recordDocumentOpened(context, uri, pages)
        }
    }

    fun setSelectedFiles(files: List<SelectedFileItem>, context: Context? = null) {
        // Спершу сторінки, потім публікація файлів: збирач на Main.immediate читає лічильник одразу.
        sourceDocumentPages = if (files.size == 1 && context != null) {
            SafUtils.queryPageCount(context, files.first().uri)
        } else {
            0
        }
        _selectedFiles.value = files
        recomputeMergePages()
    }

    /** Повідомлення про неправильний діапазон сторінок (до вибору місця збереження) або `null`, якщо все гаразд. */
    fun pageRangeProblem(input: String?, required: Boolean): UserMessage? =
        PageRangeParser.validationError(input, sourceDocumentPages, required)?.let { ErrorMessages.pageRange(it) }

    fun addFiles(files: List<SelectedFileItem>) {
        _selectedFiles.value = _selectedFiles.value + files
        recomputeMergePages()
    }

    fun removeFileAt(position: Int) {
        val current = _selectedFiles.value.toMutableList()
        if (position in current.indices) {
            current.removeAt(position)
            _selectedFiles.value = current
            recomputeMergePages()
        }
    }

    /** Повертає зображення в списку вибору на 90° за годинниковою стрілкою (лише зображення). */
    fun rotateFileAt(position: Int) {
        val current = _selectedFiles.value.toMutableList()
        if (position in current.indices && current[position].isImage) {
            current[position] = current[position].rotatedClockwise()
            _selectedFiles.value = current
        }
    }

    fun clearFiles() {
        _selectedFiles.value = emptyList()
        sourceDocumentPages = 0
        _mergeTotalPages.value = 0
    }

    fun resetState() {
        _uiState.value = OperationUiState.Idle
    }

    fun executeMerge(context: Context, outputUri: Uri) {
        val sourceUris = _selectedFiles.value.map { it.uri }
        if (sourceUris.size < 2) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_min_two_files))
            return
        }

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, sourceUris.size)
            engine.mergePdfs(context, sourceUris, outputUri).collect { result ->
                handleEngineResult(context, result)
            }
        }
    }

    fun executeSplit(context: Context, pagesInput: String, outputUri: Uri) {
        val source = _selectedFiles.value.firstOrNull()
        if (source == null) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_source_file))
            return
        }

        val pageIndices = try {
            PageRangeParser.parsePageIndices(pagesInput, sourceDocumentPages)
        } catch (e: Exception) {
            _uiState.value = OperationUiState.Error(ErrorMessages.forFailure(e))
            return
        }

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, pageIndices.size)
            engine.extractPages(context, source.uri, pageIndices, outputUri).collect { result ->
                handleEngineResult(context, result)
            }
        }
    }

    fun executeRotate(context: Context, degrees: Int, pagesInput: String?, outputUri: Uri) {
        val source = _selectedFiles.value.firstOrNull()
        if (source == null) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_source_file))
            return
        }

        val pageIndices = if (pagesInput.isNullOrBlank()) {
            val total = if (sourceDocumentPages > 0) sourceDocumentPages else 1
            (0 until total).toList()
        } else {
            try {
                PageRangeParser.parsePageIndices(pagesInput, sourceDocumentPages)
            } catch (e: Exception) {
                _uiState.value = OperationUiState.Error(ErrorMessages.forFailure(e))
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, 1)
            val result = engine.rotatePages(context, source.uri, pageIndices, degrees, outputUri)
            handleEngineResult(context, result)
        }
    }

    fun executeDelete(context: Context, pagesInput: String, outputUri: Uri) {
        val source = _selectedFiles.value.firstOrNull()
        if (source == null) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_source_file))
            return
        }

        val pageIndicesToDelete = try {
            PageRangeParser.parsePageIndices(pagesInput, sourceDocumentPages)
        } catch (e: Exception) {
            _uiState.value = OperationUiState.Error(ErrorMessages.forFailure(e))
            return
        }

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, 1)
            val result = engine.deletePages(context, source.uri, pageIndicesToDelete, outputUri)
            handleEngineResult(context, result)
        }
    }

    fun executeImagesToPdf(context: Context, outputUri: Uri) {
        val imageUris = _selectedFiles.value.map { it.uri }
        val rotations = _selectedFiles.value.map { it.rotationDeg }
        if (imageUris.isEmpty()) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_images))
            return
        }

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, imageUris.size)
            val result = engine.imagesToPdf(context, imageUris, outputUri, rotations)
            handleEngineResult(context, result)
        }
    }

    fun executeWatermark(context: Context, watermarkText: String, pagesInput: String?, outputUri: Uri) {
        val source = _selectedFiles.value.firstOrNull()
        if (source == null) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_source_file))
            return
        }
        if (watermarkText.isBlank()) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_empty_watermark))
            return
        }

        val pageIndices = if (!pagesInput.isNullOrBlank()) {
            try {
                PageRangeParser.parsePageIndices(pagesInput, sourceDocumentPages)
            } catch (e: Exception) {
                _uiState.value = OperationUiState.Error(ErrorMessages.forFailure(e))
                return
            }
        } else null

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, 1)
            val result = engine.addWatermark(context, source.uri, watermarkText, outputUri, pageIndices = pageIndices)
            handleEngineResult(context, result)
        }
    }

    fun executePageNumbers(context: Context, formatPattern: String, pagesInput: String?, outputUri: Uri) {
        val source = _selectedFiles.value.firstOrNull()
        if (source == null) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_source_file))
            return
        }

        val pageIndices = if (!pagesInput.isNullOrBlank()) {
            try {
                PageRangeParser.parsePageIndices(pagesInput, sourceDocumentPages)
            } catch (e: Exception) {
                _uiState.value = OperationUiState.Error(ErrorMessages.forFailure(e))
                return
            }
        } else null

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, 1)
            val result = engine.addPageNumbers(context, source.uri, formatPattern, outputUri, pageIndices = pageIndices)
            handleEngineResult(context, result)
        }
    }

    fun executeCompress(context: Context, level: CompressionLevel, outputUri: Uri) {
        val source = _selectedFiles.value.firstOrNull()
        if (source == null) {
            _uiState.value = OperationUiState.Error(UserMessage(R.string.error_select_source_file))
            return
        }

        viewModelScope.launch {
            _uiState.value = OperationUiState.Loading(1, 1)
            val result = engine.compressPdf(context, source.uri, level, outputUri)
            handleEngineResult(context, result)
        }
    }

    private suspend fun handleEngineResult(context: Context, result: PdfOperationResult) {
        when (result) {
            is PdfOperationResult.Progress -> {
                _uiState.value = OperationUiState.Loading(result.currentStep, result.totalSteps)
            }
            is PdfOperationResult.Success -> {
                if (!previewMode) {
                    SafUtils.takePersistableUriPermissionSafe(context, result.outputUri)
                    repository.recordDocumentOpened(context, result.outputUri, result.pagesCount)
                }
                _uiState.value = OperationUiState.Success(
                    result.outputUri,
                    result.pagesCount,
                    result.originalSizeBytes,
                    result.newSizeBytes
                )
            }
            is PdfOperationResult.Error -> {
                ErrorMessages.report("ToolsViewModel", result.cause)
                _uiState.value = OperationUiState.Error(ErrorMessages.forFailure(result.cause))
            }
        }
    }
}
