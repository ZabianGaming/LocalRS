package com.rs.game.content.world.npcs

import com.rs.game.content.skills.fishing.Fish
import com.rs.game.content.skills.fishing.FishingSpot

internal object CatherbyFishStock {
    val methods = setOf(
        FishingSpot.SHRIMP, FishingSpot.SEA_BAIT, FishingSpot.BIG_NET,
        FishingSpot.TUNA_SWORDFISH, FishingSpot.LOBSTER, FishingSpot.SHARK
    )
    private val bycatch = setOf(Fish.SEAWEED, Fish.OYSTER, Fish.CASKET, Fish.LEATHER_BOOTS, Fish.LEATHER_GLOVES)
    val bycatchIds = bycatch.map { it.fishId }.toSet()
    private val products = methods.flatMap { it.fish }.toSet() - bycatch
    val itemIds = products.map { it.fishId }.toSet()

    fun eligibleItems(level: Int): List<Int> = products.filter { it.level <= level }.map { it.fishId }

    fun lowestStock(method: FishingSpot, level: Int, stock: (Int) -> Int): Int? = method.fish
        .asSequence()
        .filter { it in products && it.level <= level }
        .map { stock(it.fishId) }
        .filter(GatheredStallStock::isLow)
        .minOrNull()
}
