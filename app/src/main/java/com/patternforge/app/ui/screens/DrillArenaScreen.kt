package com.patternforge.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patternforge.app.engine.PatternEngine
import com.patternforge.app.model.PatternDomain
import com.patternforge.app.model.PatternProgressState
import com.patternforge.app.ui.components.AnomalyCellCanvas
import com.patternforge.app.ui.components.MatrixCellCanvas
import com.patternforge.app.ui.components.SpatialGridCanvas
import com.patternforge.app.utils.SoundFx
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrillArenaScreen(
    domain: PatternDomain,
    state: PatternProgressState,
    onBack: () -> Unit,
    onRecordResult: (PatternDomain, Boolean, String, String, Int) -> Unit
) {
    val domainElo = state.eloFor(domain)
    val tier = PatternEngine.eloToTier(domainElo)
    var roundKey by remember { mutableIntStateOf(0) }
    var sessionStreak by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(domain.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text(
                            "Domain ELO: $domainElo • Tier $tier • Streak: $sessionStreak",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
        ) {
            when (domain) {
                PatternDomain.RAVEN_MATRIX -> RavenDrillView(
                    elo = domainElo,
                    roundKey = roundKey,
                    soundEnabled = state.settings.soundEnabled,
                    onAnswered = { ok, prompt, rule ->
                        sessionStreak = if (ok) sessionStreak + 1 else 0
                        onRecordResult(domain, ok, prompt, rule, 25)
                    },
                    onNext = { roundKey++ }
                )
                PatternDomain.SPATIAL_ROTATION -> SpatialDrillView(
                    elo = domainElo,
                    roundKey = roundKey,
                    soundEnabled = state.settings.soundEnabled,
                    onAnswered = { ok, prompt, rule ->
                        sessionStreak = if (ok) sessionStreak + 1 else 0
                        onRecordResult(domain, ok, prompt, rule, 25)
                    },
                    onNext = { roundKey++ }
                )
                PatternDomain.ANOMALY_HUNTER -> AnomalyDrillView(
                    elo = domainElo,
                    roundKey = roundKey,
                    soundEnabled = state.settings.soundEnabled,
                    onAnswered = { ok, prompt, rule ->
                        sessionStreak = if (ok) sessionStreak + 1 else 0
                        onRecordResult(domain, ok, prompt, rule, 25)
                    },
                    onNext = { roundKey++ }
                )
                else -> TextPatternDrillView(
                    domain = domain,
                    elo = domainElo,
                    roundKey = roundKey,
                    soundEnabled = state.settings.soundEnabled,
                    onAnswered = { ok, prompt, rule ->
                        sessionStreak = if (ok) sessionStreak + 1 else 0
                        onRecordResult(domain, ok, prompt, rule, 22)
                    },
                    onNext = { roundKey++ }
                )
            }
        }
    }
}

@Composable
private fun RavenDrillView(
    elo: Int,
    roundKey: Int,
    soundEnabled: Boolean,
    onAnswered: (Boolean, String, String) -> Unit,
    onNext: () -> Unit
) {
    val puzzle = remember(roundKey) { PatternEngine.generateRavenPuzzle(elo, Random(System.nanoTime())) }
    var selected by remember(roundKey) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "3×3 Raven's Matrix (Tier ${puzzle.tier}): Missing bottom-right (?) tile decode karo!",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
            border = BorderStroke(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until 3) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until 3) {
                            val cell = puzzle.grid[r * 3 + c]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (cell == null) Color(0xFF1E1B4B) else Color(0xFF111827)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (cell != null) {
                                    MatrixCellCanvas(cell)
                                } else if (selected != null) {
                                    MatrixCellCanvas(puzzle.options[puzzle.correctIndex])
                                } else {
                                    Text("?", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF38BDF8))
                                }
                            }
                        }
                    }
                }
            }
        }

        Text("Choose the exact missing tile:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            puzzle.options.forEachIndexed { idx, spec ->
                val isCorrect = idx == puzzle.correctIndex
                val isPicked = selected == idx
                val border = when {
                    selected == null -> Color.White.copy(alpha = 0.2f)
                    isCorrect -> Color(0xFF10B981)
                    isPicked -> Color(0xFFEF4444)
                    else -> Color.White.copy(alpha = 0.1f)
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickable(enabled = selected == null) {
                            selected = idx
                            val ok = idx == puzzle.correctIndex
                            if (ok) SoundFx.playCorrect(soundEnabled) else SoundFx.playWrong(soundEnabled)
                            onAnswered(ok, "Raven Matrix Tier ${puzzle.tier}", puzzle.ruleExplanation)
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(if (selected != null && (isCorrect || isPicked)) 2.5.dp else 1.dp, border)
                ) {
                    MatrixCellCanvas(spec, modifier = Modifier.padding(6.dp))
                }
            }
        }

        if (selected != null) {
            RuleRevealCard(
                isCorrect = selected == puzzle.correctIndex,
                explanation = puzzle.ruleExplanation,
                onNext = onNext
            )
        }
    }
}

