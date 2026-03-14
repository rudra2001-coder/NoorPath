package com.rudra.noorpath.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rudra.noorpath.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController? = null) {
    var darkMode by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(true) }
    var reminder by remember { mutableStateOf(true) }
    var vibration by remember { mutableStateOf(true) }
    
    var showCalculationDialog by remember { mutableStateOf(false) }
    var showAdhanDialog by remember { mutableStateOf(false) }
    
    var selectedMethod by remember { mutableIntStateOf(2) }
    var selectedReciter by remember { mutableStateOf("ar.alafasy") }

    val calculationMethods = listOf(
        CalculationMethod(0, "Muslim World League", " Fajr: 18°, Isha: 17°"),
        CalculationMethod(1, "Islamic Society of North America", "Fajr: 15°, Isha: 15°"),
        CalculationMethod(2, "Umm Al-Qura", "Fajr: 19°, Isha: 19° (Recommended)"),
        CalculationMethod(3, "Egyptian General Authority", "Fajr: 19.5°, Isha: 17.5°")
    )

    val reciters = listOf(
        Reciter("ar.alafasy", "Mishary Rashid Alafasy"),
        Reciter("ar.abdulbasit", "Abdul Basit Abdus Samad"),
        Reciter("ar.husary", "Mahmoud Khalil Al-Husary")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSoft)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryGradientStart, PrimaryGradientEnd)
                    )
                )
                .padding(top = 48.dp, bottom = 24.dp)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = White
            )
        }

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SettingsSectionCard(title = "Prayer Times") {
                SettingsItem(
                    icon = Icons.Default.LocationOn,
                    title = "Set Location",
                    subtitle = "Configure your location",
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
                    subtitle = reciters.find { it.id == selectedReciter }?.name ?: "Mishary Alafasy",
                    onClick = { showAdhanDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsSectionCard(title = "Notifications") {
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
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsSectionCard(title = "Appearance") {
                SettingsToggle(
                    icon = Icons.Default.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Use dark theme",
                    checked = darkMode,
                    onCheckedChange = { darkMode = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsSectionCard(title = "About") {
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

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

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
                                    color = SecondaryText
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
}

@Composable
fun SettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = LightText,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = Color.Black.copy(alpha = 0.06f)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                content = content
            )
        }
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Emerald50,
            modifier = Modifier.size(44.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = LightText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = SecondaryText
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
            .clip(RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Emerald50,
            modifier = Modifier.size(44.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = LightText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = PrimaryGreen,
                uncheckedThumbColor = White,
                uncheckedTrackColor = LightGray
            )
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
