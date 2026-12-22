package com.rs.game.content.world.areas.varrock.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val ROMILY_WEAKLAX = 3205

// Source: OSRS wiki, Transcript:Romily Weaklax (standard dialogue; pie-baking errand options need the errand system).
fun Player.romilyWeaklaxDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hello and welcome to my pie shop, how can I help you?")
        options {
            op("I'd like to buy some pies.") {
                exec { ShopsHandler.openShop(player, "pie_shop") }
            }
            op("I'm good thanks.") {
                player(CALM_TALK, "I'm good thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapRomilyWeaklax() {
    onNpcClick(ROMILY_WEAKLAX, options = arrayOf("Talk-to")) { (player, npc) -> player.romilyWeaklaxDialogue(npc) }
}
