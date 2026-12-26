package com.rs.game.content.world.areas.lunar_isle.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val MELANA_MOONLANDER = 4516
private const val RIMAE_SIRSALIS = 4518

// Source: OSRS wiki, Transcript:Melana Moonlander (standard dialogue).
fun Player.melanaMoonlanderDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CALM_TALK, "Hello there.")
        npc(npc, CALM_TALK, "Hi. Welcome to the general store. How might I help you?")
        options {
            op("What can you sell me?") {
                player(CALM_TALK, "What can you sell me?")
                exec { ShopsHandler.openShop(player, "moon_clan_general_store") }
            }
            op("I have a question...") {
                player(CALM_TALK, "I have a question...")
                npc(npc, CALM_TALK, "About magic of course.")
                player(CONFUSED, "Sorry?")
                npc(npc, CALM_TALK, "I said about magic of course. You know, in response to your question.")
                player(CONFUSED, "But I didn't ask anything yet.")
                npc(npc, CALM_TALK, "Yes, but you were thinking of asking me how I was floating.")
                player(AMAZED, "That's true!")
                player(AMAZED, "How could you possibly know that?")
                npc(npc, CALM_TALK, "Don't you realise we can read your mind.")
                player(CONFUSED, "Oh, of course. How do you manage to do that?")
                npc(npc, CALM_TALK, "It's quite simple, everyone has a resonance that is responded to by the moon. This resonance changes depending on what we are thinking. You can tune yourself in to listen to this resonance with practice - it's")
                npc(npc, CALM_TALK, "a life long quest for the members of the Moon Clan, but its especially easy to read with outsiders like yourself, as you are far louder and unguarded.")
                player(NERVOUS, "I see. I best be careful with what I think of then.")
                player(NERVOUS, "...")
                player(NERVOUS, "...")
                npc(npc, ANGRY, "That's disgusting!")
                player(SAD_MILD, "Sorry.")
            }
            op("I'm good thanks, bye.") {
                player(CALM_TALK, "I'm good thanks, bye.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Rimae Sirsalis (standard dialogue).
fun Player.rimaeSirsalisDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CALM_TALK, "Hello there.")
        npc(npc, CALM_TALK, "Welcome to the clothes store. How might I help you?")
        options {
            op("What can you sell me?") {
                exec { ShopsHandler.openShop(player, "moon_clan_fine_clothes") }
            }
            op("It's a very interesting island you have here.") {
                player(CALM_TALK, "It's a very interesting island you have here.")
                npc(npc, HAPPY_TALKING, "Why thank you. It's been our haven for a great many generations.")
                player(CALM_TALK, "Everything seems to have a magical feel to it.")
                npc(npc, CALM_TALK, "Of course. We integrate magic into all areas of our lives. It is a part of everyone, so why deny it? It's best to make the most of this innate gift we have all been given.")
                player(CALM_TALK, "What sort of things do you use your magic for?")
                npc(npc, CALM_TALK, "Take a look around. We use it in our day to day lives, from making a cup of tea, to travelling around the island. You see our ancestors were the ones that found the first rune essence and put it to use! The various")
                npc(npc, CALM_TALK, "factions were eventually created, with people having different ideas on how the essence should be used (or not in some cases!)")
                player(CALM_TALK, "What has kept you so secluded on this island?")
                npc(npc, CALM_TALK, "It may be a bit beyond you, but although magic comes from within, we are all very strongly linked to the moon and the effects it has on us cannot be denied!")
                player(CONFUSED, "It can't?")
                npc(npc, CALM_TALK, "Of course not. This very island has a great link to our moon, which helps us understand ourselves - especially our dreams, which is the path to understanding magic.")
                player(SKEPTICAL, "I think I will just have to take your word on that.")
            }
            op("I'm good thanks, bye.") {
                player(CALM_TALK, "I'm good thanks, bye.")
            }
        }
    }
}

@ServerStartupEvent
fun mapMoonClanShopkeepers() {
    onNpcClick(MELANA_MOONLANDER, options = arrayOf("Talk-to")) { (player, npc) -> player.melanaMoonlanderDialogue(npc) }
    onNpcClick(RIMAE_SIRSALIS, options = arrayOf("Talk-to")) { (player, npc) -> player.rimaeSirsalisDialogue(npc) }
}
