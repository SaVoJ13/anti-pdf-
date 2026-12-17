package com.savoj.volumpdf.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.savoj.volumpdf.BuildConfig
import com.savoj.volumpdf.R
import com.savoj.volumpdf.core.ads.AdMobAdsManager
import com.savoj.volumpdf.core.ads.AdsManager
import com.savoj.volumpdf.data.model.SortOrder
import com.savoj.volumpdf.databinding.ActivityMainBinding
import com.savoj.volumpdf.ui.common.SystemEdges
import com.savoj.volumpdf.ui.common.WindowInsetsHelper
import com.savoj.volumpdf.ui.onboarding.OnboardingActivity
import com.savoj.volumpdf.ui.onboarding.OnboardingLogic
import com.savoj.volumpdf.ui.onboarding.OnboardingPreferences
import com.savoj.volumpdf.ui.reader.ReaderActivity
import com.savoj.volumpdf.ui.scanner.ScanDocumentActivity
import kotlinx.coroutines.launch
import com.savoj.volumpdf.util.ErrorMessages

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adsManager: AdsManager
    private var searchMenuItem: MenuItem? = null
    private var selectedHomePage = 0
    /** Ширина ≥ 600 dp → розмітка з NavigationRail (layout-w600dp). Activity сама обробляє поворот, тож перестворюємо її при зміні класу ширини. */
    private var wideLayout = false

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            handleIncomingPdfUri(uri)
        }
    }

    /** Онбординг першого запуску; після нього (або пропуску) запускається згода UMP і реклама. */
    private val onboardingLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        StartActivityForResult()
    ) {
        onboardingPending = false
        startAds()
        updateChecker.checkOnLaunch(updateLauncher)
    }

    private val updateChecker by lazy { com.savoj.volumpdf.ui.update.UpdateChecker(this) { binding.mainContent } }
    private val updateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { updateChecker.onFlowResult(it.resultCode) }

    /** true, поки онбординг на екрані: повторно його не запускаємо (зміна конфігурації, відновлення процесу). */
    private var onboardingPending = false
    private var adsStarted = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wideLayout = resources.configuration.screenWidthDp >= WIDE_LAYOUT_DP
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adsManager = AdMobAdsManager.getInstance(this)

        setSupportActionBar(binding.toolbar)
        applyWindowInsets()

        setupViewPagerAndBottomNav()

        onboardingPending = savedInstanceState?.getBoolean(KEY_ONBOARDING_PENDING) ?: false
        setupAdsLayoutListeners()
        // Порядок: спершу онбординг (лише при першому запуску з іконки), потім згода UMP і реклама.
        // Прапорець читається тут, в основному процесі (не в Application.onCreate).
        val documentIntent = OnboardingLogic.isDocumentIntent(intent?.action, intent?.data != null)
        if (!onboardingPending && OnboardingLogic.shouldShow(OnboardingPreferences(this).shown, documentIntent)
            && savedInstanceState == null
        ) {
            onboardingPending = true
            onboardingLauncher.launch(Intent(this, OnboardingActivity::class.java))
        } else if (!onboardingPending) {
            startAds()
            if (savedInstanceState == null) updateChecker.checkOnLaunch(updateLauncher)
        }

        // Лише перший запуск: recreate() (ширина 600 dp, тема) не має повторно відкривати той самий документ.
        if (savedInstanceState == null) {
            handleIntent(intent)
        }
    }

    override fun onDestroy() {
        updateChecker.release()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_ONBOARDING_PENDING, onboardingPending)
    }

    private var bottomInsetPx = 0
    private var keyboardVisible = false

    /**
     * Поки відкрита клавіатура, банер прибраний (щоб його не натиснули випадково біля поля вводу), а нижня
     * навігація не забирає місце в результатів пошуку. Налаштування без реклами: ховається лише оболонка,
     * сам банер лишається під керуванням core-ads.
     */
    private fun updateKeyboardChrome() {
        binding.bannerHost.visibility =
            if (selectedHomePage == SETTINGS_PAGE || keyboardVisible) View.GONE else View.VISIBLE
        if (binding.bottomNavigation !is com.google.android.material.navigationrail.NavigationRailView) {
            binding.bottomNavigation.visibility = if (keyboardVisible) View.GONE else View.VISIBLE
        }
    }
    private var rightInsetPx = 0

    /** Edge-to-edge: тулбар під рядком стану, вміст і FAB над нижньою навігацією та системною панеллю. */
    private fun applyWindowInsets() {
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val e = SystemEdges.from(insets)
            bottomInsetPx = e.bottom
            rightInsetPx = e.right
            keyboardVisible = insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())
            viewModel.keyboardVisible.value = keyboardVisible
            updateKeyboardChrome()
            binding.mainContent.setPadding(e.left, 0, e.right, e.bottom)
            WindowInsetsHelper.applyAppBarTopInset(binding.appBarLayout, e.top)
            // NavigationRail (≥ 600 dp) стоїть зліва на всю висоту: відступ під рядок стану додаємо вручну.
            if (binding.bottomNavigation is com.google.android.material.navigationrail.NavigationRailView) {
                binding.bottomNavigation.setPadding(0, e.top, 0, 0)
            }
            androidx.core.view.WindowInsetsCompat.CONSUMED
        }
        androidx.core.view.ViewCompat.requestApplyInsets(binding.root)
    }

    private fun startAds() {
        if (adsStarted) return
        adsStarted = true
        adsManager.requestConsentAndInit(this) {
            adsManager.bindAdaptiveBanner(this, binding.bannerContainer)
        }
    }

    private fun setupAdsLayoutListeners() {
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        val data = intent.data
        if ((Intent.ACTION_VIEW == action || Intent.ACTION_EDIT == action) && data != null) {
            handleIncomingPdfUri(data)
        }
    }

    private fun handleIncomingPdfUri(uri: Uri) {
        viewModel.onDocumentSelected(this, uri) { doc, openedAsNew ->
            openReader(doc.uri, doc.title, openedAsNew)
        }
    }

    private fun openReader(uriString: String, title: String, openedAsNew: Boolean) {
        val readerIntent = Intent(this, ReaderActivity::class.java).apply {
            data = Uri.parse(uriString)
            putExtra(ReaderActivity.EXTRA_DOCUMENT_TITLE, title)
            putExtra(ReaderActivity.EXTRA_OPENED_AS_NEW, openedAsNew)
        }
        startActivity(readerIntent)
    }

    fun launchSafOpenDocument() {
        openDocumentLauncher.launch(arrayOf("application/pdf"))
    }

    fun createNewBlankDocumentAndOpen() {
        lifecycleScope.launch {
            try {
                val file = com.savoj.volumpdf.util.DocumentCreationHelper.createBlankDocument(this@MainActivity)
                com.savoj.volumpdf.util.DocumentCreationHelper.openNewDocument(this@MainActivity, file)
            } catch (e: Exception) {
                ErrorMessages.report("MainActivity", e)
                Toast.makeText(this@MainActivity, ErrorMessages.forFailure(e, R.string.err_create_pdf).resolve(this@MainActivity), Toast.LENGTH_LONG).show()
            }
        }
    }

    fun resetLibraryFilters() {
        viewModel.resetLibraryFilters()
        val searchView = searchMenuItem?.actionView as? SearchView
        searchView?.setQuery("", false)
        searchMenuItem?.collapseActionView()
        invalidateOptionsMenu()
    }

    /** Нижня панель (телефон) або бічна NavigationRail (ширина ≥ 600 dp): обидві — NavigationBarView. */
    private val navigation: com.google.android.material.navigation.NavigationBarView
        get() = binding.bottomNavigation as com.google.android.material.navigation.NavigationBarView

    private fun setupViewPagerAndBottomNav() {
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 3

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    0 -> RecentsFragment.newInstance()
                    1 -> ToolsFragment.newInstance()
                    else -> SettingsFragment.newInstance()
                }
            }
        }

        navigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_library -> {
                    if (binding.viewPager.currentItem != 0) {
                        binding.viewPager.setCurrentItem(0, true)
                    }
                    true
                }
                R.id.nav_tools -> {
                    if (binding.viewPager.currentItem != 1) {
                        binding.viewPager.setCurrentItem(1, true)
                    }
                    true
                }
                R.id.nav_settings -> {
                    if (binding.viewPager.currentItem != 2) {
                        binding.viewPager.setCurrentItem(2, true)
                    }
                    true
                }
                else -> false
            }
        }

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                selectedHomePage = position
                // Пошук належить лише бібліотеці: на інших вкладках поле закрите, запит стертий.
                if (position != 0) {
                    viewModel.setSearchQuery("")
                }
                val targetNavId = when (position) {
                    0 -> R.id.nav_library
                    1 -> R.id.nav_tools
                    else -> R.id.nav_settings
                }
                if (navigation.selectedItemId != targetNavId) {
                    navigation.selectedItemId = targetNavId
                }
                binding.toolbar.setTitle(
                    when (position) {
                        0 -> R.string.app_name
                        1 -> R.string.tab_tools
                        else -> R.string.tab_settings
                    }
)
                updateKeyboardChrome()
                invalidateOptionsMenu()
            }
        })
    }

    // Activity сама обробляє зміну конфігурації (manifest configChanges): при перетині 600 dp перестворюємо її,
    // щоб підхопити розмітку з NavigationRail (або повернути нижню навігацію).
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        if ((newConfig.screenWidthDp >= WIDE_LAYOUT_DP) != wideLayout) {
            recreate()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        val searchItem = menu.findItem(R.id.action_search)
        searchMenuItem = searchItem
        val searchView = searchItem?.actionView as? SearchView
        searchView?.queryHint = getString(R.string.search_hint)
        // Після перестворення екрана (поворот) активний пошук лишається видимим, а не тихо фільтрує список.
        val activeQuery = viewModel.searchQuery.value
        if (activeQuery.isNotBlank()) {
            searchItem?.expandActionView()
            searchView?.setQuery(activeQuery, false)
        }
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (!newText.isNullOrEmpty()) {
                    viewModel.setSearchQuery(newText)
                } else {
                    // Порожній текст надсилає й перебудова меню (поворот, зміна вкладки), коли старе поле
                    // згортається. Запит стираємо лише тоді, коли це поле лишилося чинним, тобто це дія людини.
                    binding.toolbar.post {
                        if (searchMenuItem === searchItem && !isDestroyed && !isChangingConfigurations) {
                            viewModel.setSearchQuery(searchView.query?.toString().orEmpty())
                        }
                    }
                }
                return true
            }
        })

        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        super.onPrepareOptionsMenu(menu)
        val showLibraryActions = HomeLogic.toolbarState(selectedHomePage).showLibraryActions
        menu.findItem(R.id.action_search)?.isVisible = showLibraryActions
        menu.findItem(R.id.action_filter_sort)?.isVisible = showLibraryActions
        // М11: стан «Фільтр і порядок» відновлюється з ViewModel (меню перебудовується при recreate).
        menu.findItem(R.id.action_filter_favorites)?.isChecked = viewModel.favoritesOnly.value
        when (viewModel.sortOrder.value) {
            SortOrder.DATE_DESC -> menu.findItem(R.id.sort_by_date)?.isChecked = true
            SortOrder.NAME_ASC -> menu.findItem(R.id.sort_by_name)?.isChecked = true
            SortOrder.SIZE_DESC -> menu.findItem(R.id.sort_by_size)?.isChecked = true
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter_favorites -> {
                item.isChecked = viewModel.toggleFavoritesFilter()
                true
            }
            R.id.sort_by_date -> {
                item.isChecked = true
                viewModel.setSortOrder(SortOrder.DATE_DESC)
                true
            }
            R.id.sort_by_name -> {
                item.isChecked = true
                viewModel.setSortOrder(SortOrder.NAME_ASC)
                true
            }
            R.id.sort_by_size -> {
                item.isChecked = true
                viewModel.setSortOrder(SortOrder.SIZE_DESC)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /** «Налаштування конфіденційності» (UMP) викликаються з вкладки «Налаштування». */
    fun showPrivacyOptions() {
        adsManager.showPrivacyOptionsForm(this) {
            adsManager.bindAdaptiveBanner(this, binding.bannerContainer)
        }
    }

    fun openPrivacyPolicy() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)))
        } catch (_: Exception) {
            Toast.makeText(this, R.string.privacy_policy_open_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private companion object {
        const val SETTINGS_PAGE = 2
        const val WIDE_LAYOUT_DP = 600
        const val KEY_ONBOARDING_PENDING = "onboarding_pending"
    }

    fun showClearHistoryConfirmationDialog() {
        val hasFavorites = viewModel.recentDocuments.value.any { it.isFavorite }
        val dialogView = layoutInflater.inflate(R.layout.dialog_clear_history, null)
        val cbKeepFavorites = dialogView.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.cbKeepFavorites)
        cbKeepFavorites.visibility = if (hasFavorites) View.VISIBLE else View.GONE
        cbKeepFavorites.isChecked = true

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_clear_history_title)
            .setView(dialogView)
            .setPositiveButton(R.string.action_clear_all) { _, _ ->
                val keepFav = hasFavorites && cbKeepFavorites.isChecked
                viewModel.clearHistory(keepFavorites = keepFav)
                com.savoj.volumpdf.util.PdfThumbnailLoader.clearCache()
                Toast.makeText(this, R.string.history_cleared_message, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}
