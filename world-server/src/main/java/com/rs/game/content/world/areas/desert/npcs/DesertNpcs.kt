package com.rs.game.content.world.areas.desert.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Bedabin Nomad Fighter (standard dialogue).
fun Player.bedabinNomadFighterDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello Effendi! How can I help you?")
        label("ops1")
        options {
            op("What is this place?") {
                player(CONFUSED, "What is this place?")
                npc(npc, CALM_TALK, "This is the camp of the Bedabin. Talk to our leader, Al Shabim, he'll be happy to chat.")
                goto("start")
            }
            op("Where is the Shantay Pass?") {
                player(CONFUSED, "Where is the Shantay Pass?")
                npc(npc, CALM_TALK, "It is north-east of here effendi, across the trackless desert. It will be a thirsty trip!")
                goto("start")
            }
            op("Okay, thanks") {
                player(CALM_TALK, "Okay, thanks")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ghaslor the Elder (standard dialogue).
fun Player.ghaslorTheElderDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Good day to you young lady.")
        npc(npc, CALM_TALK, "I'm happy that we have our water back, thanks for your help.")
        player(CALM_TALK, "Well it's good to see you happy.")
        npc(npc, CALM_TALK, "Mostly happy, but young people have no respect for their elders, theres too many confusing newfangled magic carpets and snake charmers around these days. I remember when this used to be fields.")
        player(CONFUSED, "It used to be fields?")
        npc(npc, CALM_TALK, "Well no admittedly it used to be sand, just like it is now, but let an old man have his grumble.")
    }
}

// Source: OSRS wiki, Transcript:Meskhenet (standard dialogue).
fun Player.meskhenetDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.SPIRITS_OF_ELID)) {
            player(CONFUSED, "How's life now the curse has been lifted?")
            npc(npc, CALM_TALK, "Much better thanks to you. We're all very impressed.")
        } else {
            player(CALM_TALK, "Good day to you.")
            npc(npc, CALM_TALK, "Hello.")
            player(CALM_TALK, "You don't look too happy.")
            npc(npc, CALM_TALK, "True. We've not fallen on the best of times here.")
            player(CONFUSED, "Any way that I can help?")
            npc(npc, CALM_TALK, "Possibly. I'd go talk to Awusah the Mayor of Nardah. He's in the big house on the east side of the town square.")
        }
    }
}

// Source: OSRS wiki, Transcript:Usi (standard dialogue).
fun Player.usiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.SPIRITS_OF_ELID)) {
            npc(npc, CALM_TALK, "The curse has been removed. Word around the town is that you were the one who helped remove it.")
            player(CALM_TALK, "Yes that is correct. The spirits of the Elid cursed the town for throwing away a statue to Elidinis. I got it back")
            npc(npc, CALM_TALK, "Well we thank you. You're pretty much a local hero now.")
        } else {
            player(CALM_TALK, "Good day to you.")
            npc(npc, CALM_TALK, "It's not that good, it's a bit warm.")
        }
    }
}

// Source: OSRS wiki, Transcript:Weird Old Man (standard dialogue).
fun Player.weirdOldManDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(4)) {
            0 -> {
                npc(npc, CALM_TALK, "She likes to be tickled hehehehe.")
                player(CALM_TALK, "Okay...")
            }
            1 -> {
                npc(npc, CALM_TALK, "No thanks, I don't want any.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Pst, wanna hear a secret?")
                label("ops1")
                options {
                    op("Sure!") {
                        player(CALM_TALK, "Sure!")
                        npc(npc, CALM_TALK, "They've got six legs... SIX!")
                    }
                    op("No thanks.") {
                        player(CALM_TALK, "No thanks.")
                    }
                }
            }
            3 -> {
                npc(npc, CALM_TALK, "AAAAAAAAARRRRRRGGGGGHHHHHHHH!")
                label("ops2")
                options {
                    op("What's wrong?") {
                        player(CONFUSED, "What's wrong?")
                        npc(npc, CALM_TALK, "AAAAAAAAARRRRRRGGGGGHHHHHHHH!")
                        goto("start")
                    }
                    op("I'll leave you to it then...") {
                        player(CALM_TALK, "I'll leave you to it then...")
                    }
                }
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Zahra (standard dialogue).
fun Player.zahraDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello.")
        player(CALM_TALK, "You don't look too happy.")
        npc(npc, CALM_TALK, "True. We've not fallen on the best of times here.")
        player(CONFUSED, "Any way that I can help?")
        npc(npc, CALM_TALK, "Possibly. I'd go talk to Awusah the Mayor of Nardah. He's in the big house on the east side of the town square.")
    }
}

