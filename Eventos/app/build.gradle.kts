plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.gms.google-services")
    id("kotlin-parcelize")
    id("kotlin-kapt")
}

android {
    namespace = "com.example.eventoscomunitarios"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.eventoscomunitarios"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Configurar URL de la API
        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:3000/\"")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {

// --- AndroidX Core ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.material) // Para Android Views (XML)
    implementation(libs.androidx.constraintlayout)

    // --- DEPENDENCIAS DE JETPACK COMPOSE (Corregido) ---
    // 1. BOM actualizado con la versión que te di.
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))

    // 2. Dependencias de Compose (sin duplicados y escritas correctamente)
    // Esta es la que soluciona tu error original "Unresolved reference 'material3'"
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")

    // Dependencias para las Previews de Compose
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation(libs.androidx.ui.tooling) // Esta ya la tenías bien (libs.androidx.ui.tooling)

    // --- Firebase ---
    implementation(platform("com.google.firebase:firebase-bom:34.5.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.android.gms:play-services-auth:21.3.0")

    // --- Facebook Login ---
    implementation("com.facebook.android:facebook-login:17.0.2")

    // --- Retrofit + OkHttp ---
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // --- Coroutines + ViewModel + LiveData ---
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")

    // --- Navigation ---
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.5")

    // --- Glide (carga de imágenes) ---
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // --- ViewPager2 y TabLayout ---
    implementation("androidx.viewpager2:viewpager2:1.1.0")

    // --- SwipeRefreshLayout ---
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // --- Testing ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
