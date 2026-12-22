package com.rs.game.content.world.areas.varrock.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val LOWE = 550

// Source: OSRS wiki, Transcript:Lowe (standard dialogue; Adventure Path voucher branch is OSRS-only).
fun Player.loweDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to Lowe's Archery Emporium. Do you want to see my wares?")
        options {
            op("Yes, please.") {
                exec { ShopsHandler.openShop(player, "lowes_archery_emporium") }
            }
            op("No, I prefer to bash things close up.") {
                player(CALM_TALK, "No, I prefer to bash things close up.")
                npc(npc, SKEPTICAL, "Humph, philistine.")
            }
        }
    }
}

@ServerStartupEvent
fun mapLowe() {
    onNpcClick(LOWE, options = arrayOf("Talk-to")) { (player, npc) -> player.loweDialogue(npc) }
}
