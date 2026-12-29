package com.rs.game.content.world.areas.wilderness.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val LUNDAIL = 903

// Source: OSRS wiki, Transcript:Lundail (standard dialogue; the Achievement Diary rune claim is OSRS-only).
fun Player.lundailDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Hello there. How can I help you, brave adventurer?")
        options {
            op("What are you selling?") {
                player(CALM_TALK, "What are you selling?")
                npc(npc, HAPPY_TALKING, "I sell rune stones. I've got some good stuff, some really powerful little rocks. Take a look.")
                exec { ShopsHandler.openShop(player, "lundails_arena_rune_shop") }
            }
            op("What's that big old building above us?") {
                player(CONFUSED, "What's that big old building above us?")
                npc(npc, CALM_TALK, "That, my friend, is the mage battle arena. Top mages come from all over Gielinor to compete in the arena.")
                player(AMAZED, "Wow.")
                npc(npc, CALM_TALK, "Few return, most get fried, hence the smell.")
                player(SKEPTICAL, "Hmmm.. I did notice.")
            }
        }
    }
}

@ServerStartupEvent
fun mapLundail() {
    onNpcClick(LUNDAIL, options = arrayOf("Talk-to")) { (player, npc) -> player.lundailDialogue(npc) }
}
