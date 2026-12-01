package com.caro.racing.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.caro.racing.data.LevelCatalog
import com.caro.racing.data.MapThemes
import com.caro.racing.data.model.LevelReward
import com.caro.racing.data.repository.GameRepository
import com.caro.racing.domain.BuildResolver
import com.caro.racing.domain.RewardCalculator
import com.caro.racing.game.RaceEngine
import kotlin.math.ceil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RaceResultUi(
    val win: Boolean,
    val rank: Int,
    val stars: Int,
    val time: Float,
    val reward: LevelReward,
    val nextLevelId: Int?
)

data class RaceUiState(
    val tick: Long = 0,
    val phase: RaceEngine.Phase = RaceEngine.Phase.COUNTDOWN,
    val bigText: String = "",
    val speedKmh: Int = 0,
    val nitro: Float = 1f,
    val nitroOn: Boolean = false,
    val rank: Int = 1,
    val racers: Int = 1,
    val lap: Int = 1,
    val laps: Int = 1,
    val time: Float = 0f,
    val paused: Boolean = false,
    val result: RaceResultUi? = null
)

class RaceViewModel(private val repo: GameRepository, val levelId: Int) : ViewModel() {
    val level = LevelCatalog.level(levelId)
    val theme = MapThemes.byId(level.mapId)

    var engine: RaceEngine = createEngine()
        private set

    private var tick = 0L
    private var paused = false
    private var result: RaceResultUi? = null
    private var left = false
    private var right = false
    private var brake = false
    private var nitroBtn = false

    private val _ui = MutableStateFlow(RaceUiState(laps = level.laps, racers = level.aiCount + 1))
    val ui: StateFlow<RaceUiState> = _ui.asStateFlow()

    private fun createEngine(): RaceEngine {
        val p = repo.progress.value
        return RaceEngine(level, BuildResolver.resolve(p.selectedCarId, p), theme)
    }

    fun setLeft(v: Boolean) { left = v }
    fun setRight(v: Boolean) { right = v }
    fun setBrake(v: Boolean) { brake = v }
    fun setNitro(v: Boolean) { nitroBtn = v }

    fun onFrame(dt: Float) {
        if (paused || result != null) return
        engine.steerInput = (if (right) 1f else 0f) - (if (left) 1f else 0f)
        engine.brakeInput = brake
        engine.nitroInput = nitroBtn
        engine.update(dt)
        if (engine.phase == RaceEngine.Phase.FINISHED) finishRace()
        publish()
    }

    fun pause() { if (result == null && !paused) { paused = true; publish() } }
    fun resume() { paused = false; publish() }
    fun togglePause() { if (paused) resume() else pause() }

    fun restart() {
        engine = createEngine()
        result = null
        paused = false
        publish()
    }

    private fun finishRace() {
        val stars = RewardCalculator.starsFor(level, engine.finishRank, engine.finishTime)
        val reward = repo.completeLevel(level, stars)
        val next = if (stars > 0 && levelId < LevelCatalog.TOTAL) levelId + 1 else null
        result = RaceResultUi(stars > 0, engine.finishRank, stars, engine.finishTime, reward, next)
    }

    private fun publish() {
        val e = engine
        val big = when {
            e.phase == RaceEngine.Phase.COUNTDOWN -> ceil(e.countdown).toInt().coerceIn(1, 3).toString()
            e.phase == RaceEngine.Phase.RUNNING && e.time < 0.8f -> "GO!"
            else -> ""
        }
        tick++
        _ui.value = RaceUiState(
            tick = tick, phase = e.phase, bigText = big,
            speedKmh = (e.speed / 55f).toInt(), nitro = e.nitro, nitroOn = e.nitroOn,
            rank = e.rank, racers = level.aiCount + 1, lap = e.lap, laps = level.laps,
            time = e.time, paused = paused, result = result
        )
    }
}
