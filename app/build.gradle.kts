import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "ir.neveshtenegar.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.neveshtenegar.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Decode bundled, licensed TTF font payloads into Android assets before compilation.
val decodeBundledPersianFonts by tasks.registering {
    val sourceDir = layout.projectDirectory.dir("src/main/fontdata")
    val outputDir = layout.projectDirectory.dir("src/main/assets/fonts")
    inputs.dir(sourceDir)
    outputs.dir(outputDir)
    doLast {
        val source = sourceDir.asFile
        val output = outputDir.asFile
        output.mkdirs()
        source.listFiles()?.filter { it.isFile && it.extension == "b64" }?.forEach { encoded ->
            val bytes = Base64.getMimeDecoder().decode(encoded.readText())
            output.resolve(encoded.nameWithoutExtension.removeSuffix("_regular") + ".ttf").writeBytes(bytes)
        }
    }
}
tasks.named("preBuild").configure { dependsOn(decodeBundledPersianFonts) }
