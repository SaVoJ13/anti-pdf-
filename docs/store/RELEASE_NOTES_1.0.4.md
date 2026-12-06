# Примітки до випуску 1.0.4 (код 5, Google Play «Що нового», production)

> Склав Керівник проєкту (Агент 0), 2026-12-05, гілка `release/1.0.4` від `main` `cd69f1b`. У Play Console агент нічого не вносив: вставляє Власник.
> 1.0.4 — **перший публічний (production) випуск** (рішення Власника 2026-12-05, `DECISIONS.md`). Код проти 1.0.3 не змінено, лише версія; відмінність збірки — бойові AdMob ID (`-Pproduction=true`). Тому примітки коротко описують, що вміє застосунок, а не «що нового проти 1.0.3». Реклама в примітках не згадується (як і в 1.0.3).
> Мови: 5 (uk, en-US, de-DE, ru-RU, es-ES), як для RC4. Ліміт Play ≤ 500 символів на мову.

## Підтвердження в коді (`main` `cd69f1b`; `A` = `app/src/main/java/com/savoj/volumpdf`)
| Твердження | Підтвердження (файл:рядок) |
|---|---|
| Читання PDF | `A/ui/reader/PdfViewerBridge.kt:21` (`androidx.pdf` `PdfViewerFragment`), `:45` |
| Редагування: текст, галочка, хрестик, підпис; ручка, хайлайтер | `A/ui/reader/EditToolbarLogic.kt:27` (`FILL_TOOLS` = TEXT, CHECK, CROSS, SIGNATURE, SELECT), `:28` (`DRAW_TOOLS` = PEN, HIGHLIGHTER, ERASER, SELECT) |
| До 3 підписів можна зберегти й наступного разу **вибрати** одним дотиком | `A/ui/reader/SignatureLibrary.kt:90` (`MAX_SIGNATURES = 3`); вибір мініатюрою — `A/ui/reader/SignatureBottomSheetDialogFragment.kt:224`, `:238-249`. На сторінку підпис ставить ще один дотик, тому «вибрати», а не «поставити» (`STORE_LISTING.md` розд. 11.2 п. 8) |
| Заповнення PDF-форм | `A/ui/reader/ReaderActivity.kt:388-393` (`FillFormBottomSheetDialogFragment`); `A/ui/reader/FormEditing.kt` |
| Інструменти: створити PDF, злиття, розділення, поворот, видалення й упорядкування сторінок, зображення в PDF, водяний знак, нумерація сторінок, стиснення | `A/ui/tools/ToolsAdapter.kt:39` (CREATE_BLANK), `:51` (ORGANIZE_PAGES), `:57` (MERGE), `:63` (SPLIT), `:69` (ROTATE), `:75` (DELETE_PAGES), `:81` (IMAGES_TO_PDF), `:87` (WATERMARK), `:93` (PAGE_NUMBERS), `:99` (COMPRESS); `:45` (SCAN_DOCUMENT) |
| Сканування документа камерою | `A/ui/scanner/ScanDocumentActivity.kt:100-102` (`GmsDocumentScanning.getClient`, `getStartScanIntent`); залежність `app/build.gradle.kts:110` |
| Обліковий запис не потрібен | Залежностей входу немає: `app/build.gradle.kts:94-110`; єдиний власний дозвіл `INTERNET` — `app/src/main/AndroidManifest.xml:4`; `grep -rli "account\|login\|sign.in\|FirebaseAuth"` по `A` (*.kt) — 0 файлів |

**Свідомо НЕ включено:** реклама (є, але це не «можливість»; R4); вибір мови (лише Android 13+, деталі задовгі); «файли не залишають пристрій» — правда для документів, але сканер — Google Play services, тому без потреби не стверджуємо.

## Довжина (Python `len`, ліміт ≤ 500)
uk 431, en-US 382, de-DE 433, ru-RU 433, es-ES 406 (текст між тегами, без переносів рядків).

## Текст для вставки (Play Console → production → «Примітки до випуску»)

```
<uk>
Перший публічний випуск Anti PDF. Читайте PDF і редагуйте їх: текст, галочка, хрестик, ручка, хайлайтер і підпис. Можна зберегти до 3 підписів і наступного разу вибрати потрібний одним дотиком. Заповнюйте PDF-форми. Інструменти: створення PDF, злиття, розділення, поворот, видалення й упорядкування сторінок, зображення в PDF, водяний знак, нумерація сторінок, стиснення. Сканування документів камерою. Обліковий запис не потрібен.
</uk>
<en-US>
First public release of Anti PDF. Read PDFs and edit them: text, checkmark, cross, pen, highlighter and signature. Save up to 3 signatures and pick the one you need with a single tap next time. Fill in PDF forms. Tools: create PDF, merge, split, rotate, delete and organize pages, images to PDF, watermark, page numbers, compress. Scan documents with your camera. No account needed.
</en-US>
<de-DE>
Erste öffentliche Version von Anti PDF. PDFs lesen und bearbeiten: Text, Häkchen, Kreuz, Stift, Textmarker und Unterschrift. Bis zu 3 Unterschriften speichern und beim nächsten Mal mit einem Tipp auswählen. PDF-Formulare ausfüllen. Werkzeuge: PDF erstellen, zusammenführen, teilen, Seiten drehen, löschen und ordnen, Bilder in PDF, Wasserzeichen, Seitenzahlen, komprimieren. Dokumente mit der Kamera scannen. Kein Konto erforderlich.
</de-DE>
<ru-RU>
Первый публичный выпуск Anti PDF. Читайте PDF и редактируйте их: текст, галочка, крестик, ручка, выделитель и подпись. Можно сохранить до 3 подписей и в следующий раз выбрать нужную одним касанием. Заполняйте PDF-формы. Инструменты: создание PDF, объединение, разделение, поворот, удаление и упорядочивание страниц, изображения в PDF, водяной знак, нумерация страниц, сжатие. Сканирование документов камерой. Учётная запись не нужна.
</ru-RU>
<es-ES>
Primera versión pública de Anti PDF. Lee y edita PDF: texto, marca ✓, cruz, bolígrafo, resaltador y firma. Guarda hasta 3 firmas y elige la que necesites con un toque la próxima vez. Rellena formularios PDF. Herramientas: crear PDF, combinar, dividir, girar, eliminar y ordenar páginas, imágenes a PDF, marca de agua, números de página, comprimir. Escanea documentos con la cámara. No necesitas una cuenta.
</es-ES>
```
