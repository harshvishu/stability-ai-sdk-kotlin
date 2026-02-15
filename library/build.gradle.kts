import com.android.build.api.dsl.androidLibrary
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.vanniktech.mavenPublish)
}

group = "ai.stability.sdk"
version = "1.0.0"

kotlin {
    jvm()
    androidLibrary {
        namespace = "ai.stability.sdk"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        withJava()
        withHostTestBuilder {}.configure {}
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }

        compilations.configureEach {
            compilerOptions.configure {
                jvmTarget.set(JvmTarget.JVM_11)
            }
        }
    }
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    linuxX64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }

        androidMain.dependencies {
            implementation(libs.ktor.client.android)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.cio)
        }

        linuxX64Main.dependencies {
            implementation(libs.ktor.client.cio)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

mavenPublishing {
    publishToMavenCentral()

    signAllPublications()

    coordinates(group.toString(), "stability-ai-sdk", version.toString())

    pom {
        name = "Stability.ai SDK"
        description = "Kotlin Multiplatform SDK for Stability.ai REST APIs"
        inceptionYear = "2026"
        url = "https://github.com/yourusername/stability-ai-sdk-android/"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
            }
        }
        developers {
            developer {
                id = "stability-ai"
                name = "Stability AI"
                url = "https://stability.ai"
            }
        }
        scm {
            url = "https://github.com/yourusername/stability-ai-sdk-android"
            connection = "scm:git:git://github.com/yourusername/stability-ai-sdk-android.git"
            developerConnection = "scm:git:ssh://git@github.com/yourusername/stability-ai-sdk-android.git"
        }
    }
}
