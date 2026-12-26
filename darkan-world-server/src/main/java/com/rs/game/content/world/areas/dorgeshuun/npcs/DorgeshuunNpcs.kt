package com.rs.game.content.world.areas.dorgeshuun.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: RS3 wiki, Transcript:Bozin (standard dialogue).
fun Player.bozinDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Caldi (standard dialogue).
fun Player.caldiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Elzik (standard dialogue).
fun Player.elzikDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Fandon (standard dialogue).
fun Player.fandonDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Gourmet (standard dialogue).
fun Player.gourmetDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Ooh, a surface-dweller! Have you got any exotic surface foods to sell?")
        label("ops1")
        options {
            op("Not at the moment.") {
                player(CALM_TALK, "Not at the moment.")
                npc(npc, CALM_TALK, "A pity. Dorgeshuun food seems so dull now I've tasted surface food.")
            }
            op("Yes!") {
                player(CALM_TALK, "Yes!")
                npc(npc, CALM_TALK, "Splendid! Show me what you've got!")
            }
            op("What kind of foods do you like?") {
                player(CONFUSED, "What kinds of food do you like?")
                npc(npc, CALM_TALK, "All kinds! I don't want to keep eating the same food, even if I like it. I want to try new tastes!")
                npc(npc, CALM_TALK, "Why not try something on me and see if I like it?")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Horgon (standard dialogue).
fun Player.horgonDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Inglin (standard dialogue).
fun Player.inglinDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Kenti (standard dialogue).
fun Player.kentiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Lorzan (standard dialogue).
fun Player.lorzanDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Are you a surface-dweller?")
                player(CALM_TALK, "Yes...")
                npc(npc, CALM_TALK, "Haha! You look funny! All tall and skinny with tiny eyes!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Are you Player? Did you help Zanik save the city?")
                player(CALM_TALK, "Yes, that was me!")
                npc(npc, CALM_TALK, "When I'm older I'm going to be an adventurer, just like Zanik!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Sorry, I'm not meant to talk to strangers.")
            }
            3 -> {
                npc(npc, CALM_TALK, "Shh! Don't tell anyone!")
                player(CONFUSED, "Don't tell anyone what?")
                npc(npc, CALM_TALK, "SHHH!")
            }
            4 -> {
                npc(npc, CALM_TALK, "Help! Help! The surface people are attacking!")
                player(CALM_TALK, "It's alright, I'm friendly!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Nipper (standard dialogue).
fun Player.nipperDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Ga ga?")
            }
            1 -> {
                npc(npc, CALM_TALK, "Heeheehee!")
            }
            2 -> {
                npc(npc, CALM_TALK, "*cough*")
            }
            3 -> {
                npc(npc, CALM_TALK, "*gurgle*")
            }
            4 -> {
                npc(npc, CALM_TALK, "*hic*")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Tyke (standard dialogue).
fun Player.tykeDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Ga ga?")
            }
            1 -> {
                npc(npc, CALM_TALK, "Heeheehee!")
            }
            2 -> {
                npc(npc, CALM_TALK, "*cough*")
            }
            3 -> {
                npc(npc, CALM_TALK, "*gurgle*")
            }
            4 -> {
                npc(npc, CALM_TALK, "*hic*")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ur-vass (standard dialogue).
fun Player.urVassDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Ah. ${player.displayName}, I presume?")
        player(CALM_TALK, "That's me.")
        npc(npc, CALM_TALK, "Pleased to meet you. On behalf of the Dorgeshuun Council, I should say how grateful we are that you saved our city.")
    }
}

// Source: OSRS wiki, Transcript:Young 'un (standard dialogue).
fun Player.youngUnDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Ga ga?")
            }
            1 -> {
                npc(npc, CALM_TALK, "Heeheehee!")
            }
            2 -> {
                npc(npc, CALM_TALK, "*cough*")
            }
            3 -> {
                npc(npc, CALM_TALK, "*gurgle*")
            }
            4 -> {
                npc(npc, CALM_TALK, "*hic*")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ur-taal (standard dialogue).
fun Player.urTaalDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(5770, CALM_TALK, "I think that Ur-tag is trying to move too quickly. First, he opens the city to humans, and now he wants to invite these dwarves into the city. I think we should exercise more caution in dealing with surface-dwellers.")
        npc(npc, CALM_TALK, "The dwarves are not surface dwellers. They live in an underground city, like us!")
        npc(5770, CALM_TALK, "Why does that mean we can trust them? Are you forgetting the machine that nearly destroyed us was made by dwarves?")
        npc(npc, CALM_TALK, "You shouldn't judge all dwarves because of that!")
        npc(5770, CALM_TALK, "I know that! And I know not all humans want to kill us, but I still never thought we should open the city.")
        npc(npc, CALM_TALK, "You can't deny it's done some good. Think of how happy everyone is trying surface foods in the market!")
        npc(5770, CALM_TALK, "I'm not denying that, I just don't think it's worth the risk. Our guards have their work cut out as it is, protecting us from renegade humans, without having to worry about dwarves as well.")
        npc(npc, CALM_TALK, "Please don't be offended by my friend's attitude, surface-dweller. I'm sure you understand why we need to be cautious.")
    }
}

