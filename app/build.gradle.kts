// Load keystore properties
import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.ksp)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    namespace = "spog.krsna.sp_gm"
    compileSdk = 36

    defaultConfig {
        applicationId = "spog.krsna.sp_gm"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                keyAlias = keystoreProperties["keyAlias"]?.toString() ?: ""
                keyPassword = keystoreProperties["keyPassword"]?.toString() ?: ""
                val storeFileProperty = keystoreProperties["storeFile"]?.toString() ?: ""
                storeFile = file(storeFileProperty)
                storePassword = keystoreProperties["storePassword"]?.toString() ?: ""
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    
    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    
    // Navigation
    implementation(libs.navigation.compose)
    
    // ViewModel
    implementation(libs.lifecycle.viewmodel.compose)
    
    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    
    // DataStore
    implementation(libs.datastore.preferences)
    
    // Google Sign-In
    implementation(libs.google.signin)
    
    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    
    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

// Custom task to generate release APK
tasks.register("generateReleaseApk") {
    group = "build"
    description = "Generates a signed release APK with all configured settings"
    
    dependsOn("assembleRelease")
    
    doLast {
        val buildDir = layout.buildDirectory.get().asFile
        val apkFile = file("$buildDir/outputs/apk/release/app-release.apk")
        
        if (apkFile.exists()) {
            // Get version name from android configuration
            val versionName = android.defaultConfig.versionName ?: "unknown"
            val apkSizeMB = String.format("%.2f", apkFile.length() / 1024.0 / 1024.0)
            
            // Create new APK name: spgm-${versionName}.apk
            val newApkName = "spgm-${versionName}.apk"
            
            // Rename the APK in the build directory
            val renamedApkFile = file("$buildDir/outputs/apk/release/$newApkName")
            apkFile.copyTo(renamedApkFile, overwrite = true)
            
            println("\n" + "=".repeat(60))
            println("✅ Release APK generated successfully!")
            println("=".repeat(60))
            println("📦 Original APK: ${apkFile.absolutePath}")
            println("📦 Renamed APK: ${renamedApkFile.absolutePath}")
            println("📊 APK Size: $apkSizeMB MB")
            println("🔐 Signing: Release (using keystore configuration)")
            println("📌 Version: $versionName")
            
            // Copy to project root with new name
            val rootApkFile = rootProject.file(newApkName)
            try {
                renamedApkFile.copyTo(rootApkFile, overwrite = true)
                println("📋 Also copied to: ${rootApkFile.absolutePath}")
            } catch (e: Exception) {
                println("⚠️  Could not copy to project root: ${e.message}")
            }
            println("=".repeat(60) + "\n")
        } else {
            println("\n" + "=".repeat(60))
            println("❌ Release APK not found at: ${apkFile.absolutePath}")
            println("⚠️  Build may have failed. Check the build output above.")
            println("=".repeat(60) + "\n")
        }
    }
}

// Task to clean and generate release APK
tasks.register("cleanAndGenerateReleaseApk") {
    group = "build"
    description = "Cleans the project and generates a fresh signed release APK"
    
    dependsOn("clean", "generateReleaseApk")
}