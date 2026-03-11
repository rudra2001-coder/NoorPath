package com.rudra.noorpath.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EveningAdhkarScreen(navController: NavController) {
    var completedAdhkar by remember { mutableStateOf(setOf<Int>()) }

    val eveningAdhkar = listOf(
        AdhkarItem(
            id = 1,
            arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ",
            transliteration = "Amsayna wa amsa al-mulku lillah",
            translation = "We have entered the evening and all sovereignty belongs to Allah",
            reference = "Abu Dawud",
            count = 1
        ),
        AdhkarItem(
            id = 2,
            arabic = "اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ نُصْبِحُ",
            transliteration = "Allahumma bika amsayna wa bika nusbih",
            translation = "O Allah, by You we enter the evening and by You we enter the morning",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 3,
            arabic = "اللَّهُمَّ أَعِظْمْ لِي مِنْ عُقُوبَتِكَ",
            transliteration = "Allahumma a'zim li min 'uqubatik",
            translation = "O Allah, make the punishment due to me severe",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 4,
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            transliteration = "A'udhu bikalimat Allah al-tammat min sharr ma khalaq",
            translation = "I seek refuge in the perfect words of Allah from the evil of what He created",
            reference = "Bukhari",
            count = 3
        ),
        AdhkarItem(
            id = 5,
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ الْهَمِّ وَالْحُزْنِ",
            transliteration = "Allahumma inni a'udhu bika min al-hamm wal-huzn",
            translation = "O Allah, I seek refuge in You from grief and sadness",
            reference = "Abu Dawud",
            count = 1
        ),
        AdhkarItem(
            id = 6,
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ الْعَجْزِ وَالْكَسَلِ",
            transliteration = "Allahumma inni a'udhu bika min al-'ajz wal-kasal",
            translation = "O Allah, I seek refuge in You from inability and laziness",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 7,
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ الْجُبُنِ وَالْبُخْلِ",
            transliteration = "Allahumma inni a'udhu bika min al-jubn wal-bukhl",
            translation = "O Allah, I seek refuge in You from cowardice and miserliness",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 8,
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya",
            translation = "In Your name, O Allah, I die and live",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 9,
            arabic = "سُبْحَانَ اللَّهِ بَلْدَ مَرَّةً",
            transliteration = "SubhanAllah balda marrah",
            translation = "Glorified is Allah (33 times)",
            reference = "Bukhari",
            count = 33
        ),
        AdhkarItem(
            id = 10,
            arabic = "الْحَمْدُ لِلَّهِ بَلْدَ مَرَّةً",
            transliteration = "Alhamdu lillahi balda marrah",
            translation = "Praise be to Allah (33 times)",
            reference = "Bukhari",
            count = 33
        ),
        AdhkarItem(
            id = 11,
            arabic = "اللَّهُ أَكْبَرُ بَلْدَ مَرَّةً",
            transliteration = "Allahu Akbar balda marrah",
            translation = "Allah is the Greatest (33 times)",
            reference = "Bukhari",
            count = 33
        ),
        AdhkarItem(
            id = 12,
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "La ilaha illAllah wahdahu la sharika lahu",
            translation = "There is no god but Allah, Alone, without partner",
            reference = "Bukhari",
            count = 1
        ),
        AdhkarItem(
            id = 13,
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ",
            transliteration = "Allahumma anta Rabbi la ilaha illa anta",
            translation = "O Allah, You are my Lord, there is no god but You",
            reference = "Bukhari",
            count = 1
        ),
        AdhkarItem(
            id = 14,
            arabic = "آمَنْتُ بِاللَّهِ وَبِرَسُولِهِ",
            transliteration = "Amantu billahi wa bi-rasulihi",
            translation = "I believe in Allah and His Messenger",
            reference = "Bukhari",
            count = 1
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evening Adhkar") },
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
            val progress = completedAdhkar.size.toFloat() / eveningAdhkar.size
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${completedAdhkar.size}/${eveningAdhkar.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(MaterialTheme.shapes.small),
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(eveningAdhkar) { adhkar ->
                    val isCompleted = completedAdhkar.contains(adhkar.id)
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                completedAdhkar = if (isCompleted) {
                                    completedAdhkar - adhkar.id
                                } else {
                                    completedAdhkar + adhkar.id
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCompleted)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCompleted)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Completed",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text(
                                        text = adhkar.count.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = adhkar.arabic,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = adhkar.transliteration,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = adhkar.translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Reference: ${adhkar.reference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
