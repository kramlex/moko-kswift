import com.android.build.gradle.BaseExtension

/*
 * Copyright 2021 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

plugins {
    id("com.android.library")
    kotlin("multiplatform")
}

android.namespace = "dev.icerock.moko.kswift"

kotlin {
    androidTarget()
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
        iosX64()
    )
}

configure<BaseExtension> {
    compileSdkVersion(libs.versions.android.compileSdk.get().toInt())

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
    }
}