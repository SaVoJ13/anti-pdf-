# Аудит захищених компонентів (R-0)

**Під час R-0 жоден захищений компонент і жоден файл робочого коду не змінювався.** Створено лише документи в `docs/implementation/` і запис у журналі.

Перелік: `design/approved/PROTECTED_COMPONENTS.md` + конституція. Наявність у репозиторії підтверджено.

| Компонент | Чи зачепить редизайн | Правило |
|---|---|---|
| `core-pdf/` | ні | будь-яка потреба тут = зупинка й питання Власнику |
| `core-ads/`, `buildSrc/` (`AdmobIdPolicy`) | ні | не змінювати |
| `PdfViewerBridge.kt`, `ViewerCopyCache`, `ViewportRestorePlanner`, `PendingStore`, `EditAccess` | ні | R-5 змінює лише вигляд і розміщення |
| `!Process.isIsolated()` у `VolumPdfApp.kt` | так, поряд: перемикач теми має застосовуватись тільки в основному процесі | не читати налаштування в ізольованому процесі (інакше падає відкриття PDF) |
| `AndroidManifest.xml` (дозволи, `allowBackup=false`) | ні | дозвіл лишається один: `INTERNET` |
| `applicationId`, підпис, `versionCode` | ні (версія — лише на релізі, з Власником) | — |
| Виклики UMP/реклами з `app/` | **так:** специфікація вимагає `requestConsentAndInit` у `ToolsActivity` | OD-8, бо торкається логіки реклами |
| `SignatureLibrary.MAX_SIGNATURES = 3`, правила бекапу | ні | — |
| `docs/CONTRACTS.md`, `MASTER_SPEC.md` | ні | — |
| `CONSTITUTION.*`, `AGENTS.md`, `CLAUDE.md`, `.agents/**` | ні | — |
