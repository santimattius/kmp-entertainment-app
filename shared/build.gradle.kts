import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
    id("com.codingfeline.buildkonfig")
}

group = "com.santimattius.kmp.entertainment"
version = "1.0-SNAPSHOT"

kotlin {
    applyDefaultHierarchyTemplate()

    jvmToolchain(17)

    android {
        namespace = "com.santimattius.kmp.entertainment.shared"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources { enable = true }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach {
        it.binaries.framework {
            baseName = "shared"
            isStatic = true
            linkerOpts.add("-lsqlite3")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.animation)
            implementation(libs.jetbrains.compose.components.resources)
            implementation(libs.jetbrains.compose.ui.tooling.preview)

            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.material.icons.extended)

            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.coroutines.core)

            implementation(libs.coil.compose)
            implementation(libs.coil.network)

            implementation(libs.androidx.lifecycle.runtime)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.viewmodel.nav3)

            implementation(libs.androidx.navigation.compose)

            api(libs.koin.core)
            api(libs.koin.compose)
            api(libs.koin.composeViewModel)
            api(libs.koin.compose.navigation3)

            implementation(libs.androidx.room3.runtime)
            implementation(libs.sqlite.bundled)

            implementation(libs.androidx.nav3.ui)
            implementation(libs.androidx.material3.adaptive)

            implementation(libs.kermit)
            implementation(libs.structured.coroutines.annotations)

            implementation(libs.ktor.persistent.cache)
        }
        androidMain.dependencies {
            api(libs.androidx.activity.compose)
            api(libs.androidx.appcompat)
            api(libs.androidx.core.ktx)
            api(libs.androidx.ui.tooling)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.koin.android)
            implementation(libs.androidx.core.animation)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

buildkonfig {
    packageName = "com.santimattius.kmp.entertainment"
    objectName = "BuildConfig"
    defaultConfigs {
        buildConfigField(STRING, "apiKey", localProperty("api_key").get())
    }
}

/** Reads [key] from the root `local.properties`; tracked as a configuration cache input. */
fun Project.localProperty(key: String, fileName: String = "local.properties"): Provider<String> =
    providers.fileContents(rootProject.layout.projectDirectory.file(fileName)).asText.map { text ->
        Properties().apply { load(text.reader()) }.getProperty(key)
            ?: error("'$key' not found in '$fileName'")
    }

dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
    add("kspIosArm64", libs.androidx.room3.compiler)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

compose.resources {
    publicResClass = true
    generateResClass = always
}
