package com.savoj.volumpdf.ui.update

import android.app.Activity
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.material.snackbar.Snackbar
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.savoj.volumpdf.R

/**
 * Перевірка оновлення через Google Play In-App Updates (гнучкий тип: користувач може відкласти).
 * Запит іде до служби Google Play на пристрої, не до наших серверів. Будь-яка помилка (немає Play,
 * застосунок встановлено не з Play, немає мережі) мовчки ігнорується.
 */
class UpdateChecker(private val activity: Activity, private val anchor: () -> View) {

    private val manager: AppUpdateManager by lazy { AppUpdateManagerFactory.create(activity) }
    private val prefs = UpdatePreferences(activity)
    private var offeredVersionCode = 0
    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) showRestart()
    }

    /** Системний екран пропозиції повертає результат сюди (Activity.RESULT_OK = користувач погодився). */
    fun onFlowResult(resultCode: Int) {
        if (resultCode != Activity.RESULT_OK && offeredVersionCode != 0) {
            prefs.declinedVersionCode = offeredVersionCode
        }
    }

    fun checkOnLaunch(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val now = System.currentTimeMillis()
        if (!UpdateLogic.shouldCheck(now, prefs.lastCheckMs)) return
        try {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                prefs.lastCheckMs = now
                val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                val allowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    showRestart()
                } else if (UpdateLogic.shouldOffer(available, allowed, info.availableVersionCode(), prefs.declinedVersionCode)) {
                    offeredVersionCode = info.availableVersionCode()
                    manager.registerListener(listener)
                    manager.startUpdateFlowForResult(
                        info, launcher, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
                    )
                }
            }
        } catch (_: Exception) {
            // Без Google Play перевірка просто не відбувається.
        }
    }

    fun release() {
        try {
            manager.unregisterListener(listener)
        } catch (_: Exception) {
        }
    }

    private fun showRestart() {
        if (activity.isFinishing || activity.isDestroyed) return
        Snackbar.make(anchor(), R.string.update_downloaded, Snackbar.LENGTH_INDEFINITE)
            .setAction(R.string.update_restart) { manager.completeUpdate() }
            .show()
    }
}
