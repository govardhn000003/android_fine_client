/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.settings.settings

import androidclient.feature.settings.generated.resources.Res
import androidclient.feature.settings.generated.resources.feature_settings_change_passcode
import androidclient.feature.settings.generated.resources.feature_settings_change_passcode_desc
import androidclient.feature.settings.generated.resources.feature_settings_instance_url
import androidclient.feature.settings.generated.resources.feature_settings_instance_url_desc
import androidclient.feature.settings.generated.resources.feature_settings_language
import androidclient.feature.settings.generated.resources.feature_settings_language_desc
import androidclient.feature.settings.generated.resources.feature_settings_server_config
import androidclient.feature.settings.generated.resources.feature_settings_server_config_desc
import androidclient.feature.settings.generated.resources.feature_settings_sync_survey
import androidclient.feature.settings.generated.resources.feature_settings_sync_survey_desc
import androidclient.feature.settings.generated.resources.feature_settings_theme
import androidclient.feature.settings.generated.resources.feature_settings_theme_desc
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.network.HttpException
import com.mifos.core.common.enums.MifosAppLanguage
import com.mifos.core.common.utils.DataState
import com.mifos.core.datastore.UserPreferencesRepository
import com.mifos.core.datastore.model.AppTheme
import com.mifos.core.datastore.model.DarkThemeConfig
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.domain.useCases.login.LoginUseCase
import com.mifos.core.model.objects.LanguageConfig
import com.mifos.core.network.DataManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

