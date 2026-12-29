package com.rs.game.content.world.areas.keldagrim.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val ORDAN = 2564

// Source: OSRS wiki, Transcript:Ordan (standard dialogue, Blast Furnace).
fun Player.ordanDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Are you here to smith? Do you want to buy some ore?")
        options {
            op("Yes please.") {
                exec { ShopsHandler.openShop(player, "ore_seller") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
                npc(npc, ANGRY, "Well don't waste my time then!")
            }
        }
    }
}

@ServerStartupEvent
fun mapOrdan() {
    onNpcClick(ORDAN, options = arrayOf("Talk-to")) { (player, npc) -> player.ordanDialogue(npc) }
}
