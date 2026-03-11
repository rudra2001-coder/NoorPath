package com.rudra.noorpath.mosque

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosqueFinderScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val mosqueFinder = remember { MosqueFinder(context) }
    val coroutineScope = rememberCoroutineScope()
    
    var searchQuery by remember { mutableStateOf("") }
    var mosques by remember { mutableStateOf<List<Mosque>>(emptyList()) }
    var selectedMosque by remember { mutableStateOf<Mosque?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showAllMosques by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        mosques = mosqueFinder.getDefaultMosques()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mosque Finder") },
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
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    coroutineScope.launch {
                        mosqueFinder.searchMosques(it).onSuccess { results ->
                            mosques = results
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search mosques...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { 
                            searchQuery = ""
                            mosques = mosqueFinder.getDefaultMosques()
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                }
            )

            if (showAllMosques && searchQuery.isEmpty()) {
                val featuredMosque = mosqueFinder.getDefaultMosques().firstOrNull()
                featuredMosque?.let { mosque ->
                    FeaturedMosqueCard(
                        mosque = mosque,
                        onNavigate = { navigateToMosque(context, mosque) },
                        onDetailsClick = { selectedMosque = mosque }
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Nearby Mosques",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(mosques.filter { it.id != "1" && it.id != "2" && it.id != "3" }) { mosque ->
                        MosqueListItem(
                            mosque = mosque,
                            onClick = { selectedMosque = mosque },
                            onNavigate = { navigateToMosque(context, it) },
                            formatDistance = { dist -> mosqueFinder.formatDistance(dist) }
                        )
                    }
                }
            }
        }
    }

    selectedMosque?.let { mosque ->
        MosqueDetailBottomSheet(
            mosque = mosque,
            onDismiss = { selectedMosque = null },
            onNavigate = { navigateToMosque(context, it) }
        )
    }
}

@Composable
fun FeaturedMosqueCard(
    mosque: Mosque,
    onNavigate: (Mosque) -> Unit,
    onDetailsClick: (Mosque) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onDetailsClick(mosque) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Featured",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                AssistChip(
                    onClick = { onNavigate(mosque) },
                    label = { Text("Navigate") },
                    leadingIcon = { Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = mosque.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = mosque.address,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            mosque.prayerTimes?.let { times ->
                Text(
                    text = "Prayer Times Today",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PrayerTimeChip("Fajr", times.fajr)
                    PrayerTimeChip("Dhuhr", times.dhuhr)
                    PrayerTimeChip("Asr", times.asr)
                    PrayerTimeChip("Maghrib", times.maghrib)
                    PrayerTimeChip("Isha", times.isha)
                }
            }
        }
    }
}

@Composable
fun PrayerTimeChip(name: String, time: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time.replace(" AM", "").replace(" PM", ""),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun MosqueListItem(
    mosque: Mosque,
    onClick: (Mosque) -> Unit,
    onNavigate: (Mosque) -> Unit,
    formatDistance: ((Float) -> String)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick(mosque) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Mosque,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = mosque.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = mosque.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    mosque.distance?.let { dist ->
                        Text(
                            text = formatDistance?.invoke(dist) ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            IconButton(onClick = { onNavigate(mosque) }) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = "Navigate",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosqueDetailBottomSheet(
    mosque: Mosque,
    onDismiss: () -> Unit,
    onNavigate: (Mosque) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = mosque.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = mosque.address,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Facilities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mosque.facilities.forEach { facility ->
                    AssistChip(
                        onClick = { },
                        label = { Text(facility) }
                    )
                }
            }
            
            mosque.prayerTimes?.let { times ->
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Prayer Schedule",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                PrayerScheduleCard(times)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { onNavigate(mosque) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Navigation, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Navigate to Mosque")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PrayerScheduleCard(times: PrayerSchedule) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            PrayerTimeRow("Fajr", times.fajr)
            PrayerTimeRow("Dhuhr", times.dhuhr)
            PrayerTimeRow("Asr", times.asr)
            PrayerTimeRow("Maghrib", times.maghrib)
            PrayerTimeRow("Isha", times.isha)
        }
    }
}

@Composable
fun PrayerTimeRow(name: String, time: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = time,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun navigateToMosque(context: Context, mosque: Mosque) {
    val gmmIntentUri = Uri.parse("google.navigation:q=${mosque.latitude},${mosque.longitude}")
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        val browserIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${mosque.latitude},${mosque.longitude}")
        )
        context.startActivity(browserIntent)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}
