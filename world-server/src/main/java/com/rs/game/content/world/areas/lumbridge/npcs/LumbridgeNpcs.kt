package com.rs.game.content.world.areas.lumbridge.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Seth Groats (standard dialogue).
fun Player.sethGroatsDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "M'arnin'....going to milk me cowsies!")
    }
}

@ServerStartupEvent
fun mapLumbridgeNpcs() {
    onNpcClick(452, options = arrayOf("Talk-to")) { (player, npc) -> player.sethGroatsDialogue(npc) }
}
