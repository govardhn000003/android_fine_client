package com.mifos.core.network.apis

import com.mifos.core.model.objects.settings.PasswordChangeResponse
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import io.ktor.http.cio.Response

interface UsersApi {

    @PUT("users/{userId}")
    suspend fun updatePassword(
        @Path("userId") userId: Long,
        @Body body: Map<String, String>
    ):PasswordChangeResponse

    @POST("authentication")
    suspend fun validateOldPassword(
        @Body body: Map<String, String>
    )
}