package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.PdfEditUtils
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfProtectScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var savedOutput by remember { mutableStateOf<Uri?>(null) }
    val valid = password.length in 8..64 && password.all { it.code in 33..126 } && password == confirm
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) { input = it; visible = false; savedOutput = null; message = ""; password = ""; confirm = "" }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        val source = input
        if (output != null && source != null && valid) {
            val secret = password
            busy = true; savedOutput = null; message = ""; password = ""; confirm = ""; visible = false
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.protect(context, source, output, secret) }
                    savedOutput = output
                    message = "Password-protected PDF saved. Keep your password safe."
                    onToolFinished()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Protection failed. Check PDF access, existing encryption and storage." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("PDF Password Protect") }, navigationIcon = {
            IconButton(modifier = Modifier.size(48.dp), onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(modifier = Modifier.size(48.dp), onClick = { input = null; password = ""; confirm = ""; visible = false; savedOutput = null; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PdfSelectionCard("Select PDF", "Encrypt a new PDF copy offline using 256-bit AES.", Icons.Default.Lock, if (input == null) "Select PDF" else "Change PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
            input?.let { PdfInputName(it) }
                    OutlinedTextField(value = password, onValueChange = { savedOutput = null; message = ""; if (it.length <= 64) password = it }, label = { Text("Password") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    supportingText = { Text("8–64 English letters, numbers or printable symbols; no spaces.") },
                    singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = confirm, onValueChange = { savedOutput = null; message = ""; if (it.length <= 64) confirm = it }, label = { Text("Confirm password") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    supportingText = { if (confirm.isNotEmpty() && confirm != password) Text("Passwords do not match.") },
                    isError = confirm.isNotEmpty() && confirm != password, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = visible, onCheckedChange = { visible = it }, enabled = !busy)
                    Text("Show passwords")
                }
                Text("Keep your password safe. APS Tools cannot recover it. The original PDF remains unencrypted.")
                Button(onClick = { saver.launch("APS_Protected.pdf") }, enabled = !busy && valid, modifier = Modifier.fillMaxWidth()) { Text("Protect & Save PDF") }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurface)
            if (!busy) savedOutput?.let { ShareSavedPdf(it) }
        }
    }
}
