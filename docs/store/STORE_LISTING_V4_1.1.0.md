# Повний опис v4 (для випуску 1.1.0), Google Play

> Склав Керівник проєкту, гілка `release/1.1.0-prep`. НІЧОГО не вставлено в Play: вставляє Власник після своєї письмової команди.
> Основа: опис v3 (STORE_LISTING.md розд. 11.3, діє в Play). Змінено лише два пункти й додано один рядок у «Інструменти».
> Plain text (Play не підтримує markdown). Назва й короткий опис без змін. Ліміт Play: повний опис ≤ 4000.

## Що змінено порівняно з v3

| # | Зміна | Чому | Підтвердження |
|---|---|---|---|
| 1 | «Вибір згоди/Політика приватності» тепер «на вкладці Налаштування», не «в меню» | У редизайні 1.1.0 меню з трьома крапками в Бібліотеці немає цих пунктів; вони на вкладці «Налаштування» (розділ приватності) | Знімки телефона 2026-12-17 (вкладка Налаштування, 5 мов); `res/menu/menu_main_bottom.xml:17` (`tab_settings`) |
| 2 | Новий рядок про вибір сторінок на мініатюрах і перегляд результату до збереження (документи до 20 сторінок) | Нова функція редизайну | Перевірено на S24 Ultra: видалення сторінок, вибір на мініатюрах, екран «Перегляд результату» з «Зберегти/Відхилити»; для >20 сторінок діє старий потік (теж перевірено) |
| 3 | Решта тексту без змін | | |

## Довжини (Python `len`)

| Мова | v4 |
|---|---|
| uk | 2402 |
| en-US | 2276 |
| de-DE | 2547 |
| ru-RU | 2402 |
| es-ES | 2615 |

## Тексти для вставки

### uk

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
- Сторінки для видалення чи вилучення обирайте на мініатюрах (документи до 20 сторінок); результат видно до збереження.
- Зображення в PDF.
- Водяні знаки (КОПІЯ, ЗРАЗОК, ЧЕРНЕТКА, КОНФІДЕНЦІЙНО або власний текст) і нумерація сторінок.
- Стиснення PDF: три рівні, від високої якості до найменшого файлу.
- Сканер документів: камерний сканер знаходить краї сторінки, вирівнює зображення й зберігає PDF.

Реклама та приватність
- Застосунок безкоштовний і містить рекламу (Google AdMob). Реклами немає під час читання документа й при відкритті файлу.
- Там, де закон вимагає згоди (наприклад, у ЄЕЗ і Великій Британії), показується форма згоди Google (UMP). Вибір можна змінити на вкладці «Налаштування» (розділ «Приватність»): «Налаштування конфіденційності».
- Політика приватності доступна на вкладці «Налаштування»: «Політика приватності».
- Застосунок не просить широкого доступу до сховища: файли відкриваються через системний вибір.
- Більшість функцій працює офлайн. Для реклами потрібен інтернет.
```

### en-US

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
- Pick pages to delete or extract on thumbnails (documents up to 20 pages); see the result before saving.
- Images to PDF.
- Watermarks (COPY, SAMPLE, DRAFT, CONFIDENTIAL or your own text) and page numbers.
- Compress PDF to a smaller size: three levels, from high quality to the smallest file.
- Document scanner: the camera scanner finds the page edges, straightens the image and saves a PDF.

Ads and privacy
- The app is free and contains ads (Google AdMob). There are no ads while you read a document or when you open a file.
- Where the law requires consent (for example, in the EEA and the UK), a Google consent form (UMP) is shown. You can change your choice any time in the Settings tab: "Privacy settings".
- The privacy policy is available in the Settings tab: "Privacy policy".
- The app does not ask for broad storage access: files are opened through the system file picker.
- Most features work offline. Ads need the internet.
```

### de-DE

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
- Seiten zum Löschen oder Extrahieren wählen Sie auf Vorschaubildern (Dokumente bis 20 Seiten); das Ergebnis sehen Sie vor dem Speichern.
- Bilder zu PDF.
- Wasserzeichen (KOPIE, MUSTER, ENTWURF, VERTRAULICH oder eigener Text) und Seitenzahlen.
- PDF komprimieren: drei Stufen, von hoher Qualität bis zur kleinsten Datei.
- Dokumentenscanner: Der Kamera-Scanner erkennt die Seitenränder, begradigt das Bild und speichert ein PDF.

Werbung und Datenschutz
- Die App ist kostenlos und enthält Werbung (Google AdMob). Beim Lesen und beim Öffnen einer Datei wird keine Werbung gezeigt.
- Wo das Gesetz eine Einwilligung verlangt (zum Beispiel im EWR und in Großbritannien), wird ein Google-Einwilligungsformular (UMP) angezeigt. Ihre Wahl können Sie jederzeit auf der Registerkarte „Einstellungen“ ändern: "Datenschutzeinstellungen".
- Die Datenschutzerklärung finden Sie auf der Registerkarte „Einstellungen“: "Datenschutzerklärung".
- Die App verlangt keinen umfassenden Speicherzugriff: Dateien werden über die Systemauswahl geöffnet.
- Die meisten Funktionen arbeiten offline. Werbung benötigt Internet.
```

### ru-RU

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
- Страницы для удаления или извлечения выбирайте на миниатюрах (документы до 20 страниц); результат виден до сохранения.
- Изображения в PDF.
- Водяные знаки (КОПИЯ, ОБРАЗЕЦ, ЧЕРНОВИК, КОНФИДЕНЦИАЛЬНО или свой текст) и нумерация страниц.
- Сжатие PDF: три уровня, от высокого качества до самого маленького файла.
- Сканер документов: камерный сканер находит края страницы, выравнивает изображение и сохраняет PDF.

Реклама и конфиденциальность
- Приложение бесплатное и содержит рекламу (Google AdMob). Рекламы нет во время чтения документа и при открытии файла.
- Там, где закон требует согласия (например, в ЕЭЗ и Великобритании), показывается форма согласия Google (UMP). Выбор можно изменить на вкладке «Настройки»: «Настройки конфиденциальности».
- Политика конфиденциальности доступна на вкладке «Настройки»: «Политика конфиденциальности».
- Приложение не просит широкого доступа к хранилищу: файлы открываются через системный выбор.
- Большинство функций работает офлайн. Для рекламы нужен интернет.
```

### es-ES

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
- Elige las páginas que quieres eliminar o extraer en miniaturas (documentos de hasta 20 páginas); verás el resultado antes de guardar.
- Imágenes a PDF.
- Marcas de agua (COPIA, MUESTRA, BORRADOR, CONFIDENCIAL o un texto propio) y números de página.
- Comprime el PDF para que pese menos: tres niveles, desde alta calidad hasta el archivo más pequeño.
- Escáner de documentos: el escáner con la cámara detecta los bordes de la página, endereza la imagen y guarda un PDF.

Anuncios y privacidad
- La aplicación es gratuita y contiene anuncios (Google AdMob). No se muestran anuncios mientras lees un documento ni al abrir un archivo.
- Donde la ley exige consentimiento (por ejemplo, en el EEE y el Reino Unido) se muestra un formulario de consentimiento de Google (UMP). Puedes cambiar tu elección en cualquier momento en la pestaña «Ajustes»: «Ajustes de privacidad».
- La política de privacidad está disponible en la pestaña «Ajustes»: «Política de privacidad».
- La aplicación no pide acceso amplio al almacenamiento: los archivos se abren con el selector del sistema.
- La mayoría de las funciones se pueden usar sin conexión. Los anuncios necesitan internet.
```
