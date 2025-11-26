plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

// Hilt y KSP aplicados desde el classpath del ROOT (mismo classloader)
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
        manifestPlaceholders["postNotificationsPermission"] = "true"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            buildConfigField("String", "HCEN_BASE_URL", "\"https://10.0.2.2:8443/api/\"")
            buildConfigField("String", "OIDC_AUTH", "\"https://auth.gub.uy/authorize\"")
            buildConfigField("String", "OIDC_TOKEN", "\"https://auth.gub.uy/token\"")
            buildConfigField("String", "OIDC_CLIENT_ID", "\"hcen-mobile\"")
            buildConfigField("String", "OIDC_REDIRECT_URI", "\"hcen://callback\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions { jvmTarget = "11" }
    buildFeatures { compose = true; buildConfig = true }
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

    // Hilt (lib alineada con el plugin 2.55) — usar add("ksp", ...) en vez de ksp("...")
    implementation("com.google.dagger:hilt-android:2.55")
    add("ksp", "com.google.dagger:hilt-compiler:2.55")
    implementation(libs.androidx.hilt.navigation.compose)

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Firebase Cloud Messaging
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-messaging-ktx")
    
    // Networking
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // Asegura JavaPoet moderno en el árbol del módulo
    constraints {
        implementation("com.squareup:javapoet:1.13.0")
    }
}

// Fuerza versión en TODAS las configuraciones del módulo
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "com.squareup" && requested.name == "javapoet") {
            useVersion("1.13.0")
            because("Evitar NoSuchMethodError en AggregateDeps por JavaPoet antiguo")
        }
    }
}
