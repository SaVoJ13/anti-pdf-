plugins {
    id("com.android.application") version "8.13.0" apply false
    id("com.android.library") version "8.13.0" apply false
    id("org.jetbrains.kotlin.android") version "2.2.20" apply false
    id("com.google.android.gms.oss-licenses-plugin") version "0.10.10" apply false
}

// ---------------------------------------------------------------------------------------------
// AdMob ID: тестові чи бойові (рішення Власника 2026-12-04, OWNER_INBOX п. 16, варіант А; DECISIONS.md).
// Логіка й тести: buildSrc/src/main/java/com/savoj/volumpdf/buildlogic/AdmobIdPolicy.java (./gradlew -p buildSrc test).
//  * Без -Pproduction=true КОЖНА збірка (debug, release, QA-копія, AAB закритого тесту) з тестовими ID Google;
//    admob.properties не відкривається взагалі, навіть якщо лежить у корені.
//  * -Pproduction=true: лише release бере бойові ID з admob.properties; немає файла/ключа, хибний формат
//    чи тестові ID у файлі => збірка падає. debug з прапорцем лишається тестовим.
//  * -Pproduction=true + applicationIdSuffix / змінений applicationId (QA-копія) => збірка падає.
// Модулі :app і :core-ads викликають AdmobIdPolicy самі (ліниво: файл читається лише задачами release з прапорцем).
// ---------------------------------------------------------------------------------------------
