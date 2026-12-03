# QA: документи «бібліотека підписів — телефон пройдено» (`docs/signature-device-gate-passed`, коміт `ae00188`)

Дата: 2026-12-03. Перевіряв незалежний QA-агент («QA і безпека»). Я не автор змін (автор — Агент 0).
Порівнював з `main` `ed9467d`: `git diff origin/main...origin/docs/signature-device-gate-passed` (merge-base = `ed9467d`).

## Простими словами

- Гілка змінює лише 5 документів; правила проєкту, конституцію, профіль і код не чіпає.
- Злиття PR #72 і #73 справді звичайні merge-коміти, і всі SHA в документах правильні.
- Числа тестів і lint у документах збігаються зі звітами Gradle.
- Статус чекліста «ПРОЙДЕНО», урок 30, беклог RC4 і беклог опису магазину записані, як просив Власник.
- Видалення тестової копії з телефона описано так само, як у виводі команди.
- Блокуючих дефектів немає; 1 низьке зауваження щодо неоднозначного посилання на `OWNER_INBOX.md`.

## Вердикт

**QA Verified** (документи). Н-1 не блокує злиття.

## 1. Обсяг диффу і чужі записи

- `git diff --name-only`: рівно 5 файлів — `docs/governance/CURRENT_STATE.md`, `docs/governance/LESSONS.md`, `docs/project_log.md`, `docs/release/SIGNATURE_DEVICE_CHECKLIST.md`, `docs/store/STORE_LISTING.md`. Один коміт `ae00188` над `ed9467d`.
- `git diff --stat ed9467d origin/docs/signature-device-gate-passed -- app core-pdf core-ads gradle build.gradle.kts settings.gradle.kts AGENTS.md CLAUDE.md .agents docs/governance/CONSTITUTION.uk.md docs/governance/CONSTITUTION.en.md docs/governance/PROJECT_PROFILE.md docs/governance/OWNER_INBOX.md` — порожньо.
- `<<<<<<<` / `>>>>>>>` / `=======` як маркери конфлікту — немає (2 збіги grep — це текст «`<<<<<<<` немає» в CURRENT_STATE:8 і project_log:11).
- Видалено лише 3 рядки, усі — оновлення статусу:
  1. `CURRENT_STATE.md:3` — шапка «Останній запис»: новий запис додано на початок, попередній («підпис при повороті… чекає повторної перевірки») збережено як «Раніше: … чекала повторної перевірки». Решту шапки збережено дослівно.
  2. `CURRENT_STATE.md:17` (було :6) — заголовок попереднього розділу: «чекає повторної перевірки (у main НЕ злито)» → «чекала повторної перевірки (на той момент у main НЕ злито; злито пізніше, див. вище)». Тіло розділу не змінено.
  3. `SIGNATURE_DEVICE_CHECKLIST.md:3` — статус «ЧЕКАЄ ПОВТОРНОЇ ПЕРЕВІРКИ ВЛАСНИКА» → «ПРОЙДЕНО»; старий статус згадано в дужках.
- `project_log.md`: лише +18 рядків зверху, 0 видалених. `LESSONS.md`: +1 рядок (п. 30 після п. 29), 0 видалених. `STORE_LISTING.md`: +3 рядки (розд. 10 у кінці), 0 видалених.

## 2. PR #72, #73 і SHA

- `gh pr view 72`: MERGED, head `feature/signature-library` `ffe32a0b…`, mergeCommit `4ff45fc0…`, 2026-12-03T13:36:19Z.
- `gh pr view 73`: MERGED, head `qa/signature-library` `67d5762f…`, mergeCommit `ed9467df…`, 2026-12-03T13:36:44Z.
- `git log --merges`: `4ff45fc` батьки `480fa2a` + `ffe32a0`; `ed9467d` батьки `4ff45fc` + `67d5762` — справжні merge-коміти, не squash.
- `git merge-base --is-ancestor 480fa2a ffe32a0` — так (main був предком гілки).
- `git diff --stat 4ff45fc ed9467d` — лише `docs/qa/QA_signature-library_2026-12-02.md` (+521): «#73 додає лише звіт QA» — правда.
- `git diff --stat 480fa2a ed9467d -- AGENTS.md CLAUDE.md CONSTITUTION.uk/en PROJECT_PROFILE.md .agents` — порожньо.
- `git diff af47783 ffe32a0 -- app core-pdf core-ads gradle *.kts` — порожньо: «код `af47783` = код злитого `ffe32a0`» — правда.
- Згадані SHA існують: `480fa2a`, `ffe32a0`, `4ff45fc`, `ed9467d`, `af47783`, `67ed17a`, `67d5762`.

## 3. Числа тестів і lint (XML у головній робочій папці; лише читання, Gradle не запускав)

