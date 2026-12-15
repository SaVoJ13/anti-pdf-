# CLAUDE_CODE_HANDOFF.md — Самодостатня інструкція для команди Claude Code

> **Версія дизайну:** `2.0.0-concept-f` (**Concept F — Anti PDF Signature**)  
> **Гілка:** `design/approved-v2`  
> **Статус:** `GATE 6 — OWNER APPROVED` · `DESIGN — FROZEN` · `DESIGN HANDOFF — VERIFIED` · `IMPLEMENTATION — NOT AUTHORIZED`

---

## 1. Контекст для Claude Code (без потреби в історії розмов чи Google Stitch)
Ви отримали повний, заморожений пакет редизайну Android-застосунку **Anti PDF** (`com.savoj.volumpdf.anti`, Kotlin, Material 3, minSdk 28, targetSdk 36, JDK 21).
Усі макети, дизайн-токени, HTML-експорти та технічні специфікації вже збережені локально в `design/approved/`.

**Увага:** Починайте програмну реалізацію **тільки після отримання явного дозволу Власника** на Етап `R-1`.

## 2. Порядок вивчення документів перед стартом
1. Прочитайте правила проєкту: `AGENTS.md`, `docs/governance/CONSTITUTION.uk.md`, `docs/governance/PROJECT_PROFILE.md`, `docs/CONTRACTS.md`.
2. Прочитайте [`PROTECTED_COMPONENTS.md`](./PROTECTED_COMPONENTS.md) — **не чіпайте** `core-pdf/`, `AdmobIdPolicy`, `PdfViewerBridge.kt`, дозволи `AndroidManifest.xml`.
3. Вивчіть [`DESIGN.md`](./DESIGN.md) та [`DESIGN_TOKENS.json`](./DESIGN_TOKENS.json).
4. Звірте кожен екран із [`SCREEN_SPECIFICATION.md`](./SCREEN_SPECIFICATION.md), [`COMPONENT_SPECIFICATION.md`](./COMPONENT_SPECIFICATION.md) та візуальними макетами в [`mockups/`](./mockups/overview.png) (та HTML-структурами в [`stitch_exports/`](./stitch_exports/)).
5. Виконуйте роботу суворо за [`IMPLEMENTATION_PLAN.md`](./IMPLEMENTATION_PLAN.md) (`R-1` → `R-5`), окремими PR з незалежним QA та обов'язковою перевіркою критеріїв із [`ACCEPTANCE_CRITERIA.md`](./ACCEPTANCE_CRITERIA.md).

## 3. Критичні правила (не забути!)
- **D6 Edit Mode (`06_reader_edit_d6_dark.png`):** обов'язково збережіть **`Undo` та `Redo`** у нижній панелі D6 (на статичному рендері Stitch вони не відобразились, але є обов'язковими у специфікації), одиниці в `pt` (`14pt`), а саму сторінку PDF у темній темі залишайте **білою** (WYSIWYG).
- **Empty State & Settings:** не переносьте в код випадкові артефакти макета — приберіть `⚙` із шапки Empty State та не додавайте `"Up to date"` біля версії `1.0.5`.
- **Реклама R4:** банер лише в `Останні`, `Інструменти` та `ToolsActivity` з `16 dp` буфером; нуль реклами у читанні/редагуванні/налаштуваннях.
- **Перевірки:** запускайте Gradle виключно на **JDK 21** (`C:\Users\cocro\.jdks\jbr-21.0.11`, `--max-workers=2`) та перевіряйте 5 мов + 200% шрифт.
