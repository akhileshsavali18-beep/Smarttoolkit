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
import androidx.compose.material.icons.filled.LockOpen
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
fun PdfUnlockScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var savedOutput by remember { mutableStateOf<Uri?>(null) }
    val valid = password.isNotEmpty()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) { input = it; visible = false; savedOutput = null; message = ""; password = "" }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        val source = input
        if (output != null && source != null && valid) {
            val secret = password
            busy = true; savedOutput = null; message = ""; password = ""; visible = false
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.unlock(context, source, output, secret) }
                    savedOutput = output
                    message = "Unlocked PDF saved. Keep the unencrypted copy private."
                    onToolFinished()
                } catch (e: CancellationException) { throw e }
                catch (e: com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException) { message = "Incorrect PDF password. Please try again." }
                catch (e: Exception) { message = "Unlock failed. Check permissions, encryption and storage." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("PDF Unlock") }, navigationIcon = {
            IconButton(modifier = Modifier.size(48.dp), onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(modifier = Modifier.size(48.dp), onClick = { input = null; password = ""; visible = false; savedOutput = null; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PdfSelectionCard("Select PDF", "Remove password protection from an authorized PDF copy offline.", Icons.Default.LockOpen, if (input == null) "Select PDF" else "Change PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
            input?.let { PdfInputName(it) }
                    OutlinedTextField(value = password, onValueChange = { savedOutput = null; message = ""; password = it }, label = { Text("Password") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    supportingText = { Text("Enter the existing PDF password.") },
                    singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = visible, onCheckedChange = { visible = it }, enabled = !busy)
                    Text("Show password")
                }
                Text("Only unlock PDFs you are authorized to modify. The original remains unchanged.")
                Button(onClick = { saver.launch("APS_Unlocked.pdf") }, enabled = !busy && valid, modifier = Modifier.fillMaxWidth()) { Text("Unlock & Save PDF") }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurface)
            if (!busy) savedOutput?.let { ShareSavedPdf(it) }
        }
    }
}
