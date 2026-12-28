package com.rs.game.content.world.npcs

import com.rs.game.content.skills.mining.RockType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MiningStockTest {
    @Test
    fun `ore catalog unlocks with mining level`() {
        val beginner = MiningStock.eligibleRocks(1)
        assertTrue(RockType.COPPER in beginner && RockType.TIN in beginner && RockType.CLAY in beginner)
        assertFalse(RockType.IRON in beginner)
        assertTrue(RockType.IRON in MiningStock.eligibleRocks(15))
        assertTrue(RockType.SILVER in MiningStock.eligibleRocks(20))
        assertEquals(setOf(434, 436, 438, 440, 442), MiningStock.itemIds)
    }

    @Test
    fun `miners restock the lowest eligible ore`() {
        val stock = MiningStock.itemIds.associateWith { 48 } + mapOf(440 to 2, 442 to 0)
        assertEquals(RockType.IRON, MiningStock.refillRock(19, stock::getValue))
        assertEquals(RockType.SILVER, MiningStock.refillRock(20, stock::getValue))
        assertNull(MiningStock.refillRock(99) { 48 })
    }

    @Test
    fun `a miner prefers the home mine and falls back to the other mine for shared ores`() {
        assertEquals(MiningSite.VARROCK_WEST, MiningSite.forRock(RockType.TIN, MiningSite.VARROCK_WEST))
        assertEquals(MiningSite.VARROCK_EAST, MiningSite.forRock(RockType.TIN, MiningSite.VARROCK_WEST, avoid = MiningSite.VARROCK_WEST))
        assertEquals(MiningSite.VARROCK_EAST, MiningSite.forRock(RockType.COPPER, MiningSite.VARROCK_WEST))
        assertNull(MiningSite.forRock(RockType.COPPER, MiningSite.VARROCK_WEST, avoid = MiningSite.VARROCK_EAST))
    }
}
