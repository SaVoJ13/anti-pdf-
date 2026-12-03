# Шаблон чекліста реліз-кандидата RC<N> (версія <X.Y.Z>, код <N>)

> Склав Керівник проєкту (Агент 0), 2026-12-03, гілка `docs/rc4-submitted`, на основі `RC4_CHECKLIST.md` (RC4 пройшов розд. B без дефектів). Копіювати як `docs/release/RC<N>_CHECKLIST.md` і заповнювати фактами (числа — лише з XML-звітів Gradle і виводу команд).
> Ключ, паролі, `keystore.properties`, `admob.properties` не виводяться й не комітяться. У Play Console агент нічого не вносить: завантажує Власник.

## A. Автоматичне (агент)
1. **Версія:** `app/build.gradle.kts` — `versionCode`, `versionName` (було → стало). `applicationId` `com.savoj.volumpdf.anti` без змін.
2. **Тести й lint** (JDK 21, `--max-workers=2 --rerun-tasks :app:assembleDebug :app:testDebugUnitTest :core-pdf:test :app:lintDebug :app:bundleRelease`, числа з XML).
3. **R8:** `:app:minifyReleaseWithR8` без помилок.
4. **AAB (ключ завантаження):** шлях поза репозиторієм, розмір, SHA-256, `jarsigner -verify`, маніфест (пакет, версія, без `debuggable`, правила бекапу).
5. **mapping.txt:** шлях поза репозиторієм (`anti-pdf-releases\rc<N>-<X.Y.Z>\mapping-<X.Y.Z>-<N>.txt`) і SHA-256. **Обов'язково для розд. C** (без нього звіти про збої в Play не розшифровуються).
6. **Реклама:** які ID AdMob у збірці. Закритий тест — **тестові** ID; production — **бойові** (лише Власник на своєму ПК, `docs/release/ADMOB_SETUP.md`) з перевіркою, що тестових ID у production-збірці немає.
7. **R8-копія для телефона** (`.rc<N>qa`, тимчасовий `applicationIdSuffix`, відкат, `git status` порожній), SHA-256, `aapt2`, встановлення `adb -s RZCX326349A install --user 0`.
8. Дозволи, реклама (код), Data safety, нові залежності — що змінилось.

## B. На телефоні (Власник, копія `rc<N>qa`; по одному пункту)
Пункти з беклогу випуску (`CURRENT_STATE.md`) + базові: версія й запуск; форма згоди; реклама (банер не в читалці); вкладка «Інструменти» (кожен інструмент + поворот); відкрити й зберегти PDF; нове у випуску.
Після «ок» агент видаляє копію: `adb -s RZCX326349A shell pm uninstall --user 0 com.savoj.volumpdf.anti.rc<N>qa` (Play-версію не чіпати).

## C. Завантаження в Play (Власник)
1. Завантажити AAB з розд. A п. 4 у потрібний трек; Play показує **<N> (<X.Y.Z>)**, без скарг на підпис.
2. **Завантажити mapping-файл з розд. A п. 5 разом з AAB:** App bundle explorer → версія <N> → «Завантаження» → файл деобфускації ReTrace. Записати в чекліст: «mapping завантажено: так/ні».
3. Вставити примітки «Що нового» з `docs/store/RELEASE_NOTES_RC<N>.md` (5 мов); записати точний вставлений текст і довжини.
4. Записати час надсилання на перевірку і статус у Play.
5. Після схвалення Google: оновити застосунок з Play, перевірити версію й 2–3 ключові пункти випуску.
