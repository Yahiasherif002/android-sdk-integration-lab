import java.util.Properties

plugins {
    id("com.android.application")
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}

android {
    namespace = "io.github.yahiasherif002.sdklab"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.yahiasherif002.sdklab"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.0.1"
        buildConfigField("String", "LUCIQ_TOKEN", "\"${localProperties.getProperty("luciq.token", "")}\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // ponytail: signed with the debug key so the lab's release build installs on a test phone; a store build needs its own keystore.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation("ai.luciq.library:luciq:19.17.0")
    testImplementation("junit:junit:4.13.2")
}
