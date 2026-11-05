import io.gitlab.arturbosch.detekt.Detekt

// Top-level build file: plugin versions are declared in gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.detekt)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.firebase.appdistribution) apply false
}

// Detekt exactly as in the wetter.com app (wettercom.gradle.kts): detekt.yml on top of the default rules,
// formatting (ktlint) rules, auto-correct, warnings are errors.
allprojects {
    // MockK attaches an agent to the test JVM; without class-data sharing the JVM prints no warning about it
    tasks.withType<Test>().configureEach { jvmArgs("-Xshare:off") }

    apply(plugin = rootProject.libs.plugins.detekt.get().pluginId).also {
        detekt {
            description = "Custom DETEKT build for all modules"
            parallel = true
            buildUponDefaultConfig = true
            config.from(files("${rootProject.projectDir}/detekt.yml"))
            autoCorrect = true
        }

        tasks.withType<Detekt> {
            setSource(files(project.projectDir))
            include("**/*.kt", "**/*.kts")
            exclude("**/build/**", "**/.claude/**")
        }

        dependencies {
            detektPlugins(rootProject.libs.detekt.formatting)
        }
    }
}
