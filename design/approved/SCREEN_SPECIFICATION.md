# Специфікація екранів та зіставлення з Android-кодом (`SCREEN_SPECIFICATION.md`)

> Кожен затверджений макет Concept F (`v2.0.0-concept-f`) зіставлено з реальними файлами в `app/src/main`.

---

## 1. Головний екран — Вкладка «Останні» (`01_home_light`, `02_home_dark_offline`, `03_home_empty_state`)
- **Фактичні файли:** `MainActivity.kt`, `RecentsFragment.kt`, `RecentsAdapter.kt`, `MainViewModel.kt`, `HomeLogic.kt`, `activity_main.xml`, `fragment_recents.xml`, `item_recent_document.xml`, `menu_main.xml`, `menu_main_bottom.xml`.
- **Необхідні зміни UI:**
  - Перейти з 2 вкладок `BottomNavigationView` на 3 вкладки (`Останні`, `Інструменти`, `Налаштування`; на `≥600dp` — `NavigationRail`).
  - Замінити вкладений `RecyclerView` у `NestedScrollView` на єдиний `ConcatAdapter`: (1) блок швидкого старту (`Відкрити PDF`, `Сканувати`, `Порожній PDF`); (2) чіпи фільтрів (`Усі`, `Обрані ★`, `Сортування`); (3) картка «Продовжити читання» з бейджем `RESUME`; (4) список останніх файлів із **2 кнопками справа** (`☆` і `⋮`, `48×48 dp`).
  - Прибрати `fabCluster` (`fabOpenPdf` / `fabMore`) — відкриття PDF перенесено у верхній блок швидкого старту, що усуває конфлікт із банером AdMob.
  - Чистий `Empty State` (`03_home_empty_state`): прибрати іконку `⚙` із шапки (залишити `≡` або лише пошук).
- **Захищені компоненти:** `DocumentRepository`, `RecentDocumentDao`, `RecentsOpenTracker`, `SafUtils`, `AdMobAdsManager` (політика R4).
- **Ризики та тести:** обрізання плиток швидкого старту при `fontScale = 2.0` (переносити в адаптивний ряд), перевірка `HomeOnboardingTest`, `StringsParityTest`, тест пошуку `SearchView` без `invalidateOptionsMenu()` згортання (`LESSONS.md` п. 22).

## 2. Вкладка «Інструменти» (`04_tools_light`)
- **Фактичні файли:** `ToolsFragment.kt`, `ToolGroups.kt`, `ToolsAdapter.kt`, `fragment_tools.xml`, `item_tool_card.xml`, `item_tool_group_header.xml`.
- **Необхідні зміни UI:**
  - Додати бейдж `• Offline • Unlimited` у шапці.
  - Застосувати 2-колонковий `GridLayoutManager` із `SpanSizeLookup`: остання непарна картка кожної з 3 груп (`Images to PDF`, `Delete Pages`, `Compress PDF`) займає **2 колонки (повну ширину)**.
  - Кожна картка містить іконку, назву та короткий опис (2–3 слова) без згадок OCR.
- **Захищені компоненти:** перелік з 11 `ToolType`, запуск `ToolsActivity` / `PageOrganizerActivity` / `ScanDocumentActivity`.
- **Тести:** перевірка 5 локалей + 200% шрифту.

## 3. Вкладка «Налаштування» (`09_settings_light`)
- **Фактичні файли (нові + перенесені з `MainActivity.kt` `menu_main.xml`):** новий `SettingsFragment.kt` + `fragment_settings.xml`, використовує `AppearancePreferences.kt`, `LicensesDialogHelper.kt`, `AdMobAdsManager.isPrivacyOptionsRequired()`.
- **Необхідні зміни UI:**
  - Згрупувати в 4 секції: Зовнішній вигляд (1-таповий сегментований перемикач теми `System | Light | Dark` + `Material You` для Android 12+), Історія (`Очистити історію` `D8`), Приватність (`UMP Consent`, `Політика приватності`), Про застосунок (`Онбординг`, `Ліцензії OSS`, `Версія 1.0.5` **без** `"Up to date"`).
  - Без реклами (`0` банерів).
