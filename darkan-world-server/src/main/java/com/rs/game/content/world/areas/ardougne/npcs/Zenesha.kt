package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val ZENESHA = 589

// Source: OSRS wiki, Transcript:Zenesha (standard dialogue).
fun Player.zeneshaDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hello there! I sell plate mail bodies, are you interested?")
        options {
            op("I'm interested.") {
                exec { ShopsHandler.openShop(player, "zeneshas_platebody_shop") }
            }
            op("Sorry, I'm not interested.") {
                player(CALM_TALK, "Sorry, I'm not interested.")
            }
        }
    }
}

@ServerStartupEvent
fun mapZenesha() {
    onNpcClick(ZENESHA, options = arrayOf("Talk-to")) { (player, npc) -> player.zeneshaDialogue(npc) }
}
