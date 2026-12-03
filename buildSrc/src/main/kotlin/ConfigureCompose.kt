import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.invoke
import org.gradle.kotlin.dsl.the
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class ConfigureCompose : Plugin<Project> {
    override fun apply(project: Project) {
        project.configureComposeMultiplatform(includeUi = true)
    }
}

/**
 * Applies the Compose compiler with only the Compose runtime, for multiplatform modules that
 * must not depend on Compose UI.
 */
class ConfigureComposeRuntime : Plugin<Project> {
    override fun apply(project: Project) {
        project.configureComposeMultiplatform(includeUi = false)
    }
}

/**
 * Applies Compose with foundation and UI only, for published modules. Material, tooling and
 * resources are excluded, so the published dependencies do not include those libraries.
 */
class ConfigureComposeUi : Plugin<Project> {
    override fun apply(project: Project) {
        project.configureComposeMultiplatform(includeUi = true, includeSampleLibraries = false)
    }
}

internal fun Project.configureComposeMultiplatform(
    includeUi: Boolean,
    includeSampleLibraries: Boolean = includeUi,
) {
    plugins.apply("org.jetbrains.compose")
    plugins.apply("org.jetbrains.kotlin.plugin.compose")

    val libs = the<LibrariesForLibs>()
    val kotlinMultiplatformExtension = extensions.getByType(KotlinMultiplatformExtension::class.java)

    kotlinMultiplatformExtension.apply {
        sourceSets {
            commonMain.dependencies {
                implementation(libs.composeMultiplatform.runtime)
                implementation(libs.compose.viewmodel)
                implementation(libs.compose.bundle)
            }
            if (!includeUi) return@sourceSets

            val desktopMain = getByName("desktopMain")

            androidMain.dependencies {
                implementation(libs.compose.activity)
            }
            commonMain.dependencies {
                implementation(libs.composeMultiplatform.foundation)
                implementation(libs.composeMultiplatform.ui)
            }
            if (!includeSampleLibraries) {
                desktopMain.dependencies {
                    implementation(libs.composeMultiplatform.desktop)
                }
                return@sourceSets
            }

            androidMain.dependencies {
                implementation(libs.composeMultiplatform.uiToolingPreview)
                // The KMP library plugin has no build variants, so ui-tooling is added to
                // androidMain rather than a debug-only configuration.
                implementation(libs.composeMultiplatform.uiTooling)
            }
            commonMain.dependencies {
                implementation(libs.composeMultiplatform.material3)
                implementation(libs.composeMultiplatform.material)
                implementation(libs.composeMultiplatform.materialIconsExtended)
                implementation(libs.composeMultiplatform.components.resources)
                implementation(libs.composeMultiplatform.components.uiToolingPreview)
            }
            desktopMain.dependencies {
                implementation(libs.composeMultiplatform.desktop)
            }
        }
    }
    // `buildFeatures { compose = true }` is not required: the
    // `org.jetbrains.kotlin.plugin.compose` plugin applies the Compose compiler to every KMP
    // target, including Android.
}