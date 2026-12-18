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
    fun spatialAndAnomalyPuzzlesAreValid() {
        val rng = Random(99)
        for (elo in listOf(1000, 1600)) {
            val sp = PatternEngine.generateSpatialPuzzle(elo, rng)
            assertEquals(4, sp.optionGrids.size)
            assertTrue(sp.correctIndex in 0..3)

            val an = PatternEngine.generateAnomalyPuzzle(elo, rng)
            assertEquals(an.gridSize * an.gridSize, an.cells.size)
            assertTrue(an.anomalyIndex in an.cells.indices)
        }
    }

    @Test
    fun sequenceBongardAndRealWorldQuestionsAreValid() {
        val rng = Random(7)
        assertEquals(6, PatternDomain.entries.size)
        repeat(12) {
            val sq = PatternEngine.generateSequenceQuestion(1000 + it * 100, rng)
            assertEquals(4, sq.options.size)
            assertTrue(sq.correctIndex in 0..3)
        }
        val b = PatternEngine.generateBongardQuestion(rng)
        assertEquals(4, b.options.size)
        assertTrue(b.setAExamples.isNotEmpty())
        assertTrue(b.setBExamples.isNotEmpty())

        val rw = PatternEngine.generateRealWorldQuestion(rng)
        assertEquals(4, rw.options.size)
        assertTrue(rw.correctIndex in 0..3)
    }
}