// Source: OSRS wiki, Transcript:Ali the Hag (standard dialogue).
fun Player.aliTheHagDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Good day old hag.")
        npc(npc, CALM_TALK, "Old hag indeed! I have a name you know!")
        player(CONFUSED, "Does it happen to be... Ali?")
        npc(npc, CALM_TALK, "Oh, it's actually Alisha, but they let me move in anyway. Not many hags about these days, and beggars can't be choosers!")
        player(CONFUSED, "So can I call you Al?")
        npc(npc, CALM_TALK, "Only if I can call you Betty!")
        npc(npc, CALM_TALK, "Now what do you want from the old hag of Pollnivneach? Hexes? Curses? Eternal youth? Poisons? You name it, I can brew it.")
        player(CALM_TALK, "Actually I don't want any of that stuff, I'm new in town and I wanted to get to know the locals.")
        npc(npc, CALM_TALK, "I'm busy brewing potions, so if you disturb me again without reason, I will turn you into a frog!")
        player(CALM_TALK, "Sorry! I won't let it happen again.")
    }
}

// Source: OSRS wiki, Transcript:Awusah the Mayor (standard dialogue).
fun Player.awusahTheMayorDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Thank you kind madam. The town is saved and the water is flowing freely.")
        player(CALM_TALK, "You're welcome.")
        npc(npc, CALM_TALK, "What's more when we now pray at the shrine we now feel rejuvenated and healthier than ever!")
        player(CALM_TALK, "That's interesting to know.")
    }
}

// Source: OSRS wiki, Transcript:Bedabin Nomad Guard (standard dialogue).
fun Player.bedabinNomadGuardDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Sorry, but you can't use the tent without permission. Orders of Al Shabim.")
    }
}

// Source: OSRS wiki, Transcript:Female slave (standard dialogue).
fun Player.femaleSlaveDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(9)) {
            0 -> {
            }
            1 -> {
            }
            2 -> {
            }
            3 -> {
            }
            4 -> {
            }
            5 -> {
            }
            6 -> {
            }
            7 -> {
            }
            8 -> {
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Habibah (standard dialogue).
fun Player.habibahDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Good day to you.")
        npc(npc, CALM_TALK, "Hello.")
        player(CALM_TALK, "You don't look too happy.")
        npc(npc, CALM_TALK, "True. We've not fallen on the best of times here.")
        player(CONFUSED, "Any way that I can help?")
        npc(npc, CALM_TALK, "Possibly. I'd go talk to Awusah the Mayor of Nardah. He's in the big house on the east side of the town square.")
    }
}

// Source: OSRS wiki, Transcript:Male slave (standard dialogue).
fun Player.maleSlaveDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(9)) {
            0 -> {
            }
            1 -> {
            }
            2 -> {
            }
            3 -> {
            }
            4 -> {
            }
            5 -> {
            }
            6 -> {
            }
            7 -> {
            }
            8 -> {
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Nkuku (standard dialogue).
fun Player.nkukuDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Good day to you.")
        npc(npc, CALM_TALK, "May Saradomin be with you.")
    }
}

@ServerStartupEvent
fun mapDesertNpcs() {
    onNpcClick(1239, options = arrayOf("Talk-to")) { (player, npc) -> player.bedabinNomadFighterDialogue(npc) }
    onNpcClick(3029, options = arrayOf("Talk-to")) { (player, npc) -> player.ghaslorTheElderDialogue(npc) }
    onNpcClick(3035, options = arrayOf("Talk-to")) { (player, npc) -> player.meskhenetDialogue(npc) }
    onNpcClick(3031, options = arrayOf("Talk-to")) { (player, npc) -> player.usiDialogue(npc) }
    onNpcClick(1152, options = arrayOf("Talk-to")) { (player, npc) -> player.weirdOldManDialogue(npc) }
    onNpcClick(3036, options = arrayOf("Talk-to")) { (player, npc) -> player.zahraDialogue(npc) }
    onNpcClick(1871, options = arrayOf("Talk-to")) { (player, npc) -> player.aliTheHagDialogue(npc) }
    onNpcClick(3040, options = arrayOf("Talk-to")) { (player, npc) -> player.awusahTheMayorDialogue(npc) }
    onNpcClick(834, options = arrayOf("Talk-to")) { (player, npc) -> player.bedabinNomadGuardDialogue(npc) }
    onNpcClick(1766, 1791, 4977, 4978, options = arrayOf("Talk-to")) { (player, npc) -> player.femaleSlaveDialogue(npc) }
    onNpcClick(3034, options = arrayOf("Talk-to")) { (player, npc) -> player.habibahDialogue(npc) }
    onNpcClick(1753, 1768, 4975, 4976, options = arrayOf("Talk-to")) { (player, npc) -> player.maleSlaveDialogue(npc) }
    onNpcClick(3032, options = arrayOf("Talk-to")) { (player, npc) -> player.nkukuDialogue(npc) }
}