class SettingsViewModel(
    private val prefManager: UserPreferencesRepository,
    private val dataManager: DataManager,
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events = _events.asSharedFlow()

    /*private val _loginUiState = MutableStateFlow<SettingUi>(SettingUi.Empty)
    val loginUiState = _loginUiState.asStateFlow()
*/
    // ✅ Separate mutable state for transient UI flags
    private val _transientState = MutableStateFlow(TransientUiState())

    // Combine in View-Model to pass State.
    val uiState: StateFlow<SettingsUiState> = combine(
        prefManager.settingsInfo,
        _transientState,
    ) { settings, transient ->
        SettingsUiState(
            tenant = settings.tenant,
            baseUrl = settings.baseUrl,
            passcode = settings.passcode ?: "",
            theme = when (settings.appTheme) {
                DarkThemeConfig.LIGHT -> AppTheme.LIGHT
                DarkThemeConfig.DARK -> AppTheme.DARK
                else -> AppTheme.SYSTEM
            },
            language = settings.language,
            passwordChangeState = transient.passwordChangeState,  // ✅
            showSuccessDialog = transient.showSuccessDialog,
            showPasswordDialog = transient.showPasswordDialog,
            base64EncodedAuthenticationKey = transient.base64EncodedAuthenticationKey
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState.DEFAULT)


    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            prefManager.updateTheme(
                when (theme) {
                    AppTheme.LIGHT -> DarkThemeConfig.LIGHT
                    AppTheme.DARK -> DarkThemeConfig.DARK
                    AppTheme.SYSTEM -> DarkThemeConfig.FOLLOW_SYSTEM
                },
            )
        }
    }

    fun updateLanguage(language: String): Boolean {
        return (language == MifosAppLanguage.SYSTEM_LANGUAGE.code)
    }

    fun tryUpdatingEndpoint(selectedBaseUrl: String, selectedTenant: String): Boolean {
        val isEndpointUpdated =
            !(uiState.value.baseUrl == selectedBaseUrl && uiState.value.tenant == selectedTenant)
        if (isEndpointUpdated) {
            viewModelScope.launch {
                prefManager.updateSettings(
                    prefManager.settingsInfo.first().copy(
                        baseUrl = selectedBaseUrl,
                        tenant = selectedTenant,
                    ),
                )
            }
        }
        return isEndpointUpdated
    }


    fun changeLoginPassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            // Change the Previous State, for Each Attempt.
            _transientState.update {
                it.copy(
                    passwordChangeState = PasswordChangeState.Loading,
                )
            }

            try {
                val user = prefManager.userData.first()
                val userId = user.userId
                val username = user.username

                if (username.isNullOrEmpty()) {
                    _events.emit(SettingsEvent.ShowToast("Session expired. Please login again."))
                    _transientState.update { it.copy(isChangingPassword = false) }
                    return@launch
                }

                // ✅ STEP 1 — Validate old password using loginUseCase (same as LoginViewModel)
                // ✅ Validate old password via loginUseCase
                var isOldPasswordValid = false
                var freshAuthKey: String? = null
                loginUseCase(username, oldPassword).collect { result ->
                    when (result) {
                        is DataState.Loading -> { /* already loading */
                        }

                        is DataState.Success -> {
                            isOldPasswordValid = result.data.authenticated == true
                            freshAuthKey = result.data.base64EncodedAuthenticationKey

                        }

                        is DataState.Error -> {
                            isOldPasswordValid = false
                        }
                    }
                }

                if (!isOldPasswordValid) {
                    // ✅ Wrong password → Error state, dialog stays open
                    _transientState.update {
                        it.copy(
                            passwordChangeState = PasswordChangeState.Error(
                                oldPasswordError = "Current password is incorrect.",
                            ),
                        )
                    }
                    return@launch
                }

                //  Call change password API
                try {
                    val response = dataManager.changePassword(userId, newPassword)

                    if (response.changes.password) {
                        _transientState.update {
                            it.copy(
                                passwordChangeState = PasswordChangeState.Success,
                                showSuccessDialog = true,
                                showPasswordDialog = false,
                            )
                        }
                        _events.emit(SettingsEvent.PasswordChangedSuccess)
                            // Update the USER.
                        prefManager.logOut()
                        //prefManager.updateUser(user.copy(password = newPassword,base64EncodedAuthenticationKey = freshAuthKey ))

                    } else {
                        //  Revert auth key back to original if change failed
                        prefManager.updateUser(user)

                        _transientState.update {
                            it.copy(
                                passwordChangeState = PasswordChangeState.Error(
                                    generalError = "Password update was not applied. Try again.",
                                ),
                            )
                        }
                    }

                } catch (e: HttpException) {
                    val code = e.response.code
                    val msg = when (code) {
                        401 -> "Unauthorized. Session may have expired."
                        404 -> "User not found. Please re-login."
                        500 -> "Server error. Try again later."
                        else -> "Request failed ($code)"
                    }
                    _transientState.update {
                        it.copy(
                            passwordChangeState = PasswordChangeState.Error(generalError = msg),
                        )
                    }
                    _events.emit(SettingsEvent.PasswordChangeFailed(code = code, message = msg))

                } catch (e: Exception) {
                    _transientState.update {
                        it.copy(
                            passwordChangeState = PasswordChangeState.Error(
                                generalError = e.message ?: "Password change failed",
                            ),
                        )
                    }
                    _events.emit(
                        SettingsEvent.PasswordChangeFailed(code = -1, message = e.message ?: ""),
                    )
                }
            } catch (e: Exception) {
                _events.emit(SettingsEvent.ShowToast(message = e.toString()))
            }
        }
    }


    fun clearSuccessDialog() {
        _transientState.update { it.copy(showSuccessDialog = false,passwordChangeState = PasswordChangeState.Idle) }
    }

    //  Call this when dialog is dismissed to reset errors
    fun clearPasswordErrors() {
        _transientState.update {
            it.copy(passwordChangeState = PasswordChangeState.Idle)  //  resets to Idle
        }
    }

// ... updateTheme, updateLanguage, tryUpdatingEndpoint unchanged
}

//  Separate class for transient flags — keeps prefManager flow clean
data class TransientUiState(
    val isChangingPassword: Boolean = false,
    val passwordChangeState: PasswordChangeState = PasswordChangeState.Idle,
    val showSuccessDialog: Boolean = false,
    val showPasswordDialog: Boolean = false,
    var base64EncodedAuthenticationKey:String = ""
)

sealed interface SettingsEvent {
    data class ShowToast(val message: String) : SettingsEvent
    data object PasswordChangedSuccess : SettingsEvent
    data class PasswordChangeFailed(val code: Int, val message: String) : SettingsEvent
}

