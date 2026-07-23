package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GeminiService
import com.example.data.VMProfile
import com.example.viewmodel.VMViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VMDetailScreen(
    profileId: Int?,
    viewModel: VMViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val geminiService = remember { GeminiService() }

    val profile = if (profileId != null) {
        viewModel.allProfiles.collectAsState().value.find { it.id == profileId }
    } else null

    var name by remember { mutableStateOf(profile?.name ?: "") }
    var manufacturer by remember { mutableStateOf(profile?.manufacturer ?: "Google") }
    var model by remember { mutableStateOf(profile?.model ?: "Pixel 8 Pro") }
    var androidVersion by remember { mutableStateOf(profile?.androidVersion ?: "Android 14") }
    var device by remember { mutableStateOf(profile?.device ?: "husky") }
    var hardware by remember { mutableStateOf(profile?.hardware ?: "tensor") }
    
    var hideRoot by remember { mutableStateOf(profile?.hideRoot ?: true) }
    var gpsSimulation by remember { mutableStateOf(profile?.gpsSimulation ?: false) }
    
    var isGenerating by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (profileId == null) "Create VM" else "Edit VM", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (profileId != null) {
                        IconButton(onClick = {
                            viewModel.deleteProfile(profileId)
                            onNavigateBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    IconButton(onClick = {
                        val newProfile = VMProfile(
                            id = profileId ?: 0,
                            name = name.ifEmpty { "New Virtual Device" },
                            manufacturer = manufacturer,
                            model = model,
                            androidVersion = androidVersion,
                            device = device,
                            hardware = hardware,
                            hideRoot = hideRoot,
                            gpsSimulation = gpsSimulation,
                            isRunning = profile?.isRunning ?: false
                        )
                        viewModel.insertProfile(newProfile)
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    coroutineScope.launch {
                        isGenerating = true
                        val prompt = "Generate specs for a modern premium smartphone (like S24 Ultra, Pixel 8 Pro, OnePlus 12). Only return JSON."
                        val response = geminiService.generateDeviceProfile(prompt)
                        try {
                            val json = Json.parseToJsonElement(response.substringAfter("{").substringBeforeLast("}")?.let { "{$it}" } ?: response).jsonObject
                            manufacturer = json["manufacturer"]?.jsonPrimitive?.content ?: manufacturer
                            model = json["model"]?.jsonPrimitive?.content ?: model
                            device = json["device"]?.jsonPrimitive?.content ?: device
                            hardware = json["hardware"]?.jsonPrimitive?.content ?: hardware
                        } catch (e: Exception) {
                            // Ignore parse errors for now
                        }
                        isGenerating = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onTertiaryContainer)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Device Generator", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Profile Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Identity Configuration", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = manufacturer,
                        onValueChange = { manufacturer = it },
                        label = { Text("Manufacturer") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = androidVersion,
                        onValueChange = { androidVersion = it },
                        label = { Text("Android Version") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = device,
                        onValueChange = { device = it },
                        label = { Text("Device Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = hardware,
                        onValueChange = { hardware = it },
                        label = { Text("Hardware (CPU)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Simulation & Anti-Detection", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Hide Root & Magisk", modifier = Modifier.weight(1f))
                        Switch(checked = hideRoot, onCheckedChange = { hideRoot = it })
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Hide Emulator & VM", modifier = Modifier.weight(1f))
                        Switch(checked = hideRoot, onCheckedChange = { }) // Just visual for now
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Simulate GPS Location", modifier = Modifier.weight(1f))
                        Switch(checked = gpsSimulation, onCheckedChange = { gpsSimulation = it })
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Simulate Camera Feed", modifier = Modifier.weight(1f))
                        Switch(checked = gpsSimulation, onCheckedChange = {  })
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Simulate Battery Health", modifier = Modifier.weight(1f))
                        Switch(checked = gpsSimulation, onCheckedChange = {  })
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
