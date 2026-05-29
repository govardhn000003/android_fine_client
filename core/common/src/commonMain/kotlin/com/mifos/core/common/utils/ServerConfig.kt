/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.common.utils

import com.mifos.core.model.utils.Parcelable
import com.mifos.core.model.utils.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class ServerConfig(
    val protocol: String,
    @SerialName("end_point")
    val endPoint: String,
    @SerialName("api_path")
    val apiPath: String,
    val port: Int,
    val tenant: String,
) : Parcelable {

    companion object {
        val DEFAULT = ServerConfig(
            protocol = "http",
            endPoint = "192.168.10.70", //10.57 // Vivo 43.233 // 10.59 // 1.9 // 10.70
            apiPath = "/fineract-provider/api/v1/",
            port = 8443,
            tenant = "default",
        )

        val LOCALHOST = ServerConfig(
            protocol = "http",
            endPoint = "localhost", //192.168.10.77
            apiPath = "/fineract-provider/api/v1/",
            port = 8080,
            tenant = "default",
        )
    }

    init {
        require(port in 1..65535) { "Port must be between 1 and 65535" }
    }

}

fun ServerConfig.getNonV1ApiBaseUrl(): String {
    return getInstanceUrl().removeSuffix("/v1/")
}


fun ServerConfig.getInstanceUrl(): String {
    return "$protocol://$endPoint:$port$apiPath"
}
