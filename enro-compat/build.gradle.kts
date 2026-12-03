plugins {
    id("com.google.devtools.ksp")
    id("configure-library")
    id("configure-publishing")
    id("configure-compose-ui")
    kotlin("plugin.serialization")
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            // BottomSheetDestination exposes material's ModalBottomSheetState.
            implementation(libs.composeMultiplatform.material)
        }
        desktopMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.coroutines.swing)
        }
        commonMain.dependencies {
            api(project(":enro-runtime"))
            api(project(":enro-ui"))
            implementation(libs.compose.viewmodel)
            implementation(libs.compose.lifecycle)
            implementation(libs.androidx.savedState)
            implementation(libs.androidx.savedState.compose)
            implementation(libs.kotlinx.serialization)
            implementation(libs.kotlin.reflect)
            implementation(libs.thauvin.urlencoder)
        }
        commonTest.dependencies {
            implementation(project(":enro-test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.core)
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.fragment)
            implementation(libs.androidx.fragment.compose)
            implementation(libs.androidx.activity)
            implementation(libs.androidx.recyclerview)
            implementation(libs.androidx.lifecycle.process)
            implementation(libs.kotlin.reflect)
        }

        wasmJsMain.dependencies {
            implementation(libs.kotlin.js)
        }
    }
}