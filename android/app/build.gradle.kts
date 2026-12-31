import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val isBundleTask: Boolean = gradle.startParameter.taskNames.any {
    it.contains("bundle", ignoreCase = true)
}
val useReleaseKeystore: Boolean = isBundleTask ||
    project.findProperty("useReleaseKeystore")?.toString()?.equals("true", ignoreCase = true) == true

fun loadReleaseKeystoreProperties(): Properties? {
    val envStoreFile = System.getenv("KHIANKRUB_KEYSTORE_FILE")
    val envStorePass = System.getenv("KHIANKRUB_STORE_PASS")
    val envKeyAlias = System.getenv("KHIANKRUB_KEY_ALIAS")
    val envKeyPass = System.getenv("KHIANKRUB_KEY_PASS")
    if (!envStoreFile.isNullOrBlank() && !envStorePass.isNullOrBlank() &&
        !envKeyAlias.isNullOrBlank() && !envKeyPass.isNullOrBlank()
    ) {
        return Properties().apply {
            setProperty("storeFile", envStoreFile)
            setProperty("storePassword", envStorePass)
            setProperty("keyAlias", envKeyAlias)
            setProperty("keyPassword", envKeyPass)
        }
    }

    val candidates = listOf(
        rootProject.file("keystore.properties"),
        file("${System.getProperty("user.home")}/.android/khiankrub-upload.properties"),
    )
    for (candidate in candidates) {
        if (candidate.isFile) {
            return Properties().apply {
                candidate.inputStream().use { load(it) }
            }
        }
    }
    return null
}

val releaseKeystoreProps = loadReleaseKeystoreProperties()

android {
    namespace = "app.khiankrub.android"
    compileSdk = 36
    ndkVersion = "28.2.13676358"

    defaultConfig {
        applicationId = "app.khiankrub.android"
        minSdk = 30 // Android 11+
        targetSdk = 36 // Android 16 (Google Play 2026 requirement)
        versionCode = 28
        versionName = "0.21.1-android.28"
        if (isBundleTask) {
            ndk {
                // Keep only ABIs that ship libkhiankrub_ffi.so (excludes unused ABIs)
                abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
            }
        }
    }

    sourceSets {
        getByName("main") {
            // jniLibs-jna holds NDK r28c 16KB-aligned libjnidispatch.so (replaces JNA AAR's 2015 NDK r10e build)
            jniLibs.srcDirs("src/main/jniLibs", "src/main/jniLibs-jna")
        }
    }

    signingConfigs {
        named("debug") {
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
        if (releaseKeystoreProps != null) {
            create("releaseUpload") {
                storeFile = file(releaseKeystoreProps.getProperty("storeFile"))
                storePassword = releaseKeystoreProps.getProperty("storePassword")
                keyAlias = releaseKeystoreProps.getProperty("keyAlias")
                keyPassword = releaseKeystoreProps.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    splits {
        abi {
            // Google Play App Bundles (.aab) manage per-ABI splits automatically and reject splits.abi.
            isEnable = !isBundleTask
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    bundle {
        abi {
            enableSplit = true
        }
        density {
            enableSplit = true
        }
        language {
            // Keep Thai and English resources bundled together for seamless in-app locale usage.
            enableSplit = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (useReleaseKeystore) {
                signingConfigs.findByName("releaseUpload")
                    ?: throw GradleException(
                        "Release upload keystore not found! Provide KHIANKRUB_KEYSTORE_FILE/PASS/ALIAS env vars " +
                            "or ~/.android/khiankrub-upload.properties before building Google Play .aab."
                    )
            } else {
                signingConfigs.getByName("debug")
            }
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        jniLibs {
            excludes += setOf(
                "lib/armeabi/**",
                "lib/mips/**",
                "lib/mips64/**",
                "lib/x86/**",
            )
        }
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                // Strip desktop native binaries bundled inside JNA JAR; Android uses jniLibs-jna/libjnidispatch.so
                "com/sun/jna/**",
            )
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    implementation(platform("androidx.compose:compose-bom:2024.11.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Pure JNA Java classes; paired with NDK r28c 16KB-aligned libjnidispatch.so in src/main/jniLibs-jna/
    implementation("net.java.dev.jna:jna:5.16.0")
}
