package com.patternforge.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patternforge.app.model.PatternDomain
import com.patternforge.app.model.PatternProgressState

@Composable
fun RoadmapScreen(state: PatternProgressState) {
    var tab by remember { mutableIntStateOf(0) }
    val phases = listOf(
        Triple("Phase 1 (Days 1–90)", "Target ELO 1250 • Visual & Numerical Fluency", "Daily 15 drills across Raven Matrix, Sequences & Spatial Radar. Zero rushing — read every hidden rule!"),
        Triple("Phase 2 (Days 91–180)", "Target ELO 1600 • Multi-Rule Synthesis & Speed", "Add 60s Hyper-Blitz daily + Bongard Rule Induction. Train spotting 2–3 simultaneous variables at once."),
        Triple("Phase 3 (Days 181–270)", "Target ELO 1950 • Noise Filtering & Transfer", "Master 5×5 Anomaly Grids + Real-World Signals (Chess, Markets, Behavioral Baselines, Bayes Base Rates)."),
        Triple("Phase 4 (Days 271–365)", "Target ELO 2250+ • Extraordinary Intuition", "Grandmaster Tier-4 matrices & blind synthesis. Pattern recognition becomes automatic sub-second intuition!")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("365-Day Plan & ELO") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Error Lab (${state.missedLogs.size})") })
        }

        if (tab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            Text("Current Rank: ${state.rankTitle()} (ELO ${state.patternElo})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Text("6-Domain Pattern ELO Radar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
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
        } else {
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
