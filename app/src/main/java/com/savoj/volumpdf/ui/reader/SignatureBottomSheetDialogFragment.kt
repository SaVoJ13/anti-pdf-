package com.savoj.volumpdf.ui.reader

import android.app.Dialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.savoj.volumpdf.databinding.ItemNewSignatureBinding
import com.savoj.volumpdf.databinding.ItemSavedSignatureBinding
import androidx.appcompat.app.AlertDialog
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.Executors
import com.savoj.volumpdf.ui.common.SystemEdges
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.savoj.volumpdf.R
import com.savoj.volumpdf.util.hapticConfirm
import com.savoj.volumpdf.util.hapticTick
import com.google.android.material.color.MaterialColors
import com.savoj.volumpdf.databinding.DialogSignatureBottomSheetBinding

class SignatureBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogSignatureBottomSheetBinding? = null
    private val binding get() = _binding!!

    var onSignatureConfirmed: ((Bitmap) -> Unit)? = null

    private var edges = SystemEdges.NONE

    /** Збережені підписи (новіші першими) і їхні мініатюри; читаються з диска при кожному показі шторки. */
    private var saved: List<SignatureLibrary.Entry> = emptyList()
    private var thumbs: Map<String, Bitmap> = emptyMap()
    /** Захист від подвійного дотику: підпис уже передано, шторка закривається. */
    private var delivered = false
    /** Відкрите питання «Видалити підпис?»; закривається разом із шторкою (С-1 QA). */
    private var deleteDialog: AlertDialog? = null

    private fun library(): SignatureLibrary =
        SignatureLibrary(File(requireContext().applicationContext.filesDir, SignatureLibrary.DIR_NAME))

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSignatureBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    /** Шторка завжди відкривається повністю розгорнутою (без «згорнутого» стану). */
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            applyOrientation()
            // Висота вікна після повороту стає відомою лише з новою розкладкою: тоді й перераховуємо межу.
            val sheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            (sheet?.parent as? View)?.addOnLayoutChangeListener { parent, _, top, _, bottom, _, oldTop, _, oldBottom ->
                if (bottom - top != oldBottom - oldTop) parent.post { limitHeight() }
            }
        }
        return dialog
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        buildColorRow()
        binding.signaturePadView.onEmptyChanged = { empty ->
            _binding?.signatureSignHere?.visibility = if (empty) View.VISIBLE else View.INVISIBLE
        }
        // Довгий переклад із великим шрифтом переноситься на другий рядок, а не обрізається.
        for (button in listOf(binding.btnClearSignature, binding.btnInsertSignature)) {
            button.isSingleLine = false
            button.maxLines = BUTTON_MAX_LINES
            button.ellipsize = null
        }

        binding.btnClearSignature.setOnClickListener {
            binding.signaturePadView.clear()
        }

        binding.btnInsertSignature.setOnClickListener { onInsertClicked() }
        binding.btnCloseSignature.setOnClickListener { dismissAllowingStateLoss() }

        loadSaved()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            edges = SystemEdges.from(insets)
            applyOrientation()
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    /** Колір пера: перемальовує й уже намальоване; вибір запам'ятовується на пристрої. Збережені підписи не змінюються. */
    private fun buildColorRow() {
        val prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val row = binding.signatureColorRow
        val size = resources.getDimensionPixelSize(R.dimen.place_swatch_size)
        val ringColor = MaterialColors.getColor(row, androidx.appcompat.R.attr.colorPrimary)
        val names = intArrayOf(R.string.color_black, R.string.color_blue, R.string.color_red, R.string.color_green)
        val current = SignatureInk.sanitize(prefs.getInt(KEY_INK, SignatureInk.COLORS[0]))
        binding.signaturePadView.strokeColor = current
        row.removeAllViews()
        // TalkBack: кружки читаються як група радіокнопок «Колір пера».
        row.contentDescription = getString(R.string.signature_color_group)
        SignatureInk.COLORS.forEachIndexed { i, color ->
            val swatch = SwatchView(row.context).apply {
                swatchColor = color
                this.ringColor = ringColor
                picked = color == current
                contentDescription = getString(names[i])
                accessibilityDelegate = object : View.AccessibilityDelegate() {
                    override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                        super.onInitializeAccessibilityNodeInfo(host, info)
                        info.className = RadioButton::class.java.name
                        info.isCheckable = true
                        info.isChecked = picked
                    }
                }
                setOnClickListener {
                    hapticTick()
                    _binding?.signaturePadView?.strokeColor = color
                    prefs.edit().putInt(KEY_INK, color).apply()
                    for (k in 0 until row.childCount) (row.getChildAt(k) as SwatchView).picked = row.getChildAt(k) === this
                }
            }
            row.addView(swatch, LinearLayout.LayoutParams(size, size))
        }
    }

    /**
     * Активність сама обробляє поворот (configChanges), тому вікно не перестворюється: розкладку під
     * орієнтацію застосовуємо програмно. Ландшафт: шторка на всю висоту, дві колонки — ліворуч поле
     * для малювання (на всю висоту, не менше 160 dp), праворуч збережені підписи, галочка й попередження;
     * кнопки внизу. Якщо вміст однаково не вміщується (великий шрифт), він прокручується.
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        view?.post { applyOrientation() }
    }

    private fun applyOrientation() {
        val b = _binding ?: return
        val d = dialog as? BottomSheetDialog ?: return
        val sheet = d.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val density = resources.displayMetrics.density
        val landscape = isLandscape()

        val pad = ((if (landscape) 12 else 20) * density).toInt()
        // Відступи від системних панелей: кнопки завжди над навігацією, шторка не лізе під рядок стану.
        // У книжковому положенні відступ зверху дає ручка шторки.
        b.signatureRoot.setPadding(pad + edges.left, if (landscape) edges.top else 0, pad + edges.right, 0)
        // Шторка Material може вже мати відступ під навігацію: вдруге його не додаємо.
        val bottomInset = (edges.bottom - sheet.paddingBottom).coerceAtLeast(0)
        val gap = (8 * density).toInt()
        b.signatureButtonsRow.setPadding(pad + edges.left, gap, pad + edges.right, gap + bottomInset)
        b.dragHandle.visibility = if (landscape) View.GONE else View.VISIBLE

        // Ті самі об'єкти переносяться між колонками: стан галочки й намальоване не губляться.
        if (landscape) {
            moveTo(b.savedSignaturesBlock, b.signatureSide, 0)
            moveTo(b.signatureColorRow, b.signatureSide, 1)
            moveTo(b.checkSaveSignature, b.signatureSide, 2)
        } else {
            moveTo(b.savedSignaturesBlock, b.signatureMain, 0)
            moveTo(b.signatureColorRow, b.signatureMain, 2)
            moveTo(b.checkSaveSignature, b.signatureMain, 3)
        }
        b.signatureSide.isVisible = landscape
        (b.savedSignaturesBlock.layoutParams as LinearLayout.LayoutParams).topMargin =
            ((if (landscape) 0 else 12) * density).toInt()
        // Низький екран: у правій колонці проміжки прибрано, щоб галочка вміщалась без прокручування.
        for (row in listOf(b.signatureColorRow, b.checkSaveSignature)) {
            (row.layoutParams as LinearLayout.LayoutParams).topMargin = ((if (landscape) 0 else 8) * density).toInt()
        }

        val bodyLp = b.signatureBody.layoutParams as LinearLayout.LayoutParams
        bodyLp.height = if (landscape) 0 else ViewGroup.LayoutParams.WRAP_CONTENT
        bodyLp.weight = if (landscape) 1f else 0f
        b.signatureBody.layoutParams = bodyLp

        val cardLp = b.signaturePadCard.layoutParams as LinearLayout.LayoutParams
        if (landscape) {
            cardLp.height = 0
            cardLp.weight = 1f
            cardLp.topMargin = (8 * density).toInt()
        } else {
            cardLp.height = (160 * density).toInt()
            cardLp.weight = 0f
            cardLp.topMargin = (12 * density).toInt()
        }
        b.signaturePadCard.layoutParams = cardLp
        renderSaved()

        val fill = if (landscape) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
        b.root.layoutParams = b.root.layoutParams.apply { height = fill }
        sheet.layoutParams.height = fill
        sheet.requestLayout()
        val behavior = BottomSheetBehavior.from(sheet)
        behavior.skipCollapsed = true
        behavior.isFitToContents = true
        // Ландшафт: шторку не стягнути випадково, прокручуючи вміст; закривається кнопкою «Назад» або дотиком поза нею.
        behavior.isDraggable = !landscape
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        limitHeight()
    }

    /** Книжкова: висока шторка (великий шрифт, малий екран) не заходить під рядок стану. */
    private fun limitHeight() {
        val d = dialog as? BottomSheetDialog ?: return
        val sheet = d.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val available = (sheet.parent as? View)?.height ?: 0
        val limit = if (!isLandscape() && available > 0) available - edges.top else -1
        val behavior = BottomSheetBehavior.from(sheet)
        if (behavior.maxHeight == limit) return
        behavior.maxHeight = limit
        sheet.requestLayout()
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun moveTo(view: View, parent: ViewGroup, index: Int) {
        if (view.parent === parent) return
        (view.parent as? ViewGroup)?.removeView(view)
        parent.addView(view, index.coerceAtMost(parent.childCount))
    }

    /** Читає список і мініатюри у фоні (файли малі, до 3 шт.). */
    private fun loadSaved() {
        val lib = library()
        viewLifecycleOwner.lifecycleScope.launch {
            val (entries, bitmaps) = withContext(storageDispatcher) {
                // Файл, що взагалі не є картинкою (пошкоджений), прибираємо: він не займає місце в ліміті 3 (Н-1 QA).
                lib.removeCorrupt()
                val list = lib.list()
                list to list.mapNotNull { e -> decodeThumb(e.file)?.let { e.id to it } }.toMap()
            }
            saved = entries.filter { bitmaps.containsKey(it.id) }
            thumbs = bitmaps
            renderSaved()
        }
    }

    /**
     * Мініатюри й «+ Новий» в один ряд; порожньо: блок прихований (без пояснювального тексту).
     * Ландшафт (права колонка): той самий ряд, картки нижчі.
     */
    private fun renderSaved() {
        val b = _binding ?: return
        val row = b.savedSignaturesRow
        row.removeAllViews()
        b.savedSignaturesBlock.isVisible = saved.isNotEmpty()
        b.savedSignaturesTitle.text =
            getString(R.string.signature_saved_count, saved.size, SignatureLibrary.MAX_SIGNATURES)
        val density = resources.displayMetrics.density
        val landscape = isLandscape()
        saved.forEachIndexed { index, entry ->
            val item = ItemSavedSignatureBinding.inflate(layoutInflater, row, false)
            val number = index + 1
            placeSlot(item.root, index, landscape)
            item.savedSignatureImage.setImageBitmap(thumbs[entry.id])
            item.savedSignatureCard.contentDescription = getString(R.string.signature_saved_item_desc, number)
            item.savedSignatureCard.setOnClickListener { onSavedClicked(entry) }
            item.savedSignatureDelete.contentDescription = getString(R.string.signature_saved_delete_desc, number)
            item.savedSignatureDelete.setOnClickListener { confirmDelete(entry) }
            row.addView(item.root)
        }
        if (saved.size < SignatureLibrary.MAX_SIGNATURES) {
            val add = ItemNewSignatureBinding.inflate(layoutInflater, row, false).root
            placeSlot(add, saved.size, landscape)
            if (landscape) add.iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
            add.setOnClickListener { if (!delivered) _binding?.signaturePadView?.clear() }
            row.addView(add)
        }
        renderSaveLabel()
    }

    /** Місце в ряду збережених підписів: рівні колонки; в горизонтальному положенні нижчі. */
    private fun placeSlot(view: View, index: Int, landscape: Boolean) {
        val density = resources.displayMetrics.density
        val lp = view.layoutParams as LinearLayout.LayoutParams
        lp.width = 0
        lp.weight = 1f
        lp.height = ((if (landscape) 56 else 72) * density).toInt()
        if (index > 0) lp.marginStart = (8 * density).toInt()
        view.layoutParams = lp
    }

    /**
     * Коли всі місця зайняті, про заміну найстарішого каже сам напис галочки: попередження й спосіб
     * цьому запобігти завжди поруч і не забирають окремого рядка.
     */
    private fun renderSaveLabel() {
        val b = _binding ?: return
        b.checkSaveSignature.setText(
            if (saved.size >= SignatureLibrary.MAX_SIGNATURES) R.string.signature_save_replaces_oldest
            else R.string.signature_save_for_next
        )
    }

    /** Збережений підпис іде тим самим шляхом, що й щойно намальований: [onSignatureConfirmed]. */
    private fun onSavedClicked(entry: SignatureLibrary.Entry) {
        if (delivered) return
        delivered = true
        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap = withContext(storageDispatcher) { decodeFull(entry.file) }
            if (bitmap == null) {
                delivered = false
                Toast.makeText(requireContext(), R.string.signature_load_failed, Toast.LENGTH_SHORT).show()
                loadSaved()
                return@launch
            }
            deliver(bitmap)
        }
    }

    private fun confirmDelete(entry: SignatureLibrary.Entry) {
        if (delivered || _binding == null) return
        val lib = library()
        deleteDialog?.dismiss()
        deleteDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.signature_delete_title)
            .setMessage(R.string.signature_delete_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                // Шторка могла закритися під діалогом: тоді вже немає ні вигляду, ні його lifecycle.
                if (_binding == null || delivered) return@setPositiveButton
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(storageDispatcher) { lib.delete(entry.id) }
                    loadSaved()
                }
            }
            .setOnDismissListener { deleteDialog = null }
            .show()
    }

    private fun onInsertClicked() {
        if (delivered) return
        if (binding.signaturePadView.isEmpty()) {
            Toast.makeText(requireContext(), R.string.signature_error_empty, Toast.LENGTH_SHORT).show()
            return
        }
        val bitmap = binding.signaturePadView.getTransparentSignatureBitmap()
        if (bitmap == null) {
            Toast.makeText(requireContext(), R.string.signature_error_empty, Toast.LENGTH_SHORT).show()
            return
        }
        if (binding.checkSaveSignature.isChecked) saveInBackground(bitmap)
        deliver(bitmap)
    }

    private fun deliver(bitmap: Bitmap) {
        delivered = true
        // Захист від подвійного тапа: після першого натиску кнопки вимкнено, вікно закривається після успіху.
        binding.btnInsertSignature.isEnabled = false
        binding.btnClearSignature.isEnabled = false
        binding.root.hapticConfirm()
        onSignatureConfirmed?.invoke(bitmap)
        dismissAllowingStateLoss()
    }

    /** PNG з прозорим фоном у filesDir/signatures/; шторка закривається одразу, запис іде у фоні. */
    private fun saveInBackground(bitmap: Bitmap) {
        val app = requireContext().applicationContext
        val lib = library()
        // Та сама черга, що й читання списку: шторка, відкрита знову, бачить уже записаний підпис (Н-2 QA).
        storage.execute {
            val ok = try {
                val bytes = ByteArrayOutputStream().use { out ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) null else out.toByteArray()
                }
                if (bytes == null || bytes.isEmpty()) false else {
                    lib.add(bytes)
                    true
                }
            } catch (e: Exception) {
                false
            }
            if (!ok) Handler(Looper.getMainLooper()).post {
                Toast.makeText(app, R.string.signature_save_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        deleteDialog?.dismiss()
        deleteDialog = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "SignatureBottomSheetDialogFragment"
        private const val THUMB_MAX_PX = 320
        private const val BUTTON_MAX_LINES = 3
        private const val PREFS = "signature_ink"
        private const val KEY_INK = "color"

        /** Одна фонова черга для всіх операцій з файлами підписів: запис, читання й видалення не перетинаються. */
        private val storage = Executors.newSingleThreadExecutor { r -> Thread(r, "signature-library").apply { isDaemon = true } }
        private val storageDispatcher = storage.asCoroutineDispatcher()

        private fun decodeFull(file: File): Bitmap? = try {
            BitmapFactory.decodeFile(file.path)
        } catch (e: Exception) {
            null
        }

        /** Мініатюра зі зменшенням (степінь двійки), щоб не тримати в пам'яті повні картинки. */
        private fun decodeThumb(file: File): Bitmap? = try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= THUMB_MAX_PX) sample *= 2
                BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
            }
        } catch (e: Exception) {
            null
        }

        fun newInstance(): SignatureBottomSheetDialogFragment {
            return SignatureBottomSheetDialogFragment()
        }
    }
}
