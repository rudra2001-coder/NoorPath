package com.rudra.noorpath.ui.tools

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorScreen(navController: NavController) {
    var goldValue by remember { mutableStateOf("") }
    var silverValue by remember { mutableStateOf("") }
    var cashValue by remember { mutableStateOf("") }
    var investmentsValue by remember { mutableStateOf("") }
    var propertyValue by remember { mutableStateOf("") }
    var showResult by remember { mutableStateOf(false) }

    val nisabGold = 85.0
    val nisabSilver = 595.0
    val zakatRate = 0.025

    fun calculateTotal(): Double {
        val gold = goldValue.toDoubleOrNull() ?: 0.0
        val silver = silverValue.toDoubleOrNull() ?: 0.0
        val cash = cashValue.toDoubleOrNull() ?: 0.0
        val investments = investmentsValue.toDoubleOrNull() ?: 0.0
        val property = propertyValue.toDoubleOrNull() ?: 0.0
        return gold + silver + cash + investments + property
    }

    fun calculateZakat(): Double {
        return calculateTotal() * if (calculateTotal() >= nisabGold * 100) 0.025 else 0.0
    }

    fun isNisabMet(): Boolean {
        return calculateTotal() >= nisabGold * 100 || calculateTotal() >= nisabSilver * 100
    }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Zakat Calculator") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Nisab Threshold",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Gold: ${currencyFormat.format(nisabGold * 100)} (85g)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "Silver: ${currencyFormat.format(nisabSilver * 100)} (595g)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Zakat Rate: 2.5%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = goldValue,
                onValueChange = { goldValue = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Gold Value (\$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Text("💰") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = silverValue,
                onValueChange = { silverValue = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Silver Value (\$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Text("🥈") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = cashValue,
                onValueChange = { cashValue = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Cash & Bank Accounts (\$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Text("💵") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = investmentsValue,
                onValueChange = { investmentsValue = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Investments (\$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Text("📈") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = propertyValue,
                onValueChange = { propertyValue = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Rental Property Value (\$)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                leadingIcon = { Text("🏠") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showResult = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calculate Zakat")
            }

            if (showResult) {
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Results",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Wealth:",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = currencyFormat.format(calculateTotal()),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Nisab Status:",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (isNisabMet()) "✅ Met" else "❌ Not Met",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isNisabMet()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Divider()

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Zakat Due:",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = currencyFormat.format(calculateZakat()),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isNisabMet()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Note",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your total wealth is below the Nisab threshold. You are not obligated to pay Zakat this year, but you should continue saving to reach the threshold.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
