/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
/**
 *
 *
 * @param active
 * @param closed
 * @param closedObligationsMet
 * @param closedRescheduled
 * @param closedWrittenOff
 * @param code
 * @param description
 * @param id
 * @param overpaid
 * @param pendingApproval
 * @param waitingForDisbursal
 */

@Serializable
data class GetClientsLoanAccountsStatus(
    @SerialName("id") val id: Long? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("value") val value: String? = null,          // ← API sends "value"
    // val description: String? = null                       // ← is it "description" or "value"?
    @SerialName("pendingApproval") val pendingApproval: Boolean? = null,
    @SerialName("waitingForDisbursal") val waitingForDisbursal: Boolean? = null,
    @SerialName("active") val active: Boolean? = null,
    @SerialName("closedObligationsMet") val closedObligationsMet: Boolean? = null,
    @SerialName("closedWrittenOff") val closedWrittenOff: Boolean? = null,
    @SerialName("closedRescheduled") val closedRescheduled: Boolean? = null,
    @SerialName("closed") val closed: Boolean? = null,
    @SerialName("overpaid") val overpaid: Boolean? = null,
)
/*
@Serializable
data class GetClientsLoanAccountsStatus(

    val active: Boolean? = null,

    val closed: Boolean? = null,

    val closedObligationsMet: Boolean? = null,

    val closedRescheduled: Boolean? = null,

    val closedWrittenOff: Boolean? = null,

    val code: String? = null,

    val description: String? = null,

    val id: Long? = null,

    val overpaid: Boolean? = null,

    val pendingApproval: Boolean? = null,

    val waitingForDisbursal: Boolean? = null,

)
*/
