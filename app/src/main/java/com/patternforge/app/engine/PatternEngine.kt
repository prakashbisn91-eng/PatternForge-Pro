package com.patternforge.app.engine

import com.patternforge.app.model.AnomalyCell
import com.patternforge.app.model.AnomalyPuzzle
import com.patternforge.app.model.ChartRegimePuzzle
import com.patternforge.app.model.FlashChunkPuzzle
import com.patternforge.app.model.MatrixCellSpec
import com.patternforge.app.model.PatternDomain
import com.patternforge.app.model.PatternQuestion
import com.patternforge.app.model.RavenPuzzle
import com.patternforge.app.model.SpatialPuzzle
import kotlin.random.Random

object PatternEngine {

    fun eloToTier(elo: Int): Int = when {
        elo >= 1850 -> 4
        elo >= 1450 -> 3
        elo >= 1150 -> 2
        else -> 1
    }

    // =========================================================================
    // 1. RAVEN'S 3x3 VISUAL PROGRESSIVE MATRIX ENGINE (4 Adaptive ELO Tiers)
    // =========================================================================
    fun generateRavenPuzzle(elo: Int = 1000, rng: Random = Random.Default): RavenPuzzle {
        val tier = eloToTier(elo)
        val shapes = listOf(0, 1, 2, 3, 4).shuffled(rng).take(3)
        val colors = listOf(0, 1, 2, 3).shuffled(rng).take(3)
        val rotStep = listOf(90, 180, 270).random(rng)
        val baseRot = listOf(0, 90, 180, 270).random(rng)

        val ruleType = when (tier) {
            1 -> rng.nextInt(0, 2)
            2 -> rng.nextInt(1, 3)
            3 -> rng.nextInt(2, 4)
            else -> 3
        }

        val fullGrid = MutableList(9) { idx ->
            val r = idx / 3
            val c = idx % 3
            when (ruleType) {
                0 -> { // Row-wise Latin Square of Shapes + Column-wise Color
                    MatrixCellSpec(
                        shape = shapes[(r + c) % 3],
                        count = 1,
                        rotationDeg = 0,
                        filled = true,
                        colorIndex = colors[c]
                    )
                }
                1 -> { // Progressive Count (1, 2, 3) across rows + Shape per row
                    MatrixCellSpec(
                        shape = shapes[r],
                        count = c + 1,
                        rotationDeg = 0,
                        filled = (r + c) % 2 == 0,
                        colorIndex = colors[r]
                    )
                }
                2 -> { // 90-degree spatial rotation across columns + Latin-square shapes
                    MatrixCellSpec(
                        shape = shapes[(r + c) % 3],
                        count = (r % 3) + 1,
                        rotationDeg = (baseRot + c * rotStep + r * 90) % 360,
                        filled = c != 1,
                        colorIndex = colors[(r + c) % 3]
                    )
                }
                else -> { // Grandmaster Triple-Rule: Latin Shape + Latin Color + Progressive Rotation + Count
                    MatrixCellSpec(
                        shape = shapes[(r + c) % 3],
                        count = ((r + c) % 3) + 1,
                        rotationDeg = (baseRot + (r + c) * 90) % 360,
                        filled = (r * 3 + c) % 2 == 0,
                        colorIndex = colors[(2 * r + c) % 3]
                    )
                }
            }
        }

        val answer = fullGrid[8]
        val ruleText = when (ruleType) {
            0 -> "Latin Square Rule: Har row aur column mein har shape sirf ek baar aati hai, aur color column-wise fixed hai."
            1 -> "Count & Parity Rule: Har row mein shape fixed hai, count left-to-right 1 → 2 → 3 badhta hai, aur fill alternate karta hai."
            2 -> "Dual Rotation + Latin Rule: Shape aur color diagonally shift hote hain, jabki rotation har column mein +${rotStep}° ghoomta hai."
            else -> "Grandmaster 4-Rule Matrix: Shape (r+c mod 3), Count ((r+c mod 3)+1), Color (2r+c mod 3), aur Rotation (+90° per step) sab ek saath evolve hote hain!"
        }

        // Build 3 realistic near-miss distractors
        val distractors = linkedSetOf<MatrixCellSpec>()
        val candidates = listOf(
            answer.copy(shape = (answer.shape + 1) % 5),
            answer.copy(colorIndex = (answer.colorIndex + 1) % 4),
            answer.copy(count = (answer.count % 3) + 1),
            answer.copy(filled = !answer.filled),
            answer.copy(rotationDeg = (answer.rotationDeg + 90) % 360),
            answer.copy(shape = (answer.shape + 2) % 5, filled = !answer.filled)
        ).shuffled(rng)

        for (cand in candidates) {
            if (cand != answer && distractors.size < 3) distractors.add(cand)
        }
        val options = (listOf(answer) + distractors.toList()).shuffled(rng)
        val correctIndex = options.indexOf(answer)

        val visibleGrid: List<MatrixCellSpec?> = fullGrid.take(8) + listOf(null)
        return RavenPuzzle(
            id = "rav_${tier}_${rng.nextInt(100000)}",
            tier = tier,
            grid = visibleGrid,
            options = options,
            correctIndex = correctIndex,
            ruleExplanation = ruleText
        )
    }

    // =========================================================================
    // 2. SPATIAL ROTATION RADAR (Exact 2D Polyomino Rotation vs Mirror Trap)
    // =========================================================================
    private fun rotate90(cells: Set<Pair<Int, Int>>): Set<Pair<Int, Int>> =
        cells.map { (r, c) -> c to (4 - r) }.toSet()

