package com.savoj.volumpdf.ui.tools.preview

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.util.LruCache
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.savoj.volumpdf.R
import com.savoj.volumpdf.databinding.ActivityResultPreviewBinding
import com.savoj.volumpdf.databinding.ItemPreviewPageBinding
import com.savoj.volumpdf.ui.common.PdfPageRenderer
import com.savoj.volumpdf.ui.common.SystemEdges
import com.savoj.volumpdf.ui.common.WindowInsetsHelper
import com.savoj.volumpdf.ui.tools.PreviewTempFiles
import com.savoj.volumpdf.util.ErrorMessages
import com.savoj.volumpdf.util.SafUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class PreviewRequest(
    val file: File,
    val suggestedName: String,
    /** Розмір вихідного файлу для підпису стиснення; 0 — не показувати. */
    val originalBytes: Long = 0L,
    val showCompressStats: Boolean = false
)

data class PreviewResult(val savedUri: Uri, val pages: Int)

/** Договір запуску екрана перегляду: результат `null`, якщо користувач відмовився. */
class ResultPreviewContract : ActivityResultContract<PreviewRequest, PreviewResult?>() {
    override fun createIntent(context: Context, input: PreviewRequest): Intent =
        Intent(context, ResultPreviewActivity::class.java)
            .putExtra(ResultPreviewActivity.EXTRA_FILE, input.file.absolutePath)
            .putExtra(ResultPreviewActivity.EXTRA_NAME, input.suggestedName)
            .putExtra(ResultPreviewActivity.EXTRA_ORIG_BYTES, input.originalBytes)
            .putExtra(ResultPreviewActivity.EXTRA_COMPRESS, input.showCompressStats)

    override fun parseResult(resultCode: Int, intent: Intent?): PreviewResult? {
        if (resultCode != android.app.Activity.RESULT_OK || intent == null) return null
        val uri = intent.data ?: return null
        return PreviewResult(uri, intent.getIntExtra(ResultPreviewActivity.EXTRA_PAGES, 0))
    }
}

class ResultPreviewViewModel(application: Application) : AndroidViewModel(application) {
    private var renderer: PdfPageRenderer? = null
    private val _aspects = MutableStateFlow<List<Float>>(emptyList())
    val aspects: StateFlow<List<Float>> = _aspects.asStateFlow()
    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()
    private val cache = object : LruCache<Int, Bitmap>(8) {}

    fun load(file: File) {
        if (renderer != null) return
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) {
                if (!file.exists()) null else PdfPageRenderer.open(getApplication(), Uri.fromFile(file))
            }
            if (r == null) {
                _failed.value = true
            } else {
                renderer = r
                _aspects.value = withContext(Dispatchers.IO) { (0 until r.pageCount).map { r.aspect(it) } }
            }
        }
    }

    fun page(index: Int, widthPx: Int, callback: (Bitmap?) -> Unit) {
        cache.get(index)?.let { callback(it); return }
        val r = renderer ?: return callback(null)
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { r.render(index, widthPx) }
            if (bmp != null) cache.put(index, bmp)
            callback(bmp)
        }
    }

    /** Копіює тимчасовий файл у вибране користувачем місце. `false`, якщо запис не вдався. */
    fun save(file: File, target: Uri, onDone: (Boolean) -> Unit) {
        if (_saving.value) return
        _saving.value = true
        val app = getApplication<Application>()
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val out = app.contentResolver.openOutputStream(target, "wt")
                        ?: app.contentResolver.openOutputStream(target)
                        ?: return@withContext false
                    file.inputStream().use { i -> out.use { o -> i.copyTo(o) } }
                    true
                } catch (e: Throwable) {
                    ErrorMessages.report("ResultPreviewVM", e)
                    false
                }
            }
            if (!ok) withContext(Dispatchers.IO) { SafUtils.deleteIfEmptyQuietly(app, target) }
            _saving.value = false
            onDone(ok)
        }
    }

    override fun onCleared() {
        renderer?.close()
        cache.evictAll()
    }
}

/**
 * R-6: перегляд результату інструмента до збереження. Файл лежить у кеші застосунку;
 * у папку користувача він потрапляє лише після «Зберегти», а при відмові видаляється.
 */
class ResultPreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultPreviewBinding
    private val viewModel: ResultPreviewViewModel by viewModels()
    private lateinit var file: File
    private var pages = 0
    private var pageWidthPx = 0
    private lateinit var previewAdapter: PreviewAdapter

    private val createDocument = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.save(file, uri) { ok ->
                if (ok) {
                    PreviewTempFiles.deleteQuietly(this, file)
                    setResult(RESULT_OK, Intent().setData(uri).putExtra(EXTRA_PAGES, pages))
                    finish()
                } else {
                    Snackbar.make(binding.root, getString(R.string.preview_save_failed), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val path = intent.getStringExtra(EXTRA_FILE)
        val candidate = path?.let { File(it) }
        if (candidate == null || !candidate.exists() || !PreviewTempFiles.isOurs(this, candidate)) {
            // Тимчасовий файл зник (наприклад, систему закрила застосунок): повертаємось без результату.
            finish()
            return
        }
        file = candidate
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty().ifBlank { "document.pdf" }
        val origBytes = intent.getLongExtra(EXTRA_ORIG_BYTES, 0L)
        val compressStats = intent.getBooleanExtra(EXTRA_COMPRESS, false)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setTitle(R.string.preview_title)
        binding.toolbar.setNavigationOnClickListener { askDiscard() }
        applyInsets()

        pageWidthPx = computePageWidth()
        val adapter = PreviewAdapter()
        previewAdapter = adapter
        binding.rvPreviewPages.layoutManager = LinearLayoutManager(this)
        binding.rvPreviewPages.adapter = adapter

        binding.btnPreviewSave.setOnClickListener { createDocument.launch(name) }
        binding.btnPreviewDiscard.setOnClickListener { askDiscard() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { askDiscard() }
        })

        val newBytes = file.length()
        lifecycleScope.launch {
            launch {
                viewModel.aspects.collect { list ->
                    pages = list.size
                    adapter.submit(list)
                    if (list.isNotEmpty()) {
                        val pagesText = resources.getQuantityString(R.plurals.pages_count, list.size, list.size)
                        binding.toolbar.subtitle = "$pagesText • ${SafUtils.formatFileSize(newBytes)}"
                        if (compressStats && origBytes > 0L && newBytes > 0L) {
                            val o = SafUtils.formatFileSize(origBytes)
                            val n = SafUtils.formatFileSize(newBytes)
                            binding.tvPreviewInfo.text = if (newBytes >= origBytes) {
                                getString(R.string.compress_no_gain, o, n)
                            } else {
                                val pct = (((origBytes - newBytes).toFloat() / origBytes) * 100).toInt()
                                getString(R.string.compress_success_stats, pct, o, n)
                            }
                            binding.tvPreviewInfo.visibility = View.VISIBLE
                        }
                    }
                }
            }
            launch {
                viewModel.failed.collect { failed ->
                    if (failed) {
                        Snackbar.make(binding.root, getString(R.string.err_open_pdf), Snackbar.LENGTH_LONG).show()
                        binding.btnPreviewSave.isEnabled = false
                    }
                }
            }
            launch {
                viewModel.saving.collect { saving ->
                    binding.previewOverlay.visibility = if (saving) View.VISIBLE else View.GONE
                }
            }
        }
        viewModel.load(file)
    }

    private fun computePageWidth(): Int =
        (resources.displayMetrics.widthPixels - 2 * (12 * resources.displayMetrics.density).toInt()).coerceIn(300, 1500)

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::previewAdapter.isInitialized) {
            pageWidthPx = computePageWidth()
            previewAdapter.refresh()
        }
    }

    private fun applyInsets() {
        val barPadH = (16 * resources.displayMetrics.density).toInt()
        val barPadV = (12 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootPreview) { _, insets ->
            val e = SystemEdges.from(insets)
            binding.rootPreview.setPadding(e.left, 0, e.right, 0)
            WindowInsetsHelper.applyToolbarTopInset(binding.toolbar, e.top)
            binding.previewBottomBar.setPadding(barPadH, barPadV, barPadH, barPadV + e.bottom)
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(binding.rootPreview)
    }

    private fun askDiscard() {
        if (viewModel.saving.value) return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.preview_discard_title)
            .setMessage(R.string.preview_discard_message)
            .setPositiveButton(R.string.preview_discard) { _, _ ->
                PreviewTempFiles.deleteQuietly(this, file)
                setResult(RESULT_CANCELED)
                finish()
            }
            .setNegativeButton(R.string.preview_keep, null)
            .show()
    }

    private inner class PreviewAdapter : RecyclerView.Adapter<PreviewAdapter.Holder>() {
        private var aspects: List<Float> = emptyList()

        fun submit(list: List<Float>) { aspects = list; notifyDataSetChanged() }
        fun refresh() = notifyDataSetChanged()
        override fun getItemCount(): Int = aspects.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
            Holder(ItemPreviewPageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val iv = holder.b.ivPreviewPage
            val h = (pageWidthPx * aspects[position]).toInt()
            iv.layoutParams = iv.layoutParams.also { it.height = h }
            iv.contentDescription = getString(R.string.organize_page_badge, position + 1)
            iv.tag = position
            iv.setImageBitmap(null)
            viewModel.page(position, pageWidthPx) { bmp ->
                if (iv.tag == position) iv.setImageBitmap(bmp)
            }
        }

        inner class Holder(val b: ItemPreviewPageBinding) : RecyclerView.ViewHolder(b.root)
    }

    companion object {
        const val EXTRA_FILE = "extra_preview_file"
        const val EXTRA_NAME = "extra_preview_name"
        const val EXTRA_ORIG_BYTES = "extra_preview_orig_bytes"
        const val EXTRA_COMPRESS = "extra_preview_compress"
        const val EXTRA_PAGES = "extra_preview_pages"
    }
}
