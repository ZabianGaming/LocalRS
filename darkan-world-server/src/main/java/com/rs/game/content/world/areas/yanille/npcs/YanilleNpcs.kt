package com.rs.game.content.world.areas.yanille.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Tower guard (standard dialogue).
fun Player.towerGuardDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello. What are you doing here?")
        npc(npc, CALM_TALK, "We are the tower guards - our business is our own!")
    }
}

@ServerStartupEvent
fun mapYanilleNpcs() {
    onNpcClick(877, options = arrayOf("Talk-to")) { (player, npc) -> player.towerGuardDialogue(npc) }
}
