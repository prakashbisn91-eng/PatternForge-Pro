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
    SEQUENCE_DECODER(
        "Deep Sequence Decoder",
        "Sequences",
        "ALGORITHMIC",
        "Multi-order differences, interleaved dual-streams, prime offsets, Fibonacci & modular patterns.",
        0xFFA855F7
    ),
    ANOMALY_HUNTER(
        "Signal-in-Noise Hunter",
        "Anomaly Grid",
        "OUTLIER SCAN",
        "Scan 4×4 to 6×6 visual symbol grids to catch the single tile breaking the hidden invariant.",
        0xFF10B981
    ),
    RULE_INDUCTION(
        "Bongard Rule Induction",
        "Rule Lab",
        "SCIENTIFIC",
        "Study Set A (Obeys Rule) vs Set B (Breaks Rule), deduce the secret law, and classify new cases.",
        0xFFF59E0B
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

// Visual representation of a single cell in a Raven's Matrix
data class MatrixCellSpec(
    val shape: Int,        // 0=Circle, 1=Triangle, 2=Square, 3=Diamond, 4=Hexagon
    val count: Int,        // 1..3
    val rotationDeg: Int,  // 0, 90, 180, 270
    val filled: Boolean,
    val colorIndex: Int    // 0=Cyan, 1=Violet, 2=Amber, 3=Emerald
)

data class RavenPuzzle(
    val id: String,
    val tier: Int, // 1..4
    val grid: List<MatrixCellSpec?>, // 9 items, index 8 is null (missing)
    val options: List<MatrixCellSpec>, // 4 options
    val correctIndex: Int,
    val ruleExplanation: String
)

// Spatial Rotation Puzzle (5x5 binary polyomino grid)
data class SpatialPuzzle(
    val id: String,
    val tier: Int,
    val targetCells: Set<Pair<Int, Int>>,
    val rotationDegrees: Int,
    val optionGrids: List<Set<Pair<Int, Int>>>, // 4 options (1 exact rotation, 3 mirrored/mutated)
    val correctIndex: Int,
    val explanation: String
)

// Anomaly Hunter Puzzle (N x N visual cells where 1 breaks rule)
data class AnomalyCell(
    val shape: Int,
    val colorIndex: Int,
    val rotationDeg: Int,
    val count: Int
)

data class AnomalyPuzzle(
    val id: String,
    val gridSize: Int, // 4 or 5
    val cells: List<AnomalyCell>,
    val anomalyIndex: Int,
    val ruleHint: String,
    val explanation: String
)

// Generic Text/Logic/Bongard/Real-World Pattern Question
data class PatternQuestion(
    val id: String,
    val domain: PatternDomain,
    val tier: Int,
    val title: String,
    val prompt: String,
    val setAExamples: List<String> = emptyList(), // Used for Bongard Rule Induction
    val setBExamples: List<String> = emptyList(),
    val options: List<String>,
    val correctIndex: Int,
    val hiddenRule: String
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
    val settings: PatternSettings = PatternSettings()
) {
    fun eloFor(domain: PatternDomain): Int = domainRatings[domain.name] ?: 1000
    fun solvedFor(domain: PatternDomain): Int = domainSolved[domain.name] ?: 0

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
}
