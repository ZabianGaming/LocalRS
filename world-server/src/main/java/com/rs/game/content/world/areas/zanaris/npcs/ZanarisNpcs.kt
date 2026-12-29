package com.rs.game.content.world.areas.zanaris.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Blaec (standard dialogue).
fun Player.blaecDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(3)) {
            0 -> {
                npc(npc, CALM_TALK, "Greetin's ${player.displayName}, fine day today!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Please leave me alone, I'm busy trapping the pygmy shrews.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Wunnerful weather we're having today!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Co-ordinator (standard dialogue).
fun Player.coOrdinatorDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                player(CONFUSED, "Hello, what are you doing?")
                npc(npc, CALM_TALK, "Sorry, I don't have time for idle chit-chat, I need to send a fairy to get little Freddies tooth!")
            }
            1 -> {
                player(CONFUSED, "Hello, what are you doing?")
                npc(npc, CALM_TALK, "Sorry, I don't have time to talk, I need to send a Tooth Fairy to visit Sarah-Jane!")
            }
            2 -> {
                player(CONFUSED, "Hello, what are you doing?")
                npc(npc, CALM_TALK, "Sorry, I don't have time for idle chit-chat, I need to find a Winter Fairy to send to Trollheim!")
            }
            3 -> {
                player(CONFUSED, "Hello, what are you doing?")
                npc(npc, CALM_TALK, "Sorry, I don't have time to stop, I need to send a Weather Fairy off to Etceteria!")
            }
            4 -> {
                player(CONFUSED, "Hello, what are you doing?")
                npc(npc, CALM_TALK, "Sorry, I don't have time for idle chit-chat, I need to send an Autumn Fairy off to Burthorpe!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Fairy Fixit (standard dialogue).
fun Player.fairyFixitDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What is it, human? Busy busy busy!")
        label("ops1")
        options {
            op("Why are you carrying that toolbox?") {
                player(CONFUSED, "Why are you carrying that toolbox?")
                npc(npc, CALM_TALK, "It's the fizgog! It's picking up cable again!")
                player(CONFUSED, "Uh, right. So is it safe to use the fairy rings then?")
                npc(npc, CALM_TALK, "Sure, as long as you have been given permission to use them. You should just be aware that using the fairy rings sometimes has strange results, the locations that you have been to may affect the locations you are")
                npc(npc, CALM_TALK, "trying to reach. I could fix it by replacing the fizgog and the whosprangit, I've put in a request for some new parts but they're pretty hard to get hold of, it seems.")
            }
            op("I'm okay, thanks.") {
                player(CALM_TALK, "I'm okay, thanks.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Fairy chef (standard dialogue).
fun Player.fairyChefDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "'Ello, sugar. I'm afraid I can't gossip right now, I've got a cake in the oven.")
    }
}

@ServerStartupEvent
fun mapZanarisNpcs() {
    onNpcClick(3115, options = arrayOf("Talk-to")) { (player, npc) -> player.blaecDialogue(npc) }
    onNpcClick(3302, options = arrayOf("Talk-to")) { (player, npc) -> player.coOrdinatorDialogue(npc) }
    onNpcClick(4455, options = arrayOf("Talk-to")) { (player, npc) -> player.fairyFixitDialogue(npc) }
    onNpcClick(3322, options = arrayOf("Talk-to")) { (player, npc) -> player.fairyChefDialogue(npc) }
}
