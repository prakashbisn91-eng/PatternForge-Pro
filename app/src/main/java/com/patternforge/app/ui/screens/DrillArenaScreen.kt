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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.patternforge.app.ui.components.SignalChartCanvas
import com.patternforge.app.ui.components.SpatialGridCanvas
import com.patternforge.app.utils.SoundFx
import kotlinx.coroutines.delay
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrillArenaScreen(
    domain: PatternDomain,
    state: PatternProgressState,
    dailyPlan: List<PatternDomain>? = null,
    onBack: () -> Unit,
    onRecordResult: (PatternDomain, Boolean, String, String, Int, Long) -> Unit,
    onCompleteDailyWorkout: () -> Unit = {}
) {
    var roundKey by remember { mutableIntStateOf(0) }
    var sessionStreak by remember { mutableIntStateOf(0) }
    var sessionCorrect by remember { mutableIntStateOf(0) }
    var sessionTotalMs by remember { mutableLongStateOf(0L) }
    var workoutDone by remember { mutableStateOf(false) }

    val activeDomain = if (dailyPlan != null && roundKey < dailyPlan.size) dailyPlan[roundKey] else domain
    val domainElo = state.eloFor(activeDomain)
    val tier = PatternEngine.eloToTier(domainElo)
    val roundStartMs = remember(roundKey) { System.currentTimeMillis() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (dailyPlan != null) "Daily Workout (${minOf(roundKey + 1, dailyPlan.size)}/${dailyPlan.size}) • ${activeDomain.shortTitle}"
                            else activeDomain.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                        Text(
                            "ELO: $domainElo • Tier $tier • Streak: $sessionStreak",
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
            if (workoutDone && dailyPlan != null) {
                val avgSec = if (dailyPlan.isNotEmpty()) (sessionTotalMs / dailyPlan.size) / 1000f else 0f
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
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
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(56.dp))
                            Text("Daily Adaptive Workout Complete!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                            Text(
                                "Accuracy: $sessionCorrect / ${dailyPlan.size} (${(sessionCorrect * 100) / dailyPlan.size}%)",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981),
                                fontSize = 16.sp
                            )
                            Text(
                                "Avg Reaction Speed: ${"%.1f".format(avgSec)}s • +120 Bonus XP!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF38BDF8),
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(onClick = onBack, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                Text("Back to Command Center", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                return@Box
            }

            val handleAnswer: (Boolean, String, String) -> Unit = { ok, prompt, rule ->
                val elapsed = (System.currentTimeMillis() - roundStartMs).coerceIn(400L, 60000L)
                sessionTotalMs += elapsed
                if (ok) {
                    sessionStreak++
                    sessionCorrect++
                } else {
                    sessionStreak = 0
                }
                onRecordResult(activeDomain, ok, prompt, rule, 25, elapsed)
            }

            val handleNext: () -> Unit = {
                if (dailyPlan != null && roundKey + 1 >= dailyPlan.size) {
                    workoutDone = true
                    onCompleteDailyWorkout()
                } else {
                    roundKey++
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                if (dailyPlan != null) {
                    LinearProgressIndicator(
                        progress = { (roundKey + 1).toFloat() / dailyPlan.size },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                    )
                }

                when (activeDomain) {
                    PatternDomain.RAVEN_MATRIX -> RavenDrillView(domainElo, roundKey, state.settings.soundEnabled, handleAnswer, handleNext)
                    PatternDomain.SPATIAL_ROTATION -> SpatialDrillView(domainElo, roundKey, state.settings.soundEnabled, handleAnswer, handleNext)
                    PatternDomain.FLASH_CHUNKING -> FlashChunkDrillView(domainElo, roundKey, state.settings.soundEnabled, handleAnswer, handleNext)
                    PatternDomain.CHART_REGIMES -> ChartRegimeDrillView(domainElo, roundKey, state.settings.soundEnabled, handleAnswer, handleNext)
                    PatternDomain.ANOMALY_HUNTER -> AnomalyDrillView(domainElo, roundKey, state.settings.soundEnabled, handleAnswer, handleNext)
                    else -> TextPatternDrillView(activeDomain, domainElo, roundKey, state.settings.soundEnabled, handleAnswer, handleNext)
                }
            }
        }
    }
}

@Composable
private fun FlashChunkDrillView(
    elo: Int,
    roundKey: Int,
    soundEnabled: Boolean,
    onAnswered: (Boolean, String, String) -> Unit,
    onNext: () -> Unit
) {
    val puzzle = remember(roundKey) { PatternEngine.generateFlashChunkPuzzle(elo, Random(System.nanoTime())) }
    var showingPreview by remember(roundKey) { mutableStateOf(true) }
    var pickedCells by remember(roundKey) { mutableStateOf(setOf<Pair<Int, Int>>()) }
    var submitted by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(roundKey) {
        showingPreview = true
        delay(puzzle.previewMs)
        showingPreview = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (showingPreview) "MEMORIZE THE CHUNKED PATTERN! (${puzzle.activeCells.size} glowing tiles)"
            else if (!submitted) "Reconstruct all ${puzzle.activeCells.size} tiles! Selected: ${pickedCells.size}/${puzzle.activeCells.size}"
            else "Chunk Recall Evaluated!",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (showingPreview) Color(0xFFFBBF24) else MaterialTheme.colorScheme.primary
        )
        Text(puzzle.chunkHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
            border = BorderStroke(1.5.dp, Color(0xFF06B6D4).copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until puzzle.gridSize) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until puzzle.gridSize) {
                            val cell = r to c
                            val isTarget = cell in puzzle.activeCells
                            val isPicked = cell in pickedCells
                            val bg = when {
                                showingPreview && isTarget -> Color(0xFF06B6D4)
                                submitted && isTarget && isPicked -> Color(0xFF10B981)
                                submitted && isTarget && !isPicked -> Color(0xFFF59E0B)
                                submitted && !isTarget && isPicked -> Color(0xFFEF4444)
                                !showingPreview && isPicked -> Color(0xFF38BDF8)
                                else -> Color(0xFF1E293B)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .clickable(enabled = !showingPreview && !submitted) {
                                        pickedCells = if (isPicked) pickedCells - cell else pickedCells + cell
                                    }
                            )
                        }
                    }
                }
            }
        }

        if (!showingPreview && !submitted) {
            Button(
                onClick = {
                    submitted = true
                    val ok = pickedCells == puzzle.activeCells
                    if (ok) SoundFx.playCorrect(soundEnabled) else SoundFx.playWrong(soundEnabled)
                    onAnswered(ok, "Flash Chunking ${puzzle.gridSize}x${puzzle.gridSize}", puzzle.chunkHint)
                },
                enabled = pickedCells.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Verify Chunk Pattern", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (submitted) {
            RuleRevealCard(
                isCorrect = pickedCells == puzzle.activeCells,
                explanation = if (pickedCells == puzzle.activeCells)
                    "Exact visual chunk reconstructed! Chess Grandmasters use this exact single-glance encoding."
                else
                    "Amber tiles missed, Red tiles extra. ${puzzle.chunkHint}",
                onNext = onNext
            )
        }
    }
}

