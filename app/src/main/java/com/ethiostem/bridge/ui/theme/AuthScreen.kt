package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Security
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
    val isDeviceRooted = remember { SecurityHelper.isDeviceRooted() }

    fun handleAuth() {
        val (locked, secRemaining) = SecurityHelper.isAccountLocked(context)
        if (locked) {
            Toast.makeText(context, "Account temporarily locked for security. Please wait $secRemaining seconds.", Toast.LENGTH_LONG).show()
            return
        }

        // Strict Email Format Validation
        if (!SecurityHelper.isValidEmail(email)) {
            Toast.makeText(context, "Invalid Email! Must be a valid email format (e.g., student@ethiostem.edu.et)", Toast.LENGTH_LONG).show()
            return
        }

        // Financial/Payment Grade Password Validation
        if (passwordStrength == PasswordStrength.WEAK) {
            Toast.makeText(
                context,
                "Weak Password! Must be at least 8 characters long and contain numbers/symbols for financial-grade security.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (authMode == AuthMode.REGISTER) {
            if (!SecurityHelper.isValidFullName(fullName)) {
                Toast.makeText(context, "Invalid Full Name! Please enter both First Name and Last Name.", Toast.LENGTH_LONG).show()
                return
            }

            // Register New Account Checking Existence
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
                    Toast.makeText(context, "Account created & encrypted successfully for $fullName!", Toast.LENGTH_LONG).show()
                    onAuthSuccess()
                }
                UserSessionManager.AuthResult.EmailAlreadyExists -> {
                    Toast.makeText(context, "An account with this email already exists! Please Sign In instead.", Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        } else {
            // Verify Sign In Checking If Account Exists & Password Matches
            val result = UserSessionManager.signInUser(context, email, password)

            when (result) {
                UserSessionManager.AuthResult.Success -> {
                    Toast.makeText(context, "Welcome back! Login verified.", Toast.LENGTH_LONG).show()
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
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Security Header Emblem
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Text(
            text = if (authMode == AuthMode.SIGN_IN) "EthioSTEM Secure Sign In" else "Create EthioSTEM Account",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // Payment Security Badge
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🔒 Payment-Grade SHA-256 Encrypted Security",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isDeviceRooted) {
            Surface(
                color = Color(0xFFFFEBEE),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "⚠️ Security Warning: Device root/su detected. Payment integration may require unrooted environment.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (isLocked) {
            Surface(
                color = Color(0xFFFFEBEE),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⛔ Account Temporarily Locked: Please wait $lockoutSec seconds before retrying.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                }
            }
        }

        // Auth Mode Selector
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = authMode == AuthMode.SIGN_IN,
                onClick = { authMode = AuthMode.SIGN_IN },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) {
                Text("Sign In", fontWeight = FontWeight.SemiBold)
            }
            SegmentedButton(
                selected = authMode == AuthMode.REGISTER,
                onClick = { authMode = AuthMode.REGISTER },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) {
                Text("Register", fontWeight = FontWeight.SemiBold)
            }
        }

        // Form Card
        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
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
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Select Academic Grade Level:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(9, 10, 11, 12).forEach { g ->
                            FilterChip(
                                selected = selectedGrade == g,
                                onClick = { selectedGrade = g },
                                label = { Text("Grade $g") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Email Input
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address (ኢሜይል)") },
                    placeholder = { Text("student@ethiostem.edu.et") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Password Input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (የይለፍ ቃል)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Password"
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (password.isNotEmpty()) {
                        val strengthColor = when (passwordStrength) {
                            PasswordStrength.WEAK -> Color(0xFFC62828)
                            PasswordStrength.MEDIUM -> Color(0xFFF57F17)
                            PasswordStrength.STRONG -> Color(0xFF2E7D32)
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
                            modifier = Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Submit Button
                Button(
                    onClick = { handleAuth() },
                    enabled = !isLocked,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = if (authMode == AuthMode.SIGN_IN) "Sign In to Account" else "Create Secure Account",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        TextButton(onClick = {
            authMode = if (authMode == AuthMode.SIGN_IN) AuthMode.REGISTER else AuthMode.SIGN_IN
        }) {
            Text(
                text = if (authMode == AuthMode.SIGN_IN) "Don't have an account? Register here" else "Already have an account? Sign In",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
