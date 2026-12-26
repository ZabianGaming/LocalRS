package com.rs.game.content.world.areas.varrock.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val HORVIK = 549

// Source: OSRS wiki, Transcript:Horvik (standard dialogue).
fun Player.horvikDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Hello, do you need any help?")
        options {
            op("No thanks. I'm just looking around.") {
                player(CALM_TALK, "No thanks. I'm just looking around.")
                npc(npc, HAPPY_TALKING, "Well, come and see me if you're ever in need of armour!")
            }
            op("Do you want to trade?") {
                exec { ShopsHandler.openShop(player, "horviks_armour_shop") }
            }
        }
    }
}

@ServerStartupEvent
fun mapHorvik() {
    onNpcClick(HORVIK, options = arrayOf("Talk-to")) { (player, npc) -> player.horvikDialogue(npc) }
}
