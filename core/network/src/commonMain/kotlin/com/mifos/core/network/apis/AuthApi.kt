package com.mifos.core.network.apis

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST

interface AuthApi {
    @POST("authentication")
    suspend fun login(
        @Body body: Map<String, String>
    )
    /* ❗ Problem 1: Side effects (VERY IMPORTANT)

Login API may:
Generate token
Update session
Affect auth state

👉 You are calling it just for validation ❌*/
}