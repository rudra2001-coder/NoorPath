package com.rudra.noorpath.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Your Privacy Matters",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Last Updated: March 2026",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            PolicySection(title = "1. No Tracking") {
                Text(
                    text = "NoorPath does NOT track you. We believe your spiritual journey is private. " +
                            "We do not use any analytics, tracking cookies, or third-party trackers."
                )
            }

            PolicySection(title = "2. No Data Selling") {
                Text(
                    text = "We NEVER sell your data. Your personal information, reading history, " +
                            "prayer logs, and bookmarks remain exclusively on your device."
                )
            }

            PolicySection(title = "3. Location Usage") {
                Text(
                    text = "Location is used ONLY for:\n" +
                            "• Calculating prayer times for your area\n" +
                            "• Finding Qibla direction\n" +
                            "• Locating nearby mosques\n\n" +
                            "Location data is processed locally and never sent to any server."
                )
            }

            PolicySection(title = "4. Local Storage") {
                Text(
                    text = "All data is stored locally on your device:\n" +
                            "• Quran reading progress\n" +
                            "• Bookmarks and favorites\n" +
                            "• Prayer history\n" +
                            "• Personal notes\n\n" +
                            "You can delete all data anytime from app settings."
                )
            }

            PolicySection(title = "5. No Account Required") {
                Text(
                    text = "NoorPath works completely offline without an account. " +
                            "You can use all features without providing any personal information."
                )
            }

            PolicySection(title = "6. Permissions") {
                Text(
                    text = "We only request permissions when absolutely necessary:\n\n" +
                            "• Location: For prayer times and Qibla\n" +
                            "• Notifications: For prayer reminders\n" +
                            "• Storage: For downloading offline audio\n\n" +
                            "You can revoke any permission anytime."
                )
            }

            PolicySection(title = "7. Children") {
                Text(
                    text = "NoorPath is suitable for all ages. We do not knowingly collect " +
                            "information from children under 13."
                )
            }

            PolicySection(title = "8. Changes to Policy") {
                Text(
                    text = "If we update this policy, we will notify you through the app. " +
                            "Your continued use means you accept the updated policy."
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Divider()

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Contact Us",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "If you have questions about this privacy policy, please reach out.\n\n" +
                        "We believe in transparency and respect for our users.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "NoorPath",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Privacy-First Islamic App",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PolicySection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
