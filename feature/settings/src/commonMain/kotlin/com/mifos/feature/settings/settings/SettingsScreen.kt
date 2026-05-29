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
import androidclient.feature.settings.generated.resources.feature_settings
import androidclient.feature.settings.generated.resources.feature_settings_change_app_theme
import androidclient.feature.settings.generated.resources.feature_settings_choose_language
import androidclient.feature.settings.generated.resources.feature_settings_languages
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import co.touchlab.kermit.Logger
import com.mifos.core.common.enums.MifosAppLanguage
import com.mifos.core.datastore.model.AppTheme
import com.mifos.core.designsystem.component.MifosRadioButtonDialog
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.component.UpdateEndpointDialogScreen
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.ui.components.MifosProgressIndicator
import com.mifos.core.ui.util.DevicePreview
import com.mifos.core.ui.util.EventsEffect
import com.mifos.feature.settings.syncSurvey.SyncSurveysDialog
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SettingsScreenRoute(
    onBackPressed: () -> Unit,
    navigateToLoginScreen: () -> Unit,
    //changePasscode: (String) -> Unit,
    onClickUpdateConfig: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var snackbarHostState by remember { mutableStateOf(SnackbarHostState()) }

    var showPasscodeDialog by rememberSaveable { mutableStateOf(false) }

    EventsEffect(viewModel.events) { event ->
        when (event) {
            is SettingsEvent.ShowToast -> {
                snackbarHostState.showSnackbar(event.message)
            }

            SettingsEvent.PasswordChangedSuccess -> {
                showPasscodeDialog = false   // ✅ Only close on real success
                snackbarHostState.showSnackbar("Password changed successfully ✓")
            }

            is SettingsEvent.PasswordChangeFailed -> {
                // ✅ Do NOT close dialog — error shown inside it via uiState
                // Optionally log or handle navigation for 401
            }
        }
    }

    SettingsScreen(
        onBackPressed = onBackPressed,
        state = uiState,
        snackbarHostState = snackbarHostState,

        //  UI actions
        onOpenPasswordDialog = { showPasscodeDialog = true },
        onDismissPasswordDialog = { showPasscodeDialog = false },
        changePassword = { old, new ->
            viewModel.changeLoginPassword(old, new)
        },

        handleEndpointUpdate = { baseURL, tenant ->
            if (viewModel.tryUpdatingEndpoint(
                    selectedBaseUrl = baseURL,
                    selectedTenant = tenant,
                )
            ) {
                navigateToLoginScreen()
            }
        },
        updateTheme = {
            viewModel.updateTheme(it)
        },
        updateLanguage = {
            val isSystemLanguage = viewModel.updateLanguage(it.code)
            updateLanguageLocale(
                language = it.code,
                isSystemLanguage = isSystemLanguage,
            )
        },
        onClickUpdateConfig = onClickUpdateConfig,
        onClearSuccess = {
            viewModel.clearSuccessDialog()
        },
    )

    //  PASSWORD INPUT DIALOG (UI state)
    if (showPasscodeDialog) {
        ChangePasswordDialog(
            state = uiState,
            onDismiss = { showPasscodeDialog = false },
            onClearErrors = { viewModel.clearPasswordErrors() },
            onSubmit = { old, new ->
                viewModel.changeLoginPassword(old, new)
            },
        )
    }

    //  SUCCESS DIALOG (ViewModel state)
    /*if (uiState.showSuccessDialog) {
        // Dismiss the previous Dialog.
        //showPasscodeDialog = false

        AlertDialog(
            onDismissRequest = { viewModel.clearSuccessDialog() },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,   // ✅ center button
                ) {
                    TextButton(
                        onClick = {
                            viewModel.clearSuccessDialog()
                        },
                    ) {
                        Text("OK")
                    }
                }
            },
            title = {
                Text(
                    "Success",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            },
            text = {
                Text(
                    "Password changed successfully", modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            },
        )
    }*/

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    onBackPressed: () -> Unit,
    snackbarHostState: SnackbarHostState,

    onOpenPasswordDialog: () -> Unit,
    onDismissPasswordDialog: () -> Unit,

    changePassword: (String, String) -> Unit,
    onClearSuccess: () -> Unit,  //(String) -> Unit,  Ex:for passing Values to the method,
    // And Setting Call Back Function as Method Param.
    onClickUpdateConfig: () -> Unit,
    handleEndpointUpdate: (baseURL: String, tenant: String) -> Unit,
    updateTheme: (theme: AppTheme) -> Unit,
    updateLanguage: (language: MifosAppLanguage) -> Unit,
) {

    var showLanguageUpdateDialog by rememberSaveable { mutableStateOf(false) }
    var showEndpointUpdateDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeUpdateDialog by rememberSaveable { mutableStateOf(false) }
    var showSyncSurveyDialog by rememberSaveable { mutableStateOf(false) }


    /*var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
*/

    //var errorMessage by remember { mutableStateOf<String?>(null) }

    MifosScaffold(
        onBackPressed = onBackPressed,
        snackbarHostState = snackbarHostState,
        title = stringResource(resource = Res.string.feature_settings),
    ) { paddingValues ->
        Column(
            Modifier.padding(paddingValues),
        ) {
            SettingsCards(
                settingsCardClicked = { item ->
                    when (item) {
                        SettingsCardItem.SYNC_SURVEY -> showSyncSurveyDialog = true

                        SettingsCardItem.LANGUAGE -> showLanguageUpdateDialog = true

                        SettingsCardItem.THEME -> showThemeUpdateDialog = true

                        SettingsCardItem.PASSCODE -> {
                            onOpenPasswordDialog()
                            //changePasscode()
                        }

                        SettingsCardItem.ENDPOINT -> showEndpointUpdateDialog = true

                        SettingsCardItem.SERVER_CONFIG -> onClickUpdateConfig()
                    }
                },
            )
        }
    }


    //  PASSWORD DIALOG


    //  SUCCESS DIALOG (FINAL CORRECT PLACE)

    /*if (state.showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearSuccessDialog()
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearSuccessDialog()
                }) {
                    Text("OK")
                }
            },
            title = { Text("Success") },
            text = { Text("Password changed successfully") }
        )
    }*/

    /*
        successMessage?.let { message ->
            showPasscodeDialog = false

            AlertDialog(
                onDismissRequest = { onSuccessHandled() },
                confirmButton = {
                    TextButton(onClick = { onSuccessHandled()
                    //AlertDialog
                    }) {
                        Text("OK")
                    }
                },
                title = { Text("Success") },
                text = { Text(message) },
            )
        }
    */

    if (showSyncSurveyDialog) {
        SyncSurveysDialog(
            closeDialog = {
                showSyncSurveyDialog = false
            },
        )
    }

    if (showLanguageUpdateDialog) {
        MifosRadioButtonDialog(
            title = stringResource(Res.string.feature_settings_choose_language),
            items = stringArrayResource(Res.array.feature_settings_languages).toTypedArray(),
            selectItem = { _, index -> updateLanguage(MifosAppLanguage.entries[index]) },
            onDismissRequest = { showLanguageUpdateDialog = false },
            selectedItem = state.language.languageName,
        )
    }

    if (showThemeUpdateDialog) {
        MifosRadioButtonDialog(
            title = stringResource(Res.string.feature_settings_change_app_theme),
            items = AppTheme.entries.map { it.themeName }.toTypedArray(),
            selectItem = { _, index -> updateTheme(AppTheme.entries[index]) },
            onDismissRequest = { showThemeUpdateDialog = false },
            selectedItem = state.theme.themeName,
        )
    }

    if (showEndpointUpdateDialog) {
        UpdateEndpointDialogScreen(
            initialBaseURL = state.baseUrl,
            initialTenant = state.tenant,
            onDismissRequest = { showEndpointUpdateDialog = false },
            handleEndpointUpdate = { url, tenant ->
                handleEndpointUpdate(url, tenant)
                showEndpointUpdateDialog = false
            },
        )
    }
}

