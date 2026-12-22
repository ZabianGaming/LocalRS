package com.rs.game.content.world.areas.global.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

/** Farming shopkeepers: Vanessa (Catherby), Richard (north of Ardougne) and Alice (Morytania). */
private val FARMING_SHOPS = mapOf(
    2305 to "vanessas_farming_shop",
    2306 to "richards_farming_shop",
    2307 to "alices_farming_shop",
)

// Source: OSRS wiki, Transcript:Vanessa, Transcript:Richard (Ardougne) and Transcript:Alice (standard dialogue).
// All three share it; Alice's Animal Magnetism variant is quest-dependent.
fun Player.farmingShopkeeperDialogue(npc: NPC) {
    val player = this
    val shop = FARMING_SHOPS[npc.id] ?: return
    startConversation {
        npc(npc, CALM_TALK, "Hello. How can I help you?")
        options {
            op("What are you selling?") {
                exec { ShopsHandler.openShop(player, shop) }
            }
            op("Can you give me any Farming advice?") {
                player(CALM_TALK, "Can you give me any Farming advice?")
                npc(npc, CALM_TALK, "Yes - ask a gardener.")
            }
            op("I'm okay, thank you.") {
                player(CALM_TALK, "I'm okay, thank you.")
            }
        }
    }
}

@ServerStartupEvent
fun mapFarmingShopkeepers() {
    onNpcClick(*FARMING_SHOPS.keys.toTypedArray(), options = arrayOf("Talk-to")) { (player, npc) ->
        player.farmingShopkeeperDialogue(npc)
    }
}
