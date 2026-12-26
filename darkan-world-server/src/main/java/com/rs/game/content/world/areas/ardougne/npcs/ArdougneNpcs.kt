package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Ambassador Gimblewap (standard dialogue).
fun Player.ambassadorGimblewapDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I can't believe that I've been made to wait so long.")
        player(CONFUSED, "What are you waiting for?")
        npc(npc, CALM_TALK, "I have been waiting for an audience with the King for days!")
        player(CALM_TALK, "Well, he's clearly a busy man.")
        npc(npc, CALM_TALK, "Bah! I think he's just trying to insult the gnome nation, by making me wait. The cheek of these humans. Just because they're vertically challenged they think they can ignore us.")
        player(CALM_TALK, "I'm not ignoring you.")
        npc(npc, CALM_TALK, "Hmm. I should be thankful for small mercies, I suppose.")
    }
}

@ServerStartupEvent
fun mapArdougneNpcs() {
    onNpcClick(4580, options = arrayOf("Talk-to")) { (player, npc) -> player.ambassadorGimblewapDialogue(npc) }
}