data class SettingsUiState(
    val tenant: String,
    val baseUrl: String,
    val passcode: String,
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: LanguageConfig = LanguageConfig.DEFAULT,
    val passwordChangeState: PasswordChangeState = PasswordChangeState.Idle,
    var showSuccessDialog: Boolean = false,
    var showPasswordDialog: Boolean = false,
    var base64EncodedAuthenticationKey: String = ""

    ) {
    // ✅ Convenience helpers for the UI
    val isChangingPassword get() = passwordChangeState is PasswordChangeState.Loading
    val oldPasswordError get() = (passwordChangeState as? PasswordChangeState.Error)?.oldPasswordError
    val generalError get() = (passwordChangeState as? PasswordChangeState.Error)?.generalError

    companion object {
        val DEFAULT = SettingsUiState(
            tenant = "",
            baseUrl = "",
            passcode = "",
        )
    }
}

sealed interface PasswordChangeState {
    data object Idle : PasswordChangeState
    data object Loading : PasswordChangeState
    data class Error(
        val oldPasswordError: String? = null,
        val generalError: String? = null,
    ) : PasswordChangeState

    data object Success : PasswordChangeState
}

enum class SettingsCardItem(
    val title: StringResource,
    val details: StringResource,
    val icon: ImageVector?,
) {
    SYNC_SURVEY(
        title = Res.string.feature_settings_sync_survey,
        details = Res.string.feature_settings_sync_survey_desc,
        icon = MifosIcons.Sync,
    ),
    LANGUAGE(
        title = Res.string.feature_settings_language,
        details = Res.string.feature_settings_language_desc,
        icon = MifosIcons.Language,
    ),
    THEME(
        title = Res.string.feature_settings_theme,
        details = Res.string.feature_settings_theme_desc,
        icon = MifosIcons.Theme,
    ),
    PASSCODE(
        title = Res.string.feature_settings_change_passcode,
        details = Res.string.feature_settings_change_passcode_desc,
        icon = MifosIcons.Password,
    ),
    ENDPOINT(
        title = Res.string.feature_settings_instance_url,
        details = Res.string.feature_settings_instance_url_desc,
        icon = MifosIcons.AddLink,
    ),
    SERVER_CONFIG(
        title = Res.string.feature_settings_server_config,
        details = Res.string.feature_settings_server_config_desc,
        icon = MifosIcons.Update,
    ),
}


/*
class SettingsViewModel(
    private val prefManager: UserPreferencesRepository,
    private val dataManager: DataManager,   //  ADD THIS
) : ViewModel() {

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events = _events.asSharedFlow()
    private val _uiState = MutableStateFlow(SettingsUiState.DEFAULT)

    */
