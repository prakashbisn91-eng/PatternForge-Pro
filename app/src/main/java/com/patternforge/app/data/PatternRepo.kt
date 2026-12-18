package com.patternforge.app.data

import android.content.Context
import com.patternforge.app.model.MissedPatternLog
import com.patternforge.app.model.PatternDomain
import com.patternforge.app.model.PatternProgressState
import com.patternforge.app.model.PatternSettings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

class PatternRepo(context: Context) {
    private val prefs = context.getSharedPreferences("pattern_forge_pro_v1", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(): PatternProgressState {
        val raw = prefs.getString("state_json", null) ?: return initFresh()
        return try {
            val loaded = json.decodeFromString<PatternProgressState>(raw)
            syncDay(loaded)
        } catch (_: Exception) {
            initFresh()
        }
    }

    private fun initFresh(): PatternProgressState {
        val today = LocalDate.now().toEpochDay()
        return PatternProgressState(lastActiveEpochDay = today, activeDayHistory = setOf(today)).also { save(it) }
    }

    private fun syncDay(state: PatternProgressState): PatternProgressState {
        val today = LocalDate.now().toEpochDay()
        if (state.lastActiveEpochDay == today) return state
        val diff = today - state.lastActiveEpochDay
        val nextStreak = if (diff == 1L) state.streakDays + 1 else 1
        val nextDay365 = if (state.lastActiveEpochDay == 0L) 1 else (state.dayNumber365 + 1).coerceAtMost(365)
        return state.copy(
            todaySolved = 0,
            streakDays = nextStreak,
            dayNumber365 = nextDay365,
            lastActiveEpochDay = today,
            activeDayHistory = (state.activeDayHistory + today).sorted().takeLast(60).toSet()
        ).also { save(it) }
    }

    private fun save(state: PatternProgressState) {
        prefs.edit().putString("state_json", json.encodeToString(state)).apply()
    }

    fun recordResult(
        current: PatternProgressState,
        domain: PatternDomain,
        correct: Boolean,
        prompt: String,
        hiddenRule: String,
        xpReward: Int = 20,
        responseTimeMs: Long = 4500L
    ): PatternProgressState {
        val s = syncDay(current)
        val curDomElo = s.eloFor(domain)
        val speedBonus = if (correct && responseTimeMs in 500L..6000L) 3 else 0
        val delta = if (correct) {
            (when {
                curDomElo < 1200 -> 18
                curDomElo < 1600 -> 14
                else -> 10
            }) + speedBonus
        } else {
            -9
        }
        val newDomElo = (curDomElo + delta).coerceIn(800, 2600)
        val newDomRatings = s.domainRatings.toMutableMap().apply { put(domain.name, newDomElo) }
        val newDomSolved = s.domainSolved.toMutableMap().apply { put(domain.name, (this[domain.name] ?: 0) + 1) }

        val avgElo = PatternDomain.entries.map { newDomRatings[it.name] ?: 1000 }.average().toInt()
        val newLogs = if (!correct) {
            (listOf(
                MissedPatternLog(
                    id = "m_${System.currentTimeMillis()}",
                    domainName = domain.shortTitle,
                    prompt = prompt,
                    hiddenRule = hiddenRule,
                    dayLogged = s.dayNumber365
                )
            ) + s.missedLogs).take(50)
        } else {
            s.missedLogs
        }

        val today = LocalDate.now().toEpochDay()
        val updated = s.copy(
            patternElo = avgElo,
            peakElo = maxOf(s.peakElo, avgElo),
            xp = s.xp + if (correct) xpReward else 4,
            totalSolved = s.totalSolved + 1,
            totalCorrect = s.totalCorrect + if (correct) 1 else 0,
            todaySolved = s.todaySolved + 1,
            domainRatings = newDomRatings,
            domainSolved = newDomSolved,
            missedLogs = newLogs,
            totalResponseTimeMs = s.totalResponseTimeMs + responseTimeMs.coerceIn(300L, 60000L),
            activeDayHistory = (s.activeDayHistory + today).sorted().takeLast(60).toSet()
        )
        save(updated)
        return updated
    }

    fun recordDailyWorkoutComplete(current: PatternProgressState, bonusXp: Int = 120): PatternProgressState {
        val s = syncDay(current)
        val updated = s.copy(
            xp = s.xp + bonusXp,
            dailyWorkoutsCompleted = s.dailyWorkoutsCompleted + 1
        )
        save(updated)
        return updated
    }

    fun recordBlitz(current: PatternProgressState, score: Int, maxCombo: Int): PatternProgressState {
        val s = syncDay(current)
        val updated = s.copy(
            xp = s.xp + (score / 4).coerceAtLeast(15),
            bestBlitzScore = maxOf(s.bestBlitzScore, score),
            bestBlitzCombo = maxOf(s.bestBlitzCombo, maxCombo)
        )
        save(updated)
        return updated
    }

    fun updateSettings(current: PatternProgressState, newSettings: PatternSettings): PatternProgressState {
        val updated = current.copy(settings = newSettings)
        save(updated)
        return updated
    }

    fun exportJson(state: PatternProgressState): String = json.encodeToString(state)

    fun importJson(raw: String): PatternProgressState? = try {
        val parsed = json.decodeFromString<PatternProgressState>(raw.trim())
        save(parsed)
        parsed
    } catch (_: Exception) {
        null
    }

    fun reset(): PatternProgressState = initFresh()
}
