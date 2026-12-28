package com.rs.game.content.world.areas.piscatoris.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Devin Mendelberg (standard dialogue).
fun Player.devinMendelbergDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Good morning.")
        npc(npc, CALM_TALK, "Sorry, but this is NOT a good morning!")
        player(CONFUSED, "Why, what's the matter?")
        npc(npc, CALM_TALK, "I'm going to lose my job!")
        player(CONFUSED, "What have you done to deserve that?")
        npc(npc, CALM_TALK, "Nothing! But the Piscatoris Fishing Colony is going to go out of business, and I'll have to go back to the east.")
        player(CALM_TALK, "Oh dear.")
        npc(npc, CALM_TALK, "If you want to help, you can get Kathy to take you up to the Colony. Herman's looking for someone to run an important errand for him.")
        player(CALM_TALK, "I'll bear it in mind.")
    }
}

// Source: OSRS wiki, Transcript:Franklin Caranos (standard dialogue).
fun Player.franklinCaranosDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello again, ${player.displayName}.")
        player(CONFUSED, "Hello. How's the repair work going?")
        npc(npc, CALM_TALK, "I'm working on it. I can always do with more iron sheets, so if you've got any more, I'll give you 20 gp per sheet.")
        player(CALM_TALK, "Thanks, I'll remember that.")
    }
}

// Source: OSRS wiki, Transcript:George Laxmeister (standard dialogue).
fun Player.georgeLaxmeisterDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Can I help you?")
        label("ops1")
        options {
            op("What can you tell me about the people here?") {
                player(CONFUSED, "What can you tell me about the people here?")
                npc(npc, CALM_TALK, "Let's see... We currently have Herman & Franklin Caranos, Arnold Lydspor, Devin Mendelberg and Ramara du Croissant. And me, of course.")
                npc(npc, CALM_TALK, "Herman and Franklin are brothers, as you'll know. Herman's always been a fishing nut. Franklin's not all that bothered about fishing, but he does like tinkering with machinery. They're originally from East Ardougne.")
                npc(npc, CALM_TALK, "Arnold's a bit more of a mystery. We think he might be from one of the barbarian tribes, but he never talks about that. He's always up for a chat, if you can understand his accent.")
                npc(npc, CALM_TALK, "Devin Mendelberg comes from some town in Morytania - ghastly place! I'm not surprised he moved about as far west as he could go! He helps Franklin with the machinery, among other things.")
                npc(npc, CALM_TALK, "Ramara's another Ardougnian. Her father's a baker there, but she didn't want to spend her whole life baking and doing his accounts. Also, you probably know what Ardougne's crime rate is like - it can't be easy running")
                npc(npc, CALM_TALK, "a market stall in that city! I went there once, and some wannabe adventurer started following me around trying to pick my pockets! I kept hitting him, but he kept coming back again and again!")
                player(CALM_TALK, "You haven't told me about yourself yet.")
                npc(npc, CALM_TALK, "Oh, I used to work with my sister, Emily, in the Rising Sun in Falador, but I wanted an outdoor job. The pay's better out here too, and the work's not too bad.")
            }
            op("What is there for me to do here?") {
                player(CONFUSED, "What is there for me to do here?")
                npc(npc, CALM_TALK, "You can fish! But I'd be very glad if you could go and do something about the skeletal magi in the dormitories. They've kept appearing there ever since the trolls left.")
                npc(npc, CALM_TALK, "Also, if you're into glassbowing, you'll probably want a bit of seaweed. It catches in our nets all the time, so you'll usually find some in the machinery down by the shore.")
                player(CALM_TALK, "Thanks.")
            }
            op("No thanks, I'm fine.") {
                player(CALM_TALK, "No thanks, I'm fine.")
                npc(npc, CALM_TALK, "Ok, but come and talk to me anytime.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ramara du Croissant (standard dialogue).
fun Player.ramaraDuCroissantDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Can I help you?")
        label("ops1")
        options {
            op("Why do you work in a fishing colony?") {
                player(CONFUSED, "Why do you work in a fishing colony?")
                npc(npc, CALM_TALK, "Ahh, it is because I love the sea. The rushing waters, the endless horizon - it is beautiful! Also, I like the fresh fish.")
                player(CONFUSED, "It seems like rather hard work - can't you just get a beach house on Karamja?")
                npc(npc, CALM_TALK, "That, I am afraid, is not an option for me. Besides, I have read of the island of Karamja - it is full of big green spiders, and I like them not!")
                player(CALM_TALK, "Fair enough.")
            }
            op("No thanks, I'm alright.") {
                player(CALM_TALK, "No thanks, I'm alright.")
                npc(npc, CALM_TALK, "Ahh, farewell.")
            }
        }
    }
}

@ServerStartupEvent
fun mapPiscatorisNpcs() {
    onNpcClick(3825, options = arrayOf("Talk-to")) { (player, npc) -> player.devinMendelbergDialogue(npc) }
    onNpcClick(3823, options = arrayOf("Talk-to")) { (player, npc) -> player.franklinCaranosDialogue(npc) }
    onNpcClick(3826, options = arrayOf("Talk-to")) { (player, npc) -> player.georgeLaxmeisterDialogue(npc) }
    onNpcClick(3827, options = arrayOf("Talk-to")) { (player, npc) -> player.ramaraDuCroissantDialogue(npc) }
}
