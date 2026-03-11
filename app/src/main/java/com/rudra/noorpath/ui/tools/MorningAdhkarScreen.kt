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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class AdhkarItem(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val reference: String,
    val count: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorningAdhkarScreen(navController: NavController) {
    var completedAdhkar by remember { mutableStateOf(setOf<Int>()) }

    val morningAdhkar = listOf(
        AdhkarItem(
            id = 1,
            arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ",
            transliteration = "Asbahna wa asbaha al-mulku lillah",
            translation = "We have entered sovereignty belongs to Allah the morning and all",
            reference = "Abu Dawud",
            count = 1
        ),
        AdhkarItem(
            id = 2,
            arabic = "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا",
            transliteration = "Allahumma bika asbahna wa bika amsayna",
            translation = "O Allah, by You we enter the morning and by You we enter the evening",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 3,
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllah wa bihamdihi",
            translation = "Glory be to Allah and praise be to Him",
            reference = "Muslim",
            count = 100
        ),
        AdhkarItem(
            id = 4,
            arabic = "سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "SubhanAllah al-Azeem",
            translation = "Glory be to Allah, the Greatest",
            reference = "Bukhari",
            count = 33
        ),
        AdhkarItem(
            id = 5,
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَمَا أَمَاتَنَا",
            transliteration = "Alhamdu lillahi alladhi ahyana ba'da ma amatana",
            translation = "Praise be to Allah who gave us life after causing us to die",
            reference = "Bukhari",
            count = 1
        ),
        AdhkarItem(
            id = 6,
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "La ilaha illAllah wahdahu la sharika lahu",
            translation = "There is no god but Allah, Alone, without partner",
            reference = "Bukhari",
            count = 10
        ),
        AdhkarItem(
            id = 7,
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ الشَّيْطَانِ الرَّجِيمِ",
            transliteration = "Allahumma inni a'udhu bika min al-Shaytan al-Rajeem",
            translation = "O Allah, I seek refuge in You from the accursed Satan",
            reference = "Abu Dawud",
            count = 1
        ),
        AdhkarItem(
            id = 8,
            arabic = "اللَّهُمَّ عَافِنِي فِي بَدَنِي",
            transliteration = "Allahumma 'afini fi badani",
            translation = "O Allah, keep my body healthy",
            reference = "Tirmidhi",
            count = 1
        ),
        AdhkarItem(
            id = 9,
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا",
            transliteration = "Allahumma inni as'alukna 'ilman nafi'an",
            translation = "O Allah, I ask You for beneficial knowledge",
            reference = "Ibn Majah",
            count = 1
        ),
        AdhkarItem(
            id = 10,
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ",
            transliteration = "HasbiyAllah la ilaha illa huwa 'alayhi tawakkaltu",
            translation = "Allah is sufficient for me; there is no god but Him. In Him I put my trust",
            reference = "Tirmidhi",
            count = 7
        ),
        AdhkarItem(
            id = 11,
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ",
            transliteration = "A'udhu bikalimatAllah al-tammat",
            translation = "I seek refuge in the perfect words of Allah",
            reference = "Abu Dawud",
            count = 3
        ),
        AdhkarItem(
            id = 12,
            arabic = "اللَّهُمَّ اجْعَلْنِي مِنْ التَّوَّابِينَ",
            transliteration = "Allahumma ja'ni min al-tawwabin",
            translation = "O Allah, make me from those who turn to You in repentance",
            reference = "Mustadrak",
            count = 1
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Morning Adhkar") },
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
            val progress = completedAdhkar.size.toFloat() / morningAdhkar.size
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
                        text = "${completedAdhkar.size}/${morningAdhkar.size}",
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
                items(morningAdhkar) { adhkar ->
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
