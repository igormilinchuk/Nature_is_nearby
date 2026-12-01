import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Версія застосунку: versionCode росте з кожним випуском, versionName бачить користувач.
val appVersionCode = 1
val appVersionName = "1.0.0"

// Дані для підпису release беруться з local.properties (його немає в git) або зі змінних
// середовища. Сам keystore лежить поза репозиторієм — див. розділ «Як зібрати» в README.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingValue(name: String): String? =
    localProperties.getProperty(name) ?: System.getenv(name)

android {
    namespace = "com.example.nature"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        // Google Play не приймає пакети com.example.*; namespace у коді лишився попереднім.
        applicationId = "io.github.igormilinchuk.nature"
        minSdk = 24
        // Вимога Google Play з 31.08.2026 — не нижче API 36 (Android 16); ціль — API 37.
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        val storeFilePath = signingValue("RELEASE_STORE_FILE")
        if (storeFilePath != null) {
            create("release") {
                storeFile = file(storeFilePath)
                storePassword = signingValue("RELEASE_STORE_PASSWORD")
                keyAlias = signingValue("RELEASE_KEY_ALIAS")
                keyPassword = signingValue("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // Мінімізація й обфускація коду та ресурсів через R8 (правила — src/main/keepRules).
            optimization {
                enable = true
            }
            // Без рядків RELEASE_* у local.properties release збереться непідписаним.
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// ./gradlew collectRelease — збирає підписані APK і AAB та кладе їх разом із файлом
// відповідності імен (mapping.txt) у dist/<версія>/. Без mapping.txt стектрейс із release
// не прочитати, тому цю папку треба зберігати для кожного випуску (у git вона не потрапляє).
tasks.register<Copy>("collectRelease") {
    // Локальна копія: лямбда rename не повинна посилатися на об'єкт скрипта (configuration cache).
    val version = appVersionName
    group = "distribution"
    description = "Збирає release APK + AAB і копіює їх разом з mapping.txt у dist/$appVersionName"
    dependsOn("assembleRelease", "bundleRelease")
    from(layout.buildDirectory.dir("outputs/apk/release")) { include("*.apk") }
    from(layout.buildDirectory.dir("outputs/bundle/release")) { include("*.aab") }
    from(layout.buildDirectory.file("outputs/mapping/release/mapping.txt"))
    rename { name -> "priroda-poruch-$version-$name" }
    into(rootProject.layout.projectDirectory.dir("dist/$appVersionName"))
}
