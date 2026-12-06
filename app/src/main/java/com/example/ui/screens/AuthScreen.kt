package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.BoostUpLogoMark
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
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal airy top bar (exact design-sheet proportion)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { showServerSheet = true },
                    shape = CircleShape,
                    color = semantics.subtleSurface,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("server_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Server settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Text(
                    text = if (isRegisterMode) "Register New Account" else "Log In",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                ThemeCycleButton(
                    themeMode = state.session.themeMode,
                    onCycleTheme = onCycleTheme
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Signature centered Electric Violet Emblem
            BoostUpLogoMark(size = 64.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "BoostUp GH",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isRegisterMode) {
                    "Create your account to boost social growth instantly"
                } else {
                    "Sign in to manage orders, wallet & live deliveries"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (state.configError != null) {
                ErrorBanner(
                    message = state.configError,
                    onRetry = onRetryBootstrap
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            if (state.authError != null) {
                ErrorBanner(message = state.authError)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Quiet soft pill switcher between Ghana Phone and Email
            if (!isRegisterMode) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = semantics.subtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AuthPillSwitch(
                            label = "Phone (GH)",
                            selected = usePhoneLogin,
                            onClick = { usePhoneLogin = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("login_method_phone")
                        )
                        AuthPillSwitch(
                            label = "Email",
                            selected = !usePhoneLogin,
                            onClick = { usePhoneLogin = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("login_method_email")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Clean borderless labeled inputs (Row 2 of design sheet)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (isRegisterMode) {
                    LoopInputField(
                        label = "Your Full Name",
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = "Enter your full name",
                        leadingIcon = Icons.Outlined.Person,
                        fieldTestTag = "name_input"
                    )
                }

                if (isRegisterMode || usePhoneLogin) {
                    LoopInputField(
                        label = "Phone / WhatsApp",
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = "050 123 4567",
                        leadingIcon = Icons.Outlined.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        fieldTestTag = "phone_input"
                    )
                }

                if (isRegisterMode || !usePhoneLogin) {
                    LoopInputField(
                        label = "Email",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "Enter your email here",
                        leadingIcon = Icons.Outlined.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        fieldTestTag = "email_input"
                    )
                }

                LoopInputField(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = if (isRegisterMode) "Create a password" else "Enter your password",
                    leadingIcon = Icons.Outlined.Lock,
                    trailingContent = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    fieldTestTag = "password_input"
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            LoopPrimaryButton(
                text = if (isRegisterMode) "Register Account" else "Log In",
                loading = state.isAuthBusy,
                onClick = {
                    if (isRegisterMode) {
                        onRegister(fullName, email, phone, password)
                    } else if (usePhoneLogin) {
                        onSignInPhone(phone, password)
                    } else {
                        onSignInEmail(email, password)
                    }
                },
                modifier = Modifier.testTag(if (isRegisterMode) "register_button" else "sign_in_button")
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Clean bottom mode switcher (exact Row 2 bottom footer)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { isRegisterMode = !isRegisterMode }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag(if (isRegisterMode) "tab_sign_in" else "tab_register")
            ) {
                Text(
                    text = if (isRegisterMode) "Already have an account? " else "Don't have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isRegisterMode) "Log In here" else "Register here",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Subtle Server URL Bottom Sheet (keeps login screen spotless)
    if (showServerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showServerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Live Backend Server", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "BoostUp GH automatically discovers live Supabase credentials from /api/config on this HTTPS server.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LoopInputField(
                    label = "Server URL",
                    value = serverUrlInput,
                    onValueChange = { serverUrlInput = it },
                    placeholder = "https://boostupgh.com",
                    leadingIcon = Icons.Outlined.Dns,
                    fieldTestTag = "server_url_input"
                )
                LoopPrimaryButton(
                    text = "Verify & Save Server",
                    loading = state.isAuthBusy,
                    onClick = {
                        onSaveServerUrl(serverUrlInput)
                        showServerSheet = false
                    },
                    modifier = Modifier.testTag("save_server_url_button")
                )
            }
        }
    }
}

@Composable
private fun AuthPillSwitch(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
