package com.mifos.feature.auth.domain

interface LogoutRepository {
    suspend fun logout(): Result<Unit>
}