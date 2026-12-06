package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ThemeMode
import com.example.ui.components.BoostUpLogoMark
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LoopInputField
import com.example.ui.components.LoopPrimaryButton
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
    // Show editorial Loop-style welcome hero first (1 tap to Log In or Register)
    var showWelcomeHero by rememberSaveable { mutableStateOf(true) }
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

    // Automatically exit welcome hero if user gets an auth/config message to inspect
    if (state.authError != null && showWelcomeHero) {
        showWelcomeHero = false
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
        AnimatedContent(
            targetState = showWelcomeHero,
            label = "auth_welcome_transition"
        ) { inWelcome ->
            if (inWelcome) {
                // Row 1 Col 2–4 Editorial Welcome Screen (Pure White + Crisp Vector Art + Violet Circle CTA)
                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BoostUpLogoMark(size = 32.dp, inverted = true)
                            Text(
                                text = "BoostUp GH",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = "SKIP",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    isRegisterMode = false
                                    showWelcomeHero = false
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("welcome_skip_button")
                        )
                    }

                    Spacer(modifier = Modifier.weight(0.6f))

                    Image(
                        painter = painterResource(id = R.drawable.img_loop_onboarding_hero_1796534766759),
                        contentDescription = "BoostUp GH social growth illustration",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "Grow Every Channel",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Instant TikTok, Instagram, YouTube & Telegram boosts with live tracking and fast Mobile Money wallet top-ups.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Signature subtle violet progress indicator dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Signature Electric-Violet Circular Arrow CTA from Row 1 of Design Sheet
                    Surface(
                        onClick = {
                            isRegisterMode = false
                            showWelcomeHero = false
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(62.dp)
                            .shadow(
                                elevation = 18.dp,
                                shape = CircleShape,
                                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)
                            )
                            .testTag("welcome_continue_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Continue to Log In",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                isRegisterMode = true
                                showWelcomeHero = false
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "New to BoostUp GH? ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Create Account",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            } else {
                // Spotless Row 2 Col 1 & 2 Log In / Register Form
                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 26.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Ultra-clean top bar: subtle back arrow + centered title (ZERO cluttered icon row!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Surface(
                            onClick = { showWelcomeHero = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, semantics.cardBorder),
                            modifier = Modifier
                                .size(40.dp)
                                .align(Alignment.CenterStart)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isRegisterMode) "Register New Account" else "Log In",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    // Signature clean centered Electric-Violet Loop Monogram (exact Row 2 emblem!)
                    BoostUpLogoMark(size = 58.dp, inverted = false)

                    Spacer(modifier = Modifier.height(22.dp))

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

                    // Quiet soft capsule switcher between Ghana Phone & Email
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
                        Spacer(modifier = Modifier.height(22.dp))
                    }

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

                    Spacer(modifier = Modifier.height(30.dp))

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

                    Spacer(modifier = Modifier.height(14.dp))

                    // Discreet footer utilities (keeps top header spotless!)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Server Settings",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showServerSheet = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("server_settings_button")
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        val themeLabel = when (state.session.themeMode) {
                            ThemeMode.LIGHT -> "Dark Mode"
                            ThemeMode.DARK -> "System Theme"
                            ThemeMode.SYSTEM -> "Light Mode"
                        }
                        Text(
                            text = themeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onCycleTheme)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("theme_toggle_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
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
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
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
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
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
