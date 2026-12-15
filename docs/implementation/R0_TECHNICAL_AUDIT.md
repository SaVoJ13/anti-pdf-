# R-0 — Незалежний технічний аудит: зведення

Дата: 2026-12-14. Виконавці: Agent 0 (головна сесія; перевірка пакета, збірка, ANR, документи), субагент «Архітектор + PDF Reader UI» (лише читання). Ролі дизайн-системи, візуального QA та реалізації в R-0 не запускались (нема чого реалізовувати). Вердикт незалежного аудитора — в кінці.

## Простими словами
Дизайн повний і загалом реалізовний на нинішній технології без зміни PDF-ядра. Чинна версія збирається, всі наявні тести проходять. Але перевірити вигляд і швидкість зараз не було на чому, а кілька місць дизайну потребують вашого рішення.

## Репозиторій
- Гілка `design/approved-v2` = `main` = `origin/main` = `17238d2` (різниці немає).
- Незакомічене: `design/`, `docs/redesign/`, `docs/implementation/`, `tools/store/__pycache__/`. Відстежувані файли не змінені (крім запису в `docs/project_log.md` наприкінці R-0). Stash порожній.
- `origin` → `github.com/SaVoJ13/anti-pdf-`, **репозиторій публічний**.

## Кодова база (R-0.2)
| Тема | Факт |
|---|---|
| Стек | Kotlin + Java (Room), XML Views + ViewBinding, Material 3 1.12.0; **Compose немає і не додаємо** |
| Модулі | `app`, `core-pdf`, `core-ads`, `buildSrc` |
| Версія | 1.0.5, `versionCode 6`; minSdk 28, target/compile 36 |
| Головний екран | `MainActivity` + `ViewPager2` на 2 вкладки, меню `⋮`, `fabCluster` |
| Читач | `ReaderActivity` (3283 рядки), `androidx.pdf` beta01 через `PdfViewerBridge` |
| Теми | `themes.xml` / `values-night`; основний колір Індіго `#3949AB`; Material You вимкнено; ручного перемикача світла/темна **немає** |
| Реклама | банер у `MainActivity` і `ToolsActivity`, міжсторінкова після інструмента (5 хв); UMP |
| Мови | en, uk, de, es, ru; lint падає на відсутньому перекладі |
| Залежності | appcompat 1.7.0, material 1.12.0, constraintlayout 2.2.1, activity 1.10.1, fragment 1.8.6, lifecycle 2.8.7, Room 2.6.1, ML Kit scanner beta1, pdfbox-android 2.0.27.0, play-services-ads 25.5.0, UMP 4.0.0 |
| Тести | лише JVM unit; `androidTest` немає |

Технологію не змінюємо: усе затверджене робиться наявними Views (`NavigationRail`, `ConcatAdapter`, чіпи). `ConcatAdapter` уже є в RecyclerView, нові залежності не потрібні.

## Звіти
`HANDOFF_VALIDATION` · `BASELINE_TEST_REPORT` · `FUNCTIONAL_GAP_ANALYSIS` · `PROTECTED_COMPONENTS_AUDIT` · `RISK_REGISTER` · `EXECUTION_PLAN` · `OWNER_DECISIONS` · `REGRESSION_TEST_MATRIX` · `PERFORMANCE_REPORT` · `VISUAL_QA_REPORT` · `RELEASE_READINESS` · `CHANGE_LOG`

## Вердикт незалежного аудитора (Agent 7)
Окремий субагент, не автор матеріалів; лише читання.

- **R-0 — COMPLETED** (за умови виправлень, які внесені після його перевірки; повторно він їх не перевіряв).
- **DESIGN HANDOFF — PARTIALLY VERIFIED.**
- **BASELINE — PASS** тільки для збірки, unit-тестів, lint `:app` та APK. UI, продуктивність, доступність, причина ANR — **NOT TESTED**.
- **R-1 — NOT READY.** Умови: письмовий наказ Власника; OD-7, OD-10, OD-11, OD-15; коміт дизайну й гілка `feature/anti-pdf-signature-v2`; знімки й заміри «до» на S24 Ultra або чисто запущеному емуляторі.

Аудитор не перевіряв: ANR-записи, ідентичність APK на емуляторі, запуски, час збірки, `adb devices`.

## Суперечності з правилами проєкту
1. Профіль дозволяє агентам самим пушити й зливати в `main`; завдання забороняє. Діє суворіше (завдання).
2. Профіль забороняє комітити знімки екрана; завдання просить їх зберігати в `docs/`. Зберігаємо локально (OD-13).
3. Конституція (5.4) вимагає комітити незавершене; завдання забороняє коміти до погодження. Не закомічено, пояснено тут і в журналі.
4. Затверджена синя палітра замінює рішення 2026-11-16 (Індіго): новіше рішення Власника; зафіксувати в `DECISIONS.md`.
