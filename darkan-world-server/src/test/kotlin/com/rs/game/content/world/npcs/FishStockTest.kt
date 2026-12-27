package com.rs.game.content.world.npcs

import com.rs.game.content.skills.fishing.Fish
import com.rs.game.content.skills.fishing.Fishing
import com.rs.game.content.skills.fishing.FishingSpot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FishStockTest {
    @Test
    fun `catalog unlocks with fishing levels and excludes bycatch`() {
        assertEquals(listOf(Fish.SHRIMP.fishId), FishStock.CATHERBY.eligibleItems(1))
        assertFalse(Fish.LOBSTER.fishId in FishStock.CATHERBY.eligibleItems(39))
        assertTrue(Fish.LOBSTER.fishId in FishStock.CATHERBY.eligibleItems(40))
        assertFalse(Fish.CASKET.fishId in FishStock.CATHERBY.eligibleItems(99))
    }

    @Test
    fun `a mixed method responds only to shortages of eligible sale fish`() {
        val stock = FishStock.CATHERBY.itemIds.associateWith { 48 } + (Fish.SWORDFISH.fishId to 0)
        assertNull(FishStock.CATHERBY.lowestStock(FishingSpot.TUNA_SWORDFISH, 49, stock::getValue))
        assertEquals(0, FishStock.CATHERBY.lowestStock(FishingSpot.TUNA_SWORDFISH, 50, stock::getValue))
        assertNull(FishStock.CATHERBY.lowestStock(FishingSpot.BIG_NET, 99, stock::getValue))
    }

    @Test
    fun `the same spot uses the native lobster and harpoon options`() {
        assertEquals(FishingSpot.LOBSTER, Fishing.getSpotForOption(312, 1))
        assertEquals(FishingSpot.TUNA_SWORDFISH, Fishing.getSpotForOption(312, 3))
    }

    @Test
    fun `Lumbridge sells river and swamp fish but no sea catches`() {
        val catalog = FishStock.LUMBRIDGE.eligibleItems(99)
        assertTrue(listOf(Fish.SHRIMP, Fish.SARDINES, Fish.TROUT, Fish.SALMON, Fish.PIKE).all { it.fishId in catalog })
        assertFalse(Fish.LOBSTER.fishId in catalog)
        assertEquals(FishingSpot.FLY_FISHING, Fishing.getSpotForOption(329, 1))
        assertEquals(FishingSpot.PIKE, Fishing.getSpotForOption(329, 3))
    }

    @Test
    fun `fishers choose the Lumbridge site that holds their lowest stock`() {
        val stock = FishStock.LUMBRIDGE.itemIds.associateWith { 48 } + (Fish.PIKE.fishId to 3)
        assertEquals(FishingSite.LUMBRIDGE_RIVER, FishingSite.refillSite(FishStock.LUMBRIDGE, 99, stock::getValue))
        val swampShortage = FishStock.LUMBRIDGE.itemIds.associateWith { 48 } + (Fish.SHRIMP.fishId to 0)
        assertEquals(FishingSite.LUMBRIDGE_SWAMP, FishingSite.refillSite(FishStock.LUMBRIDGE, 99, swampShortage::getValue))
        assertNull(FishingSite.refillSite(FishStock.LUMBRIDGE, 99) { 48 })
    }
}
