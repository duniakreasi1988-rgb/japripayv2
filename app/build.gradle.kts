import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties
import kotlin.apply

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    id("kotlin-kapt")
}
val localProperties = Properties().apply {
    val localPropsFile = rootProject.file("local.properties")
    if (localPropsFile.exists()) {
        load(localPropsFile.inputStream())
    }
}
android {
    namespace = "com.japri.pay"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.japri.pay"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "BASE_URL", "\"${localProperties["BASE_URL"]}\"")
        buildConfigField("String", "MOBILE_APP_SECRET", "\"${localProperties["MOBILE_APP_SECRET"]}\"")
        buildConfigField("String", "SECRET_KEY", "\"${localProperties["SECRET_KEY"]}\"")
        buildConfigField("String", "HOST_URL", "\"${localProperties["HOST_URL"]}\"")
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
        dataBinding = true
        buildConfig = true
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    //glide
    implementation(libs.glide)
    implementation (libs.glide.transformations)
    // OkHttp core
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Logging interceptor
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // JSON org
    implementation("org.json:json:20240303")
    //shimmer
    implementation(libs.shimmer)
    implementation(libs.shimmer.recyclerview.x)
    //circle image
    implementation(libs.circleimageview)
    //biometric
    implementation("androidx.biometric:biometric:1.2.0-alpha05")
    //ccp
    implementation(libs.ccp)
    //otpView
    implementation (libs.otpview)
    //cloudinary
    implementation(libs.cloudinary.android)
    //dao
    implementation ("androidx.room:room-runtime:2.8.4")
    kapt("androidx.room:room-compiler:2.8.4")
    implementation ("androidx.room:room-ktx:2.8.4")
}
