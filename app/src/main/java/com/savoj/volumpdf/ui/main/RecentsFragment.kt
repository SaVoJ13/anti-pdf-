package com.savoj.volumpdf.ui.main

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.flow.combine
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.savoj.volumpdf.R
import com.savoj.volumpdf.data.db.RecentDocument
import com.savoj.volumpdf.databinding.FragmentRecentsBinding
import com.savoj.volumpdf.ui.reader.ReaderActivity
import com.savoj.volumpdf.ui.reader.ReadingProgressLogic
import com.savoj.volumpdf.util.PdfThumbnailLoader
import com.savoj.volumpdf.util.SafUtils
import kotlinx.coroutines.launch
import java.text.NumberFormat

class RecentsFragment : Fragment() {

    private var _binding: FragmentRecentsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var adapter: RecentsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupHeaderPlacement()

        binding.btnQuickOpen.setOnClickListener { (activity as? MainActivity)?.launchSafOpenDocument() }
        binding.btnQuickScan.setOnClickListener {
            com.savoj.volumpdf.ui.scanner.ScanDocumentActivity.start(requireContext())
        }
        binding.btnQuickBlank.setOnClickListener { (activity as? MainActivity)?.createNewBlankDocumentAndOpen() }
        setupFilterChips()
        binding.btnEmptyCreate.setOnClickListener {
            (activity as? MainActivity)?.createNewBlankDocumentAndOpen()
        }
        binding.btnClearSearch.setOnClickListener {
            (activity as? MainActivity)?.resetLibraryFilters()
        }
        binding.btnClearHistory.setOnClickListener {
            (activity as? MainActivity)?.showClearHistoryConfirmationDialog()
        }
    }

    /** На низькому екрані або з великим шрифтом плитки й чіпи прокручуються разом зі списком, а не закріплені. */
    private fun placeHeader(listEmpty: Boolean) {
        val b = _binding ?: return
        val config = resources.configuration
        val largeFont = config.fontScale >= LARGE_FONT_SCALE
        val scrolls = config.screenHeightDp < SHORT_SCREEN_DP || largeFont
        val root = b.root as ViewGroup
        val content = b.cardContinueReading.parent as ViewGroup
        val target = when {
            !scrolls -> root
            listEmpty -> b.layoutEmptyContent
            else -> content
        }
        if (b.layoutQuickStart.parent !== target) {
            listOf(root, content, b.layoutEmptyContent).forEach {
                it.removeView(b.layoutQuickStart)
                it.removeView(b.scrollFilterChips)
            }
            target.addView(b.layoutQuickStart, 0)
            target.addView(b.scrollFilterChips, 1)
        }
        // У прокручуваному вмісті бічні відступи вже є.
        val density = resources.displayMetrics.density
        val side = if (scrolls) 0 else (16 * density).toInt()
        b.layoutQuickStart.setPadding(side, if (scrolls) 0 else side, side, if (scrolls) (8 * density).toInt() else 0)
        b.scrollFilterChips.setPadding(side, b.scrollFilterChips.paddingTop, side, b.scrollFilterChips.paddingBottom)
        if (largeFont) {
            // Великий шрифт: плитки одна під одною, щоб слова не рвалися посередині.
            b.layoutQuickStart.orientation = LinearLayout.VERTICAL
            listOf(b.btnQuickOpen, b.btnQuickScan, b.btnQuickBlank).forEach { button ->
                val lp = button.layoutParams as LinearLayout.LayoutParams
                lp.width = LinearLayout.LayoutParams.MATCH_PARENT
                lp.weight = 0f
                lp.marginStart = 0
                button.layoutParams = lp
                button.iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
                button.minHeight = (48 * density).toInt()
                button.minimumHeight = (48 * density).toInt()
            }
        }
    }

    /** Під час пошуку й набору тексту плитки швидкого старту поступаються місцем результатам. */
    private fun setupHeaderPlacement() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.keyboardVisible, viewModel.searchQuery) { keyboard, query -> keyboard || query.isNotBlank() }
                    .collect { searching -> binding.layoutQuickStart.isVisible = !searching }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        placeHeader(viewModel.recentDocuments.value.isEmpty())
    }

    /** Чіпи «Усі / Обрані / Сортування» — ті самі стани ViewModel, що й меню фільтра на тулбарі. */
    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener {
            if (viewModel.favoritesOnly.value) viewModel.toggleFavoritesFilter()
        }
        binding.chipFavorites.setOnClickListener {
            if (!viewModel.favoritesOnly.value) viewModel.toggleFavoritesFilter()
        }
        binding.chipSort.setOnClickListener { anchor ->
            val popup = androidx.appcompat.widget.PopupMenu(requireContext(), anchor)
            popup.menu.add(0, 1, 0, R.string.sort_date_desc)
            popup.menu.add(0, 2, 1, R.string.sort_name_asc)
            popup.menu.add(0, 3, 2, R.string.sort_size_desc)
            popup.setOnMenuItemClickListener { item ->
                viewModel.setSortOrder(
                    when (item.itemId) {
                        2 -> com.savoj.volumpdf.data.model.SortOrder.NAME_ASC
                        3 -> com.savoj.volumpdf.data.model.SortOrder.SIZE_DESC
                        else -> com.savoj.volumpdf.data.model.SortOrder.DATE_DESC
                    }
                )
                true
            }
            popup.show()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.favoritesOnly.collect { fav ->
                        binding.chipAll.isChecked = !fav
                        binding.chipFavorites.isChecked = fav
                    }
                }
                launch {
                    viewModel.sortOrder.collect { order ->
                        binding.chipSort.setText(
                            when (order) {
                                com.savoj.volumpdf.data.model.SortOrder.NAME_ASC -> R.string.sort_name_asc
                                com.savoj.volumpdf.data.model.SortOrder.SIZE_DESC -> R.string.sort_size_desc
                                else -> R.string.sort_date_desc
                            }
                        )
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = RecentsAdapter(
            scope = viewLifecycleOwner.lifecycleScope,
            onItemClicked = { doc ->
                openDocumentInReader(doc.uri, doc.title)
            },
            onFavoriteToggled = { doc ->
                viewModel.toggleFavorite(doc.uri)
            },
            onShareClicked = { doc ->
                shareDocument(doc.uri)
            },
            onDetailsClicked = { doc ->
                showDocumentDetails(doc)
            },
            onDeleteClicked = { doc ->
                viewModel.deleteDocument(doc.uri)
            }
        )

        com.savoj.volumpdf.ui.common.AdaptiveGrid.attach(
            binding.recyclerViewRecents,
            com.savoj.volumpdf.ui.common.AdaptiveLayoutLogic.LIST_ITEM_MIN_DP,
            com.savoj.volumpdf.ui.common.AdaptiveLayoutLogic.LIST_MAX_COLUMNS,
            gapDp = 12
        )
        binding.recyclerViewRecents.adapter = adapter
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recentDocuments.collect { documents ->
                    adapter.submitList(documents)
                    val isEmpty = documents.isEmpty()
                    placeHeader(isEmpty)
                    val hasSearch = viewModel.searchQuery.value.isNotBlank()

                    binding.layoutEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.scrollLibraryContent.visibility = if (isEmpty) View.GONE else View.VISIBLE
                    if (!isEmpty) binding.scrollFilterChips.visibility = View.VISIBLE

                    if (!isEmpty) {
                        binding.tvSectionRecentsCount.text = NumberFormat.getIntegerInstance()
                            .format(documents.size.toLong())
                        val continueDoc = if (!hasSearch) {
                            documents.maxByOrNull { it.lastOpenedTimestamp }
                        } else {
                            null
                        }
                        bindContinueReadingCard(continueDoc)
                    } else {
                        val state = HomeLogic.emptyState(
                            hasSearch = hasSearch,
                            favoritesOnly = viewModel.favoritesOnly.value
                        )
                        when (state) {
                            HomeLogic.EmptyState.LIBRARY_EMPTY -> {
                                binding.ivEmptyIcon.setImageResource(R.drawable.ic_empty_recents)
                                binding.tvEmptyTitle.setText(R.string.empty_recents_title)
                                binding.tvEmptyDesc.setText(R.string.empty_recents_desc)
                                binding.btnClearSearch.setText(R.string.action_show_all_documents)
                            }
                            HomeLogic.EmptyState.SEARCH_NO_RESULTS -> {
                                binding.ivEmptyIcon.setImageResource(R.drawable.ic_search)
                                binding.tvEmptyTitle.setText(R.string.empty_search_title)
                                binding.tvEmptyDesc.setText(R.string.empty_search_desc)
                                binding.btnClearSearch.setText(R.string.action_clear_search)
                            }
                            HomeLogic.EmptyState.FAVORITES_NO_RESULTS -> {
                                binding.ivEmptyIcon.setImageResource(R.drawable.ic_star_outline)
                                binding.tvEmptyTitle.setText(R.string.empty_favorites_title)
                                binding.tvEmptyDesc.setText(R.string.empty_favorites_desc)
                                binding.btnClearSearch.setText(R.string.action_show_all_documents)
                            }
                        }
                        binding.scrollFilterChips.visibility = if (state == HomeLogic.EmptyState.LIBRARY_EMPTY) View.GONE else View.VISIBLE
                        val buttons = HomeLogic.emptyStateButtons(state)
                        binding.btnEmptyCreate.visibility = if (buttons.create) View.VISIBLE else View.GONE
                        binding.btnClearSearch.visibility = if (buttons.reset) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    private fun bindContinueReadingCard(doc: RecentDocument?) {
        if (doc == null) {
            binding.cardContinueReading.visibility = View.GONE
            return
        }
        binding.cardContinueReading.visibility = View.VISIBLE
        binding.tvContinueTitle.text = doc.title

        val context = requireContext()
        val totalPages = doc.pageCount.coerceAtLeast(1)
        val current1Based = (doc.lastPageRead + 1).coerceIn(1, totalPages)
        val percent = ReadingProgressLogic.progressPercent(
            lastPageRead = doc.lastPageRead,
            pageCount = totalPages,
            alwaysShowFirstPage = true
        )

        val pageLabel = if (doc.pageCount > 0) {
            context.getString(R.string.document_page_progress, current1Based, doc.pageCount) + " • $percent%"
        } else {
            SafUtils.formatTimestamp(doc.lastOpenedTimestamp)
        }
        binding.tvContinuePageInfo.text = pageLabel
        binding.tvContinueBadge.text = if (doc.pageCount > 0) {
            context.getString(R.string.continue_badge, current1Based, doc.pageCount)
        } else {
            context.getString(R.string.continue_reading_title)
        }
        binding.progressContinueReading.progress = percent

        PdfThumbnailLoader.bindThumbnail(
            context = context,
            scope = viewLifecycleOwner.lifecycleScope,
            imageView = binding.ivContinueThumbnail,
            uriString = doc.uri,
            pageIndex = doc.lastPageRead.coerceAtLeast(0),
            targetWidthPx = 180
        )

        val openAction = View.OnClickListener {
            openDocumentInReader(doc.uri, doc.title)
        }
        binding.cardContinueReading.setOnClickListener(openAction)
    }

    private fun openDocumentInReader(uriString: String, title: String) {
        val intent = Intent(requireContext(), ReaderActivity::class.java).apply {
            data = Uri.parse(uriString)
            putExtra(ReaderActivity.EXTRA_DOCUMENT_TITLE, title)
        }
        startActivity(intent)
    }

    private fun shareDocument(uriString: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, Uri.parse(uriString))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.action_share)))
    }

    private fun showDocumentDetails(doc: RecentDocument) {
        val sb = StringBuilder()
            .append(getString(R.string.details_title, doc.title)).append("\n\n")
            .append(getString(R.string.details_pages, doc.pageCount)).append("\n")
        if (doc.pageCount > 0 && doc.lastPageRead > 0) {
            val displayPage = (doc.lastPageRead + 1).coerceIn(1, doc.pageCount)
            sb.append(getString(R.string.document_page_progress, displayPage, doc.pageCount)).append("\n")
        }
        val message = sb
            .append(getString(R.string.details_size, SafUtils.formatFileSize(doc.fileSizeBytes))).append("\n")
            .append(getString(R.string.details_last_opened, SafUtils.formatTimestamp(doc.lastOpenedTimestamp))).append("\n\n")
            .append(getString(R.string.details_uri, doc.uri))
            .toString()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_details_title)
            .setMessage(message)
            .setPositiveButton(R.string.action_ok, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val SHORT_SCREEN_DP = 480
        private const val LARGE_FONT_SCALE = 1.3f

        fun newInstance() = RecentsFragment()
    }
}
