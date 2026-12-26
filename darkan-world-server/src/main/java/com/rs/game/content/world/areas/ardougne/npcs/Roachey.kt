package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val ROACHEY = 592

// Source: OSRS wiki, Transcript:Roachey (standard dialogue).
fun Player.roacheyDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Would you like to buy some fishing equipment, or sell some fish?")
        options {
            op("Yes please.") {
                exec { ShopsHandler.openShop(player, "fishing_guild_shop") }
            }
            op("No thank you.") {
                player(CALM_TALK, "No thank you.")
            }
        }
    }
}

@ServerStartupEvent
fun mapRoachey() {
    onNpcClick(ROACHEY, options = arrayOf("Talk-to")) { (player, npc) -> player.roacheyDialogue(npc) }
}
