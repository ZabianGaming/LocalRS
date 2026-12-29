package com.rs.game.content.world.areas.karamja.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val JIMINUA = 560

// Source: OSRS wiki, Transcript:Jiminua (standard dialogue).
fun Player.jiminuaDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to the Jungle Store. Can I help you at all?")
        options {
            op("Yes please. What are you selling") {
                player(CALM_TALK, "Yes please. What are you selling?")
                exec { ShopsHandler.openShop(player, "jiminuas_jungle_store") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapJiminua() {
    onNpcClick(JIMINUA, options = arrayOf("Talk-to")) { (player, npc) -> player.jiminuaDialogue(npc) }
}
