# Захищені компоненти (`PROTECTED_COMPONENTS.md`)

> Під час реалізації редизайну Concept F команді Claude Code **ЗАБОРОНЕНО** змінювати або порушувати контракти нижченаведених модулів і компонентів:

1. **Модуль `core-pdf/`:**
   - `PdfBoxMarkupEngine`, `PdfBoxFormEngine`, `PdfBoxPageOperationsEngine`, `PdfIo`, `MarkupLayout`, `DocumentEditability`, `checkEditability`, `PdfPermissionException` (`docs/CONTRACTS.md` §1.5, §1.5.1).
   - Шрифт `core-pdf/src/main/assets/fonts/Roboto-Regular.ttf` та `OFL.txt`.
2. **Ізоляція `androidx.pdf`:**
   - `PdfViewerBridge.kt` (`@ExperimentalPdfApi` ізольовано лише в цьому файлі).
   - Перевірка `if (!Process.isIsolated())` у `VolumPdfApp.kt` (захист від падіння `androidx.pdf.service.PdfDocumentServiceImpl`).
   - Механізм `ViewerCopyCache.kt`, `ViewportRestorePlanner.kt`, `PendingStore.kt`, `EditAccess.kt`.
3. **Модуль `core-ads/` та `buildSrc/`:**
   - `AdmobIdPolicy.java`, перевірки `:app:verifyAdmob*Manifest`, `:core-ads:verifyAdmob*AdUnits`, логіка UMP та 5-хвилинний кулдаун Interstitial, віковий рейтинг `MAX_AD_CONTENT_RATING_PG` (13+).
4. **Конфігурація, безпека та маніфест:**
   - `applicationId = "com.savoj.volumpdf.anti"`, `namespace = "com.savoj.volumpdf"`.
   - `AndroidManifest.xml`: `allowBackup="false"`, SAF-модель (без `MANAGE_EXTERNAL_STORAGE` і без `CAMERA`), набір дозволів (`INTERNET` лише для реклами).
   - Політика приватності (`BuildConfig.PRIVACY_POLICY_URL`), `SignatureLibrary.MAX_SIGNATURES = 3` та правила виключення підписів із бекапу.
5. **Конституція та правила агентів:**
   - `docs/governance/CONSTITUTION.*.md`, `AGENTS.md`, `CLAUDE.md`, `.agents/**` без прямої команди Власника.
