package com.rs.game.content.world.areas.taverley.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val JATIX = 587

// Source: OSRS wiki, Transcript:Jatix (standard dialogue).
fun Player.jatixDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Hello, how can I help you?")
        options {
            op("What are you selling?") {
                exec { ShopsHandler.openShop(player, "jatixs_herblore_shop") }
            }
            op("You can't; I'm beyond help.") {
                player(SAD_MILD, "You can't; I'm beyond help.")
            }
            op("I'm okay, thank you.") {
                player(CALM_TALK, "I'm okay, thank you.")
            }
        }
    }
}

@ServerStartupEvent
fun mapJatix() {
    onNpcClick(JATIX, options = arrayOf("Talk-to")) { (player, npc) -> player.jatixDialogue(npc) }
}
