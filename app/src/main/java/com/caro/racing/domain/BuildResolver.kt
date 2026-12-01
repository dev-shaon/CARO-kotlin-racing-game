package com.caro.racing.domain

import com.caro.racing.data.CarCatalog
import com.caro.racing.data.PartCatalog
import com.caro.racing.data.model.CarBuild
import com.caro.racing.data.model.CarStats
import com.caro.racing.data.model.PartCategory
import com.caro.racing.data.model.PlayerProgress

object BuildResolver {
    fun resolve(carId: Int, p: PlayerProgress): CarBuild {
        val car = CarCatalog.byId(carId)
        val equipped = (p.loadouts[carId] ?: emptyMap()).values.mapNotNull { PartCatalog.byId(it) }
        var stats = car.stats
        equipped.forEach { stats += it.bonus }
        return CarBuild(
            car = car,
            stats = stats.capped(),
            bodyColor = equipped.firstOrNull { it.category == PartCategory.PAINT }?.color ?: car.bodyColor,
            spoiler = equipped.firstOrNull { it.category == PartCategory.SPOILER }?.variant ?: 0,
            kit = equipped.firstOrNull { it.category == PartCategory.BODYKIT }?.variant ?: 0,
            rimColor = equipped.firstOrNull { it.category == PartCategory.RIMS }?.color ?: 0xFF9AA0A6,
            surfaces = equipped.flatMap { it.surfaces }.toSet()
        )
    }
}
