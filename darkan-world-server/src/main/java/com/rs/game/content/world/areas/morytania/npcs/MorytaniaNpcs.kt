package com.rs.game.content.world.areas.morytania.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Ulizius (standard dialogue).
fun Player.uliziusDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello there.")
        npc(npc, CALM_TALK, "What... Oh, don't creep up on me like that... I thought you were a Ghast!")
        player(CONFUSED, "Can I go through the gate please?")
        npc(npc, CALM_TALK, "Absolutely not! I've been given strict instructions not to let anyone through. It's just too dangerous. No one gets in without Drezels say so!")
        player(CONFUSED, "Where is Drezel?")
        npc(npc, CALM_TALK, "Oh, he's in the temple, just go back over the bridge, down the ladder and along the hallway, you can't miss him.")
    }
}

@ServerStartupEvent
fun mapMorytaniaNpcs() {
    onNpcClick(1054, options = arrayOf("Talk-to")) { (player, npc) -> player.uliziusDialogue(npc) }
}
