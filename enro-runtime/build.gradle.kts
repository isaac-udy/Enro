plugins {
    id("com.google.devtools.ksp")
    id("configure-library-with-js")
    id("configure-publishing")
    id("configure-compose-runtime")
    kotlin("plugin.serialization")
}

kotlin {
    // composeUiTest holds the tests that render through enro-ui. The Compose plugin only provides
    // the skiko runtime to a wasm test bundle whose main compilation depends on Compose UI, which
    // enro-runtime's does not, so these tests are not compiled for web targets.
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("composeUi") {
                withCompilations {
                    it.platformType != org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.wasm &&
                        it.platformType != org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.js
                }
            }
        }
    }

    // Enable the Android host (unit) test component so commonTest also runs on the
    // Android JVM target.
    android {
        withHostTest {
            // Return default values for unmocked Android framework methods
            // rather than throwing "Method ... not mocked" — defensive against
            // any test path that brushes a stub from android.jar (e.g.
            // savedstate's Bundle). Tests that genuinely exercise framework
            // classes should extend dev.enro.test.platform.RobolectricHostTest
            // to run under Robolectric on this target instead of the stubs.
            isReturnDefaultValues = true
            isIncludeAndroidResources = true
        }
    }
}

// These tests use Compose-UI-test or platform SavedState APIs that require a real
// Android runtime (Robolectric or instrumentation) to function. They already run on
// :enro-runtime:desktopTest (and iosSimulatorArm64Test) — keep coverage there and skip
// the JVM-only Android host-test pass.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    if (name.contains("AndroidHostTest", ignoreCase = true)) {
        filter {
            excludeTestsMatching("dev.enro.SceneHarnessSmokeTest")
            excludeTestsMatching("dev.enro.SceneIntegrationTests")
            excludeTestsMatching("dev.enro.ClearedNavigationHandleReseedTests")
            excludeTestsMatching("dev.enro.BackstackSavedStateTests")
            excludeTestsMatching("dev.enro.NavigationDestinationContentTests")
            excludeTestsMatching("dev.enro.ui.decorators.ChildLifecycleOwnerTests")
            excludeTestsMatching("dev.enro.DeferredNavigationOperationTests")
        }
    }
}

kotlin {
    sourceSets {
        // The platform hosts (activities, fragments, UIViewControllers, windows) render through
        // Compose UI; common and web code must not depend on it.
        desktopMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.composeMultiplatform.ui)
        }
        iosMain.dependencies {
            implementation(libs.composeMultiplatform.ui)
            implementation(libs.composeMultiplatform.foundation)
        }
        commonMain.dependencies {
            api("dev.enro:enro-annotations:${project.enroVersionName}")
            api("dev.enro:enro-common:${project.enroVersionName}")
            implementation(libs.compose.runtime)
            api(libs.compose.viewmodel)
            implementation(libs.compose.lifecycle)
            api(libs.compose.navigationEvent)
            implementation(libs.androidx.savedState)
            implementation(libs.androidx.savedState.compose)
            implementation(libs.kotlinx.serialization)
            implementation(libs.kotlin.reflect)
            implementation(libs.thauvin.urlencoder)
        }
        commonTest.dependencies {
            implementation(project(":enro-test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        val composeUiTest by getting {
            dependencies {
                implementation(project(":enro-ui"))
                implementation(libs.composeMultiplatform.material3)
                implementation(libs.compose.uiTest)
            }
        }
        val androidHostTest by getting {
            dependencies {
                implementation(libs.testing.robolectric)
            }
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
            implementation(libs.composeMultiplatform.ui)
            implementation(libs.composeMultiplatform.foundation)
            implementation(libs.compose.activity)
        }

        webMain.dependencies {
            implementation(libs.kotlinx.browser)
        }
        wasmJsMain.dependencies {
            implementation(libs.kotlin.js)
        }
    }
}