package com.rs.game.content.world.areas.burthorpe.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val HELEMOS = 797

// Source: OSRS wiki, Transcript:Helemos (standard dialogue).
fun Player.helemosDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to the Heroes' Guild!")
        options {
            op("So do you sell anything here?") {
                player(CALM_TALK, "So do you sell anything good here?")
                npc(npc, HAPPY_TALKING, "Why yes! We DO run an exclusive shop for our members!")
                exec { ShopsHandler.openShop(player, "happy_heroes_emporium") }
            }
            op("So what can I do here?") {
                player(CALM_TALK, "So what can I do here?")
                npc(npc, HAPPY_TALKING, "Look around... there are all sorts of things to keep our guild members entertained!")
            }
        }
    }
}

@ServerStartupEvent
fun mapHelemos() {
    onNpcClick(HELEMOS, options = arrayOf("Talk-to")) { (player, npc) -> player.helemosDialogue(npc) }
}
