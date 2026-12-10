import org.gradle.api.JavaVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jlleitschuh.gradle.ktlint")
}

androidComponents {
    beforeVariants { variantBuilder ->
        (variantBuilder as? com.android.build.api.variant.HasUnitTestBuilder)?.enableUnitTest = true
    }
}

val gitCommitCountProvider = providers.exec {
    commandLine("git", "rev-list", "--count", "HEAD")
}.standardOutput.asText.map { out ->
    out.trim().toIntOrNull() ?: 1
}.orElse(1)

val ciBuildNumberProvider = providers.environmentVariable("BUILD_NUMBER")
    .map { it.toIntOrNull() ?: 1 }
    .orElse(gitCommitCountProvider)

val gitShortShaProvider = providers.exec {
    commandLine("git", "rev-parse", "--short", "HEAD")
}.standardOutput.asText.map { out ->
    out.trim().ifEmpty { "local" }
}.orElse("local")

val gitVersionNameProvider = gitCommitCountProvider.zip(gitShortShaProvider) { count, sha ->
    "1.0.$count-$sha"
}

android {
    compileSdk = 35

    defaultConfig {
        minSdk = 27
        targetSdk = 35
        versionCode = ciBuildNumberProvider.get()
        versionName = gitVersionNameProvider.get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    ktlint {
        version.set("1.8.0")
        android = true
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    "ktlintRuleset"(project(":ktlint-rules"))
}
