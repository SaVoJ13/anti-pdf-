# Google Play Store Listing: Anti PDF

> **2026-12-06 (вечір): мова сторінки за умовчанням — en-US (було uk); переклади: uk, de-DE, es-ES, ru-RU.** Графіка v3.1 (банер і 8 знімків) завантажена для всіх 5 мов 2026-12-06; декларація про ШІ-об'єкти — «не позначати». Країни: 38 без Росії (`DECISIONS.md` 2026-12-06). Позначки «uk (основна)» нижче — історія (до 2026-12-06). Зі слів координатора, перевірено ним у Play Console.
> **2026-12-04: підготовлено опис v3 (після 1.0.3) — розд. 11, 5 мов, у Play НЕ вставлено** (вставляє координатор або Власник). Розд. 1–10 нижче описують опублікований v2.
> **СТАТУС (2026-12-02): ОПУБЛІКОВАНО в Play.** Надіслані зміни №6 (2026-12-02 20:20, «Дані для Google Play», статус «Опубліковано»; звірено в Play Console координатором). Назва варіант A, короткий і повний опис v2 на 5 мовах (uk, en-US, de-DE, ru-RU, es-ES). Рішення Власника за розд. 8: розд. 8 нижче і `DECISIONS.md` 2026-12-02. Що саме опубліковано й довжини: розд. 9.
> _Попередній статус (до 2026-12-02 20:20, лишено як історію):_ Чернетка для Власника. Нічого не опубліковано, у Play Console нічого не вносилось.
> **Версія 2 (2026-12-02, гілка `docs/store-listing-v2`).** Кожне твердження звірено з кодом `main` `590a617` (версія 1.0.2, код 3). Посилання на підтвердження: розд. 6 (таблиця «було → стало → підтвердження в коді»). Що з коду не підтверджується, позначено «НЕ ПЕРЕВІРЕНО» (розд. 7).
> Скорочення шляхів: `A/` = `app/src/main/java/com/savoj/volumpdf/`, `C/` = `core-pdf/src/main/java/com/savoj/volumpdf/core/pdf/`, `res/` = `app/src/main/res/`.

**Application ID:** `com.savoj.volumpdf.anti`
**Назва в застосунку (ярлик):** `Anti PDF` (`res/values/strings.xml`, `app_name`): не змінюється.
**Назва в Play:** з 2026-12-02 (зміни №6) `Anti PDF: читалка й редактор` (uk) і відповідники варіанта A з розд. 1 для інших мов. _Раніше:_ `Anti PDF`; варіанти нової назви в розд. 1, рішення за Власником.
**Category:** Productivity / Tools
**Supported Languages:** Ukrainian (`uk`), English (`en`), German (`de`), Russian (`ru`), Spanish (`es`) (`res/xml/locales_config.xml:4-8`). **З 2026-12-02 (зміни №6) у магазині всі 5 мов:** uk (основна до 2026-12-06; з 2026-12-06 основна — en-US), en-US, de-DE, ru-RU, es-ES (рішення Власника, розд. 8 п. 3). _Раніше:_ У магазині зараз увімкнена лише українська (рішення Власника, `docs/store/RELEASE_NOTES_RC3.md:4`); en/de/ru/es нижче це чернетки на майбутнє.
**Pricing:** Free, with ads (Google AdMob). Реклама показується не під час читання й не при відкритті файлу.
**Ads declaration у Play Console:** "Contains ads" = Yes.
**Target audience (рішення Власника 2026-11-17):** 13+ (групи 13-15, 16-17, 18+; групи «до 13» НЕ вибирати). Аналіз: `docs/release/AGE_13PLUS_ANALYSIS_2026-11-17.md`. Листинг, іконка й скриншоти не повинні виглядати дитячими (мультяшна графіка, ігрові елементи, молоді персонажі).

---

## 1. App Title (max 30 characters)

Зараз: **Anti PDF** *(8 символів)*. Формат нових варіантів: «Anti PDF: …». Без «найкращий», «безкоштовно», «№1», емодзі й капсу. Кількість символів пораховано Python `len`.

| Мова | Варіант A (рекомендовано) | Варіант B | Варіант C |
|---|---|---|---|
| uk | `Anti PDF: читалка й редактор` (28) | `Anti PDF: підпис і сканер` (25) | `Anti PDF: редактор PDF` (22) |
| en | `Anti PDF: Reader & Editor` (25) | `Anti PDF: Sign & Scan` (21) | `Anti PDF: PDF Editor` (20) |
| de | `Anti PDF: Lesen & Bearbeiten` (28) | `Anti PDF: Signieren & Scannen` (29) | `Anti PDF: PDF-Editor` (20) |
| ru | `Anti PDF: читалка и редактор` (28) | `Anti PDF: подпись и сканер` (26) | `Anti PDF: редактор PDF` (22) |
| es | `Anti PDF: lector y editor` (25) | `Anti PDF: firma y escáner` (25) | `Anti PDF: editor de PDF` (23) |

**Чому A:** він одразу каже, що застосунок і читає, і редагує PDF (дві головні дії в коді: `A/ui/reader/ReaderActivity.kt` і режим «Редагувати»), і вміщується в 30 символів у всіх 5 мовах.

---

## 2. Short Description (max 80 characters)

- **en:** `PDF reader and editor: sign, scan, watermark, compress, merge.` *(62)*
- **uk:** `Читання та редагування PDF: підпис, сканер, водяні знаки, стиснення.` *(68)*
- **de:** `PDF lesen und bearbeiten: signieren, scannen, Wasserzeichen, komprimieren.` *(74)*
- **ru:** `Чтение и редактирование PDF: подпись, сканер, водяные знаки, сжатие.` *(68)*
- **es:** `Lector y editor de PDF: firma, escáner, marcas de agua, compresión.` *(67)*

