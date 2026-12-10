// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.kotlin.ksp) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.android.junit5) apply false
    alias(libs.plugins.compose.compiler) apply false
    id("androidx.benchmark") version "1.5.0" apply false
}

apply(from = "gradle/git-hooks.gradle.kts")

subprojects {
    plugins.withId("org.jetbrains.kotlin.plugin.compose") {
        if (providers.gradleProperty("composeCompilerReports").orNull == "true" ||
            providers.systemProperty("composeCompilerReports").orNull == "true") {
            val destination = layout.buildDirectory.dir("compose_compiler")
            val composeExt = extensions.findByName("composeCompiler")
            if (composeExt != null) {
                try {
                    val reportsProp = composeExt.javaClass.getMethod("getReportsDestination").invoke(composeExt)
                    val metricsProp = composeExt.javaClass.getMethod("getMetricsDestination").invoke(composeExt)
                    reportsProp.javaClass.getMethod("set", Any::class.java).invoke(reportsProp, destination)
                    metricsProp.javaClass.getMethod("set", Any::class.java).invoke(metricsProp, destination)
                } catch (_: Exception) {
                }
            }
        }
    }
}