package com.rs.game.content.world.areas.tree_gnome_stronghold.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Burkor (standard dialogue).
fun Player.burkorDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Be vigilant, citizen.")
        player(CALM_TALK, "Err, right.")
    }
}

// Source: OSRS wiki, Transcript:Damwin (standard dialogue).
fun Player.damwinDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hiya! Do you want to buy me a drink?")
        player(CALM_TALK, "I think I'll pass on that.")
        npc(npc, CALM_TALK, "Fine, I'm sure somebody else round here will know how to treat a woman...")
    }
}

// Source: OSRS wiki, Transcript:Eebel (standard dialogue).
fun Player.eebelDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello?")
        npc(npc, CALM_TALK, "Hello there. Can I do anything for you?")
        player(CALM_TALK, "No I'm fine, I'm just wandering around.")
    }
}

// Source: OSRS wiki, Transcript:Ermin (standard dialogue).
fun Player.erminDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Ooh, I'm all dizzy...")
        player(CONFUSED, "Why's that?")
        npc(npc, CALM_TALK, "Well, watching that wheel go round and round and round...")
        npc(npc, CALM_TALK, "and round and round and round...")
        player(CALM_TALK, "Looks like you need a bit of a rest.")
        npc(npc, CALM_TALK, "and round and round and round again...")
        player(CALM_TALK, "See you around!")
        npc(npc, CALM_TALK, "Very funny.")
    }
}

// Source: OSRS wiki, Transcript:Femi (standard dialogue).
fun Player.femiDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello there.")
        player(CALM_TALK, "Hi!")
        npc(npc, CALM_TALK, "Could you help me lift these boxes? They are really heavy!")
        label("ops1")
        options {
            op("Sorry, I'm a bit busy.") {
                player(CALM_TALK, "Sorry, I'm a bit busy.")
                npc(npc, CALM_TALK, "Oh, okay, I'll do it myself.")
            }
            op("Okay then.") {
                player(CALM_TALK, "OK then.")
                npc(npc, CALM_TALK, "Thanks traveller!")
                npc(npc, CALM_TALK, "Thanks again friend!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Froono (standard dialogue).
fun Player.froonoDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Pretty Trees!")
        player(CONFUSED, "Having fun?")
        npc(npc, CALM_TALK, "I'm just looking at the magic trees. I think they're cool.")
        player(CALM_TALK, "Well, they are magical. Valuable as well...")
        npc(npc, CALM_TALK, "When I grow up I want to chop down trees and make magic bows. Then I'd be rich.")
        player(CALM_TALK, "Well, that does seem to be a common career around here.")
    }
}

// Source: OSRS wiki, Transcript:Gnome troop (standard dialogue).
fun Player.gnomeTroopDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(3)) {
            0 -> {
                player(CALM_TALK, "Hi.")
                npc(npc, CALM_TALK, "Draw your sword warrior, and fight along side us.")
            }
            1 -> {
                player(CALM_TALK, "Hello.")
                npc(npc, CALM_TALK, "Death to Khazard, and all who serve him.")
            }
            2 -> {
                player(CALM_TALK, "Hello.")
                npc(npc, CALM_TALK, "I can't talk now, can't you see we're trying to win a battle here.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Guard Vemmeldo (standard dialogue).
fun Player.guardVemmeldoDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Good day. What are you up to?")
        npc(npc, CALM_TALK, "My job is to ensure that everyone can use the bank safely. Shifty types always hang around banks, you know.")
        npc(npc, CALM_TALK, "You're not shifty, are you?")
        player(CALM_TALK, "No, of course not.")
        npc(npc, CALM_TALK, "Jolly good. Carry on then.")
    }
}

// Source: OSRS wiki, Transcript:Spang (standard dialogue).
fun Player.spangDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I hate this job. All the other staff are so happy all the time. It depresses me.")
        player(CONFUSED, "Why don't you get a new job?")
        npc(npc, CALM_TALK, "I can't find any other work. I wanted to be a Gnomeball player but I wasn't big enough.")
        player(CALM_TALK, "That's a shame. I'd better let you get on with your work.")
        npc(npc, CALM_TALK, "OK, whatever.")
        player(CONFUSED, "Aren't you going to wish me a nice day?")
        npc(npc, CALM_TALK, "Have a day. It can be nice if you can be bothered. I know I can't.")
        player(CALM_TALK, "... nice.")
    }
}

// Source: OSRS wiki, Transcript:Tamble (standard dialogue).
fun Player.tambleDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Busy Busy Busy.")
        player(CONFUSED, "Why are you so busy?")
        npc(npc, CALM_TALK, "Aluft Aloft is a bustling new business, here in the Gnome restaurant. We're getting food orders all the time.")
        player(CONFUSED, "Do you have any jobs then?")
        npc(npc, CALM_TALK, "If you want to get a job, talk to Aluft Gianne jnr. I'm sure he has plenty.")
        npc(npc, CALM_TALK, "Have a nice day.")
    }
}

// Source: OSRS wiki, Transcript:Anita (standard dialogue).
fun Player.anitaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        simple("Anita is busy cleaning.")
    }
}

// Source: OSRS wiki, Transcript:Sarble (standard dialogue).
fun Player.sarbleDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        simple("This gnome lady appears to be singing ... to her toads.")
        npc(npc, CALM_TALK, "La La La, toadies in their holeys! .. Oh hello, I didn't notice you.")
        player(CONFUSED, "Hello, What do you do here?")
        npc(npc, CALM_TALK, "I look after the toads and worms. They are very useful in gnome cooking, don't you know.")
        player(CONFUSED, "Does singing to the toads help them grow?")
        npc(npc, CALM_TALK, "Don't be silly, I just sing to pass the time while looking after them!")
        player(CALM_TALK, "Of course...")
    }
}

