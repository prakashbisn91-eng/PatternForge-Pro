package com.patternforge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.patternforge.app.data.PatternRepo
import com.patternforge.app.engine.PatternEngine
import com.patternforge.app.model.PatternDomain
import com.patternforge.app.ui.screens.BlitzScreen
import com.patternforge.app.ui.screens.DrillArenaScreen
import com.patternforge.app.ui.screens.HomeScreen
import com.patternforge.app.ui.screens.RoadmapScreen
import com.patternforge.app.ui.screens.SettingsScreen
import com.patternforge.app.ui.theme.PatternForgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = PatternRepo(applicationContext)
        setContent {
            PatternForgeRoot(repo)
        }
    }
}

private data class NavItem(val label: String, val icon: ImageVector)

@Composable
private fun PatternForgeRoot(repo: PatternRepo) {
    var state by remember { mutableStateOf(repo.load()) }
    var activeTab by remember { mutableIntStateOf(0) }
    var activeDomain by remember { mutableStateOf<PatternDomain?>(null) }
    var activeDailyPlan by remember { mutableStateOf<List<PatternDomain>?>(null) }

    val navItems = listOf(
        NavItem("Labs", Icons.Rounded.GridView),
        NavItem("60s Blitz", Icons.Rounded.Bolt),
        NavItem("365 Plan", Icons.Rounded.Timeline),
        NavItem("Settings", Icons.Rounded.Settings)
    )

    PatternForgeTheme(
        darkMode = state.settings.darkMode,
        accent = state.settings.accent
    ) {
        if (activeDomain != null || activeDailyPlan != null) {
            val startDomain = activeDailyPlan?.firstOrNull() ?: activeDomain ?: PatternDomain.RAVEN_MATRIX
            DrillArenaScreen(
                domain = startDomain,
                state = state,
                dailyPlan = activeDailyPlan,
                onBack = {
                    activeDomain = null
                    activeDailyPlan = null
                },
                onRecordResult = { dom, ok, prompt, rule, xp, rtMs ->
                    state = repo.recordResult(state, dom, ok, prompt, rule, xp, rtMs)
                },
                onCompleteDailyWorkout = {
                    state = repo.recordDailyWorkoutComplete(state)
                }
            )
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        navItems.forEachIndexed { idx, item ->
                            NavigationBarItem(
                                selected = activeTab == idx,
                                onClick = { activeTab = idx },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            ) { pad ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad)
                ) {
                    when (activeTab) {
                        0 -> HomeScreen(
                            state = state,
                            onOpenDomain = {
                                activeDailyPlan = null
                                activeDomain = it
                            },
                            onStartDailyWorkout = {
                                activeDomain = null
                                activeDailyPlan = PatternEngine.buildDailyAdaptivePlan(state.weakestDomain())
                            },
                            onOpenBlitz = { activeTab = 1 },
                            onOpenRoadmap = { activeTab = 2 }
                        )
                        1 -> BlitzScreen(
                            state = state,
                            onFinishBlitz = { sc, mc -> state = repo.recordBlitz(state, sc, mc) }
                        )
                        2 -> RoadmapScreen(state = state)
                        3 -> SettingsScreen(
                            state = state,
                            onUpdateSettings = { state = repo.updateSettings(state, it) },
                            onExportJson = { repo.exportJson(state) },
                            onImportJson = { raw ->
                                val restored = repo.importJson(raw)
                                if (restored != null) {
                                    state = restored
                                    true
                                } else false
                            },
                            onReset = { state = repo.reset() }
                        )
                    }
                }
            }
        }
    }
}
