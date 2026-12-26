package com.rs.game.content.world.areas.karamja.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:G.L.O. Caranock (standard dialogue).
fun Player.gLOCaranockDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        simple("Caranock seems too busy to talk.")
    }
}

@ServerStartupEvent
fun mapKaramjaNpcs() {
    onNpcClick(1427, options = arrayOf("Talk-to")) { (player, npc) -> player.gLOCaranockDialogue(npc) }
}
