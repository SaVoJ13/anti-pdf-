package com.savoj.volumpdf.ui.reader

import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.savoj.volumpdf.R
import com.savoj.volumpdf.util.hapticConfirm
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
        dialog.setOnShowListener { applyOrientation() }
        return dialog
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnClearSignature.setOnClickListener {
            binding.signaturePadView.clear()
        }

        binding.btnInsertSignature.setOnClickListener { onInsertClicked() }
        binding.checkSaveSignature.setOnCheckedChangeListener { _, _ -> renderReplaceHint() }

        loadSaved()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            edges = SystemEdges.from(insets)
            applyOrientation()
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    /**
     * Активність сама обробляє поворот (configChanges), тому вікно не перестворюється: розкладку під
     * орієнтацію застосовуємо програмно. Ландшафт: шторка на всю висоту, полотно гнучке, кнопки внизу видимі.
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
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        val rootLp = b.signatureRoot.layoutParams
        rootLp.height = if (landscape) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
        b.signatureRoot.layoutParams = rootLp
        val pad = ((if (landscape) 12 else 20) * density).toInt()
        // Відступи від системних панелей: кнопки завжди над навігацією, шторка не лізе під рядок стану.
        b.signatureRoot.setPadding(pad + edges.left, if (landscape) edges.top else pad, pad + edges.right, pad + edges.bottom)
        b.dragHandle.visibility = if (landscape) View.GONE else View.VISIBLE

        val cardLp = b.signaturePadCard.layoutParams as LinearLayout.LayoutParams
        if (landscape) {
            cardLp.height = 0
            cardLp.weight = 1f
            cardLp.topMargin = (8 * density).toInt()
        } else {
            cardLp.height = (220 * density).toInt()
            cardLp.weight = 0f
            cardLp.topMargin = (16 * density).toInt()
        }
        b.signaturePadCard.layoutParams = cardLp
        renderSaved()

        sheet.layoutParams.height = if (landscape) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
        sheet.requestLayout()
        val behavior = BottomSheetBehavior.from(sheet)
        behavior.skipCollapsed = true
        behavior.isFitToContents = true
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    /** Читає список і мініатюри у фоні (файли малі, до 3 шт.). */
    private fun loadSaved() {
        val lib = library()
        viewLifecycleOwner.lifecycleScope.launch {
            val (entries, bitmaps) = withContext(storageDispatcher) {
                // Файл, що взагалі не є картинкою (пошкоджений), прибираємо: він не займає місце в ліміті 3 (Н-1 QA).
                lib.list().filterNot { isImage(it.file) }.forEach { lib.delete(it.id) }
                val list = lib.list()
                list to list.mapNotNull { e -> decodeThumb(e.file)?.let { e.id to it } }.toMap()
            }
            saved = entries.filter { bitmaps.containsKey(it.id) }
            thumbs = bitmaps
            renderSaved()
        }
    }

    /** Мініатюри; порожньо: блок прихований (без пояснювального тексту). Ландшафт: картка й кнопка в рядок. */
    private fun renderSaved() {
        val b = _binding ?: return
        val row = b.savedSignaturesRow
        row.removeAllViews()
        b.savedSignaturesBlock.isVisible = saved.isNotEmpty()
        val density = resources.displayMetrics.density
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        saved.forEachIndexed { index, entry ->
            val item = ItemSavedSignatureBinding.inflate(layoutInflater, row, false)
            val number = index + 1
            item.root.orientation = if (landscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            val cardLp = item.savedSignatureCard.layoutParams as LinearLayout.LayoutParams
            if (landscape) {
                cardLp.width = 0
                cardLp.weight = 1f
                cardLp.height = (48 * density).toInt()
            } else {
                cardLp.width = LinearLayout.LayoutParams.MATCH_PARENT
                cardLp.weight = 0f
                cardLp.height = (56 * density).toInt()
            }
            item.savedSignatureCard.layoutParams = cardLp
            val itemLp = item.root.layoutParams as LinearLayout.LayoutParams
            if (index > 0) itemLp.marginStart = (8 * density).toInt()
            item.root.layoutParams = itemLp
            item.savedSignatureImage.setImageBitmap(thumbs[entry.id])
            item.savedSignatureCard.contentDescription = getString(R.string.signature_saved_item_desc, number)
            item.savedSignatureCard.setOnClickListener { onSavedClicked(entry) }
            item.savedSignatureDelete.contentDescription = getString(R.string.signature_saved_delete_desc, number)
            item.savedSignatureDelete.setOnClickListener { confirmDelete(entry) }
            row.addView(item.root)
        }
        renderReplaceHint()
    }

    private fun renderReplaceHint() {
        val b = _binding ?: return
        b.saveReplaceHint.isVisible = b.checkSaveSignature.isChecked && saved.size >= SignatureLibrary.MAX_SIGNATURES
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

        /** Одна фонова черга для всіх операцій з файлами підписів: запис, читання й видалення не перетинаються. */
        private val storage = Executors.newSingleThreadExecutor { r -> Thread(r, "signature-library").apply { isDaemon = true } }
        private val storageDispatcher = storage.asCoroutineDispatcher()

        /** Чи файл узагалі розпізнається як картинка (лише заголовок, без розкодування). */
        private fun isImage(file: File): Boolean = try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            bounds.outWidth > 0 && bounds.outHeight > 0
        } catch (e: Exception) {
            false
        }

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
