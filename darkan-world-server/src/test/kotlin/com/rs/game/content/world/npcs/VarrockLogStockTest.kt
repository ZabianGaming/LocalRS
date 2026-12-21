package com.rs.game.content.world.npcs

import com.rs.game.content.skills.woodcutting.TreeType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class VarrockLogStockTest {
    private val logs = TreeType.NORMAL.logsId.single()
    private val oak = TreeType.OAK.logsId.single()

    @Test
    fun `a depleted product only triggers a trip when the bot can gather it`() {
        val stock = mapOf(logs to 48, oak to 0)
        assertNull(VarrockLogStock.refillTree(14, stock::getValue))
        assertEquals(TreeType.OAK, VarrockLogStock.refillTree(15, stock::getValue))
    }

    @Test
    fun `the emptier product takes priority and healthy stock needs no refill`() {
        assertEquals(TreeType.NORMAL, VarrockLogStock.refillTree(15) { if (it == logs) 0 else 12 })
        assertNull(VarrockLogStock.refillTree(15) { 13 })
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
