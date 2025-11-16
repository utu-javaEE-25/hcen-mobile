plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

// Hilt y KSP aplicados desde el classpath del root
apply(plugin = "dagger.hilt.android.plugin")
apply(plugin = "com.google.devtools.ksp")

android {
    namespace = "uy.edu.fing.tse.hcenapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "uy.edu.fing.tse.hcenapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Para Android 13+ (gateo del permiso POST_NOTIFICATIONS)
        manifestPlaceholders["postNotificationsPermission"] = "true"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            // Endpoints OIDC (producción)
            buildConfigField("String", "HCEN_BASE_URL", "\"https://api.hcen.uy/\"")
            buildConfigField("String", "OIDC_ISSUER", "\"https://auth.iduruguay.gub.uy/oidc/v1\"")
            buildConfigField("String", "OIDC_AUTH", "\"https://auth.iduruguay.gub.uy/oidc/v1/authorize\"")
            buildConfigField("String", "OIDC_TOKEN", "\"https://auth.iduruguay.gub.uy/oidc/v1/token\"")
            buildConfigField("String", "OIDC_JWKS", "\"https://auth.iduruguay.gub.uy/oidc/v1/jwks\"")
            buildConfigField("String", "OIDC_CLIENT_ID", "\"hcen-mobile\"")
            buildConfigField("String", "OIDC_REDIRECT_URI", "\"hcenapp://oauth2redirect\"")
            buildConfigField("String", "OIDC_SCOPES", "\"openid email profile personal_info document\"")
        }

        debug {
            // API local / emulador
            buildConfigField("String", "HCEN_BASE_URL", "\"https://10.0.2.2:8443/api/\"")

            // Endpoints OIDC (testing)
            buildConfigField("String", "OIDC_ISSUER", "\"https://auth-testing.iduruguay.gub.uy/oidc/v1\"")
            buildConfigField("String", "OIDC_AUTH", "\"https://auth-testing.iduruguay.gub.uy/oidc/v1/authorize\"")
            buildConfigField("String", "OIDC_TOKEN", "\"https://auth-testing.iduruguay.gub.uy/oidc/v1/token\"")
            buildConfigField("String", "OIDC_JWKS", "\"https://auth-testing.iduruguay.gub.uy/oidc/v1/jwks\"")
            buildConfigField("String", "OIDC_CLIENT_ID", "\"hcen-mobile\"")
            buildConfigField("String", "OIDC_REDIRECT_URI", "\"hcenapp://oauth2redirect\"")
            buildConfigField("String", "OIDC_SCOPES", "\"openid email profile personal_info document\"")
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
        buildConfig = true
    }
}

dependencies {
    // AndroidX / Compose
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Navegador (Custom Tabs) para flujo OIDC /authorize
    implementation("androidx.browser:browser:1.8.0")

    // Red (Retrofit + OkHttp + Moshi)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.1")

    // Almacenamiento cifrado (tokens, prefs seguras)
    implementation("androidx.security:security-crypto-ktx:1.1.0-alpha06")

    // Hilt (versión 2.55) con soporte Compose Navigation
    implementation("com.google.dagger:hilt-android:2.55")
    add("ksp", "com.google.dagger:hilt-compiler:2.55")
    implementation(libs.androidx.hilt.navigation.compose)

    // Firebase Cloud Messaging
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-messaging-ktx")

    // DataStore para preferencias locales (notificaciones)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // WorkManager (tareas en segundo plano)
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Logging HTTP solo para debug
    debugImplementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Asegura JavaPoet moderno en el árbol del módulo
    constraints {
        implementation("com.squareup:javapoet:1.13.0")
    }
}

// Fuerza versión de JavaPoet en todas las configuraciones
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "com.squareup" && requested.name == "javapoet") {
            useVersion("1.13.0")
            because("Evitar NoSuchMethodError en AggregateDeps por JavaPoet antiguo")
        }
    }
}
