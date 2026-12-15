# Вимоги до інтеграції реклами (`MONETIZATION_SPEC.md`)

> Політика **R4** (`docs/MASTER_SPEC.md`) та `AdmobIdPolicy` (`buildSrc`).

1. **Дозволені місця розміщення:**
   - **Adaptive Banner (`320×50`):** виключно в `MainActivity` (лише вкладки `Останні` та `Інструменти`) і в `ToolsActivity` (над кнопкою `Save PDF`).
   - **Interstitial Ad:** виключно в `ToolsActivity` після `OperationUiState.Success` перед показом діалогу результату, з кулдауном **5 хвилин** (`DEFAULT_COOLDOWN_MS = 300_000L`).
2. **Заборонені місця:** жодної реклами на вкладці `Налаштування`, в `ReaderActivity` (ні при перегляді, ні в режимі D6), в `PageOrganizerActivity`, в `ScanDocumentActivity`, в `OnboardingActivity`. **App Open Ad заборонено.**
3. **Анти-випадкові кліки та стабільність макета:**
   - Мінімальний відступ `16 dp` + `1 dp` розділювач між банером та `NavigationBar` або `Save PDF`.
   - Заборонено розміщувати FAB поверх або під банером (на `Home` FAB прибрано у верхній швидкий старт).
   - У стані офлайну / відсутності UMP-згоди / `NO_FILL`: контейнер `View.GONE` (нуль порожніх дірок).
4. **Технічні правила:**
   - У `ToolsActivity` при прямому вході з читача (`BS1`) обов'язково перевіряти `requestConsentAndInit`, якщо UMP ще не ініціалізовано.
   - Усередині банера ніколи не показувати вигадані написи на кшталт `"Anti PDF Pro"` чи `"Zero ads forever"`.
   - Заборонено змінювати `AdmobIdPolicy` (бойові ключі лише з `-Pproduction=true` у release без суфікса).
