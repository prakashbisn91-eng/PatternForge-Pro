package com.patternforge.app

import com.patternforge.app.engine.PatternEngine
import com.patternforge.app.model.PatternDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PatternEngineTest {

    @Test
    fun allTenPatternDomainsAreRegistered() {
        assertEquals(10, PatternDomain.entries.size)
    }

    @Test
    fun ravenMatrixGeneratesValid4OptionPuzzlesAcrossAllTiers() {
        val rng = Random(42)
        for (elo in listOf(900, 1250, 1600, 2100)) {
            val p = PatternEngine.generateRavenPuzzle(elo, rng)
            assertEquals(9, p.grid.size)
            assertNull(p.grid[8])
            assertEquals(4, p.options.size)
            assertTrue(p.correctIndex in 0..3)
            assertTrue(p.ruleExplanation.isNotBlank())
        }
    }

    @Test
    fun spatialAnomalyFlashAndChartPuzzlesAreValid() {
        val rng = Random(99)
        for (elo in listOf(1000, 1600)) {
            val sp = PatternEngine.generateSpatialPuzzle(elo, rng)
            assertEquals(4, sp.optionGrids.size)
            assertTrue(sp.correctIndex in 0..3)

            val an = PatternEngine.generateAnomalyPuzzle(elo, rng)
            assertEquals(an.gridSize * an.gridSize, an.cells.size)
            assertTrue(an.anomalyIndex in an.cells.indices)

            val fc = PatternEngine.generateFlashChunkPuzzle(elo, rng)
            assertTrue(fc.gridSize in 4..5)
            assertTrue(fc.activeCells.size >= 4)

            val cr = PatternEngine.generateChartRegimePuzzle(elo, rng)
            assertTrue(cr.points.size >= 6)
            assertEquals(4, cr.options.size)
            assertTrue(cr.correctIndex in 0..3)
        }
    }

    @Test
    fun sequenceBongardCipherDeductionRealWorldAndAdaptivePlanAreValid() {
        val rng = Random(7)
        repeat(12) {
            val sq = PatternEngine.generateSequenceQuestion(1000 + it * 100, rng)
            assertEquals(4, sq.options.size)
            assertTrue(sq.correctIndex in 0..3)

            val cp = PatternEngine.generateCipherQuestion(1000 + it * 100, rng)
            assertEquals(4, cp.options.size)
            assertTrue(cp.correctIndex in 0..3)
        }
        val b = PatternEngine.generateBongardQuestion(rng)
        assertEquals(4, b.options.size)
        assertTrue(b.setAExamples.isNotEmpty())
        assertTrue(b.setBExamples.isNotEmpty())

        val ded = PatternEngine.generateDeductionQuestion(rng)
        assertEquals(4, ded.options.size)
        assertTrue(ded.correctIndex in 0..3)

        val rw = PatternEngine.generateRealWorldQuestion(rng)
        assertEquals(4, rw.options.size)
        assertTrue(rw.correctIndex in 0..3)

        val plan = PatternEngine.buildDailyAdaptivePlan(PatternDomain.CIPHER_BREAKER)
        assertEquals(10, plan.size)
        assertEquals(PatternDomain.CIPHER_BREAKER, plan.first())

        repeat(10) {
            val bz = PatternEngine.generateBlitzQuestionV2(1300, rng)
            assertEquals(4, bz.options.size)
            assertTrue(bz.correctIndex in 0..3)
        }
    }
}
