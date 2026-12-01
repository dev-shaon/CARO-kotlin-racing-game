package com.caro.racing.data

import com.caro.racing.data.model.CarStats
import com.caro.racing.data.model.Part
import com.caro.racing.data.model.PartCategory

/** 66 car body parts / upgrades, bought with diamonds. */
object PartCatalog {
    val parts: List<Part> = buildList {
        var id = 1
        fun add(cat: PartCategory, name: String, price: Int, bonus: CarStats = CarStats(),
                color: Long = 0L, variant: Int = 0, surfaces: Set<Int> = emptySet()) {
            add(Part(id++, cat, name, price, bonus, color, variant, surfaces))
        }

        val enginePrice = listOf(150, 400, 900, 1800, 3500)
        val engineSpeed = listOf(4, 8, 13, 19, 26)
        val engineAcc = listOf(3, 6, 10, 15, 20)
        for (i in 0 until 5) add(PartCategory.ENGINE, "Engine Stage ${i + 1}", enginePrice[i],
            CarStats(topSpeed = engineSpeed[i], acceleration = engineAcc[i]))

        add(PartCategory.TIRES, "Street Tires", 100, CarStats(handling = 4))
        add(PartCategory.TIRES, "Sport Tires", 300, CarStats(handling = 8))
        add(PartCategory.TIRES, "Off-road Tires", 500, CarStats(handling = 6), surfaces = setOf(0, 3))
        add(PartCategory.TIRES, "Snow Tires", 500, CarStats(handling = 6), surfaces = setOf(2))
        add(PartCategory.TIRES, "Racing Slicks", 1500, CarStats(handling = 16))

        val brakePrice = listOf(120, 450, 1200)
        val brakeBonus = listOf(6, 12, 20)
        for (i in 0 until 3) add(PartCategory.BRAKES, "Brakes Mk${i + 1}", brakePrice[i], CarStats(braking = brakeBonus[i]))

        val nitroPrice = listOf(200, 700, 1800)
        val nitroBonus = listOf(8, 16, 26)
        for (i in 0 until 3) add(PartCategory.NITRO, "Nitro Tank ${i + 1}", nitroPrice[i], CarStats(nitro = nitroBonus[i]))

        val spoilers = listOf("Lip", "Duck-tail", "Mid Wing", "GT Wing", "Carbon Wing",
            "Dual Wing", "Aero Blade", "Racing Wing", "Dragon Wing", "Hyper Wing")
        for (i in spoilers.indices) add(PartCategory.SPOILER, spoilers[i], 80 + 90 * i,
            CarStats(handling = 1 + i / 3), variant = i + 1)

        val kits = listOf("Street Kit", "Sport Kit", "Wide Kit", "Track Kit", "Carbon Kit",
            "Drift Kit", "Rally Kit", "GT Kit", "Pro Kit", "Hyper Kit")
        for (i in kits.indices) add(PartCategory.BODYKIT, kits[i], 120 + 150 * i,
            CarStats(braking = i / 3), variant = i + 1)

        val paints = listOf(
            "Crimson" to 0xFFE53935, "Ocean" to 0xFF1E88E5, "Lime" to 0xFF7CB342, "Sunny" to 0xFFFDD835,
            "Violet" to 0xFF8E24AA, "Orange" to 0xFFFB8C00, "Aqua" to 0xFF00ACC1, "Pink" to 0xFFEC407A,
            "Chocolate" to 0xFF6D4C41, "Slate" to 0xFF546E7A, "Pearl" to 0xFFECEFF1, "Onyx" to 0xFF1B1B1F,
            "Gold" to 0xFFFFC107, "Silver" to 0xFFB0BEC5, "Neon Green" to 0xFF39FF14, "Neon Pink" to 0xFFFF2DAA,
            "Midnight" to 0xFF1A237E, "Mint" to 0xFF69F0AE, "Bronze" to 0xFFB87333, "Ruby" to 0xFF9B111E
        )
        for (i in paints.indices) add(PartCategory.PAINT, paints[i].first, 50 + 40 * i, color = paints[i].second)

        val rims = listOf(
            "Chrome" to 0xFFCFD8DC, "Gold" to 0xFFFFC107, "Red" to 0xFFE53935, "Blue" to 0xFF29B6F6,
            "Lime" to 0xFF76FF03, "Purple" to 0xFFAA00FF, "Orange" to 0xFFFF9100, "White" to 0xFFFFFFFF,
            "Pink" to 0xFFFF4081, "Black" to 0xFF212121
        )
        for (i in rims.indices) add(PartCategory.RIMS, "${rims[i].first} Rims", 60 + 50 * i, color = rims[i].second)
    }

    private val index = parts.associateBy { it.id }

    fun byId(id: Int): Part? = index[id]
    fun byCategory(c: PartCategory): List<Part> = parts.filter { it.category == c }

    fun bonusText(p: Part): String {
        val b = p.bonus
        val out = mutableListOf<String>()
        if (b.topSpeed != 0) out += "+${b.topSpeed} Speed"
        if (b.acceleration != 0) out += "+${b.acceleration} Accel"
        if (b.handling != 0) out += "+${b.handling} Handling"
        if (b.braking != 0) out += "+${b.braking} Brake"
        if (b.nitro != 0) out += "+${b.nitro} Nitro"
        if (p.surfaces.isNotEmpty()) out += "Grip on " + p.surfaces.joinToString { MapThemes.byId(it).name }
        return if (out.isEmpty()) "Cosmetic" else out.joinToString("  ")
    }
}
