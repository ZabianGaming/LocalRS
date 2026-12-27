package com.rs.game.content.world.npcs

import com.rs.engine.Shop
import com.rs.game.content.ItemConstants
import com.rs.game.content.skills.fishing.Fish
import com.rs.game.content.skills.woodcutting.TreeType
import com.rs.game.model.entity.player.Player
import com.rs.game.model.entity.player.Skills
import com.rs.lib.game.Item
import com.rs.utils.EconomyPrices
import com.rs.utils.shop.ShopItem
import java.util.Locale

/** The shop is a view of one bot's banked produce, with stable slots for open interfaces. */
internal class SimulatedPlayerStall(
    private val bot: SimulatedPlayerBot,
    private val products: Set<Int>
) : Shop("${bot.displayName}'s supplies", 995, arrayOfNulls<ShopItem>(products.size), false, true) {
    private val pricePercent = 67 + Math.floorMod(
        bot.username.lowercase(Locale.ROOT).hashCode(), 67
    )

    fun refreshStock() {
        val stock = mainStock
        var changed = false
        val saved = SimulatedPlayerActivityManager.bankedStock(bot)
        val catalog = when (bot.routineKind) {
            BotRoutineKind.WOODCUTTING -> WoodcuttingStock.eligibleTrees(bot.skills.getLevelForXp(Skills.WOODCUTTING))
                .map { it.logsId.single() }
            BotRoutineKind.FISHING -> bot.fishStock?.eligibleItems(bot.skills.getLevelForXp(Skills.FISHING)).orEmpty()
            BotRoutineKind.MINING -> MiningStock.eligibleRocks(bot.skills.getLevelForXp(Skills.MINING)).map { it.oreId }
            else -> emptyList()
        }
        for (id in catalog.toSet() + saved.keys) {
            if (id !in products || !ItemConstants.isTradeable(Item(id, 1))) continue
            val amount = minOf(saved[id] ?: 0, bot.bank.getItem(id)?.amount ?: 0).coerceAtLeast(0)
            val existing = stock.firstOrNull { it?.item?.id == id }
            if (existing == null) {
                val slot = stock.indexOfFirst { it == null }
                stock[slot] = ShopItem(id, amount, priceFor(id, amount))
                changed = true
            } else if (existing.item.amount != amount) {
                existing.item.amount = amount
                existing.customPrice = priceFor(id, amount)
                changed = true
            }
        }
        if (changed) refreshShop()
    }

    override fun restoreItems() = Unit

    override fun supportsNotedPurchases() = true

    override fun sendValue(player: Player, slotId: Int) =
        player.sendMessage("This stall only sells its own supplies.")

    override fun sendInfo(player: Player, slotId: Int, isBuying: Boolean) {
        if (isBuying) super.sendInfo(player, slotId, true)
        else sendValue(player, slotId)
    }

    override fun buy(player: Player, slotId: Int, quantity: Int) {
        // A confirmation from an earlier shop must not buy from a closed stall.
        if (player.tempAttribs.getO<Shop>("Shop") !== this || bot.hasFinished()) return
        super.buy(player, slotId, quantity)
    }

    override fun transferPurchase(player: Player, item: ShopItem, deliveryId: Int, quantity: Int, unitPrice: Int): Int {
        val id = item.item.id
        // Use both the displayed lots and the backing bank balance when settling the sale.
        val available = minOf(quantity, bot.bank.getItem(id)?.amount ?: 0)
        if (available <= 0) return 0
        val inventory = player.inventory
        val before = inventory.getAmountOf(deliveryId)
        inventory.addItem(deliveryId, available)
        val delivered = (inventory.getAmountOf(deliveryId) - before).coerceIn(0, available)
        if (delivered > 0) inventory.removeCoins(unitPrice * delivered)
        return delivered
    }

    override fun onStockPurchased(item: ShopItem, quantity: Int) {
        val id = item.item.id
        bot.bank.deleteItem(id, quantity)
        SimulatedPlayerActivityManager.recordStallSale(bot, id, item.customPrice * quantity)
        item.customPrice = priceFor(id, item.item.amount)
    }

    private fun priceFor(id: Int, stock: Int): Int {
        val guidePrice = EconomyPrices.getPrice(id).coerceAtLeast(1)
        val basePrice = ((guidePrice.toLong() * pricePercent + 50) / 100)
            .coerceIn(1, Int.MAX_VALUE.toLong()).toInt()
        val managedStock = when (bot.routineKind) {
            BotRoutineKind.WOODCUTTING -> id in WoodcuttingStock.itemIds
            BotRoutineKind.FISHING -> bot.fishStock?.itemIds?.contains(id) == true
            BotRoutineKind.MINING -> id in MiningStock.itemIds
            else -> false
        }
        return if (managedStock) GatheredStallStock.price(basePrice, stock) else basePrice
    }

    companion object {
        private val logs = listOf(
            TreeType.NORMAL, TreeType.ACHEY, TreeType.OAK, TreeType.WILLOW, TreeType.TEAK,
            TreeType.MAPLE, TreeType.MAHOGANY, TreeType.ARCTIC_PINE, TreeType.EUCALYPTUS,
            TreeType.YEW, TreeType.MAGIC
        ).flatMap { it.logsId.toList() }.toSet()
        // Catherby saves may hold river fish from an older routine, so every fisher's stall accepts both catalogs.
        val fishProducts = FishStock.CATHERBY.itemIds + FishStock.LUMBRIDGE.itemIds

        fun forBot(bot: SimulatedPlayerBot): SimulatedPlayerStall? = when (bot.routineKind) {
            BotRoutineKind.WOODCUTTING -> SimulatedPlayerStall(bot, logs)
            BotRoutineKind.FISHING -> SimulatedPlayerStall(bot, fishProducts)
            BotRoutineKind.MINING -> SimulatedPlayerStall(bot, MiningStock.itemIds)
            else -> null
        }
    }
}