    private fun mirrorHorizontal(cells: Set<Pair<Int, Int>>): Set<Pair<Int, Int>> =
        cells.map { (r, c) -> r to (4 - c) }.toSet()

    private fun rotateTimes(cells: Set<Pair<Int, Int>>, times: Int): Set<Pair<Int, Int>> {
        var cur = cells
        repeat(times % 4) { cur = rotate90(cur) }
        return cur
    }

    fun generateSpatialPuzzle(elo: Int = 1000, rng: Random = Random.Default): SpatialPuzzle {
        val tier = eloToTier(elo)
        // Asymmetric chiral polyomino templates inside 5x5 grid so mirrors are distinct!
        val templates = listOf(
            setOf(1 to 1, 2 to 1, 3 to 1, 3 to 2, 1 to 2, 1 to 3),
            setOf(0 to 2, 1 to 2, 2 to 2, 2 to 3, 3 to 3, 1 to 1),
            setOf(1 to 0, 1 to 1, 1 to 2, 2 to 2, 3 to 2, 3 to 3, 2 to 0),
            setOf(0 to 1, 1 to 1, 2 to 1, 2 to 2, 2 to 3, 3 to 1, 0 to 2),
            setOf(1 to 1, 1 to 2, 1 to 3, 2 to 1, 3 to 1, 3 to 2, 0 to 3),
            setOf(0 to 2, 1 to 1, 1 to 2, 2 to 2, 3 to 2, 3 to 3, 2 to 0)
        )
        val base = templates.random(rng)
        val rotSteps = listOf(1, 2, 3).random(rng)
        val answer = rotateTimes(base, rotSteps)

        val mirrored = mirrorHorizontal(base)
        val d1 = rotateTimes(mirrored, rotSteps)
        val d2 = rotateTimes(mirrored, (rotSteps + 1) % 4)
        // Perturbed distractor: shift 1 cell
        val d3 = answer.toMutableSet().apply {
            val drop = first()
            remove(drop)
            val alt = (0..4).flatMap { r -> (0..4).map { c -> r to c } }.first { it !in answer }
            add(alt)
        }.toSet()

        val pool = linkedSetOf(answer)
        for (d in listOf(d1, d2, d3)) {
            if (d != answer && pool.size < 4) pool.add(d)
        }
        while (pool.size < 4) {
            pool.add(rotateTimes(mirrorHorizontal(templates.random(rng)), rng.nextInt(4)))
        }
        val opts = pool.toList().shuffled(rng)
        val deg = rotSteps * 90
        return SpatialPuzzle(
            id = "spa_${tier}_${rng.nextInt(100000)}",
            tier = tier,
            targetCells = base,
            rotationDegrees = deg,
            optionGrids = opts,
            correctIndex = opts.indexOf(answer),
            explanation = "Target shape ko clockwise ${deg}° ghumane par exact match milta hai. Baaki options mirror-flipped ya altered imposters hain!"
        )
    }

    // =========================================================================
    // 3. SIGNAL-IN-NOISE ANOMALY HUNTER (Visual Grid Outlier Detection)
    // =========================================================================
    fun generateAnomalyPuzzle(elo: Int = 1000, rng: Random = Random.Default): AnomalyPuzzle {
        val tier = eloToTier(elo)
        val size = if (tier >= 3) 5 else 4
        val total = size * size
        val anomalyIdx = rng.nextInt(total)
        val mode = rng.nextInt(0, 3)

        val baseShape = rng.nextInt(0, 4)
        val baseColor = rng.nextInt(0, 4)
        val baseRot = listOf(0, 90, 180, 270).random(rng)

        val cells = MutableList(total) { idx ->
            val r = idx / size
            val c = idx % size
            when (mode) {
                0 -> { // Checkerboard parity of shape/color
                    val parity = (r + c) % 2
                    AnomalyCell(
                        shape = if (parity == 0) baseShape else (baseShape + 1) % 4,
                        colorIndex = if (parity == 0) baseColor else (baseColor + 1) % 4,
                        rotationDeg = baseRot,
                        count = 1
                    )
                }
                1 -> { // Uniform rotation across whole grid
                    AnomalyCell(
                        shape = 1, // Triangle shows rotation sharply!
                        colorIndex = (r + c) % 4,
                        rotationDeg = baseRot,
                        count = 1
                    )
                }
                else -> { // Row-wise count rule: every row has same dot count
                    AnomalyCell(
                        shape = baseShape,
                        colorIndex = c % 4,
                        rotationDeg = 0,
                        count = (r % 3) + 1
                    )
                }
            }
        }

        val target = cells[anomalyIdx]
        val broken = when (mode) {
            0 -> target.copy(shape = (target.shape + 2) % 4)
            1 -> target.copy(rotationDeg = (target.rotationDeg + 180) % 360)
            else -> target.copy(count = (target.count % 3) + 1)
        }
        cells[anomalyIdx] = broken

        val rPos = anomalyIdx / size + 1
        val cPos = anomalyIdx % size + 1
        val (hint, exp) = when (mode) {
            0 -> "Hint: Checkerboard shape-color symmetry scan karo!" to "Row $rPos, Col $cPos par shape checkerboard invariant tod raha hai!"
            1 -> "Hint: Sabhi triangles ka orientation direction check karo!" to "Row $rPos, Col $cPos ka triangle 180° ulta ghuma hua hai!"
            else -> "Hint: Har row ke andar symbol count check karo!" to "Row $rPos, Col $cPos ka count apni row ke rule ko break kar raha hai!"
        }

        return AnomalyPuzzle(
            id = "ano_${tier}_${rng.nextInt(100000)}",
            gridSize = size,
            cells = cells,
            anomalyIndex = anomalyIdx,
            ruleHint = hint,
            explanation = exp
        )
    }

