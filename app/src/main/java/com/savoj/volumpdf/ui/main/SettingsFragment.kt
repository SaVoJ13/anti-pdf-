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

        // Тема: 1-таповий сегментований перемикач. Початковий стан ставимо ДО слухача, щоб не викликати recreate().
        binding.themeToggleGroup.check(buttonFor(prefs.themeMode))
        binding.themeToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = modeFor(checkedId)
            if (mode == prefs.themeMode) return@addOnButtonCheckedListener
            prefs.themeMode = mode
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        }

        binding.rowClearHistory.setOnClickListener { host.showClearHistoryConfirmationDialog() }
        binding.rowPrivacyPolicy.setOnClickListener { host.openPrivacyPolicy() }
        binding.rowPrivacySettings.setOnClickListener { host.showPrivacyOptions() }
        binding.rowLicenses.setOnClickListener { LicensesDialogHelper.showLicensesDialog(host) }
        binding.rowVersion.text = getString(R.string.settings_version, BuildConfig.VERSION_NAME)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.hasAnyRecentDocuments.collect { hasDocs ->
                    binding.rowClearHistory.isEnabled = hasDocs
                    binding.rowClearHistory.alpha = if (hasDocs) 1f else 0.38f
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // «Налаштування конфіденційності» показуємо лише коли UMP цього вимагає (стан може з'явитися після старту).
        binding.rowPrivacySettings.visibility =
            if (AdMobAdsManager.getInstance(requireContext()).isPrivacyOptionsRequired()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun buttonFor(mode: ThemeMode): Int = when (mode) {
        ThemeMode.SYSTEM -> R.id.themeSystem
        ThemeMode.LIGHT -> R.id.themeLight
        ThemeMode.DARK -> R.id.themeDark
    }

    private fun modeFor(buttonId: Int): ThemeMode = when (buttonId) {
        R.id.themeLight -> ThemeMode.LIGHT
        R.id.themeDark -> ThemeMode.DARK
        else -> ThemeMode.SYSTEM
    }

    companion object {
        fun newInstance() = SettingsFragment()
    }
}
