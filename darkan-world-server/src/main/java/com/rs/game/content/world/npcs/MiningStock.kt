package com.rs.game.content.world.npcs

import com.rs.game.content.skills.mining.RockType

/** Ores sold by Varrock miners. Gems and other rare drops are not part of the stall. */
internal object MiningStock {
    val rocks = MiningSite.entries.flatMap { it.rocks }.distinct()
    val itemIds = rocks.map { it.oreId }.toSet()

    fun eligibleRocks(level: Int): List<RockType> = rocks.filter { it.level <= level }

    fun refillRock(level: Int, stock: (Int) -> Int): RockType? = eligibleRocks(level)
        .map { it to stock(it.oreId) }
        .filter { (_, amount) -> GatheredStallStock.isLow(amount) }
        .minByOrNull { (_, amount) -> amount }?.first
}

internal val RockType.oreId: Int get() = ores.single().id
