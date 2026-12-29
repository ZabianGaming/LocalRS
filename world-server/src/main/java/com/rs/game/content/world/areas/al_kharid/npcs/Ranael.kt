package com.rs.game.content.world.areas.al_kharid.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val RANAEL = 544

// Source: OSRS wiki, Transcript:Ranael (standard dialogue).
fun Player.ranaelDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Do you want to buy any armoured skirts? Designed especially for ladies who like to fight.")
        options {
            op("Yes please.") {
                exec { ShopsHandler.openShop(player, "ranaels_super_skirt_store") }
            }
            op("No thank you, that's not my scene.") {
                player(CALM_TALK, "No thank you, that's not my scene.")
            }
        }
    }
}

@ServerStartupEvent
fun mapRanael() {
    onNpcClick(RANAEL, options = arrayOf("Talk-to")) { (player, npc) -> player.ranaelDialogue(npc) }
}
