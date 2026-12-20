plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.pizzeria.datos"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 31
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":utilidades"))
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}
