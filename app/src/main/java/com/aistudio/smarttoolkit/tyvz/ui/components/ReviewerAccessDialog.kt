package com.aistudio.smarttoolkit.tyvz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.billing.ReviewerAccess

@Composable
internal fun ReviewerAccessDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val busy by ReviewerAccess.busy.collectAsState()
    val signedIn by ReviewerAccess.signedIn.collectAsState()
    val status by ReviewerAccess.status.collectAsState()
    // Credentials are deliberately not saveable and are never logged or stored in app preferences.
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reviewer access") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Authorized Google Play review account only. Regular users do not need to sign in.")
                if (!signedIn) {
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Reviewer email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Reviewer password") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth()
                    )
                }
                if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            if (signedIn) {
                TextButton(onClick = { ReviewerAccess.signOut() }) { Text("Sign out") }
            } else {
                TextButton(
                    enabled = !busy && email.isNotBlank() && password.isNotBlank(),
                    onClick = {
                        ReviewerAccess.signIn(context, email, password)
                        password = ""
                    }
                ) { Text("Sign in") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