@Composable
private fun SpatialDrillView(
    elo: Int,
    roundKey: Int,
    soundEnabled: Boolean,
    onAnswered: (Boolean, String, String) -> Unit,
    onNext: () -> Unit
) {
    val puzzle = remember(roundKey) { PatternEngine.generateSpatialPuzzle(elo, Random(System.nanoTime())) }
    var selected by remember(roundKey) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Target constellation ko mentally ${puzzle.rotationDegrees}° clockwise rotate karo — MIRROR imposters se bacho!",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier.size(165.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
                border = BorderStroke(1.5.dp, Color(0xFF818CF8))
            ) {
                SpatialGridCanvas(puzzle.targetCells, Color(0xFF818CF8), Modifier.padding(12.dp))
            }
        }

        Text("Select the EXACT rotated match (not mirrored):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 2) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0 until 2) {
                        val idx = row * 2 + col
                        val grid = puzzle.optionGrids[idx]
                        val isCorrect = idx == puzzle.correctIndex
                        val isPicked = selected == idx
                        val border = when {
                            selected == null -> Color.White.copy(alpha = 0.2f)
                            isCorrect -> Color(0xFF10B981)
                            isPicked -> Color(0xFFEF4444)
                            else -> Color.White.copy(alpha = 0.1f)
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.15f)
                                .clickable(enabled = selected == null) {
                                    selected = idx
                                    val ok = idx == puzzle.correctIndex
                                    if (ok) SoundFx.playCorrect(soundEnabled) else SoundFx.playWrong(soundEnabled)
                                    onAnswered(ok, "Spatial Rotation ${puzzle.rotationDegrees}°", puzzle.explanation)
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(if (selected != null && (isCorrect || isPicked)) 2.5.dp else 1.dp, border)
                        ) {
                            SpatialGridCanvas(grid, Color(0xFF38BDF8), Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }

        if (selected != null) {
            RuleRevealCard(
                isCorrect = selected == puzzle.correctIndex,
                explanation = puzzle.explanation,
                onNext = onNext
            )
        }
    }
}

