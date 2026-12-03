import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val apiCredentialProperties = Properties().apply {
    val file = rootProject.file("api.credentials.properties")
    if (file.isFile) file.inputStream().use(::load)
}

fun requiredApiCredential(key: String): String =
    apiCredentialProperties.getProperty(key)?.takeIf(String::isNotBlank)
        ?: throw GradleException("Missing '$key' in api.credentials.properties. See README for setup.")

fun buildConfigString(value: String): String =
    "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

android {
    namespace = "com.example.aplicacion_tecnica"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.aplicacion_tecnica"
        minSdk = 24
        targetSdk = 37
        versionCode = 100
        versionName = "1.0"

        buildConfigField("String", "API_TEST_USER", buildConfigString(requiredApiCredential("API_TEST_USER")))
        buildConfigField("String", "API_TEST_IDENTIFICATION", buildConfigString(requiredApiCredential("API_TEST_IDENTIFICATION")))
        buildConfigField("String", "API_TEST_ENCODED_USER", buildConfigString(requiredApiCredential("API_TEST_ENCODED_USER")))
        buildConfigField("String", "API_TEST_ENCODED_PASSWORD", buildConfigString(requiredApiCredential("API_TEST_ENCODED_PASSWORD")))

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
