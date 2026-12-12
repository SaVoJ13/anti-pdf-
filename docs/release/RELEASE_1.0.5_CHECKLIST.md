# Випуск 1.0.5 (код 6, production): чекліст перевірки й завантаження

> Гілка `release/1.0.5` від `main` `a57db19`. Агент «Android і реклама», 2026-12-12, за шаблоном `RC_CHECKLIST_TEMPLATE.md` (розд. A, B, C, P).
> У Play Console і AdMob агент нічого не вносив. `admob.properties` і `keystore.properties` агент не відкривав, не друкував і не комітив; жодного ID у документі немає.
> **Чому випуск:** у 1.0.4 банера й повноекранної реклами не було: обидва блоки AdMob створено з типом показу «Ставки на партнерських аукціонах» (банер ще й з форматом «Міжсторінкове»), запит повертав NO_FILL / HTTP 403 (діагностика 2026-12-12). Власник створив нові блоки типу «Стандартний» і вписав їх ID у `admob.properties`. Код 1.0.5 додає два виправлення й один запобіжник збірки.

## A. Автоматичне (агент)
1. **Версія:** `app/build.gradle.kts:33-34` — `versionCode = 6`, `versionName = "1.0.5"` (було 5 / 1.0.4). `applicationId` без змін.
2. **Код:**
   - `core-ads/.../AdMobAdsManager.kt` `onPrivacyOptionsClosed` (+ виклик у `showPrivacyOptionsForm`): після закриття форми, якщо `canRequestAds()` = true, викликається `initializeMobileAds` (почнеться попереднє завантаження повноекранної реклами без перезапуску).
   - Той самий файл, `destroyBannersIn(container)` + виклики в `bindAdaptiveBanner` і `onAdFailedToLoad`: `AdView`, що лежить у **тому самому контейнері**, знищується (`destroy()`) при перев'язці й коли згоду відкликано. Стану між екранами немає: `MainActivity` лишається в стеку під `ToolsActivity`, і її банер з іншого екрана не чіпається. (Перша редакція мала один глобальний `currentBanner` — дефект, знайдений QA 2026-12-12; виправлено `0322db6`.)
   - `buildSrc/.../AdmobIdPolicy.java` `readProduction`: production-збірка падає, якщо ID банера дорівнює ID міжсторінкового блока (порівняння без виведення значень; повідомлення без ID).
3. **Тести й lint** (JDK 21 `jbr-21.0.11`, `--max-workers=2 --rerun-tasks`, числа з XML; формат тестів/збоїв/помилок/пропущено): buildSrc 9/0/0/0 (було 8; новий `productionFailsWhenBannerAndInterstitialIdsAreEqual`); core-ads 13/0/0/0 (було 9; 4 нових: ініціалізація після згоди, без згоди не ініціалізується, `destroyBannersIn` знищує лише `AdView` свого контейнера, ігнорує не-`AdView`); app 525/0/0/0; core-pdf 137/0/0/1; lint 0 errors / 0 fatal / 137 warnings; `assembleDebug` — `BUILD SUCCESSFUL`, мітки «тестовий».
4. **Production-AAB** (перезібрано після виправлення QA, коміт `0322db6`; повторно: app 525/0/0/0, core-pdf 137/0/0/1, core-ads 13/0/0/0, lint 0/0/137, `BUILD SUCCESSFUL` за 6 хв 11 с) (`.\gradlew.bat :app:bundleRelease -Pproduction=true --max-workers=2`): `BUILD SUCCESSFUL` за 6 хв 42 с; у лозі `AdMob: ID блоків release OK (бойовий)` і `AdMob: маніфест release OK (бойовий Application ID)`. R8 пройшов.
5. **Файли** (поза репозиторієм): `C:\Users\cocro\AndroidStudioProjects\anti-pdf-releases\1.0.5\app-release.aab`, 16 426 116 байтів, SHA-256 `fc9775d46e760451c7553317d98dad972d47ac9e3830b0d36d89d48159f0fb8c`; `jarsigner -verify` → `jar verified.`. `mapping-1.0.5-6.txt`, 58 793 528 байт, SHA-256 `0b3b3f716526eb97ed4fdb56a0e191ee5ef16e4fd17b0a4acc8dcb32314dd27b` (локальна копія; Play бере mapping з AAB сам).
6. **Тестовий видавець `3940256099942544`:** у `base/manifest/AndroidManifest.xml` **0**, у `base/dex/classes.dex` **0** (порахована лише кількість). Маніфест AAB: рядок `1.0.5` є, `debuggable` немає. `versionCode 6` у protobuf-маніфесті AAB окремо не декодовано — НЕ ПЕРЕВІРЕНО (береться з `build.gradle.kts`).
7. Дозволи, Data safety, нові залежності — без змін (лише `INTERNET`).

