/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.auth.login

import androidclient.feature.auth.generated.resources.Res
import androidclient.feature.auth.generated.resources.feature_auth_error_login_failed
import androidclient.feature.auth.generated.resources.feature_auth_error_password_length
import androidclient.feature.auth.generated.resources.feature_auth_error_username_length
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.mifos.core.common.utils.DataState
import com.mifos.core.datastore.UserPreferencesRepository
import com.mifos.core.domain.useCases.login.LoginUseCase
import com.mifos.core.domain.useCases.PasswordValidationUseCase
import com.mifos.core.domain.useCases.UsernameValidationUseCase
import com.mifos.core.domain.useCases.login.RequestOtpUseCase
import com.mifos.core.domain.useCases.login.ValidateOtpUseCase
import com.mifos.core.model.objects.users.User
import com.mifos.core.network.model.OtpDeliveryResponse
import com.mifos.core.network.model.PostAuthenticationResponse
import com.mifos.core.network.model.TwoFactorTokenResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Created by Aditya Gupta on 06/08/23.
 */

class LoginViewModel(
    private val prefManager: UserPreferencesRepository,
    private val usernameValidationUseCase: UsernameValidationUseCase,
    private val passwordValidationUseCase: PasswordValidationUseCase,
    private val loginUseCase: LoginUseCase,
    private val requestOtpUseCase: RequestOtpUseCase,       //  NEW
    private val validateOtpUseCase: ValidateOtpUseCase,     //  NEW
) : ViewModel() {

    private val _loginUiState = MutableStateFlow<LoginUiState>(LoginUiState.Empty)
    val loginUiState = _loginUiState.asStateFlow()

    //  Store base token temporarily for OTP flow
    private var _baseToken: String = ""
    private var _username: String = ""
    private var _password: String = ""

    // Store Full Login Response for Use after OTP.
    private var _loginResponse: PostAuthenticationResponse? = null

    private val passcode: StateFlow<String?> = prefManager.settingsInfo
        .map { it.passcode }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )
    // Step 1: Validate User Credentials.
    suspend fun validateUserInputs(username: String, password: String) {
        val usernameValidationResult = usernameValidationUseCase(username)
        val passwordValidationResult = passwordValidationUseCase(password)

        val hasError =
            listOf(usernameValidationResult, passwordValidationResult).any { !it.success }

        if (hasError) {
            _loginUiState.value = LoginUiState.ShowValidationError(
                Res.string.feature_auth_error_username_length,
                Res.string.feature_auth_error_password_length,
            )
            return
        }

        viewModelScope.launch {
            _username = username.trim()
            _password = password.trim()

            login(username, password)
        }
    }

    // Step 2: Login
    private fun login(username: String, password: String) {
        viewModelScope.launch {
            loginUseCase(username, password).collect { result ->
                when (result) {
                    is DataState.Error -> {
                        _loginUiState.value =
                            LoginUiState.ShowError(Res.string.feature_auth_error_login_failed)
                        //Logger.d("@@@", Throwable("login: ${result.data}"))
                    }

                    is DataState.Loading -> {
                        _loginUiState.value = LoginUiState.ShowProgress
                    }

                    is DataState.Success -> {
                        if (result.data.authenticated == true) {

                            //  Store full response before OTP flow
                            _loginResponse = result.data
                            //  Safe null check — defaults to false if field missing
                            val requires2FA = result.data.isTwoFactorAuthenticationRequired ?: false

                            if (requires2FA) {
                                val rawToken = result.data.base64EncodedAuthenticationKey.orEmpty()

                                //  Check if token already has "Basic " prefix
                                _baseToken = if (rawToken.startsWith("Basic ")) {
                                    rawToken.removePrefix("Basic ")  // ← store WITHOUT "Basic "
                                } else {
                                    rawToken                          // ← already clean
                                }

                                Logger.d("@@@", Throwable("baseToken = $_baseToken"))
                                requestOtp(_baseToken, username)
                            }
                            else {
                                // 2FA not required → go directly home
                                onLoginSuccessful(result.data, _username, _password)
                            }
                        } else {
                                LoginUiState.ShowError(Res.string.feature_auth_error_login_failed)
                        }
                    }
/*
                    is DataState.Success -> {
                        if (result.data.authenticated == true) {
                            onLoginSuccessful(result.data, username, password)
                        } else {
                            _loginUiState.value =
                                LoginUiState.ShowError(Res.string.feature_auth_error_login_failed)

                            Logger.d("@@@", Throwable("login: ${result.data}"))
                        }
                    }
*/
                }
            }
        }
    }

    // Login Successful (No 2 FA)
    private fun onLoginSuccessful(
        user: PostAuthenticationResponse,
        username: String,
        password: String,
    ) {
        viewModelScope.launch {
            prefManager.updateUser(
                User(
                    username = username,
                    password = password,
                    userId = user.userId!!.toLong(),
                    base64EncodedAuthenticationKey = user.base64EncodedAuthenticationKey,
                    isAuthenticated = user.authenticated ?: false,
                    officeId = user.officeId!!,
                    officeName = user.officeName,
                    permissions = user.permissions!!,
                ),
            )
        }
        Logger.d("@@@", Throwable("PreffT: ${prefManager.token} PreffTwoFact:${prefManager.twoFactorToken}"))

        _loginUiState.value = LoginUiState.HomeActivityIntent

//        if (passcode.value != null) {
//        TODO() navigate to passcode screen
//        } else {
//        TODO() navigate to home screen
//        }
    }


    //  Step 3: Request Otp method
    private fun requestOtp(baseToken: String, username: String) {
        viewModelScope.launch {
            requestOtpUseCase.invoke(baseToken).collect { result ->
                when (result) {
                    is DataState.Loading -> {
                        _loginUiState.value = LoginUiState.SendingOtp
                    }
                    is DataState.Error -> {
                        _loginUiState.value =
                            LoginUiState.ShowError(Res.string.feature_auth_error_login_failed)
                    }
                    is DataState.Success -> {
                        //  Trigger OTP dialog
                        _loginUiState.value = LoginUiState.OtpRequired(
                            baseToken = baseToken,
                            userEmail = maskEmail(result.data.deliveryMethod?.target ?: ""),
                        )
                    }
                }
            }
        }
    }

    // ─── Step 4: Validate OTP ─────────────────────────────────────
    fun validateOtp(otpToken: String) {
        viewModelScope.launch {
            validateOtpUseCase.invoke(
                baseToken = _baseToken,
                otpToken = otpToken,
            ).collect { result ->
                when (result) {
                    is DataState.Loading -> {
                        _loginUiState.value = LoginUiState.ValidatingOtp
                    }

                    is DataState.Error -> {
                        _loginUiState.value = LoginUiState.OtpError(
                            message = "Invalid or expired OTP. Please try again.",
                        )
                    }

                    is DataState.Success -> {
                        val twoFactorToken = result.data.token
                        val validTo = result.data.validTo

                        //  Token exists and not expired
                        if (!twoFactorToken.isNullOrEmpty()) {
                            onLoginSuccessful2FA(
                                username = _username,
                                password = _password,
                                otpResponse = result.data,
                            )
                        } else {
                            _loginUiState.value = LoginUiState.OtpError(
                                message = "Invalid OTP. Please check your email.",
                            )
                        }
                    }
                }
            }
        }
    }

    // Step 5: "Resend" method
    fun resendOtp() {
        viewModelScope.launch {
            requestOtp(_baseToken, _username)
        }
    }

    //  Add mask email helper
    private fun maskEmail(username: String): String {
        return try {
            if (username.contains("@")) {
                val atIndex = username.indexOf('@')
                val local = username.substring(0, atIndex)
                val domain = username.substring(atIndex)
                val masked = local.first() +
                        "*".repeat(local.length - 2) +
                        local.last()
                "$masked$domain"
            } else {
                if (username.length <= 2) username
                else username.first() +
                        "*".repeat(username.length - 2) +
                        username.last()
            }
        } catch (e: Exception) {
            username
        }
    }

    //  Add 2FA successful login
    // Updated onLoginSuccessful2FA
    private fun onLoginSuccessful2FA(
        username: String,
        password: String,
        otpResponse: TwoFactorTokenResponse,
    ) {
        println(otpResponse)
        Logger.d("otpResponse", Throwable("otpResponse: $otpResponse"))
        viewModelScope.launch {
            //  Use stored _loginResponse to get all user fields
            val loginResponse = _loginResponse
            if (loginResponse != null) {
                prefManager.updateUser(
                    User(
                        username = username,
                        password = password,
                        //  All fields from login response
                        userId = loginResponse.userId?.toLong() ?: 0L,
                        base64EncodedAuthenticationKey = otpResponse.token,
                        isAuthenticated = loginResponse.authenticated ?: false,
                        officeId = loginResponse.officeId ?: 0L,
                        officeName = loginResponse.officeName,
                        permissions = loginResponse.permissions ?: emptyList(),
                        //  Plus 2FA token
                        twoFactorToken = otpResponse.token,
                    ),
                )
            } else {
                //  Fallback — should never happen but handle safely
                prefManager.updateUser(
                    User(
                        username = username,
                        password = password,
                        twoFactorToken = otpResponse.token,
                        isAuthenticated = true,
                    ),
                )
            }

        }
        //  Navigate to Home
        _loginUiState.value = LoginUiState.HomeActivityIntent
    }
}
