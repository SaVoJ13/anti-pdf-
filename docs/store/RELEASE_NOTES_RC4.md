# Примітки до випуску RC4 (версія 1.0.3, код 4, Google Play «Що нового»)

> Склав Керівник проєкту (Агент 0), 2026-12-03, гілка `release/rc4` від `main` `84e20e3`. У Play Console агент нічого не вносив: вставляє Власник (або координатор за його дозволом) у закритий трек «Alpha». **Оновлення 2026-12-03 (Агент 0, гілка `docs/rc4-submitted`):** вставлено в Play 2026-12-03 у виправленій координатором редакції (розд. «Текст для вставки»).
> Мови: 5 (uk, en-US, de-DE, ru-RU, es-ES) — за дорученням Власника 2026-12-03 (для RC3 була лише `<uk>`; з 2026-12-02 опис у Play має 5 мов, `CURRENT_STATE.md`).

## Що справді в цьому випуску (звірено з `git log fb99f35..84e20e3` і кодом)
| Пункт у примітках | Підтвердження |
|---|---|
| Нова панель редагування, режими «Заповнення» (текст, галочка, хрестик, підпис) і «Малювання» (ручка, хайлайтер, гумка) | PR #78 `88bf8de`; `EditToolbarLogic.kt` (`FILL_TOOLS`, `DRAW_TOOLS`); `activity_reader.xml` `placeToolBar`; рядки `edit_mode_to_fill`/`edit_mode_to_draw` |
| Окрема кнопка «Підпис» | `activity_reader.xml` `btnBarSignature`; `DECISIONS.md` 2026-12-03 |
| Повторне натискання — налаштування інструмента (колір, товщина чи розмір) | `EditToolbarLogic.onToolTap`; рядок `edit_toolbar_card_hint` |
| Гумка цілком стирає ще не збережену лінію | `InkEraser`, `PlaceEditor.eraseInk`; `MarkupOverlayView` (лише штрихи ручки/маркера/хайлайтера) |
| До 3 підписів, одним дотиком | PR #72 `4ff45fc`; `SignatureLibrary.MAX_SIGNATURES = 3`; `SignatureBottomSheetDialogFragment` |
| Меню «Вставити» з короткими назвами | PR #78 (`action_add` = «Вставити») і PR #82 `69fed56` (`insert_menu_*`) |
| Нічна тема зберігає відтінки кольорів | PR #64 `9641b59`; `NIGHT_THEME_DEVICE_CHECKLIST.md` (телефон «ок» 2026-12-02) |

**Свідомо НЕ включено:**
- Поворот зображень у «Зображення у PDF» (PR #60 `7fe1672`): змінено лише внутрішню функцію кута (`ImageRotationHelper.nextClockwise`, 0 → 90 → 180 → 270 → 0); для користувача кнопка повороту працює так само, як у 1.0.2 (`ROTATE_DEVICE_CHECKLIST.md`: «для звичайних кутів результат той самий»). Новою можливістю це не є.
- Дрібне: підпис «Друкувати» в шторці (uk, ru; PR #37), прибрані невикористані рядки (PR #39), тести (PR #41, #54, #76, #84) — непомітно для користувача або надто дрібне.
- Реклама, дозволи, Data safety — без змін.

## Довжина (вимога Play ≤ 500 символів; Python `len`)
Вставлена редакція (2026-12-03): uk 462, en-US 448, de-DE 487, ru-RU 479, es-ES 464. (Перша чернетка `124a8e6`: uk 417, en-US 407, de-DE 457, ru-RU 436, es-ES 432 — замінена, див. нижче.)

## Текст для вставки — **ВСТАВЛЕНО В PLAY 2026-12-03** (закритий трек «Alpha», Власник)

> Точний текст, який Власник вставив у Play Console 2026-12-03 разом з AAB 4 (1.0.3). Це **виправлена координатором редакція** чернетки `124a8e6` за 2 зауваженнями QA (`docs/project_log.md`, запис QA `release/rc4` 2026-12-03):
> 1. «Натисніть інструмент ще раз, щоб змінити колір і товщину» → «…щоб відкрити його налаштування: колір, товщину чи розмір» (картка налаштувань показує не лише колір і товщину).
> 2. «Гумка стирає лінію цілком» → «Гумка цілком стирає ще не збережену лінію» (гумка діє лише на незбережені штрихи).
> Так само виправлено en/de/ru/es. Агент у Play Console нічого не вносив.

```
<uk>
Що нового в 1.0.3: нова панель редагування з двома режимами — «Заповнення» (текст, галочка, хрестик, підпис) і «Малювання» (ручка, хайлайтер, гумка). Підпис тепер має окрему кнопку. Натисніть інструмент ще раз, щоб відкрити його налаштування: колір, товщину чи розмір. Гумка цілком стирає ще не збережену лінію. Можна зберегти до 3 підписів і ставити їх одним дотиком. Меню «Вставити» з короткими назвами пунктів. Нічна тема зберігає відтінки кольорів документа.
</uk>
<en-US>
What's new in 1.0.3: a new editing toolbar with two modes — Fill in (text, checkmark, cross, signature) and Draw (pen, highlighter, eraser). Signature now has its own button. Tap a tool again to open its settings: colour, thickness or size. The eraser removes a whole stroke that has not been saved yet. Save up to 3 signatures and place them with one tap. The Insert menu has shorter item names. Night theme keeps the colour hues of your document.
</en-US>
<de-DE>
Neu in 1.0.3: eine neue Bearbeitungsleiste mit zwei Modi – Ausfüllen (Text, Häkchen, Kreuz, Unterschrift) und Zeichnen (Stift, Textmarker, Radierer). Die Unterschrift hat jetzt eine eigene Schaltfläche. Erneut auf ein Werkzeug tippen öffnet seine Einstellungen: Farbe, Stärke oder Größe. Der Radierer löscht eine ungespeicherte Linie ganz. Bis zu 3 Unterschriften speichern und mit einem Tipp einfügen. Kürzere Namen im Menü „Einfügen“. Das Nachtdesign behält die Farbtöne des Dokuments.
</de-DE>
<ru-RU>
Что нового в 1.0.3: новая панель редактирования с двумя режимами — «Заполнение» (текст, галочка, крестик, подпись) и «Рисование» (ручка, выделитель, ластик). У подписи теперь отдельная кнопка. Нажмите инструмент ещё раз, чтобы открыть его настройки: цвет, толщину или размер. Ластик целиком стирает ещё не сохранённую линию. Можно сохранить до 3 подписей и ставить их одним касанием. Меню «Вставить» с короткими названиями пунктов. Ночная тема сохраняет оттенки цветов документа.
</ru-RU>
<es-ES>
Novedades de la 1.0.3: nueva barra de edición con dos modos: Rellenar (texto, marca ✓, cruz, firma) y Dibujar (bolígrafo, resaltador, borrador). La firma tiene ahora su propio botón. Toca de nuevo una herramienta para abrir sus ajustes: color, grosor o tamaño. El borrador elimina entero un trazo aún no guardado. Guarda hasta 3 firmas y colócalas con un toque. El menú Insertar tiene nombres más cortos. El tema nocturno conserva los tonos de color del documento.
</es-ES>
```
