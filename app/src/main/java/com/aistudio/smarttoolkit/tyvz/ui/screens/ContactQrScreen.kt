package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.QrUtils
import kotlinx.coroutines.*

private fun contactEscape(value: String): String = value.replace("\\", "\\\\").replace("\r\n", "\\n").replace("\n", "\\n").replace("\r", "\\n").replace(";", "\\;").replace(",", "\\,")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactQrScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedPng by remember { mutableStateOf<android.net.Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val valid = name.isNotBlank()
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val image = bitmap
        if (uri != null && image != null) {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                    }
                    savedPng = uri
                    message = "Contact QR saved."
                    onToolFinished()
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "Unable to save QR." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("Contact QR Generator") },
            navigationIcon = { IconButton(modifier = Modifier.size(48.dp), onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = { ToolHeaderActions(); IconButton(modifier = Modifier.size(48.dp), onClick = { name = ""; phone = ""; email = ""; company = ""; website = ""; bitmap = null; savedPng = null; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Person, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Create Contact QR", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Create a scannable digital contact card.")
                    OutlinedTextField(value = name, onValueChange = { name = it; bitmap = null; savedPng = null; message = "" }, label = { Text("Full name (required)") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it; bitmap = null; savedPng = null; message = "" }, label = { Text("Phone number") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone))
                    OutlinedTextField(value = email, onValueChange = { email = it; bitmap = null; savedPng = null; message = "" }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email), label = { Text("Email") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = company, onValueChange = { company = it; bitmap = null; savedPng = null; message = "" }, label = { Text("Company") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = website, onValueChange = { website = it; bitmap = null; savedPng = null; message = "" }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Uri), label = { Text("Website") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val payload = buildString {
                            append("BEGIN:VCARD\r\nVERSION:3.0\r\n")
                            append("FN:").append(contactEscape(name)).append("\r\n")
                            append("N:").append(contactEscape(name)).append(";;;;\r\n")
                            if (phone.isNotBlank()) append("TEL;TYPE=CELL:").append(contactEscape(phone)).append("\r\n")
                            if (email.isNotBlank()) append("EMAIL:").append(contactEscape(email)).append("\r\n")
                            if (company.isNotBlank()) append("ORG:").append(contactEscape(company)).append("\r\n")
                            if (website.isNotBlank()) append("URL:").append(contactEscape(website)).append("\r\n")
                            append("END:VCARD\r\n")
                        }
                        busy = true
                        savedPng = null
                        message = ""
                        scope.launch {
                            try {
                                bitmap = withContext(Dispatchers.Default) { QrUtils.generateQrBitmap(payload, 1200) }
                                message = if (bitmap == null) "Unable to generate QR. Try shorter content." else ""
                            } finally {
                                busy = false
                            }
                        }
                    }, enabled = valid && !busy, modifier = Modifier.fillMaxWidth()) { Text("Generate Contact QR") }
                }
            }
            bitmap?.let { image ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(image.asImageBitmap(), "Contact QR code", Modifier.fillMaxWidth().background(Color.White).padding(8.dp))
                        Text("Anyone who scans this QR can read the included contact details.")
                        Button(onClick = { save.launch("APS_Contact_QR.png") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Save PNG") }
                        savedPng?.let { ShareSavedCode(it, !busy) }
                    }
                }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotEmpty()) Text(message)
        }
    }
}
