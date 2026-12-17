# Покроковий план реалізації (`IMPLEMENTATION_PLAN.md`)

> **Важливо:** Перехід до реалізації дозволений **лише після окремого письмового наказу Власника** (`IMPLEMENTATION — NOT AUTHORIZED`). Кожен етап виконується в окремій гілці `feature/...` з незалежним QA (`QA Verified`).

1. **Етап R-1 — Дизайн-система та тема (`themes.xml`, `colors.xml`):**
   - Застосувати токени [`DESIGN_TOKENS.json`](./DESIGN_TOKENS.json) (Light/Dark, зберегти фіксований `#1E1F22` для D6 та опцію `Material You`).
   - Перевірити `AppearanceContrastTest` та WCAG AA.
2. **Етап R-2 — Тривкладкова навігація (`MainActivity`) та `SettingsFragment`:**
   - Перейти на 3 вкладки (`Останні`, `Інструменти`, `Налаштування`; `NavigationRail` на `≥600dp`).
   - Створити `SettingsFragment` (1-таповий перемикач `System | Light | Dark`, `Material You`, Історія `D8`, UMP, Політика, Онбординг, Ліцензії OSS, версія `1.0.5` без `"Up to date"`).
   - Залишити AdMob банер знизу лише на вкладках 1–2 із `16 dp` буфером.
3. **Етап R-3 — `RecentsFragment` та `ToolsFragment`:**
   - `RecentsFragment`: єдиний `ConcatAdapter` (Quick Start, Фільтри-чіпи, `RESUME`-картка, список із 2 кнопками `☆ ⋮`, `Empty State` без `⚙`). Прибрати `fabCluster`.
   - `ToolsFragment`: 2-колонкова сітка з непарними картками на всю ширину + бейдж `• Offline • Unlimited`.
4. **Етап R-4 — `ToolsActivity` та `PageOrganizerActivity`:**
   - `ToolsActivity`: кнопка `Change`, `X` у полі діапазону, швидкі чіпи (`All`, `Even`, `Odd`, `First / Last`), `16 dp` буфер над `Save PDF`, `requestConsentAndInit` при вході з читача. Без `"Page Preview"`.
   - `PageOrganizerActivity`: візуальне оновлення під токени Concept F (`0` реклами).
5. **Етап R-5 — `ReaderActivity`, Режим D6 та `SignatureBottomSheet`:**
   - Прямі іконки Теми (`D10`) та Інструментів (`BS1`) у тулбарі `ReaderActivity`; чиста HUD-пігулка.
   - У `D6`: біла сторінка PDF (WYSIWYG), індикатор стилю `• 14pt`, **обов'язкові `Undo` та `Redo`**, одна кнопка `Save` у тулбарі.
   - Оновлення стилів `SignatureBottomSheetDialogFragment` під Concept F.
