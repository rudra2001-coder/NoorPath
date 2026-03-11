package com.rudra.noorpath.ui.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

data class HajjStep(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val details: String,
    val duas: List<Pair<String, String>>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HajjGuideScreen(navController: NavController) {
    var expandedStep by remember { mutableStateOf<Int?>(null) }

    val hajjSteps = listOf(
        HajjStep(
            stepNumber = 1,
            title = " Ihram",
            description = "Entering the state of sacredness",
            details = "Before entering Makkah, pilgrims enter the state of Ihram by wearing the white seamless garments (two sheets for men) and making the intention (niyyah) for Hajj. Men cannot wear stitched clothing, cover their head, or use perfume. Women can wear any modest clothing but cannot wear gloves or face veil.",
            duas = listOf(
                "Intention" to "Labbayk Allahumma Hajjan (Here I am, O Allah, performing Hajj)"
            )
        ),
        HajjStep(
            stepNumber = 2,
            title = "Tawaf al-Qudum",
            description = "Arrival circuit of the Kaaba",
            details = "Upon entering Makkah, pilgrims perform Tawaf - walking seven times counterclockwise around the Kaaba, starting from the Black Stone (Hajar al-Aswad). Each circuit begins and ends at the Black Stone. While performing Tawaf, pilgrims should recite: \"SubhanAllah walhamdulillah wa la ilaha illAllah wallahu Akbar\"",
            duas = listOf(
                "Tawaf Recitation" to "سبحان الله والحمد لله ولا إله إلا الله والله أكبر"
            )
        ),
        HajjStep(
            stepNumber = 3,
            title = "Sa'i",
            description = "Walking between Safa and Marwah",
            details = "Pilgrims walk seven times between the hills of Safa and Marwah, commemorating Hagar's search for water for her son Ismail. The distance is about 400 meters. This ritual commemorates the tests and struggles of Prophet Ibrahim's family.",
            duas = listOf(
                "Sa'i Recitation" to "إنَّ الصَّفَا وَالْمَرْوَةَ مِنْ شَعَائِرِ اللَّهِ"
            )
        ),
        HajjStep(
            stepNumber = 4,
            title = "Wuquf at Arafat",
            description = "Standing at Mount Arafat",
            details = "This is the most essential pillar of Hajj. On the 9th of Dhul Hijjah, pilgrims stand at Arafat from after Dhuhr prayer until sunset, making supplications and remembering Allah. This is the day of forgiveness and the completion of Hajj. The Prophet Muhammad (peace be upon him) delivered his farewell sermon here.",
            duas = listOf(
                "Dua of the Day" to "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ"
            )
        ),
        HajjStep(
            stepNumber = 5,
            title = "Muzdalifah",
            description = "Night stay and collecting pebbles",
            details = "After leaving Arafat, pilgrims stop at Muzdalifah to spend the night and collect seven pebbles for the stoning ritual at Mina. Women, children, and the elderly can leave Muzdalifah after midnight, but others should stay until Fajr prayer.",
            duas = listOf(
                "Night Recitation" to "رَبَّنَا تَقَبَّلْ مِنَّا"
            )
        ),
        HajjStep(
            stepNumber = 6,
            title = "Ramy al-Jamarat",
            description = "Stoning the pillars",
            details = "On the 10th of Dhul Hijjah, pilgrims throw seven pebbles at the largest pillar (Jamarat al-Aqaba) in Mina,象征性地击打撒旦。这是在黎明后完成的。",
            duas = listOf(
                "Stoning Recitation" to "بِسْمِ اللَّهِ وَاللَّهُ أَكْبَرُ"
            )
        ),
        HajjStep(
            stepNumber = 7,
            title = "Qurbani",
            description = "Sacrifice of an animal",
            details = "After stoning, pilgrims perform Qurbani (sacrifice) - slaughtering an animal (sheep, goat, cow, or camel) to commemorate Prophet Ibrahim's willingness to sacrifice his son. The meat is distributed to the poor and neighbors.",
            duas = listOf(
                "Sacrifice Dua" to "بِسْمِ اللَّهِ اللَّهُمَّ تَقَبَّلْ مِنِّي"
            )
        ),
        HajjStep(
            stepNumber = 8,
            title = "Halq or Taqsir",
            description = "Shaving or cutting hair",
            details = "After the sacrifice, pilgrims either shave their heads completely (halq) or cut their hair short (taqsir). Women only cut a small portion of their hair. This signifies the end of the state of Ihram for this ritual.",
            duas = listOf(
                "Dua after cutting" to "اللَّهُمَّ تَقَبَّلْ حَجَّنَا"
            )
        ),
        HajjStep(
            stepNumber = 9,
            title = "Tawaf al-Ifadah",
            description = "Circuit after sacrifice",
            details = "This Tawaf is performed after the sacrifice and is one of the essential pillars of Hajj. It can be performed anytime between the 10th and 12th of Dhul Hijjah. Pilgrims return to the Kaaba for another seven circuits.",
            duas = listOf(
                "Tawaf Recitation" to "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً"
            )
        ),
        HajjStep(
            stepNumber = 10,
            title = "Sa'i (again)",
            description = "Final walking between Safa and Marwah",
            details = "If Sa'i was not performed earlier, or to complete the Hajj, pilgrims perform Sa'i again. This is not required if it was done before, but doing it again is recommended (mustahabb).",
            duas = listOf(
                "Sa'i Recitation" to "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ"
            )
        ),
        HajjStep(
            stepNumber = 11,
            title = "Stoning the three Jamarat",
            description = "Stoning on subsequent days",
            details = "On the 11th and 12th of Dhul Hijjah, pilgrims stone all three pillars (seven pebbles each). They should stone in the afternoon. If staying until the 12th, they must leave Mina before sunset.",
            duas = listOf(
                "Stoning Recitation" to "اللَّهُمَّ اجْعَلْهُ حَجًّا مَقْبُولًا"
            )
        ),
        HajjStep(
            stepNumber = 12,
            title = "Tawaf al-Wada'",
            description = "Farewell circuit",
            details = "Before leaving Makkah, pilgrims perform a final Tawaf as a farewell to the Holy Mosque. This is the last ritual of Hajj. The pilgrim should leave Makkah after performing this Tawaf.",
            duas = listOf(
                "Farewell Dua" to "اللَّهُمَّ أَعِدْنِي وَاحْفَظْنِي"
            )
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hajj Guide") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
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
                            text = "Hajj Steps",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hajj is performed during the 8th to 12th of Dhul Hijjah. Follow these steps to complete your pilgrimage.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(hajjSteps) { step ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedStep = if (expandedStep == step.stepNumber) null else step.stepNumber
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = step.stepNumber.toString(),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(
                                imageVector = if (expandedStep == step.stepNumber) 
                                    Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Expand"
                            )
                        }

                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        if (expandedStep == step.stepNumber) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = step.details,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (step.duas.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Important Duas:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                step.duas.forEach { (title, dua) ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = dua,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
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
                            text = "Important Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• Make sincere intention for Allah\n• Be respectful and patient\n• Follow the guidance of the Prophet (PBUH)\n• Maintain Ihram restrictions\n• Distribute sacrificial meat\n• Seek forgiveness throughout",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}
