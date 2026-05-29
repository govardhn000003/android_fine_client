package com.mifos.core.model.objects.settings

import com.mifos.core.model.utils.Parcelable
import com.mifos.core.model.utils.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PasswordChangeResponse(
    @SerialName("officeId"             ) val officeId: Int?= null,
    @SerialName("resourceId"             ) val resourceId: Int? = null,
    @SerialName("status"             ) val status: Int? = null,
    @SerialName("error"             ) val error: String? = null,
    @SerialName("timestamp"             ) val timestamp: String? = null,
    @SerialName("path"             ) val path: String? = null,
    @SerialName("changes"             ) val changes: PasswordChanges = PasswordChanges(false)
)

@Serializable
data class PasswordChanges(
    @SerialName("password"             ) val password: Boolean
)