@Composable
private fun AnomalyDrillView(
    elo: Int,
    roundKey: Int,
    soundEnabled: Boolean,
    onAnswered: (Boolean, String, String) -> Unit,
    onNext: () -> Unit
) {
    val puzzle = remember(roundKey) { PatternEngine.generateAnomalyPuzzle(elo, Random(System.nanoTime())) }
    var picked by remember(roundKey) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Signal-in-Noise Scan: Poori grid ek hidden rule follow kar rahi hai — sirf EK outlier tile tap karo!",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(puzzle.ruleHint, style = MaterialTheme.typography.labelMedium, color = Color(0xFF10B981))

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
            border = BorderStroke(1.5.dp, Color(0xFF10B981).copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (r in 0 until puzzle.gridSize) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        for (c in 0 until puzzle.gridSize) {
                            val idx = r * puzzle.gridSize + c
                            val isAnomaly = idx == puzzle.anomalyIndex
                            val isPicked = picked == idx
                            val bg = when {
                                picked != null && isAnomaly -> Color(0xFF065F46)
                                picked != null && isPicked -> Color(0xFF7F1D1D)
                                else -> Color(0xFF111827)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .clickable(enabled = picked == null) {
                                        picked = idx
                                        val ok = idx == puzzle.anomalyIndex
                                        if (ok) SoundFx.playCorrect(soundEnabled) else SoundFx.playWrong(soundEnabled)
                                        onAnswered(ok, "Anomaly ${puzzle.gridSize}x${puzzle.gridSize} Scan", puzzle.explanation)
                                    }
                                    .padding(4.dp)
                            ) {
                                AnomalyCellCanvas(puzzle.cells[idx])
                            }
                        }
                    }
                }
            }
        }

        if (picked != null) {
            RuleRevealCard(
                isCorrect = picked == puzzle.anomalyIndex,
                explanation = puzzle.explanation,
                onNext = onNext
            )
        }
    }
}

@Composable
private fun TextPatternDrillView(
    domain: PatternDomain,
    elo: Int,
    roundKey: Int,
    soundEnabled: Boolean,
    onAnswered: (Boolean, String, String) -> Unit,
    onNext: () -> Unit
) {
    val q = remember(roundKey) {
        val rng = Random(System.nanoTime())
        when (domain) {
            PatternDomain.SEQUENCE_DECODER -> PatternEngine.generateSequenceQuestion(elo, rng)
            PatternDomain.RULE_INDUCTION -> PatternEngine.generateBongardQuestion(rng)
            else -> PatternEngine.generateRealWorldQuestion(rng)
        }
    }
    var selected by remember(roundKey) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(q.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text(q.prompt, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)

                if (q.setAExamples.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.16f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SET A ✓ (Obeys)", fontWeight = FontWeight.ExtraBold, color = Color(0xFF10B981), fontSize = 12.sp)
                                q.setAExamples.forEach { Text("• $it", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.16f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SET B ✗ (Breaks)", fontWeight = FontWeight.ExtraBold, color = Color(0xFFEF4444), fontSize = 12.sp)
                                q.setBExamples.forEach { Text("• $it", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            }
                        }
                    }
                }
            }
        }

        q.options.forEachIndexed { idx, opt ->
            val isCorrect = idx == q.correctIndex
            val isPicked = selected == idx
            val border = when {
                selected == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                isCorrect -> Color(0xFF10B981)
                isPicked -> Color(0xFFEF4444)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            }
            val bg = when {
                selected == null -> MaterialTheme.colorScheme.surface
                isCorrect -> Color(0xFF10B981).copy(alpha = 0.16f)
                isPicked -> Color(0xFFEF4444).copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.surface
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = selected == null) {
                        selected = idx
                        val ok = idx == q.correctIndex
                        if (ok) SoundFx.playCorrect(soundEnabled) else SoundFx.playWrong(soundEnabled)
                        onAnswered(ok, q.title, q.hiddenRule)
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = bg),
                border = BorderStroke(if (selected != null && (isCorrect || isPicked)) 2.dp else 1.dp, border)
            ) {
                Text(
                    text = "${'A' + idx}.  $opt",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected != null && isCorrect) FontWeight.Bold else FontWeight.Medium
                )
            }
        }

        if (selected != null) {
            RuleRevealCard(
                isCorrect = selected == q.correctIndex,
                explanation = q.hiddenRule,
                onNext = onNext
            )
        }
    }
}

@Composable
private fun RuleRevealCard(
    isCorrect: Boolean,
    explanation: String,
    onNext: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF59E0B).copy(alpha = 0.15f)
        ),
        border = BorderStroke(1.2.dp, if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isCorrect) "Pattern Decoded! (+ELO)" else "Hidden Invariant Logged to Error Lab:",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B)
                )
            }
            Text(explanation, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Next Pattern →", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}
