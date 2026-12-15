# Матриця регресій (наявні функції, база `17238d2`)

«Авто» = є JVM unit-тести (цифри в `BASELINE_TEST_REPORT.md`). «Пристрій» = ручна перевірка. **UI-тестів (`androidTest`) у проєкті немає**, тому зелені unit-тести не доводять, що екрани працюють. Колонка «Пристрій» у R-0: **NOT TESTED** для всіх рядків.

| № | Функція | Авто | Пристрій після фази |
|---|---|---|---|
| F01 | Відкрити PDF (SAF, «Відкрити з…») | частково (`DocumentRepositoryTest`, `SafUtilsTest`) | R-2, R-3 |
| F02 | Останні: пошук, обране, сортування, очищення історії | частково | R-2, R-3 |
| F03 | Продовжити читання (сторінка, прогрес) | `ReadingProgressLogicTest` | R-3 |
| F04 | Порожній PDF, сканер, зображення → PDF | частково | R-3, R-4 |
| F05 | Читач: прокрутка, масштаб, перехід, пошук, посилання | частково | R-5a |
| F06 | Теми читання День/Ніч/Сепія | `ReadingTheme*Test` | R-1, R-5 |
| F07 | D6: текст, ✓/✗, ручка, маркер, гумка, вибір, зображення, Undo/Redo | `PlaceEditorTest` та ін. | R-5b |
| F08 | Підписи (до 3), видалення, вставка | `SignatureLibraryTest`, `SignatureStrokesTest` | R-5c |
| F09 | Форми AcroForm | `FormEditingTest`, `PdfBoxFormEngineTest` | R-5 |
| F10 | Зберегти / копію / незбережені зміни / паролі / права | `EditAccessTest`, `PendingStoreTest` | R-5 |
| F11 | Поділитися, друк, деталі | ні | R-5 |
| F12 | Merge, Split, Rotate, Delete, Watermark, Numbers, Compress | `core-pdf` тести | R-4 |
| F13 | Організатор сторінок | `PageOrganizerLogicTest`, `PdfBoxOrganizePagesTest` | R-4 |
| F14 | Онбординг, ліцензії, політика | частково | R-2 |
| F15 | Реклама R4 + UMP; офлайн | `AdMobAdsManagerTest` | R-2, R-4 |
| F16 | 5 мов (en, uk, de, es, ru) | `StringsParityTest`, lint | кожна фаза |
| F17 | Поворот, відновлення після перезапуску процесу | частково | кожна фаза |
| F18 | Material You; світла/темна | `AppearancePreferences*Test`, `AppearanceContrastTest` | R-1, R-2 |
| F19 | TalkBack, 48 dp, 200 %, Reduced Motion | `TouchTargetsTest` (частково) | кожна фаза |

Тестові дані: лише синтетичні PDF, копії. Справжні документи не використовувати.
