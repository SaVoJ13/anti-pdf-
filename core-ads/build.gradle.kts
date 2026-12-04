import com.android.build.api.variant.BuildConfigField
import com.savoj.volumpdf.buildlogic.AdmobIdPolicy

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.savoj.volumpdf.core.ads"
    compileSdk = 36
    compileSdkExtension = 19

    defaultConfig {
        minSdk = 28
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    buildFeatures {
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    api("com.google.android.gms:play-services-ads:25.5.0")
    api("com.google.android.ump:user-messaging-platform:4.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
    testImplementation("org.mockito:mockito-core:5.15.2")
}

// ID рекламних блоків у BuildConfig (рішення Власника 2026-12-04, варіант А; логіка: buildSrc AdmobIdPolicy).
// Без -Pproduction=true усі варіанти тестові, admob.properties не читається. З прапорцем бойові лише в release;
// файл читається ліниво, коли збирається саме release (debug з прапорцем не потребує файла).
// Заборону «прапорець + QA-копія» перевіряє :app (бібліотека не знає applicationIdSuffix).
val admobProduction = AdmobIdPolicy.isProductionFlag(findProperty("production"))
val admobFile: File = rootProject.file("admob.properties")

// Перевірка згенерованого BuildConfig: ID блоків відповідають правилу. У лог лише «тестовий»/«бойовий».
abstract class VerifyAdmobAdUnitsTask : DefaultTask() {
    @get:InputDirectory abstract val buildConfigDir: DirectoryProperty
    @get:Input abstract val variantName: Property<String>
    @get:Input abstract val release: Property<Boolean>
    @get:Input abstract val production: Property<Boolean>
    @get:Internal abstract val admobFile: RegularFileProperty

    init {
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun verify() {
        val v = variantName.get()
        val f = buildConfigDir.get().asFile.walkTopDown().firstOrNull { it.isFile && it.name == "BuildConfig.java" }
            ?: throw GradleException("AdMob: у ${v} не знайдено згенерованого BuildConfig.java")
        val text = f.readText()
        fun field(name: String): String =
            Regex("""\b${name}\s*=\s*"([^"]*)"""").find(text)?.groupValues?.get(1).orEmpty()
        val ids = AdmobIdPolicy.select(production.get(), release.get(), false, admobFile.get().asFile)
        AdmobIdPolicy.verify("ID банера (BuildConfig)", v, field("ADMOB_BANNER_AD_UNIT_ID"), ids, ids.banner)
        val label = AdmobIdPolicy.verify("ID міжсторінкового блоку (BuildConfig)", v,
            field("ADMOB_INTERSTITIAL_AD_UNIT_ID"), ids, ids.interstitial)
        val usingTest = Regex("""\bADMOB_USING_TEST_IDS\s*=\s*(true|false)""").find(text)?.groupValues?.get(1)
        if (usingTest != (!ids.production).toString()) {
            throw GradleException("AdMob: ADMOB_USING_TEST_IDS у ${v} не відповідає правилу (${label})")
        }
        println("AdMob: ID блоків ${v} OK (${label})")
    }
}

androidComponents {
    onVariants { variant ->
        val isRelease = variant.buildType == "release"
        val ids = providers.provider { AdmobIdPolicy.select(admobProduction, isRelease, false, admobFile) }
        variant.buildConfigFields?.apply {
            put("ADMOB_BANNER_AD_UNIT_ID", ids.map { BuildConfigField("String", "\"${it.banner}\"", null) })
            put("ADMOB_INTERSTITIAL_AD_UNIT_ID", ids.map { BuildConfigField("String", "\"${it.interstitial}\"", null) })
            put("ADMOB_USING_TEST_IDS", ids.map { BuildConfigField("boolean", (!it.production).toString(), null) })
        }
        val cap = variant.name.replaceFirstChar { it.uppercase() }
        val t = tasks.register<VerifyAdmobAdUnitsTask>("verifyAdmob${cap}AdUnits") {
            dependsOn("generate${cap}BuildConfig")
            buildConfigDir.set(layout.buildDirectory.dir("generated/source/buildConfig/${variant.name}"))
            variantName.set(variant.name)
            release.set(isRelease)
            production.set(admobProduction)
            admobFile.set(rootProject.layout.projectDirectory.file("admob.properties"))
        }
        if (!isRelease) {
            tasks.matching { it.name == "check" }.configureEach { dependsOn(t) }
        }
    }
}
