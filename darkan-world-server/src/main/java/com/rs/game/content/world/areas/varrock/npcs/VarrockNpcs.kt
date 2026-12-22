package com.rs.game.content.world.areas.varrock.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Ambassador Ferrnook (standard dialogue).
fun Player.ambassadorFerrnookDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello Ambassador. Are you here visiting King Roald?")
        npc(npc, CALM_TALK, "Well, in theory, but he always seems to be busy.")
        player(CALM_TALK, "You don't seem that upset by that, though...")
        npc(npc, CALM_TALK, "Oh no, I like travelling, and if you become a diplomat patience is a vital skill.")
        player(CALM_TALK, "I'll try to remember that.")
    }
}

@ServerStartupEvent
fun mapVarrockNpcs() {
    onNpcClick(4582, options = arrayOf("Talk-to")) { (player, npc) -> player.ambassadorFerrnookDialogue(npc) }
}