// Source: OSRS wiki, Transcript:Ur-zek (standard dialogue).
fun Player.urZekDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I think that Ur-tag is trying to move too quickly. First, he opens the city to humans, and now he wants to invite these dwarves into the city. I think we should exercise more caution in dealing with surface-dwellers.")
        npc(5772, CALM_TALK, "The dwarves are not surface dwellers. They live in an underground city, like us!")
        npc(npc, CALM_TALK, "Why does that mean we can trust them? Are you forgetting the machine that nearly destroyed us was made by dwarves?")
        npc(5772, CALM_TALK, "You shouldn't judge all dwarves because of that!")
        npc(npc, CALM_TALK, "I know that! And I know not all humans want to kill us, but I still never thought we should open the city.")
        npc(5772, CALM_TALK, "You can't deny it's done some good. Think of how happy everyone is trying surface foods in the market!")
        npc(npc, CALM_TALK, "I'm not denying that, I just don't think it's worth the risk. Our guards have their work cut out as it is, protecting us from renegade humans, without having to worry about dwarves as well.")
        npc(5772, CALM_TALK, "Please don't be offended by my friend's attitude, surface-dweller. I'm sure you understand why we need to be cautious.")
    }
}

@ServerStartupEvent
fun mapDorgeshuunNpcs() {
    onNpcClick(5807, options = arrayOf("Talk-to")) { (player, npc) -> player.bozinDialogue(npc) }
    onNpcClick(5815, options = arrayOf("Talk-to")) { (player, npc) -> player.caldiDialogue(npc) }
    onNpcClick(5817, options = arrayOf("Talk-to")) { (player, npc) -> player.elzikDialogue(npc) }
    onNpcClick(5809, options = arrayOf("Talk-to")) { (player, npc) -> player.fandonDialogue(npc) }
    onNpcClick(5789, 5790, options = arrayOf("Talk-to")) { (player, npc) -> player.gourmetDialogue(npc) }
    onNpcClick(5811, options = arrayOf("Talk-to")) { (player, npc) -> player.horgonDialogue(npc) }
    onNpcClick(5819, options = arrayOf("Talk-to")) { (player, npc) -> player.inglinDialogue(npc) }
    onNpcClick(5821, options = arrayOf("Talk-to")) { (player, npc) -> player.kentiDialogue(npc) }
    onNpcClick(5813, options = arrayOf("Talk-to")) { (player, npc) -> player.lorzanDialogue(npc) }
    onNpcClick(5805, 5806, options = arrayOf("Talk-to")) { (player, npc) -> player.nipperDialogue(npc) }
    onNpcClick(5804, options = arrayOf("Talk-to")) { (player, npc) -> player.tykeDialogue(npc) }
    onNpcClick(5771, options = arrayOf("Talk-to")) { (player, npc) -> player.urVassDialogue(npc) }
    onNpcClick(5803, options = arrayOf("Talk-to")) { (player, npc) -> player.youngUnDialogue(npc) }
    onNpcClick(5772, options = arrayOf("Talk-to")) { (player, npc) -> player.urTaalDialogue(npc) }
    onNpcClick(5770, options = arrayOf("Talk-to")) { (player, npc) -> player.urZekDialogue(npc) }
}
