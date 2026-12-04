// Логіка вибору AdMob ID (тестові чи бойові) для всіх модулів: AdmobIdPolicy.
// Лише плагін java (вбудований у Gradle) і JUnit 4.13.2 для тестів, нових залежностей немає.
// Тести: ./gradlew -p buildSrc test (див. docs/release/ADMOB_PRODUCTION_PLAN.md).
plugins {
    java
}

repositories {
    mavenCentral()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
