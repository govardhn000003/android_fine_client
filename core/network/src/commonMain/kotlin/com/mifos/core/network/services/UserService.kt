package com.mifos.core.network.services

import com.mifos.core.network.apis.AuthApi
import com.mifos.core.network.apis.UsersApi
class UserService(
    private val usersApi: UsersApi,
    private val authApi: AuthApi
) {

    suspend fun validateOldPassword(
        username: String,
        oldPassword: String
    ): Boolean {
        return try {
            authApi.login(
                mapOf(
                    "username" to username,
                    "password" to oldPassword
                )
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updatePassword(
        userId: Long,
        newPassword: String
    ) {
        usersApi.updatePassword(
            userId,
            mapOf(
                "password" to newPassword,
                "repeatPassword" to newPassword
            )
        )
    }
}