buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.android.legacy-kapt") version "9.5.3" apply false
    id("androidx.navigation.safeargs") version "2.10.2" apply false
}
