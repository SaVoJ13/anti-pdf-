import com.savoj.volumpdf.buildlogic.AdmobIdPolicy
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.android.gms.oss-licenses-plugin")
}

// Підписування релізу: локальний keystore.properties (поза git, див. docs/store/RELEASE_SIGNING.md).
// Якщо файла або будь-якого з ключів немає, release лишається непідписаним, а збірка НЕ падає.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.isFile) f.inputStream().use { load(it) }
}
val hasReleaseSigning = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
    .all { !keystoreProps.getProperty(it).isNullOrBlank() } &&
    rootProject.file(keystoreProps.getProperty("storeFile", "")).isFile

// URL політики приватності (GitHub Pages з docs/privacy/). Перевизначення: -PprivacyPolicyUrl=...
val privacyPolicyUrl: String = (project.findProperty("privacyPolicyUrl") as String?)
    ?: "https://savoj13.github.io/anti-pdf-/privacy/"

android {
    namespace = "com.savoj.volumpdf"
    compileSdk = 36
    compileSdkExtension = 19

    defaultConfig {
        applicationId = "com.savoj.volumpdf.anti"
        minSdk = 28
        targetSdk = 36
        versionCode = 7
        versionName = "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "PRIVACY_POLICY_URL", "\"$privacyPolicyUrl\"")
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    // AdMob Application ID у маніфест ставить androidComponents.onVariants нижче (правило AdmobIdPolicy, варіант А).
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    // Переклади: відсутній чи зайвий ключ у будь-якій мові ламає збірку (і debug lint, і реліз).
    lint {
        error += setOf("MissingTranslation", "ExtraTranslation")
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(project(":core-pdf"))
    implementation(project(":core-ads"))

    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.fragment:fragment-ktx:1.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.1")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    // Document Scanner API (ТОП-1)
    implementation("com.google.android.gms:play-services-mlkit-document-scanner:16.0.0-beta1")

    // Перевірка оновлень Google Play при запуску (виняток за рішенням Власника).
    implementation("com.google.android.play:app-update:2.1.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
    testImplementation("org.mockito:mockito-core:5.15.2")
}


// AdMob Application ID (рішення Власника 2026-12-04, OWNER_INBOX п. 16, варіант А; логіка й тести: buildSrc AdmobIdPolicy).
//  * Без -Pproduction=true усі варіанти тестові; admob.properties не відкривається.
//  * -Pproduction=true: бойовий лише release (файл читається ліниво, коли збирається саме release).
//  * -Pproduction=true + applicationIdSuffix / змінений applicationId (QA-копія): збірка падає одразу.
// verifyAdmob<Variant>Manifest перевіряє склеєний маніфест і (через :core-ads) ID блоків у BuildConfig;
// у лог іде лише «тестовий»/«бойовий», без кодів. Запускається після assemble/bundle кожного варіанта і в check.
val admobProduction = AdmobIdPolicy.isProductionFlag(findProperty("production"))
val admobFile: File = rootProject.file("admob.properties")

abstract class VerifyAdmobManifestTask : DefaultTask() {
    @get:InputFile abstract val manifest: RegularFileProperty
    @get:Input abstract val variantName: Property<String>
    @get:Input abstract val release: Property<Boolean>
    @get:Input abstract val production: Property<Boolean>
    @get:Input abstract val applicationId: Property<String>
    @get:Internal abstract val admobFile: RegularFileProperty

    init {
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun verify() {
        val v = variantName.get()
        val text = manifest.get().asFile.readText()
        val actual = Regex("""com\.google\.android\.gms\.ads\.APPLICATION_ID"\s+android:value="([^"]*)"""")
            .find(text)?.groupValues?.get(1).orEmpty()
        val qaCopy = AdmobIdPolicy.isQaCopy(null, applicationId.get())
        val ids = AdmobIdPolicy.select(production.get(), release.get(), qaCopy, admobFile.get().asFile)
        val label = AdmobIdPolicy.verify("Application ID у склеєному маніфесті", v, actual, ids, ids.appId)
        println("AdMob: маніфест $v OK ($label Application ID)")
    }
}

androidComponents {
    // Прапорець + будь-який applicationIdSuffix або змінений applicationId = QA-копія з бойовою рекламою: заборонено.
    finalizeDsl { ext ->
        if (admobProduction) {
            val suffixes = listOfNotNull(ext.defaultConfig.applicationIdSuffix) +
                ext.buildTypes.mapNotNull { it.applicationIdSuffix } +
                ext.productFlavors.mapNotNull { it.applicationIdSuffix }
            val otherIds = listOfNotNull(ext.defaultConfig.applicationId) + ext.productFlavors.mapNotNull { it.applicationId }
            AdmobIdPolicy.requireNotQaCopy(
                true,
                suffixes.any { it.isNotBlank() } || otherIds.any { it != AdmobIdPolicy.BASE_APPLICATION_ID }
            )
        }
    }
    onVariants { variant ->
        val isRelease = variant.buildType == "release"
        val cap = variant.name.replaceFirstChar { it.uppercase() }
        variant.manifestPlaceholders.put("admobAppId", variant.applicationId.map { appId ->
            AdmobIdPolicy.select(admobProduction, isRelease, AdmobIdPolicy.isQaCopy(null, appId), admobFile).appId
        })
        val t = tasks.register<VerifyAdmobManifestTask>("verifyAdmob${cap}Manifest") {
            dependsOn(":core-ads:verifyAdmob${cap}AdUnits")
            manifest.set(variant.artifacts.get(com.android.build.api.artifact.SingleArtifact.MERGED_MANIFEST))
            variantName.set(variant.name)
            release.set(isRelease)
            production.set(admobProduction)
            applicationId.set(variant.applicationId)
            admobFile.set(rootProject.layout.projectDirectory.file("admob.properties"))
        }
        tasks.matching { it.name == "assemble$cap" || it.name == "bundle$cap" }.configureEach { finalizedBy(t) }
        if (!isRelease) {
            tasks.matching { it.name == "check" }.configureEach { dependsOn(t) }
        }
    }
}
