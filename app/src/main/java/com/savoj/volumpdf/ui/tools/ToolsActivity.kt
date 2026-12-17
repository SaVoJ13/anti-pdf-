package com.savoj.volumpdf.ui.tools

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.savoj.volumpdf.R
import com.savoj.volumpdf.core.ads.AdMobAdsManager
import com.savoj.volumpdf.core.ads.AdsManager
import com.savoj.volumpdf.databinding.ActivityToolsBinding
import com.savoj.volumpdf.ui.common.SystemEdges
import com.savoj.volumpdf.ui.common.WindowInsetsHelper
import com.savoj.volumpdf.ui.reader.ReaderActivity
import com.savoj.volumpdf.ui.tools.picker.PagePickerActivity
import com.savoj.volumpdf.ui.tools.picker.PickerMode
import com.savoj.volumpdf.ui.tools.preview.PreviewRequest
import com.savoj.volumpdf.ui.tools.preview.ResultPreviewContract
import com.savoj.volumpdf.util.SafUtils
import com.savoj.volumpdf.util.PageRangePresets
import kotlinx.coroutines.launch
import com.savoj.volumpdf.util.ErrorMessages

class ToolsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityToolsBinding
    private val viewModel: ToolsViewModel by viewModels()
    private lateinit var adsManager: AdsManager
    private var selectButtonText: CharSequence = ""
    /** Оновлюють лічильник «N сторінок вибрано», коли змінився файл чи текст діапазону. */
    private val rangeRefreshers = mutableListOf<() -> Unit>()

    private lateinit var toolType: ToolType
    private lateinit var filesAdapter: SelectedFileAdapter

    // SAF Launchers
    private val openMultiplePdfLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val items = uris.map { uri ->
                SafUtils.takePersistableUriPermissionSafe(this, uri)
                SelectedFileItem(uri = uri, displayName = SafUtils.queryDisplayName(this, uri))
            }
            viewModel.addFiles(items)
        }
    }

    private val openSinglePdfLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            SafUtils.takePersistableUriPermissionSafe(this, uri)
            if (toolType == ToolType.ORGANIZE_PAGES) {
                com.savoj.volumpdf.ui.organizer.PageOrganizerActivity.start(this, uri)
                finish()
                return@registerForActivityResult
            }
            if (routeToPagePicker(uri)) return@registerForActivityResult
            val item = SelectedFileItem(uri = uri, displayName = SafUtils.queryDisplayName(this, uri))
            viewModel.setSelectedFiles(listOf(item), this)
        }
    }

    /** R-6: розділити / повернути / видалити сторінки у документі до 20 сторінок вибираємо на мініатюрах. */
    private fun routeToPagePicker(uri: Uri): Boolean {
        val mode = when (toolType) {
            ToolType.SPLIT -> PickerMode.SPLIT
            ToolType.ROTATE -> PickerMode.ROTATE
            ToolType.DELETE_PAGES -> PickerMode.DELETE
            else -> return false
        }
        if (!PreviewFlowLogic.usesPreviewFlow(SafUtils.queryPageCount(this, uri))) return false
        PagePickerActivity.start(this, uri, mode)
        finish()
        return true
    }

    private val openMultipleImagesLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val items = uris.map { uri ->
                SafUtils.takePersistableUriPermissionSafe(this, uri)
                SelectedFileItem(uri = uri, displayName = SafUtils.queryDisplayName(this, uri), isImage = true)
            }
            viewModel.addFiles(items)
        }
    }

    /** Файл, який системний діалог створив для поточної дії; якщо дія зірветься, а файл порожній, його прибираємо. */
    private var lastOutputUri: Uri? = null

    private val createDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { outputUri: Uri? ->
        if (outputUri != null) {
            viewModel.previewMode = false
            startOperation(outputUri)
        }
    }

    /** R-6: збережений на екрані перегляду результат. */
    private val previewLauncher = registerForActivityResult(ResultPreviewContract()) { result ->
        if (result != null) {
            viewModel.recordSavedResult(this, result.savedUri, result.pages)
            adsManager.showActionInterstitial(this) {
                showSuccessDialog(result.savedUri, result.pages)
            }
        }
    }

    /** Edge-to-edge: тулбар під рядком стану, нижня панель дій над навігаційною панеллю/клавіатурою. */
    private fun applyWindowInsets() {
        val barPad = (16 * resources.displayMetrics.density).toInt()
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(binding.toolsRoot) { _, insets ->
            val e = SystemEdges.from(insets)
            binding.toolsRoot.setPadding(e.left, 0, e.right, 0)
            WindowInsetsHelper.applyToolbarTopInset(binding.toolbar, e.top)
            binding.bottomSaveBar.setPadding(barPad, barPad, barPad, barPad + e.bottom)
            // Поки відкрита клавіатура, банер прибраний: біля поля вводу його легко натиснути випадково.
            val keyboard = insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())
            binding.bannerHost.visibility = if (keyboard) View.GONE else View.VISIBLE
            androidx.core.view.WindowInsetsCompat.CONSUMED
        }
        androidx.core.view.ViewCompat.requestApplyInsets(binding.toolsRoot)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityToolsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adsManager = AdMobAdsManager.getInstance(this)
        PreviewTempFiles.sweepOld(this)

        val toolName = intent.getStringExtra(EXTRA_TOOL_TYPE) ?: ToolType.MERGE.name
        toolType = try {
            ToolType.valueOf(toolName)
        } catch (_: Exception) {
            ToolType.MERGE
        }

        if (toolType == ToolType.CREATE_BLANK) {
            lifecycleScope.launch {
                try {
                    val file = com.savoj.volumpdf.util.DocumentCreationHelper.createBlankDocument(this@ToolsActivity)
                    com.savoj.volumpdf.util.DocumentCreationHelper.openNewDocument(this@ToolsActivity, file)
                } catch (e: Exception) {
                    ErrorMessages.report("ToolsActivity", e)
                    Toast.makeText(this@ToolsActivity, ErrorMessages.forFailure(e, R.string.err_create_pdf).resolve(this@ToolsActivity), Toast.LENGTH_LONG).show()
                }
                finish()
            }
            return
        }

        if (toolType == ToolType.SCAN_DOCUMENT) {
            com.savoj.volumpdf.ui.scanner.ScanDocumentActivity.start(this)
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        applyWindowInsets()

        setupToolUi()
        selectButtonText = binding.btnSelectFiles.text
        setupRecyclerView()
        setupListeners()
        setupRangeHelpers()
        observeViewModel()

        // Прив'язка банера внизу ToolsActivity
        // OD-8: наявний метод згоди (UMP) викликається й тут, бо екран може відкритися прямо з читача; core-ads не змінюється.
        adsManager.requestConsentAndInit(this) {
            // Колбек асинхронний: екран міг уже закритися
            if (!isFinishing && !isDestroyed) {
                adsManager.bindAdaptiveBanner(this, binding.bannerContainer)
            }
        }

        // Якщо передано початковий файл (наприклад, з режиму перегляду), використовуємо його без запиту
        val sourceUriExtra: Uri? = androidx.core.content.IntentCompat.getParcelableExtra(intent, EXTRA_SOURCE_URI, Uri::class.java)
            ?: intent.getParcelableExtra(EXTRA_SOURCE_URI)

        if (sourceUriExtra != null && savedInstanceState == null && viewModel.selectedFiles.value.isEmpty()) {
            SafUtils.takePersistableUriPermissionSafe(this, sourceUriExtra)
            if (routeToPagePicker(sourceUriExtra)) return
            val displayName = SafUtils.queryDisplayName(this, sourceUriExtra)
            val item = SelectedFileItem(uri = sourceUriExtra, displayName = displayName)
            viewModel.setSelectedFiles(listOf(item), this)
        } else if (savedInstanceState == null && viewModel.selectedFiles.value.isEmpty()) {
            // Дії, для яких потрібен файл, одразу пропонують вибрати PDF при вході
            launchFilePickerForCurrentTool()
        }
    }

    private fun setupToolUi() {
        when (toolType) {
            ToolType.SCAN_DOCUMENT -> {
                binding.toolbar.setTitle(R.string.tool_scan_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_scan_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_scan_desc)
                binding.btnSelectFiles.setText(R.string.scan_empty_action)
            }
            ToolType.MERGE -> {
                binding.toolbar.setTitle(R.string.tool_merge_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_merge_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_merge_desc)
                binding.btnSelectFiles.setText(R.string.action_select_files)
                binding.recyclerViewSelectedFiles.visibility = View.VISIBLE
            }
            ToolType.SPLIT -> {
                binding.toolbar.setTitle(R.string.tool_split_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_split_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_split_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
                binding.containerSplitParams.visibility = View.VISIBLE
            }
            ToolType.ORGANIZE_PAGES -> {
                binding.toolbar.setTitle(R.string.tool_organize_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_organize_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_organize_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
            }
            ToolType.ROTATE -> {
                binding.toolbar.setTitle(R.string.tool_rotate_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_rotate_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_rotate_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
                binding.containerRotateParams.visibility = View.VISIBLE
            }
            ToolType.DELETE_PAGES -> {
                binding.toolbar.setTitle(R.string.tool_delete_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_delete_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_delete_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
                binding.containerDeleteParams.visibility = View.VISIBLE
            }
            ToolType.IMAGES_TO_PDF -> {
                binding.toolbar.setTitle(R.string.tool_images_to_pdf_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_images_to_pdf_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_images_to_pdf_desc)
                binding.btnSelectFiles.setText(R.string.action_select_images)
                binding.recyclerViewSelectedFiles.visibility = View.VISIBLE
            }
            ToolType.WATERMARK -> {
                binding.toolbar.setTitle(R.string.tool_watermark_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_watermark_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_watermark_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
                binding.containerWatermarkParams.visibility = View.VISIBLE
            }
            ToolType.PAGE_NUMBERS -> {
                binding.toolbar.setTitle(R.string.tool_page_numbers_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_page_numbers_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_page_numbers_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
                binding.containerPageNumbersParams.visibility = View.VISIBLE
            }
            ToolType.COMPRESS -> {
                binding.toolbar.setTitle(R.string.tool_compress_title)
                binding.tvToolHeaderTitle.setText(R.string.tool_compress_title)
                binding.tvToolHeaderDesc.setText(R.string.tool_compress_desc)
                binding.btnSelectFiles.setText(R.string.action_select_file)
                binding.containerCompressParams.visibility = View.VISIBLE
            }
            ToolType.CREATE_BLANK -> Unit
        }
    }

    private fun setupRecyclerView() {
        filesAdapter = SelectedFileAdapter(
            onRemoveClicked = { pos -> viewModel.removeFileAt(pos) },
            onRotateClicked = { pos -> viewModel.rotateFileAt(pos) }
        )
        binding.recyclerViewSelectedFiles.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSelectedFiles.adapter = filesAdapter
    }

    /** Швидкі чіпи (Усі / Парні / Непарні / Перша-остання) і лічильник під полем діапазону сторінок (макет 07). */
    private fun setupRangeHelpers() {
        val fields = listOf(
            binding.tilSplitPages to binding.etSplitPages,
            binding.tilRotatePages to binding.etRotatePages,
            binding.tilDeletePages to binding.etDeletePages,
            binding.tilWatermarkPages to binding.etWatermarkPages,
            binding.tilPageNumbersPages to binding.etPageNumbersPages
        )
        val dp = resources.displayMetrics.density
        fields.forEach { (til, edit) ->
            val parent = til.parent as? android.widget.LinearLayout ?: return@forEach
            val counter = android.widget.TextView(this).apply {
                setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge)
                setTextColor(com.google.android.material.color.MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary))
                visibility = View.GONE
                setPadding((4 * dp).toInt(), (4 * dp).toInt(), 0, (4 * dp).toInt())
            }
            val chips = com.google.android.material.chip.ChipGroup(this).apply { isSingleLine = false }
            val presets = listOf(
                R.string.range_preset_all to { total: Int -> PageRangePresets.all(total) },
                R.string.range_preset_even to { total: Int -> PageRangePresets.even(total) },
                R.string.range_preset_odd to { total: Int -> PageRangePresets.odd(total) },
                R.string.range_preset_first_last to { total: Int -> PageRangePresets.firstLast(total) }
            )
            val forDeletion = edit === binding.etDeletePages
            // OD-14: у «Видалити сторінки» чіп «Усі» не показується
            val shown = if (forDeletion) presets.filterNot { it.first == R.string.range_preset_all } else presets
            val chipBuilders = shown.map { (label, build) ->
                val chip = com.google.android.material.chip.Chip(this, null, com.google.android.material.R.attr.chipStyle).apply {
                    setText(label)
                    isCheckable = false
                    setOnClickListener {
                        val total = viewModel.sourceDocumentPages
                        if (total > 0) edit.setText(build(total))
                    }
                }
                chips.addView(chip)
                chip to build
            }
            val index = parent.indexOfChild(til) + 1
            parent.addView(chips, index)
            parent.addView(counter, index)
            val refresh = {
                val total = viewModel.sourceDocumentPages
                chips.visibility = if (total > 0) View.VISIBLE else View.GONE
                chipBuilders.forEach { (chip, build) ->
                    chip.isEnabled = total > 0 && PageRangePresets.isUsable(build(total), total, forDeletion)
                }
                val count = PageRangePresets.selectedCount(edit.text?.toString(), total)
                if (count == null) {
                    counter.visibility = View.GONE
                } else {
                    counter.visibility = View.VISIBLE
                    counter.text = getString(
                        R.string.range_selected_count,
                        resources.getQuantityString(R.plurals.pages_count, count, count)
                    )
                }
            }
            edit.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: android.text.Editable?) { refresh() }
            })
            rangeRefreshers.add(refresh)
            refresh()
        }
    }

    private fun setupListeners() {
        binding.btnSelectFiles.setOnClickListener {
            launchFilePickerForCurrentTool()
        }

        binding.chipCopy.setOnClickListener { binding.etWatermarkText.setText(getString(R.string.watermark_preset_copy)) }
        binding.chipSample.setOnClickListener { binding.etWatermarkText.setText(getString(R.string.watermark_preset_sample)) }
        binding.chipConfidential.setOnClickListener { binding.etWatermarkText.setText(getString(R.string.watermark_preset_confidential)) }
        binding.chipDraft.setOnClickListener { binding.etWatermarkText.setText(getString(R.string.watermark_preset_draft)) }

        binding.btnProcessAndSave.setOnClickListener {
            validateAndRequestOutputFile()
        }
    }

    private fun launchFilePickerForCurrentTool() {
        when (toolType) {
            ToolType.SCAN_DOCUMENT -> {
                com.savoj.volumpdf.ui.scanner.ScanDocumentActivity.start(this)
                finish()
            }
            ToolType.MERGE -> openMultiplePdfLauncher.launch(arrayOf("application/pdf"))
            ToolType.ORGANIZE_PAGES, ToolType.SPLIT, ToolType.ROTATE, ToolType.DELETE_PAGES, ToolType.WATERMARK, ToolType.PAGE_NUMBERS, ToolType.COMPRESS ->
                openSinglePdfLauncher.launch(arrayOf("application/pdf"))
            ToolType.IMAGES_TO_PDF -> openMultipleImagesLauncher.launch(arrayOf("image/jpeg", "image/png", "image/*"))
            ToolType.CREATE_BLANK -> Unit
        }
    }

    private fun validateAndRequestOutputFile() {
        val files = viewModel.selectedFiles.value
        val defaultName = when (toolType) {
            ToolType.MERGE -> {
                if (files.size < 2) {
                    showError(getString(R.string.error_select_min_two_files))
                    return
                }
                getString(R.string.filename_merged)
            }
            ToolType.SPLIT -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_source_file))
                    return
                }
                val input = binding.etSplitPages.text?.toString().orEmpty()
                if (input.isBlank()) {
                    showError(getString(R.string.error_invalid_page_range))
                    return
                }
                if (!pageRangeOk(input, required = true)) return
                getString(R.string.filename_split)
            }
            ToolType.ROTATE -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_source_file))
                    return
                }
                if (!pageRangeOk(binding.etRotatePages.text?.toString(), required = false)) return
                getString(R.string.filename_rotated)
            }
            ToolType.DELETE_PAGES -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_source_file))
                    return
                }
                val input = binding.etDeletePages.text?.toString().orEmpty()
                if (input.isBlank()) {
                    showError(getString(R.string.error_invalid_page_range))
                    return
                }
                if (!pageRangeOk(input, required = true)) return
                getString(R.string.filename_deleted)
            }
            ToolType.IMAGES_TO_PDF -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_images))
                    return
                }
                getString(R.string.filename_images)
            }
            ToolType.WATERMARK -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_source_file))
                    return
                }
                val text = binding.etWatermarkText.text?.toString().orEmpty().trim()
                if (text.isBlank()) {
                    showError(getString(R.string.error_empty_watermark))
                    return
                }
                if (!pageRangeOk(binding.etWatermarkPages.text?.toString(), required = false)) return
                getString(R.string.filename_watermarked)
            }
            ToolType.PAGE_NUMBERS -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_source_file))
                    return
                }
                if (!pageRangeOk(binding.etPageNumbersPages.text?.toString(), required = false)) return
                getString(R.string.filename_numbered)
            }
            ToolType.COMPRESS -> {
                if (files.isEmpty()) {
                    showError(getString(R.string.error_select_source_file))
                    return
                }
                getString(R.string.filename_compressed)
            }
            ToolType.ORGANIZE_PAGES -> {
                val single = files.firstOrNull()?.uri
                if (single != null) {
                    com.savoj.volumpdf.ui.organizer.PageOrganizerActivity.start(this, single)
                    finish()
                }
                return
            }
            ToolType.SCAN_DOCUMENT -> {
                com.savoj.volumpdf.ui.scanner.ScanDocumentActivity.start(this)
                finish()
                return
            }
            ToolType.CREATE_BLANK -> "document.pdf"
        }

        if (usesPreviewFlow()) {
            val temp = PreviewTempFiles.create(this)
            viewModel.previewMode = true
            startOperation(Uri.fromFile(temp))
        } else {
            createDocumentLauncher.launch(defaultName)
        }
    }

    /** R-6: чи покаже цей інструмент результат до збереження (документ до 20 сторінок). */
    private fun usesPreviewFlow(): Boolean {
        if (!PreviewFlowLogic.previewTool(toolType)) return false
        val pages = if (toolType == ToolType.MERGE) viewModel.mergeTotalPages.value else viewModel.sourceDocumentPages
        return PreviewFlowLogic.usesPreviewFlow(pages)
    }

    private fun defaultOutputName(): String = getString(
        when (toolType) {
            ToolType.MERGE -> R.string.filename_merged
            ToolType.SPLIT -> R.string.filename_split
            ToolType.ROTATE -> R.string.filename_rotated
            ToolType.DELETE_PAGES -> R.string.filename_deleted
            ToolType.WATERMARK -> R.string.filename_watermarked
            ToolType.PAGE_NUMBERS -> R.string.filename_numbered
            ToolType.COMPRESS -> R.string.filename_compressed
            else -> R.string.filename_images
        }
    )

    /** Підпис головної кнопки: «Злити» / «Застосувати» там, де результат спершу переглядають. */
    private fun updateActionLabel() {
        val label = when {
            !usesPreviewFlow() -> R.string.action_process_save
            toolType == ToolType.MERGE -> R.string.action_merge
            else -> R.string.action_apply
        }
        binding.btnProcessAndSave.setText(label)
    }

    /** QA2 Д1: діапазон перевіряємо до системного діалогу збереження, щоб не лишати порожній файл. */
    private fun pageRangeOk(input: String?, required: Boolean): Boolean {
        val problem = viewModel.pageRangeProblem(input, required) ?: return true
        showError(problem.resolve(this))
        return false
    }

    private fun startOperation(outputUri: Uri) {
        lastOutputUri = if (viewModel.previewMode) null else outputUri
        when (toolType) {
            ToolType.MERGE -> viewModel.executeMerge(this, outputUri)
            ToolType.SPLIT -> {
                val input = binding.etSplitPages.text?.toString().orEmpty()
                viewModel.executeSplit(this, input, outputUri)
            }
            ToolType.ROTATE -> {
                val degrees = when (binding.rgRotationAngle.checkedRadioButtonId) {
                    R.id.rbRotate180 -> 180
                    R.id.rbRotate270 -> 270
                    else -> 90
                }
                val pagesInput = binding.etRotatePages.text?.toString()
                viewModel.executeRotate(this, degrees, pagesInput, outputUri)
            }
            ToolType.DELETE_PAGES -> {
                val input = binding.etDeletePages.text?.toString().orEmpty()
                viewModel.executeDelete(this, input, outputUri)
            }
            ToolType.IMAGES_TO_PDF -> viewModel.executeImagesToPdf(this, outputUri)
            ToolType.WATERMARK -> {
                val text = binding.etWatermarkText.text?.toString().orEmpty().trim()
                val pagesInput = binding.etWatermarkPages.text?.toString()
                viewModel.executeWatermark(this, text, pagesInput, outputUri)
            }
            ToolType.PAGE_NUMBERS -> {
                val formatPattern = when (binding.rgPageNumbersFormat.checkedRadioButtonId) {
                    R.id.rbFormat2 -> "%d / %d"
                    R.id.rbFormat3 -> "%d"
                    else -> getString(R.string.page_numbers_format_1)
                }
                val pagesInput = binding.etPageNumbersPages.text?.toString()
                viewModel.executePageNumbers(this, formatPattern, pagesInput, outputUri)
            }
            ToolType.COMPRESS -> {
                val level = when (binding.rgCompressLevel.checkedRadioButtonId) {
                    R.id.rbCompressHigh -> com.savoj.volumpdf.core.pdf.model.CompressionLevel.HIGH
                    R.id.rbCompressLow -> com.savoj.volumpdf.core.pdf.model.CompressionLevel.LOW
                    else -> com.savoj.volumpdf.core.pdf.model.CompressionLevel.MEDIUM
                }
                viewModel.executeCompress(this, level, outputUri)
            }
            ToolType.ORGANIZE_PAGES -> {
                // Відкривається напряму через PageOrganizerActivity
            }
            ToolType.SCAN_DOCUMENT -> {
                // Відкривається напряму через ScanDocumentActivity
            }
            ToolType.CREATE_BLANK -> Unit
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.selectedFiles.collect { files ->
                    filesAdapter.setItems(files)

                    val singleFileTool = toolType != ToolType.MERGE && toolType != ToolType.IMAGES_TO_PDF
                    binding.btnSelectFiles.text = if (singleFileTool && files.isNotEmpty()) getString(R.string.action_change) else selectButtonText
                    rangeRefreshers.forEach { it() }
                    updateActionLabel()
                    if (files.isNotEmpty()) {
                        binding.tvSelectedSummary.visibility = View.VISIBLE
                        val count = files.size
                        if (toolType == ToolType.IMAGES_TO_PDF) {
                            binding.tvSelectedSummary.text = resources.getQuantityString(R.plurals.selected_images_count, count, count)
                        } else if (toolType == ToolType.MERGE) {
                            binding.tvSelectedSummary.text = resources.getQuantityString(R.plurals.selected_files_count, count, count)
                        } else {
                            val single = files.first()
                            val totalPages = viewModel.sourceDocumentPages
                            val pagesHint = if (totalPages > 0) {
                                " (" + resources.getQuantityString(R.plurals.pages_count, totalPages, totalPages) + ")"
                            } else {
                                ""
                            }
                            binding.tvSelectedSummary.text = single.displayName + pagesHint
                        }
                        binding.btnProcessAndSave.isEnabled = true
                    } else {
                        binding.tvSelectedSummary.visibility = View.GONE
                        binding.btnProcessAndSave.isEnabled = false
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.mergeTotalPages.collect { updateActionLabel() }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is OperationUiState.Idle -> {
                            binding.containerProgress.visibility = View.GONE
                            binding.btnProcessAndSave.isEnabled = viewModel.selectedFiles.value.isNotEmpty()
                            binding.btnSelectFiles.isEnabled = true
                        }
                        is OperationUiState.Loading -> {
                            binding.containerProgress.visibility = View.VISIBLE
                            binding.tvProgressStatus.text = getString(R.string.status_step, state.currentStep, state.totalSteps)
                            binding.btnProcessAndSave.isEnabled = false
                            binding.btnSelectFiles.isEnabled = false
                        }
                        is OperationUiState.Success -> {
                            // R-15: після повернення в застосунок той самий стан приходить знову — діалог не дублюємо.
                            // Після перестворення екрана поле порожнє, і непідтверджений результат показується знову.
                            if (state === presentedSuccess) return@collect
                            presentedSuccess = state
                            binding.containerProgress.visibility = View.GONE
                            binding.btnProcessAndSave.isEnabled = true
                            binding.btnSelectFiles.isEnabled = true
                            if (viewModel.previewMode && state.outputUri.scheme == "file") {
                                // R-6: результат ще не збережено: показуємо його на екрані перегляду.
                                val path = state.outputUri.path
                                viewModel.resetState()
                                if (path != null) {
                                    previewLauncher.launch(
                                        PreviewRequest(
                                            file = java.io.File(path),
                                            suggestedName = defaultOutputName(),
                                            originalBytes = state.originalSizeBytes,
                                            showCompressStats = toolType == ToolType.COMPRESS
                                        )
                                    )
                                }
                                return@collect
                            }
                            // Показ Interstitial з кулдауном 5 хвилин перед показом діалогу результату
                            adsManager.showActionInterstitial(this@ToolsActivity) {
                                showSuccessDialog(
                                    state.outputUri,
                                    state.pagesCount,
                                    state.originalSizeBytes,
                                    state.newSizeBytes
                                )
                            }
                        }
                        is OperationUiState.Error -> {
                            binding.containerProgress.visibility = View.GONE
                            binding.btnProcessAndSave.isEnabled = true
                            binding.btnSelectFiles.isEnabled = true
                            lastOutputUri?.let { SafUtils.deleteIfEmptyQuietly(this@ToolsActivity, it) }
                            lastOutputUri = null
                            PreviewTempFiles.sweepOld(this@ToolsActivity, Long.MAX_VALUE)
                            showError(state.message.resolve(this@ToolsActivity))
                        }
                    }
                }
            }
        }
    }

    /** Результат, для якого цей екран уже показує (або показав) діалог. */
    private var presentedSuccess: OperationUiState.Success? = null

    private fun showSuccessDialog(
        outputUri: Uri,
        pagesCount: Int,
        originalBytes: Long = 0L,
        newBytes: Long = 0L
    ) {
        val baseMsg = getString(
            R.string.operation_success_message,
            resources.getQuantityString(R.plurals.pages_count, pagesCount, pagesCount)
        )
        val finalMsg = if (originalBytes > 0L && newBytes > 0L) {
            val savedRatio = (originalBytes - newBytes).toFloat() / originalBytes
            val savedPercent = (savedRatio * 100).toInt().coerceAtLeast(0)
            val stats = getString(
                R.string.compress_success_stats,
                savedPercent,
                SafUtils.formatFileSize(originalBytes),
                SafUtils.formatFileSize(newBytes)
            )
            "$baseMsg\n\n$stats"
        } else {
            baseMsg
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.operation_success_title)
            .setMessage(finalMsg)
            .setIcon(R.drawable.ic_check_circle)
            .setPositiveButton(R.string.action_open_result) { _, _ ->
                val readerIntent = Intent(this, ReaderActivity::class.java).apply {
                    data = outputUri
                    putExtra(ReaderActivity.EXTRA_DOCUMENT_TITLE, SafUtils.queryDisplayName(this@ToolsActivity, outputUri))
                }
                startActivity(readerIntent)
                finish()
            }
            .setNegativeButton(R.string.action_ok) { _, _ ->
                viewModel.resetState()
            }
            .setCancelable(false)
            .show()
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        const val EXTRA_TOOL_TYPE = "extra_tool_type"
        const val EXTRA_SOURCE_URI = "extra_source_uri"

        fun createIntent(context: Context, toolType: ToolType, sourceUri: Uri? = null): Intent {
            return Intent(context, ToolsActivity::class.java).apply {
                putExtra(EXTRA_TOOL_TYPE, toolType.name)
                sourceUri?.let { putExtra(EXTRA_SOURCE_URI, it) }
            }
        }
    }
}
