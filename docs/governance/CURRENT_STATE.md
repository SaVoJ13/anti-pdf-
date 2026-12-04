# CURRENT_STATE — знімок проєкту Anti PDF

> За п. 5.1 конституції. Веде Агент 0 / Керівник проєкту. Останній запис: 2026-12-04 (RC4 1.0.3 опубліковано в «Alpha», розд. C пройдено, RC4 закрито; опис v3 і план бойової реклами — чернетки). Раніше: 2026-12-03 (вечір: RC4 1.0.3 надіслано на перевірку Google в «Alpha», розд. B пройдено, `rc4qa` видалено). Раніше: 2026-12-03 (панель редагування D6 — телефон пройдено, злито; раніше: бібліотека підписів: телефон пройдено, злито PR #72–#73, main зелений, нижче). Раніше: 2026-12-03 (підпис при повороті: гілка `feature/signature-library` чекала повторної перевірки). Раніше: 2026-12-02 (вечір: опис магазину опубліковано в Play, зміни №5–№6). Раніше: 2026-12-02 (нічна тема: телефон ок, злито PR #64–#65). Раніше: 2026-12-02 (нічна тема зберігає відтінок — гілка `feature/night-theme-keep-hue`, чекала телефона). Раніше: 2026-12-02 (пізно вночі: поворот зображень — телефон 1–9 ок, PR #60–#61). Раніше: 2026-12-02 (ніч: рішення Власника виконано, PR #43–#57, main `e83402f` зелений). Раніше: 2026-12-02 (вечір: RC3 схвалено, розд. B 1–10 ок, злиття в main `b0f9813`). Раніше: 2026-12-02 (опис магазину v2). Попередня шапка: оновлено 2026-11-23 (D2 у `codex/redesign-d2-library` = `6ad52f5`, локальні перевірки зелені, незалежний QA зупинено без вердикту; D1 код **QA Verified**, device gate очікує; `main` = `67758d0`; закритий тест не змінено; репозиторій `https://github.com/SaVoJ13/anti-pdf-`).
> Джерела: `docs/research/MARKUP_STAGES.md`, `docs/project_log.md`, `docs/governance/DECISIONS.md`, `docs/research/LARGE_FILES_REPORT.md`, `docs/THIRD_PARTY.md`. Що там не підтверджено, позначено «НЕ ПЕРЕВІРЕНО».

## Оновлення 2026-12-04: RC4 (1.0.3) опубліковано в «Alpha», розд. C пройдено — RC4 ЗАКРИТО; підготовка до production (гілка `docs/rc4-closed-prod-prep`)
- **Play (звірено координатором у Play Console):** надіслані зміни №7 (2026-12-03 20:44, «Закрите тестування - Alpha») — «Опубліковано»; версія 4 (1.0.3) у «Усі набори App Bundle» — «Активні».
- **Розд. C `RC4_CHECKLIST.md` — ПРОЙДЕНО** (Власник, S24 Ultra, 1.0.3 з Play): п. 1–3 «ок».
- **Виправлення:** запис 2026-12-03 «mapping не завантажено» хибний. Mapping є в Play автоматично: сторінка версії 4 → «Файл зіставлення ReTrace mapping.txt, 58.8 МБ» (AGP кладе mapping в AAB). У шаблоні RC-чекліста крок тепер «перевірити, що mapping з'явився», а не «завантажити вручну».
- **Рішення Власника 2026-12-04 (`OWNER_INBOX.md` п. 13–15):** п. 13 бойові AdMob ID — так, окремим кроком перед production → **у роботі** (план `docs/release/ADMOB_PRODUCTION_PLAN.md`); п. 14 фраза про підписи в описі — так → **у роботі** (чернетка v3, `STORE_LISTING.md` розд. 11, 5 мов, у Play не вставлено); п. 15 mapping — **закрито**.
- **Знайдено в коді (план, розд. 3):** якщо `admob.properties` лежить у корені, будь-яка release-збірка (зокрема QA-копії `rc<N>qa` і AAB закритих тестів) бере бойові ID і без `-Pproduction=true` (`build.gradle.kts:48-66`; `mustBeTest` лише для debug, `app/build.gradle.kts:159`). Пропозиція (варіант А, не реалізовано): бойові ID лише з прапорцем. Рішення — Власник (`OWNER_INBOX.md` п. 16). Поки — ручне правило: файл поза коренем проєкту, крім часу production-збірки.
- Далі: (1) Власник вирішує п. 16 і, якщо «так», агенти реалізують варіант А з QA; (2) координатор чи Власник вставляє опис v3 у Play; (3) кроки AdMob у кабінеті (план, розд. 1) — лише Власник, перед production.
- НЕ ПЕРЕВІРЕНО: бойова реклама; форма згоди з бойовим App ID; готовність застосунку в AdMob; TalkBack; Android 9–11; планшет.

## Оновлення 2026-12-03 (вечір): RC4 (1.0.3, код 4) надіслано на перевірку Google — закритий трек «Alpha»
- `release/rc4` і QA злито раніше: PR #86 → `fd80a3c`, PR #87 → `2f4e6d5` (main).
- **Розд. B `RC4_CHECKLIST.md` — ПРОЙДЕНО** (Власник, S24 Ultra `RZCX326349A`, 2026-12-03, `rc4qa` release з R8): п. 1–12 «ок». Закрито беклог RC4: `ToolsViewModel` у release з R8 (B4, поворот не скидає екран), нічна тема (B10), бібліотека підписів після перезапуску (B9), нова панель (B6–B8), меню «+» uk/de/es без обрізань (B11).
- Копію `com.savoj.volumpdf.anti.rc4qa` видалено агентом: `pm uninstall --user 0` → `Success`; на телефоні лише Play-версія `com.savoj.volumpdf.anti`.
- **Play (Власник):** AAB `rc4-1.0.3\app-release.aab` (SHA-256 `e5d1712808727b624ca51a77bbdf9c0ae5acb33aa9713edcb05da71d2d0a9217`) у «Alpha», надіслано ~20:44, статус «Виконується перевірка». Примітки вставлено у виправленій координатором редакції (2 зауваження QA): `docs/store/RELEASE_NOTES_RC4.md` (uk 462, en 448, de 487, ru 479, es 464). ~~`mapping.txt` **не завантажено**.~~ _(Хибно: mapping є в Play автоматично, див. оновлення 2026-12-04.)_
- Далі: розд. C `RC4_CHECKLIST.md` після схвалення Google (оновити з Play → 1.0.3, панель, «+», без збоїв) — **чекає**.
- **Беклог / відкриті питання Власнику (також `OWNER_INBOX.md`, п. 13–15):**
  - **(а) Перед production-випуском — бойові AdMob ID.** `admob.properties` лише на ПК Власника, поза git (`docs/release/ADMOB_SETUP.md`). Рекомендація: окремий крок «production-збірка» з перевіркою (1) у production-AAB немає тестових ID (`ca-app-pub-3940256099942544`), (2) збірки для закритих тестів лишаються з тестовими ID. Не раніше рішення Власника про production.
  - **(б) Після схвалення 1.0.3 — опис у Play.** Повернути правдиву фразу про збережені підписи (до 3, зберігаються лише на пристрої), 5 мов, перед тим звірити з кодом (`SignatureLibrary.MAX_SIGNATURES`, правила бекапу). Агент готує чернетку в `STORE_LISTING.md`, вставляє Власник.
  - **(в) mapping-файл з кожним AAB.** Додано крок у новий `docs/release/RC_CHECKLIST_TEMPLATE.md` (розд. A п. 5, розд. C п. 2). Для 1.0.3 рекомендація: дозавантажити `mapping-1.0.3-4.txt` (лежить поза репозиторієм у `anti-pdf-releases\rc4-1.0.3\`) — App bundle explorer → версія 4 → файл деобфускації.
- НЕ ПЕРЕВІРЕНО: розд. C (до схвалення); бойова реклама; TalkBack; Android 9–11; планшет; екрани < 384 dp і великий шрифт.

## Оновлення 2026-12-03: RC4 (1.0.3, код 4) — гілка `release/rc4`, AAB зібрано, телефон `rc4qa` чекав Власника (див. вище: пройдено, надіслано в Play)
- Перед RC4 за рішенням Власника злито чистку зауважень QA Н-8/Н-9 (PR #84 `0703b1e`, QA #85 `84e20e3`) — **закрито**. Іконку «Скасувати» не змінюємо (UX-спостереження лишається в беклозі; повернутися, якщо тестувальники плутатимуть).
- `release/rc4` від `main` `84e20e3`: `versionCode 4`, `versionName "1.0.3"`; примітки 5 мовами `docs/store/RELEASE_NOTES_RC4.md` (і в `STORE_LISTING.md` розд. 3a); чекліст `docs/release/RC4_CHECKLIST.md`.
- Числа (XML, JDK 21): app 525/0/0/0; core-pdf 137/0/0/1; lint 0/0/137; R8 без помилок.
- AAB: `C:\Users\cocro\AndroidStudioProjects\anti-pdf-releases\rc4-1.0.3\app-release.aab`, 16 425 203 байти, SHA-256 `e5d17128…0a9217`, `jar verified.`; реклама тестова (`admob.properties` немає, як RC3); `mapping-1.0.3-4.txt` поруч (поза репозиторієм).
- R8-копія `com.savoj.volumpdf.anti.rc4qa` (`124a8e6`) **встановлена** на `RZCX326349A`; Play-версію не чіпали.
- Беклог RC4, що закриває цей випуск після розд. B: `ToolsViewModel` у release з R8 (п. B4), нічна тема в release (B10), бібліотека підписів у release і правила бекапу (A4 — правила в маніфесті; B9), нова панель у release (B6–B8), назви меню «+» (B11).
- Далі: незалежний QA → злиття `release/rc4` у main; Власник — розд. B на `rc4qa`, потім завантаження AAB у Alpha (розд. C).
- НЕ ПЕРЕВІРЕНО: розд. B на телефоні; бойова реклама; TalkBack; Android 9–11; планшет; екрани < 384 dp і великий шрифт.

## Оновлення 2026-12-03: назви пунктів меню «+» («Вставити») — гілка `feature/insert-menu-labels`
- Рішення Власника 2026-12-03: пункти меню «+» коротко, без «Додати». uk: «Зображення», «Порожня сторінка», «Сторінки з файлу», «Скан із камери»; en: Image, Blank page, Pages from file, Scan with camera; de: Bild, Leere Seite, Seiten aus Datei, Scan mit Kamera; ru: Изображение, Пустая страница, Страницы из файла, Скан с камеры; es: Imagen, Página en blanco, Páginas de un archivo, Escaneo con la cámara.
- Окремі рядки `insert_menu_*` (спільні `action_add_image`, `tool_insert_file`, `tool_scan_title` лишились у шторці інструментів, на вкладці «Інструменти» й екрані сканування без змін); невикористаний `place_add_page_short` замінено `insert_menu_blank_page`.
- **Беклог для RC4 (телефон):** у редагуванні «+» показує 4 пункти з новими назвами (окрема QA-копія не потрібна — змінено лише тексти). При створенні `RC4_CHECKLIST.md` додати до розд. B.

## Оновлення 2026-12-03: нова панель редагування D6 — телефон пройдено, злито в main `0676723`
- Власник на S24 Ultra (`RZCX326349A`): `EDIT_TOOLBAR_DEVICE_CHECKLIST.md` п. 1–12 «ок» (`5f5d74f`), R1–R3 «ок» (`00455f2`). Підпис знайдено з першого разу.
- Злито за словом Власника окремими PR, merge-комітами: PR #78 `feature/edit-toolbar-v2` (`003cb65`) → `88bf8de`; PR #79 `qa/edit-toolbar-v2` (QA кола 1–4, конфлікт у `project_log.md` — об'єднанням записів) → `0676723`. AGENTS.md, CLAUDE.md, конституція, профіль і `.agents` не змінювались; маркерів конфлікту немає.
- QA-копію видалено агентом: `adb -s RZCX326349A shell pm uninstall --user 0 com.savoj.volumpdf.anti.barqa` → Success; лишилась лише `com.savoj.volumpdf.anti` (Play-версію не чіпали).
- **Беклог для RC4:** нова панель редагування — перевірити в release-збірці з R8. При створенні `RC4_CHECKLIST.md` додати до розд. B.
- **Беклог (UX, Власник):** у п. 9 не був певен, яка стрілка — «Скасувати» внизу чи «←» угорі; довге натискання з назвою допомагає.
- **Беклог (QA коло 4, низькі):** Н-8 — застарілі коментарі в `ReaderActivity.kt` (≈ рядки 892, 1070, 1130) про панель «Не зберігати» замість «Відкинути»; Н-9 — текстовий тест не доводить виклик `leaveEdit`.
- НЕ ПЕРЕВІРЕНО: release-збірка з R8; екрани < 384 dp і великий системний шрифт; TalkBack.

## Оновлення 2026-12-03 (пізніше): панель D6 — телефон п. 1–12 «ок», чекає R1–R3 (у main НЕ злито)
- Власник на S24 Ultra, копія `5f5d74f`: п. 1–12 «ок»; підпис знайдено з першого разу; коло вибраного «доволі помітне».
- Правки за рішеннями Власника: «+» = «Вставити» (5 мов); питання при виході «Зберегти / Не зберігати / Скасувати» + тест `leaveEdit`; коло не змінене; кнопка панелі незбереженого — «Відкинути» (окремий рядок). Код `00455f2`.
- Числа на `00455f2` (XML): app 523/0/0/0; core-pdf 137/0/0/1; lint 0/0/137.
- QA-копія `anti-pdf-barqa-00455f2.apk` (SHA-256 `0b3178be…f28040`) зібрана, **не встановлена** (телефон не був підключений) — команда в `EDIT_TOOLBAR_DEVICE_CHECKLIST.md`.
- **Беклог (UX):** Власник у п. 9 не був певен, яка стрілка — «Скасувати» внизу чи «←» угорі; довге натискання з назвою допомагає.
- **Беклог для RC4 (після злиття):** нова панель редагування — перевірити в release-збірці з R8.
- НЕ ПЕРЕВІРЕНО: R1–R3; вузькі екрани < 384 dp і великий шрифт; TalkBack; CI.

## Оновлення 2026-12-03: нова панель редагування D6 — гілка `feature/edit-toolbar-v2`, чекає телефона (у main НЕ злито)
- Проблема Власника: важко знайти підпис. Рішення Власника 2026-12-03 (специфікація A–H) — `DECISIONS.md`.
- Фаза 1 (захисна сітка, 8 типів розмітки) злита: PR #76 `fb97b9a`, звіт QA PR #77 `7c17c95`.
- Фаза 2: `4cd7cc2` + `5f5d74f`; QA коло 1 — **QA Verified (код)** (`qa/edit-toolbar-v2` `5092492`), коло 2 на `5f5d74f` — **QA Verified (код)** (`6b9443d`).
- Числа на `4cd7cc2` (XML, JDK 21): app 519/0/0/0; core-pdf 137/0/0/1; lint 0/0/137.
- QA-копія `com.savoj.volumpdf.anti.barqa` (`anti-pdf-barqa-5f5d74f.apk`, SHA-256 `1f3146e4…6d771`) **встановлена** на `RZCX326349A`, `edit-demo.pdf` у `Download`. Чекліст: `docs/release/EDIT_TOOLBAR_DEVICE_CHECKLIST.md`.
- Питання Власнику: 48 dp на екранах < 384 dp; «←» виходить із режиму; перше натискання «Підпис» відкриває шторку; контраст кола активного інструмента; «Додати» vs «Вставити».
- Версію, дозволи, рекламу, Play Console не змінювали; нових залежностей немає (4 іконки Material Symbols, Apache-2.0, `THIRD_PARTY.md`).
- НЕ ПЕРЕВІРЕНО: усе на телефоні; CI; вузькі екрани.

## Оновлення 2026-12-03: бібліотека підписів — телефон пройдено, злито в main `ed9467d`
- Власник на Galaxy S24 Ultra (`RZCX326349A`), нова QA-копія `sigqa` з `af47783` (попередню Власник видалив, підписи з нуля; встановлено з `-s RZCX326349A`, бо підключений і емулятор): 7а «ок», 7б «ок», швидкий повтор п. 2 «ок». Разом із п. 1–6, 8 на `67ed17a` `SIGNATURE_DEVICE_CHECKLIST.md` **ПРОЙДЕНО** повністю.
- `feature/signature-library` `ffe32a0` відповідала main `480fa2a` (main — предок, оновлення не потрібне). Злито за словом Власника окремими PR, merge-коміти без squash і без force: #72 `feature/signature-library` → `4ff45fc`; #73 `qa/signature-library` → `ed9467d` (додає лише звіт QA). Конфліктів не було. Після кожного злиття: AGENTS.md, CLAUDE.md, конституція uk/en, профіль, `.agents/**` без змін (хеш ls-tree як у `480fa2a`); `<<<<<<<` немає; рядки `project_log.md` з `480fa2a` усі на місці.
- QA-копію видалено агентом: `adb -s RZCX326349A shell pm uninstall --user 0 com.savoj.volumpdf.anti.sigqa` → Success; лишилась лише `com.savoj.volumpdf.anti` (Play-версію не чіпали). `user 150` з `adb shell` недоступний (`SecurityException`) — НЕ ПЕРЕВІРЕНО. `Download/sign-demo.pdf` на телефоні лишився.
- Числа на коді `main` `ed9467d` (XML Gradle, JDK 21 jbr-21.0.11, `--max-workers=2 --rerun-tasks`): app 496/0/0/0; core-pdf 137/0/0/1 (debug; release-варіант так само 137/0/0/1); lint 0 errors/0 fatal/139 warnings; `assembleDebug` BUILD SUCCESSFUL.
- **Беклог для RC4 (новий):** бібліотека підписів (`filesDir/signatures`, виключено з бекапу й перенесення): перевірити в release-збірці з R8, зокрема що `data_extraction_rules` (і `backup_rules`) підхоплюються. При створенні `RC4_CHECKLIST.md` додати до розд. B (разом із `ToolsViewModel` і нічною темою).
- **Беклог для опису магазину (після випуску RC4):** повернути в опис фразу про збережені підписи (до 3, ставити одним дотиком) — тепер вона буде правдою; перед поверненням звірити з кодом (`SignatureLibrary.kt` `MAX_SIGNATURES = 3`, шторка `SignatureBottomSheetDialogFragment.kt`) і з версією, що реально вийшла в Play. Запис також у `docs/store/STORE_LISTING.md` розд. 10.
- Урок у `LESSONS.md` п. 30: коли підключено телефон і емулятор, у кожній команді adb для Власника `-s <серійний номер>`.
- Версію, дозволи, рекламу, Play Console не змінювали; нових залежностей немає. Відкрите: `OWNER_INBOX.md` п. 10–12.
- НЕ ПЕРЕВІРЕНО: release-збірка з R8; фактичне виключення з бекапу/перенесення; відновлення після завершення процесу системою; великий шрифт; TalkBack; Android 9–11; планшет.

## Оновлення 2026-12-03: підпис при повороті — гілка `feature/signature-library`, чекала повторної перевірки (на той момент у main НЕ злито; злито пізніше, див. вище)
- Власник на S24 Ultra (QA-копія `sigqa` з `67ed17a`, `sign-demo.pdf`): `SIGNATURE_DEVICE_CHECKLIST.md` п. 1–6, 8 «ок»; п. 7 (поворот) **не пройдено** — шторка стискалась, підпис розтягувався вшир. Причини: давня вада масштабування (є й у Play 1.0.2) і нова тісна розкладка в landscape.
- Виправлено: однаковий масштаб по обох осях із центруванням (чиста модель `SignatureStrokes.kt`, 14 юніт-тестів); landscape у дві колонки, поле ≥ 160 dp, вміст прокручується; стан формату 2 (старий ігнорується). Коміти `1f8410a`, `5f45bea`, `7a6ae50`, `af47783`; оновлено від main `7627065`.
- QA (незалежні субагенти): кола 4–6, **QA Verified (код)** на `af47783` (`qa/signature-library` `67d5762`); Н-6..Н-9 виправлено.
- Числа на `af47783` (XML, JDK 21, `--max-workers=2 --rerun-tasks`): app 496/0/0/0; core-pdf 137/0/0/1; lint 0/0/139; `assembleDebug` BUILD SUCCESSFUL.
- Нова QA-копія `C:\Users\cocro\AndroidStudioProjects\qa-apks\anti-pdf-sigqa-af47783.apk` (`com.savoj.volumpdf.anti.sigqa`, 3/1.0.2, SHA-256 `772906a8bbc87c3c18543c751badd0e1fd0f845a9ff16ef6b9a4cde6bd628012`); телефон не був підключений — НЕ встановлено; команда (поверх старої, підписи лишаються) у чеклісті, розд. «Повторна перевірка 2026-12-03».
- Далі: Власник — 7а, 7б, швидкий повтор п. 2; після «ок» злити окремими PR. Відкрите: `OWNER_INBOX.md` п. 11–12.
- Версію, дозволи, рекламу, Play Console не змінювали; нових залежностей немає.
- НЕ ПЕРЕВІРЕНО: поворот і дві колонки на телефоні; відновлення після завершення процесу системою; великий шрифт; TalkBack; Android 9–11; планшет.

## Оновлення 2026-12-02 (вечір): опис магазину опубліковано в Play, 26 країн у закритому тесті
Факти від Власника й координатора (звірено в Play Console координатором; агенти Play Console не відкривали):
- **Надіслані зміни №5** (2026-12-02 13:26, опубліковано 13:35): «Закрите тестування - Alpha → Країни або регіони: додано 24 країни». Разом націлено 26 країн: Іспанія, Австрія, Бельгія, Бенін, Ватикан, Велика Британія, Естонія, Казахстан, Латвія, Литва, Марокко, Мексика, Німеччина, Польща, Португалія, Росія, Словенія, Сполучені Штати, Угорщина, Узбекистан, Україна, Філіппіни, Хорватія, Чехія, Швейцарія, Швеція. `OWNER_INBOX.md` п. 7 закрито.
- **Рішення Власника за `STORE_LISTING.md` розд. 8** (п. 8 закрито): назва «Anti PDF: читалка й редактор»; «Android 12+» лишити; «PDF із паролем» лишити; мови магазину — усі 5 (uk, en-US, de-DE, ru-RU, es-ES), бо 26 країн (змінює попередню рекомендацію «лише англійська»). `DECISIONS.md` 2026-12-02.
- **Надіслані зміни №6** (2026-12-02 20:20, «Дані для Google Play», «Опубліковано»): основна сторінка uk оновлена (назва, короткий і повний опис v2); додано en-US, de-DE, ru-RU, es-ES з назвами варіанта A (розд. 1) і описами з розд. 3. Довжини (назва/короткий/повний): uk 28/68/1773, en 25/62/1725, de 28/74/1855, ru 28/68/1798, es 25/67/1996 — збігаються з документом. У Play прибрано markdown (`**`), в uk додано тире «Anti PDF – це …». Графіку, скриншоти, декларацію про ШІ («Не позначати об'єкти») не змінювали. Неправдиве «Власний підпис, який можна використовувати знову» з Play прибрано. Подробиці: `STORE_LISTING.md` розд. 9.
- **Закритий тест:** Play Console показує 12 тестувальників, зареєстрованих протягом 10 днів із 14 (стан на 2026-12-02 вечір).
- **Відкрите:** Мексика є серед країн, а мовної версії es-419 немає — `OWNER_INBOX.md` п. 10 (рекомендація: додати es-419 з текстом es-ES).
- Код, версію, дозволи, рекламу не змінювали; Gradle не запускали (лише документи).

## Оновлення 2026-12-02: нічна тема — телефон ок, злито в main `25e6766`
- Власник перевірив QA-копію `com.savoj.volumpdf.anti.nightqa` (`646d36e`) на Galaxy S24 Ultra на вигаданому `night-theme-demo.pdf`: `NIGHT_THEME_DEVICE_CHECKLIST.md` п. 1–5 і 7 «ок»; п. 6 зараховано в п. 2 (у Play-версії заголовок жовтий — стара вада, у QA-копії синій; звичайний текст і фон однакові); додатковий п. 8 (від координатора, тепер постійний у чеклісті): жовтий хайлайтер, намальований у денній темі й збережений, у нічній темі видно добре.
- `feature/night-theme-keep-hue` (`6ecf2fc`) відповідала main `4e3901e` (main не пішов уперед, оновлення не потрібне). Злито за словом Власника окремими PR, merge-коміти без squash і без force: #64 `feature/night-theme-keep-hue` `9641b59`; #65 `qa/night-theme-keep-hue` `25e6766` (додає лише звіт QA). AGENTS.md, CLAUDE.md, конституція, профіль, `.agents/**` без змін; `<<<<<<<` немає; рядки журналу на місці.
- QA-копію видалено з телефона агентом: `adb -s RZCX326349A shell pm uninstall --user 0 com.savoj.volumpdf.anti.nightqa` → Success; лишилась лише `com.savoj.volumpdf.anti` (Play-версію не чіпали). Профіль 95 після видалення НЕ ПЕРЕВІРЕНО (`SecurityException`). Демо-файл `Download/night-theme-demo.pdf` на телефоні лишився (Власник прибере сам, якщо захоче).
- Відомі обмеження: жовте в нічній темі стає темно-оливковим (46,46,0), але на телефоні жовтий хайлайтер видно добре; для дуже насичених кольорів біля краю відтінок може зсунутися до ~37°. Справжні фото у PDF на телефоні НЕ ПЕРЕВІРЕНО.
- Числа на `main` `25e6766` (XML Gradle, JDK 21 jbr-21.0.11, `--max-workers=2 --rerun-tasks`): app 465/0/0/0; core-pdf 137/0/0/1; lint 0 errors/0 fatal/140 warnings; `assembleDebug` BUILD SUCCESSFUL (прогін на `a7fbd94`, дерево файлів ідентичне `25e6766`).
- **Беклог для RC4 (новий):** нічна тема зберігає колір (PR #64): перевірити в release-збірці з R8. При створенні `RC4_CHECKLIST.md` додати до розд. B (разом із пунктом про `ToolsViewModel`).
- НЕ ПЕРЕВІРЕНО: справжні фото у PDF; виділення тексту в нічній темі; нічна тема в release з R8; профіль 95; TalkBack; Android 9–11; планшет; зміст надісланих змін №5.

## Оновлення 2026-12-02: нічна тема зберігає відтінок — гілка `feature/night-theme-keep-hue` (на той момент у main НЕ злито; злито пізніше, див. вище)
- Проблема: нічна матриця інвертувала кожен канал окремо (-0.82·c + 225), тому відтінок перевертався: індиго-заголовок #3949AB ставав оливково-жовтим (скриншот `phone_05_night_theme.png` у гілці `docs/store-graphics`).
- Зміна (`ReadingThemeLogic.kt`): нічна матриця = та сама інверсія (коефіцієнти не змінено), а після неї поворот відтінку на 180° (стандартна hue-rotate 0.213/0.715/0.072; рядки в сумі 1, тому сірі не змінюються). Підсумок = -0.82·H, зсув 225. #3949AB → (146,159,240), відтінок 231.6° → 231.7°. Білий → #101010, чорний → #E1E1E1, як раніше. `filteredBackgroundPreimage` тепер розв'язує повну систему 3x3 (прообраз ночі той самий #FCFCFC, сепії той самий). Денна тема, сепія, фон 0xFF121212 — без змін. Обмеження (є в KDoc): для насичених кольорів біля краю обрізання каналів зсуває відтінок до ~37°; жовте стає темно-оливковим (46,46,0).
- Тести: новий `ReadingThemeNightHueTest` (5): усі сірі 0..255 як стара матриця (±1); #3949AB, червоний, зелений, небо ±15°; обрізання 0..255 як у `ColorMatrixColorFilter`; день, сепія, прообраз без змін. Старі тести й пороги контрасту не змінено.
- Коміти: `1428e8e` (зміна), `646d36e` (виправлення Н-1..Н-3 QA). QA незалежним субагентом: коло 1 **QA Verified (код)**, 3 низькі (`7865823`); коло 2 **QA Verified (код)**, нових дефектів немає (`9f91e26`, гілка `qa/night-theme-keep-hue`).
- Числа на `646d36e` (XML Gradle, JDK 21 jbr-21.0.11, `--max-workers=2 --rerun-tasks`): app 465/0/0/0; core-pdf 137/0/0/1; lint 0 errors/0 fatal/140 warnings; `assembleDebug` BUILD SUCCESSFUL.
- QA-копія: debug з `646d36e` з тимчасовим `applicationIdSuffix ".nightqa"` (файл відкочено, `git diff` порожній); `aapt2`: `com.savoj.volumpdf.anti.nightqa`, versionCode 3, 1.0.2, «Anti PDF»; `C:\Users\cocro\AndroidStudioProjects\qa-apks\anti-pdf-nightqa-646d36e.apk`, SHA-256 `b3003faf5ba0b0e7ff581b7abbcdbed513224de6ad443dcd6b202898dd1459ca`. Встановлено агентом на S24 Ultra (`adb install --user 0`: Success); Play-версію не чіпали; профіль 95 НЕ ПЕРЕВІРЕНО (`SecurityException`). Вигаданий демо-PDF `night-theme-demo.pdf` (без особистих даних) лежить у `qa-apks` і в `Download` на телефоні.
- Чекліст: `docs/release/NIGHT_THEME_DEVICE_CHECKLIST.md` (7 пунктів). Злиття лише після проходження Власником. Після злиття QA-копію видалити (`pm uninstall --user 0 com.savoj.volumpdf.anti.nightqa`).
- НЕ ПЕРЕВІРЕНО: вигляд на телефоні; справжні фото у PDF; помітність жовтої розмітки, підсвітки пошуку й виділення в нічній темі; TalkBack; Android 9–11; планшет.

## Оновлення 2026-12-02 (пізно вночі): поворот зображень — телефон 1–9 ок, злито в main `37d8584`
- QA-копію `com.savoj.volumpdf.anti.rotqa` (з `c99faea`) Власник встановив на Galaxy S24 Ultra (`adb install --user 0`: Success; у профілі 95 копії немає) і пройшов `docs/release/ROTATE_DEVICE_CHECKLIST.md`: пункти 1–9 усі «ок» (за повідомленням Власника, 2026-12-02).
- Гілку оновлено від main `86b9590` merge-комітом `2f584f3` (конфліктів немає; код відносно перевіреного на телефоні `c99faea` той самий, додано лише `StringsParityTest.kt` з main). XML (JDK 21): app 460/0/0/0, core-pdf 137/0/0/1, `assembleDebug` BUILD SUCCESSFUL.
- Злито за словом Власника, окремими PR, merge-коміти без squash і без force: #60 `codex/rotate-scan-and-reader-image` `7fe1672`; #61 `qa/rotate-scan-and-reader-image` `37d8584`. Правила (AGENTS.md, CLAUDE.md, конституція, профіль, `.agents/**`) без змін; `<<<<<<<` немає; рядки журналу на місці.
- **Що ця гілка робить і чого НЕ робить:** лише кнопка повороту ↻ у списку «Зображення у PDF» рахує кут через спільну `ImageRotationHelper.nextClockwise` (+3 юніт-тести). Вона **НЕ додає** поворот у «Сканувати» і **НЕ додає** нового повороту в читалці (кнопки повороту вставленого зображення в читалці були й раніше). Поворот у «Сканувати» (зокрема запасний шлях з галереї без повороту) лишається в беклозі.
- QA-копію видалено з телефона агентом: `adb -s RZCX326349A shell pm uninstall --user 0 com.savoj.volumpdf.anti.rotqa` → Success; після цього `pm list packages com.savoj.volumpdf.anti` показує лише `com.savoj.volumpdf.anti` (Play-версію не чіпали). APK лишився в `C:\Users\cocro\AndroidStudioProjects\qa-apks\`. Перевірка профілю 95 з `adb shell` повернула `SecurityException` (немає доступу оболонки), тому після видалення стан профілю 95 агентом НЕ ПЕРЕВІРЕНО (до видалення, за Власником, копії там не було).
- Числа на коді `main` `37d8584` (після злиття; XML Gradle, JDK 21, `--max-workers=2 --rerun-tasks`): app 460/0/0/0; core-pdf 137/0/0/1; lint 0 errors/0 fatal/140 warnings; `assembleDebug` BUILD SUCCESSFUL.
- **Беклог для RC4 (новий):** `ToolsViewModel` тепер має конструктор із `@JvmOverloads` і lazy-репозиторій (PR #41). У debug і тестах ок; у release-збірці з R8 на телефоні НЕ ПЕРЕВІРЕНО. Перед RC4 перевірити, що вкладка «Інструменти» і кожен інструмент відкриваються в release-збірці. Шаблону `RC4_CHECKLIST.md` ще немає: при його створенні цей пункт додати до розд. B.
- НЕ ПЕРЕВІРЕНО: зміст надісланих змін №5; `ToolsViewModel` у release з R8; TalkBack; Android 9–11; планшет; PNG/WebP; поворот у сканері Google.

## Оновлення 2026-12-02 (ніч): рішення Власника виконано, main `e83402f` зелений, QA-копія `rotqa` чекає телефона
- Рішення Власника (`DECISIONS.md` 2026-12-02): згоден з рекомендаціями `OWNER_INBOX.md` розд. «2026-12-02» п. 1–6 і 9; п. 7 і 8 відкриті.
- Злито окремими PR, merge-коміти без squash і без force (PR → merge SHA): #43 `qa/backlog-es-plurals` `b90be4f`; #44 `qa/backlog-licenses-error-test` `3b0bfa1`; #45 `qa/backlog-no-invalidate-optionsmenu-test` `853037d`; #46 `qa/backlog-portrait-feature` `f242df1`; #47 `qa/backlog-release-no-admob-test` `e415e91`; #48 `qa/feature-audit` `1dce4fb`; #49 `qa/o1-image-page-size` `f9c7329`; #50 `qa/rc3-play-declarations` `bcbf88b`; #51 `qa/release-rc3` `c9dd56e` (усі 9 змінюють лише `docs/`); #52 `docs/lessons-night3` `d6b309a`; #53 `qa/lessons-night3` `2104f2d`; #54 `fix/parity-plurals` `0239e95` (лише тест + журнал; оновлено від main `68d7b16`); #55 `qa/parity-plurals` `e83402f`; #56 `docs/rc3-device-gate-passed` `cd89162`; #57 `qa/rc3-device-gate-passed` `fb87cb0`.
- QA (незалежні субагенти): `docs/lessons-night3` — QA Verified (`3c38a34`); `fix/parity-plurals` — QA Verified, 2 низькі дефекти тесту (`21b9e92`); `docs/rc3-device-gate-passed` — коло 1 «Не верифіковано» (С-1: чекліст описував мініатюру фото замість значка; Н-1..Н-3), виправлено `2906ea7`, коло 2 QA Verified (`ebb8b0b`; Н-4 «хрестик» → «значок кошика» виправлено в цій гілці).
- Після кожного злиття: AGENTS.md, CLAUDE.md, конституція uk/en, профіль, `.agents/**` без змін (ls-tree як у `590a617`); `<<<<<<<` немає; рядки `project_log.md` з `590a617` усі на місці. Конфлікти лише в `project_log.md` (об'єднання записів).
- Числа на `main` `e83402f` (після злиття всього коду; далі лише документи, `git diff e83402f fb87cb0 -- app core-pdf gradle build.gradle.kts settings.gradle.kts` порожній), XML Gradle, JDK 21 jbr-21.0.11, `--max-workers=2 --rerun-tasks`: app 457/0/0/0; core-pdf 137/0/0/1; lint 0 errors/0 fatal/140 warnings; `assembleDebug` BUILD SUCCESSFUL.
- QA-копія повороту: debug з `codex/rotate-scan-and-reader-image` `c99faea` з тимчасовим `applicationIdSuffix ".rotqa"` (файл відкочено, `git diff` порожній); `aapt2`: package `com.savoj.volumpdf.anti.rotqa`, versionCode 3, 1.0.2, label «Anti PDF»; файл `C:\Users\cocro\AndroidStudioProjects\qa-apks\anti-pdf-rotqa-c99faea.apk`, SHA-256 `544561439f53511e61c08937e24a867658d61fb49e21717a85200e24c817ba94`. `adb devices` порожній — НЕ встановлено. Команда для Власника (PowerShell, одна): `$adb="$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"; & $adb install --user 0 "C:\Users\cocro\AndroidStudioProjects\qa-apks\anti-pdf-rotqa-c99faea.apk"; & $adb shell pm list packages --user 95 com.savoj.volumpdf.anti.rotqa`. Якщо останній рядок покаже пакет, наступний крок агента: `pm uninstall --user 95 com.savoj.volumpdf.anti.rotqa`. Play-версію `com.savoj.volumpdf.anti` не чіпати. Гілку не зливати до проходження `ROTATE_DEVICE_CHECKLIST.md`.
- НЕ злито й не видалено: нічні `docs/night2-branches-summary`, `docs/night3-close-session`, `docs/night3-progress`, `docs/rc3-close-session`; `docs/store-graphics`; старі `qa/*` 14–19.11; `codex/rotate-scan-and-reader-image` і `qa/rotate-scan-and-reader-image`.
- Беклог (з QA parity-plurals): (Н-1) тест plurals порівнює лише набір типів, не кількість/позиції аргументів (`%d Seite %d` проходить); (Н-2) рядків `string-array` немає, тест масивів зараз нічого не перевіряє, а старий тест `every plural item keeps the number placeholder` бере всі `<item>`, не лише з `plurals`. Окремо (давнє обмеження, не з цієї гілки і не частина Н-2): регекс `specs()` не бачить `%.1f`/`%02d`. Це обмеження **лишається** (не виправлено); 2026-12-02 за QA `owner-decisions` Н-2 уточнено лише запис — до якого дефекту воно належить.
- Версію, дозволи, рекламу, Play Console не змінювали; нових залежностей немає.
- НЕ ПЕРЕВІРЕНО: зміст надісланих змін №5; встановлення `rotqa` і поведінка повороту на телефоні; «Друкувати» на телефоні; TalkBack; Android 9–11; планшет; PNG/WebP.

## Оновлення 2026-12-02 (вечір): RC3 схвалено, перевірка на телефоні пройдена, гілки злито в main `b0f9813`
- Google схвалив RC3: у Play Console «Надіслані зміни» №4 (2026-11-26, «Закрите тестування - Alpha») мають статус «Опубліковано» (за повідомленням Власника).
- Надіслані зміни №5 (2026-12-02 13:26, «Закрите тестування - Alpha», «Опубліковано»): що саме в них, **НЕ ПЕРЕВІРЕНО** (Власник не уточнив).
- Власник пройшов `docs/release/RC3_CHECKLIST.md` розд. B на телефоні з 1.0.2 з Play Alpha: пункти 1–10 усі «ок».
- За словом Власника злито в `main` окремими PR, merge-коміти без squash і без force (PR → merge SHA): #28 `docs/store-listing-v2` `994c99e`; #29 `docs/audit-d8-fix` `fe06ec7`; #30 `qa/audit-d8-fix` `bd36174`; #31 `docs/research-ocr` `5b08db2`; #32 `qa/research-ocr` `a8039c0`; #33 `docs/research-password-protect` `edbabc5`; #34 `qa/research-password-protect` `f54bc5f`; #35 `docs/research-exif-mirror` `5136297`; #36 `qa/research-exif-mirror` `79d33d6`; #37 `codex/backlog-print-label` `77a83a5`; #38 `qa/backlog-print-label` `b250afc`; #39 `codex/backlog-unused-tools-group-strings` `29c4b5d`; #40 `qa/backlog-unused-tools-group-strings` `03d444e`; #41 `codex/backlog-vm-rotation-test` `bdc3629`; #42 `qa/backlog-vm-rotation-test` `b0f9813`. Розділ «опис магазину v2 — у main НЕ злито» нижче втратив чинність.
- Після кожного злиття: AGENTS.md, CLAUDE.md, конституція (uk, en), профіль, `.agents/**` без змін (ls-tree збігається з `590a617`); маркерів `<<<<<<<` немає; жоден рядок `project_log.md` з `590a617` не зник. Конфлікти були лише в `project_log.md` (вирішено об'єднанням записів).
- Числа на `main` `b0f9813` (XML Gradle, JDK 21 jbr-21.0.11, `--max-workers=2`, `--rerun-tasks`): app 455/0/0/0; core-pdf 137/0/0/1; lint 0 errors/0 fatal/140 warnings; `assembleDebug` BUILD SUCCESSFUL.
- НЕ злито: `codex/rotate-scan-and-reader-image` і її QA-запис `qa/rotate-scan-and-reader-image` (`f9e8ab4`) (змінює поведінку на екрані; QA Verified код). Оновлено від main (`c99faea`, звичайний push): app 458/0/0/0, core-pdf 137/0/0/1. Чекліст для телефона: `docs/release/ROTATE_DEVICE_CHECKLIST.md` (QA-копія `com.savoj.volumpdf.anti.rotqa`, APK не встановлювався).
- НЕ злито (немає QA Verified або застарілі): нічні звіти `docs/night2-branches-summary`, `docs/night3-close-session`, `docs/night3-progress`, `docs/rc3-close-session`; `docs/store-graphics`; `fix/parity-plurals`; старі `qa/*` 14–19.11. QA-записи до коду, злитого 25.11 (`qa/backlog-es-plurals`, `-licenses-error-test`, `-no-invalidate-optionsmenu-test`, `-portrait-feature`, `-release-no-admob-test`, `qa/feature-audit`, `qa/o1-image-page-size`, `qa/rc3-play-declarations`, `qa/release-rc3`) не злито: дію заблоковано перевіркою дозволів середовища (не було в явному списку Власника) — рішення Власника (`OWNER_INBOX.md` розд. «2026-12-02»).
- Версію, дозволи, рекламу, Play Console не змінювали; нових залежностей немає.
- **Далі:** рішення Власника за `OWNER_INBOX.md` (розд. «2026-12-02») і `STORE_LISTING.md` розд. 8; device gate rotate за чеклістом.
- НЕ ПЕРЕВІРЕНО: зміст надісланих змін №5; TalkBack; Android 9–11; планшет; PNG/WebP; поведінка rotate-гілки на телефоні; «Друкувати»/«Печатать» у шторці читалки на телефоні.

## Оновлення 2026-12-02: опис магазину v2 — QA Verified, у main НЕ злито
- Гілка `docs/store-listing-v2` (від `main` `590a617`), коміти `7f0a809`, `69ad407`: `STORE_LISTING.md` і `STORE_ASSETS_DRAFT.md` звірено з кодом за файлом і рядком; виправлено підпис («один раз»), назви пензлів, водяні знаки за мовами, 3 рівні стиснення, Android 13+ для вибору мови; 3 варіанти назви й підписи до 8 скриншотів на 5 мов.
- Незалежний QA: QA Verified (2 кола). Код, версія, Play Console не змінювались.
- Не злито: чекаємо схвалення RC3 від Google (правило вище). Рішення Власника: `STORE_LISTING.md` розд. 8.
- НЕ ПЕРЕВІРЕНО: «Android 12+» для пошуку; сканер Google без мережі і чи лише на пристрої; регіони UMP.

## Оновлення 2026-11-26: RC3 (1.0.2, код 3) надіслано на перевірку в Google
- Власник зібрав підписаний AAB з `main` `c65e367` (`BUILD SUCCESSFUL`): 16 383 797 байтів, 2026-11-26 05:01, SHA-256 `3C53616805A1FA2B00000E718177B7A5189C3690B2589D3D9397B444AEAA9B2A` (звірено координатором з файлом на диску); `versionCode="3"`, `versionName="1.0.2"`; `jar verified.`
- Підпис: за звітом Власника, SHA-256 сертифіката збігається з ключем завантаження в Play Console. Реклама в збірці тестова (`admob.properties` немає).
- 2026-11-26 о 16:3x (час за повідомленням Власника) випуск надіслано на перевірку: «Закрите тестування - Alpha», 3 (1.0.2), примітки лише `<uk>`; швидка перевірка Google пройдена. Режим керованої публікації вимкнено (за скріншотом): після схвалення випуск стане доступним тестувальникам сам.
- Data safety (звіт Власника, крок 6): мета «Аналітика» для приблизного місцезнаходження є; відповідь про видалення даних «Ні». Старий відкритий пункт `PLAY_DECLARATIONS_RC3_REVIEW.md` розд. 2 п. 2 закрито.
- Нічні гілки у `main` НЕ злиті: чекають схвалення Google і перевірки на телефоні.
- **Далі:** дочекатися схвалення; Власник встановлює 1.0.2 з Alpha і проходить `docs/release/RC3_CHECKLIST.md` розд. B по одному пункту.
- НЕ ПЕРЕВІРЕНО: рішення Google; release на телефоні (запуск з R8, реклама, UMP, ліцензії, друк, збереження копії, зображення й скани); TalkBack; Android 9–11; планшет.

## Оновлення 2026-11-25 (RC3 злито в main): 1.0.2 (код 3), наступний крок «збираємо RC3»
- За словом Власника злито окремими PR, merge-коміти без squash і без force: `release/rc3` (PR #24, merge `56662e8`) і `docs/rc3-play-declarations` (merge `544d967`, main). Перед злиттям виправлено примітки RC3 (`09b3f6c`): точне формулювання про A4, конкретний зміст, лише `<uk>` 439 символів; QA Verified (`qa/release-rc3` `7f9d06a`).
- Перевірено на main: versionCode 3, versionName "1.0.2"; у коді відносно `fb99f35` змінено лише версію; merged-маніфест release: 9 дозволів без змін відносно RC2 (QA: рівно 4 очікувані різниці — версія, uses-feature portrait, власні екрани ліцензій замість OssLicenses*); документи правил (AGENTS.md, CLAUDE.md, конституція, профіль) без змін; робоче дерево чисте. Числа (QA, XML): app 451/0/0/0, core-pdf 137/0/0/1, lint 0 errors/143 warnings. R8 bundleRelease без підпису пройшов; `.so` у AAB немає.
- Нічого не завантажено в Google Play, Play Console і телефон не чіпали. Підписану збірку робить Власник за `docs/release/RC3_BUILD_GUIDE.md`; далі `RC3_CHECKLIST.md`.
- НЕ ПЕРЕВІРЕНО: підпис ключем Власника і збіг відбитка; release на телефоні (R8, реклама, UMP, ліцензії, друк, збереження копії, фото і скани); `uses-feature` і Data safety у Play Console; TalkBack, Android 9–11, планшет.

## Оновлення 2026-11-25 (RC3): `release/rc3`, версія 1.0.2 (код 3), готово до QA
- Гілка `release/rc3` від `main` `fb99f35`: змінено лише `versionCode` 2->3 і `versionName` 1.0.1->1.0.2; додано `RELEASE_NOTES_RC3.md`, `RC3_BUILD_GUIDE.md`, `RC3_CHECKLIST.md`. PR/злиття не робились, у Play нічого не завантажено.
- XML (JDK 21): app 451/0/0/0; core-pdf 137/0/0/1; lint 0 errors/143 warnings. Маніфест release RC3 проти RC2: дозволи, queries, intent-filters без змін; нове лише uses-feature portrait required=false і дві внутрішні activity ліцензій (замість двох gms OssLicenses). R8 пройшов (непідписаний AAB 16 320 010 байт); `.so` у AAB немає (16 KB: нічого перевіряти).
- Без `admob.properties` release зібрано з тестовими ID (правильна політика); справжній реліз Власник збирає на своєму ПК.
- НЕ ПЕРЕВІРЕНО: підпис ключем Власника; release на телефоні; QA немає; примітки лише `<uk>` (439 символів; рішення Власника).

## Оновлення 2026-11-25 (усе злито): стан main `951f697`
- За словом Власника злито в `main` окремими PR, merge-коміти без squash і без force (SHA merge): R1 `2111870` (#14); O-1 `a76f664` (#16); es-plurals `ea3848c` (#17); portrait `6b43999` (#18); no-invalidate-optionsmenu-test `0710610` (#19); release-no-admob-test `ea5c885` (#20); licenses-error-test `0d7ee1f` (#21); docs/feature-audit `951f697` (#22). Версію не змінювали, у Google Play нічого не публікували. Попередній розділ «у main НЕ зливати» втратив чинність.
- Документи правил (AGENTS.md, CLAUDE.md, конституція, профіль, .agents) збігаються з версією до злиттів. Конфлікти були лише в `docs/project_log.md` (вирішені об'єднанням записів).
- Числа на злитому main (XML Gradle, JDK 21): app 451/0/0/0; core-pdf 137/0/0/1; lint 0 errors/0 fatal/143 warnings.
- Беклог (записано): (1) тест, що `ToolsViewModel.executeImagesToPdf` передає кути повороту в рушій, а також `rotateFileAt` і видалення (борг QA O-1, L5); (2) D-8 аудиту: зсунутий номер рядка AUDIT §4 T5; (3) `DATA_SAFETY.md:14` застарілий (залежність oss-licenses видалена в D1): передати ролі «Монетизація і Google Play»; (4) дзеркальні EXIF 2/4/5/7 лише повертаються (L6); (5) EXIF/PNG/WebP, поворот у «Сканувати» і при додаванні зображення в читалці — не робилось; (6) «Друк» у шторці читалки без перейменування на «Друкувати»; (7) невикористані рядки tools_group_*.
- НЕ ПЕРЕВІРЕНО: TalkBack; Android 9–11; планшет; PNG/WebP; реальна release-збірка без `admob.properties`; фільтрація пристроїв у Play Console для `uses-feature`.

## Оновлення 2026-11-25 (O-1, device gate): пройдено на телефоні
- Збірка `com.savoj.volumpdf.anti.o1qa` на SHA `4188580`. Власник: O1-1 (фото з камери) ок; O1-2 (скан) спершу не ок (скан ML Kit обходив `imagesToPdf`, виправлено `8f80dee`), потім ок; O1-3 (альбомне ширше за A4) не ок → рішення Власника: зменшувати до ширини A4 і додати поворот зображення (`96adaba`), потім ок; «вертикальні фото лягають горизонтально» → автоповорот за EXIF (`4188580`), O1-4 ок; O1-5 (скан після EXIF) ок.
- QA Verified (код) у 4 кола (qa/o1-image-page-size, `175cb78`): core-pdf 137/0/0/1, app 438/0/0/0, lint 0 errors/149 warnings.
- У `main` НЕ злито: чекає слова Власника. Зміни контракту core-pdf: `imagesToPdf(..., rotationsDegrees = emptyList())`, ширина сторінки з зображення ≤595 pt, EXIF-автоповорот JPEG.
- НЕ ПЕРЕВІРЕНО: PNG/WebP, Android 9–11, планшет, TalkBack, дзеркальні EXIF, тест ViewModel (L5).

## Оновлення 2026-11-25: O1-4 (EXIF) у `codex/fix-o1-image-page-size` (готово до QA)
- `imagesToPdf` і `appendFiles` враховують EXIF Orientation JPEG (чистий парсер `ExifOrientation`); сумарний кут = EXIF + ручний; дзеркало ігнорується. Контракт core-pdf без нових параметрів.
- XML: app 438/0/0/0; core-pdf 137/0/0/1; lint 0 errors/149 warnings. НЕ ПЕРЕВІРЕНО на телефоні; QA немає; у main не злито.

## Оновлення 2026-11-25: O1-3 у `codex/fix-o1-image-page-size` (готово до QA)
- Геометрія сторінки із зображення змінена: ширина <= 595 pt і висота <= 842 pt для будь-якої орієнтації (масштаб min(1, 595/w, 842/h)). Альбомне 4000x3000 -> 595x446 (раніше 842x595).
- Контракт core-pdf: `imagesToPdf(..., rotationsDegrees: List<Int> = emptyList())` (поворот через /Rotate). У «Зображення у PDF» кнопка повороту біля кожного зображення.
- XML: app 438/0/0/0; core-pdf 128/0/0/1; lint 0 errors/149 warnings. НЕ ПЕРЕВІРЕНО на телефоні; QA немає; у main не злито.

## Оновлення 2026-11-25: O1-2 (скан) доповнення в `codex/fix-o1-image-page-size` (готово до QA)
- Дефект: скан з «Сканувати» лишався більшим за A4: `ScanDocumentActivity` копіював PDF ML Kit повз `imagesToPdf`. Виправлено: за наявності JPEG-сторінок PDF будується через `imagesToPdf` (вибір у `DocumentScannerLogic.chooseScanSource`), PDF ML Kit запасний.
- XML: app 435/0/0/0; core-pdf 119/0/0/1; lint 0 errors/149 warnings. НЕ ПЕРЕВІРЕНО на телефоні; QA ще немає; у main не злито.

## Оновлення 2026-11-25: O-1 у гілці `codex/fix-o1-image-page-size` (готово до QA, у main НЕ злито)
- Підтверджено за кодом: `imagesToPdf` і `appendFiles` створювали сторінку `PDRectangle(widthPx, heightPx)` (1 px = 1 pt). Скан іде тим самим `imagesToPdf`.
- Зміна контракту core-pdf: сторінка із зображення має пропорції зображення, орієнтацію за зображенням (ширше за висоту = альбом) і вписується в A4 (595x842 / 842x595). Більше за A4 зменшується масштабом малювання; менше або рівне A4 лишається природного розміру (1 px = 1 pt), тому наявний контракт 16x16 -> 16x16 pt не змінено. Піксельні дані не змінюються. Публічні сигнатури не змінені.
- Приклади: 4000x3000 -> 793x595 pt; 3000x4000 -> 595x793 pt; 2000x2000 -> 595x595; 10x10 -> 10x10.
- Що перевірити на Play-копії (поточна поведінка, для порівняння) і новій QA-копії: додати до PDF з порожньою A4 (а) фото з камери, (б) скан, (в) малу іконку, (г) альбомне фото. Очікування на QA-копії: фото не «більше» за A4, пропорції ті самі, різкість не гірша; мала іконка лишається малою; на Play-копії фото виглядає завеликим.
- НЕ ПЕРЕВІРЕНО на телефоні; незалежного QA ще немає.

## Оновлення 2026-11-25 (злиття R1): R1 у main
- R1 злито в `main` PR #14, merge-коміт `2111870` (без squash, без force). Рішення Власника: «злити R1». Документи AGENTS.md, CLAUDE.md, конституція, профіль до і після злиття збігаються (SHA-256).
- Далі (автономно, у гілках, у main НЕ зливати): O-1 (`codex/fix-o1-image-page-size`), Feature Audit (`docs/feature-audit`), дрібний беклог. Статус кожної гілки — нижче в журналі.

## Оновлення 2026-11-25: R1 device gate закрито (R1–R11 ок, R12 TalkBack пропущено)
- Власник пройшов чекліст R1 на S24 Ultra з `com.savoj.volumpdf.anti.r1qa`: R1–R11 ок. R12 (TalkBack) пропущено Власником: НЕ ПЕРЕВІРЕНО.
- R1 готовий до злиття; злиття чекає слова Власника. O-1 залишається відкритим рішенням.
- НЕ ПЕРЕВІРЕНО: TalkBack; Android 9–11; планшет.

## Оновлення 2026-11-24 (нічна робота): R1 — код QA Verified, device gate відкритий; D3 у main
- D3 злито в `main` (PR #13, merge `484c346`). R1 (гілка `codex/redesign-r1-reader-menu`): «Друкувати» і «Зберегти копію» постійно в «⋮», діалог про незбережені зміни, «Зберегти» в «Редагувати» завжди видно (неактивне без змін). Автор `d35af44`+`47281f9`; незалежний QA Verified (код) після 2 кіл (дефекти D-1…D-3 виправлено; D-4 низький, недосяжний).
- XML (QA, JDK 21, `--no-daemon`): app 431/0/0/0; core-pdf 107/0/0/1 на варіант; lint 0 errors/149 warnings.
- APK `com.savoj.volumpdf.anti.r1qa` зібрано (9 дозволів, 1.0.1/код 2), НЕ встановлено; чекліст `docs/qa/R1_DEVICE_CHECKLIST.md`. R1 у `main` НЕ злито (чекає device gate і слова Власника).
- O-1 (завеликі вставлені зображення/скани): аналіз за кодом у `project_log.md`; код не змінювався.
- **НЕ ПЕРЕВІРЕНО:** усе R1 на пристрої; TalkBack; Android 9–11; планшет.

## Оновлення 2026-11-24 (D3): device gate D3 ЗАКРИТО на `d3qa`-копії
- D3 (групи «Створити» / «Сторінки» / «Оформити й оптимізувати», 11 ToolType без змін): автор `c780898`, незалежний QA Verified (код) `119999a`. XML: app 427/0/0/0; core-pdf 107/0/0/1 на варіант; lint 0 errors/149 warnings.
- На S24 Ultra (`com.savoj.volumpdf.anti.d3qa`) Власник підтвердив: групування й 11 карток; усі 11 дій відкриваються; вкладки й поворот на Tools; темна й світла теми; шрифт 200%; ландшафт. TalkBack пропущено.
- Спостереження O-1 (не від D3): зображення/скани при додаванні завеликі відносно порожньої сторінки; НЕ ПЕРЕВІРЕНО на Play-копії.
- Системні налаштування повернуто: тема темна (`ui_night_mode=2`), `font_scale=1.08`.
- Далі: PR D3 → `main`; потім R1 окремою гілкою (рішення в `DECISIONS.md`). **НЕ ПЕРЕВІРЕНО:** TalkBack (озвучення заголовків груп), планшет/широкі екрани, Android 9–11.

## Оновлення 2026-11-24 (злиття): D1 + D2 + D2-1 у `main`
- PR #11 злито звичайним merge-комітом `00ee25d` (`main` було `67758d0`; 29 комітів гілки `codex/redesign-d2-library`). Без force, історію не переписано; гілку не видалено.
- У `main` тепер: власні екрани ліцензій (D1), стани бібліотеки й контекстний toolbar (D2), виправлення пошуку (D2-1). Версія, дозволи, реклама, ToolType, Play Console не змінені; нічого не опубліковано.
- CI відсутній; перевірки — XML Gradle (app 422/0/0/0; core-pdf 107/0/0/1 на варіант; lint 0 errors/149 warnings).
- Далі: чекати команди Власника «старт D3». **НЕ ПЕРЕВІРЕНО:** TalkBack, Android 9–11, шрифт 150% окремо, release-екрани ліцензій на пристрої, регресійний тест для `invalidateOptionsMenu()` (борг).

## Оновлення 2026-11-24 (D1 device gate): ЗАКРИТО на `d2qa`-копії
- На S24 Ultra (`com.savoj.volumpdf.anti.d2qa`, містить D1) Власник вручну підтвердив: список ліцензій відкривається й не заходить під статус-бар; деталі з повним текстом ліцензії; «Назад» (деталі → список → бібліотека); темна тема; шрифт 200% і ландшафт. Усі 5 пунктів ок. L7 на пристрої не відтворюється.
- Системні налаштування повернуто (тема темна, `font_scale=1.08`).
- **НЕ ПЕРЕВІРЕНО:** release-збірка екранів ліцензій на пристрої (перевірено debug-копію), TalkBack, Android 9–11, gesture/3-button навігація окремо.
- Device gate D1 і D2 закриті; рішення Власника 2026-11-24 «спершу main»: D1+D2+D2-1 → PR у `main`, D3 після команди «старт D3».

## Оновлення 2026-11-24 (фінал): device gate D2 ЗАКРИТО
- D2-1 виправлено (`eb888e9`, автор ≠ QA); QA Verified (код) у `16348e7`: app 422/0/0/0; core-pdf 107/0/0/1 на варіант (214/2 сумарно); lint 0 errors/149 warnings.
- На S24 Ultra (`d2qa`, оновлено 17:43) Власник підтвердив пошук, «нічого не знайдено»/скидання і «Очистити історію». Разом 14 із 15 пунктів ок, TalkBack пропущено.
- Fix злито fast-forward у `codex/redesign-d2-library`; `main` не змінено. Далі D3 в окремій гілці.
- НЕ ПЕРЕВІРЕНО: TalkBack, 150% font окремо, Android 9–11. Борг: регресійний тест, що ловить повернення `invalidateOptionsMenu()`.

## Оновлення 2026-11-24 (пізніше): device gate D2 — знайдено дефект D2-1, gate НЕ закрито
- QA-копія `com.savoj.volumpdf.anti.d2qa` встановлена на S24 Ultra; пройдено 13 із 15 пунктів чекліста (ок), TalkBack пропущено, пункт 7 (пошук) **не ок**.
- **D2-1:** пошук у бібліотеці згортається одразу після вводу символа; у Play-копії цього немає (регресія D2). Імовірна причина — `invalidateOptionsMenu()` на кожну зміну списку в `RecentsFragment.kt` (НЕ ПЕРЕВІРЕНО). Не виправлено.
- Зауваження QA (а) поворот на Tools і (б) «Очистити історію» на телефоні не відтворилися.
- Далі: виправлення D2-1 → незалежний QA → повторна перевірка пошуку на телефоні → закриття gate → D3.
- НЕ ПЕРЕВІРЕНО: «нічого не знайдено»/скидання пошуку, TalkBack, 150% font, Android 9–11.

## Оновлення 2026-11-24: D2 — код QA Verified, device gate відкритий
- Незалежний QA (Claude, чат-координатор; автор D2 — Codex) дав вердикт **QA Verified (код)** для `6ad52f5` (гілка `codex/redesign-d2-library`, HEAD `a1037a1`). Попередній запис нижче («QA зупинено без вердикту») цим оновлено.
- XML Gradle на ПК Власника (прогін 2026-11-23 20:21): app 420/0/0/0; core-pdf 214/0/0/2; lint 0 errors/149 warnings. Дозволів, секретів, AdMob-ID у diff D1→D2 немає.
- **Device gate D2 НЕ закритий.** Відкриті зауваження QA для телефона: (а) поворот на вкладці Tools (`selectedHomePage` не зберігається); (б) «Очистити історію» одразу після очищення (`hasAnyRecentDocuments` стартує з false); (в) зайвий `setText` для прихованої кнопки в порожній бібліотеці (безпечно).
- Далі: окрема QA-копія `com.savoj.volumpdf.anti.d2qa` на S24 Ultra; Play-копія `com.savoj.volumpdf.anti` і `...d1qa` не чіпаються. D3 — лише після закритого device gate D2.
- **НЕ ПЕРЕВІРЕНО:** D2 на телефоні, light/dark, landscape, 150–200% font, TalkBack, Android 9–11. Телефон на момент запису не підключений.

## Оновлення 2026-11-23: D2 — реалізація є, QA і device gate не завершені
- Гілка `codex/redesign-d2-library`, коміт `6ad52f5`, побудована поверх D1. Робоче дерево після закриття сесії чисте до обов'язкових документів закриття.
- Реалізовано контекстний toolbar Library/Tools, правильні empty/search/favorites states, спільне скидання пошуку/фільтра, незалежний від фільтра стан Clear history, динамічні a11y labels і locale-aware count.
- Додано/оновлено рядки en/uk/de/ru/es; `ToolType`, PDF-контракти, дозволи, реклама, версія та Play Console не змінені.
- JDK 21: assembleDebug + app tests + core-pdf tests + lint = green. XML: app 420/0/0/0; core-pdf 214/0/0/2; lint 0 errors/149 warnings.
- Незалежний QA-субагент запущено, але перервано на пряме прохання Власника «припини роботу»; **D2 НЕ QA Verified**.
- Android 16/API 36 emulator показав коректний empty Library і UMP, але сам емулятор мав System UI ANR ще до тесту, а далі input ANR застосунку; це **НЕ device proof**. Встановлену debug-копію з емулятора видалено.
- На S24 Ultra лишаються активна `com.savoj.volumpdf.anti` та окрема D1 QA-копія `com.savoj.volumpdf.anti.d1qa`. D2 на телефон **не встановлено**.
- **НЕ ПЕРЕВІРЕНО:** незалежний QA D2, D2 на S24, реальні recent/search/filter/sort/favorite flows, light/dark, landscape, 150–200% font, TalkBack, Android 9–11.

## Оновлення 2026-11-23: D1 — код QA Verified, device gate очікує
- У гілці `codex/redesign-d1-foundation` реалізовано власні `LibraryLicensesActivity`/detail на generated OSS metadata/blob; runtime `play-services-oss-licenses` видалено, build-time plugin лишено.
- L7 усунено на рівні маршруту й коду: сторонні Google OSS Activity відсутні в release manifest, власні Activity `exported=false` і використовують спільний `WindowInsetsHelper` для status/cutout/navigation/IME edges.
- Parser працює fail-closed: будь-який malformed/overflow/out-of-bounds/empty запис ховає весь неповний список за помилкою, а не окрему ліцензію. Release: 196/196 валідних entries, blob 435170 байт.
- Базові a11y targets: compact swatches, resize та color-close використовують спільний 48 dp token; мертвий 28 dp control видалено; regression-тест розв’язує `@dimen`.
- R6/R8 синхронізовано: Anti PDF / `com.savoj.volumpdf.anti`, мови en/uk/de/ru/es. Дозволи (9), AdMob/UMP, PDF-контракти й версія не змінені.
- Незалежний QA: `bcbffde`, **QA Verified** для `c0552c4` + `59e0096`. XML: app 419/0/0/0; core-pdf 214/0/0/2; lint 0 errors/152 warnings; debug/release green.
- Телефон не підключений. Готових AVD немає; спроба створити тимчасовий API 37 AVD з наявного образу не вдалася, бо локальний system image неповний і не має `kernel-ranchu`. Тимчасові файли прибрано.
- **НЕ ПЕРЕВІРЕНО:** S24 Ultra, Android 9–11, TalkBack, font scale 200%, cutout, gesture/3-button navigation. Через це етапний device gate D1 і фактичне закриття L7 ще не оголошуються завершеними.

## Оновлення 2026-11-23: пакет UX/UI редизайну D0 — QA Verified
- За прямою командою Власника автономно підготовлено великий пакет майбутнього редизайну без зміни коду, APK, активної збірки закритого тесту або Play Console.
- Джерело правди про поточний UI: `docs/product/FEATURE_AUDIT_2026-11-23.md`. Звірено 11 інструментів вкладки, 15 дій шторки читача, екрани, переходи, рекламу, UMP, insets і відомі прогалини доступності.
- Нова цільова специфікація: `docs/design/ANTI_PDF_REDESIGN_V2.md`; компоненти: `REDESIGN_COMPONENTS_V2.md`; критерії: `REDESIGN_ACCEPTANCE_CRITERIA.md`; етапи D0–D8: `REDESIGN_IMPLEMENTATION_PLAN.md`.
- Рішення дизайну: контекстний toolbar, групи інструментів, clean reading, спрощена панель редагування, доступне представлення markup objects, власні екрани ліцензій, спільний operation flow, compact/medium/expanded layouts.
- Перший майбутній кодовий зріз D1: закрити L7, спільні системні відступи та цілі доступності 30/28 dp; код починається лише окремим етапом і проходить новий незалежний QA.
- Незалежний QA перевірив коміт `070a698`, виправив лише документаційні неточності й дав **QA Verified** у `c2fd8a2`. Gradle/телефон не запускалися, бо diff docs-only; тестових чисел не заявлено.
- **НЕ ПЕРЕВІРЕНО:** реалізація редизайну, TalkBack happy path, Android 9–11, font scale 150%/200%, tablet/Fold/DeX, UMP accessibility, release-екран OSS і виправлення L7.
- Неблокуючий борг управління: історичні R6/R8 у `MASTER_SPEC.md` не синхронізовані з рішенням про назву Anti PDF та п’ятьма мовами; потрібне окреме контрактне оновлення за процедурою.

## Оновлення 2026-11-22: 12 тестувальників у закритому тесті
- Власник повідомив, що в Play Console вже є **12 тестувальників**. Це підтвердження Власника; агент не має прямого доступу до лічильника консолі.
- Початок безперервного 14-денного періоду фіксуємо як **2026-11-22**. Якщо всі 12 залишатимуться приєднаними безперервно, найраніша орієнтовна дата подання заявки на production-доступ — **2026-12-06**; остаточну доступність кнопки визначає Play Console.
- Назва продукту за прямим рішенням Власника — лише **Anti PDF**. Назву «Volum PDF» для продукту й публікації більше не використовувати; історичні записи журналів не переписуються.
- Поточний пріоритет: утримати щонайменше 12 тестувальників приєднаними всі 14 днів і збирати їхній реальний зворотний зв'язок. Якщо хтось вийде з тесту, безперервний строк для цієї людини перерветься.
- На Galaxy S24 Ultra `RZCX326349A` зібрано, встановлено й запущено debug-версію Anti PDF `1.0.1` (`versionCode 2`); `:app:assembleDebug` — `BUILD SUCCESSFUL`. Перед установленням пакета `com.savoj.volumpdf.anti` на телефоні не було. Власник підтвердив: застосунок відкривається й працює на базовому рівні; усі заявлені мови `en`/`uk`/`de`/`ru`/`es` і системне перемикання мови застосунку працюють; основний екран «Ліцензії відкритого коду» та кнопка «Ліцензії бібліотек» відкриваються; тестовий банер AdMob і тестова повноекранна реклама з’являються; форма UMP відкривається з пункту «Налаштування конфіденційності»; при збільшенні системного шрифту на дві поділки весь інтерфейс лишається видимим; загальний функціональний димовий тест Власника завершився відповіддю «всі функції працюють». У debug вкладений екран показує штатну заглушку `Debug License Info`; реальний список залежностей цією збіркою **НЕ ПЕРЕВІРЕНО**. За скриншотами Власника відтворено L7: Google `OssLicenses*` заходять під статус-бар, верхній заголовок і текст обрізані. Окремо **НЕ ПЕРЕВІРЕНО**: повна вичитка носіями, точне числове `font_scale=1.3` (телефон від’єднався до читання ADB), TalkBack, Android 9–11 і release-збірка з бойовими AdMob ID.
- Після перевірки збільшеного шрифту Власник повернув системний розмір шрифту до стандартного положення; змінене налаштування телефона не залишено.

## Оновлення 2026-11-19: реліз-кандидат RC2, 1.0.1 (гілка `release/rc2`, чекає незалежного QA)
- Версія 2 / 1.0.1. У `main` після RC1 злито: de/ru/es, екран ліцензій, AdMob 25.5.0 + UMP 4.0.0, поділ тестових/бойових ID. Release збирається з тестовими AdMob ID (свідомо, закритий тест). Підписаний AAB збирає власник за `docs/release/RC2_BUILD_GUIDE.md`; тексти консолі: `docs/store/RELEASE_NOTES_RC2.md`, кроки: `docs/release/RC2_CHECKLIST.md`.
- Факти: `:app` 414/0/0/0, `:core-pdf` 107/0/0/1 пропущено, `:core-ads` 9/0/0/0, lint 0 помилок, `bundleRelease` успішний (AAB 16 320 218 байт, непідписаний). **Не злито:** потрібен `QA Verified` іншого агента.
- НЕ ПЕРЕВІРЕНО: усе на телефоні (там стоїть Play-версія 1.0.0 з іншим підписом; debug поставити не можна, рішення за координатором); підпис ключем власника; `<queries>`/`HsdpShimActivity` для декларацій Play.

## Оновлення 2026-11-18: AdMob 25.5.0, поділ ID, 16 KB (гілка `fix/stage1-ads-16kb`, чекає незалежного QA)
- `play-services-ads` 25.5.0, UMP 4.0.0; `uses-permission` 9 → 9 (без змін); `THIRD_PARTY.md`, `DATA_SAFETY.md` перезвірено (одна розбіжність: Approximate location + Analytics; форму не змінено). Debug завжди тестові ID; release бере бойові лише з локального `admob.properties` (без файла тестові + попередження; `-Pproduction=true` вимагає бойові). Інструкція: `docs/release/ADMOB_SETUP.md`. `.so` у release немає: `docs/release/ELF_16KB_CHECK_2026-11-18.md`.
- Факти: `:app` 414/0/0/0, `:core-pdf` 107/0/0/1 пропущено, `:core-ads` 9/0/0/0, lint 0 помилок. Телефон: тестова реклама, UMP, пункт конфіденційності працюють. **Не злито:** потрібен `QA Verified` іншого агента. НЕ ПЕРЕВІРЕНО: interstitial, release на телефоні.

## Оновлення 2026-11-18: Data safety (видалення «Ні») і повний екран ліцензій (гілка `fix/stage1-licenses`, чекає незалежного QA)
- `DATA_SAFETY.md`: відповідь про видалення даних «Ні» з поясненням, застарілі фрази прибрано, додано «повторна звірка після AdMob 25.x обов'язкова». Форму в Play Console не змінено: це дія координатора з власником разом з RC2.
- Екран ліцензій: тексти в `assets/licenses/` + плагін/екран `oss-licenses` для SDK Google і транзитивних залежностей; `THIRD_PARTY.md` звірено з `releaseRuntimeClasspath` (BC фактично 1.72). Факти й НЕ ПЕРЕВІРЕНО: `project_log.md`, запис 2026-11-18 «повторна перевірка Етапу 1». **Не злито:** потрібні «QA Verified» незалежного агента й зелений CI.

## Оновлення 2026-11-18: мови інтерфейсу en/uk/de/ru/es (гілка `feat/localization-de-ru-es`, чекає незалежного QA)
- Додано іспанську (`values-es`, 345 рядків + 6 множин), вичитано de і ru, per-app language (`locales_config.xml`), перевірки паритету й lint (`MissingTranslation`/`ExtraTranslation` = error). `:app` 408/0/0/0; lint 0 помилок. Код політики приватності й реклами не змінено.
- **Не злито:** потрібні незалежний QA і `QA Verified`. **НЕ ПЕРЕВІРЕНО:** телефон (не підключений) для de/ru/es, шрифт 1.3, per-app language на пристрої; переклад не вичитаний носіями. **Власнику:** підключити телефон; вичитка носіями; опис es і примітки до випуску в Play Console (зробить координатор з власником).

## Оновлення 2026-11-18: виправлення політики приватності й Data safety (гілка `fix/stage1-compliance-docs`, чекає QA)
- Незалежна перевірка («Відділ контролю») знайшла, що політика заперечувала збір даних сканером. Виправлено в `docs/privacy/index.html` (uk+en), `docs/store/PRIVACY_POLICY.md`, `docs/store/DATA_SAFETY.md`, `docs/store/STORE_LISTING.md`. Код не змінено.
- **Не злито:** потрібні «QA Verified» незалежного агента й зелений CI. **Дії власника:** опублікувати Pages, змінити відповіді Data safety у Play Console (список у звіті/`project_log.md`).
- НЕ ПЕРЕВІРЕНО: різниця AdMob 23.6.0 проти 25.5.0 на сторінці Google; Document Scanner на сторінці ML Kit окремо не згадано.

## Оновлення 2026-11-17 (пізніше): PR #9 злито, RC1
- **ЗЛИТО PR #9** (`fc5636d`, `fix/text-box-overhang`; `QA Verified` незалежного QA на `ac87ce0`, `docs/qa/QA_text-box-overhang_2026-11-17.md`; перед злиттям `main` влито в гілку, конфлікт лише в `OWNER_INBOX.md`, збірка й тести перезапущені). Спостереження (а) ЗАКРИТО. **Вигляд і редагування закриті.**
- **Факти (XML Gradle, JDK 21):** `:app` 403/0/0/0; `:core-pdf` 214 записів 0/0/2 пропущено; `:core-ads` 14 записів 0/0/0; lint `:app` 0 помилок.
- **Реліз-кандидат RC1** зібрано локально, підписано ключем завантаження, НЕ завантажено: AAB 15 402 232 байти, 1 / 1.0.0, `AD_ID` є, `allowBackup=false`, тестові AdMob ID лишаються (рішення власника). `docs/release/RELEASE_CANDIDATE_2026-11-17.md`.
- **Єдиний перелік НЕ ПЕРЕВІРЕНО** (група: QA на телефоні / емулятор / лише власник): `docs/release/NOT_VERIFIED_2026-11-17.md`. Чернетки магазину: `docs/store/STORE_ASSETS_DRAFT.md`.
- **Далі:** Б1 (емулятор Android 9/11) і А-пункти QA; власник: п. 10 `OWNER_INBOX.md` (консоль, AdMob, назва/пакет).

## Оновлення 2026-11-17 (Claude Code, перший прогін після Antigravity; фінал)
- **`main`**: див. `git log` (останній злитий код: `fix/qa2-low-defects`, `QA Verified` на `6d6f35e`). Злито, кожну з `QA Verified` незалежного QA на телефоні S24 Ultra: `feature/release-prep` (allowBackup=false, підпис через локальний `keystore.properties`, R8, меню «Політика приватності» і «Налаштування конфіденційності», тексти магазину), `feature/ui-human-messages` (людські тексти помилок, екран «Не вдалося відкрити файл», «Лише читання»), `fix/dialogs-config-changes` (Д1 font_scale, Д2, Д3, Д7 `PendingCodec` v4), `fix/ui-adaptive-reader-hang` (Material You як опція, колонки/обмеження ширини, Н1, виправлення К-1), `fix/ui-a11y-recents-drop` (цілі ≥48 dp, контраст, haptics, назви, прибирання пошкодженого файла з «Останніх»), `fix/qa2-low-defects` (Д1 діапазон до діалогу збереження, Д2, Д3 plurals, Д5, Д6 «Назад» закриває картку пера). QA №2 на злитому `main` (`docs/qa/QA2_main_2026-11-17.md`): критичних і середніх немає, 7 низьких (Д4, Д7 свідомо не чіпаємо, див. `DECISIONS.md`).
- **Факти (XML Gradle, злитий `main`, JDK 21):** `:app` 353/0/0, `:core-pdf` 107/0/1 (symlink, Windows), `:core-ads` 6/0/0; `lintDebug` `:app` і `:core-ads` без помилок; `app-release.aab` 15 317 563 байти, непідписаний, R8 увімкнено; `.so` у пакеті немає, вимога 16 КБ не стосується.
- **К-1 (критичний, знайдено QA, виправлено):** `VolumPdfApp.onCreate` у ізольованому процесі `androidx.pdf.service.PdfDocumentServiceImpl` читав `SharedPreferences` (заборонено в ізольованому процесі), сервіс падав, читач висів на спінері. Виправлення: `Process.isIsolated()` + ліниві prefs; чеклист `docs/qa/CHECKLIST_app_process_changes.md`.
- **Звіти:** `docs/qa/` (FULL_CHECK, QA_* по гілках, QA2 після завершення), `docs/design/UI_REVIEW_2026-11-16.md`, `docs/release/PUBLICATION_READINESS_2026-11-16.md` (вердикт «НЕ ГОТОВО», блокери здебільшого за власником, `OWNER_INBOX.md` п. 10–11), `docs/product/COMPETITIVE_AND_INNOVATION_2026-11-16.md`.
- **Політика приватності (2026-11-17):** опублікована на GitHub Pages, `https://savoj13.github.io/anti-pdf-/privacy/` (HTTP 200), PR #3, `QA Verified` на `fd726cf`; `OWNER_INBOX.md` п. 13.
- **Вікова категорія (2026-11-17, рішення власника): 13+.** PR #4 злито (`332695b`, `QA Verified` на `6007b87`): `AdMobAdsManager.buildRequestConfiguration()` (`maxAdContentRating=PG`, `tagForChildDirectedTreatment` і `tagForUnderAgeOfConsent` = UNSPECIFIED), аналіз `docs/release/AGE_13PLUS_ANALYSIS_2026-11-17.md` (джерела з датою, НЕ ПІДТВЕРДЖЕНО позначено), політика на Pages оновлена, кроки Play Console в `OWNER_INBOX.md` п. 14. Факти: `:app` 353/0/0, `:core-pdf` 107/0/1, `:core-ads` 7/0/0, AAB 15 387 234 байти, непідписаний.
- **Мінімізація інтерфейсу М1/М9/онбординг (2026-11-17, рішення власника):** злито PR #6 (`533f284`, `QA Verified` на `56ebddc`: одна кнопка «Відкрити PDF» з розкриттям «+» → «Створити PDF», «Сканувати»; сканер прибрано з тулбара; «Фільтр і порядок»; онбординг 3 екрани з «Пропустити», прапорець локально) і PR #5 (`QA Verified` на `4e1d89e`: нижню панель читача прибрано, одна плаваюча кнопка «Редагувати»; пошук і тема в одному місці; «+» лише в режимі «Редагувати»; виправлено регресію закриття пошуку). Факти (XML, злитий `main` = `fafed1e`): `:app` 381/0/0, `:core-pdf` 107/0/1, `:core-ads` 7/0/0, lint без помилок, AAB 15 399 150 байт, непідписаний. Свіжу debug-збірку встановлено на телефон RZCX326349A. **ЧЕКАЄМО ПРИЙМАННЯ ВИГЛЯДУ ВЛАСНИКОМ: нових змін дизайну в main не нашаровувати до його відповіді** (урок PR #2).
- **Дефект власника (2026-11-17): «після скану текст не редагується»:** причина знайдена (вшивання незбереженого перед додаванням сторінки/скану), виправлення в гілці `fix/edit-before-save-keep-editable` (`5501d1f`), юніт-тести зелені (`:app` 385/0/0). **ЗЛИТО** (PR #7, `8e8e52b`, `QA Verified` на `f8d3beb`; на телефоні відтворено на `main` і не відтворюється після виправлення; НЕ ПЕРЕВІРЕНО: реальний скан камерою, крок 5 і крок 11 звіту QA). Оцінка OCR зі скану: `COMPETITIVE_AND_INNOVATION`, розд. 11, `OWNER_INBOX.md` п. 17.
- **Панель виділеного об'єкта (2026-11-17, рішення власника):** вигляд М1/М9/онбординг прийнято. Велику картку замінено компактною пігулкою біля об'єкта, підказка один раз, виправлено Enter у тексті (`feature/ui-selection-pill`, коміти `9c56e87`, `78ab109`). Збірка/тести/lint зелені (`:app` 398/0/0, `:core-pdf` 107/0/1, lint 0 помилок). **ЗЛИТО** (PR #8, `3e797fe`; `QA Verified` незалежного QA на `d5da91d`, `docs/qa/QA_selection-pill_2026-11-17.md`; `:app` 398/0/0/0, `:core-pdf` 214 записів 0/0/2 пропущено, lint 0 помилок за XML). НЕ ПЕРЕВІРЕНО (див. `OWNER_INBOX.md` п. 18): щипок, tooltip, TalkBack, шрифт 1.3, ефект ±90°/«на всю сторінку», пігулка в ландшафті, підпис. Власник прийняв панель на телефоні (2026-11-17). Спостереження (а): рамка тексту за правим краєм сторінки після «Змінити текст» обрізається (було й на `ad5a18b`); виправлення в `fix/text-box-overhang`.
- **Відкладено для власника:** М1/М9/М12 (перебудова розкладки), онбординг; v1.1+: двопанельна розкладка, виділення/нотатки (найбільша прогалина ядра), бібліотека підписів.
- **НЕ ПЕРЕВІРЕНО:** haptics і TalkBack на пристрої, справжній split-screen, Android 9–11, підписаний справжнім ключем реліз; див. `QA2_main_2026-11-17.md`, коли буде.

## Етап
Етап 3 («Поставити» на сторінці, **3a–3f** + **`feature/reading-progress`**) та **Етап 4 (`feature/qa-markup`)** **ПОВНІСТЮ ЗАВЕРШЕНО** (числа тестів у таблиці нижче історичні й не збігаються з фактом: див. запис QA 2026-11-14 у `project_log.md`) (**`QA Verified` + `Owner Approved`**). Після цього 2026-11-14 злито PR #1 (`feature/qa-full-main-check`, `main` = `067bc41`; `QA Verified` на `d5c249b`): незалежний QA всього `main`, виправлення Д1/Д3, Д2 у вигляді підказки. Факти на `main` (XML Gradle, QA 2026-11-14): `:app` 251/0/0, `:core-pdf` 107/0/1 (1 пропущений: symlink, Windows), `:core-ads` 4/0/0. Релізний бандл `app-release.aab` **17,9 МБ, непідписаний** (раніше писали 17,5 МБ; факт QA 17 916 903 байти). До публікації в Google Play (**Етап 5**: Closed testing 12 тестувальників на 14 днів) ще потрібні рішення й дії Власника (п. 3.2): `applicationId`, підпис, консоль; тому «готовий до випуску» не підтверджено.

## Стан
> Числа тестів у колонці «Стан» нижче — історичні, з записів на момент злиття кожної гілки; більшість не відтворюються (позначено там, де названо в завданні 2026-11-14). Актуальні числа: `:app` 251/0/0, `:core-pdf` 107/0/1, `:core-ads` 4/0/0 (`main` = `067bc41`).

| Підетап | Гілка | Стан |
|---|---|---|
| 3a ✓/✗/текст | `feature/place-text-marks` | ЗЛИТО (PR #16), QA пройдено (PR #17) |
| 3b виділення, рух, зміна, видалення, undo | `feature/place-edit-objects` | ЗЛИТО, QA пройдено (PR #19) |
| 3c малювання й підпис | `feature/place-ink-signature` | ЗЛИТО (PR #20), QA пройдено (PR #21) |
| 3d форми й єдине «Зберегти» | `feature/place-forms-save` | ЗЛИТО (PR #23 код, #24 QA) |
| 3e захищені документи (R15) | `feature/place-protected-docs` | ЗЛИТО (PR #27 код `2605245`, PR #28 QA `154d055`) |
| **прогрес читання** | `feature/reading-progress` | **ЗЛИТО** (2026-11-12, `QA Verified`: `:app` 173/173, `:core-pdf` 72/73; **живий прогін на телефоні S24 Ultra підтверджено Власником — `Owner Approved`**) |
| **Ядро: великі файли та оптимізація** | `feature/core-large-files-optimization` | **ЗЛИТО** (2026-11-12, `QA Verified`: F1/F2 MemoryUsageSetting, F4 багаторядкові поля, F5 OOM, F6 шифрування, F7 saveSafely; `:core-pdf` 85/86 тестів, `:app` 175/175) |
| **3f приймання** | `feature/qa-place-final` | **ЗЛИТО** (2026-11-12, `QA Verified` + **`Owner Approved` на S24 Ultra**: S Pen, щипок, другий палець, непідтримувані символи, 4 краї, 120 стор., 4 мови) |
| **Етап 4 QA і безпека** | `feature/qa-markup` | **ЗЛИТО** (2026-11-13, `QA Verified` + **`Owner Approved` на S24 Ultra**: SAF tree-URI vs doc-URI, діалог ліцензій OFL/Apache у 4 мовах, THIRD_PARTY, 267 unit-тестів [історичне, не відтворюється], стрес-пакет `large` 324 МБ/2000 стор., релізний AAB 17,5 МБ [історичне; факт QA 2026-11-14: 17,9 МБ, непідписаний]) |
| **UI & Тема (Олівець і синя палітра)** | `feature/ui-pencil-and-blue-theme` | **ЗЛИТО** (2026-11-13, `QA Verified`: іконка олівця замість штампа, назва «Редагувати» у 4 мовах, глибока синя палітра `#1565C0` під колір ярлика, 267 тестів зелених [історичне, не відтворюється], встановлено на S24 Ultra) |
| **UI & Текст (Автоперенесення за полями)** | `feature/place-text-wrapping` | **ЗЛИТО** (2026-11-13, `QA Verified`: автоперенесення довгих текстів зі збереженням полів сторінки при додаванні, зміні тексту й кеглю, 276 тестів зелених) |
| **Ресайз текстового вікна (Live reflow)** | `feature/place-box-resizing` | **ЗЛИТО** (2026-11-13, `QA Verified`: інтерактивна зміна ширини/висоти рамки пальцем із динамічним підлаштуванням тексту, 290 тестів зелених) |
| **ТОП-2: Темний режим читання (Night & Sepia)** | `feature/reading-theme-night` | **ЗЛИТО** (2026-11-13, `QA Verified`: Нічний режим з контрастом 14.5:1 WCAG AAA, теплий режим сепії, збереження в SharedPreferences, 295 тестів зелених) |
| **ТОП-4: Водяні знаки та нумерація сторінок** | `feature/watermark-and-page-numbers` | **ЗЛИТО** (2026-11-13, `QA Verified`: напівпрозорі діагональні водяні знаки під 45°, нумерація сторінок з шаблонами, підтримка кирилиці Roboto TTF, 300 тестів зелених) |
| **ТОП-5: Офлайн-стиснення PDF** | `feature/compress-pdf` | **ЗЛИТО** (2026-11-13, `QA Verified`: 3 рівні стиснення зображень, оптимізація розміру файлу, статистика збереженого місця у відсотках, 304 тести зелених) |
| **ТОП-6: Швидкий текстовий пошук у PDF** | `feature/search-in-pdf` | **ЗЛИТО** (2026-11-13, `QA Verified`: інтеграція з нативним пошуком PdfViewerFragment, кнопка в тулбарі, закриття при Back press, 307 тестів зелених) |
| **ТОП-3: Візуальний організатор сторінок** | `feature/visual-page-organizer` | **ЗЛИТО** (2026-11-13, `QA Verified`: PageOrganizerActivity з візуальною сіткою мініатюр, drag-and-drop перестановка через ItemTouchHelper, поворот сторінок, видалення з Undo, експорт в новий PDF, 310 тестів зелених) |
| **ТОП-1: Вбудований документ-сканер камерою** | `feature/document-camera-scanner` | **ЗЛИТО** (2026-11-13, `QA Verified`: Google Play Services Document Scanner API з автовизначенням меж, виправленням перспективи та фільтрами, фолбек на фото, 0 водяних знаків, 310 тестів зелених) |
| **Візуальний редизайн в палітрі Індіго** | `feature/ui-indigo-redesign` | **ЗЛИТО** (2026-11-13, `QA Verified`: основний колір індіго `#3949AB`, теплий фон `#FAF8F5`, нижня навігація «Бібліотека» / «Інструменти», блок «Продовжити читання» з мініатюрою та прогресом, мініатюри в «Нещодавніх», плаваюча HUD-панель сторінки/масштабу/пошуку в читачі, автовибір файлу в інструментах, 311 тестів зелених) |
| **Інструменти в читачі та Створення PDF з розширенням сторінок** | `feature/tools-in-reader-and-create-pdf` | **ЗЛИТО** (2026-11-13, `QA Verified`: ReaderToolsBottomSheet з 14 функціями, швидке додавання чистих сторінок/файлів, DocumentCreationHelper, fabCreatePdf/btnEmptyCreate/ToolType.CREATE_BLANK, авторозбиття тексту paginateText з автододаванням сторінок при переповненні, нативний друк PdfPrintDocumentAdapter; 317 тестів зелених [історичне, не відтворюється], встановлено на S24 Ultra) |
| **Інтерактивне зображення та сканування з авторозширенням сторінок** | `feature/interactive-image-and-scan-placement` | **ЗЛИТО** (2026-11-13, `QA Verified`: зміна розміру зображення в межах сторінки з 4 кутовими маркерами, переміщення по сторінці, жест перенесення на іншу сторінку, кнопка «На сторінку», створення нової сторінки при перетягуванні донизу, додавання скану на нову сторінку з ресайзом та локалізацією; 322 тести зелені [історичне, не відтворюється], встановлено на S24 Ultra) |
| **Очищення історії відкривання** | `feature/clear-recent-history` | **ЗЛИТО** (2026-11-13, `QA Verified`: діалог підтвердження очищення списку нещодавніх з чекбоксом збереження обраних, кнопка в шапці розділу «Нещодавні» та пункт у верхньому меню, очищення кешу мініатюр LruCache; 322+ тестів зелених [історичне, не відтворюється], встановлено на S24 Ultra) |
| **Поворот, щипок-масштабування та безпечне перетягування зображень** | `feature/image-rotation-and-safe-drag` | **ЗЛИТО** (2026-11-13, `QA Verified`: кроки по 90° за/проти годинникової з нормалізацією 0..270°, збереження пропорцій та центрування, fitToPage на всю сторінку, щипок двома пальцями pinch-to-scale, візуальні пунктирні межі сторінки індиго/червоні, захист від виходу за межі сторінки зі snap-back поверненням у вихідну позицію без крашів; 221 тестів `:app` зелених [історичне, не відтворюється]) |
| **Незалежний QA всього `main` і виправлення Д1–Д3** | `feature/qa-full-main-check` | **ЗЛИТО** (2026-11-14, PR #1, `main` = `067bc41`; `QA Verified` на `d5c249b` незалежним QA на телефоні S24 Ultra: Д1a частково (гілка `SaveOutcome.Failed` лише в юніт-тестах), Д1b/Д1c/Д3 пройдено, Д2 як підказка (діалог з «ОК») пройдено, Д1d недосяжна через інтерфейс, лише захист у глибину, НЕ ПЕРЕВІРЕНО на пристрої) |
| **Дельта-перетягування зображень і тексту в межах сторінки** | `main` (`337e39c`, `459d83a`, `1283dbf`) | **ЗЛИТО** (2026-11-14..15, `QA Verified`: вільне перетягування зображень і тексту всередині сторінки за дельтою руху пальця з урахуванням повороту 0°/90°/180°/270° і масштабу, клампінг до найближчої точки біля країв) |
| **Редизайн UI/UX панелі редагування за відеореференсом (A1 + К1/К2/С1/Н1/Н2 + панель над клавіатурою + позиціонування/масштабування поля тексту + «Фон шрифту» й компактна піднята картка кольорів)** | `feature/place-ui-redesign` | **ЗЛИТО** (2026-11-15, `QA Verified` Агентом 3 на `5253409`, `d104e7c`, `6c62d4d`, `b772b34`: темна панель `#1E1F22` + картка `#2B2D31`, круглий індикатор активного слота `#3D4048`, 5 фіксованих слотів + Undo/Redo/⚙, галочка `✓` у кружечках кольору `SwatchView`, кнопки `−`/`+` обабіч слайдера розміру, однорядкова панель-пігулка над клавіатурою з живим полем на сторінці `placeTextEditorBox` суворо вище панелі редагування/клавіатури, переміщення поля тапом або перетягуванням, масштабування кегля тексту `8..72 pt` розміром поля, опція **«Фон шрифту»** (`[T]` + 7 кольорів + «Без фону» + власний колір зі збереженням у PDF) та компактна однорядкова піднята картка кольорів, яка ніколи не закриває текст (`computePopupBottomMarginPx`), виправлено К1/К2/С1/Н1/Н2; `:app` 288/0/0, `:core-pdf` 107/0/1, `:core-ads` 4/0/0, `lintDebug` 0 помилок / 124 попередження; встановлено на S24 Ultra `RZCX326349A`) |
| **Підготовка до публікації (Етап 5)** | — | **ЧЕКАЄ ВЛАСНИКА** (AAB 17,9 МБ зібрано, непідписаний; потрібні рішення й дії за п. 3.2: `applicationId` для Play, ключ підпису або Play App Signing, консоль Google Play $25, `allowBackup`; див. `OWNER_INBOX.md`, п. 7–8) [було: «ГОТОВО ДО ПУБЛІКАЦІЇ», AAB 17,5 МБ] |

## Процес і середовище (оновлено 2026-11-13)
Робота ведеться в середовищі **Google Antigravity** з новим репозиторієм `https://github.com/SaVoJ13/anti-pdf-` (локальна робоча папка: `C:\Users\cocro\.gemini\antigravity\scratch\pdf-reader-android`). Правила Конституції v2.0 підвантажуються автоматично через `AGENTS.md`, `CLAUDE.md`, `.agents/rules/constitution.md` та глобально `~/.gemini/config/rules/AGENTS.md`. Рівень автономії — стандартний за п. 3.1 Конституції з порядком QA за варіантом А (незалежний QA перевіряє гілку до злиття в `main`).

## Відомі відкриті питання й низькі дефекти (оновлено 2026-11-14 після PR #1)
- **Закрито в PR #1 (`QA Verified` на `d5c249b`, телефон S24 Ultra):**
  - Д1 (0-байтна копія після збою/`am kill`): ВИРІШЕНО (Д1a частково: гілка `SaveOutcome.Failed` лише в юніт-тестах; Д1d лише захист у глибину, НЕ ПЕРЕВІРЕНО на пристрої).
  - Д2 (повторний пароль після збереження копії): ВИРІШЕНО у вигляді підказки (діалог з «ОК», копія відкривається після «ОК»); сам повторний запит пароля лишається.
  - Д3 (вікно пароля в ландшафті з клавіатурою): ВИРІШЕНО (кнопки видно; косметика: поле пароля частково обрізане).
  - `am kill`: після вибору місця застосунок питає пароль своїм вікном і зберігає копію, а не видаляє її.
- **Лишилось (низькі, у бекдозі `MARKUP_STAGES.md`):** два вікна пароля після `am kill`; повторний `am kill` при відкритому нашому вікні пароля; цикл «Невірний пароль» для пошкодженого файла (`assumeViewerOpened = true`); поворот екрана при відкритому діалозі Д2 (`switchToDocument` не виконується; НЕ ПЕРЕВІРЕНО на пристрої); форми для файла з паролем лише з режиму «Поставити»; M1 (чекбокс без /AP); `DISCARD_EMPTY` може прибрати наявний порожній файл за тією ж назвою; кнопка «Зберегти» у два рядки.
- **Не від PR #1:** `lintDebug` для `:core-pdf` і `:core-ads` падає (`MissingPermission INTERNET` в `AdMobAdsManager.kt`, `PropertyEscape` у `gradle.properties`); lint застосунку: 0 помилок, 125 попереджень.
- **Для Власника:** `applicationId` для Play; підпис AAB; `allowBackup="true"`; Android 9–11 димовий тест; гра на телефоні, куди потрапили сліпі дотики QA (гігієна, запис QA 2026-11-14, п. в). Усе в `OWNER_INBOX.md`.
- **Попередня редакція розділу (збережено для історії; Д1–Д3 тепер вирішено, див. вище):**
  - Оновлення QA 2026-11-14 до PR #1 (`1283dbf`): виправлень Д1/Д2/Д3 у коді не було; фактичні тести на тій гілці `:app` 231/0/0, `:core-pdf` 107/0/1, `:core-ads` 4/0/0; lint 0 помилок, 125 попереджень; стрес-пакет `large`: 89 тестів без збоїв.
  - Зі звіту QA 3e: Д1 (низький) 0-байтний `<ім'я>_edited.pdf` після `am kill` у пікері; Д2 (низький) повторний запит пароля після копії; Д3 (низький) вікно пароля перекриває кнопки в ландшафті з клавіатурою.
- **Зі звіту `LARGE_FILES_REPORT.md` та Етапу 4:**
  - F1/F2, F4, F5, F6, F7: **ВИРІШЕНО в Кроці 4.1 та 4.2** (`feature/core-large-files-optimization`, `feature/qa-markup`, `QA Verified` + `Owner Approved` 2026-11-13) — впроваджено `MemoryUsageSetting.setupMixed(16 МБ)` з кеш-каталогом, збереження паролів і AES-128 при операціях сторінок, атомарний `saveSafely`, читання багаторядкових полів, мапінг OOM та розпізнавання tree-URI vs doc-URI у SAF.
  - Діалог ліцензій відкритого ПЗ (OFL 1.1, Apache-2.0, MIT) реалізовано в `LicensesDialogHelper.kt` та перевірено на телефоні S24 Ultra.
  - Розбіжності в `THIRD_PARTY.md` закрито.

## Блокери
- Технічних блокерів немає. Для публікації в Google Play чекають Власника (п. 3.2 Конституції): рішення `applicationId` (код: `com.savoj.volumpdf.anti`), ключ підпису або Play App Signing (AAB непідписаний), акаунт Play Console ($25), рішення щодо `allowBackup`.

## Наступні 3 кроки
1. **Власник (п. 3.2):** відповісти на питання `OWNER_INBOX.md`, п. 8 (`applicationId`, підпис, `allowBackup`) і п. 7 (консоль Play $25). Рекомендація: рішення про `applicationId` до створення застосунку в Play Console.
2. **Після рішень Власника:** підписаний релізний AAB; сторінка магазину з `docs/store/STORE_LISTING.md`, `PRIVACY_POLICY.md`, `DATA_SAFETY.md` (звірити з рішенням про `allowBackup`).
3. **Завантаження в закрите тестування (12 тестувальників на 14 днів)** лише за згодою Власника; до того, за бажанням, Android 9–11 димовий тест на емуляторі й низькі пункти бекдогу.

## НЕ ПЕРЕВІРЕНО (перенесено з джерел)
Димовий тест на фізичних пристроях старіших версій Android 9–11 (API 28, 30); інкрементальне збереження зашифрованих у pdfbox-android 2.0.27.0; Д1d і гілка `SaveOutcome.Failed` на пристрої; поворот екрана при відкритому діалозі Д2; чи підписаний реліз працює так само, як debug (AAB непідписаний).
