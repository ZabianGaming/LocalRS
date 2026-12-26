package com.rs.game.content.world.areas.fremennik_isles.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Gunnar Holdstrom (standard dialogue).
fun Player.gunnarHoldstromDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Ah, isn't it a lovely day?")
        player(CONFUSED, "It's not bad. What puts you in such a good mood?")
        npc(npc, CALM_TALK, "Oh, I just love my job. The smell of the sea breeze, the smell of the arctic pine sap, the smell of the yaks. I find it all so bracing.")
        player(CALM_TALK, "Bracing? Hmmm. I think I might have chosen a different word.")
    }
}

// Source: OSRS wiki, Transcript:King Gjuki Sorvott IV (standard dialogue).
fun Player.kingGjukiSorvottIvDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I don't dirty my hands with that sort of thing.")
    }
}

@ServerStartupEvent
fun mapFremennikIslesNpcs() {
    onNpcClick(5511, options = arrayOf("Talk-to")) { (player, npc) -> player.gunnarHoldstromDialogue(npc) }
    onNpcClick(5478, options = arrayOf("Talk-to")) { (player, npc) -> player.kingGjukiSorvottIvDialogue(npc) }
}