/*private val _loginUiState = MutableStateFlow<LoginUiStateChange>(LoginUiStateChange.Empty)
    val loginUiState = _loginUiState.asStateFlow()
*//*


    val uiState: StateFlow<SettingsUiState> = prefManager
        .settingsInfo
        .map { settings ->
            SettingsUiState(
                tenant = settings.tenant,
                baseUrl = settings.baseUrl,
                passcode = settings.passcode ?: "",
                theme = when (settings.appTheme) {
                    DarkThemeConfig.LIGHT -> AppTheme.LIGHT
                    DarkThemeConfig.DARK -> AppTheme.DARK
                    else -> AppTheme.SYSTEM
                },
                language = settings.language,
            )
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState.DEFAULT)

    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            prefManager.updateTheme(
                when (theme) {
                    AppTheme.LIGHT -> DarkThemeConfig.LIGHT
                    AppTheme.DARK -> DarkThemeConfig.DARK
                    AppTheme.SYSTEM -> DarkThemeConfig.FOLLOW_SYSTEM
                },
            )
        }
    }

    fun updateLanguage(language: String): Boolean {
        return (language == MifosAppLanguage.SYSTEM_LANGUAGE.code)
    }

    fun tryUpdatingEndpoint(selectedBaseUrl: String, selectedTenant: String): Boolean {
        val isEndpointUpdated =
            !(uiState.value.baseUrl == selectedBaseUrl && uiState.value.tenant == selectedTenant)
        if (isEndpointUpdated) {
            viewModelScope.launch {
                prefManager.updateSettings(
                    prefManager.settingsInfo.first().copy(
                        baseUrl = selectedBaseUrl,
                        tenant = selectedTenant,
                    ),
                )
            }
        }
        return isEndpointUpdated
    }


    fun changeLoginPassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {

            _uiState.update { it.copy(isChangingPassword = true) }

            try {
                val user = prefManager.userData.first()

                val userId = user.userId
                val username = user.username

                if (username.isNullOrEmpty()) {
                    _events.emit(SettingsEvent.ShowToast("Session expired. Login again."))
                    _uiState.update { it.copy(isChangingPassword = false) }
                    return@launch
                }

                val isValid = dataManager.validateOldPassword(username, oldPassword)

                if (!isValid) {
                    _events.emit(SettingsEvent.ShowToast("Current password is incorrect"))
                    _uiState.update { it.copy(isChangingPassword = false) }
                    return@launch
                }

                //  KEY LINE (no response handling needed)
                dataManager.changePassword(userId, newPassword)

                //  SUCCESS
                _uiState.update {
                    it.copy(
                        isChangingPassword = false,
                        showSuccessDialog = true,
                        showPasswordDialog = false
                    )
                }

                _events.emit(SettingsEvent.PasswordChangedSuccess)

            } catch (e: Exception) {
                _uiState.update { it.copy(isChangingPassword = false) }

                _events.emit(
                    SettingsEvent.ShowToast(
                        e.message ?: "Password change failed"
                    )
                )
            }
        }
    }

    fun showPasswordSuccessDialog() {
        _uiState.update { it.copy(showSuccessDialog = true) }
    }

    fun clearSuccessDialog() {
        _uiState.update { it.copy(showSuccessDialog = false) }
    }

    fun clearChangePasswordDialog() {
        _uiState.update { it.copy(showPasswordDialog = false) }
    }

    fun showChangePasswordDialog() {
        _uiState.update { it.copy(showPasswordDialog = true) }
    }


}

enum class SettingsCardItem(
    val title: StringResource,
    val details: StringResource,
    val icon: ImageVector?,
) {
    SYNC_SURVEY(
        title = Res.string.feature_settings_sync_survey,
        details = Res.string.feature_settings_sync_survey_desc,
        icon = MifosIcons.Sync,
    ),
    LANGUAGE(
        title = Res.string.feature_settings_language,
        details = Res.string.feature_settings_language_desc,
        icon = MifosIcons.Language,
    ),
    THEME(
        title = Res.string.feature_settings_theme,
        details = Res.string.feature_settings_theme_desc,
        icon = MifosIcons.Theme,
    ),
    PASSCODE(
        title = Res.string.feature_settings_change_passcode,
        details = Res.string.feature_settings_change_passcode_desc,
        icon = MifosIcons.Password,
    ),
    ENDPOINT(
        title = Res.string.feature_settings_instance_url,
        details = Res.string.feature_settings_instance_url_desc,
        icon = MifosIcons.AddLink,
    ),
    SERVER_CONFIG(
        title = Res.string.feature_settings_server_config,
        details = Res.string.feature_settings_server_config_desc,
        icon = MifosIcons.Update,
    ),
}

data class SettingsUiState(
    val tenant: String,
    val baseUrl: String,
    val passcode: String,
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: LanguageConfig = LanguageConfig.DEFAULT,
    val isChangingPassword: Boolean = false,
    var showSuccessDialog: Boolean = false,
    var showPasswordDialog: Boolean = false
) {
    companion object {
        val DEFAULT = SettingsUiState(
            tenant = "",
            baseUrl = "",
            passcode = ""
        )
    }
}

sealed interface SettingsEvent {
    data class ShowToast(val message: String) : SettingsEvent
    data object PasswordChangedSuccess : SettingsEvent
}
*/

