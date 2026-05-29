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
import androidclient.feature.auth.generated.resources.feature_auth_enter_credentials
import androidclient.feature.auth.generated.resources.feature_auth_mifos_logo
import androidclient.feature.auth.generated.resources.feature_auth_password
import androidclient.feature.auth.generated.resources.feature_auth_username
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mifos.core.designsystem.component.MifosAndroidClientIcon
import com.mifos.core.designsystem.component.MifosOutlinedTextField
import com.mifos.core.designsystem.component.MifosOutlinedTextFieldActionDone
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.ui.components.MifosProgressIndicatorOverlay
import com.mifos.core.ui.util.DevicePreview
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent

/**
 * Created by Aditya Gupta on 11/02/24.
 */

@Composable
internal fun LoginScreen(
    homeIntent: () -> Unit,
    passcodeIntent: () -> Unit,
    onClickToUpdateServerConfig: () -> Unit,
    modifier: Modifier = Modifier,
    loginViewModel: LoginViewModel = koinViewModel(),
) {
    val state = loginViewModel.loginUiState.collectAsState().value
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val showDialog = rememberSaveable { mutableStateOf(false) }

    var userName by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(""),
        )
    }
    var password by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(""),
        )
    }
    var passwordVisibility: Boolean by remember { mutableStateOf(false) }

    val usernameError: MutableState<StringResource?> = remember { mutableStateOf(null) }
    val passwordError: MutableState<StringResource?> = remember { mutableStateOf(null) }

        // Add these State Variables.
    var showOtpDialog by rememberSaveable { mutableStateOf(false) }
    var otpUserEmail by rememberSaveable { mutableStateOf("") }
    var isValidatingOtp by rememberSaveable { mutableStateOf(false) }
    var isSendingOtp by rememberSaveable { mutableStateOf(false) }
    var otpError by rememberSaveable { mutableStateOf<String?>(null) }

    when (state) {
        is LoginUiState.Empty -> {}

        is LoginUiState.ShowError -> {
            showDialog.value = false
            LaunchedEffect(key1 = state.message) {
                snackbarHostState.showSnackbar(message = getString(state.message))
            }
        }

        is LoginUiState.ShowProgress -> {
            showDialog.value = true
        }

        is LoginUiState.ShowValidationError -> {
            usernameError.value = state.usernameError
            passwordError.value = state.passwordError
        }

        LoginUiState.HomeActivityIntent -> {
            showDialog.value = false
            showOtpDialog = false
            homeIntent() // Navigate to Home Screen.
        }

        LoginUiState.PassCodeActivityIntent -> {
            showDialog.value = false
            passcodeIntent()
        }

        is LoginUiState.OtpError -> {
            isValidatingOtp = false
            otpError = state.message
        }
        is LoginUiState.OtpRequired -> {
            isSendingOtp = false
            isValidatingOtp = false
            otpError = null
            otpUserEmail = state.userEmail
            showOtpDialog = true
        }

        LoginUiState.SendingOtp -> {
            showDialog.value = false
            isSendingOtp = true
            showOtpDialog = true
        }

        LoginUiState.ValidatingOtp -> {
            isValidatingOtp = true
            otpError = null
        }

    }

    //  Add OTP Dialog just before your Scaffold
    if (showOtpDialog) {

        OtpVerificationDialog(
            userEmail = otpUserEmail,
            isValidating = isValidatingOtp,
            isSendingOtp = isSendingOtp,
            otpError = otpError,
            onOtpSubmit = { otp ->
                loginViewModel.validateOtp(otp)
            },
            onResendOtp = {
                loginViewModel.resendOtp()
            },
            onDismiss = {
                showOtpDialog = false
            },
            onOtpChanged = {
                otpError = null     //  Clears error when user starts typing ,  Lifting the reset action up using a callback.
            },
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        containerColor = White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                FilledTonalButton(
                    onClick = onClickToUpdateServerConfig,
                    modifier = Modifier
                        .align(Alignment.Center),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.tertiary,
                    ),
                ) {
                    Text(text = "Update Server Configuration")

                    Spacer(modifier = Modifier.width(4.dp))

                    Icon(
                        imageVector = MifosIcons.ArrowForward,
                        contentDescription = "ArrowForward",
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(it)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,

        ) {

            val focusManager = LocalFocusManager.current
            Spacer(modifier = Modifier.height(80.dp))

            MifosAndroidClientIcon(imageVector = painterResource(Res.drawable.feature_auth_mifos_logo))

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                text = stringResource(Res.string.feature_auth_enter_credentials),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(modifier = Modifier.height(16.dp))

            MifosOutlinedTextField(
                value = userName,
                onValueChanged = { value ->
                    userName = value
                },
                icon = MifosIcons.Person,
                label = stringResource(Res.string.feature_auth_username),
                error = usernameError.value?.let { it1 -> stringResource(it1) },
                trailingIcon = {
                    if (usernameError.value != null) {
                        Icon(imageVector = MifosIcons.Error, contentDescription = "Error Icon")
                    }
                },
            )

            Spacer(modifier = Modifier.height(6.dp))

            MifosOutlinedTextFieldActionDone(
                value = password,
                onValueChanged = { value ->
                    password = value
                },
                visualTransformation = if (passwordVisibility) VisualTransformation.None else PasswordVisualTransformation(),
                icon = MifosIcons.Lock,
                label = stringResource(Res.string.feature_auth_password),
                error = passwordError.value?.let { it1 -> stringResource(it1) },

                trailingIcon = {
                    if (passwordError.value == null) {
                        val image = if (passwordVisibility) {
                            MifosIcons.Visibility
                        } else {
                            MifosIcons.VisibilityOff
                        }
                        IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                            Icon(imageVector = image, "PasswordVisibility Icon")
                        }
                    } else {
                        Icon(MifosIcons.Error, contentDescription = null)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                keyboardType = KeyboardType.Text,
                //focusedBorderThickness = 0.6.dp,
                //unfocusedBorderThickness = 0.6.dp,
/*
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()  //  Hides keyboard on Done press
                    }
                )
*/
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        loginViewModel.validateUserInputs(userName.text, password.text)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(44.dp)
                    .padding(start = 16.dp, end = 16.dp),
                contentPadding = PaddingValues(),
            ) {
                Text(text = "Login", fontSize = 16.sp)
            }
        }
        if (showDialog.value) {
            MifosProgressIndicatorOverlay()
        }
    }
}

@Composable
fun OtpVerificationDialog(
    userEmail: String,
    isValidating: Boolean,
    isSendingOtp: Boolean,
    otpError: String?,
    onOtpSubmit: (String) -> Unit,
    onResendOtp: () -> Unit,
    onOtpChanged: () -> Unit,   // ✅ NEW — tells LoginScreen to clear error
    onDismiss: () -> Unit,
) {
    // ── State ─────────────────────────────────────────────────────
    val otpLength = 5
    var otpValue by remember { mutableStateOf("") }
    var resendTimer by remember { mutableStateOf(30) }
    val canResend = resendTimer == 0 && !isSendingOtp
    //val focusRequester = remember { FocusRequester() }

    // ── Auto focus keyboard on open ───────────────────────────────
    // ✅ Individual FocusRequesters for each box
    /*val focusRequesters = remember {
        List(otpLength) { FocusRequester() }
    }

    // ✅ Auto focus first box on open
    LaunchedEffect(Unit) {
        focusRequesters[0].requestFocus()
    }*/

    // ── Countdown Timer ───────────────────────────────────────────
    LaunchedEffect(resendTimer) {
        if (resendTimer > 0) {
            delay(1000)
            resendTimer--
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {

                // ── Email Icon ────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MifosIcons.Mail,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Title ─────────────────────────────────────────
                Text(
                    text = "Email Verification",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Subtitle ──────────────────────────────────────
                Text(
                    text = "We've sent a 5-digit OTP to",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ── OTP Boxes ─────────────────────────────────────
                OtpInputField(
                    otpLength = otpLength,
                    otpValue = otpValue,
                    isError = otpError != null,
                    //focusRequester = focusRequester,
                    onOtpChanged = { value ->
                        onOtpChanged() // Notify the Login-Screen to Clear the Error- Msg.
                        otpValue = value
                        // ✅ Auto submit when 6 digits entered
                        if (value.length == otpLength) {
                            onOtpSubmit(value)
                        }
                    },
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Error Message ─────────────────────────────────
                AnimatedVisibility(visible = otpError != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Icon(
                            imageVector = MifosIcons.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = otpError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Verify Button ─────────────────────────────────
                Button(
                    onClick = { onOtpSubmit(otpValue) },
                    enabled = otpValue.length == otpLength && !isValidating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (isValidating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Verifying...",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } else {
                        Text(
                            text = "Verify OTP",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Resend Row ────────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Didn't receive OTP? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (isSendingOtp) {
                        // Sending state
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sending...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (canResend) {
                        // Can resend
                        Text(
                            text = "Resend",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                otpValue = ""
                                resendTimer = 30
                                onResendOtp()
                            },
                        )
                    } else {
                        // Countdown
                        Text(
                            text = "Resend in ${resendTimer}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── Cancel ────────────────────────────────────────
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Cancel",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun OtpInputField(
    otpLength: Int,
    otpValue: String,
    isError: Boolean,
    onOtpChanged: (String) -> Unit,
) {

    val focusRequester = remember {
        FocusRequester()
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        contentAlignment = Alignment.Center,
    ) {

        // --------------------------------------------------
        // HIDDEN TEXT FIELD
        // --------------------------------------------------

        BasicTextField(
            value = otpValue,
            onValueChange = { newValue ->

                // Allow only limited chars
                if (newValue.length <= otpLength) {
                    onOtpChanged(newValue)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier
                .focusRequester(focusRequester)
                .alpha(0f)
                .size(1.dp),
        )

        // --------------------------------------------------
        // OTP UI BOXES
        // --------------------------------------------------

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            repeat(otpLength) { index ->

                val char = otpValue.getOrNull(index)?.toString()

                val isCurrentBox =
                    index == otpValue.length

                val borderColor = when {
                    isError -> MaterialTheme.colorScheme.error

                    isCurrentBox ->
                        MaterialTheme.colorScheme.primary

                    char != null ->
                        MaterialTheme.colorScheme.outline

                    else ->
                        MaterialTheme.colorScheme.outlineVariant
                }

                val backgroundColor = when {

                    isError ->
                        MaterialTheme.colorScheme
                            .errorContainer
                            .copy(alpha = 0.2f)

                    char != null ->
                        MaterialTheme.colorScheme
                            .primaryContainer
                            .copy(alpha = 0.3f)

                    else ->
                        MaterialTheme.colorScheme
                            .surfaceVariant
                            .copy(alpha = 0.5f)
                }

                Box(
                    modifier = Modifier
                        .size(width = 46.dp, height = 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(backgroundColor)
                        .border(
                            width =
                                if (isCurrentBox) 2.dp
                                else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable {
                            focusRequester.requestFocus()
                        },
                    contentAlignment = Alignment.Center,
                ) {

                    // ----------------------------------
                    // CHARACTER
                    // ----------------------------------

                    if (char != null) {

                        Text(
                            text = char,
                            style = MaterialTheme
                                .typography
                                .headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme
                                .colorScheme
                                .onSurface,
                        )

                    } else if (
                        isCurrentBox &&
                        otpValue.length < otpLength
                    ) {

                        // ----------------------------------
                        // BLINKING CURSOR
                        // ----------------------------------

                        val infiniteTransition =
                            rememberInfiniteTransition(
                                label = "cursor",
                            )

                        val alpha by infiniteTransition
                            .animateFloat(
                                initialValue = 1f,
                                targetValue = 0f,
                                animationSpec =
                                    infiniteRepeatable(
                                        animation = tween(500),
                                        repeatMode =
                                            RepeatMode.Reverse,
                                    ),
                                label = "cursorAlpha",
                            )

                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(28.dp)
                                .alpha(alpha)
                                .background(
                                    MaterialTheme
                                        .colorScheme
                                        .primary,
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OtpSingleBox(
    index: Int,
    char: Char?,
    isFocused: Boolean,
    isError: Boolean,
    focusRequester: FocusRequester,
    isLastBox: Boolean,
    onValueEntered: (String) -> Unit,
) {
    var fieldValue by remember { mutableStateOf(TextFieldValue("")) }

    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        char != null -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val backgroundColor = when {
        isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
        char != null -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    BasicTextField(
        value = fieldValue,
        onValueChange = { newValue ->
            // ✅ Filter only digits
            val digitsOnly = newValue.text.filter { it.isDigit() }

            when {
                // ✅ New digit entered
                digitsOnly.length == 1 -> {
                    fieldValue = TextFieldValue("")
                    onValueEntered(digitsOnly)
                }

                // ✅ Multiple chars pasted — take only last digit
                digitsOnly.length > 1 -> {
                    fieldValue = TextFieldValue("")
                    onValueEntered(digitsOnly.last().toString())
                }

                // ✅ Deleted — text became empty
                newValue.text.isEmpty() -> {
                    fieldValue = TextFieldValue("")
                    onValueEntered("")   // ← triggers backward movement
                }
            }
        },
        // ✅ KEY FIX — detect backspace on already empty box
        onTextLayout = {},
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (isLastBox) ImeAction.Done else ImeAction.Next,
            capitalization = KeyboardCapitalization.None,
        ),
        keyboardActions = KeyboardActions(
            onNext = {},
            onDone = {},
        ),
        modifier = Modifier
            .size(width = 46.dp, height = 56.dp)
            .focusRequester(focusRequester)
            //  KEY FIX — intercept backspace key event
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.Backspace
                ) {
                    if (char == null) {
                        //  Box is already empty → move to previous box
                        onValueEntered("")
                    } else {
                        //  Box has char → clear it
                        onValueEntered("")
                    }
                    true  // consumed
                } else {
                    false // not consumed
                }
            },
        decorationBox = {
            Box(
                modifier = Modifier
                    .size(width = 46.dp, height = 56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(backgroundColor)
                    .border(
                        width = if (isFocused) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (char != null) {
                    Text(
                        text = char.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                } else if (isFocused) {
                    val infiniteTransition = rememberInfiniteTransition(
                        label = "cursor_$index",
                    )
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(500),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "cursorAlpha_$index",
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(28.dp)
                            .alpha(alpha)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        },
    )
}


// ── Single OTP Box ────────────────────────────────────────────────
/*
@Composable
private fun OtpSingleBox(
    index: Int,
    char: Char?,
    isFocused: Boolean,
    isError: Boolean,
    focusRequester: FocusRequester,
    isLastBox: Boolean,     // ✅ NEW — replaces hardcoded index == 5

    onValueEntered: (String) -> Unit,
) {
    var fieldValue by remember { mutableStateOf(TextFieldValue("")) }

    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        char != null -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val backgroundColor = when {
        isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
        char != null -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    BasicTextField(
        value = fieldValue,
        onValueChange = { newValue ->
            val newText = newValue.text

            when {
                // ✅ New character entered
                newText.length == 1 -> {
                    fieldValue = TextFieldValue("")   // Reset field
                    onValueEntered(newText)           // Pass char up
                }

                // ✅ Multiple chars pasted — take only last
                newText.length > 1 -> {
                    fieldValue = TextFieldValue("")
                    onValueEntered(newText.last().toString())
                }

                // ✅ Deleted — backspace pressed
                newText.isEmpty() -> {
                    fieldValue = TextFieldValue("")
                    onValueEntered("")
                }
            }
        },
        keyboardOptions = KeyboardOptions(
            // ✅ Text keyboard with numbers (shows both letters and digits)
            keyboardType = KeyboardType.Text,
            imeAction = if (isLastBox) ImeAction.Done else ImeAction.Next,
            capitalization = KeyboardCapitalization.None,
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                // Focus handled by onValueEntered
            },
            onDone = {
                // Last box done action
            },
        ),
        modifier = Modifier
            .size(width = 46.dp, height = 56.dp)
            .focusRequester(focusRequester),
        decorationBox = {
            // ✅ Custom Box UI
            Box(
                modifier = Modifier
                    .size(width = 46.dp, height = 56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(backgroundColor)
                    .border(
                        width = if (isFocused) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (char != null) {
                    // ✅ Show entered character
                    Text(
                        text = char.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                } else if (isFocused) {
                    // ✅ Blinking cursor on active box
                    val infiniteTransition = rememberInfiniteTransition(
                        label = "cursor_$index",
                    )
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(500),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "cursorAlpha_$index",
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(28.dp)
                            .alpha(alpha)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        },
    )
}
*/




@DevicePreview()
@Composable
private fun LoginScreenPreview() {
    LoginScreen({}, {}, {})
}
