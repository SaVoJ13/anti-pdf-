# QA: release/1.0.4 (HEAD 9af09e9; база main cd69f1b), 2026-12-06

> Незалежний QA-агент («QA і безпека»), не автор змін. Вердикт ставлю лише за доказами нижче. `admob.properties` і `keystore.properties` не відкривались; бойових кодів не друковано; production-збірку не перезапускано; файли проєкту не змінювались (лише цей звіт у окремому worktree).

## Простими словами
- Вердикт: **QA Verified** для 9af09e9. Код 1.0.4 не відрізняється від 1.0.3, крім номера версії (код 5, "1.0.4"); решта змін це документи.
- Готовий AAB справжній і підписаний: контрольна сума збігається, перевірка підпису проходить, тестових рекламних ID у ньому немає (0), бойові є в маніфесті.
- Тексти «що нового» (5 мов) однакові у двох файлах, коротші за 500 символів і відповідають коду. Секретів у git немає.
- Не перевірено мною: роботу на телефоні (форма згоди, банер, показ реклами) і те, що в самому AAB код версії саме 5 (є лише в Gradle-файлі). Це вже в чеклісті для Власника (внутрішнє тестування).

## Вердикт
**QA Verified** для `release/1.0.4` HEAD `9af09e9`. Блокерів і критичних зауважень немає; 3 низьких зауваження (нижче) не блокують.

## Результати за пунктами
**1. Версія: OK.** `git diff cd69f1b..release/1.0.4 --stat`: 9 файлів. Не-docs файл один, `app/build.gradle.kts` (4 рядки: versionCode 4 -> 5, versionName "1.0.3" -> "1.0.4"; applicationId `com.savoj.volumpdf.anti` без змін). Решта в `docs/`. Змін у `app/src`, `core-*`, `buildSrc`, маніфесті, залежностях немає. Різниця `c5da8c0..9af09e9` (комміти після збірки AAB) торкається лише 4 docs-файлів.

**2. Примітки: OK.**
- Тексти в `RELEASE_NOTES_1.0.4.md` і `STORE_LISTING.md` (розд. 3a) побайтово збігаються для всіх 5 мов. Python `len` (py -I): uk 431, en-US 382, de-DE 433, ru-RU 433, es-ES 406 (усі <= 500, збігаються із заявленими).
- Звірка з кодом (file:line, усі справжні): `EditToolbarLogic.kt:27` FILL_TOOLS = TEXT, CHECK, CROSS, SIGNATURE, SELECT; `:28` DRAW_TOOLS = PEN, HIGHLIGHTER, ERASER, SELECT; `SignatureLibrary.kt:90` `MAX_SIGNATURES = 3`; `SignatureBottomSheetDialogFragment.kt:224` клік по мініатюрі -> `onSavedClicked`, `:238-249` вибір збереженого підпису й `deliver(bitmap)` (формулювання «вибрати», не «поставити», коректне); `ReaderActivity.kt:388-393` `FillFormBottomSheetDialogFragment`; `ToolsAdapter.kt` CREATE_BLANK 39, SCAN 45, ORGANIZE 51, MERGE 57, SPLIT 63, ROTATE 69, DELETE_PAGES 75, IMAGES_TO_PDF 81, WATERMARK 87, PAGE_NUMBERS 93, COMPRESS 99; `ScanDocumentActivity.kt:100-102` `GmsDocumentScanning.getClient`, `getStartScanIntent`; `app/build.gradle.kts:110` play-services-mlkit-document-scanner; `PdfViewerBridge.kt:21` `androidx.pdf.viewer.fragment.PdfViewerFragment`; `AndroidManifest.xml:4` єдиний `uses-permission` = INTERNET.
- «Обліковий запис не потрібен»: підтверджено негативним доказом: у залежностях `app/build.gradle.kts:94-110` немає auth/login SDK; пошук `account|login|sign.in|FirebaseAuth` по `*.kt` дає 0 файлів. Допустиме твердження (не «приховане»).
- «Вибрати одним дотиком»: підтверджено (вибір мініатюри = один клік); примітка, що на сторінку підпис ставить ще один дотик, є в DECISIONS, текст це не обіцяє. Нічого непідтвердженого не виявлено. Реклама й «файли не залишаються на пристрої» свідомо не заявлені.
- Переклади en/de/ru/es змістовно збігаються з uk (ті самі 10 тверджень у тому ж порядку).

**3. AAB і лог: OK.**
- `app-release.aab`: розмір 16425193; SHA-256 `d4370ab6ba503e2f74a76112eea122286567a473674a36e2e9b4eb78d68aa789` (збігається).
- `jarsigner -verify` -> `jar verified.`
- Тестовий видавець `3940256099942544`: у `base/manifest/AndroidManifest.xml` 0, у `base/dex/*.dex` 0 (перевірено в UTF-8 і UTF-16 для маніфесту).
- Маніфест: рядок `com.savoj.volumpdf.anti` присутній, `1.0.4` присутній, `debuggable` відсутній (0). Підрядок `ca-app-pub-` у маніфесті: 1 входження (App ID на місці). У dex є 3 нетестові ID-входження (очікувано для release з бойовими блоками).
- Лог `bundle-prod2.log`: «AdMob: ID блоків release OK (бойовий)» 1, «AdMob: маніфест release OK (бойовий Application ID)» 1, `BUILD SUCCESSFUL` 1; збігів `ca-app-pub-[0-9]{16}` у лозі 0.
- `mapping-1.0.4-5.txt` існує (58790749 байт), SHA-256 `e0e0548efed7a246006c2deac7ee893f5cca11f991f1f2db0536ee5d6d9c4e85` (збігається).

