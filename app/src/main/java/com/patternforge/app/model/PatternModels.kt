package com.patternforge.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class PatternDomain(
    val title: String,
    val shortTitle: String,
    val tag: String,
    val subtitle: String,
    val accentHex: Long
) {
    RAVEN_MATRIX(
        "Raven's Visual Matrix",
        "Raven Matrix",
        "VISUAL IQ • 3×3",
        "Live Canvas 3×3 progressive matrices: decode shape, rotation, count & dual-rule transformations.",
        0xFF38BDF8
    ),
    SPATIAL_ROTATION(
        "Spatial Rotation Radar",
        "Spatial Radar",
        "MENTAL ROTATION",
        "Spot the exact rotated 2D polyomino constellation vs mirrored imposters under time pressure.",
        0xFF818CF8
    ),
    FLASH_CHUNKING(
        "Grandmaster Flash Chunking",
        "Flash Chunk",
        "VISUAL MEMORY",
        "2.5-second glance at a structured glowing grid — reconstruct the pattern using Chess Grandmaster chunking.",
        0xFF06B6D4
    ),
    CHART_REGIMES(
        "Signal & Chart Regime Lab",
        "Chart Regimes",
        "LIVE CURVES",
        "Analyze live Canvas signal curves (Mean Reversion, Breakout, Wave, Exponential) and predict the next phase.",
        0xFF22C55E
    ),
    ANOMALY_HUNTER(
        "Signal-in-Noise Hunter",
        "Anomaly Grid",
        "OUTLIER SCAN",
        "Scan 4×4 to 5×5 visual symbol grids to catch the single tile breaking the hidden invariant.",
        0xFF10B981
    ),
    SEQUENCE_DECODER(
        "Deep Sequence Decoder",
        "Sequences",
        "ALGORITHMIC",
        "Multi-order differences, interleaved dual-streams, prime offsets, Fibonacci & modular patterns.",
        0xFFA855F7
    ),
    RULE_INDUCTION(
        "Bongard Rule Induction",
        "Rule Lab",
        "SCIENTIFIC",
        "Study Set A (Obeys Rule) vs Set B (Breaks Rule), deduce the secret law, and classify new cases.",
        0xFFF59E0B
    ),
    CIPHER_BREAKER(
        "Cipher & Codebreaking Lab",
        "Codebreaker",
        "CRYPTO PATTERNS",
        "Decode Caesar shifts, Atbash mirrors, alternating step ciphers & numeric-letter structural codes.",
        0xFFF97316
    ),
    DEDUCTION_MATRIX(
        "Deductive Logic Matrix",
        "Deduction",
        "SYLLOGISM • LSAT",
        "Multi-premise constraint elimination and hidden logical invariants — zero guesswork, pure structure.",
        0xFF6366F1
    ),
    REAL_WORLD_SIGNALS(
        "Real-World Signal Arena",
        "Real Signals",
        "CHESS • MARKETS • PSYCH",
        "Elite transfer drills: chess motifs, chart regime shifts, behavioral tells, biases & systems loops.",
        0xFFEC4899
    )
}

@Serializable
enum class AccentPalette(val title: String) {
    CYBER_CYAN("Cyber Cyan"),
    QUANTUM_VIOLET("Quantum Violet"),
    EMERALD_MATRIX("Emerald Matrix"),
    SOLAR_AMBER("Solar Amber")
}

data class MatrixCellSpec(
    val shape: Int,        // 0=Circle, 1=Triangle, 2=Square, 3=Diamond, 4=Hexagon
    val count: Int,        // 1..3
    val rotationDeg: Int,  // 0, 90, 180, 270
    val filled: Boolean,
    val colorIndex: Int    // 0=Cyan, 1=Violet, 2=Amber, 3=Emerald
)

data class RavenPuzzle(
    val id: String,
    val tier: Int,
    val grid: List<MatrixCellSpec?>,
    val options: List<MatrixCellSpec>,
    val correctIndex: Int,
    val ruleExplanation: String
)

data class SpatialPuzzle(
    val id: String,
    val tier: Int,
    val targetCells: Set<Pair<Int, Int>>,
    val rotationDegrees: Int,
    val optionGrids: List<Set<Pair<Int, Int>>>,
    val correctIndex: Int,
    val explanation: String
)

data class FlashChunkPuzzle(
    val id: String,
    val gridSize: Int, // 4 or 5
    val activeCells: Set<Pair<Int, Int>>,
    val previewMs: Long,
    val chunkHint: String
)

