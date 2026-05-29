package com.mifos.feature.auth.data

import com.mifos.core.datastore.UserPreferencesRepository
import com.mifos.feature.auth.domain.LogoutRepository

class LogoutRepositoryImpl(
    //private val authApi: AuthApi,
    private val userPreferencesRepository: UserPreferencesRepository
) : LogoutRepository {

    override suspend fun logout(): Result<Unit> {
        return try {
            // 1️⃣ Backend logout
            //authApi.logout()

            // 2️⃣ Clear local session/token
            //userPreferencesRepository.getServerConfig.value
            userPreferencesRepository.logOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