@Composable
private fun SettingsCards(
    settingsCardClicked: (SettingsCardItem) -> Unit,
) {
    LazyColumn {
        items(SettingsCardItem.entries) { card ->
            SettingsCardItem(
                title = card.title,
                details = card.details,
                icon = card.icon,
                onclick = {
                    settingsCardClicked(card)
                },
            )
        }
    }
}

@Composable
private fun SettingsCardItem(
    title: StringResource,
    details: StringResource,
    icon: ImageVector?,
    onclick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(0.dp),
        onClick = { onclick.invoke() },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 16.dp),
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.weight(0.2f),
                )
            }
            if (icon == null) {
                Spacer(modifier = Modifier.weight(0.2f))
            }
            Column(
                modifier = Modifier.weight(0.8f),
            ) {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    modifier = Modifier.padding(end = 16.dp),
                    text = stringResource(details),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

private fun updateLanguageLocale(language: String, isSystemLanguage: Boolean) {
    Logger.d { "updateLanguageLocale: $language" }
//    if (isSystemLanguage) {
//        LanguageHelper.setLocale(context, language)
//    } else {
//        val systemLanguageCode = Locale.getDefault().language
//        if (MifosAppLanguage.entries.find { it.code == systemLanguageCode } == null) {
//            LanguageHelper.setLocale(context, MifosAppLanguage.ENGLISH.code)
//        } else {
//            LanguageHelper.setLocale(context, language)
//        }
//    }
}

@Composable
fun ChangePasswordDialog(
    state: SettingsUiState,
    onDismiss: () -> Unit,
    onClearErrors: () -> Unit,
    onSubmit: (String, String) -> Unit,
) {
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var oldPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { onClearErrors(); onDismiss() },
        confirmButton = {
            TextButton(
                onClick = {
                    if (oldPassword.isEmpty()) {
                        localError = "Current Password cannot be empty"
                        return@TextButton
                    }
                    if (/*oldPassword.isEmpty() ||*/ newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        localError = "All fields are required"
                        return@TextButton
                    }

                    if (newPassword != confirmPassword) {
                        localError = "Passwords do not match"
                        return@TextButton
                    }
                    localError = null
                    onSubmit(oldPassword, newPassword)
                },
                // ✅ Disable buttons while loading
                enabled = !state.isChangingPassword,
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(
                onClick = { onClearErrors(); onDismiss() },
                enabled = !state.isChangingPassword,
            ) { Text("Cancel") }
        },
        title = { Text("Change Password") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {  //  centers all children)
                if (state.isChangingPassword) {
                    //  Loading state — show only spinner, hide fields
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 4.dp,
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Changing password...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))

                } else {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = oldPassword,
                        onValueChange = { oldPassword = it; localError = null },
                        label = { Text("Current Password") },
                        isError = state.oldPasswordError != null,
                        enabled = !state.isChangingPassword,
                        supportingText = {
                            state.oldPasswordError?.let {
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        },
                    )

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = newPassword,
                        onValueChange = { newPassword = it; localError = null },
                        label = { Text("New Password") },
                        visualTransformation = if (newPasswordVisible)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        enabled = !state.isChangingPassword,
                        trailingIcon = {
                            IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                Icon(
                                    imageVector = if (newPasswordVisible)
                                        MifosIcons.Visibility else MifosIcons.VisibilityOff,
                                    contentDescription = null,
                                )
                            }
                        },
                    )

                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; localError = null },
                        label = { Text("Confirm Password") },
                        visualTransformation = if (confirmPasswordVisible)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        enabled = !state.isChangingPassword,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    confirmPasswordVisible = !confirmPasswordVisible
                                },
                            ) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible)
                                        MifosIcons.Visibility else MifosIcons.VisibilityOff,
                                    contentDescription = null,
                                )
                            }
                        },
                    )

                    // Local validation error
                    localError?.let {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    // Server error (401, 500 etc.)
                    state.generalError?.let {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                //  No loading inside dialog — shown as full-screen overlay instead
            }
        },
    )
}

@Composable
fun RestartCountdownSnackbar(
    seconds: Int,
    snackbarHostState: SnackbarHostState,
) {
    var secondsRemaining by remember { mutableStateOf(seconds) }

    LaunchedEffect(Unit) {
        while (secondsRemaining > 0) {
            snackbarHostState.showSnackbar(
                message = "Restarting in $secondsRemaining seconds...",
                withDismissAction = false,
                duration = SnackbarDuration.Short,
            )
            delay(1000)
            secondsRemaining--
        }
    }
}


@Composable
@DevicePreview
private fun PreviewSettingsScreen() {
    val snackbarHostState = remember { SnackbarHostState() }

    SettingsScreen(
        onBackPressed = {},
        snackbarHostState = snackbarHostState,
        state = SettingsUiState.DEFAULT,
        // ✅ REQUIRED params (new ones)
        onOpenPasswordDialog = {},
        onDismissPasswordDialog = {},
        changePassword = { _, _ -> },

        handleEndpointUpdate = { _, _ -> },
        updateTheme = {},
        updateLanguage = {},
        onClickUpdateConfig = {},

        // ✅ NEW param
        onClearSuccess = {}
    )
}