@Composable
private fun ChartRegimeDrillView(
    elo: Int,
    roundKey: Int,
    soundEnabled: Boolean,
    onAnswered: (Boolean, String, String) -> Unit,
    onNext: () -> Unit
) {
    val puzzle = remember(roundKey) { PatternEngine.generateChartRegimePuzzle(elo, Random(System.nanoTime())) }
    var selected by remember(roundKey) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(puzzle.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF22C55E))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1120)),
            border = BorderStroke(1.5.dp, Color(0xFF22C55E).copy(alpha = 0.5f))
        ) {
            SignalChartCanvas(points = puzzle.points, modifier = Modifier.padding(12.dp))
        }

        Text(puzzle.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)

        puzzle.options.forEachIndexed { idx, opt ->
            val isCorrect = idx == puzzle.correctIndex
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
                        val ok = idx == puzzle.correctIndex
                        if (ok) SoundFx.playCorrect(soundEnabled) else SoundFx.playWrong(soundEnabled)
                        onAnswered(ok, puzzle.title, puzzle.explanation)
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = bg),
                border = BorderStroke(if (selected != null && (isCorrect || isPicked)) 2.dp else 1.dp, border)
            ) {
                Text("${'A' + idx}.  $opt", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (selected != null) {
            RuleRevealCard(selected == puzzle.correctIndex, puzzle.explanation, onNext)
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
        Text("3×3 Raven's Matrix (Tier ${puzzle.tier}): Missing bottom-right (?) tile decode karo!", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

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
                                if (cell != null) MatrixCellCanvas(cell)
                                else if (selected != null) MatrixCellCanvas(puzzle.options[puzzle.correctIndex])
                                else Text("?", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF38BDF8))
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

        if (selected != null) RuleRevealCard(selected == puzzle.correctIndex, puzzle.ruleExplanation, onNext)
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
        Text("Target constellation ko mentally ${puzzle.rotationDegrees}° clockwise rotate karo — MIRROR imposters se bacho!", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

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

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 2) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0 until 2) {
                        val idx = row * 2 + col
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
                            SpatialGridCanvas(puzzle.optionGrids[idx], Color(0xFF38BDF8), Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }

        if (selected != null) RuleRevealCard(selected == puzzle.correctIndex, puzzle.explanation, onNext)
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
        Text("Signal-in-Noise Scan: Poori grid ek hidden rule follow kar rahi hai — sirf EK outlier tile tap karo!", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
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

        if (picked != null) RuleRevealCard(picked == puzzle.anomalyIndex, puzzle.explanation, onNext)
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
            PatternDomain.CIPHER_BREAKER -> PatternEngine.generateCipherQuestion(elo, rng)
            PatternDomain.DEDUCTION_MATRIX -> PatternEngine.generateDeductionQuestion(rng)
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
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(q.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text(q.prompt, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)

                if (q.setAExamples.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF10B981).copy(alpha = 0.16f), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SET A ✓ (Obeys)", fontWeight = FontWeight.ExtraBold, color = Color(0xFF10B981), fontSize = 12.sp)
                                q.setAExamples.forEach { Text("• $it", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFEF4444).copy(alpha = 0.16f), modifier = Modifier.weight(1f)) {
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
                Text("${'A' + idx}.  $opt", modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected != null && isCorrect) FontWeight.Bold else FontWeight.Medium)
            }
        }

        if (selected != null) RuleRevealCard(selected == q.correctIndex, q.hiddenRule, onNext)
    }
}

@Composable
private fun RuleRevealCard(isCorrect: Boolean, explanation: String, onNext: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isCorrect) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF59E0B).copy(alpha = 0.15f)),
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
                    if (isCorrect) "Pattern Decoded! (+ELO)" else "Hidden Invariant Logged to Error Lab:",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B)
                )
            }
            Text(explanation, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text("Next Pattern →", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}
