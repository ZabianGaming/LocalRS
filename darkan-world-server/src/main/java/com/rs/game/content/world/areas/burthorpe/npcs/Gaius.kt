package com.rs.game.content.world.areas.burthorpe.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val GAIUS = 586

// Source: OSRS wiki, Transcript:Gaius (standard dialogue).
fun Player.gaiusDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to my two-handed sword shop.")
        options {
            op("Let's trade.") {
                exec { ShopsHandler.openShop(player, "gaius_two_handed_shop") }
            }
            op("Thanks, but not today.") {
                player(CALM_TALK, "Thanks, but not today.")
                npc(npc, CALM_TALK, "Very well, but do please call again.")
            }
        }
    }
}

@ServerStartupEvent
fun mapGaius() {
    onNpcClick(GAIUS, options = arrayOf("Talk-to")) { (player, npc) -> player.gaiusDialogue(npc) }
}
