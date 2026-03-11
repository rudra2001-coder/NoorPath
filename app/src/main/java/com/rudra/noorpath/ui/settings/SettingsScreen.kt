package com.rudra.noorpath.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController? = null) {
    var darkMode by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(true) }
    var reminder by remember { mutableStateOf(true) }
    var vibration by remember { mutableStateOf(true) }
    var silentMode by remember { mutableStateOf(false) }
    
    var showCalculationDialog by remember { mutableStateOf(false) }
    var showAdhanDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    
    var selectedMethod by remember { mutableStateOf(2) }
    var selectedReciter by remember { mutableStateOf("ar.alafasy") }
    var fontSize by remember { mutableStateOf(22) }
    var defaultReaderMode by remember { mutableStateOf("scroll") }

    val calculationMethods = listOf(
        CalculationMethod(0, "Muslim World League", " Fajr: 18°, Isha: 17°"),
        CalculationMethod(1, "Islamic Society of North America", "Fajr: 15°, Isha: 15°"),
        CalculationMethod(2, "Umm Al-Qura", "Fajr: 19°, Isha: 19° (Recommended)"),
        CalculationMethod(3, "Egyptian General Authority", "Fajr: 19.5°, Isha: 17.5°"),
        CalculationMethod(4, "Karachi", "Fajr: 18°, Isha: 18°"),
        CalculationMethod(5, "Tehran", "Fajr: 17.7°, Isha: 14°"),
        CalculationMethod(6, "Dubai", "Fajr: 18.2°, Isha: 18.2°")
    )

    val reciters = listOf(
        Reciter("ar.alafasy", "Mishary Rashid Alafasy"),
        Reciter("ar.abdulbasit", "Abdul Basit Abdus Samad"),
        Reciter("ar.husary", "Mahmoud Khalil Al-Husary"),
        Reciter("ar.minshawi", "Mohammed Siddiq Al-Minshawi"),
        Reciter("ar.ayyub", "Abu Bakr al-Shatri")
    )

    val fontSizes = listOf(16, 18, 20, 22, 24, 26, 28, 30)
    val readerModes = listOf("scroll" to "Continuous Scroll", "page" to "Page Mode (Mushaf)")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Prayer Settings
        SettingsSection(title = "Prayer Times") {
            SettingsItem(
                icon = Icons.Default.LocationOn,
                title = "Set Location",
                subtitle = "Configure your location for prayer times",
                onClick = { }
            )
            SettingsItem(
                icon = Icons.Default.Calculate,
                title = "Calculation Method",
                subtitle = calculationMethods.find { it.id == selectedMethod }?.name ?: "Umm Al-Qura",
                onClick = { showCalculationDialog = true }
            )
            SettingsItem(
                icon = Icons.Default.VolumeUp,
                title = "Adhan Sound",
                subtitle = reciters.find { it.id == selectedReciter }?.name ?: "Mishary Rashid Alafasy",
                onClick = { showAdhanDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Notification Settings
        SettingsSection(title = "Notifications") {
            SettingsToggle(
                icon = Icons.Default.Notifications,
                title = "Prayer Notifications",
                subtitle = "Get notified at prayer times",
                checked = notifications,
                onCheckedChange = { notifications = it }
            )
            SettingsToggle(
                icon = Icons.Default.Alarm,
                title = "10-Minute Reminder",
                subtitle = "Remind before each prayer",
                checked = reminder,
                onCheckedChange = { reminder = it }
            )
            SettingsToggle(
                icon = Icons.Default.Vibration,
                title = "Vibration",
                subtitle = "Vibrate with notifications",
                checked = vibration,
                onCheckedChange = { vibration = it }
            )
            SettingsToggle(
                icon = Icons.Default.VolumeOff,
                title = "Silent Mode",
                subtitle = "Notification sound only, no vibration",
                checked = silentMode,
                onCheckedChange = { silentMode = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quran Settings
        SettingsSection(title = "Quran Reader") {
            SettingsItem(
                icon = Icons.Default.TextFields,
                title = "Font Size",
                subtitle = "${fontSize}sp",
                onClick = { showFontDialog = true }
            )
            SettingsItem(
                icon = Icons.Default.ViewDay,
                title = "Default Reader Mode",
                subtitle = readerModes.find { it.first == defaultReaderMode }?.second ?: "Continuous Scroll",
                onClick = { }
            )
            SettingsItem(
                icon = Icons.Default.Translate,
                title = "Translation Language",
                subtitle = "English",
                onClick = { }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance
        SettingsSection(title = "Appearance") {
            SettingsToggle(
                icon = Icons.Default.DarkMode,
                title = "Dark Mode",
                subtitle = "Use dark theme",
                checked = darkMode,
                onCheckedChange = { darkMode = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Storage
        SettingsSection(title = "Storage") {
            SettingsItem(
                icon = Icons.Default.Storage,
                title = "Audio Storage",
                subtitle = "Manage downloaded recitations",
                onClick = { }
            )
            SettingsItem(
                icon = Icons.Default.DeleteSweep,
                title = "Clear Cache",
                subtitle = "Free up storage space",
                onClick = { }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // About
        SettingsSection(title = "About") {
            SettingsItem(
                icon = Icons.Default.Info,
                title = "Version",
                subtitle = "1.0.0",
                onClick = { }
            )
            SettingsItem(
                icon = Icons.Default.PrivacyTip,
                title = "Privacy Policy",
                subtitle = "Read our privacy policy",
                onClick = { navController?.navigate("privacy_policy") }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Calculation Method Dialog
    if (showCalculationDialog) {
        AlertDialog(
            onDismissRequest = { showCalculationDialog = false },
            title = { Text("Calculation Method") },
            text = {
                Column {
                    calculationMethods.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedMethod = method.id
                                    showCalculationDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedMethod == method.id,
                                onClick = {
                                    selectedMethod = method.id
                                    showCalculationDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(method.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    method.formula,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCalculationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Adhan Sound Dialog
    if (showAdhanDialog) {
        AlertDialog(
            onDismissRequest = { showAdhanDialog = false },
            title = { Text("Adhan Sound") },
            text = {
                Column {
                    reciters.forEach { reciter ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedReciter = reciter.id
                                    showAdhanDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReciter == reciter.id,
                                onClick = {
                                    selectedReciter = reciter.id
                                    showAdhanDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(reciter.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdhanDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Font Size Dialog
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Quran Font Size") },
            text = {
                Column {
                    fontSizes.forEach { size ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    fontSize = size
                                    showFontDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = fontSize == size,
                                onClick = {
                                    fontSize = size
                                    showFontDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${size}sp")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            content = content
        )
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SettingsToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

data class CalculationMethod(
    val id: Int,
    val name: String,
    val formula: String
)

data class Reciter(
    val id: String,
    val name: String
)
