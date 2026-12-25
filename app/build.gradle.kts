/*
* Copyright (C) 2022 The Android Open Source Project
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*      http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlinter)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "dev.russellcullen.moxcounter"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "dev.russellcullen.moxcounter"
        minSdk = 24
        targetSdk = 36
        // The deploy workflow passes in the real number.
        versionCode = providers.gradleProperty("versionCode").map(String::toInt).getOrElse(1)
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        // Not a secret. A fixed key lets each pull request's build install over the last one.
        create("preview") {
            storeFile = file("preview.keystore")
            storePassword = "android"
            keyAlias = "preview"
            keyPassword = "android"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        // The release build with its own ID and name, so it installs next to the store version.
        create("preview") {
            initWith(getByName("release"))
            applicationIdSuffix = ".preview"
            signingConfig = signingConfigs.getByName("preview")
        }
    }

    kotlin {
        jvmToolchain(21)
    }

    lint {
        // Lint has to run on at least the JVM version the project targets.
        toolchain.languageVersion = JavaLanguageVersion.of(21)
    }

    buildFeatures {
        compose = true
        aidl = false
        buildConfig = false
        shaders = false
    }

    composeCompiler {
        includeSourceInformation = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlinter {
    ktlintVersion = "2.0.0"
}

dependencies {
    implementation(project(":shared"))

    // Core Android dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Not used directly, but they keep these libraries on newer versions. Without concurrent-futures,
    // the Android test libraries get an older version than they need.
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.concurrent.futures)

    // Tooling
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Instrumented tests
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Instrumented test runners
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
