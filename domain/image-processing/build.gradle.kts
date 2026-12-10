plugins {
    id("com.rempawl.shared.android")
    id("kotlin-parcelize")
}

android {
    namespace = "com.rempawl.domain.image.processing"
}

dependencies {
    implementation(project(":core:core-kotlin"))
    implementation(project(":core:core-android"))

    api(libs.objects.detection.custom)
    api(libs.play.services.mlkit.text.recognition)
}
