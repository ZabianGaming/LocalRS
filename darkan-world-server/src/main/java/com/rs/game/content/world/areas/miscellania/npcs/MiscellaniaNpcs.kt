package com.rs.game.content.world.areas.miscellania.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.content.world.areas.fremennik_isles.getFremennikName
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Alrik (standard dialogue).
fun Player.alrikDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Broddi (standard dialogue).
fun Player.broddiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Carpenter Kjallak (standard dialogue).
fun Player.carpenterKjallakDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hey! This is the Queen's forest. You'll need her approval to make use of it.")
    }
}

// Source: OSRS wiki, Transcript:Derrik (standard dialogue).
fun Player.derrikDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            npc(npc, CALM_TALK, "Good day, Your Highness. Can I help you with anything?")
            label("ops1")
            options {
                op("Can I use your anvil?") {
                    player(CONFUSED, "Can I use your anvil?")
                    npc(npc, CALM_TALK, "Of course, Your Royal Highness.")
                }
                op("Nothing, thanks.") {
                    player(CALM_TALK, "Nothing, thanks.")
                }
            }
        } else {
            npc(npc, CALM_TALK, "Good day, ${if (player.appearance.isMale) "Sir" else "Madam"}. Can I help you with anything?")
            label("ops2")
            options {
                op("Can I use your anvil?") {
                    player(CONFUSED, "Can I use your anvil?")
                    npc(npc, CALM_TALK, "You may.")
                }
                op("Nothing, thanks.") {
                    player(CALM_TALK, "Nothing, thanks.")
                }
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Einar (standard dialogue).
fun Player.einarDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Ferd (standard dialogue).
fun Player.ferdDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Good day, sir.")
        label("ops1")
        options {
            op("What are you doing down here?") {
                player(CONFUSED, "What are you doing down here?")
                npc(npc, CALM_TALK, "Shoring up the walls.")
                player(CONFUSED, "What does that do?")
                npc(npc, CALM_TALK, "Stops them falling down.")
                player(CALM_TALK, "Oh, I see.")
                npc(npc, CALM_TALK, "Aye.")
                npc(npc, CALM_TALK, "If you want to chatter, you'd better talk to Thorodin over there. I'm working.")
                player(CALM_TALK, "Okay then.")
            }
            op("Good day.") {
                player(CALM_TALK, "Good day.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Fisherman Frodi (standard dialogue).
fun Player.fishermanFrodiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        player(CONFUSED, "Good day. What are you doing?")
        npc(npc, CALM_TALK, "You know very well what I'm doing, Your Royal Highness.")
        player(CALM_TALK, "Just teasing!")
    }
}

// Source: OSRS wiki, Transcript:Haming (standard dialogue).
fun Player.hamingDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.ROYAL_TROUBLE)) {
            player(CALM_TALK, "Excuse me...")
            npc(npc, CALM_TALK, "Can I help you?")
            npc(npc, CALM_TALK, "Thank you for finding my plates for me. Did you find everyone's belongings?")
            player(CALM_TALK, "I did! Thank you for the reward.")
            npc(npc, CALM_TALK, "You're more than welcome to it, for getting our belongings back.")
        } else {
            player(CALM_TALK, "Excuse me...")
            npc(npc, CALM_TALK, "Can I help you?")
            when (Utils.random(5)) {
                0 -> {
                    player(CONFUSED, "Can you tell me anything about the castle?")
                    npc(npc, CALM_TALK, "There aren't many guards in it.")
                    npc(npc, CALM_TALK, "We don't have an army, you see.")
                }
                1 -> {
                    player(CONFUSED, "How's the weather doing?")
                    npc(npc, CALM_TALK, "Could be better.")
                }
                2 -> {
                    player(CONFUSED, "How's life in Etceteria?")
                    npc(npc, CALM_TALK, "*sigh* Times are tough.")
                    npc(npc, CALM_TALK, "Though they're getting better.")
                }
                3 -> {
                    player(CONFUSED, "What's it like being an Etceterian?")
                    npc(npc, CALM_TALK, "Fairly pleasant, though it gets cold in the winter.")
                }
                4 -> {
                    player(CALM_TALK, "Nice town you have here.")
                    npc(npc, CALM_TALK, "Thank you.")
                }
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ingrid (standard dialogue).
fun Player.ingridDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Good day, your Royal Highness.")
    }
}

// Source: OSRS wiki, Transcript:Lumberjack Leif (standard dialogue).
fun Player.lumberjackLeifDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello.")
        player(CONFUSED, "Good day. What are you doing?")
        npc(npc, CALM_TALK, "I'm cutting down maple trees for their wood. It's a living.")
        player(CALM_TALK, "Good luck with that.")
        npc(npc, CALM_TALK, "Thanks.")
    }
}

// Source: OSRS wiki, Transcript:Miner Magnus (standard dialogue).
fun Player.minerMagnusDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello.")
        player(CONFUSED, "Good day. What are you doing?")
        npc(npc, CALM_TALK, "I'm mining coal. It's pretty tough going.")
        player(CALM_TALK, "Good luck with that.")
        npc(npc, CALM_TALK, "Thanks.")
    }
}