## B. На телефоні (QA-копія `com.savoj.volumpdf.anti.adsqa`, debug, тестові ID)
> **ПРОЙДЕНО 2026-12-12** Власником на S24 Ultra (`RZCX326349A`), агент знімав logcat. Пункти 1–4 — на копії з `932de59`, пункти 1–5 повторено на копії з `0322db6` (`anti-pdf-adsqa-1.0.5-r2.apk`, SHA-256 `54aeaf9734b52a344686346a3ad89911cb081a4321f22dfed8fdb47ed5e90a59`). Копія зібрана з тимчасовим з тимчасовим `applicationIdSuffix ".adsqa"` (у файлі відкочено, `git diff` порожній), `aapt2`: package `...anti.adsqa`, 6 / 1.0.5; `C:\Users\cocro\AndroidStudioProjects\qa-apks\anti-pdf-adsqa-1.0.5.apk`, SHA-256 `747992c9bb708aa7b22f397864109ebeb60065caee77024b15c7a93d40555578`.

| Пункт | Результат |
|---|---|
| 1. Банер «Тестове оголошення» у бібліотеці | ок (скриншот, тестова реклама Google) |
| 2. Відмова у згоді через «Налаштування конфіденційності» → банер зникає | ок (перші вибір згоди Власник дав випадково, тому відмову зроблено через меню) |
| 3. Згода через «Налаштування конфіденційності» → банер з'являється **без перезапуску** | ок; у logcat після згоди — запит `format=411x64_as`, без `Ad failed`/403 |
| 4. Банер у «Інструментах» | ок |
| 5. Відкрити конкретний інструмент (`ToolsActivity`) → «назад» у бібліотеку: банер у бібліотеці лишається (не порожня смуга); на екрані інструмента банер є | ок (на копії `0322db6`, після виправлення QA; перша копія цього сценарію не охоплювала) |

**Обмеження перевірки:** SDK у цій копії вже був ініціалізований першим (випадковим) вибором згоди, тому гілку «`initializeMobileAds` після відмови» на телефоні в чистому вигляді не відтворено; її доводять юніт-тести (`afterPrivacyOptionsWithConsentSdkIsInitializedWithoutRestart`). Повноекранну рекламу на телефоні не перевіряли — НЕ ПЕРЕВІРЕНО.
**Після перевірки:** `adb -s RZCX326349A shell pm uninstall --user 0 com.savoj.volumpdf.anti.adsqa` → `Success`; `pm list packages` показує лише `com.savoj.volumpdf.anti`. Профіль 150/95: `SecurityException` з `adb shell` — НЕ ПЕРЕВІРЕНО.

## C. Завантаження в Play (Власник; по одному кроку)
1. Production → «Створити версію» → AAB з A п. 5; Play має показати **6 (1.0.5)** без скарг на підпис.
2. Перевірити, що mapping з'явився (App bundle explorer → версія 6). Записати «mapping у Play: так/ні».
3. Вставити примітки з `docs/store/RELEASE_NOTES_1.0.5.md` (5 мов, довжини uk 154, en-US 140, de-DE 160, ru-RU 155, es-ES 147).
4. Записати час надсилання й статус.
5. Після публікації: оновити з Play до 1.0.5, банер у бібліотеці й «Інструментах» (на вашому телефоні з написом «Тестове оголошення», бо пристрій тестовий). **По рекламі не клікати.** Якщо банера немає ще 24–48 год — перевірити в AdMob тип показу й формат обох блоків, звіт запитів.

## P. Production
1. Збірка лише з `-Pproduction=true`; бойові ID беруться з `admob.properties` (не відкривався). Нове: ID банера ≠ ID міжсторінкового.
2. Нагадування (`LESSONS.md` п. 32): блоки AdMob — тип показу «Стандартний», без партнерських аукціонів; у списку блоків є фільтр «Тип показу», що ховає частину блоків.
3. Закриті тести й QA-копії — лише збірки без прапорця.
