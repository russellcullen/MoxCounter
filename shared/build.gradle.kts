import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.android.lint)
    alias(libs.plugins.kotlinter)
}

kotlin {
    jvm()

    android {
        namespace = "dev.russellcullen.moxcounter.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 24
        // Needed to package Compose resources into the Android artifact.
        androidResources.enable = true
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "shared"
            isStatic = true
        }
    }

    sourceSets {
        named("commonTest") {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.compose.ui.test)
            }
        }
        named("jvmTest") {
            dependencies {
                // The common UI tests need a desktop runtime to run on the JVM.
                implementation(compose.desktop.currentOs)
            }
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            api(libs.compose.components.resources)
        }
    }
}

kotlinter {
    ktlintVersion = "2.0.0"
}

// Skip the code generated for Compose resources.
tasks.withType<ConfigurableKtLintTask>().configureEach {
    val buildDir = layout.buildDirectory.get().asFile
    exclude { it.file.startsWith(buildDir) }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "dev.russellcullen.moxcounter.shared.generated.resources"
}
