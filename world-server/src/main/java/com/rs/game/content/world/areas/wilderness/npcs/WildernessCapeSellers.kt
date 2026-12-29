package com.rs.game.content.world.areas.wilderness.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

/** Wilderness team cape sellers and the shop each one opens (Trade is registered by ShopsHandler). */
private val CAPE_SELLER_SHOPS = mapOf(
    1778 to "william_team_cape_shop",
    1779 to "team_cape_ian_shop",
    1780 to "team_cape_larry_shop",
    1781 to "team_cape_darren_shop",
    1782 to "team_cape_edward_shop",
    1783 to "team_cape_richard_shop",
    1784 to "team_cape_neil_shop",
    1785 to "team_cape_edmond_shop",
    1786 to "team_cape_simon_shop",
    1787 to "team_cape_sam_shop",
)

// Source: OSRS wiki, Transcript:Richard (merchant) — shared by every team cape seller.
fun Player.wildernessCapeSellerDialogue(npc: NPC) {
    val shop = CAPE_SELLER_SHOPS[npc.id] ?: return
    startConversation {
        npc(npc, HAPPY_TALKING, "Hello there, are you interested in buying one of my special capes?")
        label("capeOps")
        options {
            op("What's so special about your capes?") {
                player(CALM_TALK, "What's so special about your capes?")
                npc(npc, CALM_TALK, "Ahh well they make it less likely that you'll accidently attack anyone wearing the same cape as you and easier to attack everyone else. They also make it easier to distinguish people who're wearing the same cape as you")
                npc(npc, CALM_TALK, "from everyone else. They're very useful when out in the wilderness with friends or anyone else you don't want to harm.")
                npc(npc, HAPPY_TALKING, "So would you like to buy one?")
                goto("capeOps")
            }
            op("Yes please!") {
                exec { ShopsHandler.openShop(this@wildernessCapeSellerDialogue, shop) }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapWildernessCapeSellers() {
    onNpcClick(*CAPE_SELLER_SHOPS.keys.toTypedArray(), options = arrayOf("Talk-to")) { (player, npc) ->
        player.wildernessCapeSellerDialogue(npc)
    }
}
