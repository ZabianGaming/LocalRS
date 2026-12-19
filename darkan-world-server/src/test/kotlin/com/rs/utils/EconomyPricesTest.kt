package com.rs.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EconomyPricesTest {
    @Test
    fun `historical price resource contains the late 2011 market`() {
        val prices = EconomyPrices.loadHistoricalPrices()
        assertTrue(prices.size >= 3450)
        assertTrue(prices.values.all { it > 0 })
        assertEquals(17_222_509, prices[11726]) // Bandos tassets
        assertEquals(16_183_121, prices[11724]) // Bandos chestplate
        assertEquals(326_091_470, prices[20139]) // Torva platebody
        assertEquals(627_878_175, prices[13740]) // Divine spirit shield
        assertEquals(415_462, prices[4151]) // Abyssal whip
        assertEquals(266, prices[561]) // Nature rune
        assertEquals(162, prices[1511]) // Logs
        assertEquals(20_426, prices[5698]) // Dragon dagger (p++)
    }

    @Test
    fun `price data excludes special currencies and staff items`() {
        val prices = EconomyPrices.loadHistoricalPrices()
        assertTrue(995 !in prices)
        assertTrue(12183 !in prices)
        assertTrue(25357 !in prices)
    }
}
