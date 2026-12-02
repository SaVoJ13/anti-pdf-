# QA: `docs/rotate-device-gate-passed` (2026-12-02)

**Перевіряв:** агент «QA і безпека» (окремий субагент, не автор). **Автор змін:** Керівник проєкту (Агент 0).
**Гілка:** `origin/docs/rotate-device-gate-passed` = `298d0bf`, від `main` `37d8584` (merge-base = `origin/main` = `37d8584`).
**Вердикт:** **QA Verified** (з двома низькими зауваженнями до тексту, злиття не блокують).

**Простими словами**
- Записи про перевірку повороту на телефоні й злиття PR #60–#61 відповідають GitHub і git.
- Код гілки повороту в `main` той самий, що перевіряли на телефоні (`c99faea`); від main прийшов лише тест `StringsParityTest.kt`.
- «Сканувати» і читалку ця зміна не чіпає — підтверджено по git.
- Тести й lint на `main` `37d8584` я перезапустив сам: числа збігаються (app 460/0/0/0, core-pdf 137/0/0/1, lint 0/0/140).
- Слова Власника (встановлення, 1–9 «ок», дозвіл на злиття) записані як слова Власника; перевірити їх я не можу.
- Два дрібні зауваження: одне слово в беклозі можна зрозуміти так, ніби регекс уже виправлено; і в двох рядках статусу немає застереження про профіль 95.

## Що перевірено

1. **PR #60 і #61** (`gh pr view`): #60 `codex/rotate-scan-and-reader-image` → MERGED, merge `7fe1672` (head `2f584f3`); #61 `qa/rotate-scan-and-reader-image` → MERGED, merge `37d8584` (head `53dbca6`). Батьки: `7fe1672` = `86b9590` + `2f584f3`; `37d8584` = `7fe1672` + `53dbca6` — обидва по 2 батьки (не squash). Збігається.
2. **Оновлення гілки:** `2f584f3` = merge, батьки `c99faea` + `86b9590`. `git diff --stat c99faea 2f584f3 -- app core-pdf` → лише `StringsParityTest.kt` (+51). `git diff c99faea 37d8584 -- SelectedFileAdapter.kt ImageRotationHelper.kt ImageRotationHelperTest.kt` порожній; `git diff --stat c99faea 37d8584 -- app core-pdf` → знов лише `StringsParityTest.kt`. Збігається.
3. **«НЕ додає поворот у Сканувати / нового в читалці»:** `git diff --stat 86b9590 7fe1672` → `SelectedFileAdapter.kt`, `ImageRotationHelper.kt`, `ImageRotationHelperTest.kt`, `docs/project_log.md` (4 файли). `86b9590..37d8584` додає ще лише `docs/qa/QA_rotate-scan-reader_2026-11-25.md`. `git diff 86b9590 37d8584 -- '*ScanDocumentActivity.kt' '*ReaderActivity.kt'` порожній. Збігається.
4. **Правила й журнал:** `git diff 590a617 37d8584 -- AGENTS.md CLAUDE.md docs/governance/CONSTITUTION.uk.md docs/governance/CONSTITUTION.en.md docs/governance/PROJECT_PROFILE.md .agents` порожній; так само `37d8584..298d0bf`. `git grep -E '^(<<<<<<<|=======$|>>>>>>>)'` у `37d8584` і в `298d0bf` — нічого. `docs/project_log.md`, множини унікальних рядків: втрачено `590a617→37d8584` — 0, `37d8584→298d0bf` — 0 (рядків: 3530 → 3859 → 3876).
5. **Числа на `37d8584`** (мій прогін: detached `37d8584`, JDK `C:/Users/cocro/.jdks/jbr-21.0.11`, `./gradlew --max-workers=2 --rerun-tasks :app:testDebugUnitTest :core-pdf:test :app:lintDebug`, BUILD SUCCESSFUL, 141 tasks executed; один процес Gradle). З XML:
   - app `app/build/test-results/testDebugUnitTest/*.xml` (51 файл): **460 tests / 0 failures / 0 errors / 0 skipped**;
   - core-pdf `core-pdf/build/test-results/testDebugUnitTest/*.xml` (18 файлів): **137 / 0 / 0 / 1 skipped**;
   - lint `app/build/reports/lint-results-debug.xml`: **severity Error 0, Fatal 0, Warning 140**.
   Збігається з записами. `assembleDebug` я не запускав (не входило в завдання) — «BUILD SUCCESSFUL» для `assembleDebug` у записах автора мною НЕ ПЕРЕВІРЕНО.
