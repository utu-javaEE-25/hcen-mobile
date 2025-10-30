buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        // Plugins en el MISMO scope/classloader
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.55")
        classpath("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.0.21-1.0.27")
        // JavaPoet moderno dentro del classpath del plugin (fix AggregateDeps canonicalName)
        classpath("com.squareup:javapoet:1.13.0")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("com.google.gms.google-services") version "4.4.2" apply false
}

// Salvaguarda global opcional
subprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "com.squareup" && requested.name == "javapoet") {
                useVersion("1.13.0")
                because("Hilt AggregateDeps requiere métodos presentes desde JavaPoet 1.13+")
            }
        }
    }
}
