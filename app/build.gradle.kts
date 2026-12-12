import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.proyectosemestral20"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.proyectosemestral20"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Firma del APK de release. Las credenciales se leen de keystore.properties
    // para no escribirlas dentro del build.
    val archivoCredenciales = rootProject.file("keystore.properties")
    val credenciales = Properties().apply {
        if (archivoCredenciales.exists()) {
            load(archivoCredenciales.inputStream())
        }
    }
    val hayFirma = archivoCredenciales.exists()

    signingConfigs {
        create("release") {
            if (hayFirma) {
                storeFile = rootProject.file(credenciales.getProperty("storeFile"))
                storePassword = credenciales.getProperty("storePassword")
                keyAlias = credenciales.getProperty("keyAlias")
                keyPassword = credenciales.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // La firma se aplica solo si existe keystore.properties: asi el
            // build no se rompe en un equipo que no tenga la llave.
            if (hayFirma) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // MVVM: ViewModel y su integracion con Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")

    // Navegacion entre pantallas
    implementation("androidx.navigation:navigation-compose:2.8.4")

    // Consumo de los microservicios propios y de la API externa (PokeAPI)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Carga de imagenes de la API externa
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Pruebas unitarias
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.13")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")

    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}