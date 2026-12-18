package com.aistudio.smarttoolkit.tyvz.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.R

private enum class AuthMode { SIGN_IN, REGISTER, RESET }

private fun authCopy(key: String): String = when (key) {
    "signIn" -> "Welcome back"
    "register" -> "Create your account"
    "reset" -> "Reset password"
    "subtitle" -> "Sign in to manage your APS TOOLS account and PRO access."
    "name" -> "Full name"
    "email" -> "Email address"
    "password" -> "Password"
    "confirm" -> "Confirm password"
    "submitSignIn" -> "Sign in"
    "submitRegister" -> "Create account"
    "submitReset" -> "Send reset email"
    "newAccount" -> "Create a new account"
    "forgot" -> "Forgot password?"
    "back" -> "Back to sign in"
    "guest" -> "Continue without an account"
    "nameError" -> "Enter your full name."
    "emailError" -> "Enter a valid email address."
    "passwordError" -> "Password must be at least 6 characters."
    "confirmError" -> "Passwords do not match."
    "busy" -> "Please wait…"
    "resetSuccess" -> "Password reset email sent. Check your inbox."
    "registerSuccess" -> "Account created. Verify your email before signing in."
    else -> ""
}

@Composable
fun EmailAuthScreen(
    onBack: () -> Unit,
    onSignedIn: () -> Unit,
    onContinueWithoutAccount: () -> Unit
) {
    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }

    LaunchedEffect(busy) {
        if (busy) {
            delay(30000)
            if (busy) {
                error = true
                message = "Connection is taking longer than expected. Check your internet connection. Wait for a response or go back."
            }
        }
    }

    BackHandler(enabled = true) {
        when (mode) {
            AuthMode.SIGN_IN -> onBack()
            else -> { mode = AuthMode.SIGN_IN; message = null }
        }
    }

    fun complete(result: Result<*>, successMessage: String) {
        busy = false
        result.fold(
            onSuccess = {
                error = false
                message = successMessage
                if (mode == AuthMode.SIGN_IN) onSignedIn()
            },
            onFailure = {
                error = true
                message = it.localizedMessage ?: "Request could not be completed. Please try again."
            }
        )
    }

    @Composable
    fun PasswordField(value: String, label: String, visible: Boolean, onValue: (String) -> Unit, onToggle: () -> Unit) {
        OutlinedTextField(
            value = value, onValueChange = onValue, modifier = Modifier.fillMaxWidth(),
            label = { Text(label) }, singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = onToggle) {
                    Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password")
                }
            }
        )
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.94f),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (mode == AuthMode.SIGN_IN) onBack() else { mode = AuthMode.SIGN_IN; message = null }
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Spacer(Modifier.weight(1f))
                    Text("APS TOOLS", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.size(48.dp))
                }
                Image(
                    painter = painterResource(id = R.drawable.aps_tools_logo),
                    contentDescription = "APS TOOLS logo",
                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(20.dp))
                )
                Spacer(Modifier.height(16.dp))
                Text(authCopy(when (mode) {
                    AuthMode.SIGN_IN -> "signIn"
                    AuthMode.REGISTER -> "register"
                    AuthMode.RESET -> "reset"
                }), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(authCopy("subtitle"), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(22.dp))

                if (mode == AuthMode.REGISTER) {
                    OutlinedTextField(
                        value = fullName, onValueChange = { fullName = it; message = null },
                        modifier = Modifier.fillMaxWidth(), label = { Text(authCopy("name")) },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )
                    Spacer(Modifier.height(12.dp))
                }
                OutlinedTextField(
                    value = email, onValueChange = { email = it.trimStart(); message = null },
                    modifier = Modifier.fillMaxWidth(), label = { Text(authCopy("email")) },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                if (mode != AuthMode.RESET) {
                    Spacer(Modifier.height(12.dp))
                    PasswordField(password, authCopy("password"), passwordVisible,
                        { password = it; message = null }, { passwordVisible = !passwordVisible })
                }
                if (mode == AuthMode.REGISTER) {
                    Spacer(Modifier.height(12.dp))
                    PasswordField(confirmPassword, authCopy("confirm"), confirmVisible,
                        { confirmPassword = it; message = null }, { confirmVisible = !confirmVisible })
                }

                if (message != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(message!!, color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        val validEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                        when {
                            mode == AuthMode.REGISTER && fullName.isBlank() -> {
                                error = true; message = authCopy("nameError")
                            }
                            !validEmail -> { error = true; message = authCopy("emailError") }
                            mode != AuthMode.RESET && password.length < 6 -> {
                                error = true; message = authCopy("passwordError")
                            }
                            mode == AuthMode.REGISTER && password != confirmPassword -> {
                                error = true; message = authCopy("confirmError")
                            }
                            else -> {
                                busy = true; error = false; message = null
                                try {
                                when (mode) {
                                    AuthMode.SIGN_IN -> AuthManager.signIn(email, password) {
                                        complete(it, "Signed in successfully.")
                                    }
                                    AuthMode.REGISTER -> AuthManager.register(fullName, email, password) {
                                        complete(it, authCopy("registerSuccess"))
                                    }
                                    AuthMode.RESET -> AuthManager.sendPasswordReset(email) {
                                        complete(it, authCopy("resetSuccess"))
                                    }
                                }
                                } catch (e: Exception) {
                                    complete(Result.failure<Unit>(e), "")
                                }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(authCopy("busy"))
                    } else Text(authCopy(when (mode) {
                        AuthMode.SIGN_IN -> "submitSignIn"
                        AuthMode.REGISTER -> "submitRegister"
                        AuthMode.RESET -> "submitReset"
                    }), fontWeight = FontWeight.Bold)
                }

                if (mode == AuthMode.SIGN_IN) {
                    TextButton(enabled = !busy, onClick = { mode = AuthMode.RESET; message = null }) { Text(authCopy("forgot")) }
                    TextButton(enabled = !busy, onClick = { mode = AuthMode.REGISTER; message = null }) { Text(authCopy("newAccount")) }
                    TextButton(onClick = onContinueWithoutAccount) { Text(authCopy("guest")) }
                } else if (mode == AuthMode.REGISTER) {
                    TextButton(enabled = !busy, onClick = { mode = AuthMode.SIGN_IN; message = null }) { Text(authCopy("back")) }
                } else {
                    TextButton(enabled = !busy, onClick = { mode = AuthMode.SIGN_IN; message = null }) { Text(authCopy("back")) }
                }
            }
        }
    }
}
