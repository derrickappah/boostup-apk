package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoopInputField
import com.example.ui.components.LoopPrimaryButton
import com.example.ui.components.ThemeCycleButton
import com.example.ui.theme.LocalFintechColors
import com.example.ui.viewmodel.BoostUpUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    state: BoostUpUiState,
    onSignInPhone: (String, String) -> Unit,
    onSignInEmail: (String, String) -> Unit,
    onRegister: (String, String, String, String) -> Unit,
    onSaveServerUrl: (String) -> Unit,
    onRetryBootstrap: () -> Unit,
    onCycleTheme: () -> Unit
) {
    var isRegisterMode by rememberSaveable { mutableStateOf(false) }
    var usePhoneLogin by rememberSaveable { mutableStateOf(true) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showServerSheet by remember { mutableStateOf(false) }
    var serverUrlInput by rememberSaveable(state.session.baseUrl) {
        mutableStateOf(state.session.baseUrl)
    }

    val semantics = LocalFintechColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top bar: BU monogram badge + Theme & Server buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BU",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { showServerSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantics.cardBorder),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Dns,
                                contentDescription = "Server settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    ThemeCycleButton(
                        themeMode = state.session.themeMode,
                        onCycleTheme = onCycleTheme
                    )
                }
            }

            // Editorial Title + Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isRegisterMode) "Create your account" else "Sign in to BoostUp GH",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Fast social growth & instant MoMo wallet top-ups.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Segmented Switcher: Sign In / Create Account
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, semantics.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(false to "Sign In", true to "Create Account").forEach { (reg, label) ->
                        val active = isRegisterMode == reg
                        Surface(
                            onClick = { isRegisterMode = reg },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (state.authError != null) {
                ErrorBanner(
                    message = state.authError,
                    onRetry = onRetryBootstrap
                )
            }

            // Form Fields
            AnimatedContent(
                targetState = isRegisterMode,
                label = "auth_form_mode"
            ) { register ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (register) {
                        LoopInputField(
                            label = "Full Name",
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = "Derrick Appah",
                            fieldTestTag = "auth_fullname_input"
                        )
                        LoopInputField(
                            label = "Phone Number",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "024 / 055...",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            fieldTestTag = "auth_phone_input"
                        )
                        LoopInputField(
                            label = "Email Address",
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "you@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            fieldTestTag = "auth_email_input"
                        )
                    } else {
                        // Phone / Email login method toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = if (usePhoneLogin) "Use email instead" else "Use phone instead",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { usePhoneLogin = !usePhoneLogin }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (usePhoneLogin) {
                            LoopInputField(
                                label = "Phone Number",
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = "024 / 055...",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                fieldTestTag = "auth_phone_input"
                            )
                        } else {
                            LoopInputField(
                                label = "Email Address",
                                value = email,
                                onValueChange = { email = it },
                                placeholder = "you@example.com",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                fieldTestTag = "auth_email_input"
                            )
                        }
                    }

                    LoopInputField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Enter password",
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingContent = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        fieldTestTag = "auth_password_input"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    LoopPrimaryButton(
                        text = if (register) "Create Account" else "Sign In",
                        loading = state.isAuthBusy,
                        onClick = {
                            if (register) {
                                onRegister(fullName.trim(), phone.trim(), email.trim(), password)
                            } else if (usePhoneLogin) {
                                onSignInPhone(phone.trim(), password)
                            } else {
                                onSignInEmail(email.trim(), password)
                            }
                        },
                        modifier = Modifier.testTag("auth_submit_button")
                    )
                }
            }
        }
    }

    if (showServerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showServerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Backend Server URL",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LoopInputField(
                    label = "API Base URL",
                    value = serverUrlInput,
                    onValueChange = { serverUrlInput = it },
                    placeholder = "https://..."
                )
                LoopPrimaryButton(
                    text = "Save & Reconnect",
                    onClick = {
                        onSaveServerUrl(serverUrlInput.trim())
                        showServerSheet = false
                    }
                )
            }
        }
    }
}
