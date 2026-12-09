import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoReport
import com.android.build.gradle.BaseExtension

plugins {
    jacoco
}

configure<JacocoPluginExtension> {
    toolVersion = "0.8.11"
}

val androidExt = extensions.findByType(BaseExtension::class.java)
androidExt?.buildTypes?.getByName("debug")?.apply {
    enableUnitTestCoverage = true
}

val fileFilter = setOf(
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "**/*ComposableSingletons*.*",
    "**/android/databinding/*",
    "**/androidx/databinding/*",
    "**/BR.*"
)

tasks.register<JacocoReport>("jacocoDebugTestReport") {
    group = "Reporting"
    description = "Generates Jacoco code coverage report for debug unit tests."
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val javaTree = fileTree("${layout.buildDirectory.get()}/intermediates/javac/debug/classes") {
        exclude(fileFilter)
    }
    val kotlinTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
        exclude(fileFilter)
    }

    classDirectories.setFrom(files(javaTree, kotlinTree))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    executionData.setFrom(
        files(
            "${layout.buildDirectory.get()}/outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
            "${layout.buildDirectory.get()}/jacoco/testDebugUnitTest.exec"
        )
    )
}

plugins.withId("org.sonarqube") {
    val sonarExt = extensions.findByName("sonarqube")
    if (sonarExt != null) {
        extra.set(
            "sonar.coverage.jacoco.xmlReportPaths",
            "${layout.buildDirectory.get()}/reports/jacoco/jacocoDebugTestReport/jacocoDebugTestReport.xml"
        )
    }
}