data class ChartRegimePuzzle(
    val id: String,
    val tier: Int,
    val title: String,
    val points: List<Float>, // Normalized 0f..1f curve values
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AnomalyCell(
    val shape: Int,
    val colorIndex: Int,
    val rotationDeg: Int,
    val count: Int
)

data class AnomalyPuzzle(
    val id: String,
    val gridSize: Int,
    val cells: List<AnomalyCell>,
    val anomalyIndex: Int,
    val ruleHint: String,
    val explanation: String
)

data class PatternQuestion(
    val id: String,
    val domain: PatternDomain,
    val tier: Int,
    val title: String,
    val prompt: String,
    val setAExamples: List<String> = emptyList(),
    val setBExamples: List<String> = emptyList(),
    val options: List<String>,
    val correctIndex: Int,
    val hiddenRule: String
)

data class CognitiveBadge(
    val id: String,
    val title: String,
    val desc: String,
    val unlocked: Boolean
)

@Serializable
data class MissedPatternLog(
    val id: String,
    val domainName: String,
    val prompt: String,
    val hiddenRule: String,
    val dayLogged: Int
)

@Serializable
data class PatternSettings(
    val darkMode: Boolean = true,
    val accent: AccentPalette = AccentPalette.CYBER_CYAN,
    val soundEnabled: Boolean = true,
    val hinglishMode: Boolean = true,
    val dailyTargetDrills: Int = 15
)

@Serializable
data class PatternProgressState(
    val patternElo: Int = 1000,
    val peakElo: Int = 1000,
    val xp: Int = 0,
    val totalSolved: Int = 0,
    val totalCorrect: Int = 0,
    val todaySolved: Int = 0,
    val streakDays: Int = 1,
    val dayNumber365: Int = 1,
    val lastActiveEpochDay: Long = 0L,
    val bestBlitzScore: Int = 0,
    val bestBlitzCombo: Int = 0,
    val domainRatings: Map<String, Int> = emptyMap(),
    val domainSolved: Map<String, Int> = emptyMap(),
    val missedLogs: List<MissedPatternLog> = emptyList(),
    val settings: PatternSettings = PatternSettings(),
    // v2.0.0 Backward-compatible fields with defaults
    val totalResponseTimeMs: Long = 0L,
    val dailyWorkoutsCompleted: Int = 0,
    val activeDayHistory: Set<Long> = emptySet()
) {
    fun eloFor(domain: PatternDomain): Int = domainRatings[domain.name] ?: 1000
    fun solvedFor(domain: PatternDomain): Int = domainSolved[domain.name] ?: 0

    fun avgResponseSec(): Float =
        if (totalSolved <= 0 || totalResponseTimeMs <= 0L) 0f
        else (totalResponseTimeMs.toFloat() / totalSolved.toFloat()) / 1000f

    fun rankTitle(): String = when {
        patternElo >= 2200 -> "Extraordinary Grandmaster"
        patternElo >= 1900 -> "Apex Pattern Architect"
        patternElo >= 1600 -> "Master Strategist"
        patternElo >= 1350 -> "Tactical Analyst"
        patternElo >= 1150 -> "Sharp Observer"
        else -> "Pattern Initiate"
    }

    fun currentPhase365(): String = when {
        dayNumber365 <= 90 -> "Phase 1 (Days 1–90): Foundation & Visual Fluency"
        dayNumber365 <= 180 -> "Phase 2 (Days 91–180): Multi-Rule Synthesis & Speed"
        dayNumber365 <= 270 -> "Phase 3 (Days 181–270): Cross-Domain & Noise Filtering"
        else -> "Phase 4 (Days 271–365): Extraordinary Intuition"
    }

    fun weakestDomain(): PatternDomain =
        PatternDomain.entries.minByOrNull { eloFor(it) } ?: PatternDomain.RAVEN_MATRIX

    fun badges(): List<CognitiveBadge> = listOf(
        CognitiveBadge("b_first", "First Signal", "Decode your first 10 patterns", totalSolved >= 10),
        CognitiveBadge("b_workout", "Daily Protocol", "Complete a 10-round Daily Adaptive Workout", dailyWorkoutsCompleted >= 1),
        CognitiveBadge("b_streak7", "7-Day Neural Chain", "Maintain a 7-day consecutive training streak", streakDays >= 7),
        CognitiveBadge("b_centurion", "Centurion Decoder", "Solve 100+ total pattern challenges", totalSolved >= 100),
        CognitiveBadge("b_blitz", "Hyper Reflex", "Score 300+ in 60s Hyper-Recognition Blitz", bestBlitzScore >= 300),
        CognitiveBadge("b_analyst", "Tactical Analyst", "Reach 1350+ Pattern ELO", peakElo >= 1350),
        CognitiveBadge("b_master", "Master Architect", "Reach 1750+ Pattern ELO", peakElo >= 1750),
        CognitiveBadge("b_extra", "Extraordinary Mind", "Reach 2200+ Pattern ELO", peakElo >= 2200)
    )
}
