package com.savoj.volumpdf.ui.update

/**
 * Чиста логіка перевірки оновлень Google Play (без Android-залежностей, перевіряється JVM-тестами).
 * Перевірка: не частіше ніж раз на добу; відхилену користувачем версію більше не пропонуємо.
 */
object UpdateLogic {
    const val CHECK_INTERVAL_MS: Long = 24L * 60 * 60 * 1000

    /** Чи час питати Google Play. Годинник, що пішов назад, трактуємо як «час настав». */
    fun shouldCheck(nowMs: Long, lastCheckMs: Long): Boolean =
        lastCheckMs <= 0L || nowMs < lastCheckMs || nowMs - lastCheckMs >= CHECK_INTERVAL_MS

    /**
     * Чи пропонувати встановити: оновлення доступне, дозволено гнучкий тип,
     * і користувач ще не відмовлявся саме від цієї версії.
     */
    fun shouldOffer(
        updateAvailable: Boolean,
        flexibleAllowed: Boolean,
        availableVersionCode: Int,
        declinedVersionCode: Int,
    ): Boolean = updateAvailable && flexibleAllowed && availableVersionCode != declinedVersionCode
}
