package com.rs.game.ge

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration

class GEDeliveryPricingTest {
    @Test
    fun `instant premiums follow the price tiers`() {
        assertEquals(1_049, GEDeliveryPricing.instantPrice(999))
        assertEquals(1_075, GEDeliveryPricing.instantPrice(1_000))
        assertEquals(537_499, GEDeliveryPricing.instantPrice(499_999))
        assertEquals(550_000, GEDeliveryPricing.instantPrice(500_000))
        assertEquals(5_499_999, GEDeliveryPricing.instantPrice(4_999_999))
        assertEquals(6_000_000, GEDeliveryPricing.instantPrice(5_000_000))
        assertEquals(Integer.MAX_VALUE, GEDeliveryPricing.instantPrice(Integer.MAX_VALUE - 1))
    }

    @Test
    fun `every increase within a premium tier accelerates delivery`() {
        val guide = 10_000
        val base = GEDeliveryPricing.quote(guide, 1, guide)
        val half = GEDeliveryPricing.quote(guide, 1, 10_375)
        val near = GEDeliveryPricing.quote(guide, 1, 10_749)
        assertTrue(base.delayMillis() > half.delayMillis())
        assertTrue(half.delayMillis() > near.delayMillis())
        assertEquals(base.delayMillis() / 4, half.delayMillis())
        assertEquals(0L, GEDeliveryPricing.quote(guide, 1, 10_750).delayMillis())
        assertEquals(10_750, GEDeliveryPricing.quote(guide, 1, 11_000).price())
        assertNull(GEDeliveryPricing.quote(guide, 1, 9_999))
    }

    @Test
    fun `order value increases wait without imposing a quantity cap`() {
        assertEquals(Duration.ofHours(4).toMillis(), GEDeliveryPricing.quote(100, 1, 100).delayMillis())
        assertTrue(GEDeliveryPricing.quote(100, 100_000, 100).delayMillis() > GEDeliveryPricing.quote(100, 1, 100).delayMillis())
        assertEquals(0L, GEDeliveryPricing.quote(100, 100_000, 105).delayMillis())
    }
}
