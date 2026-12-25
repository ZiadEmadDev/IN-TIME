plugins {
    id("com.android.application")
    id("androidx.navigation.safeargs.kotlin")
    id("kotlin-parcelize")
    id("com.android.legacy-kapt")
}

android {
    namespace = "com.ziademad.in_time"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ziademad.in_time"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.volley)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.androidx.core.splashscreen)
    //    DataSore
    implementation(libs.androidx.datastore.preferences)
    //    Indicator
    implementation(libs.dotsindicator)
    //    MVVM
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    //    Navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    //    OTP
    implementation(libs.pinview)
    //    Circle Image View
    implementation(libs.circleimageview)
    //    Retrofit
    implementation(libs.retrofit)
    //    Moshi
    implementation(libs.moshi.kotlin)
    //    Converters
    implementation(libs.converter.gson)
    implementation(libs.converter.scalars)
    implementation(libs.converter.moshi)
    //    OkHttp
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    //    Coil
    implementation(libs.coil)
    //    Glide
    implementation(libs.glide)
    //    Socket
    implementation(libs.socket.io.client)
    implementation(libs.kotlinx.coroutines.core)
    //    Crop
    implementation(libs.ucrop)
    //    Calender
    implementation(libs.material.calendar.view) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-android-extensions-runtime")
    }
    implementation(libs.material.calendarview)
    //    shimmer
    implementation(libs.facebook.shimmer)
}
