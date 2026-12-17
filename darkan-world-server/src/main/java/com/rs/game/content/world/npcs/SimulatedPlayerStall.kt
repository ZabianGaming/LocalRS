package com.rs.game.content.world.npcs

import com.rs.engine.Shop
import com.rs.game.content.ItemConstants
import com.rs.game.content.skills.fishing.Fish
import com.rs.game.content.skills.woodcutting.TreeType
import com.rs.game.model.entity.player.Player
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
        for ((id, savedAmount) in SimulatedPlayerActivityManager.bankedStock(bot)) {
            if (id !in products || !ItemConstants.isTradeable(Item(id, 1))) continue
            val amount = minOf(savedAmount, bot.bank.getItem(id)?.amount ?: 0).coerceAtLeast(0)
            val existing = stock.firstOrNull { it?.item?.id == id }
            if (existing == null) {
                val slot = stock.indexOfFirst { it == null }
                val guidePrice = EconomyPrices.getPrice(id).coerceAtLeast(1)
                val price = ((guidePrice.toLong() * pricePercent + 50) / 100)
                    .coerceIn(1, Int.MAX_VALUE.toLong()).toInt()
                stock[slot] = ShopItem(id, amount, price)
                changed = true
            } else if (existing.item.amount != amount) {
                existing.item.amount = amount
                changed = true
            }
        }
        if (changed) refreshShop()
    }

    override fun restoreItems() = Unit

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

    override fun transferPurchase(player: Player, item: ShopItem, quantity: Int, unitPrice: Int): Int {
        val id = item.item.id
        // Use both the displayed lots and the backing bank balance when settling the sale.
        val available = minOf(quantity, bot.bank.getItem(id)?.amount ?: 0)
        if (available <= 0) return 0
        val inventory = player.inventory
        val before = inventory.getAmountOf(id)
        inventory.addItem(id, available)
        val delivered = (inventory.getAmountOf(id) - before).coerceIn(0, available)
        if (delivered > 0) inventory.removeCoins(unitPrice * delivered)
        return delivered
    }

    override fun onStockPurchased(item: ShopItem, quantity: Int) {
        bot.bank.deleteItem(item.item.id, quantity)
        SimulatedPlayerActivityManager.recordStallSale(bot, item.item.id)
    }

    companion object {
        private val logs = listOf(
            TreeType.NORMAL, TreeType.ACHEY, TreeType.OAK, TreeType.WILLOW, TreeType.TEAK,
            TreeType.MAPLE, TreeType.MAHOGANY, TreeType.ARCTIC_PINE, TreeType.EUCALYPTUS,
            TreeType.YEW, TreeType.MAGIC
        ).flatMap { it.logsId.toList() }.toSet()
        private val fish = listOf(
            Fish.SHRIMP, Fish.ANCHOVIES, Fish.SARDINES, Fish.HERRING, Fish.TROUT, Fish.SALMON,
            Fish.PIKE, Fish.TUNA, Fish.SWORDFISH, Fish.LOBSTER, Fish.MACKEREL, Fish.COD,
            Fish.BASS, Fish.SHARK
        ).map { it.fishId }.toSet()

        fun forBot(bot: SimulatedPlayerBot): SimulatedPlayerStall? = when (bot.routineKind) {
            BotRoutineKind.WOODCUTTING -> SimulatedPlayerStall(bot, logs)
            BotRoutineKind.FISHING -> SimulatedPlayerStall(bot, fish)
            else -> null
        }
    }
}
