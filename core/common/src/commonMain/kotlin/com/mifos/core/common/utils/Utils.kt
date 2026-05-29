/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.common.utils

import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.time.Clock.System

object Utils {
    fun getStringOfDate(dateObj: List<Int?>): String {
        val year = dateObj.getOrNull(0) ?: return "Invalid Date"
        val month = dateObj.getOrNull(1) ?: return "Invalid Date"
        val day = dateObj.getOrNull(2) ?: return "Invalid Date"

        return try {
            val date = LocalDate(year, month, day)
            val monthFormatted = date.month.name.lowercase().replaceFirstChar { it.uppercase() }
            "${date.dayOfMonth} $monthFormatted ${date.year}"
        } catch (e: Exception) {
            "Invalid Date"
        }
    }

    fun generateDocumentId(): Int {

        val randomNumber = Random.nextInt(
            from = 10_000_000,   // minimum 8 digits
            until = 90_999_999   // maximum 8 digits
        )
        return randomNumber
    }
}