| Звіт | Файлів | tests/failures/errors/skipped | Час файлів | У документах |
|---|---|---|---|---|
| `app/build/test-results/testDebugUnitTest` | 54 | 496/0/0/0 | 2026-12-03 14:40:47 +01 | 496/0/0/0 |
| `core-pdf/.../testDebugUnitTest` | 18 | 137/0/0/1 | 14:40:02 | 137/0/0/1 |
| `core-pdf/.../testReleaseUnitTest` | 18 | 137/0/0/1 | 14:40:57 | 137/0/0/1 |
| `app/build/reports/lint-results-debug.xml` (lint 8.13.0) | — | Error 0, Fatal 0, Warning 139 | 14:44:00 | 0/0/139 |

Час звітів (13:40–13:44 UTC) пізніший за злиття #73 (13:36:44 UTC); серед звітів є `SignatureLibraryTest`, `SignatureStrokesTest`. Те, що прогін був саме на `ed9467d`, підтверджено непрямо (HEAD головної папки не читав — ізоляція worktree).

## 4. Посилання на код (на `origin/main`)

- `app/src/main/java/com/savoj/volumpdf/ui/reader/SignatureLibrary.kt:90` — `const val MAX_SIGNATURES = 3`.
- `app/src/main/java/com/savoj/volumpdf/ui/reader/SignatureBottomSheetDialogFragment.kt` — є; рядок «Зберегти для наступного разу» = `values-uk/strings.xml:198` `signature_save_for_next`.
- `app/src/main/res/xml/data_extraction_rules.xml:8, 11` і `backup_rules.xml:4` — `<exclude domain="file" path="signatures/" />`; підключені в `AndroidManifest.xml:14–15`.
- Скорочення `A/` у `STORE_LISTING.md` розд. 10 визначено в шапці файла (рядок 6: `A/` = `app/src/main/java/com/savoj/volumpdf/`).

## 5. Відповідність завданню Власника

- Статус ПРОЙДЕНО, дата 2026-12-03, Galaxy S24 Ultra `RZCX326349A`, SHA `67ed17a`/`af47783`/`ffe32a0`/`4ff45fc`/`ed9467d` — `SIGNATURE_DEVICE_CHECKLIST.md:3`, розділ результату :71–82. Є.
- Урок «коли підключено телефон і емулятор… `-s <серійний номер>`» — `LESSONS.md:63` (п. 30). Є.
- Беклог RC4 (бібліотека підписів, `filesDir/signatures`, виключено з бекапу й перенесення; release з R8, `data_extraction_rules` підхоплюються) — `CURRENT_STATE.md:11`, `project_log.md:15`. Є.
- Беклог опису після RC4 (повернути фразу про збережені підписи зі звіркою коду) — `STORE_LISTING.md:298–299` (розд. 10), `CURRENT_STATE.md:12`. Є.
- `OWNER_INBOX.md` не змінено; розд. «2026-12-02» п. 10, 11, 12 на main мають статус ВІДКРИТО; документи гілки так і пишуть.
- Запис журналу `project_log.md:1–19`: «Простими словами» — 6 рядків; є «Що зроблено», «Що змінено», «Рішення», «Що передати далі», «Відкриті питання», «НЕ ПЕРЕВІРЕНО». Формат дотримано.

## 6. Видалення `sigqa` (лише узгодженість документів; adb не запускав)

Вивід, переданий агентом 0: `pm uninstall --user 0 com.savoj.volumpdf.anti.sigqa` → Success; `pm list packages com.savoj.volumpdf.anti` → лише `package:com.savoj.volumpdf.anti` плюс `SecurityException` для user 150.
- `SIGNATURE_DEVICE_CHECKLIST.md:80`, `CURRENT_STATE.md:9`, `project_log.md:11, 17` — усі три кажуть Success, лишилась лише `com.savoj.volumpdf.anti`, user 150 — `SecurityException`, НЕ ПЕРЕВІРЕНО. Узгоджено; перебільшень немає.

## Дефекти

Критичних (К-) і середніх (С-) немає.

- **Н-1** `docs/governance/CURRENT_STATE.md:14` — «Відкрите: `OWNER_INBOX.md` п. 10–12» без назви розділу. В `OWNER_INBOX.md` кілька нумерованих списків (є також розд. 10 з п. 10–11 і розділи 10–12), тож посилання неоднозначне. Точніше: «розд. «2026-12-02» п. 10–12» (так зроблено в `STORE_LISTING.md:296`; у `project_log.md:16` пункти розшифровано). Не блокує.

## НЕ ПЕРЕВІРЕНО

- Телефон (adb не запускав за завданням); фактичний стан пакетів і профілю user 150.
- Gradle не запускав (код не змінено); числа взято з наявних XML, прив'язка прогону до `ed9467d` — непряма (час файлів).
