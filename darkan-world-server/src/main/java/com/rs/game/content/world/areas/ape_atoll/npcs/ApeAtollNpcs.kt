package com.rs.game.content.world.areas.ape_atoll.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Elder Guard (standard dialogue).
fun Player.elderGuardDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Move!")
    }
}

// Source: OSRS wiki, Transcript:Hafuba (standard dialogue).
fun Player.hafubaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I don't know what you think you are doing here human, but I do know that you will not live long enough to leave this place.")
    }
}

// Source: OSRS wiki, Transcript:Lumo (standard dialogue).
fun Player.lumoDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "What's going on here?")
        npc(npc, CALM_TALK, "We've secured the crash site, you've proven that you can handle yourself against these demonic gorillas, so feel free to head down to the cavern whenever you like.")
    }
}

// Source: OSRS wiki, Transcript:Muruwoi (standard dialogue).
fun Player.muruwoiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Good day, Muruwoi.")
        npc(npc, CALM_TALK, "Well done on retrieving the captive, visitor. Awowogei was impressed.")
    }
}

// Source: OSRS wiki, Transcript:Padulah (standard dialogue).
fun Player.padulahDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What do you want?")
        player(CALM_TALK, "Oh, nothing in particular really.")
        npc(npc, CALM_TALK, "Well stop distracting me then. I'm meant to be guarding this sacred statue from the temple of Marimbo.")
        label("ops1")
        options {
            op("Where is the temple of Marimbo?") {
                player(CONFUSED, "Where is the temple of Marimbo?")
                npc(npc, CALM_TALK, "You're not from around here are you?")
                player(CALM_TALK, "Actually, I'm not. I'm a visitor from foreign lands.")
                npc(npc, CALM_TALK, "Very well. The temple is to the east of the village.")
            }
            op("What is the statue of?") {
                player(CONFUSED, "What is the statue of?")
                npc(npc, CALM_TALK, "It's of Marimbo, you cretin!")
                player(CALM_TALK, "Ah yes. How stupid of me not to see the likeness.")
            }
            op("I'll be back later.") {
                player(CALM_TALK, "I'll be back later.")
                npc(npc, CALM_TALK, "I wouldn't count on it.")
                player(CONFUSED, "What!?")
                npc(npc, CALM_TALK, "Oh, nothing.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Trefaji (standard dialogue).
fun Player.trefajiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Grr ... Get out of my way...")
    }
}

// Source: OSRS wiki, Transcript:Uwogo (standard dialogue).
fun Player.uwogoDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Good day, Uwogo.")
        npc(npc, CALM_TALK, "Get away from me, you foul commoner!")
    }
}

// Source: OSRS wiki, Transcript:Karam (standard dialogue).
fun Player.karamDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "What are you doing now?")
        npc(npc, CALM_TALK, "My squad and I are to remain on this island in secret. The monkeys think we are trying to break our friends out of the jail, but we are just biding our time.")
    }
}

// Source: OSRS wiki, Transcript:Sleeping Monkey (standard dialogue).
fun Player.sleepingMonkeyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        simple("The monkey looks a little too sleepy to talk to.")
    }
}

// Source: OSRS wiki, Transcript:The Monkey's Uncle (standard dialogue).
fun Player.theMonkeySUncleDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What are you doing in my house?")
        player(CALM_TALK, "I'm just passing through!")
        npc(npc, CALM_TALK, "Well I don't give a monkey's uncle!")
    }
}

@ServerStartupEvent
fun mapApeAtollNpcs() {
    onNpcClick(1461, 1462, options = arrayOf("Talk-to")) { (player, npc) -> player.elderGuardDialogue(npc) }
    onNpcClick(1438, options = arrayOf("Talk-to")) { (player, npc) -> player.hafubaDialogue(npc) }
    onNpcClick(1413, options = arrayOf("Talk-to")) { (player, npc) -> player.lumoDialogue(npc) }
    onNpcClick(1450, options = arrayOf("Talk-to")) { (player, npc) -> player.muruwoiDialogue(npc) }
    onNpcClick(1447, options = arrayOf("Talk-to")) { (player, npc) -> player.padulahDialogue(npc) }
    onNpcClick(1431, options = arrayOf("Talk-to")) { (player, npc) -> player.trefajiDialogue(npc) }
    onNpcClick(1449, options = arrayOf("Talk-to")) { (player, npc) -> player.uwogoDialogue(npc) }
    onNpcClick(1420, 1422, options = arrayOf("Talk-to")) { (player, npc) -> player.karamDialogue(npc) }
    onNpcClick(1451, options = arrayOf("Talk-to")) { (player, npc) -> player.sleepingMonkeyDialogue(npc) }
    onNpcClick(1453, options = arrayOf("Talk-to")) { (player, npc) -> player.theMonkeySUncleDialogue(npc) }
}
