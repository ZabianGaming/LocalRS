package com.rs.game.content.world.areas.rellekka.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Dron (standard dialogue).
fun Player.dronDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.MAKING_HISTORY)) {
            npc(npc, CALM_TALK, "You have your answers, now go away!")
        } else {
            player(CALM_TALK, "Excuse me..")
            npc(npc, CALM_TALK, "Leave me or I'll destroy you!")
        }
    }
}

// Source: OSRS wiki, Transcript:Fridgeir (standard dialogue).
fun Player.fridgeirDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Shhh! I'm waiting for the show!")
    }
}

// Source: OSRS wiki, Transcript:Ospak (standard dialogue).
fun Player.ospakDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Shhh! I'm waiting for the show!")
    }
}

// Source: OSRS wiki, Transcript:Styrmir (standard dialogue).
fun Player.styrmirDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Shhh! I'm waiting for the show!")
    }
}

@ServerStartupEvent
fun mapRellekkaNpcs() {
    onNpcClick(2939, options = arrayOf("Talk-to")) { (player, npc) -> player.dronDialogue(npc) }
    onNpcClick(1277, options = arrayOf("Talk-to")) { (player, npc) -> player.fridgeirDialogue(npc) }
    onNpcClick(1274, options = arrayOf("Talk-to")) { (player, npc) -> player.ospakDialogue(npc) }
    onNpcClick(1275, options = arrayOf("Talk-to")) { (player, npc) -> player.styrmirDialogue(npc) }
}
