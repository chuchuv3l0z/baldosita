plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    id("com.google.gms.google-services")
}

android {
    namespace = "com.baldosita.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.baldosita.app"
        minSdk = 24 // Perfecto para la librería de seguridad
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        // buildConfig = true // Descomenta si necesitas acceder a BuildConfig.DEBUG
    }
}

dependencies {
    // --- TUS DEPENDENCIAS ORIGINALES (No las toques) ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // --- TESTING ORIGINAL ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // ===============================================================
    //               NUEVAS DEPENDENCIAS (BALDOSITA APP)
    // ===============================================================

    // 1. NAVEGACIÓN Y DISEÑO (Para cumplir rúbrica de UX)
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.material:material-icons-extended:1.6.3") // Iconos extra
    implementation("io.coil-kt:coil-compose:2.6.0") // Cargar imágenes de URL (Campañas/Tienda)

    // 2. NETWORKING (Consumir tu API Spring Boot)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0") // Para ver logs de red

    // 3. FIREBASE & AUTH (Google Sign-In)
    // Importante: Usamos el BOM para que las versiones no choquen
    implementation(platform("com.google.firebase:firebase-bom:32.8.0"))
    implementation("com.google.firebase:firebase-auth") // Autenticación
    implementation("com.google.android.gms:play-services-auth:21.0.0") // Botón Google Nativo

    // 4. SEGURIDAD (Cumplir rúbrica de Seguridad)
    // EncryptedSharedPreferences para guardar el Token JWT
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}