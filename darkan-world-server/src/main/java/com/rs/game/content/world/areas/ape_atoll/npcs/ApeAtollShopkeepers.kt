package com.rs.game.content.world.areas.ape_atoll.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

/** Ape Atoll shopkeepers: id to (what they sell, shop key). */
private val APE_ATOLL_SHOPS = mapOf(
    1433 to ("some food" to "solihibs_food_stall"),
    1434 to ("some scimitars" to "dagas_scimitar_smithy"),
    1435 to ("some magical items" to "tutabs_magical_market"),
    1437 to ("some crafting equipment" to "hamabs_crafting_emporium"),
)

// Source: OSRS wiki, Transcript:Solihib, Transcript:Daga, Transcript:Tutab and Transcript:Hamab (standard dialogue).
// Daga's separate dragon scimitar sale is omitted.
fun Player.apeAtollShopkeeperDialogue(npc: NPC) {
    val player = this
    val (wares, shop) = APE_ATOLL_SHOPS[npc.id] ?: return
    startConversation {
        npc(npc, CALM_TALK, "Would you like to buy or sell $wares?")
        options {
            op("Yes, please.") {
                player(CALM_TALK, "Yes, please.")
                exec { ShopsHandler.openShop(player, shop) }
            }
            op("No, thanks.") {
                player(CALM_TALK, "No, thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapApeAtollShopkeepers() {
    onNpcClick(*APE_ATOLL_SHOPS.keys.toTypedArray(), options = arrayOf("Talk-to")) { (player, npc) ->
        player.apeAtollShopkeeperDialogue(npc)
    }
}
