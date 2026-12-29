package com.rs.game.content.world.areas.feldip_hills.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Enclave guard (standard dialogue).
fun Player.enclaveGuardDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What do you want?")
        label("ops1")
        options {
            op("I want to go in there.") {
                player(CALM_TALK, "I want to go in there.")
                npc(npc, CALM_TALK, "Oh you do, do you? How about 'no'?")
            }
            op("I want to rid the world of ogres!") {
                player(CALM_TALK, "I want to rid the world of ogres.")
                npc(npc, CALM_TALK, "You dare mock me, creature!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Grug (standard dialogue).
fun Player.grugDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Ukk...I's dun fer...me's don't feel legsies anymore!")
    }
}

// Source: OSRS wiki, Transcript:Gruh (standard dialogue).
fun Player.gruhDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "Yous creature doesn't stick mee's chompy, else mee's squeeze creature till yous a deadun!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Yous creatures too weedy for da ogre stabby chucker, yous best stick wiv da cluks-cluks.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Chompy is bestest yumms...")
            }
            3 -> {
                npc(npc, CALM_TALK, "Me'se can't wait for da chompy yumms...I's dribbling all down me's for da tasty chompy.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Da fatsy toadies geddin' all messy...")
            }
            5 -> {
                npc(npc, CALM_TALK, "Me's gonna ged da pridy chompy hatsies...an looks like a good-un wiv da laydies.")
            }
            6 -> {
                npc(npc, CALM_TALK, "Mee's scared of Jiggig and da zogries, deyz is not da right dead-uns.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Mee's got no stabbers no more...gonna go home wiv no chompy...")
            }
            8 -> {
                npc(npc, CALM_TALK, "I's stickin' da chompy...")
            }
            9 -> {
                npc(npc, CALM_TALK, "De'se stabbers are worser dan a dead dog....")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Pilg (standard dialogue).
fun Player.pilgDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Dey got me in da belly, mees gutsies feel like had a dead dead dog dinner.")
    }
}

// Source: OSRS wiki, Transcript:Longramble (standard dialogue).
fun Player.longrambleDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello there.")
        player(CONFUSED, "Hello, Longramble. How goes the hunt for the edge of the world?")
        npc(npc, CALM_TALK, "Truth be told, I've found myself getting a bit side- tracked. The potential discovery of Arposandra is quite an exciting one!")
        player(CALM_TALK, "And also quite dangerous.")
        npc(npc, CALM_TALK, "Yes, that's why I've not dared go inside again. It's much safer out here. Slightly less smelly as well.")
        player(CALM_TALK, "Slightly being the key word there.")
    }
}

// Source: OSRS wiki, Transcript:Gargh (standard dialogue).
fun Player.garghDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(2065, CALM_TALK, "Yous creature doesn't stick mee's chompy, else mee's squeeze creature till yous a deadun!")
            }
            1 -> {
                npc(2065, CALM_TALK, "Yous creatures too weedy for da ogre stabby chucker, yous best stick wiv da cluks-cluks.")
            }
            2 -> {
                npc(2065, CALM_TALK, "Chompy is bestest yumms...")
            }
            3 -> {
                npc(2065, CALM_TALK, "Me'se can't wait for da chompy yumms...I's dribbling all down me's for da tasty chompy.")
            }
            4 -> {
                npc(2065, CALM_TALK, "Da fatsy toadies geddin' all messy...")
            }
            5 -> {
                npc(2065, CALM_TALK, "Me's gonna ged da pridy chompy hatsies...an looks like a good-un wiv da laydies.")
            }
            6 -> {
                npc(2065, CALM_TALK, "Mee's scared of Jiggig and da zogries, deyz is not da right dead-uns.")
            }
            7 -> {
                npc(2065, CALM_TALK, "Mee's got no stabbers no more...gonna go home wiv no chompy...")
            }
            8 -> {
                npc(2065, CALM_TALK, "I's stickin' da chompy...")
            }
            9 -> {
                npc(2065, CALM_TALK, "De'se stabbers are worser dan a dead dog....")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Scarg (standard dialogue).
fun Player.scargDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(2065, CALM_TALK, "Yous creature doesn't stick mee's chompy, else mee's squeeze creature till yous a deadun!")
            }
            1 -> {
                npc(2065, CALM_TALK, "Yous creatures too weedy for da ogre stabby chucker, yous best stick wiv da cluks-cluks.")
            }
            2 -> {
                npc(2065, CALM_TALK, "Chompy is bestest yumms...")
            }
            3 -> {
                npc(2065, CALM_TALK, "Me'se can't wait for da chompy yumms...I's dribbling all down me's for da tasty chompy.")
            }
            4 -> {
                npc(2065, CALM_TALK, "Da fatsy toadies geddin' all messy...")
            }
            5 -> {
                npc(2065, CALM_TALK, "Me's gonna ged da pridy chompy hatsies...an looks like a good-un wiv da laydies.")
            }
            6 -> {
                npc(2065, CALM_TALK, "Mee's scared of Jiggig and da zogries, deyz is not da right dead-uns.")
            }
            7 -> {
                npc(2065, CALM_TALK, "Mee's got no stabbers no more...gonna go home wiv no chompy...")
            }
            8 -> {
                npc(2065, CALM_TALK, "I's stickin' da chompy...")
            }
            9 -> {
                npc(2065, CALM_TALK, "De'se stabbers are worser dan a dead dog....")
            }
        }
    }
}

@ServerStartupEvent
fun mapFeldipHillsNpcs() {
    onNpcClick(870, options = arrayOf("Talk-to")) { (player, npc) -> player.enclaveGuardDialogue(npc) }
    onNpcClick(2041, options = arrayOf("Talk-to")) { (player, npc) -> player.grugDialogue(npc) }
    onNpcClick(2065, options = arrayOf("Talk-to")) { (player, npc) -> player.gruhDialogue(npc) }
    onNpcClick(2040, options = arrayOf("Talk-to")) { (player, npc) -> player.pilgDialogue(npc) }
    onNpcClick(6318, options = arrayOf("Talk-to")) { (player, npc) -> player.longrambleDialogue(npc) }
    onNpcClick(2063, options = arrayOf("Talk-to")) { (player, npc) -> player.garghDialogue(npc) }
    onNpcClick(2064, options = arrayOf("Talk-to")) { (player, npc) -> player.scargDialogue(npc) }
}
