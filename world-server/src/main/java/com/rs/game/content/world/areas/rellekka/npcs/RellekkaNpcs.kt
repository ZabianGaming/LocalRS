package com.rs.game.content.world.areas.rellekka.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.content.world.areas.fremennik_isles.getFremennikName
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

// Source: OSRS wiki, Transcript:Olaf Hradson (standard dialogue).
fun Player.olafHradsonDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "${getFremennikName(player)}! Thank you for everything you've done to help me and my family.")
        npc(npc, CALM_TALK, "I know I've not been the most... useful through all of this.")
        player(CALM_TALK, "That's one way to put it.")
        npc(npc, CALM_TALK, "Of course... Now everyone is asking me all about my travels... Could you share any stories of my heroics with them?")
        player(CALM_TALK, "...")
        npc(npc, CALM_TALK, "No, you're right. Honesty is the best policy.")
    }
}

@ServerStartupEvent
fun mapRellekkaNpcs() {
    onNpcClick(2939, options = arrayOf("Talk-to")) { (player, npc) -> player.dronDialogue(npc) }
    onNpcClick(1277, options = arrayOf("Talk-to")) { (player, npc) -> player.fridgeirDialogue(npc) }
    onNpcClick(1274, options = arrayOf("Talk-to")) { (player, npc) -> player.ospakDialogue(npc) }
    onNpcClick(1275, options = arrayOf("Talk-to")) { (player, npc) -> player.styrmirDialogue(npc) }
    onNpcClick(2621, options = arrayOf("Talk-to")) { (player, npc) -> player.olafHradsonDialogue(npc) }
}
