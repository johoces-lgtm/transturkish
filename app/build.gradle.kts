plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val backendRelease = providers.gradleProperty("ttBackendUrl")
    .orElse("http://127.0.0.1:8080/")
    .get()

android {
    namespace = "com.example.transturkish"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.guia9"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = System.getenv("TT_STORE_FILE")?.let { file(it) }
            storePassword = System.getenv("TT_STORE_PASSWORD")
            keyAlias = "transturkish"
            keyPassword = System.getenv("TT_KEY_PASSWORD")
        }
    }

    buildTypes {

        debug {
            buildConfigField("String", "BACKEND_URL", "\"http://10.0.2.2:8080/\"")
            enableUnitTestCoverage = true
        }

        release {
            applicationIdSuffix = if (backendRelease.startsWith("https://")) ".cloud" else ".release"

            if (System.getenv("TT_STORE_FILE") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            buildConfigField("String", "BACKEND_URL", "\"$backendRelease\"")
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.size.class1)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Agregadas de la imagen:
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0-rc02")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")
    implementation(libs.androidx.navigationevent)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.0")
    // Guía 14: Comunicación con API REST
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    testImplementation(libs.junit)
    // Guía 15: pruebas unitarias con Kotest
    testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
    testImplementation("io.kotest:kotest-assertions-core:5.8.0")
    // Guía 15: Simulación de dependencias
    testImplementation("io.mockk:mockk:1.14.6")

// Guía 15: Pruebas de corrutinas
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")

// JUnit 5
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")

// Compatibilidad con las pruebas JUnit 4 existentes
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.12.2")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}