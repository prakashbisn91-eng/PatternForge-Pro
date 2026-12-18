package com.patternforge.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patternforge.app.engine.PatternEngine
import com.patternforge.app.model.PatternProgressState
import com.patternforge.app.utils.SoundFx
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun BlitzScreen(
    state: PatternProgressState,
    onFinishBlitz: (Int, Int) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var hearts by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var currentQ by remember { mutableStateOf(PatternEngine.generateBlitzQuestionV2(state.patternElo, Random(System.nanoTime()))) }
    var feedback by remember { mutableStateOf("") }

    LaunchedEffect(running) {
        while (running && timeLeft > 0 && hearts > 0) {
            delay(1000)
            timeLeft--
        }
        if (running && (timeLeft <= 0 || hearts <= 0)) {
            running = false
            finished = true
            onFinishBlitz(score, maxCombo)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("60s Hyper-Recognition Blitz", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)

        if (!running && !finished) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(56.dp))
                    Text("Rapid Intuition Mode v2.0", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "60 seconds • 3 Hearts • 5 Fast Domains (Sequences, Bongard, Ciphers, Deduction, Real Signals) • 2x / 3x / 5x Combo Multipliers!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("All-Time Best: ${state.bestBlitzScore} pts (Max Combo ${state.bestBlitzCombo})", fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                    Button(
                        onClick = {
                            timeLeft = 60; hearts = 3; score = 0; combo = 0; maxCombo = 0; feedback = ""
                            currentQ = PatternEngine.generateBlitzQuestionV2(state.patternElo, Random(System.nanoTime()))
                            finished = false; running = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Text("Start 60s Blitz", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        } else if (finished) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, Color(0xFF38BDF8))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Blitz Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("$score pts", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF38BDF8))
                    Text("Max Combo: ${maxCombo}x • Personal Best: ${maxOf(score, state.bestBlitzScore)}", fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = {
                            timeLeft = 60; hearts = 3; score = 0; combo = 0; maxCombo = 0; feedback = ""
                            currentQ = PatternEngine.generateBlitzQuestionV2(state.patternElo, Random(System.nanoTime()))
                            finished = false; running = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("⏱ ${timeLeft}s", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = if (timeLeft <= 10) Color(0xFFEF4444) else Color(0xFF38BDF8))
                Row {
                    repeat(3) { i ->
                        Icon(
                            if (i < hearts) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text("Score: $score (${combo}x)", fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
            }

            if (feedback.isNotEmpty()) {
                Text(feedback, fontWeight = FontWeight.Bold, color = if (feedback.startsWith("✓")) Color(0xFF10B981) else Color(0xFFEF4444))
            }

            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${currentQ.domain.shortTitle} • ${currentQ.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(currentQ.prompt, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    if (currentQ.setAExamples.isNotEmpty()) {
                        Text("SET A ✓: ${currentQ.setAExamples.joinToString(", ")}", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("SET B ✗: ${currentQ.setBExamples.joinToString(", ")}", color = Color(0xFFEF4444), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            currentQ.options.forEachIndexed { idx, opt ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (idx == currentQ.correctIndex) {
                                combo++
                                if (combo > maxCombo) maxCombo = combo
                                val mult = when {
                                    combo >= 8 -> 5
                                    combo >= 4 -> 3
                                    combo >= 2 -> 2
                                    else -> 1
                                }
                                val gain = 20 * mult
                                score += gain
                                feedback = "✓ +$gain pts (${mult}x!)"
                                SoundFx.playCorrect(state.settings.soundEnabled)
                            } else {
                                combo = 0
                                hearts--
                                feedback = "✗ Correct: ${currentQ.options[currentQ.correctIndex]}"
                                SoundFx.playWrong(state.settings.soundEnabled)
                            }
                            if (hearts > 0) {
                                currentQ = PatternEngine.generateBlitzQuestionV2(state.patternElo, Random(System.nanoTime()))
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Text("${'A' + idx}.  $opt", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
