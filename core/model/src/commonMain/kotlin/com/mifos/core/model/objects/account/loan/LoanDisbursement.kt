/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.model.objects.account.loan

import com.mifos.core.model.utils.Parcelable
import com.mifos.core.model.utils.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class LoanDisbursement(
    @SerialName("actualDisbursementDate")
    val actualDisbursementDate: String? = null,

    @SerialName("transactionAmount")
    val transactionAmount: Double? = null,

    @SerialName("note")
    val note: String? = null,

    @SerialName("dateFormat")
    val dateFormat: String? = null,

    @SerialName("locale")
    val locale: String? = null,

    @SerialName("paymentTypeId")
    val paymentTypeId: Int? = null,

    @SerialName("fixedEmiAmount")
    val fixedEmiAmount: Double? = null,

    @SerialName("accountNumber")
    val accountNumber: String? = null,
)
/*
@Serializable
data class LoanDisbursement(
    val actualDisbursementDate: String? = null,
    val transactionAmount: Double? = null,
    val note: String? = null,
    val dateFormat: String? = null,
    val locale: String? = null,
    val paymentTypeId: Int? = null,    // renamed from paymentId
    val fixedEmiAmount: Double? = null, // optional
    val accountNumber: String? = null,  // optional
)
*/
