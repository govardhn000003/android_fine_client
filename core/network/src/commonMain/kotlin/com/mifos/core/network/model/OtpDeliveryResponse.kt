package com.mifos.core.network.model
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


@Serializable
data class OtpDeliveryResponse(

    @SerialName("requestTime")
    val requestTime: Long? = null,

    @SerialName("tokenLiveTimeInSec")
    val tokenLiveTimeInSec: Int? = null,

    @SerialName("extendedAccessToken")
    val extendedAccessToken: Boolean? = null,

    @SerialName("deliveryMethod")
    val deliveryMethod: DeliveryMethod? = null,
)

@Serializable
data class DeliveryMethod(

    @SerialName("name")
    val name: String? = null,

    @SerialName("target")
    val target: String? = null,
)


/*{
    "requestTime": 1779590740147,
    "tokenLiveTimeInSec": 300,
    "extendedAccessToken": false,
    "deliveryMethod": {
        "name": "email",
        "target": "demomfi@mifos.org"
    }
}*/

@Serializable
data class TwoFactorTokenResponse(
    @SerialName("token")
    val token: String? = null,      // Full 2FA access token
    // Use this in all subsequent API calls
    // as header: Fineract-Platform-TwoFactorAccessToken

    @SerialName("validFrom")
    val validFrom: Long? = null,   // true = OTP correct, false = wrong/expired,

    @SerialName("validTo")
    val validTo: Long? = null,   // true = OTP correct, false = wrong/expired,
)
/*
* {"token":"3e9d9eccdb844865b000e240b92bdd97","validFrom":1779597592285,"validTo":1779683992285}*/