package com.savoj.volumpdf.ui.tools.picker

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.savoj.volumpdf.R
import com.savoj.volumpdf.VolumPdfApp
import com.savoj.volumpdf.core.ads.AdMobAdsManager
import com.savoj.volumpdf.databinding.ActivityPagePickerBinding
import com.savoj.volumpdf.databinding.ItemPagePickBinding
import com.savoj.volumpdf.ui.common.AdaptiveGrid
import com.savoj.volumpdf.ui.common.AdaptiveLayoutLogic
import com.savoj.volumpdf.ui.common.SystemEdges
import com.savoj.volumpdf.ui.common.WindowInsetsHelper
import com.savoj.volumpdf.ui.reader.ReaderActivity
import com.savoj.volumpdf.ui.tools.PreviewTempFiles
import com.savoj.volumpdf.ui.tools.preview.PreviewRequest
import com.savoj.volumpdf.ui.tools.preview.ResultPreviewContract
import com.savoj.volumpdf.util.SafUtils
import kotlinx.coroutines.launch

/**
 * R-6: вибір сторінок на мініатюрах для «Розділити», «Повернути», «Видалити».
 * Дія виконується тими самими операціями, що й раніше; результат показується на екрані перегляду до збереження.
 */
class PagePickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPagePickerBinding
    private val viewModel: PagePickerViewModel by viewModels()
    private lateinit var mode: PickerMode
    private lateinit var source: Uri
    private lateinit var adapter: PickAdapter

    private val previewLauncher = registerForActivityResult(ResultPreviewContract()) { result ->
        if (result != null) onSaved(result.savedUri, result.pages)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPagePickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uri = IntentCompat.getParcelableExtra(intent, EXTRA_SOURCE_URI, Uri::class.java)
        val modeName = intent.getStringExtra(EXTRA_MODE)
        val parsed = PickerMode.values().firstOrNull { it.name == modeName }
        if (uri == null || parsed == null) {
            finish()
            return
        }
        source = uri
        mode = parsed

        PreviewTempFiles.sweepOld(this)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        applyInsets()
        setupMode()
        adaptBottomBar()
        setupGrid()

        binding.btnAngle90.text = "90°"
        binding.btnAngle180.text = "180°"
        binding.btnAngle270.text = "270°"
        binding.btnPickerRun.setOnClickListener { viewModel.run(mode, source) }
        binding.toggleAngle.addOnButtonCheckedListener { _, id, checked ->
            if (checked) {
                viewModel.setAngle(
                    when (id) {
                        R.id.btnAngle180 -> 180
                        R.id.btnAngle270 -> 270
                        else -> 90
                    }
                )
            }
        }

        observe()
        viewModel.load(source)
    }

    /** Низький екран (ландшафт) або великий шрифт: підказку не показуємо, а кути й кнопка стають в один рядок. */
    private fun shortScreen(): Boolean =
        resources.configuration.screenHeightDp < 480 || resources.configuration.fontScale >= 1.5f

    private fun adaptBottomBar() {
        val row = shortScreen() && mode == PickerMode.ROTATE
        val dp = resources.displayMetrics.density
        binding.pickerBottomBar.orientation =
            if (row) android.widget.LinearLayout.HORIZONTAL else android.widget.LinearLayout.VERTICAL
        binding.pickerBottomBar.gravity = android.view.Gravity.CENTER_VERTICAL
        (binding.toggleAngle.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
            width = if (row) 0 else ViewGroup.LayoutParams.MATCH_PARENT
            weight = if (row) 1f else 0f
            bottomMargin = if (row) 0 else (12 * dp).toInt()
            marginEnd = if (row) (12 * dp).toInt() else 0
        }
        (binding.btnPickerRun.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
            width = if (row) 0 else ViewGroup.LayoutParams.MATCH_PARENT
            weight = if (row) 1f else 0f
        }
        binding.toggleAngle.requestLayout()
        binding.btnPickerRun.requestLayout()
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        adaptBottomBar()
        updateState()
    }

    private fun setupMode() {
        when (mode) {
            PickerMode.SPLIT -> {
                supportActionBar?.setTitle(R.string.tool_split_title)
                binding.tvPickerHint.setText(R.string.picker_hint_split)
                binding.btnPickerRun.setText(R.string.picker_action_split)
            }
            PickerMode.ROTATE -> {
                supportActionBar?.setTitle(R.string.tool_rotate_title)
                binding.tvPickerHint.setText(R.string.picker_hint_rotate)
                binding.btnPickerRun.setText(R.string.picker_action_rotate)
                binding.toggleAngle.visibility = View.VISIBLE
            }
            PickerMode.DELETE -> {
                supportActionBar?.setTitle(R.string.tool_delete_title)
                binding.tvPickerHint.setText(R.string.picker_hint_delete)
                binding.btnPickerRun.setText(R.string.picker_action_delete)
            }
        }
    }

    private fun setupGrid() {
        AdaptiveGrid.attach(binding.rvPickGrid, AdaptiveLayoutLogic.PAGE_THUMB_MIN_DP, AdaptiveLayoutLogic.PAGE_MAX_COLUMNS)
        adapter = PickAdapter()
        binding.rvPickGrid.adapter = adapter
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.pageCount.collect { adapter.setCount(it); updateState() }
                }
                launch {
                    viewModel.selected.collect { adapter.refreshSelection(); updateState() }
                }
                launch {
                    viewModel.angle.collect { adapter.refreshSelection() }
                }
                launch {
                    viewModel.loading.collect { binding.pickerOverlay.visibility = if (it) View.VISIBLE else View.GONE }
                }
                launch {
                    viewModel.outcome.collect { handle(it) }
                }
            }
        }
    }

    private fun updateState() {
        val total = viewModel.pageCount.value
        val count = viewModel.selected.value.size
        // Лічильник у тексті-підказці (переноситься на кілька рядків), а не в підзаголовку панелі: там він обрізається.
        val counter = getString(R.string.picker_selected_count, count, total)
        // На дуже низькому екрані (ландшафт, великий шрифт) пояснення не показуємо: воно б закрило сітку.
        val extra = if (mode == PickerMode.DELETE && total > 0 && count == total &&
            resources.configuration.screenHeightDp >= 360) {
            "\n" + getString(R.string.picker_delete_keep_one)
        } else ""
        val hintRes = when (mode) {
            PickerMode.SPLIT -> R.string.picker_hint_split
            PickerMode.ROTATE -> R.string.picker_hint_rotate
            PickerMode.DELETE -> R.string.picker_hint_delete
        }
        binding.tvPickerHint.text = if (shortScreen()) counter + extra else getString(hintRes) + "\n" + counter + extra
        binding.btnPickerRun.isEnabled = PagePickerLogic.canRun(mode, count, total) &&
            viewModel.outcome.value !is PickerOutcome.Working
    }

    private fun handle(outcome: PickerOutcome) {
        when (outcome) {
            is PickerOutcome.Idle -> {
                binding.pickerOverlay.visibility = if (viewModel.loading.value) View.VISIBLE else View.GONE
                updateState()
            }
            is PickerOutcome.Working -> {
                binding.tvPickerOverlay.setText(R.string.preview_preparing)
                binding.pickerOverlay.visibility = View.VISIBLE
                binding.btnPickerRun.isEnabled = false
            }
            is PickerOutcome.Ready -> {
                binding.pickerOverlay.visibility = View.GONE
                viewModel.consumeOutcome()
                val name = getString(
                    when (mode) {
                        PickerMode.SPLIT -> R.string.filename_split
                        PickerMode.ROTATE -> R.string.filename_rotated
                        PickerMode.DELETE -> R.string.filename_deleted
                    }
                )
                previewLauncher.launch(PreviewRequest(outcome.file, name))
            }
            is PickerOutcome.Failed -> {
                binding.pickerOverlay.visibility = View.GONE
                val text = outcome.message.resolve(this)
                viewModel.consumeOutcome()
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.error_title)
                    .setMessage(text)
                    .setPositiveButton(R.string.action_ok) { _, _ -> if (viewModel.pageCount.value == 0) finish() }
                    .show()
            }
        }
    }

    /** Результат збережено на екрані перегляду: заносимо в недавні, показуємо діалог успіху (як у решти інструментів). */
    private fun onSaved(savedUri: Uri, pages: Int) {
        SafUtils.takePersistableUriPermissionSafe(this, savedUri)
        lifecycleScope.launch {
            try {
                (application as VolumPdfApp).repository.recordDocumentOpened(this@PagePickerActivity, savedUri, pages)
            } catch (_: Exception) {
            }
        }
        AdMobAdsManager.getInstance(this).showActionInterstitial(this) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.operation_success_title)
                .setMessage(
                    getString(
                        R.string.operation_success_message,
                        resources.getQuantityString(R.plurals.pages_count, pages, pages)
                    )
                )
                .setIcon(R.drawable.ic_check_circle)
                .setPositiveButton(R.string.action_open_result) { _, _ ->
                    startActivity(
                        Intent(this, ReaderActivity::class.java).apply {
                            data = savedUri
                            putExtra(ReaderActivity.EXTRA_DOCUMENT_TITLE, SafUtils.queryDisplayName(this@PagePickerActivity, savedUri))
                        }
                    )
                    finish()
                }
                .setNegativeButton(R.string.action_ok) { _, _ -> finish() }
                .setCancelable(false)
                .show()
        }
    }

    private fun applyInsets() {
        val padH = (16 * resources.displayMetrics.density).toInt()
        val padV = (12 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootPicker) { _, insets ->
            val e = SystemEdges.from(insets)
            binding.rootPicker.setPadding(e.left, 0, e.right, 0)
            WindowInsetsHelper.applyToolbarTopInset(binding.toolbar, e.top)
            binding.pickerBottomBar.setPadding(padH, padV, padH, padV + e.bottom)
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(binding.rootPicker)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_page_picker, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_select_all -> { viewModel.selectAll(); true }
        R.id.action_clear_selection -> { viewModel.clearSelection(); true }
        else -> super.onOptionsItemSelected(item)
    }

    private inner class PickAdapter : RecyclerView.Adapter<PickAdapter.Holder>() {
        private var count = 0

        fun setCount(n: Int) { count = n; notifyDataSetChanged() }
        fun refreshSelection() { notifyItemRangeChanged(0, count) }
        override fun getItemCount(): Int = count

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
            Holder(ItemPagePickBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(position)

        inner class Holder(private val b: ItemPagePickBinding) : RecyclerView.ViewHolder(b.root) {
            fun bind(position: Int) {
                val selected = position in viewModel.selected.value
                val label = getString(R.string.organize_page_badge, position + 1)
                b.tvPickNumber.text = label
                b.cardPick.isChecked = selected
                b.cardPick.contentDescription = label
                b.cardPick.strokeWidth = (if (selected) 3 else 1) * resources.displayMetrics.density.toInt().coerceAtLeast(1)
                // У «Повернути» вибрані сторінки одразу показані під обраним кутом.
                b.ivPickThumb.rotation = if (mode == PickerMode.ROTATE && selected) viewModel.angle.value.toFloat() else 0f
                b.ivPickThumb.tag = position
                b.ivPickThumb.setImageBitmap(null)
                viewModel.thumbnail(position) { bmp: Bitmap? ->
                    if (b.ivPickThumb.tag == position) b.ivPickThumb.setImageBitmap(bmp)
                }
                b.cardPick.setOnClickListener {
                    val pos = bindingAdapterPosition
                    if (pos != RecyclerView.NO_POSITION) viewModel.toggle(pos)
                }
            }
        }
    }

    companion object {
        const val EXTRA_SOURCE_URI = "extra_picker_source"
        const val EXTRA_MODE = "extra_picker_mode"

        fun start(context: Context, source: Uri, mode: PickerMode) {
            context.startActivity(
                Intent(context, PagePickerActivity::class.java)
                    .putExtra(EXTRA_SOURCE_URI, source)
                    .putExtra(EXTRA_MODE, mode.name)
            )
        }
    }
}