// Source: OSRS wiki, Transcript:Moldof (standard dialogue).
fun Player.moldofDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Excuse me...")
        npc(npc, CALM_TALK, "Can I help you?")
        when (Utils.random(5)) {
            0 -> {
                player(CONFUSED, "Can you tell me anything about the castle?")
                npc(npc, CALM_TALK, "There aren't many guards in it.")
                npc(npc, CALM_TALK, "We don't have an army, you see.")
            }
            1 -> {
                player(CONFUSED, "How's the weather doing?")
                npc(npc, CALM_TALK, "Could be better.")
            }
            2 -> {
                player(CONFUSED, "How's life in Etceteria?")
                npc(npc, CALM_TALK, "*sigh* Times are tough.")
                npc(npc, CALM_TALK, "Though they're getting better.")
            }
            3 -> {
                player(CONFUSED, "What's it like being an Etceterian?")
                npc(npc, CALM_TALK, "Fairly pleasant, though it gets cold in the winter.")
            }
            4 -> {
                player(CALM_TALK, "Nice town you have here.")
                npc(npc, CALM_TALK, "Thank you.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ragnvald (standard dialogue).
fun Player.ragnvaldDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Rannveig (standard dialogue).
fun Player.rannveigDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Runolf (standard dialogue).
fun Player.runolfDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Good day, your Royal Highness.")
    }
}

// Source: OSRS wiki, Transcript:Thora (standard dialogue).
fun Player.thoraDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Good day, your Royal Highness.")
    }
}

// Source: OSRS wiki, Transcript:Thorhild (standard dialogue).
fun Player.thorhildDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Tjorvi (standard dialogue).
fun Player.tjorviDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Good day, your Royal Highness.")
    }
}

// Source: OSRS wiki, Transcript:Valgerd (standard dialogue).
fun Player.valgerdDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.THRONE_OF_MISCELLANIA)) {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day, Your Royal Highness.")
        } else {
            player(CALM_TALK, "Hello.")
            npc(npc, CALM_TALK, "Good day.")
        }
    }
}

// Source: OSRS wiki, Transcript:Farmer Fromund (standard dialogue).
fun Player.farmerFromundDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Good day. What are you doing?")
        npc(npc, CALM_TALK, "I'm tending to these farming patches. They need a little more work before I can plant anything.")
        label("ops1")
        options {
            op("Good luck with that.") {
                player(CALM_TALK, "Good luck with that.")
                npc(npc, CALM_TALK, "Thank you, ${getFremennikName(player)}.")
            }
            op("What's wrong with the patches?") {
                player(CONFUSED, "What's wrong with the patches?")
                npc(npc, CALM_TALK, "The centre patch is full of weeds, and as soon as I clear them they grow back. The south patch is always far too dry. And the soil in the north patch is terrible; it needs a good dose of compost.")
            }
        }
    }
}

@ServerStartupEvent
fun mapMiscellaniaNpcs() {
    onNpcClick(1381, options = arrayOf("Talk-to")) { (player, npc) -> player.alrikDialogue(npc) }
    onNpcClick(1390, options = arrayOf("Talk-to")) { (player, npc) -> player.broddiDialogue(npc) }
    onNpcClick(3916, options = arrayOf("Talk-to")) { (player, npc) -> player.carpenterKjallakDialogue(npc) }
    onNpcClick(1376, options = arrayOf("Talk-to")) { (player, npc) -> player.derrikDialogue(npc) }
    onNpcClick(1380, options = arrayOf("Talk-to")) { (player, npc) -> player.einarDialogue(npc) }
    onNpcClick(3937, options = arrayOf("Talk-to")) { (player, npc) -> player.ferdDialogue(npc) }
    onNpcClick(1397, options = arrayOf("Talk-to")) { (player, npc) -> player.fishermanFrodiDialogue(npc) }
    onNpcClick(1362, options = arrayOf("Talk-to")) { (player, npc) -> player.hamingDialogue(npc) }
    onNpcClick(3926, options = arrayOf("Talk-to")) { (player, npc) -> player.ingridDialogue(npc) }
    onNpcClick(1395, options = arrayOf("Talk-to")) { (player, npc) -> player.lumberjackLeifDialogue(npc) }
    onNpcClick(1396, options = arrayOf("Talk-to")) { (player, npc) -> player.minerMagnusDialogue(npc) }
    onNpcClick(1363, options = arrayOf("Talk-to")) { (player, npc) -> player.moldofDialogue(npc) }
    onNpcClick(1392, options = arrayOf("Talk-to")) { (player, npc) -> player.ragnvaldDialogue(npc) }
    onNpcClick(1386, options = arrayOf("Talk-to")) { (player, npc) -> player.rannveigDialogue(npc) }
    onNpcClick(3924, options = arrayOf("Talk-to")) { (player, npc) -> player.runolfDialogue(npc) }
    onNpcClick(1387, 3927, options = arrayOf("Talk-to")) { (player, npc) -> player.thoraDialogue(npc) }
    onNpcClick(1382, options = arrayOf("Talk-to")) { (player, npc) -> player.thorhildDialogue(npc) }
    onNpcClick(3925, options = arrayOf("Talk-to")) { (player, npc) -> player.tjorviDialogue(npc) }
    onNpcClick(1388, options = arrayOf("Talk-to")) { (player, npc) -> player.valgerdDialogue(npc) }
    onNpcClick(3917, options = arrayOf("Talk-to")) { (player, npc) -> player.farmerFromundDialogue(npc) }
}
