package com.rudra.noorpath.ui.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class DuaItem(
    val id: Int,
    val title: String,
    val arabic: String,
    val translation: String,
    val category: String,
    val benefit: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaLibraryScreen(navController: NavController) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expandedDuaId by remember { mutableStateOf<Int?>(null) }

    val categories = listOf(
        "Morning", "Evening", "Prayer", "Protection", "Forgiveness", 
        "Health", "Guidance", "Family", " sustenance", "Travel"
    )

    val duas = listOf(
        DuaItem(
            id = 1,
            title = "Morning Remembrance",
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ",
            translation = "We have entered the morning and all sovereignty belongs to Allah",
            category = "Morning",
            benefit = "Protection from shirk and thanking Allah for the new day"
        ),
        DuaItem(
            id = 2,
            title = "Evening Remembrance",
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ",
            translation = "We have entered the evening and all sovereignty belongs to Allah",
            category = "Evening",
            benefit = "Protection from shirk and thanking Allah for the day"
        ),
        DuaItem(
            id = 3,
            title = "Entering Mosque",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            translation = "O Allah, open for me the doors of Your mercy",
            category = "Prayer",
            benefit = "Seeking Allah's mercy when entering the mosque"
        ),
        DuaItem(
            id = 4,
            title = "Leaving Mosque",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            translation = "O Allah, I ask You from Your bounty",
            category = "Prayer",
            benefit = "Seeking Allah's bounty when leaving the mosque"
        ),
        DuaItem(
            id = 5,
            title = "Protection from Evil",
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            translation = "I seek refuge in the perfect words of Allah from the evil of what He created",
            category = "Protection",
            benefit = "Protection from all evil and harm"
        ),
        DuaItem(
            id = 6,
            title = "Forgiveness",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
            translation = "I ask forgiveness of Allah the Mighty, there is no god but He, the Living, the Eternal, and I repent to Him",
            category = "Forgiveness",
            benefit = "Seeking forgiveness from Allah"
        ),
        DuaItem(
            id = 7,
            title = "Healing",
            arabic = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبْ الْبَأْسَ وَاشْفِهِ وَأَنْتَ الشَّافِي لَا شِفَاءَ إِلَّا شِفَاؤُكَ",
            translation = "O Allah, the Lord of mankind, remove the illness and cure, for You are the Healer, there is no cure but Your cure",
            category = "Health",
            benefit = "Seeking healing from Allah"
        ),
        DuaItem(
            id = 8,
            title = "Guidance",
            arabic = "اللَّهُمَّ اهْدِنِي وَسَدِّدْنِي",
            translation = "O Allah, guide me and direct me to the right path",
            category = "Guidance",
            benefit = "Seeking guidance from Allah"
        ),
        DuaItem(
            id = 9,
            title = "Family Wellbeing",
            arabic = "اللَّهُمَّ بَارِكْ لِي فِي أَهْلِي وَمَالِي",
            translation = "O Allah, bless my family and my wealth",
            category = "Family",
            benefit = "Blessings upon family"
        ),
        DuaItem(
            id = 10,
            title = "Provisions",
            arabic = "اللَّهُمَّ ارْزُقْنِي وَبَارِكْ لِي فِيمَا رَزَقْتَنِي",
            translation = "O Allah, provide for me and bless what You have given me",
            category = "Sustenance",
            benefit = "Seeking provisions and barakah"
        ),
        DuaItem(
            id = 11,
            title = "Travel Prayer",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ وَكَآبَةِ الْمَنْظَرِ",
            translation = "O Allah, I seek refuge in You from the difficulties of travel and the bleakness of the view",
            category = "Travel",
            benefit = "Protection during travel"
        ),
        DuaItem(
            id = 12,
            title = "Before Sleep",
            arabic = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ",
            translation = "In Your name, my Lord, I lay down my side and by You I raise it",
            category = "Evening",
            benefit = "Protection during sleep"
        )
    )

    val filteredDuas = if (selectedCategory != null) {
        duas.filter { it.category == selectedCategory }
    } else {
        duas
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dua Library") },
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
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                item {
                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") }
                        )
                        FilterChip(
                            selected = selectedCategory == "Morning",
                            onClick = { selectedCategory = "Morning" },
                            label = { Text("Morning") }
                        )
                        FilterChip(
                            selected = selectedCategory == "Evening",
                            onClick = { selectedCategory = "Evening" },
                            label = { Text("Evening") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == "Prayer",
                            onClick = { selectedCategory = "Prayer" },
                            label = { Text("Prayer") }
                        )
                        FilterChip(
                            selected = selectedCategory == "Protection",
                            onClick = { selectedCategory = "Protection" },
                            label = { Text("Protection") }
                        )
                        FilterChip(
                            selected = selectedCategory == "Forgiveness",
                            onClick = { selectedCategory = "Forgiveness" },
                            label = { Text("Forgiveness") }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(filteredDuas) { dua ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                expandedDuaId = if (expandedDuaId == dua.id) null else dua.id
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dua.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    AssistChip(
                                        onClick = { selectedCategory = dua.category },
                                        label = { Text(dua.category, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Icon(
                                    imageVector = if (expandedDuaId == dua.id) 
                                        Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand"
                                )
                            }

                            if (expandedDuaId == dua.id) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = dua.arabic,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 24.sp
                                    ),
                                    textAlign = TextAlign.Right,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = dua.translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Benefit: ${dua.benefit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
