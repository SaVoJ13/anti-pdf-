# QA-звіт: `docs/owner-decisions-2026-12-02` (2026-12-02)

**Простими словами**
- Перевірив записи Агента 0 про ваше рішення і про злиття PR #43–#57. Перевіряв окремий агент «QA і безпека», не автор.
- Рішення записано так, як ви сказали: п. 1–6 і 9 погоджено, п. 7 і 8 відкриті. Нічого зайвого не додано.
- Усі 15 PR справді злиті звичайним злиттям, SHA збігаються, 9 старих QA-гілок змінювали лише документи.
- Сам перезапустив тести на `main` `e83402f`: 457 тестів застосунку, 137 ядра (1 пропущений), lint без помилок, 140 попереджень — як у записі.
- Файл QA-копії `rotqa` справжній: відбиток збігається, пакет `com.savoj.volumpdf.anti.rotqa`, версія 1.0.2 (код 3). Команда для вас у PowerShell синтаксично правильна (я її не запускав, телефон не чіпав).
- Одна дрібниця: у розділі `OWNER_INBOX` «2026-12-02» немає пункту 9 (є лише 1–8), хоча рішення на нього посилається. На дії це не впливає.
- Вердикт: **QA Verified** (2 низькі дефекти документа, не блокують).

**Гілка:** `origin/docs/owner-decisions-2026-12-02`, коміт `d391ff2` (батько `fb87cb0` = `origin/main`). Лише документи: 5 файлів, +35/−2.
**Вердикт:** **QA Verified**.

## Що перевірено (відтворено самостійно)
1. **PR #43–#57** (`gh pr view`): усі `MERGED`; пари PR → гілка → merge SHA збігаються з `CURRENT_STATE.md` рядок 8 (усі 15). `git log --first-parent --merges fb87cb0`: кожен з 15 merge-комітів має 2 батьки (без squash), ланцюжок `b0f9813` → `b90be4f` … → `fb87cb0` безперервний.
2. **Склад змін merge-комітів** (`git diff <sha>^1 <sha> --name-only`): #43–#51 — лише `docs/project_log.md` + свій `docs/qa/QA_*_2026-11-25.md`; #52 — `docs/governance/LESSONS.md`; #53 — `docs/qa/QA_lessons-night3_2026-12-02.md`; #54 — лише `app/src/test/java/com/savoj/volumpdf/ui/StringsParityTest.kt` + `docs/project_log.md`; #55 — `docs/qa/QA_parity-plurals_2026-12-02.md`; #56 — 5 файлів `docs/`; #57 — `docs/qa/QA_rc3-device-gate-passed_2026-12-02.md`.
3. **Захищені файли:** `git diff 590a617 fb87cb0` і `590a617 d391ff2` по `AGENTS.md`, `CLAUDE.md`, `CONSTITUTION.uk.md`, `CONSTITUTION.en.md`, `PROJECT_PROFILE.md`, `.agents/` — порожньо. Маркерів `<<<<<<<`/`>>>>>>>`/`=======` на початку рядка немає ні в `590a617`, ні в `fb87cb0`, ні в `d391ff2`. Множина рядків `docs/project_log.md`: з `590a617` у `fb87cb0` зникло 0; з `fb87cb0` у `d391ff2` зникло 0.
4. **«Після `e83402f` лише документи»:** `git diff --stat e83402f fb87cb0 -- app core-pdf gradle build.gradle.kts settings.gradle.kts` порожній.
5. **Числа на `e83402f`** (мій worktree, JDK `jbr-21.0.11`, `./gradlew --max-workers=2 --rerun-tasks :app:testDebugUnitTest :core-pdf:test :app:lintDebug`, один процес, BUILD SUCCESSFUL, 141 задача). Лише з XML:
   - app (`app/build/test-results/testDebugUnitTest/*.xml`, 50 файлів): **457 тестів / 0 failures / 0 errors / 0 skipped**;
   - core-pdf (`core-pdf/build/test-results/testDebugUnitTest/*.xml`, 18 файлів): **137 / 0 / 0 / 1 skipped**;
   - lint (`app/build/reports/lint-results-debug.xml`): **Error 0, Fatal 0, Warning 140**.
   Збігається з записом. `assembleDebug` не запускав — НЕ ВІДТВОРЕНО.
