/*
 * Copyright 2021 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.kswift.plugin

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.*
import org.gradle.work.DisableCachingByDefault
import org.jetbrains.kotlin.gradle.plugin.mpp.Framework

@DisableCachingByDefault(because = "Depends on kotlin.reflect via processor/extension; post step only")
abstract class KSwiftPostProcessTask : DefaultTask() {

    @get:Input
    abstract val frameworkName: Property<String>

    @get:OutputDirectory
    abstract val swiftOutputDir: DirectoryProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val klibs: ConfigurableFileCollection

    @get:Input
    abstract val includedLibs: ListProperty<String>

    @get:Input
    abstract val excludedLibs: ListProperty<String>

    @get:Internal
    @field:Transient
    lateinit var frameworkObj: Framework

    @get:Internal
    @field:Transient
    lateinit var processor: KLibProcessor

    @TaskAction
    fun run() {
        val outDir = swiftOutputDir.get().asFile
        outDir.deleteRecursively()
        outDir.mkdirs()

        val include = includedLibs.orNull ?: emptyList()
        val exclude = excludedLibs.orNull ?: emptyList()

        klibs.files.asSequence()
            .filter { it.extension == "klib" }
            .also { println(it.toList().map { it.path }) }
            .filter { include.isEmpty() || it.nameWithoutExtension in include }
            .filter { it.nameWithoutExtension !in exclude }
            .forEach { lib ->
                processor.processFeatureContext(
                    library = lib,
                    outputDir = outDir,
                    framework = frameworkObj
                )
            }
    }
}