Без змін: усі твердження підтверджені (розд. 6, рядки «Підпис», «Сканер», «Водяні знаки», «Стиснення», «Об'єднання»).

---

## 3. Full Description

### 3.1 English (`en`)

**Anti PDF** is a PDF reader and editor for everyday documents. You open files through Android's system file picker, and the app processes them on your device. The app does not upload your documents to any server and does not need an account.

**Reading**
- Smooth scrolling and pinch-to-zoom.
- Reading themes: day, night and sepia.
- Text search and text selection in the document (on Android 12+, where the system viewer supports it). Search finds real text only: scanned pages without a text layer are not searchable.
- Password-protected PDFs.
- The app remembers where you stopped reading.

**Editing**
- Add text, ✓ and ✗ marks, pen, marker and highlighter drawings and images on top of pages, and save them into the PDF.
- Draw a signature and place it on a page, then move it and change its size.
- Fill in PDF forms: text fields, checkboxes and lists.

**Tools**
- Merge, split, rotate, delete and reorder pages.
- Images to PDF.
- Watermarks (COPY, SAMPLE, DRAFT, CONFIDENTIAL or your own text) and page numbers.
- Compress PDF to a smaller size: three levels, from high quality to the smallest file.
- Document scanner: the camera scanner finds the page edges, straightens the image and saves a PDF.

**Ads and privacy**
- The app is free and contains ads (Google AdMob). There are no ads while you read a document or when you open a file.
- Where the law requires consent (for example, in the EEA and the UK), a Google consent form (UMP) is shown. You can change your choice any time in the menu: "Privacy settings".
- The privacy policy is available in the menu: "Privacy policy".
- The app does not ask for broad storage access: files are opened through the system file picker.
- Most features work offline. Ads need the internet.

### 3.2 Ukrainian (`uk`)

**Anti PDF** це читалка й редактор PDF для щоденних документів. Файли відкриваються через системний вибір файлів Android, і застосунок обробляє їх на вашому пристрої. Застосунок не завантажує ваші документи на сервери й не потребує облікового запису.

**Читання**
- Плавне прокручування й масштабування жестами.
- Теми читання: денна, нічна й сепія.
- Пошук і виділення тексту в документі (на Android 12+, де це підтримує системний переглядач). Пошук знаходить лише справжній текст: у сканах без текстового шару він не працює.
- PDF із паролем.
- Застосунок пам'ятає, де ви зупинилися.

**Редагування**
- Додавайте поверх сторінок текст, позначки ✓ і ✗, малюнки ручкою, маркером чи хайлайтером і зображення та зберігайте їх у PDF.
- Намалюйте підпис і поставте його на сторінку; його можна пересунути й змінити розмір.
- Заповнюйте PDF-форми: текстові поля, прапорці й списки.

**Інструменти**
- Об'єднання, розділення, поворот, видалення й зміна порядку сторінок.
- Зображення в PDF.
- Водяні знаки (КОПІЯ, ЗРАЗОК, ЧЕРНЕТКА, КОНФІДЕНЦІЙНО або власний текст) і нумерація сторінок.
- Стиснення PDF: три рівні, від високої якості до найменшого файлу.
- Сканер документів: камерний сканер знаходить краї сторінки, вирівнює зображення й зберігає PDF.

**Реклама та приватність**
- Застосунок безкоштовний і містить рекламу (Google AdMob). Реклами немає під час читання документа й при відкритті файлу.
- Там, де закон вимагає згоди (наприклад, у ЄЕЗ і Великій Британії), показується форма згоди Google (UMP). Вибір можна змінити в меню: «Налаштування конфіденційності».
- Політика приватності доступна в меню: «Політика приватності».
- Застосунок не просить широкого доступу до сховища: файли відкриваються через системний вибір.
- Більшість функцій працює офлайн. Для реклами потрібен інтернет.

### 3.3 German (`de`)

**Anti PDF** ist ein PDF-Reader und -Editor für den Alltag. Dateien werden über die Android-Dateiauswahl geöffnet, und die App verarbeitet sie auf Ihrem Gerät. Die App lädt Ihre Dokumente nicht auf Server hoch und benötigt kein Konto.

**Lesen**
- Flüssiges Scrollen und Pinch-to-Zoom.
- Lesemodi: Tag, Nacht und Sepia.
- Textsuche und Textauswahl im Dokument (ab Android 12, wo der System-Viewer dies unterstützt). Die Suche findet nur echten Text: In Scans ohne Textebene funktioniert sie nicht.
- Passwortgeschützte PDFs.
- Die App merkt sich die zuletzt gelesene Stelle.

**Bearbeiten**
- Text, Häkchen (✓) und Kreuze (✗), Zeichnungen mit Stift, Marker oder Textmarker und Bilder auf Seiten einfügen und im PDF speichern.
- Unterschrift zeichnen und auf eine Seite setzen, danach verschieben und die Größe ändern.
- PDF-Formulare ausfüllen: Textfelder, Kontrollkästchen und Listen.

**Werkzeuge**
- Seiten zusammenführen, teilen, drehen, löschen und neu ordnen.
- Bilder zu PDF.
- Wasserzeichen (KOPIE, MUSTER, ENTWURF, VERTRAULICH oder eigener Text) und Seitenzahlen.
- PDF komprimieren: drei Stufen, von hoher Qualität bis zur kleinsten Datei.
- Dokumentenscanner: Der Kamera-Scanner erkennt die Seitenränder, begradigt das Bild und speichert ein PDF.

**Werbung und Datenschutz**
- Die App ist kostenlos und enthält Werbung (Google AdMob). Beim Lesen und beim Öffnen einer Datei wird keine Werbung gezeigt.
- Wo das Gesetz eine Einwilligung verlangt (zum Beispiel im EWR und in Großbritannien), wird ein Google-Einwilligungsformular (UMP) angezeigt. Ihre Wahl können Sie jederzeit im Menü ändern: "Datenschutzeinstellungen".
- Die Datenschutzerklärung finden Sie im Menü: "Datenschutzerklärung".
- Die App verlangt keinen umfassenden Speicherzugriff: Dateien werden über die Systemauswahl geöffnet.
- Die meisten Funktionen arbeiten offline. Werbung benötigt Internet.

### 3.4 Russian (`ru`)

**Anti PDF** это программа для чтения и редактирования PDF. Файлы открываются через системный выбор файлов Android, и приложение обрабатывает их на вашем устройстве. Приложение не загружает документы на серверы и не требует учётной записи.

**Чтение**
- Плавная прокрутка и масштабирование жестами.
- Темы чтения: дневная, ночная и сепия.
- Поиск и выделение текста в документе (на Android 12+, где это поддерживает системный просмотрщик). Поиск находит только настоящий текст: в сканах без текстового слоя он не работает.
- PDF с паролем.
- Приложение помнит, где вы остановились.

**Редактирование**
- Добавляйте поверх страниц текст, отметки ✓ и ✗, рисунки ручкой, маркером или выделителем и изображения и сохраняйте их в PDF.
- Нарисуйте подпись и поставьте её на страницу; её можно передвинуть и изменить размер.
- Заполняйте PDF-формы: текстовые поля, флажки и списки.

**Инструменты**
- Объединение, разделение, поворот, удаление и перестановка страниц.
- Изображения в PDF.
- Водяные знаки (КОПИЯ, ОБРАЗЕЦ, ЧЕРНОВИК, КОНФИДЕНЦИАЛЬНО или свой текст) и нумерация страниц.
- Сжатие PDF: три уровня, от высокого качества до самого маленького файла.
- Сканер документов: камерный сканер находит края страницы, выравнивает изображение и сохраняет PDF.

**Реклама и конфиденциальность**
- Приложение бесплатное и содержит рекламу (Google AdMob). Рекламы нет во время чтения документа и при открытии файла.
- Там, где закон требует согласия (например, в ЕЭЗ и Великобритании), показывается форма согласия Google (UMP). Выбор можно изменить в меню: «Настройки конфиденциальности».
- Политика конфиденциальности доступна в меню: «Политика конфиденциальности».
- Приложение не просит широкого доступа к хранилищу: файлы открываются через системный выбор.
- Большинство функций работает офлайн. Для рекламы нужен интернет.

### 3.5 Spanish (`es`)

**Anti PDF** es un lector y editor de PDF para documentos de uso diario. Los archivos se abren con el selector de archivos del sistema Android y la aplicación los procesa en tu dispositivo. La aplicación no sube tus documentos a ningún servidor y no necesita una cuenta.

**Lectura**
- Desplazamiento fluido y zoom con los dedos.
- Temas de lectura: día, noche y sepia.
- Búsqueda y selección de texto en el documento (en Android 12 o superior, donde lo admite el visor del sistema). La búsqueda solo encuentra texto real: no funciona en escaneos sin capa de texto.
- PDF protegidos con contraseña.
- La aplicación recuerda dónde dejaste de leer.

**Edición**
- Añade sobre las páginas texto, marcas ✓ y ✗, dibujos con bolígrafo, rotulador o resaltador e imágenes, y guárdalos en el PDF.
- Dibuja tu firma y colócala en una página; después puedes moverla y cambiar su tamaño.
- Rellena formularios PDF: campos de texto, casillas y listas.

**Herramientas**
- Combina, divide, gira, elimina y reordena páginas.
- Imágenes a PDF.
- Marcas de agua (COPIA, MUESTRA, BORRADOR, CONFIDENCIAL o un texto propio) y números de página.
- Comprime el PDF para que pese menos: tres niveles, desde alta calidad hasta el archivo más pequeño.
- Escáner de documentos: el escáner con la cámara detecta los bordes de la página, endereza la imagen y guarda un PDF.

**Anuncios y privacidad**
- La aplicación es gratuita y contiene anuncios (Google AdMob). No se muestran anuncios mientras lees un documento ni al abrir un archivo.
- Donde la ley exige consentimiento (por ejemplo, en el EEE y el Reino Unido) se muestra un formulario de consentimiento de Google (UMP). Puedes cambiar tu elección en cualquier momento en el menú: «Ajustes de privacidad».
- La política de privacidad está disponible en el menú: «Política de privacidad».
- La aplicación no pide acceso amplio al almacenamiento: los archivos se abren con el selector del sistema.
- La mayoría de las funciones se pueden usar sin conexión. Los anuncios necesitan internet.

---

## 3a. Release notes / What's new (max 500 characters per language)

> **Примітки до випуску 1.0.4 (код 5, перший публічний production-випуск, 5 мов, uk 431 / en-US 382 / de-DE 433 / ru-RU 433 / es-ES 406 символів):** `docs/store/RELEASE_NOTES_1.0.4.md` (звірено з кодом, file:line там; **у Play не вставлено** — вставляє Власник разом з AAB 1.0.4; нижче той самий текст).
>
> **Примітки до випуску 1.0.3 (RC4, 5 мов, uk 462 / en 448 / de 487 / ru 479 / es 464 символів):** `docs/store/RELEASE_NOTES_RC4.md` (звірено з кодом; **вставлено в Play 2026-12-03** у виправленій координатором редакції — 2 зауваження QA; нижче той самий текст).
>
> **Примітки до попереднього випуску 1.0.2:** `docs/store/RELEASE_NOTES_RC3.md` (лише `<uk>`; надіслано Власником у Play 2026-11-26, `CURRENT_STATE.md`). Тут їх не дублюю.
> Нижче **архівний** текст першого випуску 1.0.0 (історія). У v2 виправлено одне твердження: вибір мови застосунку в налаштуваннях Android працює лише на Android 13+ (`res/xml/locales_config.xml:2`, `AndroidManifest.xml:17`). Решту звірено: текст, підпис, малюнки, зображення (`A/ui/reader/PlaceMarkupLogic.kt:12`), форми (`A/ui/reader/ReaderActivity.kt:388`), об'єднання/розділення/стиснення (`A/ui/tools/ToolsAdapter.kt:57, 63, 99`), сканування (`A/ui/scanner/ScanDocumentActivity.kt:100`).

### Примітки до випуску 1.0.4 (production, перший публічний випуск)
- **uk:** Перший публічний випуск Anti PDF. Читайте PDF і редагуйте їх: текст, галочка, хрестик, ручка, хайлайтер і підпис. Можна зберегти до 3 підписів і наступного разу вибрати потрібний одним дотиком. Заповнюйте PDF-форми. Інструменти: створення PDF, злиття, розділення, поворот, видалення й упорядкування сторінок, зображення в PDF, водяний знак, нумерація сторінок, стиснення. Сканування документів камерою. Обліковий запис не потрібен.
- **en-US:** First public release of Anti PDF. Read PDFs and edit them: text, checkmark, cross, pen, highlighter and signature. Save up to 3 signatures and pick the one you need with a single tap next time. Fill in PDF forms. Tools: create PDF, merge, split, rotate, delete and organize pages, images to PDF, watermark, page numbers, compress. Scan documents with your camera. No account needed.
- **de-DE:** Erste öffentliche Version von Anti PDF. PDFs lesen und bearbeiten: Text, Häkchen, Kreuz, Stift, Textmarker und Unterschrift. Bis zu 3 Unterschriften speichern und beim nächsten Mal mit einem Tipp auswählen. PDF-Formulare ausfüllen. Werkzeuge: PDF erstellen, zusammenführen, teilen, Seiten drehen, löschen und ordnen, Bilder in PDF, Wasserzeichen, Seitenzahlen, komprimieren. Dokumente mit der Kamera scannen. Kein Konto erforderlich.
- **ru-RU:** Первый публичный выпуск Anti PDF. Читайте PDF и редактируйте их: текст, галочка, крестик, ручка, выделитель и подпись. Можно сохранить до 3 подписей и в следующий раз выбрать нужную одним касанием. Заполняйте PDF-формы. Инструменты: создание PDF, объединение, разделение, поворот, удаление и упорядочивание страниц, изображения в PDF, водяной знак, нумерация страниц, сжатие. Сканирование документов камерой. Учётная запись не нужна.
- **es-ES:** Primera versión pública de Anti PDF. Lee y edita PDF: texto, marca ✓, cruz, bolígrafo, resaltador y firma. Guarda hasta 3 firmas y elige la que necesites con un toque la próxima vez. Rellena formularios PDF. Herramientas: crear PDF, combinar, dividir, girar, eliminar y ordenar páginas, imágenes a PDF, marca de agua, números de página, comprimir. Escanea documentos con la cámara. No necesitas una cuenta.

### Примітки до випуску 1.0.3 (RC4)
- **uk:** Що нового в 1.0.3: нова панель редагування з двома режимами — «Заповнення» (текст, галочка, хрестик, підпис) і «Малювання» (ручка, хайлайтер, гумка). Підпис тепер має окрему кнопку. Натисніть інструмент ще раз, щоб відкрити його налаштування: колір, товщину чи розмір. Гумка цілком стирає ще не збережену лінію. Можна зберегти до 3 підписів і ставити їх одним дотиком. Меню «Вставити» з короткими назвами пунктів. Нічна тема зберігає відтінки кольорів документа.
- **en-US:** What's new in 1.0.3: a new editing toolbar with two modes — Fill in (text, checkmark, cross, signature) and Draw (pen, highlighter, eraser). Signature now has its own button. Tap a tool again to open its settings: colour, thickness or size. The eraser removes a whole stroke that has not been saved yet. Save up to 3 signatures and place them with one tap. The Insert menu has shorter item names. Night theme keeps the colour hues of your document.
- **de-DE:** Neu in 1.0.3: eine neue Bearbeitungsleiste mit zwei Modi – Ausfüllen (Text, Häkchen, Kreuz, Unterschrift) und Zeichnen (Stift, Textmarker, Radierer). Die Unterschrift hat jetzt eine eigene Schaltfläche. Erneut auf ein Werkzeug tippen öffnet seine Einstellungen: Farbe, Stärke oder Größe. Der Radierer löscht eine ungespeicherte Linie ganz. Bis zu 3 Unterschriften speichern und mit einem Tipp einfügen. Kürzere Namen im Menü „Einfügen“. Das Nachtdesign behält die Farbtöne des Dokuments.
- **ru-RU:** Что нового в 1.0.3: новая панель редактирования с двумя режимами — «Заполнение» (текст, галочка, крестик, подпись) и «Рисование» (ручка, выделитель, ластик). У подписи теперь отдельная кнопка. Нажмите инструмент ещё раз, чтобы открыть его настройки: цвет, толщину или размер. Ластик целиком стирает ещё не сохранённую линию. Можно сохранить до 3 подписей и ставить их одним касанием. Меню «Вставить» с короткими названиями пунктов. Ночная тема сохраняет оттенки цветов документа.
- **es-ES:** Novedades de la 1.0.3: nueva barra de edición con dos modos: Rellenar (texto, marca ✓, cruz, firma) y Dibujar (bolígrafo, resaltador, borrador). La firma tiene ahora su propio botón. Toca de nuevo una herramienta para abrir sus ajustes: color, grosor o tamaño. El borrador elimina entero un trazo aún no guardado. Guarda hasta 3 firmas y colócalas con un toque. El menú Insertar tiene nombres más cortos. El tema nocturno conserva los tonos de color del documento.

### Архів: перший випуск 1.0.0

- **en:** First release of Anti PDF: read and edit PDF files, add text, a signature, drawings and images, fill in forms, merge, split, compress, scan documents. The app is now available in English, Ukrainian, German, Russian and Spanish; on Android 13+ you can pick the language in Android settings for this app.
- **uk:** Перший випуск Anti PDF: читання й редагування PDF, текст, підпис, малюнки й зображення, заповнення форм, об'єднання, розділення, стиснення, сканування документів. Застосунок доступний українською, англійською, німецькою, російською та іспанською; на Android 13+ мову можна обрати в налаштуваннях Android для цього застосунку.
- **de:** Erste Version von Anti PDF: PDF-Dateien lesen und bearbeiten, Text, Unterschrift, Zeichnungen und Bilder hinzufügen, Formulare ausfüllen, zusammenführen, teilen, komprimieren und Dokumente scannen. Die App gibt es auf Englisch, Ukrainisch, Deutsch, Russisch und Spanisch; ab Android 13 lässt sich die Sprache in den Android-Einstellungen für diese App wählen.
- **ru:** Первый выпуск Anti PDF: чтение и редактирование PDF, текст, подпись, рисунки и изображения, заполнение форм, объединение, разделение, сжатие, сканирование документов. Приложение доступно на английском, украинском, немецком, русском и испанском; на Android 13+ язык можно выбрать в настройках Android для этого приложения.
- **es:** Primera versión de Anti PDF: lee y edita archivos PDF, añade texto, firma, dibujos e imágenes, rellena formularios, combina, divide, comprime y escanea documentos. La aplicación está disponible en inglés, ucraniano, alemán, ruso y español; en Android 13 o superior puedes elegir el idioma en los ajustes de Android para esta aplicación.

---

## 4. Що вирішує Власник
Повний перелік питань із варіантами й рекомендацією: розд. 8. Постійні пункти:
- Скріншоти, іконку, графіку функції: готує Власник. Для 13+: діловий нейтральний стиль без мультяшних персонажів і ігрових елементів (Play може відхилити листинг, що «привертає дітей»). Сцени й підписи: `STORE_ASSETS_DRAFT.md` розд. 2.
- Адреса політики приватності: https://savoj13.github.io/anti-pdf-/privacy/ (`BuildConfig.PRIVACY_POLICY_URL`, відкривається з меню `A/ui/main/MainActivity.kt:480`). Контакт розробника: appvsdeveloper@gmail.com.
- Знімки екрана не комітяться.

---

## 5. Як звіряли (v2)
- База: `main` `590a617`. Для кожного твердження знайдено файл і рядок у коді чи ресурсах (`grep` / читання файлу). Відсутність чогось (реклами в читалці, облікового запису, доступу до сховища) доведено пошуком по всьому `app/src/main/java` і маніфесту: результат пошуку вказано в таблиці.
- Допоміжні джерела (не замість коду): `docs/FEATURE_AUDIT.md`, `docs/product/FEATURE_AUDIT_2026-11-23.md`, `docs/MASTER_SPEC.md`, `docs/store/DATA_SAFETY.md`.

## 6. Було → стало → підтвердження в коді

Рядки, позначені «без змін», звірено й залишено як було. Мови: зміна внесена в усі 5 мов, якщо не сказано інакше.

| # | Твердження | Було | Стало | Підтвердження (файл:рядок) |
|---|---|---|---|---|
| 1 | Назва в Play | `Anti PDF` | 3 варіанти «Anti PDF: …» на 5 мов (розд. 1), рішення Власника; ярлик не змінюється | `res/values/strings.xml` `app_name`; `AndroidManifest.xml:16` (`@string/app_name`) |
| 2 | Підпис | «Намалюйте підпис **один раз** і ставте його на документи» | «Намалюйте підпис і поставте його на сторінку; його можна пересунути й змінити розмір» | Підпис лише в пам'яті: `A/ui/reader/ReaderViewModel.kt:359` (`armedSignature`); після одного розміщення скидається `A/ui/reader/ReaderActivity.kt:1156`; шторка лише повертає `Bitmap` `A/ui/reader/SignatureBottomSheetDialogFragment.kt:27, 113, 122`; збереження між сесіями немає. Пересунути/розмір: `A/ui/reader/MarkupOverlayView.kt:419` (`ACTION_MOVE`), `:755` (`finishResize`), `ReaderActivity.kt:1158-1160` |
| 3 | Виділення → маркер | «highlights» / «виділення» | Назви трьох пензлів, як в інтерфейсі кожної мови: uk «ручкою, маркером чи хайлайтером», en «pen, marker and highlighter», de «Stift, Marker oder Textmarker», ru «ручкой, маркером или выделителем», es «bolígrafo, rotulador o resaltador» | `A/ui/reader/PlaceMarkupLogic.kt:22-23` (`InkPreset` PEN, MARKER непрозорий, HIGHLIGHTER напівпрозорий `alpha 0x66`); назви `res/values*/strings.xml:180-182` (`brush_*`); кнопки `A/ui/reader/PlaceBarController.kt:99-101`; анотацій виділення тексту немає (`docs/FEATURE_AUDIT.md` E11) |
| 4 | Позначки ✓/✗ | не було | «позначки ✓ і ✗» | `A/ui/reader/PlaceMarkupLogic.kt:12` (`CHECK`, `CROSS`) |
| 5 | Форми | не було в описі (було в примітках 1.0.0) | «Заповнюйте PDF-форми: текстові поля, прапорці й списки» | `A/ui/reader/ReaderActivity.kt:384-389`; `C/model/FormField.kt:12, 21, 30` (`Text`, `CheckBox`, `Choice`) |
| 6 | Водяні знаки | uk/de/ru: англійські «COPY, DRAFT, CONFIDENTIAL»; усі мови без «ЗРАЗОК» | Назви, як у застосунку цією мовою, і 4 шаблони: uk «КОПІЯ, ЗРАЗОК, ЧЕРНЕТКА, КОНФІДЕНЦІЙНО», en «COPY, SAMPLE, DRAFT, CONFIDENTIAL», de «KOPIE, MUSTER, ENTWURF, VERTRAULICH», ru «КОПИЯ, ОБРАЗЕЦ, ЧЕРНОВИК, КОНФИДЕНЦИАЛЬНО», es «COPIA, MUESTRA, BORRADOR, CONFIDENCIAL» | `res/values*/strings.xml:92-95` (`watermark_preset_*`); кнопки `A/ui/tools/ToolsActivity.kt:252-255` |
| 7 | Стиснення | «збалансоване або максимальне» (2 рівні) | «три рівні, від високої якості до найменшого файлу» | `C/model/CompressionLevel.kt:7-9` (LOW, MEDIUM, HIGH); вибір `A/ui/tools/ToolsActivity.kt:419-421`; `res/values/strings.xml:107-109` |
| 8 | Нічна тема | «нічна тема» | «Теми читання: денна, нічна й сепія» | `A/ui/reader/ReadingTheme.kt:10-12`; `res/values/strings.xml:52-54` |
| 9 | Пошук | «Виділення тексту й пошук (на Android 12+…)» | те саме + «Пошук знаходить лише справжній текст: у сканах без текстового шару він не працює» | Пошук: `A/ui/reader/ReaderActivity.kt:282-283`, `A/ui/reader/PdfViewerBridge.kt:54-57`; OCR у коді немає (`docs/FEATURE_AUDIT.md` T14). «Android 12+» з `docs/MASTER_SPEC.md:15` (R3), у коді перевірки версії немає: НЕ ПЕРЕВІРЕНО (розд. 7) |
| 10 | Згода UMP | «У регіонах, де потрібна згода (ЄЕЗ, Велика Британія)» | «Там, де закон вимагає згоди (наприклад, у ЄЕЗ і Великій Британії)» | Регіони визначає Google, не код; пункт меню видно лише коли UMP цього вимагає: `A/ui/main/MainActivity.kt:411`; форма `:456-457`; запит згоди `:164` |
| 11 | Сканер | «…зберігає **чистий** PDF» | «…зберігає PDF» (без оцінки якості) | `A/ui/scanner/ScanDocumentActivity.kt:100`; режим FULL `A/ui/scanner/DocumentScannerLogic.kt:50`, формати `:47-48` |
| 12 | Мова в налаштуваннях (примітки 1.0.0) | «мову можна обрати в налаштуваннях Android» | «на Android 13+ мову можна обрати…» | `res/xml/locales_config.xml:2-8`; `AndroidManifest.xml:17`; `minSdk = 28` `app/build.gradle.kts:30` |
| 13 | Акаунт | «не потребує акаунта» | «не потребує облікового запису» (лише слово, uk) | Залежностей входу немає: `app/build.gradle.kts:99-115`; власний дозвіл лише `INTERNET` `AndroidManifest.xml:4` |
| 14 | Обробка на пристрої, без завантаження | без змін | без змін | Мережевих викликів у коді застосунку немає (`grep http/upload` по `app/src/main/java`, `core-pdf/src/main/java`: лише URL політики `MainActivity.kt:480`); операції PdfBox у `core-pdf`. Сканер: див. розд. 7 |
| 15 | Вибір файлів через систему, без широкого доступу | без змін | без змін | `A/ui/main/MainActivity.kt:54, 208-209` (`OpenDocument`, `application/pdf`); `AndroidManifest.xml:4` (лише `INTERNET`) |
| 16 | Прокрутка, жести, масштаб | без змін | без змін (окремо від тем) | Переглядач `A/ui/reader/PdfViewerBridge.kt:20-21` (`androidx.pdf`); масштаб у HUD `A/ui/reader/ReaderActivity.kt:301-310` |
| 17 | PDF із паролем | без змін | без змін | Діалог пароля `A/ui/reader/ReaderActivity.kt:415, 434`; перегляд виконує `androidx.pdf`. Обмеження в розд. 7 |
| 18 | Пам'ятає місце | без змін | без змін | `A/ui/reader/ReaderActivity.kt:222` (`targetRestorePage(doc.lastPageRead…)`) |
| 19 | Збереження в PDF | без змін | без змін | `A/ui/reader/ReaderActivity.kt:2163` (`savePending`), `:2234` (`saveIntoChosenCopy`) |
| 20 | Зображення на сторінку | без змін | без змін | `A/ui/reader/ReaderActivity.kt:705, 2271` |
| 21 | Об'єднання, розділення, поворот, видалення, порядок | без змін | без змін | `A/ui/tools/ToolsAdapter.kt:51, 57, 63, 69, 75`; перетягування `A/ui/organizer/PageOrganizerActivity.kt:130` |
| 22 | Зображення в PDF, нумерація | без змін | без змін | `A/ui/tools/ToolsAdapter.kt:81, 93` |
| 23 | Реклама AdMob, її немає в читалці й при відкритті | без змін | без змін | Банер `A/ui/main/MainActivity.kt:165`, `A/ui/tools/ToolsActivity.kt:147`; interstitial лише після дії інструмента `ToolsActivity.kt:487`; `AdMobAdsManager` використовують лише `MainActivity.kt:85` і `ToolsActivity.kt:108` (`grep` по `app/src/main/java`), у `ReaderActivity.kt` звернень немає |
| 24 | Пункти меню «Налаштування конфіденційності», «Політика приватності» | без змін | без змін | `res/menu/menu_main.xml:57-63`; назви `res/values*/strings.xml:331-332` збігаються з текстом опису у 5 мовах |
| 25 | Більшість функцій офлайн, реклама потребує інтернету | без змін | без змін | Власний дозвіл лише `INTERNET` (`AndroidManifest.xml:4`), його використовують реклама й посилання на політику; операції з PDF локальні (`core-pdf`) |
| 26 | Короткий опис (5 мов) | без змін | без змін | Підпис `PlaceMarkupLogic.kt:12`; сканер `ScanDocumentActivity.kt:100`; водяний знак, стиснення, об'єднання `ToolsAdapter.kt:87, 99, 57` |
| 27 | Мови (5) | без змін | без змін | `res/xml/locales_config.xml:4-8`; `res/values`, `values-uk`, `values-de`, `values-ru`, `values-es` |

## 7. НЕ ПЕРЕВІРЕНО (твердження лишені в тексті, але код їх повністю не доводить)
1. **«Android 12+» для пошуку й виділення тексту.** Джерело лише специфікація (`docs/MASTER_SPEC.md:15`, R3); перевірки версії в коді немає; Android 9–11 не перевірявся ніде (`CURRENT_STATE.md`).
2. **Виділення тексту.** Робить бібліотека `androidx.pdf`, у нашому коді його немає (`docs/FEATURE_AUDIT.md` R1).
3. **PDF із паролем при перегляді.** Пароль для перегляду питає `androidx.pdf`; як саме і чи локалізовано: НЕ ПЕРЕВІРЕНО (`docs/FEATURE_AUDIT.md` §2.3 п. 1). Інструменти (об'єднати, стиснути тощо) пароль не питають, а показують помилку (там само, п. 4).
4. **Сканер «знаходить краї й вирівнює».** Це робить компонент Google у режимі FULL (`DocumentScannerLogic.kt:50`), не наш код. Чи обробляє він зображення лише на пристрої, Google прямо не підтверджує (`docs/store/DATA_SAFETY.md` розд. 2.1). Технічну діагностику сканер передає Google.
5. **Регіони показу форми згоди.** Визначає Google UMP; у коді лише перевірка «чи потрібно» (`MainActivity.kt:411`).
6. **Сканер без інтернету.** Компонент сканера Google може потребувати завантаження модуля через інтернет; поведінку без мережі не перевіряли. Формулювання «більшість функцій працює офлайн» це покриває.

## 8. Питання Власнику (з варіантами й рекомендацією)
1. **Назва в Play.** (а) `Anti PDF: читалка й редактор` і відповідники (рекомендовано); (б) `Anti PDF: підпис і сканер`; (в) лишити `Anti PDF`. Змінює назву лише в магазині; ярлик лишається «Anti PDF».
2. **Фраза «на Android 12+» про пошук і виділення тексту.** (а) Лишити, доки Android 9–11 не перевірено на емуляторі (рекомендовано: обережніше); (б) прибрати після перевірки, якщо там працює.
3. **Мови магазину.** Зараз увімкнена лише українська. (а) Додати англійську разом із публічним випуском (рекомендовано: найбільша аудиторія, текст готовий); (б) додати всі 5; (в) лишити лише українську.
4. **PDF із паролем.** Інструменти з такими файлами не працюють. (а) Лишити рядок «PDF із паролем» як є (стосується читання й редагування) (рекомендовано); (б) уточнити «читання й редагування PDF із паролем».

**Рішення Власника (2026-12-02), усі 4 питання ЗАКРИТО** (`DECISIONS.md` 2026-12-02, `OWNER_INBOX.md` розд. «2026-12-02» п. 8):
1. Назва: (а) `Anti PDF: читалка й редактор` і відповідники варіанта A (розд. 1).
2. «Android 12+»: (а) лишити.
3. Мови магазину: **(б) усі 5** (uk, en-US, de-DE, ru-RU, es-ES), бо застосунок націлено на 26 країн (зміни №5; з 2026-12-06 — 38 країн без Росії). Це змінює попередню рекомендацію (а) «додати лише англійську».
4. PDF із паролем: (а) лишити рядок як є.

## 9. Що опубліковано в Play (надіслані зміни №6, 2026-12-02 20:20, «Опубліковано»)

Джерело: Власник і координатор, звірено в Play Console 2026-12-02. Агенти Play Console не відкривали.

| Мова в Play | Назва (розд. 1, варіант A) | Короткий опис (розд. 2) | Повний опис (розд. 3) | Довжини в Play: назва / короткий / повний |
|---|---|---|---|---|
| uk (основна) | `Anti PDF: читалка й редактор` | розд. 2 `uk` | розд. 3.2 | 28 / 68 / 1773 |
| en-US | `Anti PDF: Reader & Editor` | розд. 2 `en` | розд. 3.1 | 25 / 62 / 1725 |
| de-DE | `Anti PDF: Lesen & Bearbeiten` | розд. 2 `de` | розд. 3.3 | 28 / 74 / 1855 |
| ru-RU | `Anti PDF: читалка и редактор` | розд. 2 `ru` | розд. 3.4 | 28 / 68 / 1798 |
| es-ES | `Anti PDF: lector y editor` | розд. 2 `es` | розд. 3.5 | 25 / 67 / 1996 |

- Довжини збігаються з цим документом (перераховано Python `len`: повний опис з розд. 3 без `**`, для uk із тире). Назви й короткі описи: числа в дужках у розд. 1 і 2.
- Відмінності тексту в Play від розд. 3: прибрано markdown (`**`); в uk додано тире: «Anti PDF – це …». Зміст не змінено.
- Не змінювали: графіку, скриншоти, декларацію про ШІ («Не позначати об'єкти»).
- Попередній опис у Play дослівно містив неправдиве «Власний підпис, який можна використовувати знову»; після змін №6 його немає. (Розд. 6, рядок 2 стосується іншого, близького за змістом формулювання чернетки: «Намалюйте підпис один раз і ставте його на документи».)
- Країни закритого тесту Alpha (зміни №5, 2026-12-02 13:26, опубліковано 13:35): 26 (перелік у `CURRENT_STATE.md`). Мовної версії es-419 (Латинська Америка) немає, хоча є Мексика: питання Власнику `OWNER_INBOX.md` розд. «2026-12-02» п. 10.

## 10. Беклог опису (додано 2026-12-03)
- **[ВИКОНАНО 2026-12-04: чернетка v3, розд. 11; рішення Власника — `OWNER_INBOX.md` п. 14]** **Після випуску RC4 у Play:** повернути в опис фразу про збережені підписи (наприклад, «Збережіть до 3 підписів і ставте їх одним дотиком»). Бібліотеку підписів злито в `main` 2026-12-03 (PR #72), тож після випуску фраза стане правдою. Перед поверненням: звірити з кодом (`A/ui/reader/SignatureLibrary.kt` `MAX_SIGNATURES = 3`; мініатюри й «Зберегти для наступного разу» в `A/ui/reader/SignatureBottomSheetDialogFragment.kt`), переконатися, що версія з бібліотекою реально вийшла в Play, оновити розд. 6 (рядок 2) і перекласти на всі 5 мов. Публікацію змін у Play виконує Власник.

## 11. Опис v3 (після 1.0.3) — ВСТАВЛЕНО в Play 2026-12-04 (надіслані зміни №8, «Перевіряється»)
> **Статус 2026-12-04 (рішення Власника, `OWNER_INBOX.md` п. 17):** координатор вставив v3 у Play 2026-12-04 — 5 мов, лише «Повний опис»; назва й короткий опис без змін. Надіслані зміни №8 о 7:22, статус «Перевіряється». Довжини в Play: uk 2221, es 2453, en 2154, de 2349, ru 2249 (збігаються з розд. 11.1). Німецький текст у Play вже з виправленням QA: «Für Text, Häkchen, Kreuze und Linien …» замість «Für Text, Zeichen und Linien …»; те саме виправлення застосовано нижче в 11.3 (гілка `feature/admob-production-flag`). Агент Play Console не відкривав; статус — зі слів координатора, НЕ ПЕРЕВІРЕНО агентом.
> Склав Керівник проєкту (Агент 0), 2026-12-04, гілка `docs/rc4-closed-prod-prep`, база `main` `8084530` (версія 1.0.3, код 4, у Play «Alpha» «Активні»). Рішення Власника 2026-12-04: `OWNER_INBOX.md` п. 14 — «так». У Play вставляє координатор або Власник; агент Play Console не відкривав.
> **Plain text** (без markdown, Play не підтримує `**`): копіювати вміст блоків як є. Назва й короткий опис — **без змін** (розд. 1 варіант A, розд. 2). Порівняно з v2 змінено лише розділ «Редагування» і рядок про нічну тему; решту не чіпали (розд. 6 v2).

### 11.1 Довжини (Python `len`; ліміти Play: повний ≤ 4000, короткий ≤ 80)
| Мова в Play | Повний опис v3 | Повний v2 (було в Play) | Короткий (без змін) |
|---|---|---|---|
| uk (основна) | 2221 | 1773 | 68 |
| en-US | 2154 | 1725 | 62 |
| de-DE | 2349 (було 2341 до виправлення QA) | 1855 | 74 |
| ru-RU | 2249 | 1798 | 68 |
| es-ES | 2453 | 1996 | 67 |

### 11.2 Що змінено і підтвердження в коді (`main` `8084530`)
| # | Твердження v3 | Підтвердження (файл:рядок) |
|---|---|---|
| 1 | Панель редагування з двома режимами: «Заповнення» (текст, ✓, ✗, підпис) і «Малювання» (ручка, хайлайтер, гумка) | `A/ui/reader/EditToolbarLogic.kt:10` (`EditMode { FILL, DRAW }`), `:27-28` (`FILL_TOOLS` = TEXT, CHECK, CROSS, SIGNATURE, SELECT; `DRAW_TOOLS` = PEN, HIGHLIGHTER, ERASER, SELECT); панель `res/layout/activity_reader.xml:686` (`placeToolBar`), кнопка «Підпис» `:725` (`btnBarSignature`); перемикач режиму — рядки `edit_mode_to_fill`/`edit_mode_to_draw` (`res/values-uk/strings.xml:440-441`, `values-ru:440-441`, `values:428-429`, `values-de:428-429`, `values-es:434-435`). «Виділити» (SELECT) в описі не згадано — допоміжний інструмент |
| 2 | Текст, ✓/✗, ручка/маркер/хайлайтер, зображення, збереження в PDF (з v2) | Без змін за змістом: `A/ui/reader/PlaceMarkupLogic.kt:23` (`PEN`, `MARKER`, `HIGHLIGHTER`); маркер — перемикач типу в картці ручки `A/ui/reader/PlaceBarController.kt:93-95`, `EditToolbarLogic.kt:105` (`INK_TYPE`); решта — розд. 6 рядки 4, 19, 20 (номери рядків там на `590a617`) |
| 3 | Для тексту, позначок і ліній повторне натискання вибраного інструмента відкриває налаштування: колір і розмір | `EditToolbarLogic.kt:91` (`onToolTap`), `:105-108` (`toolSections`: PEN, HIGHLIGHTER, TEXT, CHECK/CROSS — усі мають `SIZE` і `COLOR`); `:109` — у підпису, «Виділити» й гумки картки немає, тому твердження обмежено текстом, позначками й лініями (зауваження QA З-1 до приміток 1.0.3) |
| 4 | Гумка цілком стирає ще не збережені лінії | `EditToolbarLogic.kt:165-168` (`InkEraser`: весь штрих, лише незбережена розмітка сеансу; текст, ✓, ✗, підпис, зображення не чіпає); `A/ui/reader/PlaceEditor.kt:242` (`eraseInk`); `A/ui/reader/MarkupOverlayView.kt:80` (`items: List<PendingMarkup>` — лише незбережене) |
| 5 | Підпис: намалювати, поставити, пересунути, змінити розмір (з v2) | Без змін: розд. 6 рядок 2 (переміщення й розмір `MarkupOverlayView`, номери на `590a617`) |
| 6 | До 3 підписів можна зберегти | `A/ui/reader/SignatureLibrary.kt:90` (`MAX_SIGNATURES = 3`), `:35` (`willReplaceOldest`); галочка «Зберегти для наступного разу» `res/values-uk/strings.xml:198` (`signature_save_for_next`, 5 мов, рядок 198); збереження `A/ui/reader/SignatureBottomSheetDialogFragment.kt:284`; підказка про заміну найстарішого `:234` |
| 7 | Зберігаються лише на цьому пристрої | Приватна папка застосунку: `SignatureLibrary.kt:6` (`filesDir/signatures/`), `:91` (`DIR_NAME`), `SignatureBottomSheetDialogFragment.kt:53-54`; виключено з хмарного бекапу й перенесення: `res/xml/data_extraction_rules.xml:8, 11`, `res/xml/backup_rules.xml:4`, `AndroidManifest.xml:13-15` (`allowBackup=false`); мережевих викликів у коді немає (розд. 6 рядок 14) |
| 8 | Наступного разу потрібний підпис вибирається одним дотиком | Дотик по мініатюрі: `SignatureBottomSheetDialogFragment.kt:224` → `onSavedClicked` `:238-249` → `deliver`; далі `A/ui/reader/ReaderActivity.kt:668, 671-677` (`armSignature`) і підказка «Торкніться сторінки, щоб поставити підпис» (`res/values-uk/strings.xml:243`). Тобто одним дотиком підпис **вибирається**; на сторінку його ставить ще один дотик — тому в v3 «вибирається», а не «ставиться» (примітки 1.0.3 «ставити їх одним дотиком» — спрощення, див. `project_log.md` 2026-12-04) |
| 9 | Нічна тема зберігає відтінки кольорів документа | `A/ui/reader/ReadingThemeLogic.kt:25-40` (інверсія + поворот відтінку на 180°); телефон «ок» (`NIGHT_THEME_DEVICE_CHECKLIST.md`, RC4 розд. B п. 10) |

**НЕ ПЕРЕВІРЕНО (як у v2, розд. 7):** «Android 12+», виділення тексту, PDF із паролем, сканер. Нового непідтвердженого в v3 немає.

### 11.3 Повний опис v3 (plain text для вставки)

**uk (основна)** (2221 символів):

```
Anti PDF – це читалка й редактор PDF для щоденних документів. Файли відкриваються через системний вибір файлів Android, і застосунок обробляє їх на вашому пристрої. Застосунок не завантажує ваші документи на сервери й не потребує облікового запису.

Читання
- Плавне прокручування й масштабування жестами.
- Теми читання: денна, нічна й сепія. Нічна тема зберігає відтінки кольорів документа.
- Пошук і виділення тексту в документі (на Android 12+, де це підтримує системний переглядач). Пошук знаходить лише справжній текст: у сканах без текстового шару він не працює.
- PDF із паролем.
- Застосунок пам'ятає, де ви зупинилися.

Редагування
- Панель редагування з двома режимами: «Заповнення» (текст, ✓, ✗, підпис) і «Малювання» (ручка, хайлайтер, гумка).
- Додавайте поверх сторінок текст, позначки ✓ і ✗, малюнки ручкою, маркером чи хайлайтером і зображення та зберігайте їх у PDF.
- Для тексту, позначок і ліній натисніть вибраний інструмент ще раз, щоб відкрити налаштування: колір і розмір.
- Гумка цілком стирає ще не збережені лінії.
- Намалюйте підпис і поставте його на сторінку; його можна пересунути й змінити розмір. Можна зберегти до 3 підписів: вони зберігаються лише на цьому пристрої, а наступного разу потрібний вибирається одним дотиком.
- Заповнюйте PDF-форми: текстові поля, прапорці й списки.

Інструменти
- Об'єднання, розділення, поворот, видалення й зміна порядку сторінок.
- Зображення в PDF.
- Водяні знаки (КОПІЯ, ЗРАЗОК, ЧЕРНЕТКА, КОНФІДЕНЦІЙНО або власний текст) і нумерація сторінок.
- Стиснення PDF: три рівні, від високої якості до найменшого файлу.
- Сканер документів: камерний сканер знаходить краї сторінки, вирівнює зображення й зберігає PDF.

Реклама та приватність
- Застосунок безкоштовний і містить рекламу (Google AdMob). Реклами немає під час читання документа й при відкритті файлу.
- Там, де закон вимагає згоди (наприклад, у ЄЕЗ і Великій Британії), показується форма згоди Google (UMP). Вибір можна змінити в меню: «Налаштування конфіденційності».
- Політика приватності доступна в меню: «Політика приватності».
- Застосунок не просить широкого доступу до сховища: файли відкриваються через системний вибір.
- Більшість функцій працює офлайн. Для реклами потрібен інтернет.
```

**en-US** (2154 символів):

```
Anti PDF is a PDF reader and editor for everyday documents. You open files through Android's system file picker, and the app processes them on your device. The app does not upload your documents to any server and does not need an account.

Reading
- Smooth scrolling and pinch-to-zoom.
- Reading themes: day, night and sepia. The night theme keeps the colour hues of your document.
- Text search and text selection in the document (on Android 12+, where the system viewer supports it). Search finds real text only: scanned pages without a text layer are not searchable.
- Password-protected PDFs.
- The app remembers where you stopped reading.

Editing
- An editing toolbar with two modes: Fill in (text, ✓, ✗, signature) and Draw (pen, highlighter, eraser).
- Add text, ✓ and ✗ marks, pen, marker and highlighter drawings and images on top of pages, and save them into the PDF.
- For text, marks and lines, tap the selected tool again to open its settings: colour and size.
- The eraser removes whole strokes that have not been saved yet.
- Draw a signature and place it on a page, then move it and change its size. Save up to 3 signatures: they are kept only on this device, and next time you pick one with a single tap.
- Fill in PDF forms: text fields, checkboxes and lists.

Tools
- Merge, split, rotate, delete and reorder pages.
- Images to PDF.
- Watermarks (COPY, SAMPLE, DRAFT, CONFIDENTIAL or your own text) and page numbers.
- Compress PDF to a smaller size: three levels, from high quality to the smallest file.
- Document scanner: the camera scanner finds the page edges, straightens the image and saves a PDF.

Ads and privacy
- The app is free and contains ads (Google AdMob). There are no ads while you read a document or when you open a file.
- Where the law requires consent (for example, in the EEA and the UK), a Google consent form (UMP) is shown. You can change your choice any time in the menu: "Privacy settings".
- The privacy policy is available in the menu: "Privacy policy".
- The app does not ask for broad storage access: files are opened through the system file picker.
- Most features work offline. Ads need the internet.
```

**de-DE** (2349 символів):

```
Anti PDF ist ein PDF-Reader und -Editor für den Alltag. Dateien werden über die Android-Dateiauswahl geöffnet, und die App verarbeitet sie auf Ihrem Gerät. Die App lädt Ihre Dokumente nicht auf Server hoch und benötigt kein Konto.

Lesen
- Flüssiges Scrollen und Pinch-to-Zoom.
- Lesemodi: Tag, Nacht und Sepia. Der Nachtmodus behält die Farbtöne des Dokuments.
- Textsuche und Textauswahl im Dokument (ab Android 12, wo der System-Viewer dies unterstützt). Die Suche findet nur echten Text: In Scans ohne Textebene funktioniert sie nicht.
- Passwortgeschützte PDFs.
- Die App merkt sich die zuletzt gelesene Stelle.

Bearbeiten
- Bearbeitungsleiste mit zwei Modi: Ausfüllen (Text, ✓, ✗, Unterschrift) und Zeichnen (Stift, Textmarker, Radierer).
- Text, Häkchen (✓) und Kreuze (✗), Zeichnungen mit Stift, Marker oder Textmarker und Bilder auf Seiten einfügen und im PDF speichern.
- Für Text, Häkchen, Kreuze und Linien erneut auf das gewählte Werkzeug tippen, um die Einstellungen zu öffnen: Farbe und Größe.
- Der Radierer löscht noch nicht gespeicherte Linien ganz.
- Unterschrift zeichnen und auf eine Seite setzen, danach verschieben und die Größe ändern. Bis zu 3 Unterschriften lassen sich speichern: Sie bleiben nur auf diesem Gerät, und beim nächsten Mal wählen Sie eine mit einem Tipp aus.
- PDF-Formulare ausfüllen: Textfelder, Kontrollkästchen und Listen.

Werkzeuge
- Seiten zusammenführen, teilen, drehen, löschen und neu ordnen.
- Bilder zu PDF.
- Wasserzeichen (KOPIE, MUSTER, ENTWURF, VERTRAULICH oder eigener Text) und Seitenzahlen.
- PDF komprimieren: drei Stufen, von hoher Qualität bis zur kleinsten Datei.
- Dokumentenscanner: Der Kamera-Scanner erkennt die Seitenränder, begradigt das Bild und speichert ein PDF.

Werbung und Datenschutz
- Die App ist kostenlos und enthält Werbung (Google AdMob). Beim Lesen und beim Öffnen einer Datei wird keine Werbung gezeigt.
- Wo das Gesetz eine Einwilligung verlangt (zum Beispiel im EWR und in Großbritannien), wird ein Google-Einwilligungsformular (UMP) angezeigt. Ihre Wahl können Sie jederzeit im Menü ändern: "Datenschutzeinstellungen".
- Die Datenschutzerklärung finden Sie im Menü: "Datenschutzerklärung".
- Die App verlangt keinen umfassenden Speicherzugriff: Dateien werden über die Systemauswahl geöffnet.
- Die meisten Funktionen arbeiten offline. Werbung benötigt Internet.
```

**ru-RU** (2249 символів):

```
Anti PDF это программа для чтения и редактирования PDF. Файлы открываются через системный выбор файлов Android, и приложение обрабатывает их на вашем устройстве. Приложение не загружает документы на серверы и не требует учётной записи.

Чтение
- Плавная прокрутка и масштабирование жестами.
- Темы чтения: дневная, ночная и сепия. Ночная тема сохраняет оттенки цветов документа.
- Поиск и выделение текста в документе (на Android 12+, где это поддерживает системный просмотрщик). Поиск находит только настоящий текст: в сканах без текстового слоя он не работает.
- PDF с паролем.
- Приложение помнит, где вы остановились.

Редактирование
- Панель редактирования с двумя режимами: «Заполнение» (текст, ✓, ✗, подпись) и «Рисование» (ручка, выделитель, ластик).
- Добавляйте поверх страниц текст, отметки ✓ и ✗, рисунки ручкой, маркером или выделителем и изображения и сохраняйте их в PDF.
- Для текста, отметок и линий нажмите выбранный инструмент ещё раз, чтобы открыть настройки: цвет и размер.
- Ластик целиком стирает ещё не сохранённые линии.
- Нарисуйте подпись и поставьте её на страницу; её можно передвинуть и изменить размер. Можно сохранить до 3 подписей: они хранятся только на этом устройстве, а в следующий раз нужная выбирается одним касанием.
- Заполняйте PDF-формы: текстовые поля, флажки и списки.

Инструменты
- Объединение, разделение, поворот, удаление и перестановка страниц.
- Изображения в PDF.
- Водяные знаки (КОПИЯ, ОБРАЗЕЦ, ЧЕРНОВИК, КОНФИДЕНЦИАЛЬНО или свой текст) и нумерация страниц.
- Сжатие PDF: три уровня, от высокого качества до самого маленького файла.
- Сканер документов: камерный сканер находит края страницы, выравнивает изображение и сохраняет PDF.

Реклама и конфиденциальность
- Приложение бесплатное и содержит рекламу (Google AdMob). Рекламы нет во время чтения документа и при открытии файла.
- Там, где закон требует согласия (например, в ЕЭЗ и Великобритании), показывается форма согласия Google (UMP). Выбор можно изменить в меню: «Настройки конфиденциальности».
- Политика конфиденциальности доступна в меню: «Политика конфиденциальности».
- Приложение не просит широкого доступа к хранилищу: файлы открываются через системный выбор.
- Большинство функций работает офлайн. Для рекламы нужен интернет.
```

**es-ES** (2453 символів):

```
Anti PDF es un lector y editor de PDF para documentos de uso diario. Los archivos se abren con el selector de archivos del sistema Android y la aplicación los procesa en tu dispositivo. La aplicación no sube tus documentos a ningún servidor y no necesita una cuenta.

Lectura
- Desplazamiento fluido y zoom con los dedos.
- Temas de lectura: día, noche y sepia. El tema nocturno conserva los tonos de color del documento.
- Búsqueda y selección de texto en el documento (en Android 12 o superior, donde lo admite el visor del sistema). La búsqueda solo encuentra texto real: no funciona en escaneos sin capa de texto.
- PDF protegidos con contraseña.
- La aplicación recuerda dónde dejaste de leer.

Edición
- Barra de edición con dos modos: Rellenar (texto, ✓, ✗, firma) y Dibujar (bolígrafo, resaltador, borrador).
- Añade sobre las páginas texto, marcas ✓ y ✗, dibujos con bolígrafo, rotulador o resaltador e imágenes, y guárdalos en el PDF.
- Para texto, marcas y líneas, toca de nuevo la herramienta elegida para abrir sus ajustes: color y tamaño.
- El borrador elimina enteros los trazos aún no guardados.
- Dibuja tu firma y colócala en una página; después puedes moverla y cambiar su tamaño. Puedes guardar hasta 3 firmas: se quedan solo en este dispositivo y la próxima vez eliges la que necesites con un toque.
- Rellena formularios PDF: campos de texto, casillas y listas.

Herramientas
- Combina, divide, gira, elimina y reordena páginas.
- Imágenes a PDF.
- Marcas de agua (COPIA, MUESTRA, BORRADOR, CONFIDENCIAL o un texto propio) y números de página.
- Comprime el PDF para que pese menos: tres niveles, desde alta calidad hasta el archivo más pequeño.
- Escáner de documentos: el escáner con la cámara detecta los bordes de la página, endereza la imagen y guarda un PDF.

Anuncios y privacidad
- La aplicación es gratuita y contiene anuncios (Google AdMob). No se muestran anuncios mientras lees un documento ni al abrir un archivo.
- Donde la ley exige consentimiento (por ejemplo, en el EEE y el Reino Unido) se muestra un formulario de consentimiento de Google (UMP). Puedes cambiar tu elección en cualquier momento en el menú: «Ajustes de privacidad».
- La política de privacidad está disponible en el menú: «Política de privacidad».
- La aplicación no pide acceso amplio al almacenamiento: los archivos se abren con el selector del sistema.
- La mayoría de las funciones se pueden usar sin conexión. Los anuncios necesitan internet.
```
