/*
 * Copyright 2021 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.kswift.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinMultiplatformPluginWrapper
import org.jetbrains.kotlin.gradle.plugin.mpp.Framework
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinNativeLink
import java.io.File

@Suppress("unused")
open class KSwiftPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val extension = target.extensions.create<KSwiftExtension>("kswift")
        val podspecNameDefault = target.name.replace('-', '_')
        extension.projectPodspecName.set(podspecNameDefault)

        val processor = KLibProcessor(
            logger = target.logger,
            extension = extension
        )

        target.plugins
            .withType<KotlinMultiplatformPluginWrapper>()
            .configureEach { pluginWrapper ->
                val multiplatformExtension = target.extensions
                    .getByType(pluginWrapper.projectExtensionClass)

                applyToKotlinMultiplatform(multiplatformExtension, processor, extension, target)
            }
    }

    private fun applyToKotlinMultiplatform(
        extension: KotlinMultiplatformExtension,
        processor: KLibProcessor,
        kSwiftExtension: KSwiftExtension,
        project: Project,
    ) {
        extension.targets
            .withType<KotlinNativeTarget>()
            .matching { it.konanTarget.family.isAppleFamily }
            .configureEach { applyToAppleTarget(it, processor, kSwiftExtension, project) }
    }

    private fun applyToAppleTarget(
        target: KotlinNativeTarget,
        processor: KLibProcessor,
        kSwiftExtension: KSwiftExtension,
        project: Project,
    ) {
        target.binaries
            .withType<Framework>()
            .configureEach { applyToAppleFramework(it, processor, kSwiftExtension, project) }
    }

    private fun applyToAppleFramework(
        framework: Framework,
        processor: KLibProcessor,
        kSwiftExtension: KSwiftExtension,
        project: Project,
    ) {
        val linkProvider = framework.linkTaskProvider

        val post = project.tasks.register(
            "${linkProvider.name}KswiftPost",
            KSwiftPostProcessTask::class.java
        ) { t ->
            t.group = "kswift"
            t.notCompatibleWithConfigurationCache("Uses kotlin.reflect via KSwift extension/features")
            t.frameworkName.set(framework.baseName)
            t.swiftOutputDir.set(
                t.project.layout.dir(
                    t.project.provider {
                        File(
                            framework.outputDirectory,
                            "${framework.baseName}Swift"
                        )
                    }
                )
            )
            // входные .klib напрямую из inputs линк-таски (провайдером)
            t.klibs.from(linkProvider.map { it.inputs.files })

            // снимки фильтров — безопасные inputs
            t.includedLibs.set(t.project.provider { kSwiftExtension.includedLibs.toList() })
            t.excludedLibs.set(t.project.provider { kSwiftExtension.excludedLibs.toList() })

            // «живые» ссылки кладём в поля — это ок, т.к. CC для этой таски отключен
            t.frameworkObj = framework
            t.processor = processor
        }

        // порядок: сначала линковка, потом пост-обработка
        linkProvider.configure { it.finalizedBy(post) }

        registerPodspecTask(linkProvider.get(), kSwiftExtension)
    }

    private fun registerPodspecTask(
        linkTask: KotlinNativeLink,
        kSwiftExtension: KSwiftExtension
    ) {
        val project: Project = linkTask.project
        val frameworkName: String = linkTask.baseName
        val podspecTaskName = "kSwift${frameworkName}Podspec"

        if (project.tasks.findByName(podspecTaskName) != null) return

        project.tasks.create(podspecTaskName, KSwiftPodspecTask::class) {
            it.linkTask = linkTask
            it.kSwiftExtension = kSwiftExtension
            it.dependsOn(linkTask)
        }
    }
}
