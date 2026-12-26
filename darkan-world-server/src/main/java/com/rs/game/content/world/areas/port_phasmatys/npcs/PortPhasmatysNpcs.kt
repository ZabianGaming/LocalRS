package com.rs.game.content.world.areas.port_phasmatys.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Ghost sailor (standard dialogue).
fun Player.ghostSailorDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hi there. Why do you still bother having ships here? I mean - you're dead, what use are they to you?")
        npc(npc, CALM_TALK, "We keep ships because we still need trade in Phasmatys. Every trader that comes to Phasmatys is made to worship the Ectofuntus, so that the Ectopower doesn't run out.")
        player(CONFUSED, "So, without traders to worship in the Temple you're history, right?")
        npc(npc, CALM_TALK, "Aye, matey.")
    }
}

@ServerStartupEvent
fun mapPortPhasmatysNpcs() {
    onNpcClick(1703, options = arrayOf("Talk-To")) { (player, npc) -> player.ghostSailorDialogue(npc) }
}
