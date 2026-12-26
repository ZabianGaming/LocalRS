package com.rs.game.content.world.areas.nardah.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val SEDDU = 3038

// Source: OSRS wiki, Transcript:Seddu (standard dialogue).
fun Player.sedduDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "I buy and sell adventurer's equipment, do you want to trade?")
        options {
            op("Yes please.") {
                exec { ShopsHandler.openShop(player, "seddus_adventure_store") }
            }
            op("No thank you.") {
                player(CALM_TALK, "No thank you.")
            }
        }
    }
}

@ServerStartupEvent
fun mapSeddu() {
    onNpcClick(SEDDU, options = arrayOf("Talk-to")) { (player, npc) -> player.sedduDialogue(npc) }
}
