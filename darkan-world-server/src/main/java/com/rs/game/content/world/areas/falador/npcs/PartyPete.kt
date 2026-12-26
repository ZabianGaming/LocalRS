package com.rs.game.content.world.areas.falador.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val PARTY_PETE = 659

// Source: OSRS wiki, Transcript:Party Pete (standard dialogue).
fun Player.partyPeteDialogue(npc: NPC) {
    startConversation {
        npc(npc, HAPPY_TALKING, "Hi! I'm Party Pete. Welcome to the Party Room!")
        options {
            op("So what's this room for?") {
                player(CALM_TALK, "So what's this room for?")
                npc(npc, HAPPY_TALKING, "This room is for partying the night away!")
                player(CONFUSED, "How do you have a party in Gielinor?")
                npc(npc, HAPPY_TALKING, "Get a few mates round, get the beers in and have fun!")
                npc(npc, HAPPY_TALKING, "Some players organise parties so keep an eye open!")
                player(CHEERFUL, "Woop! Thanks Pete!")
            }
            op("What's the big lever over there for?") {
                player(CALM_TALK, "What's the big lever over there for?")
                npc(npc, HAPPY_TALKING, "Simple. With the lever you can do some fun stuff.")
                player(CALM_TALK, "What kind of stuff?")
                npc(npc, HAPPY_TALKING, "A balloon drop costs 1000 gold. For this you get 200 balloons dropped across the whole of the party room. You can then have fun popping the balloons! If there are items in the Party Drop Chest they will be inside")
                npc(npc, HAPPY_TALKING, "the balloons! For 500 gold you can summon the Party Room Knights who will dance for your delight.")
                npc(npc, LAUGH, "Their singing isn't a delight though!")
            }
            op("What's the gold chest for?") {
                player(CALM_TALK, "What's the gold chest for?")
                npc(npc, HAPPY_TALKING, "Any items that are in the chest will be dropped inside the balloons when you pull the lever!")
                player(CHEERFUL, "Cool! Sounds like a fun way to do a drop party!")
                npc(npc, HAPPY_TALKING, "Exactly!")
                npc(npc, CALM_TALK, "A word of warning though. Any items that you put into the chest can't be taken out again and it costs 1000 gold pieces for each balloon drop.")
            }
            op("Have you always been here in Falador?") {
                player(CALM_TALK, "Have you always been here in Falador?")
                npc(npc, CALM_TALK, "We used to be in Seers' Village, far to the west, but we had to move - the seers were complaining about the noise level, and the knights of Camelot got it into their heads that the Party Room knights were making fun of")
                npc(npc, CALM_TALK, "them.")
                npc(npc, HAPPY_TALKING, "We're doing well here, though. The people of Falador are happy we're here, and we've hardly ever had the White Knights telling us to keep the noise down.")
                npc(npc, CHEERFUL, "We're going to turn Falador into the party capital of Gielinor!")
            }
            op("I wanna party!") {
                player(CHEERFUL, "I wanna party!")
                npc(npc, HAPPY_TALKING, "I've won the Dance Trophy at the Kandarin Ball three years in a trot!")
                player(CHEERFUL, "Show me your moves Pete!")
            }
        }
    }
}

@ServerStartupEvent
fun mapPartyPete() {
    onNpcClick(PARTY_PETE, options = arrayOf("Talk-to")) { (player, npc) -> player.partyPeteDialogue(npc) }
}
