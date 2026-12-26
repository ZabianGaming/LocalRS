package com.rs.game.content.world.areas.tirannwn.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Arvel (standard dialogue).
fun Player.arvelDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Good day traveller. You are far from home, what brings you here?")
        player(CALM_TALK, "I am a wandering hero, I come here in search of adventure.")
        npc(npc, CALM_TALK, "Sounds ghastly, I just want to live in peace.")
        player(CALM_TALK, "Unfortunately without people like me, peace doesn't last for long.")
        npc(npc, CALM_TALK, "True, but then again most adventurers cause as much trouble as they put right.")
        player(CALM_TALK, "You've got a point there... Hmm...")
        npc(npc, CALM_TALK, "Well, good day traveller. And always do the right thing.")
    }
}

// Source: OSRS wiki, Transcript:Elf Tracker (standard dialogue).
fun Player.elfTrackerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "How goes it?")
        player(CALM_TALK, "Well thanks.")
    }
}

// Source: OSRS wiki, Transcript:Eoin (standard dialogue).
fun Player.eoinDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Sorry, I cannot stop or Iona will catch me, we are playing tag!")
    }
}

// Source: OSRS wiki, Transcript:Goreu (standard dialogue).
fun Player.goreuDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Good day, can I help you?")
        player(CALM_TALK, "No thanks I'm just watching the world go by.")
        npc(npc, CALM_TALK, "Well I can think of no better place to do it, it is beautiful here is it not?")
        player(CALM_TALK, "Indeed it is.")
    }
}

// Source: OSRS wiki, Transcript:Iona (standard dialogue).
fun Player.ionaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "I can never catch Eoin, he is just too fast, I am always 'It'.")
    }
}

// Source: OSRS wiki, Transcript:Mawrth (standard dialogue).
fun Player.mawrthDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Those children are nothing but trouble - if I did not watch them all the time, Seren knows what trouble they would get in to!")
        player(CALM_TALK, "They look old enough to look after themselves.")
        npc(npc, CALM_TALK, "They are only 34 and 38, far too young to be left unsupervised.")
        player(CONFUSED, "Only!?! How old does that make you?")
        npc(npc, CALM_TALK, "Has no one told you it is rude to ask a lady her age?")
        player(CALM_TALK, "Sorry, I wasn't thinking. Anyway... I'd better stop distracting you.")
        npc(npc, CALM_TALK, "Okay, See you some other time.")
    }
}

// Source: OSRS wiki, Transcript:Ysgawyn (standard dialogue).
fun Player.ysgawynDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hey.")
        npc(npc, CALM_TALK, "Can I help you?")
        player(CALM_TALK, "Not really I just wanted to chat.")
        npc(npc, CALM_TALK, "Sorry, I do not have time for idle gossip. Good day.")
    }
}

@ServerStartupEvent
fun mapTirannwnNpcs() {
    onNpcClick(2365, options = arrayOf("Talk-to")) { (player, npc) -> player.arvelDialogue(npc) }
    onNpcClick(1199, options = arrayOf("Talk-to")) { (player, npc) -> player.elfTrackerDialogue(npc) }
    onNpcClick(2368, options = arrayOf("Talk-to")) { (player, npc) -> player.eoinDialogue(npc) }
    onNpcClick(2363, options = arrayOf("Talk-to")) { (player, npc) -> player.goreuDialogue(npc) }
    onNpcClick(2369, options = arrayOf("Talk-to")) { (player, npc) -> player.ionaDialogue(npc) }
    onNpcClick(2366, options = arrayOf("Talk-to")) { (player, npc) -> player.mawrthDialogue(npc) }
    onNpcClick(2364, options = arrayOf("Talk-to")) { (player, npc) -> player.ysgawynDialogue(npc) }
}
