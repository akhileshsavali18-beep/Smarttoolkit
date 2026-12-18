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
import androidx.compose.material.icons.filled.Wifi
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

private fun wifiEscape(value: String): String = buildString {
    value.forEach { ch ->
        if (ch in "\\;,:\"") append('\\')
        append(ch)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WifiQrScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var ssid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var security by remember { mutableStateOf("WPA") }
    var hidden by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedPng by remember { mutableStateOf<android.net.Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val valid = ssid.isNotEmpty() && ssid.toByteArray(Charsets.UTF_8).size <= 32 && (security == "nopass" || password.isNotEmpty())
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
                    message = "Wi-Fi QR saved. Keep it private."
                    onToolFinished()
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "Unable to save QR." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("Wi-Fi QR Generator") },
            navigationIcon = { IconButton(modifier = Modifier.size(48.dp), onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = { ToolHeaderActions(); IconButton(modifier = Modifier.size(48.dp), onClick = { ssid = ""; password = ""; security = "WPA"; hidden = false; visible = false; bitmap = null; savedPng = null; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Wifi, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Create Wi-Fi QR", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Share network access without typing the password.")
                    OutlinedTextField(value = ssid, onValueChange = { ssid = it; bitmap = null; savedPng = null; message = "" }, label = { Text("Network name (SSID)") },
                        isError = ssid.toByteArray(Charsets.UTF_8).size > 32,
                        supportingText = { Text("${ssid.toByteArray(Charsets.UTF_8).size} / 32 bytes") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("WPA" to "WPA/WPA2", "WEP" to "WEP", "nopass" to "Open").forEach { (key, name) ->
                            FilterChip(selected = security == key, onClick = { if (security != key) { security = key; visible = false; bitmap = null; savedPng = null; message = ""; if (key == "nopass") password = "" } }, label = { Text(name) }, enabled = !busy)
                        }
                    }
                    if (security != "nopass") {
                        OutlinedTextField(value = password, onValueChange = { password = it; bitmap = null; savedPng = null; message = "" }, label = { Text("Wi-Fi password") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password), visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation())
                        Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = visible, enabled = !busy, onCheckedChange = { visible = it }); Text("Show password") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = hidden, onCheckedChange = { hidden = it; bitmap = null; savedPng = null; message = "" }, enabled = !busy); Text("Hidden network") }
                    Button(onClick = {
                        val payload = "WIFI:T:$security;S:" + wifiEscape(ssid) + ";P:" + wifiEscape(if (security == "nopass") "" else password) + ";H:$hidden;;"
                        busy = true
                        savedPng = null
                        message = ""
                        scope.launch {
                            try {
                                bitmap = withContext(Dispatchers.Default) { QrUtils.generateQrBitmap(payload, 600) }
                                message = if (bitmap == null) "Unable to generate QR." else ""
                            } finally {
                                busy = false
                            }
                        }
                    }, enabled = valid && !busy, modifier = Modifier.fillMaxWidth()) { Text("Generate Wi-Fi QR") }
                }
            }
            bitmap?.let { image ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(image.asImageBitmap(), "Wi-Fi QR code", Modifier.fillMaxWidth().background(Color.White).padding(8.dp))
                        Text("Anyone who scans this QR may read your Wi-Fi credentials.")
                        Button(onClick = { save.launch("APS_WiFi_QR.png") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Save PNG") }
                        savedPng?.let { ShareSavedCode(it, !busy) }
                    }
                }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotEmpty()) Text(message)
        }
    }
}
