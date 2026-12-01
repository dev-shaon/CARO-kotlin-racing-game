package com.caro.racing.data.repository

import android.content.Context
import com.caro.racing.data.CarCatalog
import com.caro.racing.data.LevelCatalog
import com.caro.racing.data.PartCatalog
import com.caro.racing.data.model.Level
import com.caro.racing.data.model.LevelReward
import com.caro.racing.data.model.Part
import com.caro.racing.data.model.PlayerProgress
import com.caro.racing.data.model.PurchaseResult
import com.caro.racing.domain.RewardCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Single source of truth for player progress. Persists to SharedPreferences as JSON. */
class GameRepository(context: Context) {
    private val prefs = context.getSharedPreferences("caro_save", Context.MODE_PRIVATE)
    private val _progress = MutableStateFlow(load())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private fun update(block: (PlayerProgress) -> PlayerProgress) {
        _progress.value = block(_progress.value)
        prefs.edit().putString(KEY, toJson(_progress.value)).apply()
    }

    // ---------- economy ----------
    fun buyCar(id: Int): PurchaseResult {
        val p = _progress.value
        val car = CarCatalog.byId(id)
        if (id in p.ownedCars) return PurchaseResult.ALREADY_OWNED
        if (p.diamonds < car.price) return PurchaseResult.NOT_ENOUGH
        update { it.copy(diamonds = it.diamonds - car.price, ownedCars = it.ownedCars + id) }
        return PurchaseResult.SUCCESS
    }

    fun selectCar(id: Int): Boolean {
        if (id !in _progress.value.ownedCars) return false
        update { it.copy(selectedCarId = id) }
        return true
    }

    fun buyPart(part: Part): PurchaseResult {
        val p = _progress.value
        if (part.id in p.ownedParts) return PurchaseResult.ALREADY_OWNED
        if (p.diamonds < part.price) return PurchaseResult.NOT_ENOUGH
        update { it.copy(diamonds = it.diamonds - part.price, ownedParts = it.ownedParts + part.id) }
        return PurchaseResult.SUCCESS
    }

    fun equipPart(carId: Int, part: Part): PurchaseResult {
        val p = _progress.value
        if (carId !in p.ownedCars || part.id !in p.ownedParts) return PurchaseResult.NOT_ALLOWED
        update {
            val cur = it.loadouts[carId] ?: emptyMap()
            it.copy(loadouts = it.loadouts + (carId to (cur + (part.category.name to part.id))))
        }
        return PurchaseResult.SUCCESS
    }

    fun unequipPart(carId: Int, part: Part) {
        update {
            val cur = it.loadouts[carId] ?: emptyMap()
            it.copy(loadouts = it.loadouts + (carId to (cur - part.category.name)))
        }
    }

    fun completeLevel(level: Level, stars: Int): LevelReward {
        if (stars <= 0) return LevelReward(0, firstClear = false, mapCompleted = false)
        val prev = _progress.value.stars[level.id] ?: 0
        val firstClear = prev == 0
        var reward = RewardCalculator.reward(level, stars)
        if (firstClear) {
            reward += 25
            if (stars == 3) reward += 30
        } else {
            reward /= 2
        }
        val mapDone = firstClear && level.id == LevelCatalog.maps[level.mapId].lastLevel
        if (mapDone) reward += 500
        update {
            it.copy(
                diamonds = it.diamonds + reward,
                stars = if (stars > prev) it.stars + (level.id to stars) else it.stars,
                unlockedLevel = maxOf(it.unlockedLevel, minOf(LevelCatalog.TOTAL, level.id + 1))
            )
        }
        return LevelReward(reward, firstClear, mapDone)
    }

    fun today(): Long = System.currentTimeMillis() / 86_400_000L

    /** Returns diamonds granted, or 0 if already claimed today. */
    fun claimDaily(): Int {
        if (_progress.value.lastDailyDay == today()) return 0
        update { it.copy(diamonds = it.diamonds + DAILY_REWARD, lastDailyDay = today()) }
        return DAILY_REWARD
    }

    // ---------- persistence ----------
    private fun load(): PlayerProgress {
        val raw = prefs.getString(KEY, null) ?: return PlayerProgress()
        return try {
            val o = JSONObject(raw)
            val stars = mutableMapOf<Int, Int>()
            o.getJSONObject("stars").let { s -> for (k in s.keys()) stars[k.toInt()] = s.getInt(k) }
            val loadouts = mutableMapOf<Int, Map<String, Int>>()
            o.getJSONObject("loadouts").let { l ->
                for (k in l.keys()) {
                    val m = mutableMapOf<String, Int>()
                    val inner = l.getJSONObject(k)
                    for (c in inner.keys()) m[c] = inner.getInt(c)
                    loadouts[k.toInt()] = m
                }
            }
            PlayerProgress(
                diamonds = o.getInt("diamonds"),
                unlockedLevel = o.getInt("unlocked"),
                stars = stars,
                ownedCars = o.getJSONArray("cars").toIntSet(),
                ownedParts = o.getJSONArray("parts").toIntSet(),
                selectedCarId = o.getInt("selected"),
                loadouts = loadouts,
                lastDailyDay = o.getLong("daily")
            )
        } catch (e: Exception) {
            PlayerProgress()
        }
    }

    private fun JSONArray.toIntSet(): Set<Int> = (0 until length()).map { getInt(it) }.toSet()

    private fun toJson(p: PlayerProgress): String = JSONObject().apply {
        put("diamonds", p.diamonds)
        put("unlocked", p.unlockedLevel)
        put("selected", p.selectedCarId)
        put("daily", p.lastDailyDay)
        put("stars", JSONObject().also { o -> p.stars.forEach { (k, v) -> o.put(k.toString(), v) } })
        put("cars", JSONArray(p.ownedCars.toList()))
        put("parts", JSONArray(p.ownedParts.toList()))
        put("loadouts", JSONObject().also { o ->
            p.loadouts.forEach { (car, m) ->
                o.put(car.toString(), JSONObject().also { lo -> m.forEach { (cat, id) -> lo.put(cat, id) } })
            }
        })
    }.toString()

    companion object {
        private const val KEY = "progress_v1"
        const val DAILY_REWARD = 50
    }
}