    // =========================================================================
    // 4. DEEP SEQUENCE DECODER (Procedural Multi-Tier Algorithmic Engine)
    // =========================================================================
    private fun makeIntOptions(correct: Int, offsets: List<Int>, rng: Random): Pair<List<String>, Int> {
        val pool = linkedSetOf(correct.toString())
        for (o in offsets) {
            if (pool.size < 4) pool.add((correct + o).toString())
        }
        var k = 1
        while (pool.size < 4) {
            pool.add((correct + k * 3).toString())
            k++
        }
        val list = pool.toList().shuffled(rng)
        return list to list.indexOf(correct.toString())
    }

    fun generateSequenceQuestion(elo: Int = 1000, rng: Random = Random.Default): PatternQuestion {
        val tier = eloToTier(elo)
        val kind = when (tier) {
            1 -> rng.nextInt(0, 3)
            2 -> rng.nextInt(2, 5)
            3 -> rng.nextInt(4, 7)
            else -> rng.nextInt(5, 8)
        }
        val qid = "seq_${tier}_${rng.nextInt(100000)}"

        return when (kind) {
            0 -> { // 2nd-order arithmetic differences
                val start = rng.nextInt(2, 10)
                val d0 = rng.nextInt(2, 6)
                val dd = rng.nextInt(2, 5)
                val seq = mutableListOf(start)
                var d = d0
                repeat(5) {
                    seq.add(seq.last() + d)
                    d += dd
                }
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(-dd, dd, -2, 4), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "2nd-Order Difference",
                    "Next term decode karo:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Differences +$dd badh rahe hain ($d0, ${d0 + dd}, ${d0 + 2 * dd}...). Next diff = ${d - dd} => $ans."
                )
            }
            1 -> { // Multiply + Add recurrence: a_{n+1} = 2*a_n + c
                val a0 = rng.nextInt(2, 6)
                val c = rng.nextInt(1, 5)
                val seq = mutableListOf(a0)
                repeat(4) { seq.add(seq.last() * 2 + c) }
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(-c, c, 2, -2), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Affine Recurrence",
                    "Next term decode karo:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Rule: x_{n+1} = 2·x_n + $c. Last: 2 × ${seq[3]} + $c = $ans."
                )
            }
            2 -> { // Interleaved Dual-Stream Sequence
                val a0 = rng.nextInt(3, 12)
                val da = rng.nextInt(3, 7)
                val b0 = rng.nextInt(20, 40)
                val db = rng.nextInt(2, 6)
                val seq = listOf(a0, b0, a0 + da, b0 - db, a0 + 2 * da, b0 - 2 * db, a0 + 3 * da)
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(da, -db, 2, -2), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Dual Interleaved Stream",
                    "Hidden dual-stream decode karo:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Odd positions (+$da): $a0, ${a0 + da}, ${a0 + 2 * da}, $ans. Even positions (-$db): $b0, ${b0 - db}, ${b0 - 2 * db}."
                )
            }
            3 -> { // Square + Linear Offset: n^2 + k
                val k = rng.nextInt(1, 8)
                val startN = rng.nextInt(2, 5)
                val seq = (startN until startN + 6).map { it * it + k }
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(-k, k, 2, -3), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Quadratic Offset",
                    "Next term decode karo:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Rule: n² + $k for n = $startN..${startN + 5}. Answer = ${(startN + 5)}² + $k = $ans."
                )
            }
            4 -> { // Custom Fibonacci / Lucas Sum
                val f1 = rng.nextInt(2, 7)
                val f2 = rng.nextInt(3, 9)
                val seq = mutableListOf(f1, f2)
                repeat(4) { seq.add(seq[seq.size - 1] + seq[seq.size - 2]) }
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(-f1, f1, 3, -3), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Generalized Fibonacci",
                    "Next term decode karo:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Har term pichle 2 terms ka sum hai: ${seq[3]} + ${seq[4]} = $ans."
                )
            }
            5 -> { // Prime-Gap Progression
                val primes = listOf(2, 3, 5, 7, 11, 13, 17, 19)
                val base = rng.nextInt(5, 15)
                val seq = mutableListOf(base)
                for (i in 0 until 5) seq.add(seq.last() + primes[i])
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(-2, 2, 4, -1), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Prime-Step Sequence",
                    "Prime-delta pattern decode karo:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Differences consecutive primes hain (+2, +3, +5, +7, +11). Next: ${seq[4]} + 11 = $ans."
                )
            }
            6 -> { // Alternating ×2 and +k
                val a0 = rng.nextInt(2, 6)
                val k = rng.nextInt(3, 8)
                val s1 = a0 * 2
                val s2 = s1 + k
                val s3 = s2 * 2
                val s4 = s3 + k
                val ans = s4 * 2
                val (opts, ci) = makeIntOptions(ans, listOf(k, -k, 4, -4), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Alternating Operator",
                    "Alternating rule decode karo:\n$a0, $s1, $s2, $s3, $s4, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Operations alternate karte hain: ×2, +$k, ×2, +$k, ×2 => $s4 × 2 = $ans."
                )
            }
            else -> { // Cube - Square: n^3 - n^2
                val startN = rng.nextInt(2, 5)
                val seq = (startN until startN + 5).map { it * it * it - it * it }
                val ans = seq.last()
                val (opts, ci) = makeIntOptions(ans, listOf(startN * 2, -startN * 2, 6, -6), rng)
                PatternQuestion(
                    qid, PatternDomain.SEQUENCE_DECODER, tier, "Cubic Polynomial",
                    "Grandmaster cubic sequence:\n${seq.dropLast(1).joinToString(", ")}, ?",
                    options = opts, correctIndex = ci,
                    hiddenRule = "Formula: n³ - n² = n²(n - 1) for n = $startN..${startN + 4}. Answer = $ans."
                )
            }
        }
    }

    // =========================================================================
    // 5. BONGARD / ELEUSIS HIDDEN RULE INDUCTION LAB
    // =========================================================================
    private val bongardBank: List<PatternQuestion> = listOf(
        PatternQuestion(
            "bon_1", PatternDomain.RULE_INDUCTION, 1, "Digit Sum Invariant",
            "Kaunsa number SET A ke hidden rule ko OBEY karta hai?",
            setAExamples = listOf("27", "45", "108"),
            setBExamples = listOf("25", "41", "103"),
            options = listOf("64", "72", "53", "82"),
            correctIndex = 1,
            hiddenRule = "SET A ke sabhi numbers ka digit-sum 9 (divisible by 9) hai: 2+7=9, 4+5=9, 1+0+8=9, 7+2=9!"
        ),
        PatternQuestion(
            "bon_2", PatternDomain.RULE_INDUCTION, 2, "Strictly Increasing Digits",
            "Kaunsa code SET A ke secret rule mein fit hoga?",
            setAExamples = listOf("149", "258", "367"),
            setBExamples = listOf("194", "285", "448"),
            options = listOf("138", "329", "557", "419"),
            correctIndex = 0,
            hiddenRule = "SET A mein har number ke digits left-to-right STRICTLY increasing hain (1 < 3 < 8)."
        ),
        PatternQuestion(
            "bon_3", PatternDomain.RULE_INDUCTION, 2, "Palindrome Structure",
            "SET A ka hidden symmetry rule pehchano:",
            setAExamples = listOf("LEVEL", "RADAR", "12321"),
            setBExamples = listOf("LEVER", "RADIO", "12312"),
            options = listOf("CIVIC", "CIVIL", "12412", "ROTORX"),
            correctIndex = 0,
            hiddenRule = "SET A ke sabhi items exact Palindromes hain (aage aur peeche se same padhe jaate hain)."
        ),
        PatternQuestion(
            "bon_4", PatternDomain.RULE_INDUCTION, 3, "Prime Factor Count",
            "Kaunsa number SET A ke hidden invariant ko obey karta hai?",
            setAExamples = listOf("6 (2×3)", "15 (3×5)", "21 (3×7)"),
            setBExamples = listOf("8 (2³)", "12 (2²×3)", "17 (Prime)"),
            options = listOf("18", "35", "27", "23"),
            correctIndex = 1,
            hiddenRule = "SET A mein sirf Semiprimes (product of 2 distinct primes) hain: 35 = 5 × 7!"
        ),
        PatternQuestion(
            "bon_5", PatternDomain.RULE_INDUCTION, 3, "Vowel-Consonant Alternation",
            "Word structure ka hidden rule deduce karo:",
            setAExamples = listOf("BANA", "TIGER", "SOLAR"),
            setBExamples = listOf("TRAIN", "BRAIN", "SPEED"),
            options = listOf("PLANT", "PILOT", "CRISP", "STORM"),
            correctIndex = 1,
            hiddenRule = "SET A ke words strictly Consonant-Vowel-Consonant-Vowel... alternate karte hain (P-I-L-O-T)!"
        ),
        PatternQuestion(
            "bon_6", PatternDomain.RULE_INDUCTION, 3, "Sum of Ends = Middle",
            "3-digit code ka hidden mathematical rule pehchano:",
            setAExamples = listOf("275", "198", "385"),
            setBExamples = listOf("257", "189", "358"),
            options = listOf("495", "459", "624", "514"),
            correctIndex = 0,
            hiddenRule = "First digit + Last digit = Middle digit! (2+5=7, 1+8=9, 3+5=8, and 4+5=9)."
        ),
        PatternQuestion(
            "bon_7", PatternDomain.RULE_INDUCTION, 4, "Power of Two Minus One (Mersenne)",
            "SET A ka deep binary rule kya hai?",
            setAExamples = listOf("3", "7", "15", "31"),
            setBExamples = listOf("4", "9", "16", "25"),
            options = listOf("63", "64", "49", "55"),
            correctIndex = 0,
            hiddenRule = "SET A mein sabhi numbers 2^n - 1 (all 1s in binary: 11, 111, 1111, 11111, 111111 = 63) hain!"
        ),
        PatternQuestion(
            "bon_8", PatternDomain.RULE_INDUCTION, 4, "Zero Closed Loops Typography",
            "Visual letter topology ka hidden rule deduce karo:",
            setAExamples = listOf("C, E, F, L, S, Z"),
            setBExamples = listOf("A, B, D, O, P, Q, R"),
            options = listOf("M", "B", "P", "R"),
            correctIndex = 0,
            hiddenRule = "SET A ke letters mein ZERO closed loops (holes) hain, jabki SET B ke har letter mein kam se kam 1 enclosed hole hai. 'M' has 0 holes!"
        )
    )

    fun generateBongardQuestion(rng: Random = Random.Default): PatternQuestion =
        bongardBank.random(rng).copy(id = "bon_${rng.nextInt(100000)}")

    // =========================================================================
    // 6. REAL-WORLD SIGNAL ARENA (Chess, Markets, Psychology, Systems, Logic)
    // =========================================================================
    private val realWorldBank: List<PatternQuestion> = listOf(
        PatternQuestion(
            "rw_1", PatternDomain.REAL_WORLD_SIGNALS, 2, "Chess Pattern: Royal Fork",
            "Chess mein opponent ka King e8 pe aur Queen c8 pe hai, aur tumhara Knight d6 pe land kar sakta hai (unprotected square). Is tactical motif ka naam kya hai?",
            options = listOf("Pin", "Skewer", "Knight Fork (Double Attack)", "Discovered Check"),
            correctIndex = 2,
            hiddenRule = "Grandmasters board ko 64 squares nahi balki motifs (Fork, Pin, Skewer, Back-Rank) ke roop mein dekhte hain. d6 se Knight e8 & c8 dono pe ek saath attack karta hai!"
        ),
        PatternQuestion(
            "rw_2", PatternDomain.REAL_WORLD_SIGNALS, 2, "Behavioral Signal: Baseline Deviation",
            "Ek calm insaan hamesha aankhon mein dekh kar dheere bolta hai. Achanak ek specific question pe uski bolne ki speed 2x badh jaati hai aur wo topic badalne lagta hai. Best pattern inference?",
            options = listOf(
                "Wo 100% jhooth bol raha hai",
                "Cognitive load / stress spike hua hai — us topic ko calmly probe karna chahiye",
                "Usse thand lag rahi hai",
                "Koi signal nahi hai"
            ),
            correctIndex = 1,
            hiddenRule = "Elite behavioral analysts single gesture ko 'lie' nahi bolte — wo BASELINE DEVIATION + cluster of stress cues pakadte hain!"
        ),
        PatternQuestion(
            "rw_3", PatternDomain.REAL_WORLD_SIGNALS, 3, "Market Pattern: Volume Divergence",
            "Ek stock ka price 3 din se naya high bana raha hai, lekin har din trading volume 40% girta ja raha hai. Is pattern ka classic meaning?",
            options = listOf(
                "Rally mein institutional buying weak ho rahi hai (exhaustion warning)",
                "Stock guaranteed 10x jayega",
                "Volume ka price se koi lena-dena nahi",
                "Market band hone wala hai"
            ),
            correctIndex = 0,
            hiddenRule = "Price-Volume Divergence ek classic leading signal hai: jab price upar jaye par participation (volume) gire, toh momentum exhaust ho raha hota hai."
        ),
        PatternQuestion(
            "rw_4", PatternDomain.REAL_WORLD_SIGNALS, 2, "Systems Pattern: Survivorship Bias",
            "WWII mein lautne wale bomber planes ke wings pe sabse zyada bullet holes the, engine pe bilkul nahi. Statistician Abraham Wald ne kahan armor lagane ko kaha?",
            options = listOf(
                "Wings pe jahan sabse zyada holes dikhe",
                "Engine pe — kyunki jin planes ke engine pe goli lagi wo wapas hi nahi aaye!",
                "Tail pe randomly",
                "Kahin nahi"
            ),
            correctIndex = 1,
            hiddenRule = "Survivorship Bias: Jo data MISSING hai (jo fail hokar dikha nahi) aksar visible data se zyada bada pattern chhupata hai!"
        ),
        PatternQuestion(
            "rw_5", PatternDomain.REAL_WORLD_SIGNALS, 3, "Systems Loop: Cobra Effect",
            "Ek shehar mein snakes kam karne ke liye har mare hue snake pe ₹500 inam rakha gaya. 6 mahine baad snakes 3x badh gaye! Kyun?",
            options = listOf(
                "Snakes teleport ho gaye",
                "Logon ne paisa kamane ke liye snakes breed karna shuru kar diya (Perverse Incentive)",
                "Barish zyada hui",
                "Inam kam tha"
            ),
            correctIndex = 1,
            hiddenRule = "Goodhart's Law / Cobra Effect: Jab kisi metric ko reward se joda jaata hai, log system ko game karna shuru kar dete hain!"
        ),
        PatternQuestion(
            "rw_6", PatternDomain.REAL_WORLD_SIGNALS, 3, "Exam Pattern: Eliminating Extreme Absolutes",
            "Kisi tough MCQ ke 4 options mein 3 options mein 'Always / Never / Only / 100% impossible' jaise extreme words hain, aur 1 option mein 'Typically / Under specific conditions' hai. Statistical pattern?",
            options = listOf(
                "Extreme word wala option hamesha sahi hota hai",
                "Nuanced/qualified option ki true hone ki probability significantly zyada hoti hai",
                "Sab equal hain",
                "Question galat hai"
            ),
            correctIndex = 1,
            hiddenRule = "Real-world science, economics & law mein exceptions hote hain — extreme absolutes ('always/never') aksar distractor traps hote hain."
        ),
        PatternQuestion(
            "rw_7", PatternDomain.REAL_WORLD_SIGNALS, 3, "Base Rate Neglect (Medical Test)",
            "Ek rare disease sirf 1 in 1000 logon ko hoti hai. Test 99% accurate hai (1% false positive). Agar random insaan ka test positive aaye, actual disease chance lagbhag kitna hai?",
            options = listOf("99%", "50%", "Lagbhag 9% (kyunki 1000 mein ~10 false positives honge vs 1 true positive!)", "0%"),
            correctIndex = 2,
            hiddenRule = "Bayes' Theorem / Base Rate Pattern: Rare events mein false positives true positives se 10x zyada ho sakte hain! Hamesha Base Rate pehle dekho."
        ),
        PatternQuestion(
            "rw_8", PatternDomain.REAL_WORLD_SIGNALS, 4, "Feedback Loop: Compounding vs Linear",
            "Skill A har mahine +10 fixed points deti hai. Skill B har mahine current level ko 1.15× karti hai (start 10 se). 12 mahine baad kya pattern dikhega?",
            options = listOf(
                "Skill A hamesha aage rahegi",
                "Shuru ke 6 mahine Skill A tez lagegi, par 12–24 mahine mein Skill B exponentially aage nikal jayegi",
                "Dono equal rahengi",
                "Skill B zero ho jayegi"
            ),
            correctIndex = 1,
            hiddenRule = "Valley of Disappointment Pattern: Exponential compounding shuru mein slow lagti hai — extraordinary log 365 din tak rukte hain jab curve vertical ho jata hai!"
        )
    )

    fun generateRealWorldQuestion(rng: Random = Random.Default): PatternQuestion =
        realWorldBank.random(rng).copy(id = "rw_${rng.nextInt(100000)}")

    // Fast Blitz Question (mixes Sequences, Bongard, Real-World for rapid 60s hyper-recognition)
    fun generateBlitzQuestion(elo: Int, rng: Random = Random.Default): PatternQuestion {
        return when (rng.nextInt(0, 3)) {
            0 -> generateSequenceQuestion(elo, rng)
            1 -> generateBongardQuestion(rng)
            else -> generateRealWorldQuestion(rng)
        }
    }

    // =========================================================================
    // 7. GRANDMASTER FLASH CHUNKING (Structured Visual Memory Grid)
    // =========================================================================
    fun generateFlashChunkPuzzle(elo: Int = 1000, rng: Random = Random.Default): FlashChunkPuzzle {
        val tier = eloToTier(elo)
        val size = if (tier >= 3) 5 else 4
        val count = when (tier) {
            1 -> 4
            2 -> 5
            3 -> 6
            else -> 7
        }
        val active = linkedSetOf<Pair<Int, Int>>()
        // Seed structured chunks (symmetric pairs or L-clusters) like real Chess chunking!
        val mode = rng.nextInt(0, 2)
        if (mode == 0) {
            // Horizontal mirror symmetry chunking
            var attempts = 0
            while (active.size < count && attempts < 40) {
                val r = rng.nextInt(size)
                val c = rng.nextInt((size + 1) / 2)
                active.add(r to c)
                if (active.size < count) active.add(r to (size - 1 - c))
                attempts++
            }
        } else {
            // Connected cluster chunking
            var r = rng.nextInt(size)
            var c = rng.nextInt(size)
            active.add(r to c)
            var attempts = 0
            while (active.size < count && attempts < 60) {
                val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1).shuffled(rng)
                val next = dirs.map { (dr, dc) -> (r + dr) to (c + dc) }
                    .firstOrNull { (nr, nc) -> nr in 0 until size && nc in 0 until size && (nr to nc) !in active }
                if (next != null) {
                    active.add(next)
                    r = next.first
                    c = next.second
                } else {
                    r = rng.nextInt(size)
                    c = rng.nextInt(size)
                    active.add(r to c)
                }
                attempts++
            }
        }
        val previewMs = when (tier) {
            1 -> 2800L
            2 -> 2500L
            3 -> 2200L
            else -> 1900L
        }
        val hint = if (mode == 0) "Chunking Tip: Left-Right mirror symmetry ek single shape ki tarah yaad karo!"
        else "Chunking Tip: Individual dots nahi, poora connected silhouette (L / T / Z shape) capture karo!"

        return FlashChunkPuzzle(
            id = "fl_${tier}_${rng.nextInt(100000)}",
            gridSize = size,
            activeCells = active.toSet(),
            previewMs = previewMs,
            chunkHint = hint
        )
    }

    // =========================================================================
    // 8. SIGNAL & CHART REGIME PREDICTOR (Live Canvas Curves)
    // =========================================================================
    fun generateChartRegimePuzzle(elo: Int = 1000, rng: Random = Random.Default): ChartRegimePuzzle {
        val tier = eloToTier(elo)
        val kind = rng.nextInt(0, 5)
        val qid = "ch_${tier}_${rng.nextInt(100000)}"
        return when (kind) {
            0 -> ChartRegimePuzzle(
                qid, tier, "Ascending Compression (Breakout)",
                points = listOf(0.20f, 0.72f, 0.34f, 0.73f, 0.48f, 0.74f, 0.60f, 0.75f, 0.68f),
                prompt = "Higher lows ek flat resistance ceiling (0.75) ko baar-baar press kar rahe hain. Highest-probability next regime?",
                options = listOf("Upward Breakout above resistance", "Instant drop to 0.0", "Flat zero line", "Random noise"),
                correctIndex = 0,
                explanation = "Ascending Triangle compression: har dip pe buyers upar shift ho rahe hain (higher lows) jabki ceiling weak ho rahi hai => upward breakout bias!"
            )
            1 -> ChartRegimePuzzle(
                qid, tier, "Mean-Reverting Oscillation",
                points = listOf(0.50f, 0.82f, 0.52f, 0.20f, 0.48f, 0.80f, 0.51f, 0.22f, 0.49f, 0.81f),
                prompt = "Signal baar-baar 0.50 mean ke aas-paas bounded channel (0.20–0.82) mein oscillate kar raha hai. Abhi peak (0.81) par hai — next move?",
                options = listOf("Vertical spike to 2.0", "Reversion back toward 0.50 mean", "Stay frozen at 0.81", "Break below 0.0"),
                correctIndex = 1,
                explanation = "Stationary Mean-Reversion regime: extreme deviations from equilibrium (0.50) pull back toward the center!"
            )
            2 -> ChartRegimePuzzle(
                qid, tier, "Exponential Acceleration Curve",
                points = listOf(0.08f, 0.10f, 0.13f, 0.18f, 0.25f, 0.36f, 0.51f, 0.72f),
                prompt = "Har step pe slope khud badh raha hai (positive 2nd derivative). Ye kaunsa growth regime hai?",
                options = listOf("Logarithmic saturation", "Linear constant slope", "Exponential compounding curve", "Damped decay"),
                correctIndex = 2,
                explanation = "Constant percentage growth produces an upward-curving exponential trajectory — slope accelerates every period!"
            )
            3 -> ChartRegimePuzzle(
                qid, tier, "Damped Harmonic Decay",
                points = listOf(0.92f, 0.12f, 0.80f, 0.24f, 0.68f, 0.36f, 0.58f, 0.44f, 0.53f),
                prompt = "Har swing ka amplitude chhota hota ja raha hai aur 0.50 pe converge ho raha hai. Next value kahan hogi?",
                options = listOf("Near 0.48–0.52 equilibrium", "Back to 0.95", "Drop to 0.05", "Unbounded divergence"),
                correctIndex = 0,
                explanation = "Damped Oscillation (Negative Feedback): energy dissipate ho rahi hai, system stable equilibrium (~0.50) par settle hoga."
            )
            else -> ChartRegimePuzzle(
                qid, tier, "Volatility Regime Shift",
                points = listOf(0.48f, 0.51f, 0.49f, 0.52f, 0.50f, 0.49f, 0.85f, 0.22f, 0.91f),
                prompt = "Pehle 6 periods ultra-calm the, phir achanak massive swings shuru ho gaye. Ye signal kya indicate karta hai?",
                options = listOf("Structural Volatility Regime Shift (old calm assumptions broken)", "Normal calm trend", "Zero risk phase", "Perfect stability"),
                correctIndex = 0,
                explanation = "Regime Change Detection: jab variance achanak 5x jump kare, purane calm-market models fail ho jaate hain — turant risk-control mode mein aao!"
            )
        }
    }

    // =========================================================================
    // 9. CIPHER & CODEBREAKING LAB (Procedural Crypto Patterns)
    // =========================================================================
    fun generateCipherQuestion(elo: Int = 1000, rng: Random = Random.Default): PatternQuestion {
        val tier = eloToTier(elo)
        val words = listOf("BRAIN", "LOGIC", "NEXUS", "POWER", "ALPHA", "QUANT", "CHESS", "PRIME", "FOCUS", "APEXX")
        val targetWord = words.random(rng)
        val sampleWord = words.first { it != targetWord }
        val mode = if (tier <= 2) rng.nextInt(0, 2) else rng.nextInt(0, 3)
        val qid = "cip_${tier}_${rng.nextInt(100000)}"

        fun shiftChar(ch: Char, k: Int): Char = ('A'.code + ((ch.code - 'A'.code + k + 26) % 26)).toChar()

        return when (mode) {
            0 -> { // Caesar Shift
                val shift = rng.nextInt(2, 6)
                val encSample = sampleWord.map { shiftChar(it, shift) }.joinToString("")
                val encTarget = targetWord.map { shiftChar(it, shift) }.joinToString("")
                val d1 = targetWord.map { shiftChar(it, shift + 1) }.joinToString("")
                val d2 = targetWord.map { shiftChar(it, shift - 1) }.joinToString("")
                val d3 = encTarget.reversed()
                val opts = listOf(encTarget, d1, d2, d3).distinct().let {
                    if (it.size == 4) it.shuffled(rng) else (it + "ZZZZZ").take(4).shuffled(rng)
                }
                PatternQuestion(
                    qid, PatternDomain.CIPHER_BREAKER, tier, "Caesar Shift Cipher",
                    "Agar '$sampleWord' ko '$encSample' likha jata hai, toh '$targetWord' ka exact code kya hoga?",
                    options = opts, correctIndex = opts.indexOf(encTarget),
                    hiddenRule = "Har letter ko alphabet mein +$shift forward shift kiya gaya hai! $targetWord → $encTarget."
                )
            }
            1 -> { // Progressive Position Shift (+1, +2, +3, +4, +5)
                val encSample = sampleWord.mapIndexed { i, ch -> shiftChar(ch, i + 1) }.joinToString("")
                val encTarget = targetWord.mapIndexed { i, ch -> shiftChar(ch, i + 1) }.joinToString("")
                val d1 = targetWord.map { shiftChar(it, 1) }.joinToString("")
                val d2 = targetWord.mapIndexed { i, ch -> shiftChar(ch, i + 2) }.joinToString("")
                val d3 = targetWord.mapIndexed { i, ch -> shiftChar(ch, 5 - i) }.joinToString("")
                val opts = listOf(encTarget, d1, d2, d3).shuffled(rng)
                PatternQuestion(
                    qid, PatternDomain.CIPHER_BREAKER, tier, "Progressive Step Cipher",
                    "Agar '$sampleWord' → '$encSample', toh '$targetWord' → ?",
                    options = opts, correctIndex = opts.indexOf(encTarget),
                    hiddenRule = "Position-dependent shift: 1st letter +1, 2nd +2, 3rd +3, 4th +4, 5th +5! Result: $encTarget."
                )
            }
            else -> { // Atbash Mirror (A<->Z, B<->Y)
                fun atbash(w: String) = w.map { ('Z'.code - (it.code - 'A'.code)).toChar() }.joinToString("")
                val encSample = atbash(sampleWord)
                val encTarget = atbash(targetWord)
                val d1 = encTarget.reversed()
                val d2 = targetWord.map { shiftChar(it, 13) }.joinToString("")
                val d3 = targetWord.map { shiftChar(it, -1) }.joinToString("")
                val opts = listOf(encTarget, d1, d2, d3).shuffled(rng)
                PatternQuestion(
                    qid, PatternDomain.CIPHER_BREAKER, tier, "Atbash Mirror Cipher",
                    "Mirror alphabet code mein '$sampleWord' → '$encSample'. Decode '$targetWord':",
                    options = opts, correctIndex = opts.indexOf(encTarget),
                    hiddenRule = "Atbash Mirror Invariant: A↔Z, B↔Y, C↔X (position sum = 27). $targetWord → $encTarget!"
                )
            }
        }
    }

    // =========================================================================
    // 10. DEDUCTIVE LOGIC MATRIX (Syllogism & Constraint Elimination)
    // =========================================================================
    private val deductionBank: List<PatternQuestion> = listOf(
        PatternQuestion(
            "ded_1", PatternDomain.DEDUCTION_MATRIX, 2, "Contrapositive Invariant",
            "Premise: 'Agar baarish hoti hai, toh sadak geeli hoti hai.' Fact: 'Sadak geeli NAHI hai.' 100% logically guaranteed conclusion?",
            options = listOf("Baarish nahi hui", "Baarish hui thi", "Kal baarish hogi", "Koi conclusion nahi"),
            correctIndex = 0,
            hiddenRule = "Modus Tollens / Contrapositive: (P → Q) aur (¬Q) ALWAYS guarantees (¬P). Sadak sukhi hai ⇒ baarish nahi hui!"
        ),
        PatternQuestion(
            "ded_2", PatternDomain.DEDUCTION_MATRIX, 2, "Order Constraint Elimination",
            "4 log A, B, C, D race mein finish karte hain. A, B se aage hai. C, D se aage hai. B, C se aage hai. Kaun EXACT 3rd aaya?",
            options = listOf("A", "B", "C", "D"),
            correctIndex = 2,
            hiddenRule = "Transitive chain: A > B > C > D. Exact order = 1:A, 2:B, 3:C, 4:D => C is 3rd!"
        ),
        PatternQuestion(
            "ded_3", PatternDomain.DEDUCTION_MATRIX, 3, "Knights & Knaves Truth Table",
            "Island par Knights hamesha SACH bolte hain aur Knaves hamesha JHOOTH. Person X bolta hai: 'Main ek Knave hoon ya 2 + 2 = 5.' Kya ye statement possible hai?",
            options = listOf(
                "Haan, X ek Knight hai",
                "Haan, X ek Knave hai",
                "Impossible! Na Knight bol sakta hai na Knave",
                "Sirf Sunday ko possible hai"
            ),
            correctIndex = 2,
            hiddenRule = "Check both cases: Agar X Knight hota toh 'Knave OR False' = False (contradiction!). Agar X Knave hota toh 'True OR False' = True (contradiction!)."
        ),
        PatternQuestion(
            "ded_4", PatternDomain.DEDUCTION_MATRIX, 3, "Syllogism Trap (Affirming Consequent)",
            "Premise 1: Sabhi Grandmasters daily patterns practice karte hain. Premise 2: Rohan daily patterns practice karta hai. Kya ye 100% prove karta hai ki Rohan Grandmaster hai?",
            options = listOf(
                "Haan, 100% prove hota hai",
                "Nahi! (All G are P) does NOT imply (All P are G)",
                "Sirf agar Rohan chess khele",
                "Haan, reverse hamesha true hota hai"
            ),
            correctIndex = 1,
            hiddenRule = "Classic Fallacy: G ⊂ P ka matlab P ⊂ G nahi hota! Rohan practice set P mein hai, par zaroori nahi ki abhi G ke andar ho."
        ),
        PatternQuestion(
            "ded_5", PatternDomain.DEDUCTION_MATRIX, 4, "3-Box Label Inversion",
            "3 boxes hain: 'Apples', 'Oranges', 'Mixed'. SAARE labels GALAT lage hain. Tum sirf 1 box se 1 fruit nikaal sakte ho. Kis box se nikaaloge taaki teeno boxes 100% sahi label ho jayein?",
            options = listOf(
                "'Apples' wale box se",
                "'Oranges' wale box se",
                "'Mixed' wale box se",
                "1 fruit se impossible hai"
            ),
            correctIndex = 2,
            hiddenRule = "'Mixed' label galat hai ⇒ wo box 100% pure Apples ya pure Oranges hai! 1 fruit nikaalte hi uska asli content pata chal jayega aur baaki dono forced ho jayenge!"
        )
    )

    fun generateDeductionQuestion(rng: Random = Random.Default): PatternQuestion =
        deductionBank.random(rng).copy(id = "ded_${rng.nextInt(100000)}")

    // Build a 10-round Daily Adaptive Workout weighted toward the user's weakest domain
    fun buildDailyAdaptivePlan(weakest: PatternDomain): List<PatternDomain> {
        val core = listOf(
            weakest,
            PatternDomain.RAVEN_MATRIX,
            PatternDomain.SPATIAL_ROTATION,
            PatternDomain.FLASH_CHUNKING,
            PatternDomain.SEQUENCE_DECODER,
            PatternDomain.ANOMALY_HUNTER,
            PatternDomain.CHART_REGIMES,
            PatternDomain.RULE_INDUCTION,
            PatternDomain.CIPHER_BREAKER,
            PatternDomain.REAL_WORLD_SIGNALS
        )
        return core.take(10)
    }

    // Updated Blitz generator across 5 fast-recognition domains
    fun generateBlitzQuestionV2(elo: Int, rng: Random = Random.Default): PatternQuestion {
        return when (rng.nextInt(0, 5)) {
            0 -> generateSequenceQuestion(elo, rng)
            1 -> generateBongardQuestion(rng)
            2 -> generateCipherQuestion(elo, rng)
            3 -> generateDeductionQuestion(rng)
            else -> generateRealWorldQuestion(rng)
        }
    }
}
