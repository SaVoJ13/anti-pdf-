package com.savoj.volumpdf.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.savoj.volumpdf.BuildConfig
import com.savoj.volumpdf.R
import com.savoj.volumpdf.core.ads.AdMobAdsManager
import com.savoj.volumpdf.databinding.FragmentSettingsBinding
import com.savoj.volumpdf.databinding.ItemSettingsRowBinding
import com.savoj.volumpdf.ui.common.AppearancePreferences
import com.savoj.volumpdf.ui.common.LicensesDialogHelper
import com.savoj.volumpdf.ui.common.ThemeMode
import kotlinx.coroutines.launch

/**
 * Вкладка «Налаштування» (R-2): тема, історія, приватність, про застосунок.
 * Усі дії раніше були в меню «⋮» головного екрана; логіка та діалоги ті самі.
 * Без реклами: банер на цій вкладці ховає MainActivity.
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = requireActivity() as MainActivity
        val prefs = AppearancePreferences(requireContext())

        // Тема: 1-таповий сегментований перемикач із трьох окремих кнопок (кожна повністю заокруглена).
        val segments = mapOf(
            ThemeMode.SYSTEM to binding.themeSystem,
            ThemeMode.LIGHT to binding.themeLight,
            ThemeMode.DARK to binding.themeDark
        )
        fun showSelected(mode: ThemeMode) = segments.forEach { (m, button) -> button.isChecked = (m == mode) }
        showSelected(prefs.themeMode)
        // Великий шрифт: три варіанти в ряд обрізаються до «Сис / Сві / Те», тому один під одним.
        if (resources.configuration.fontScale >= 1.3f) {
            binding.themeSegments.orientation = android.widget.LinearLayout.VERTICAL
            binding.themeSegments.setBackgroundResource(R.drawable.bg_settings_segments_vertical)
            segments.values.forEach { button ->
                val lp = button.layoutParams as android.widget.LinearLayout.LayoutParams
                lp.width = android.widget.LinearLayout.LayoutParams.MATCH_PARENT
                lp.weight = 0f
                button.layoutParams = lp
                button.cornerRadius = (20 * resources.displayMetrics.density).toInt()
            }
        }
        segments.forEach { (mode, button) ->
            button.setOnClickListener {
                showSelected(mode)
                if (mode != prefs.themeMode) {
                    prefs.themeMode = mode
                    AppCompatDelegate.setDefaultNightMode(mode.nightMode)
                }
            }
        }

        setupRow(binding.rowClearHistory, R.drawable.ic_history, R.string.action_clear_history, R.string.settings_clear_history_subtitle) {
            host.showClearHistoryConfirmationDialog()
        }
        setupRow(binding.rowPrivacySettings, R.drawable.ic_tune, R.string.action_privacy_settings) { host.showPrivacyOptions() }
        setupRow(binding.rowPrivacyPolicy, R.drawable.ic_shield, R.string.action_privacy_policy) { host.openPrivacyPolicy() }
        // Повторний показ онбордингу: звичайний startActivity без очікування результату, тож UMP і реклама не перезапускаються.
        setupRow(binding.rowOnboarding, R.drawable.ic_menu_book, R.string.settings_onboarding) {
            startActivity(android.content.Intent(host, com.savoj.volumpdf.ui.onboarding.OnboardingActivity::class.java))
        }
        setupRow(binding.rowLicenses, R.drawable.ic_description, R.string.action_licenses) {
            LicensesDialogHelper.showLicensesDialog(host)
        }
        // Версія: лише інформація (без шеврона й дотику), без тверджень на кшталт «Up to date».
        setupRow(binding.rowVersion, R.drawable.ic_info, null, null, null)
        binding.rowVersion.rowTitle.text = getString(R.string.settings_version, BuildConfig.VERSION_NAME)
        binding.rowVersion.rowChevron.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.hasAnyRecentDocuments.collect { hasDocs ->
                    binding.rowClearHistory.root.isEnabled = hasDocs
                    binding.rowClearHistory.root.alpha = if (hasDocs) 1f else 0.38f
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // «Налаштування конфіденційності» показуємо лише коли UMP цього вимагає (стан може з'явитися після старту).
        val showUmp = AdMobAdsManager.getInstance(requireContext()).isPrivacyOptionsRequired()
        binding.rowPrivacySettings.root.visibility = if (showUmp) View.VISIBLE else View.GONE
        binding.dividerPrivacy.visibility = if (showUmp) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    /** Налаштовує рядок-дію: іконка, назва, підзаголовок і роль «кнопка» для TalkBack. */
    private fun setupRow(
        row: ItemSettingsRowBinding,
        @androidx.annotation.DrawableRes icon: Int,
        @androidx.annotation.StringRes title: Int?,
        @androidx.annotation.StringRes subtitle: Int? = null,
        onClick: (() -> Unit)?
    ) {
        row.rowIcon.setImageResource(icon)
        if (title != null) row.rowTitle.setText(title)
        if (subtitle != null) {
            row.rowSubtitle.setText(subtitle)
            row.rowSubtitle.visibility = View.VISIBLE
        }
        if (onClick == null) {
            row.root.isClickable = false
            row.root.isFocusable = false
            row.root.background = null
            return
        }
        row.root.setOnClickListener { onClick() }
        androidx.core.view.ViewCompat.setAccessibilityDelegate(row.root, object : androidx.core.view.AccessibilityDelegateCompat() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: androidx.core.view.accessibility.AccessibilityNodeInfoCompat) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.className = android.widget.Button::class.java.name
            }
        })
    }

    companion object {
        fun newInstance() = SettingsFragment()
    }
}
