# Assets Inventory & Iconography Rules (`design/approved/assets/`)

> Усі графічні ресурси та шрифти в Android-проєкті мають відповідати `docs/THIRD_PARTY.md` та правилам ліцензування (`Apache-2.0`, `SIL OFL-1.1`, `MIT`, `BSD`).

## 1. Наявні ресурси в репозиторії (використовувати повторно)
- **Шрифт PDF-тексту:** `core-pdf/src/main/assets/fonts/Roboto-Regular.ttf` + `OFL.txt` (`SIL OFL 1.1`).
- **Іконки редактора D6 (`app/src/main/res/drawable/`):**
  - `ic_ink_highlighter.xml` (Material Symbols Outlined, `Apache-2.0`)
  - `ic_ink_eraser.xml` (Material Symbols Outlined, `Apache-2.0`)
  - `ic_brush.xml` (Material Symbols Outlined, `Apache-2.0`)
  - `ic_checklist.xml` (Material Symbols Outlined, `Apache-2.0`)

## 2. Нові іконки для реалізації Concept F
- Усі нові іконки (для вкладок `Останні / Інструменти / Налаштування`, плиток швидкого старту, карток інструментів та `Empty State`) брати **виключно** з офіційного набору **Google Material Symbols Outlined / Rounded** (`Apache-2.0`, `24dp`, `weight 400`) або стандартних `androidx.compose.material.icons` / Material XML vector drawables.
- Будь-яку нову зовнішню іконку або шрифт фіксувати в `docs/THIRD_PARTY.md` з посиланням на першоджерело.
- Заборонено використовувати пропрієтарні іконки сторонніх виробників (Samsung тощо).