// Source: OSRS wiki, Transcript:Wurbel (standard dialogue).
fun Player.wurbelDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Gah! You play like a donkey, don't just sit there, get up and get the ball back!")
        player(CONFUSED, "Hello?")
        npc(npc, CALM_TALK, "That's more like it, get in there!")
        player(CONFUSED, "Excuse me?")
        npc(npc, CALM_TALK, "Oof. That's got to hurt.")
        simple("You think this guy is far too engrossed in the sport to pay any attention to anything else.")
    }
}

// Source: OSRS wiki, Transcript:Dalila (standard dialogue).
fun Player.dalilaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Ooh, lovely view, dear.")
        npc(4587, CALM_TALK, "Yes dear.")
        npc(npc, CALM_TALK, "I hope the food's better here than it was last time.")
        npc(4587, CALM_TALK, "I'm sure it will be, dear.")
        player(CONFUSED, "Sorry to disturb you, but what are you two doing here?")
        npc(npc, CALM_TALK, "Perrdur and I are having a nice romantic dinner, aren't we dear?")
        npc(npc, CALM_TALK, "We are celebrating the anniversary of our marriage, aren't we dear?")
        npc(4587, CALM_TALK, "Yes dear.")
        npc(npc, CALM_TALK, "And we are having a very enjoyable time, aren't we dear?")
        npc(4587, CALM_TALK, "Yes dear.")
        player(CALM_TALK, "Clearly. I'll let you two lovebirds carry on, then.")
    }
}

// Source: OSRS wiki, Transcript:Perrdur (standard dialogue).
fun Player.perrdurDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(4588, CALM_TALK, "Ooh, lovely view, dear.")
        npc(npc, CALM_TALK, "Yes dear.")
        npc(4588, CALM_TALK, "I hope the food's better here than it was last time.")
        npc(npc, CALM_TALK, "I'm sure it will be, dear.")
        player(CONFUSED, "Sorry to disturb you, but what are you two doing here?")
        npc(4588, CALM_TALK, "Perrdur and I are having a nice romantic dinner, aren't we dear?")
        npc(4588, CALM_TALK, "We are celebrating the anniversary of our marriage, aren't we dear?")
        npc(npc, CALM_TALK, "Yes dear.")
        npc(4588, CALM_TALK, "And we are having a very enjoyable time, aren't we dear?")
        npc(npc, CALM_TALK, "Yes dear.")
        player(CALM_TALK, "Clearly. I'll let you two lovebirds carry on, then.")
    }
}

// Source: OSRS wiki, Transcript:Timble (standard dialogue).
fun Player.timbleDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Good Day, how can I help you?")
        player(CALM_TALK, "I was just wondering what you were up to.")
        npc(npc, CALM_TALK, "I work for Aluft Aloft Gnome Food Delivery Service. It's a growing business you know. We get more customers every day!")
        player(CONFUSED, "So do you have any spare jobs then?")
        npc(npc, CALM_TALK, "Aluft Gianne jnr. is in charge - he'll be able to help you.")
        player(CALM_TALK, "Thanks.")
        npc(npc, CALM_TALK, "Have a nice day.")
    }
}

@ServerStartupEvent
fun mapTreeGnomeStrongholdNpcs() {
    onNpcClick(4601, options = arrayOf("Talk-to")) { (player, npc) -> player.burkorDialogue(npc) }
    onNpcClick(4584, options = arrayOf("Talk-to")) { (player, npc) -> player.damwinDialogue(npc) }
    onNpcClick(4591, options = arrayOf("Talk-to")) { (player, npc) -> player.eebelDialogue(npc) }
    onNpcClick(4592, options = arrayOf("Talk-to")) { (player, npc) -> player.erminDialogue(npc) }
    onNpcClick(676, options = arrayOf("Talk-to")) { (player, npc) -> player.femiDialogue(npc) }
    onNpcClick(4602, options = arrayOf("Talk-to")) { (player, npc) -> player.froonoDialogue(npc) }
    onNpcClick(479, 480, options = arrayOf("Talk-to")) { (player, npc) -> player.gnomeTroopDialogue(npc) }
    onNpcClick(4600, options = arrayOf("Talk-to")) { (player, npc) -> player.guardVemmeldoDialogue(npc) }
    onNpcClick(4575, options = arrayOf("Talk-to")) { (player, npc) -> player.spangDialogue(npc) }
    onNpcClick(4574, options = arrayOf("Talk-to")) { (player, npc) -> player.tambleDialogue(npc) }
    onNpcClick(672, options = arrayOf("Talk-to")) { (player, npc) -> player.anitaDialogue(npc) }
    onNpcClick(4599, options = arrayOf("Talk-to")) { (player, npc) -> player.sarbleDialogue(npc) }
    onNpcClick(4598, options = arrayOf("Talk-to")) { (player, npc) -> player.wurbelDialogue(npc) }
    onNpcClick(4588, options = arrayOf("Talk-to")) { (player, npc) -> player.dalilaDialogue(npc) }
    onNpcClick(4587, options = arrayOf("Talk-to")) { (player, npc) -> player.perrdurDialogue(npc) }
    onNpcClick(4573, options = arrayOf("Talk-to")) { (player, npc) -> player.timbleDialogue(npc) }
}
