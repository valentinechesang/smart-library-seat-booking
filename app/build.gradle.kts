plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.seatbooking"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.seatbooking"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    
    // Room SQLite Database
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    
    // Lifecycle ViewModel & LiveData
    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.viewmodel)
    
    // QR Code Generation
    implementation(libs.zxing.core)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

tasks.register<Copy>("copyApkToLocalBuild") {
    from(layout.buildDirectory.dir("outputs/apk/debug"))
    into(file("${projectDir}/build/outputs/apk/debug"))
    include("*.apk", "*.json")
}

tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy("copyApkToLocalBuild")
}
