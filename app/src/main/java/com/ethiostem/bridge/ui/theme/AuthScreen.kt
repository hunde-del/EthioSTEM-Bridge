package com.ethiostem.bridge.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.PasswordStrength
import com.ethiostem.bridge.util.SecurityHelper
import com.ethiostem.bridge.util.UserProfile
import com.ethiostem.bridge.util.UserSessionManager
import kotlinx.coroutines.delay

enum class AuthMode {
    SIGN_IN,
    REGISTER
}

private val EthiopianRegions = listOf(
    "Addis Ababa", "Oromia", "Amhara", "Tigray", "Sidama",
    "SNNPR", "Somali", "Afar", "Benishangul-Gumuz", "Gambela",
    "Harari", "Dire Dawa"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var authMode by remember { mutableStateOf(AuthMode.SIGN_IN) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var selectedGrade by remember { mutableIntStateOf(10) }
    var region by remember { mutableStateOf("Addis Ababa") }
    var regionMenuExpanded by remember { mutableStateOf(false) }

    var inlineError by remember { mutableStateOf<String?>(null) }
    var lockState by remember { mutableStateOf(SecurityHelper.isAccountLocked(context)) }
    val (isLocked, lockoutSec) = lockState

    // Live countdown when locked out
    LaunchedEffect(isLocked) {
        while (lockState.first) {
            delay(1000L)
            lockState = SecurityHelper.isAccountLocked(context)
        }
    }

    val passwordStrength = remember(password) { SecurityHelper.evaluatePasswordStrength(password) }
    val strengthColor by animateColorAsState(
        targetValue = when (passwordStrength) {
            PasswordStrength.WEAK -> ErrorText
            PasswordStrength.MEDIUM -> AmberText
            PasswordStrength.STRONG -> MintText
        },
        animationSpec = tween(250),
        label = "pw_strength_color"
    )

    fun handleAuth() {
        focusManager.clearFocus()
        inlineError = null

        val currentLock = SecurityHelper.isAccountLocked(context)
        lockState = currentLock
        if (currentLock.first) {
            inlineError = "Account temporarily locked for security. Please wait ${currentLock.second}s."
            return
        }

        if (!SecurityHelper.isValidEmail(email)) {
            inlineError = "Please enter a valid email address (e.g., student@school.edu.et)."
            return
        }

        if (passwordStrength == PasswordStrength.WEAK) {
            inlineError = "Use at least 8 characters including letters, numbers, or symbols."
            return
        }

        if (authMode == AuthMode.REGISTER) {
            if (!SecurityHelper.isValidFullName(fullName)) {
                inlineError = "Please enter both your first and last name."
                return
            }

            when (
                UserSessionManager.registerUser(
                    context = context,
                    profile = UserProfile(
                        email = email.trim(),
                        name = fullName.trim(),
                        grade = selectedGrade,
                        region = region
                    ),
                    rawPassword = password
                )
            ) {
                UserSessionManager.AuthResult.Success -> onAuthSuccess()
                UserSessionManager.AuthResult.EmailAlreadyExists -> {
                    inlineError = "An account with this email already exists. Switch to Sign In."
                }
                else -> {}
            }
        } else {
            when (UserSessionManager.signInUser(context, email, password)) {
                UserSessionManager.AuthResult.Success -> onAuthSuccess()
                UserSessionManager.AuthResult.AccountNotFound -> {
                    SecurityHelper.recordFailedAttempt(context)
                    lockState = SecurityHelper.isAccountLocked(context)
                    inlineError = "No account found for this email. Switch to Register to create one."
                }
                UserSessionManager.AuthResult.InvalidPassword -> {
                    val (_, failureMsg) = SecurityHelper.recordFailedAttempt(context)
                    lockState = SecurityHelper.isAccountLocked(context)
                    inlineError = failureMsg
                }
                else -> {}
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Deep Plum Gradient Welcome Hero
        HeroGradientCard(contentPadding = PaddingValues(horizontal = 22.dp, vertical = 24.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    AtomIllustration(modifier = Modifier.size(72.dp))
                    Surface(
                        color = LavenderSelected,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "EthioSTEM Bridge",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Grade 9–12 National STEM Curriculum\nwith Offline Bilingual Explanations",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2. Mode Switch Pill Bar
        Surface(
            color = WarmIvoryElevated,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(AuthMode.SIGN_IN to "Sign In", AuthMode.REGISTER to "Create Account").forEach { (mode, label) ->
                    val selected = authMode == mode
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) StandardCardWhite else Color.Transparent,
                        animationSpec = tween(200),
                        label = "auth_tab_bg"
                    )
                    Surface(
                        onClick = {
                            authMode = mode
                            inlineError = null
                        },
                        color = bgColor,
                        shape = RoundedCornerShape(10.dp),
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) VioletPrimary else MutedPlumGray,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 3. Inline Lockout or Validation Feedback Banner
        InlineBanner(
            visible = isLocked,
            message = "Security lockout active. Please wait $lockoutSec second(s) before trying again.",
            icon = Icons.Rounded.ErrorOutline,
            containerColor = ErrorSurface,
            contentColor = ErrorText
        )

        InlineBanner(
            visible = !isLocked && inlineError != null,
            message = inlineError.orEmpty(),
            icon = Icons.Rounded.ErrorOutline,
            containerColor = PeachSurface,
            contentColor = PeachText
        )

        // 4. Form Card
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 3.dp) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .animateContentSize(animationSpec = tween(240)),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedVisibility(
                    visible = authMode == AuthMode.REGISTER,
                    enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                inlineError = null
                            },
                            label = { Text("Full Name (First & Last)") },
                            placeholder = { Text("e.g., Abebe Kebede") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = VioletPrimary) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VioletPrimary,
                                unfocusedBorderColor = SubtleBorder,
                                focusedContainerColor = WarmIvoryBackground.copy(alpha = 0.5f),
                                unfocusedContainerColor = WarmIvoryBackground.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Academic Grade Level",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(9, 10, 11, 12).forEach { g ->
                                    val selected = selectedGrade == g
                                    Surface(
                                        onClick = { selectedGrade = g },
                                        color = if (selected) VioletPrimary else WarmIvoryBackground,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) VioletPrimary else SubtleBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "G$g",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else DarkPlumText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Region Picker Dropdown
                        ExposedDropdownMenuBox(
                            expanded = regionMenuExpanded,
                            onExpandedChange = { regionMenuExpanded = !regionMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = region,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Region") },
                                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = VioletPrimary) },
                                trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = MutedPlumGray) },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VioletPrimary,
                                    unfocusedBorderColor = SubtleBorder,
                                    focusedContainerColor = WarmIvoryBackground.copy(alpha = 0.5f),
                                    unfocusedContainerColor = WarmIvoryBackground.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = regionMenuExpanded,
                                onDismissRequest = { regionMenuExpanded = false }
                            ) {
                                EthiopianRegions.forEach { reg ->
                                    DropdownMenuItem(
                                        text = { Text(reg, color = DarkPlumText) },
                                        onClick = {
                                            region = reg
                                            regionMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        inlineError = null
                    },
                    label = { Text("Email Address (ኢሜይል)") },
                    placeholder = { Text("student@ethiostem.edu.et") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = VioletPrimary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = SubtleBorder,
                        focusedContainerColor = WarmIvoryBackground.copy(alpha = 0.5f),
                        unfocusedContainerColor = WarmIvoryBackground.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            inlineError = null
                        },
                        label = { Text("Password (የይለፍ ቃል)") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = VioletPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = MutedPlumGray
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { handleAuth() }),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = WarmIvoryBackground.copy(alpha = 0.5f),
                            unfocusedContainerColor = WarmIvoryBackground.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = password.isNotEmpty()) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Password strength",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedPlumGray
                                )
                                Text(
                                    text = when (passwordStrength) {
                                        PasswordStrength.WEAK -> "Weak"
                                        PasswordStrength.MEDIUM -> "Medium"
                                        PasswordStrength.STRONG -> "Strong"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = strengthColor
                                )
                            }
                            SmoothProgressBar(
                                progress = passwordStrength.score / 3f,
                                color = strengthColor,
                                trackColor = SubtleBorder,
                                height = 5.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = { handleAuth() },
                    enabled = !isLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VioletPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = SubtleBorder,
                        disabledContentColor = MutedPlumGray
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (authMode == AuthMode.SIGN_IN) "Sign In" else "Create Account",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5. Mint Privacy Note Card
        Surface(
            color = MintSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MintBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.VerifiedUser,
                    tint = MintText,
                    backgroundColor = Color.White.copy(alpha = 0.7f),
                    size = 36.dp,
                    iconSize = 20.dp,
                    cornerRadius = 10.dp
                )
                Text(
                    text = "Saved offline on your device. Your progress and bookmarks stay private with zero internet required.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MintText
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