**4. Секрети: OK.** `git ls-files` містить лише `admob.properties.example` і `keystore.properties.example` (самих `.properties` немає). У `git diff cd69f1b..release/1.0.4` збігів `ca-app-pub-\d{16}` всього 0, нетестових 0; шаблон «password/storePassword = значення» 0. Ключів/паролів у docs немає.

**5. Чекліст: OK.** `RELEASE_1.0.4_CHECKLIST.md`: розд. B0 («Внутрішнє тестування», кроки 1-5) + 10 нумерованих пунктів, прості слова, по одному; є форма згоди (п. 2 і меню «Налаштування конфіденційності», підтверджено в `MainActivity.kt:457` / `values-uk/strings.xml:339`), банер «Test Ad» (п. 3-4), реклами в читалці немає (п. 5; у `ui/reader/*.kt` збігів `adsManager|AdsManager|InterstitialAd|BannerAd` 0), міжсторінкова раз на 5 хв (п. 6; `AdMobAdsManager.kt:258` `DEFAULT_COOLDOWN_MS = 5 * 60 * 1000L`, `ToolsActivity.kt:486-487` `showActionInterstitial` після операції), заборона «НЕ натискайте на рекламу». Місця банера: `MainActivity.kt:165` і `ToolsActivity.kt:147` `bindAdaptiveBanner` (правда). Розд. A, C, P відповідають шаблону `RC_CHECKLIST_TEMPLATE.md` (A1-A8, C1-5, P1-7 за змістом; C адаптовано під production, P2-P4 заповнені фактами).

**6. Документи: OK.** `GROWTH_READINESS_AUDIT.md`: рівно 6 рішень (файл-заглушка, повний текст аудиту «додасть координатор» — це заявлено прямо). DECISIONS.md (+6 записів), OWNER_INBOX.md (п. 18 закрито, 19, 20 є), CURRENT_STATE.md (беклог R3 -> R4 -> R5), project_log.md (+41 рядків) оновлені. Append-only: у `git diff -- docs/governance docs/project_log.md` видалено/змінено рівно один рядок, шапка CURRENT_STATE (рядок 3), дозволено. Маркерів `<<<<<<<`/`>>>>>>>` 0, `\x07` 0, самотніх `\r` 0 у всіх 9 змінених файлах (py -I; CRLF у DECISIONS/OWNER_INBOX/project_log/STORE_LISTING успадковано з бази: 122/202/4682->4723/517->526, нові рядки узгоджені). `CLAUDE.md`, `AGENTS.md`, `.agents/**`, `docs/governance/PROJECT_PROFILE.md`, `CONSTITUTION.*`: змін 0.

**7. Тести: OK (числа збігаються з XML).** Звіти свіжі (останній запис 2026-12-05 23:51; lint 23:52; після коміту версії 23:47). app (`testDebugUnitTest`) 525/0/0/0 (56 файлів); core-pdf debug 137/0/0/1 і release 137/0/0/1; core-ads debug 9/0/0/0; buildSrc 8/0/0/0; lint `lint-results-debug.xml`: 0 error, 137 Warning. Нічого не перезапускалось.

## Зауваження
| # | Серйозність | Зауваження |
|---|---|---|
| 1 | Низька | core-ads у release-варіанті має 7 тестів (debug 9); у чеклісті/CURRENT_STATE указано «9/0/0/0» без варіанта. Не помилка (різна кількість тестових джерел), але уточнити «debug». |
| 2 | Низька | Чекліст B п. 2 стверджує «ви в Польщі — це ЄЕЗ»; це припущення про Власника, незалежно не перевіряється (форма згоди залежить від країни пристрою/облікового запису). Рядок самого чекліста дає запасний шлях («якщо не з'явилася, напишіть»). |
| 3 | Низька | Чекліст A4/Project_log чесно зазначають: `versionCode 5` у protobuf-маніфесті AAB не декодовано. Я теж не декодував (лише рядки `1.0.4`, пакет). Підтвердиться на Play (B0 п. 2: «5 (1.0.4)»). |

Також (інформаційно): AAB зібрано з коміту `c5da8c0`; HEAD `9af09e9` відрізняється лише docs (4 файли), тому AAB відповідає HEAD за кодом.

## НЕ ПЕРЕВІРЕНО
- Робота на телефоні: форма згоди (UMP), «Test Ad» банер, відсутність реклами в читалці, міжсторінкова та її кулдаун у роботі, редагування/підпис/збереження (розд. B чекліста, за Власником).
- `versionCode 5` усередині AAB (decoded protobuf) і повний перелік дозволів у маніфесті AAB порівняно з 1.0.3 (лише рядки пакета/версії/`debuggable`).
- Збірка з нуля (production-збірку не перезапускав; перевірено готовий артефакт і лог).
- Налаштування AdMob (застосунок, блоки, GDPR, рейтинг T), статус у Play Console, мапінг у Play: усе зі слів координатора.
- Вміст `admob.properties`/`keystore.properties` (за забороною не відкривались); справжність «бойовості» ID підтверджено лише відсутністю тестового видавця (0) та мітками лога, не значеннями.
- Достовірність повного тексту аудиту зростання (у репо лише рішення; повний текст не доданий).