6. **Беклог RC4 (`ToolsViewModel`):** PR #41 (`codex/backlog-vm-rotation-test`, MERGED, `bdc3629`) змінив `ToolsViewModel.kt`: `class ToolsViewModel @JvmOverloads constructor(application, engine = PdfBoxPageOperationsEngine())` і `private val repository … by lazy { … }`. У `37d8584` рядки 36 і 42 такі самі. `ls docs/release` — `RC4_CHECKLIST.md` немає (є `RC2_CHECKLIST.md`, `RC3_CHECKLIST.md`). Твердження точні; «release з R8 НЕ ПЕРЕВІРЕНО» позначено чесно.
7. **OWNER_INBOX п. 9:** узгоджений з `DECISIONS.md` рядок 111 («(9) `docs/rc3-device-gate-passed` — незалежний QA, потім злиття») і з фактом: PR #56 `docs/rc3-device-gate-passed` → `cd89162`, PR #57 `qa/rc3-device-gate-passed` → `fb87cb0`, обидва MERGED. «PR #28–#42» відповідає `CURRENT_STATE.md` у `cd89162` і QA-звіту `QA_rc3-device-gate-passed_2026-12-02.md`. Позначено, що текст дописано заднім числом із чату (дослівність чату перевірити неможливо — це чесно сказано). Закриває Н-1 з `QA_owner-decisions-2026-12-02.md`.
   **Беклог `specs()`:** у `QA_parity-plurals_2026-12-02.md` (розд. 4) обмеження `%.1f`/`%02d` — «давнє обмеження, не з цієї гілки», окремо від Н-1/Н-2; правка винесла його окремо від Н-2, як просив Н-2 у `QA_owner-decisions-2026-12-02.md`. Зміст правильний (див. зауваження Н-1 нижче).
8. **Видалення `rotqa`:** у `CURRENT_STATE.md` (новий розділ) явно: `pm uninstall --user 0 … → Success` (дані агента), перевірка профілю 95 — `SecurityException`, «стан профілю 95 агентом НЕ ПЕРЕВІРЕНО»; так само в НЕ ПЕРЕВІРЕНО запису журналу. Play-версія ніде не описана як змінена («Play-версію не чіпали / не чіпав»). Телефон я не чіпав; ці дані агента я не відтворював.
9. **Формат і безпека:** запис у `project_log.md` зверху, «Простими словами» — 6 рядків, далі Що зроблено / Що змінено / Числа / Рішення / Що передати далі / Відкриті питання, НЕ ПЕРЕВІРЕНО є. Слова Власника позначені («за повідомленням Власника», «за Власником», «Власник на S24 Ultra»). Секретів у diff немає (пошук `ca-app-pub|password|token|keystore|api key|BEGIN` — 0); серійний номер телефона вже є в репозиторії (18 разів у журналі), не секрет. `git diff --numstat 37d8584 298d0bf`: видалено лише 2 рядки — шапка `CURRENT_STATE.md` (рядок 3, попередня шапка збережена як «Раніше: …») і рядок беклогу (уточнено, зміст збережено). Решта — додавання.

## Зауваження (не блокують)

- **Н-1 (низький, формулювання).** `docs/governance/CURRENT_STATE.md` рядок 24: «…виправлено 2026-12-02 за QA `owner-decisions` Н-2): регекс `specs()` не бачить `%.1f`/`%02d`». Слово «виправлено» можна прочитати як «регекс виправлено», хоча виправлено лише запис; регекс у `StringsParityTest.kt` рядок 53 (`%(?:(\d+)\$)?([sdfx%])`) не змінювався, обмеження чинне. Пропозиція: «запис уточнено 2026-12-02…».
- **Н-2 (низький, повнота статусу).** `docs/governance/OWNER_INBOX.md` рядок 188 і `docs/release/ROTATE_DEVICE_CHECKLIST.md` рядок 3: «QA-копію видалено з телефона» без застереження, що після видалення профіль 95 НЕ ПЕРЕВІРЕНО (застереження є в `CURRENT_STATE.md` і журналі). Ризик малий: за словами Власника, у профілі 95 копії не було й до видалення.
- Спостереження: `ROTATE_DEVICE_CHECKLIST.md` рядок 4 («Гілка в `main` НЕ злита…») застарів, але над ним додано рядок статусу «ПРОЙДЕНО… злито»; за правилом «журнали лише доповнюються» це прийнятно.

## НЕ ПЕРЕВІРЕНО (мною)
Слова Власника: встановлення `rotqa` (`adb install --user 0`: Success), відсутність копії в профілі 95, чекліст 1–9 «ок», дозвіл на злиття. Дані агента про `pm uninstall` і `pm list packages`. `assembleDebug` на `37d8584`. Поведінка `ToolsViewModel` у release з R8.

**Рішення:** QA Verified. **Що передати далі:** Агенту 0 — злиття `docs/rotate-device-gate-passed`, потім цього звіту; Н-1/Н-2 за бажанням виправити окремо.
