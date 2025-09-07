/*
 * Copyright 2021 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version libs.versions.kotlinVersion
    `java-gradle-plugin`
}

group = "dev.icerock.moko"
version = libs.versions.mokoKSwiftVersion.get()


tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        allWarningsAsErrors = true
    }
}

tasks.withType<Test>().configureEach {
    // чтобы видеть вывод println сразу в консоли
    testLogging {
        showStandardStreams = true
        events("passed", "skipped", "failed")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(libs.kotlinGradlePlugin)

    implementation(gradleKotlinDsl())
//    implementation(libs.kotlinCompilerEmbeddable)

    api(libs.swiftPoet)
    api(libs.kotlinxMetadataKLib)
    api(libs.utilKlibMetadata)
    api(libs.kotlinxMetadataJvm)

//    testImplementation(libs.kotlinTestJUnit)
    testImplementation(kotlin("test"))
}

gradlePlugin {
    plugins {
        create("kswift") {
            id = "dev.icerock.moko.kswift"
            implementationClass = "dev.icerock.moko.kswift.plugin.KSwiftPlugin"
        }
    }
}
