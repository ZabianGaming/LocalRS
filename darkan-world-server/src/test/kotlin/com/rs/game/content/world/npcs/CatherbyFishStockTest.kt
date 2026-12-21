package com.rs.game.content.world.npcs

import com.rs.game.content.skills.fishing.Fish
import com.rs.game.content.skills.fishing.Fishing
import com.rs.game.content.skills.fishing.FishingSpot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CatherbyFishStockTest {
    @Test
    fun `catalog unlocks with fishing levels and excludes bycatch`() {
        assertEquals(listOf(Fish.SHRIMP.fishId), CatherbyFishStock.eligibleItems(1))
        assertFalse(Fish.LOBSTER.fishId in CatherbyFishStock.eligibleItems(39))
        assertTrue(Fish.LOBSTER.fishId in CatherbyFishStock.eligibleItems(40))
        assertFalse(Fish.CASKET.fishId in CatherbyFishStock.eligibleItems(99))
    }

    @Test
    fun `a mixed method responds only to shortages of eligible sale fish`() {
        val stock = CatherbyFishStock.itemIds.associateWith { 48 } + (Fish.SWORDFISH.fishId to 0)
        assertNull(CatherbyFishStock.lowestStock(FishingSpot.TUNA_SWORDFISH, 49, stock::getValue))
        assertEquals(0, CatherbyFishStock.lowestStock(FishingSpot.TUNA_SWORDFISH, 50, stock::getValue))
        assertNull(CatherbyFishStock.lowestStock(FishingSpot.BIG_NET, 99, stock::getValue))
    }

    @Test
    fun `the same spot uses the native lobster and harpoon options`() {
        assertEquals(FishingSpot.LOBSTER, Fishing.getSpotForOption(312, 1))
        assertEquals(FishingSpot.TUNA_SWORDFISH, Fishing.getSpotForOption(312, 3))
    }
}
