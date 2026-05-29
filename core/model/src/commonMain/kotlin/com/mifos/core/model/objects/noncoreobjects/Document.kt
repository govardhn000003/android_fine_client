/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.model.objects.noncoreobjects

import com.mifos.core.model.utils.Parcelable
import com.mifos.core.model.utils.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Created by ishankhanna on 02/07/14.
 */

@Parcelize
@Serializable
data class Document(
    var id: Int = 0,

    @SerialName("parentEntityType")
    var parentEntityType: String? = null,

    @SerialName("parentEntityId")
    var parentEntityId: Int = 0,

    @SerialName("name")
    var name: String? = null,

    @SerialName("fileName")
    var fileName: String? = null,

    @SerialName("size")
    var size: Long = 0,

    @SerialName("type")
    var type: String? = null,

    @SerialName("description")
    var description: String? = null,

    @SerialName("kycStatus")
    val kycStatus: String? = null,

    //  ADD THIS — maps to kyc_verified_on column
    @SerialName("kycVerifiedOn")
    val kycVerifiedOn: String? = null,
) : Parcelable
