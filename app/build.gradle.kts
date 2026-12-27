plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

fun gitSha(): String = runCatching {
    val p = ProcessBuilder("git", "rev-parse", "--short", "HEAD")
        .directory(rootDir)
        .redirectErrorStream(true)
        .start()
    p.inputStream.bufferedReader().readText().trim().ifBlank { "local" }
}.getOrDefault("local")

android {
    namespace = "com.soliman.ktoob"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.soliman.ktoob"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        vectorDrawables { useSupportLibrary = true }
        // Web client id of the Google sign-in client (set when the client exists).
        // Adding the Play-signed SHA-1 later is a Google Cloud change only: nothing here changes.
        val googleClientId = (project.findProperty("ktoobGoogleClientId") as String?) ?: ""
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleClientId\"")
        // Short commit the APK was built from, shown quietly in the about card so a
        // screenshot tells us which build is on the phone.
        buildConfigField("String", "GIT_SHA", "\"${gitSha()}\"")
    }

    // One signing key for every build, kept in the repo. Android's own debug key is
    // generated per machine, so a build from a fresh machine is signed differently and
    // the phone refuses it with "App not installed". This key never changes, so each
    // new APK installs straight over the one already on the phone.
    signingConfigs {
        create("ktoob") {
            storeFile = file("../keystore/ktoob-signing.jks")
            storePassword = (project.findProperty("ktoobStorePassword") as String?) ?: "ktoobSigning2026"
            keyAlias = (project.findProperty("ktoobKeyAlias") as String?) ?: "ktoob"
            keyPassword = (project.findProperty("ktoobKeyPassword") as String?) ?: "ktoobSigning2026"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("ktoob")
        }
        debug {
            signingConfig = signingConfigs.getByName("ktoob")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.systemProperty("roborazzi.test.record", "true") }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-session:1.3.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.test:core:1.5.0")
    testImplementation("androidx.test.ext:junit:1.1.5")
    testImplementation("org.robolectric:robolectric:4.12.2")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.26.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.26.0")
}
