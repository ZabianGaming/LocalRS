package com.rs.game.content.world.areas.canifis.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Alexis (standard dialogue).
fun Player.alexisDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Boris (standard dialogue).
fun Player.borisDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Eduard (standard dialogue).
fun Player.eduardDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Galina (standard dialogue).
fun Player.galinaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Georgy (standard dialogue).
fun Player.georgyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Imre (standard dialogue).
fun Player.imreDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Irina (standard dialogue).
fun Player.irinaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Joseph (standard dialogue).
fun Player.josephDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ksenia (standard dialogue).
fun Player.kseniaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Lev (standard dialogue).
fun Player.levDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Liliya (standard dialogue).
fun Player.liliyaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Milla (standard dialogue).
fun Player.millaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Nikita (standard dialogue).
fun Player.nikitaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Nikolai (standard dialogue).
fun Player.nikolaiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Sofiya (standard dialogue).
fun Player.sofiyaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Svetlana (standard dialogue).
fun Player.svetlanaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Vera (standard dialogue).
fun Player.veraDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Yadviga (standard dialogue).
fun Player.yadvigaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Yuri (standard dialogue).
fun Player.yuriDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Zoja (standard dialogue).
fun Player.zojaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(10)) {
            0 -> {
                npc(npc, CALM_TALK, "If I were as ugly as you I would not dare to show my face in public!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Out of my way, punk.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hmm... you smell strange...")
                player(CONFUSED, "Strange how?")
                npc(npc, CALM_TALK, "Like a human!")
                player(CALM_TALK, "Oh! Er... I just ate one is why!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Leave me alone.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Don't talk to me again if you value your life!")
            }
            5 -> {
                npc(npc, CALM_TALK, "Get lost!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I don't have anything to give you so leave me alone, mendicant.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Have you no manners?")
            }
            8 -> {
                npc(npc, CALM_TALK, "I don't have time for this right now.")
            }
            9 -> {
                npc(npc, CALM_TALK, "I have no interest in talking to a pathetic meat bag like yourself.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Malak (standard dialogue).
fun Player.malakDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Be lucky I have let you live, meat. Our deal is done, I wish no further dealing with you.")
    }
}

@ServerStartupEvent
fun mapCanifisNpcs() {
    onNpcClick(6036, options = arrayOf("Talk-to")) { (player, npc) -> player.alexisDialogue(npc) }
    onNpcClick(6026, options = arrayOf("Talk-to")) { (player, npc) -> player.borisDialogue(npc) }
    onNpcClick(6031, options = arrayOf("Talk-to")) { (player, npc) -> player.eduardDialogue(npc) }
    onNpcClick(6038, options = arrayOf("Talk-to")) { (player, npc) -> player.galinaDialogue(npc) }
    onNpcClick(6033, options = arrayOf("Talk-to")) { (player, npc) -> player.georgyDialogue(npc) }
    onNpcClick(6027, options = arrayOf("Talk-to")) { (player, npc) -> player.imreDialogue(npc) }
    onNpcClick(6035, options = arrayOf("Talk-to")) { (player, npc) -> player.irinaDialogue(npc) }
    onNpcClick(6029, options = arrayOf("Talk-to")) { (player, npc) -> player.josephDialogue(npc) }
    onNpcClick(6040, options = arrayOf("Talk-to")) { (player, npc) -> player.kseniaDialogue(npc) }
    onNpcClick(6032, options = arrayOf("Talk-to")) { (player, npc) -> player.levDialogue(npc) }
    onNpcClick(6045, options = arrayOf("Talk-to")) { (player, npc) -> player.liliyaDialogue(npc) }
    onNpcClick(6037, options = arrayOf("Talk-to")) { (player, npc) -> player.millaDialogue(npc) }
    onNpcClick(6042, options = arrayOf("Talk-to")) { (player, npc) -> player.nikitaDialogue(npc) }
    onNpcClick(6030, options = arrayOf("Talk-to")) { (player, npc) -> player.nikolaiDialogue(npc) }
    onNpcClick(6039, options = arrayOf("Talk-to")) { (player, npc) -> player.sofiyaDialogue(npc) }
    onNpcClick(6034, options = arrayOf("Talk-to")) { (player, npc) -> player.svetlanaDialogue(npc) }
    onNpcClick(6043, options = arrayOf("Talk-to")) { (player, npc) -> player.veraDialogue(npc) }
    onNpcClick(6041, options = arrayOf("Talk-to")) { (player, npc) -> player.yadvigaDialogue(npc) }
    onNpcClick(6028, options = arrayOf("Talk-to")) { (player, npc) -> player.yuriDialogue(npc) }
    onNpcClick(6044, options = arrayOf("Talk-to")) { (player, npc) -> player.zojaDialogue(npc) }
    onNpcClick(1920, options = arrayOf("Talk-to")) { (player, npc) -> player.malakDialogue(npc) }
}
