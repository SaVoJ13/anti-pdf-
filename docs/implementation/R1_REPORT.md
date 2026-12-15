# R-1 — токени, теми, D6 (звіт виконавця)

Гілка `feature/sig-v2-r1-tokens` (від `feature/anti-pdf-signature-v2`). Розмітку, логіку, модулі core-pdf/core-ads, дозволи, залежності **не змінено**.

## Що змінено (лише кольори/теми)
- `values/colors.xml`: палітра Light/Dark з `DESIGN_TOKENS.json` (primary #006194 / #38BDF8, background #F7F9FB / #0F172A, surface, outline тощо); додано `surfaceContainerLow/High`; `pdf_badge_color` = #006194. Tertiary-ролі лишені як були (їх немає в дизайні).
- `values/themes.xml`, `values-night/themes.xml`: підключено `colorSurfaceContainerLow/High`.
- `values-night/colors.xml`: `favorite_gold` #FBBF24 у темній темі.
- D6: `place_card_accent` #38BDF8 (OD-15), графіт #1E1F22 / #2B2D31 без змін; halo в `activity_reader.xml` узгоджено.
- Індиго #3949AB замінено на #006194 у `ic_check_circle`, `ic_empty_recents`, 4 константах рамки в `MarkupOverlayView` (лише колір).
- Тест `AppearanceContrastTest` оновлено під нові токени (очікувані значення змінено свідомо; додано пари контрасту для surfaceContainer; перевірок не послаблено).
- Не чіпано: іконка застосунку (#3949AB у launcher background), палітра ручок маркування `PlaceBarLogic` (вибір користувача), Material You (перемикач — R-2).
- Шрифт: системний Roboto (OD-7), змін не потрібно.

## Перевірки
| Перевірка | Результат |
|---|---|
| `:app:testDebugUnitTest` | PASS: 525 / 0 збоїв / 0 пропущено |
| `:app:assembleDebug` | PASS |
| `:app:lintDebug` | PASS (збірка успішна) |
| R8 release, core-* тести | NOT TESTED (модулі не змінювались) |
| Знімки світла/темна/200 %/uk/de | **NOT TESTED**: на емуляторі `INSTALL_FAILED_INSUFFICIENT_STORAGE` (диск ~89 %); на S24 Ultra стоїть Play-версія 1.0.5 з іншим підписом, debug поверх неї поставити не можна без втрати даних |
| Контраст | Тест AA проходить для основних пар. Відомо з R-0: білий на #0284C7 = 4.10 (не використано), favoriteGold на білому 2.15 (R-23, не виправлено) |

## Рішення, потрібне від Власника
Для візуальної перевірки потрібен пристрій: очистити місце на емуляторі (я не чіпаю його дані) або дозволити окремий тестовий пристрій. Без знімків R-1 не може бути **VERIFIED**; незалежний QA також ще не проведено.
