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

    @Test
    fun `instant sale discounts mirror the purchase tiers`() {
        assertEquals(949, GEDeliveryPricing.instantSellPrice(999))
        assertEquals(925, GEDeliveryPricing.instantSellPrice(1_000))
        assertEquals(462_499, GEDeliveryPricing.instantSellPrice(499_999))
        assertEquals(450_000, GEDeliveryPricing.instantSellPrice(500_000))
        assertEquals(4_499_999, GEDeliveryPricing.instantSellPrice(4_999_999))
        assertEquals(4_000_000, GEDeliveryPricing.instantSellPrice(5_000_000))
        assertEquals(1, GEDeliveryPricing.instantSellPrice(1))
        assertEquals(925, GEDeliveryPricing.quoteSale(1_000, 1500, 900).price())
        assertEquals(0L, GEDeliveryPricing.quoteSale(1_000, 1500, 925).delayMillis())
    }

    @Test
    fun `sale waits increase continuously from discount to premium`() {
        val guide = 1_000
        val mid = GEDeliveryPricing.quoteSale(guide, 1, guide)
        val discount = GEDeliveryPricing.quoteSale(guide, 1, 950)
        val premium = GEDeliveryPricing.quoteSale(guide, 1, 1_075)
        assertEquals(Duration.ofHours(1).toMillis(), mid.delayMillis())
        assertTrue(discount.delayMillis() < mid.delayMillis())
        assertEquals(mid.delayMillis() * 4, premium.delayMillis())
        assertTrue(GEDeliveryPricing.quoteSale(guide, 10_000, guide).delayMillis() > mid.delayMillis())
        assertNull(GEDeliveryPricing.quoteSale(guide, 1, 1_076))
        assertNull(GEDeliveryPricing.quoteSale(guide, 1, 0))
    }

    @Test
    fun `general store beats instant sale for above alchemy guide values`() {
        assertEquals(9_625, GEDeliveryPricing.generalStorePrice(10_000, 3_000, 2_000))
        assertEquals(9_950, GEDeliveryPricing.generalStorePrice(10_000, 9_900, 2_000))
        assertEquals(2_000, GEDeliveryPricing.generalStorePrice(10_000, 10_000, 2_000))
        assertEquals(450, GEDeliveryPricing.generalStorePrice(300, 400, 450))
        assertEquals(2, GEDeliveryPricing.generalStorePrice(2, 1, 1))
        assertTrue(GEDeliveryPricing.generalStorePrice(Int.MAX_VALUE, 1, 1) > GEDeliveryPricing.instantSellPrice(Int.MAX_VALUE))
    }
}
