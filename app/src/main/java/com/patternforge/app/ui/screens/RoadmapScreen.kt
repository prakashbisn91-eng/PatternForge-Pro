package com.patternforge.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patternforge.app.model.PatternDomain
import com.patternforge.app.model.PatternProgressState
import com.patternforge.app.ui.components.CognitiveRadarCanvas
import java.time.LocalDate

@Composable
fun RoadmapScreen(state: PatternProgressState) {
    var tab by remember { mutableIntStateOf(0) }

    val phases = listOf(
        Triple("Phase 1 (Days 1–90)", "Target ELO 1250 • Visual & Numerical Fluency", "Daily 10-Round Adaptive Workout + Raven Matrix, Sequences & Flash Chunking. Zero rushing — read every hidden rule!"),
        Triple("Phase 2 (Days 91–180)", "Target ELO 1600 • Multi-Rule Synthesis & Speed", "Add 60s Hyper-Blitz daily + Bongard Induction, Ciphers & Chart Regimes. Spot 2–3 simultaneous variables at once."),
        Triple("Phase 3 (Days 181–270)", "Target ELO 1950 • Noise Filtering & Transfer", "Master 5×5 Anomaly Grids, Deductive Logic Matrices & Real-World Signals (Chess, Markets, Behavioral Baselines)."),
        Triple("Phase 4 (Days 271–365)", "Target ELO 2250+ • Extraordinary Intuition", "Grandmaster Tier-4 matrices & blind synthesis. Pattern recognition becomes automatic sub-second intuition!")
    )

    val cognitiveLaws = listOf(
        Pair("1. Grandmaster Chunking", "Ordinary mind 12 alag cheezein dekhta hai; extraordinary mind unhe 3 structured chunks mein group kar deta hai. Flash Chunking daily karo."),
        Pair("2. Hunt the Invariant First", "Badalne wali cheezon se pehle ye dekho ki KYA NAHI BADAL RAHA (shape count, parity, sum, symmetry, ratio)."),
        Pair("3. Dual-Stream Separation", "Agar sequence confusing lage, odd positions (1,3,5) aur even positions (2,4,6) ko alag-alag stream bana kar check karo."),
        Pair("4. Baseline Before Signal", "Psychology, markets, ya data mein koi bhi single event signal nahi hota — pehle normal baseline dekho, phir deviation pakdo."),
        Pair("5. Counter-Examples Define the Law", "Bongard Induction ka golden rule: sirf Set A mat dekho — Set B (jo fail hua) asli boundary dikhata hai."),
        Pair("6. Base-Rate Anchoring (Bayes)", "Rare events mein false positives true positives se 10x zyada ho sakte hain. Hamesha base rate pehle check karo."),
        Pair("7. Regime vs. Noise", "Chart ya life mein random fluctuations (noise) aur structural shifts (regime breakout / mean reversion) ko alag pehchano."),
        Pair("8. Inversion & Elimination", "Jab direct answer na dikhe, 3 impossible options ko constraint violation se eliminate karo — jo bachega wahi truth hai.")
    )

    // 6-axis cognitive profile for the hexagonal radar
    val radarAxes = listOf(
        "Visual" to ((state.eloFor(PatternDomain.RAVEN_MATRIX) - 800f) / 1400f).coerceIn(0.15f, 1f),
        "Spatial" to ((state.eloFor(PatternDomain.SPATIAL_ROTATION) - 800f) / 1400f).coerceIn(0.15f, 1f),
        "Memory" to ((state.eloFor(PatternDomain.FLASH_CHUNKING) - 800f) / 1400f).coerceIn(0.15f, 1f),
        "Numeric" to ((state.eloFor(PatternDomain.SEQUENCE_DECODER) - 800f) / 1400f).coerceIn(0.15f, 1f),
        "Logic" to (((state.eloFor(PatternDomain.RULE_INDUCTION) + state.eloFor(PatternDomain.DEDUCTION_MATRIX)) / 2f - 800f) / 1400f).coerceIn(0.15f, 1f),
        "Signals" to (((state.eloFor(PatternDomain.CHART_REGIMES) + state.eloFor(PatternDomain.REAL_WORLD_SIGNALS)) / 2f - 800f) / 1400f).coerceIn(0.15f, 1f)
    )

    val badges = state.badges()
    val unlockedCount = badges.count { it.unlocked }
    val todayEpoch = remember { LocalDate.now().toEpochDay() }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Radar & 365") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Badges & Laws") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Error Lab (${state.missedLogs.size})") })
        }

        when (tab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 365-Day Progress Card
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("365-Day Extraordinary Journey • Day ${state.dayNumber365}/365", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                LinearProgressIndicator(
                                    progress = { (state.dayNumber365 / 365f).coerceIn(0.02f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Text(
                                    "Rank: ${state.rankTitle()} (ELO ${state.patternElo}) • Workouts: ${state.dailyWorkoutsCompleted}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Live Hexagonal Cognitive Radar Chart
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Live Cognitive Radar (6 Dimensions)", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CognitiveRadarCanvas(
                                        normalizedScores = radarAxes.map { it.second },
                                        accent = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(196.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    radarAxes.take(3).forEach { (label, score) ->
                                        Text("$label ${(score * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    radarAxes.drop(3).forEach { (label, score) ->
                                        Text("$label ${(score * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    // 28-Day Neural Consistency Heatmap
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("28-Day Consistency Heatmap", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Text("${state.activeDayHistory.size} active days", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (week in 0 until 4) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            for (d in 0 until 7) {
                                                val offset = (27 - (week * 7 + d)).toLong()
                                                val dayEpoch = todayEpoch - offset
                                                val active = dayEpoch in state.activeDayHistory || (offset == 0L && state.todaySolved > 0)
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(22.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            if (active) Color(0xFF10B981)
                                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("10-Domain Pattern ELO Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }

                    items(PatternDomain.entries, key = { it.name }) { dom ->
                        val elo = state.eloFor(dom)
                        val pct = ((elo - 800f) / 1600f).coerceIn(0.05f, 1f)
                        val accent = Color(dom.accentHex)
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(dom.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("ELO $elo", fontWeight = FontWeight.ExtraBold, color = accent, fontSize = 13.sp)
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    color = accent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }

                    item {
                        Text("4-Quarter Transformation Protocol", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }

                    items(phases) { (title, sub, desc) ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(title, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Text(sub, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24))
                            Text("Achievement Badges ($unlockedCount/${badges.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    items(badges, key = { it.id }) { badge ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (badge.unlocked) Color(0xFF10B981).copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (badge.unlocked) Color(0xFF10B981) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (badge.unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (badge.unlocked) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(badge.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Text(badge.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Color(0xFF38BDF8))
                            Text("8 Cognitive Laws of Pattern Mastery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    items(cognitiveLaws) { (lawTitle, lawBody) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(lawTitle, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Text(lawBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            else -> {
                if (state.missedLogs.isEmpty()) {
                    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                        Text("Error Lab Clean!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF10B981))
                        Text(
                            "Jab bhi koi pattern galat hoga, uska exact hidden rule yahan save ho jayega taaki tumhara brain use permanent seekh le.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.missedLogs, key = { it.id }) { log ->
                            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEF4444).copy(alpha = 0.16f)) {
                                            Text(log.domainName, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text("Day ${log.dayLogged}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(log.prompt, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(log.hiddenRule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
