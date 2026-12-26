package com.rs.game.content.world.areas.al_kharid.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Afrah (standard dialogue).
fun Player.afrahDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi!")
        when (Utils.random(15)) {
            0 -> {
                npc(npc, CALM_TALK, "Well. This beats doing the shopping!")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wouldn't want to be the poor guy that has to clean up after the duels.")
                player(CALM_TALK, "Me neither.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hi!")
            }
            3 -> {
                npc(npc, CALM_TALK, "What did the skeleton say before it ate?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Bone-appetit.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Ooh. This is exciting!")
                player(CALM_TALK, "Yup!")
            }
            5 -> {
                npc(npc, CALM_TALK, "How can you make a very lively hankerchief?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Put a little boogey in it.")
            }
            6 -> {
                npc(npc, CALM_TALK, "Why did the skeleton burp?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "'Cause it didn't have the guts to fart!")
            }
            7 -> {
                npc(npc, CALM_TALK, "My son just won his first duel!")
                player(CALM_TALK, "Congratulations!")
                npc(npc, CALM_TALK, "He ripped his opponent in half!")
                player(CALM_TALK, "That's gotta hurt!")
                npc(npc, CALM_TALK, "He's only 10 as well!")
                player(CALM_TALK, "You gotta start 'em young!")
            }
            8 -> {
                npc(npc, CALM_TALK, "Can't you see I'm watching the duels?")
                player(CALM_TALK, "I'm sorry!")
            }
            9 -> {
                npc(npc, CALM_TALK, "Knock knock!")
                player(CONFUSED, "Who's there?")
                npc(npc, CALM_TALK, "Boo.")
                player(CONFUSED, "Boo who?")
                npc(npc, CALM_TALK, "Don't cry, it's just me!")
            }
            10 -> {
                npc(npc, CALM_TALK, "Waaaaassssssuuuuupp?!")
            }
            11 -> {
                npc(npc, CALM_TALK, "Hi! I'm here to watch the duels!")
                player(CALM_TALK, "Me too!")
            }
            12 -> {
                npc(npc, CALM_TALK, "My favourite fighter is Mubariz!")
                player(CONFUSED, "The guy at the information kiosk?")
                npc(npc, CALM_TALK, "Yeah! He rocks!")
                player(CALM_TALK, "Takes all sorts, I guess.")
            }
            13 -> {
                npc(npc, CALM_TALK, "Hmph.")
            }
            14 -> {
                npc(npc, CALM_TALK, "Did you know they think this place dates back to the second age?!")
                player(CONFUSED, "Really?")
                npc(npc, CALM_TALK, "Yeah. The guy at the information kiosk was telling me.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Dalal (standard dialogue).
fun Player.dalalDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi!")
        when (Utils.random(15)) {
            0 -> {
                npc(npc, CALM_TALK, "Well. This beats doing the shopping!")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wouldn't want to be the poor guy that has to clean up after the duels.")
                player(CALM_TALK, "Me neither.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hi!")
            }
            3 -> {
                npc(npc, CALM_TALK, "What did the skeleton say before it ate?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Bone-appetit.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Ooh. This is exciting!")
                player(CALM_TALK, "Yup!")
            }
            5 -> {
                npc(npc, CALM_TALK, "How can you make a very lively hankerchief?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Put a little boogey in it.")
            }
            6 -> {
                npc(npc, CALM_TALK, "Why did the skeleton burp?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "'Cause it didn't have the guts to fart!")
            }
            7 -> {
                npc(npc, CALM_TALK, "My son just won his first duel!")
                player(CALM_TALK, "Congratulations!")
                npc(npc, CALM_TALK, "He ripped his opponent in half!")
                player(CALM_TALK, "That's gotta hurt!")
                npc(npc, CALM_TALK, "He's only 10 as well!")
                player(CALM_TALK, "You gotta start 'em young!")
            }
            8 -> {
                npc(npc, CALM_TALK, "Can't you see I'm watching the duels?")
                player(CALM_TALK, "I'm sorry!")
            }
            9 -> {
                npc(npc, CALM_TALK, "Knock knock!")
                player(CONFUSED, "Who's there?")
                npc(npc, CALM_TALK, "Boo.")
                player(CONFUSED, "Boo who?")
                npc(npc, CALM_TALK, "Don't cry, it's just me!")
            }
            10 -> {
                npc(npc, CALM_TALK, "Waaaaassssssuuuuupp?!")
            }
            11 -> {
                npc(npc, CALM_TALK, "Hi! I'm here to watch the duels!")
                player(CALM_TALK, "Me too!")
            }
            12 -> {
                npc(npc, CALM_TALK, "My favourite fighter is Mubariz!")
                player(CONFUSED, "The guy at the information kiosk?")
                npc(npc, CALM_TALK, "Yeah! He rocks!")
                player(CALM_TALK, "Takes all sorts, I guess.")
            }
            13 -> {
                npc(npc, CALM_TALK, "Hmph.")
            }
            14 -> {
                npc(npc, CALM_TALK, "Did you know they think this place dates back to the second age?!")
                player(CONFUSED, "Really?")
                npc(npc, CALM_TALK, "Yeah. The guy at the information kiosk was telling me.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ima (standard dialogue).
fun Player.imaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi!")
        when (Utils.random(13)) {
            0 -> {
                npc(npc, CALM_TALK, "Ooh. This is exciting!")
                player(CALM_TALK, "Yup!")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wouldn't want to be the poor guy that has to clean up after the duels.")
                player(CALM_TALK, "Me neither.")
            }
            2 -> {
                npc(npc, CALM_TALK, "My son just won his first duel!")
                player(CALM_TALK, "Congratulations!")
                npc(npc, CALM_TALK, "He ripped his opponent in half!")
                player(CALM_TALK, "That's gotta hurt!")
                npc(npc, CALM_TALK, "He's only 10 as well!")
                player(CALM_TALK, "You gotta start 'em young!")
            }
            3 -> {
                npc(npc, CALM_TALK, "Hmph.")
            }
            4 -> {
                npc(npc, CALM_TALK, "My favourite fighter is Mubariz!")
                player(CONFUSED, "The guy at the information kiosk?")
                npc(npc, CALM_TALK, "Yeah! He rocks!")
                player(CALM_TALK, "Takes all sorts, I guess.")
            }
            5 -> {
                npc(npc, CALM_TALK, "Hi! I'm here to watch the duels!")
                player(CALM_TALK, "Me too!")
            }
            6 -> {
                npc(npc, CALM_TALK, "Did you know they think this place dates back to the second age?!")
                player(CONFUSED, "Really?")
                npc(npc, CALM_TALK, "Yeah. The guy at the information kiosk was telling me.")
            }
            7 -> {
                npc(npc, CALM_TALK, "Can't you see I'm watching the duels?")
                player(CALM_TALK, "I'm sorry!")
            }
            8 -> {
                npc(npc, CALM_TALK, "Well. This beats doing the shopping!")
            }
            9 -> {
                npc(npc, CALM_TALK, "Hi!")
            }
            10 -> {
                npc(npc, CALM_TALK, "Knock knock!")
                player(CONFUSED, "Who's there?")
                npc(npc, CALM_TALK, "Boo.")
                player(CONFUSED, "Boo who?")
                npc(npc, CALM_TALK, "Don't cry, it's just me!")
            }
            11 -> {
                npc(npc, CALM_TALK, "Why did the skeleton burp?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "'Cause it didn't have the guts to fart!")
            }
            12 -> {
                npc(npc, CALM_TALK, "Waaaaassssssuuuuupp?!.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Jadid (standard dialogue).
fun Player.jadidDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi!")
        when (Utils.random(15)) {
            0 -> {
                npc(npc, CALM_TALK, "Well. This beats doing the shopping!")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wouldn't want to be the poor guy that has to clean up after the duels.")
                player(CALM_TALK, "Me neither.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hi!")
            }
            3 -> {
                npc(npc, CALM_TALK, "What did the skeleton say before it ate?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Bone-appetit.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Ooh. This is exciting!")
                player(CALM_TALK, "Yup!")
            }
            5 -> {
                npc(npc, CALM_TALK, "How can you make a very lively hankerchief?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Put a little boogey in it.")
            }
            6 -> {
                npc(npc, CALM_TALK, "Why did the skeleton burp?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "'Cause it didn't have the guts to fart!")
            }
            7 -> {
                npc(npc, CALM_TALK, "My son just won his first duel!")
                player(CALM_TALK, "Congratulations!")
                npc(npc, CALM_TALK, "He ripped his opponent in half!")
                player(CALM_TALK, "That's gotta hurt!")
                npc(npc, CALM_TALK, "He's only 10 as well!")
                player(CALM_TALK, "You gotta start 'em young!")
            }
            8 -> {
                npc(npc, CALM_TALK, "Can't you see I'm watching the duels?")
                player(CALM_TALK, "I'm sorry!")
            }
            9 -> {
                npc(npc, CALM_TALK, "Knock knock!")
                player(CONFUSED, "Who's there?")
                npc(npc, CALM_TALK, "Boo.")
                player(CONFUSED, "Boo who?")
                npc(npc, CALM_TALK, "Don't cry, it's just me!")
            }
            10 -> {
                npc(npc, CALM_TALK, "Waaaaassssssuuuuupp?!")
            }
            11 -> {
                npc(npc, CALM_TALK, "Hi! I'm here to watch the duels!")
                player(CALM_TALK, "Me too!")
            }
            12 -> {
                npc(npc, CALM_TALK, "My favourite fighter is Mubariz!")
                player(CONFUSED, "The guy at the information kiosk?")
                npc(npc, CALM_TALK, "Yeah! He rocks!")
                player(CALM_TALK, "Takes all sorts, I guess.")
            }
            13 -> {
                npc(npc, CALM_TALK, "Hmph.")
            }
            14 -> {
                npc(npc, CALM_TALK, "Did you know they think this place dates back to the second age?!")
                player(CONFUSED, "Really?")
                npc(npc, CALM_TALK, "Yeah. The guy at the information kiosk was telling me.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Sabeil (standard dialogue).
fun Player.sabeilDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi!")
        when (Utils.random(15)) {
            0 -> {
                npc(npc, CALM_TALK, "Well. This beats doing the shopping!")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wouldn't want to be the poor guy that has to clean up after the duels.")
                player(CALM_TALK, "Me neither.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Hi!")
            }
            3 -> {
                npc(npc, CALM_TALK, "What did the skeleton say before it ate?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Bone-appetit.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Ooh. This is exciting!")
                player(CALM_TALK, "Yup!")
            }
            5 -> {
                npc(npc, CALM_TALK, "How can you make a very lively hankerchief?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "Put a little boogey in it.")
            }
            6 -> {
                npc(npc, CALM_TALK, "Why did the skeleton burp?")
                player(CONFUSED, "I don't know?")
                npc(npc, CALM_TALK, "'Cause it didn't have the guts to fart!")
            }
            7 -> {
                npc(npc, CALM_TALK, "My son just won his first duel!")
                player(CALM_TALK, "Congratulations!")
                npc(npc, CALM_TALK, "He ripped his opponent in half!")
                player(CALM_TALK, "That's gotta hurt!")
                npc(npc, CALM_TALK, "He's only 10 as well!")
                player(CALM_TALK, "You gotta start 'em young!")
            }
            8 -> {
                npc(npc, CALM_TALK, "Can't you see I'm watching the duels?")
                player(CALM_TALK, "I'm sorry!")
            }
            9 -> {
                npc(npc, CALM_TALK, "Knock knock!")
                player(CONFUSED, "Who's there?")
                npc(npc, CALM_TALK, "Boo.")
                player(CONFUSED, "Boo who?")
                npc(npc, CALM_TALK, "Don't cry, it's just me!")
            }
            10 -> {
                npc(npc, CALM_TALK, "Waaaaassssssuuuuupp?!")
            }
            11 -> {
                npc(npc, CALM_TALK, "Hi! I'm here to watch the duels!")
                player(CALM_TALK, "Me too!")
            }
            12 -> {
                npc(npc, CALM_TALK, "My favourite fighter is Mubariz!")
                player(CONFUSED, "The guy at the information kiosk?")
                npc(npc, CALM_TALK, "Yeah! He rocks!")
                player(CALM_TALK, "Takes all sorts, I guess.")
            }
            13 -> {
                npc(npc, CALM_TALK, "Hmph.")
            }
            14 -> {
                npc(npc, CALM_TALK, "Did you know they think this place dates back to the second age?!")
                player(CONFUSED, "Really?")
                npc(npc, CALM_TALK, "Yeah. The guy at the information kiosk was telling me.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Zahwa (standard dialogue).
fun Player.zahwaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(8)) {
            0 -> {
                player(CALM_TALK, "Hi!")
                npc(npc, CALM_TALK, "Hi!")
            }
            1 -> {
                player(CALM_TALK, "Hi!")
                npc(npc, CALM_TALK, "Ughhhh....")
            }
            2 -> {
                player(CALM_TALK, "Hi!")
                npc(npc, CALM_TALK, "I could've 'ad 'im!")
                player(CALM_TALK, "Er...")
                npc(npc, CALM_TALK, "I was robbed!")
                player(CALM_TALK, "Right.")
                npc(npc, CALM_TALK, "It was rigged I tell you!")
                player(CALM_TALK, "Uh huh.")
                npc(npc, CALM_TALK, "Leave me alone!")
            }
            3 -> {
                player(CONFUSED, "Are you alright?")
                npc(npc, CALM_TALK, "NURSE!")
            }
            4 -> {
                player(CONFUSED, "Are you alright?")
                npc(npc, CALM_TALK, "Do I look alright?!")
            }
            5 -> {
                player(CONFUSED, "Are you alright?")
                npc(npc, CALM_TALK, "Yeh. The nurses here are...wonderful!")
            }
            6 -> {
                player(CONFUSED, "Are you alright?")
                npc(npc, CALM_TALK, "It's just a flesh wound!")
            }
            7 -> {
                player(CONFUSED, "Are you alright?")
                npc(npc, CALM_TALK, "Can't....go....on!")
                npc(npc, CALM_TALK, "Leave me behind!")
                player(CONFUSED, "I'll leave you here, OK?")
                npc(npc, CALM_TALK, "Oh. OK.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Hamid (standard dialogue).
fun Player.hamidDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi!")
        npc(npc, CALM_TALK, "Hello traveller. How can I be of assistance?")
        label("ops1")
        options {
            op("Can you heal me?") {
                player(CONFUSED, "Can you heal me?")
                npc(npc, CALM_TALK, "You'd be better off speaking to one of the nurses.")
                npc(npc, CALM_TALK, "They are so... nice... afterall!")
            }
            op("What's a Monk doing in a place such as this?") {
                player(CONFUSED, "What's a Monk doing in a place such as this?")
                npc(npc, CALM_TALK, "Well don't tell anyone but I came here because of the nurses!")
                player(CONFUSED, "Really?")
                npc(npc, CALM_TALK, "It beats being stuck in the monastery!")
            }
            op("Which monastery do you come from?") {
                player(CONFUSED, "Which monastery do you come from?")
                npc(npc, CALM_TALK, "I belong to the monastery north of Falador.")
                player(CONFUSED, "You're a long way from home?")
                npc(npc, CALM_TALK, "Yeh. I miss the guys.")
            }
        }
    }
}

@ServerStartupEvent
fun mapAlKharidNpcs() {
    onNpcClick(968, options = arrayOf("Talk-to")) { (player, npc) -> player.afrahDialogue(npc) }
    onNpcClick(967, options = arrayOf("Talk-to")) { (player, npc) -> player.dalalDialogue(npc) }
    onNpcClick(964, options = arrayOf("Talk-to")) { (player, npc) -> player.imaDialogue(npc) }
    onNpcClick(966, options = arrayOf("Talk-to")) { (player, npc) -> player.jadidDialogue(npc) }
    onNpcClick(965, options = arrayOf("Talk-to")) { (player, npc) -> player.sabeilDialogue(npc) }
    onNpcClick(963, options = arrayOf("Talk-to")) { (player, npc) -> player.zahwaDialogue(npc) }
    onNpcClick(1008, options = arrayOf("Talk-to")) { (player, npc) -> player.hamidDialogue(npc) }
}
