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
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val valid = password.isNotEmpty()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) { input = it; message = ""; password = "" }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        val source = input
        if (output != null && source != null && valid) {
            val secret = password
            busy = true; message = ""; password = ""; visible = false
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.unlock(context, source, output, secret) }
                    message = "Unlocked PDF saved. Keep the unencrypted copy private."
                } catch (e: CancellationException) { throw e }
                catch (e: com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException) { message = "Incorrect PDF password. Please try again." }
                catch (e: Exception) { message = "Unlock failed. Check permissions, encryption and storage." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text("PDF Unlock", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }, navigationIcon = {
            IconButton(onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(onClick = { input = null; password = ""; visible = false; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PdfSelectionCard("Select PDF", "Remove password protection from an authorized PDF copy offline.", Icons.Default.LockOpen, "Select PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
                Text("PDF selected")
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") },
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
            if (busy) CircularProgressIndicator()
            if (message.isNotBlank()) Text(message)
        }
    }
}