- **Захищені компоненти:** `AppearancePreferences` (`!Process.isIsolated()` у `VolumPdfApp.kt`), `LibraryLicensesActivity`, `LibraryLicenseDetailActivity`, `BuildConfig.PRIVACY_POLICY_URL`.

## 4. Читач PDF та Режим редагування D6 (`05_reader_light`, `06_reader_edit_d6_dark`, `10_signature_sheet_light`)
- **Фактичні файли:** `ReaderActivity.kt`, `PdfViewerBridge.kt`, `PlaceBarController.kt`, `EditToolbarLogic.kt`, `ReaderChromeLogic.kt`, `ReadingThemeLogic.kt`, `SignatureBottomSheetDialogFragment.kt`, `ReaderToolsBottomSheetDialogFragment.kt`, `FillFormBottomSheetDialogFragment.kt`, `activity_reader.xml`, `menu_reader.xml`.
- **Необхідні зміни UI:**
  - Режим перегляду (`05`): винести прямі іконки `Тема читання` (`D10`) та `Сторінки й файл` (`BS1`) у верхній тулбар (поруч із `Форми BS2*` при наявності полів та `⋮`); оновити стиль HUD-пігулки (`N / M · 100% · Search`) і `Edit` FAB без налізання на текст документа.
  - Режим `D6` (`06`): при темній темі ОС залишати полотно PDF (`pdfViewerContainer`) **без інверсії** (WYSIWYG), оновити графітову панель під токени Concept F: перемикач `FILL / DRAW`, інструменти, **явний індикатор стилю `• 14pt`** (1 тап відкриває `placeOptionsCard`), **обов'язково зберегти `Undo` та `Redo`** (яких бракувало на рендері Stitch!), та одну кнопку `Save` у верхньому тулбарі (без дублюючої смуги знизу, за винятком `unsavedBar` при виході/підтвердженні за наявною логікою).
  - Шторка підпису (`10`): оновити стилі карток збережених підписів (`Saved Signatures 2/3`) та кнопок (`Clear`, `Use Signature`) під Concept F, зберігаючи 2-колонковий ландшафт.
- **Захищені компоненти:** `PdfViewerBridge.kt` (`@ExperimentalPdfApi`), `MarkupEngine`, `FormEngine`, `MarkupLayout`, `PendingStore`, `EditAccess`, `ViewerCopyCache`, `ViewportRestorePlanner`, `SignatureLibrary` (`MAX_SIGNATURES = 3`).
- **Тести:** усі наявні тести `ui/reader/*` + обов'язковий device test на Galaxy S24 Ultra (поворот, стилус, паролі, збереження).

## 5. Екрани інструментів (`07_tool_split_light`, `08_page_organizer_light`)
- **Фактичні файли:** `ToolsActivity.kt`, `ToolsViewModel.kt`, `activity_tools.xml`, `PageOrganizerActivity.kt`, `PageOrganizerAdapter.kt`, `activity_page_organizer.xml`.
- **Необхідні зміни UI:**
  - `ToolsActivity` (`07`): картка вибраного файла з кнопкою `Change`, поле діапазону з кнопкою очищення `X`, швидкі чіпи (`All`, `Even`, `Odd`, `First / Last`), лічильник обраних сторінок, `16 dp` буфер між `AdMob Banner` і `Save PDF`, виклик `adsManager.requestConsentAndInit` при прямому вході з читача. **Не додавати** сітку `"Page Preview"`.
  - `PageOrganizerActivity` (`08`): оновити картки сторінок, кнопки `Reset`, `Rotate All`, `Save` під токени Concept F (`0` реклами).
- **Захищені компоненти:** `core-pdf` (`PdfBoxPageOperationsEngine`), `PageRangeParser`, `SafUtils`, `AdMobAdsManager.maybeShowInterstitial` (кулдаун 5 хв).

## 6. Інші існуючі екрани (`OnboardingActivity`, `ScanDocumentActivity`, `LibraryLicenses*`)
- Зберігаються функціонально без змін; оновлюються лише кольорові токени теми (`themes.xml`) для візуальної цілісності.