6. **QA-копія `rotqa`:** `sha256sum` = `544561439f53511e61c08937e24a867658d61fb49e21717a85200e24c817ba94` (збіг), 43 828 554 байти; `aapt2 dump badging` (build-tools 36.0.0): `package: name='com.savoj.volumpdf.anti.rotqa' versionCode='3' versionName='1.0.2'`, label `Anti PDF`. `origin/codex/rotate-scan-and-reader-image` = `c99faea`; `app/build.gradle.kts` у `c99faea` не містить `rotqa` чи `applicationIdSuffix` (лише `applicationId = "com.savoj.volumpdf.anti"`). Команду для Власника з `CURRENT_STATE.md` рядок 12 розібрано парсером Windows PowerShell 5.1 (`[Parser]::ParseInput`): 0 помилок; шлях до `adb.exe` існує. Команду не запускав.
7. **QA-гілки:** `3c38a34` (предок `origin/qa/lessons-night3`) — «QA Verified»; `21b9e92` (предок `origin/qa/parity-plurals`) — «QA Verified (з двома низькими дефектами тесту)», Н-1/Н-2 як описано в беклозі; `ebb8b0b` (предок `origin/qa/rc3-device-gate-passed`) — коло 1 «Не верифіковано» (С-1, Н-1..Н-3), коло 2 на `2906ea7` «QA Verified», Н-4 «хрестик». Кінчики гілок зараз — merge-коміти з main (`630a8f8`, `c3bc083`, `c83e446`), що відповідає злиттю.
8. **Чекліст п. 7:** `item_selected_file.xml` у `c99faea` рядки 57–63: `btnRemoveFile`, `contentDescription="@string/action_delete"`, `android:src="@drawable/ic_delete"`; `ic_delete.xml` — контур кошика Material (`M6,19c0,1.1 …V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z`). «Значок кошика» правильно.
9. **Рішення Власника:** `DECISIONS.md` рядок 111 і `OWNER_INBOX.md` рядки 184–186 фіксують рівно «п. 1, 2, 3, 4, 5, 6, 9 — згоден з рекомендаціями; п. 7 і 8 відкриті». Переказ п. 1–6 відповідає рекомендованим варіантам (а) у рядках 176–181 і не розширює їх (п. 4 навіть вужчий: без «нові скриншоти»).
10. **Формат і гігієна:** запис журналу зверху, «Простими словами» 6 рядків, розділи «Що зроблено / Що змінено / Рішення / Що передати далі / Відкриті питання», мітки «НЕ ПЕРЕВІРЕНО» є. У diff видалено лише 2 рядки: шапка `CURRENT_STATE.md` (попередня шапка збережена всередині нової) і п. 7 чекліста. Пошук `password|keystore|ca-app-pub|secret|token|storePassword` у diff — нічого.

## Дефекти
- **Н-1 (низький, простежуваність).** `docs/governance/DECISIONS.md` рядок 111 і `docs/governance/OWNER_INBOX.md` рядок 184 посилаються на «п. 9» розділу «2026-12-02» (`docs/rc3-device-gate-passed` — незалежний QA, потім злиття), але в `OWNER_INBOX.md` розділ «2026-12-02» (рядки 175–183) має лише пункти 1–8. Формулювання п. 9 і його рекомендації в репозиторії немає (імовірно було лише в чаті) — НЕ ПЕРЕВІРЕНО. На виконані дії не впливає (QA і злиття відповідають конституції й так). Пропозиція: дописати в `OWNER_INBOX.md` рядок «9. `docs/rc3-device-gate-passed`: незалежний QA, потім злиття (рекомендовано) — додано заднім числом з підсумку Агента 0».
- **Н-2 (низький, косметика).** `docs/governance/CURRENT_STATE.md` рядок 14 (беклог): «регекс `specs()` не бачить `%.1f`/`%02d`» подано в складі Н-2 QA parity-plurals; у звіті QA (`docs/qa/QA_parity-plurals_2026-12-02.md`, розд. 4) це окреме давнє обмеження, не дефект Н-2. Зміст правильний, лише атрибуція.

## Що НЕ перевірено
- `assembleDebug` на `e83402f`; що `git diff` в робочій копії, де збирали `rotqa`, порожній (перевірено лише, що в коміті `c99faea` правки немає).
- Встановлення `rotqa` і поведінка на телефоні; зміст надісланих змін №5; усе, що автор позначив «НЕ ПЕРЕВІРЕНО».

**Що зроблено:** `git fetch origin`; звірка PR через `gh`; diff кожного merge; Gradle на `e83402f`; `sha256sum` і `aapt2` APK; парсинг команди PowerShell. Файли автора не змінював.
**Що змінено:** лише цей файл у гілці `qa/owner-decisions-2026-12-02` (від `origin/docs/owner-decisions-2026-12-02`).
**Рішення:** **QA Verified**; Н-1 і Н-2 не блокують злиття, можна виправити окремо.
**Що передати далі:** Агенту 0 — за бажанням закрити Н-1 (рядок п. 9 в `OWNER_INBOX.md`); злиття — за процедурою.
**Відкриті питання:** немає.
