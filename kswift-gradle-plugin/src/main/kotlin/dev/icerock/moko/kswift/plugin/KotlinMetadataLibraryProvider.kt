/*
 * Copyright 2021 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.kswift.plugin

import kotlinx.metadata.klib.KlibModuleMetadata
import java.io.File
import kotlin.metadata.internal.library.CompilerSingleFileKlibResolveStrategy
import kotlin.metadata.internal.library.KotlinLibrary
import kotlin.metadata.internal.util.DummyLogger
import kotlin.metadata.internal.konan.file.File as KonanFile

class KotlinMetadataLibraryProvider(
    private val library: KotlinLibrary
) : KlibModuleMetadata.MetadataLibraryProvider {
    override val moduleHeaderData: ByteArray
        get() = library.moduleHeaderData

    override fun packageMetadata(fqName: String, partName: String): ByteArray =
        library.packageMetadata(fqName, partName)

    override fun packageMetadataParts(fqName: String): Set<String> =
        library.packageMetadataParts(fqName)

    companion object {
        fun readLibraryMetadata(libraryPath: File): KlibModuleMetadata {
            check(libraryPath.exists()) { "Library does not exist: $libraryPath" }

            val libraryKonanFile = KonanFile(libraryPath.absolutePath)

            val library: KotlinLibrary = CompilerSingleFileKlibResolveStrategy.resolve(libraryKonanFile, DummyLogger)// resolveSingleFileKlib(libraryKonanFile)

            return KlibModuleMetadata.read(KotlinMetadataLibraryProvider(library))
        }
    }
}
