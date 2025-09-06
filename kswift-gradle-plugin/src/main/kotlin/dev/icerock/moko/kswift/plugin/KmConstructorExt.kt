/*
 * Copyright 2023 IceRock MAG Inc. Use of this source code is governed by the Apache 2.0 license.
 */

package dev.icerock.moko.kswift.plugin

import kotlin.metadata.KmConstructor
import kotlin.metadata.isSecondary

fun KmConstructor.isPrimary(): Boolean = isSecondary.not()

fun List<KmConstructor>.getPrimaryConstructor(): KmConstructor = single { constructor -> constructor.isPrimary() }
