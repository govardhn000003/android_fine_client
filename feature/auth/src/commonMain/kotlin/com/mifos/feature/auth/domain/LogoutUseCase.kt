package com.mifos.feature.auth.domain

class LogoutUseCase(private val repository: LogoutRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.logout()
    }
}