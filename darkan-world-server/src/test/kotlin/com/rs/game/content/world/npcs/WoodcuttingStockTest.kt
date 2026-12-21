package com.rs.game.content.world.npcs

import com.rs.game.content.skills.woodcutting.TreeType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WoodcuttingStockTest {
    private val logs = TreeType.NORMAL.logsId.single()
    private val oak = TreeType.OAK.logsId.single()

    @Test
    fun `a depleted product only triggers a trip when the bot can gather it`() {
        val stock = mapOf(logs to 48, oak to 0)
        assertNull(WoodcuttingStock.refillTree(14, stock::getValue))
        assertEquals(TreeType.OAK, WoodcuttingStock.refillTree(15, stock::getValue))
    }

    @Test
    fun `the emptier product takes priority and healthy stock needs no refill`() {
        assertEquals(TreeType.NORMAL, WoodcuttingStock.refillTree(15) { if (it == logs) 0 else 12 })
        assertNull(WoodcuttingStock.refillTree(15) { 13 })
    }

    @Test
    fun `willow and maple join the catalog at their woodcutting levels`() {
        assertFalse(TreeType.WILLOW in WoodcuttingStock.eligibleTrees(29))
        assertTrue(TreeType.WILLOW in WoodcuttingStock.eligibleTrees(30))
        assertFalse(TreeType.MAPLE in WoodcuttingStock.eligibleTrees(44))
        assertTrue(TreeType.MAPLE in WoodcuttingStock.eligibleTrees(45))
        val maple = TreeType.MAPLE.logsId.single()
        assertNull(WoodcuttingStock.refillTree(44) { if (it == maple) 0 else 48 })
        assertEquals(TreeType.MAPLE, WoodcuttingStock.refillTree(45) { if (it == maple) 0 else 24 })
    }

    @Test
    fun `old stock above the target can still sell but leaves no room for deposits`() {
        assertEquals(8, GatheredStallStock.remainingSpace(40))
        assertEquals(0, GatheredStallStock.remainingSpace(60))
        assertEquals(100, GatheredStallStock.price(100, 60))
        assertEquals(125, GatheredStallStock.price(100, 0))
        assertEquals(Int.MAX_VALUE, GatheredStallStock.price(Int.MAX_VALUE, 0))
    }
}
