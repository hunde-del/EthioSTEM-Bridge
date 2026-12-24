package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.PasswordStrength
import com.ethiostem.bridge.util.SecurityHelper
import com.ethiostem.bridge.util.UserProfile
import com.ethiostem.bridge.util.UserSessionManager

enum class AuthMode {
    SIGN_IN,
    REGISTER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var authMode by remember { mutableStateOf(AuthMode.SIGN_IN) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var selectedGrade by remember { mutableIntStateOf(10) }
    var region by remember { mutableStateOf("Addis Ababa") }

    val passwordStrength = remember(password) { SecurityHelper.evaluatePasswordStrength(password) }
    val (isLocked, lockoutSec) = remember(password) { SecurityHelper.isAccountLocked(context) }

    fun handleAuth() {
        val (locked, secRemaining) = SecurityHelper.isAccountLocked(context)
        if (locked) {
            Toast.makeText(context, "Account temporarily locked for security. Please wait $secRemaining seconds.", Toast.LENGTH_LONG).show()
            return
        }

        if (!SecurityHelper.isValidEmail(email)) {
            Toast.makeText(context, "Invalid Email! Must be a valid email address.", Toast.LENGTH_LONG).show()
            return
        }

        if (passwordStrength == PasswordStrength.WEAK) {
            Toast.makeText(
                context,
                "Weak Password! Must be at least 8 characters with numbers or symbols.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (authMode == AuthMode.REGISTER) {
            if (!SecurityHelper.isValidFullName(fullName)) {
                Toast.makeText(context, "Please enter both First Name and Last Name.", Toast.LENGTH_LONG).show()
                return
            }

            val result = UserSessionManager.registerUser(
                context = context,
                profile = UserProfile(
                    email = email.trim(),
                    name = fullName.trim(),
                    grade = selectedGrade,
                    region = region
                ),
                rawPassword = password
            )

            when (result) {
                UserSessionManager.AuthResult.Success -> {
                    Toast.makeText(context, "Account created successfully for $fullName!", Toast.LENGTH_LONG).show()
                    onAuthSuccess()
                }
                UserSessionManager.AuthResult.EmailAlreadyExists -> {
                    Toast.makeText(context, "An account with this email already exists! Please Sign In.", Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        } else {
            val result = UserSessionManager.signInUser(context, email, password)

            when (result) {
                UserSessionManager.AuthResult.Success -> {
                    Toast.makeText(context, "Welcome back!", Toast.LENGTH_LONG).show()
                    onAuthSuccess()
                }
                UserSessionManager.AuthResult.AccountNotFound -> {
                    SecurityHelper.recordFailedAttempt(context)
                    Toast.makeText(context, "No account found with this email. Please Register first!", Toast.LENGTH_LONG).show()
                }
                UserSessionManager.AuthResult.InvalidPassword -> {
                    val (_, failureMsg) = SecurityHelper.recordFailedAttempt(context)
                    Toast.makeText(context, failureMsg, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // 1. Deep Plum Welcome Panel Card
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(LavenderSelected)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "EthioSTEM Bridge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "National STEM Curriculum & Offline Bilingual Assistant",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // 2. Account Mode Switch (Sign In vs Register)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = authMode == AuthMode.SIGN_IN,
                onClick = { authMode = AuthMode.SIGN_IN },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = LavenderSelected,
                    activeContentColor = VioletPrimary,
                    inactiveContainerColor = StandardCardWhite,
                    inactiveContentColor = MutedPlumGray
                )
            ) {
                Text("Sign In", fontWeight = FontWeight.Bold)
            }
            SegmentedButton(
                selected = authMode == AuthMode.REGISTER,
                onClick = { authMode = AuthMode.REGISTER },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = LavenderSelected,
                    activeContentColor = VioletPrimary,
                    inactiveContainerColor = StandardCardWhite,
                    inactiveContentColor = MutedPlumGray
                )
            ) {
                Text("Register Account", fontWeight = FontWeight.Bold)
            }
        }

        if (isLocked) {
            Surface(
                color = PeachSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⛔ Account Temporarily Locked: Please wait $lockoutSec seconds.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = PeachText
                    )
                }
            }
        }

        // 3. Form Input Card
        Surface(
            color = StandardCardWhite,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (authMode == AuthMode.REGISTER) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name (First & Last Name)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = VioletPrimary) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletPrimary, unfocusedBorderColor = SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Academic Grade Level:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(9, 10, 11, 12).forEach { g ->
                            FilterChip(
                                selected = selectedGrade == g,
                                onClick = { selectedGrade = g },
                                label = { Text("Grade $g", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = WarmIvoryBackground,
                                    labelColor = DarkPlumText
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Email Address
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address (ኢሜይል)") },
                    placeholder = { Text("student@ethiostem.edu.et") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = VioletPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletPrimary, unfocusedBorderColor = SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                )

                // Password with Visibility Toggle Control
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (የይለፍ ቃል)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VioletPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Password Visibility",
                                    tint = MutedPlumGray
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VioletPrimary, unfocusedBorderColor = SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Password Strength Meter
                    if (password.isNotEmpty()) {
                        val strengthColor = when (passwordStrength) {
                            PasswordStrength.WEAK -> PeachText
                            PasswordStrength.MEDIUM -> Color(0xFFF57F17)
                            PasswordStrength.STRONG -> MintText
                        }

                        Text(
                            text = "Security Strength: ${passwordStrength.label}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = strengthColor,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                        LinearProgressIndicator(
                            progress = { passwordStrength.score / 3f },
                            color = strengthColor,
                            trackColor = SubtleBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .padding(horizontal = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Violet Primary Action Button
                Button(
                    onClick = { handleAuth() },
                    enabled = !isLocked,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (authMode == AuthMode.SIGN_IN) "Sign In to Account" else "Create EthioSTEM Account",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 4. Mint Privacy Note Card
        Surface(
            color = MintSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔒 Privacy Protected: Your personal progress and account credentials are saved offline securely on your device.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MintText
                )
            }
        }
    }
}
