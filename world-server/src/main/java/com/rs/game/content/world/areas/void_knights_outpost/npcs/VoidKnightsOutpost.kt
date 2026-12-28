package com.rs.game.content.world.areas.void_knights_outpost.npcs

import com.rs.engine.dialogue.Dialogue
import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private val SQUIRE_SHOPS = mapOf(
    3796 to "void_knight_archery_store",
    3798 to "void_knight_magic_store",
    3799 to "void_knight_general_store",
)

// Source: OSRS wiki, Transcript:Squire (Void Knights general store / magic shop / ranged shop).
fun Player.voidSquireShopDialogue(npc: NPC) {
    val player = this
    val shop = SQUIRE_SHOPS[npc.id] ?: return
    startConversation {
        npc(npc, CALM_TALK, "Hi, how can I help you?")
        options {
            op("What do you have for sale?") {
                exec { ShopsHandler.openShop(player, shop) }
            }
            op("I'm fine thanks.") {
                player(CALM_TALK, "I'm fine thanks.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Void Knight (standard dialogue). The Exchange option belongs to Pest Control.
fun Player.voidKnightDialogue(npc: NPC) {
    val stages = mutableMapOf<String, Dialogue>()
    DialogueBuilder(stages).apply {
        label("voidHelp")
        player(CALM_TALK, "How can I help?")
        npc(npc, CALM_TALK, "We send launchers from our outpost to the nearby islands. If you go and wait in the lander there that'd really help.")
    }.build()
    DialogueBuilder(stages).apply {
        label("voidProblem")
        options {
            op("How can I help?") { goto("voidHelp") }
            op("Sorry, but I can't.") { player(CALM_TALK, "Sorry, but I can't.") }
        }
    }.build()
    DialogueBuilder(stages).apply {
        label("voidWork")
        player(CALM_TALK, "What kind of work?")
        npc(npc, CALM_TALK, "Ah well you see we try to keep Gielinor as Guthix intended, it's very challenging. Actually we've been having some problems recently, maybe you could help us?")
        options {
            op("Yeah ok, what's the problem?") {
                player(CALM_TALK, "Yeah ok, what's the problem?")
                npc(npc, CALM_TALK, "Well the order has become quite diminished over the years, it's a very long process to learn the skills of a Void Knight. Recently there have been breaches into our realm from somewhere else, and strange creatures")
                npc(npc, CALM_TALK, "have been pouring through. We can't let that happen, and we'd be very grateful if you'd help us.")
                goto("voidProblem")
            }
            op("What's 'Gielinor'?") { goto("voidGielinor") }
            op("I'd rather not, sorry.") { player(CALM_TALK, "I'd rather not, sorry.") }
        }
    }.build()
    DialogueBuilder(stages).apply {
        label("voidGielinor")
        player(CONFUSED, "What's 'Gielinor'?")
        npc(npc, CALM_TALK, "It is the name that Guthix gave to this world, so we honour him with its use.")
    }.build()
    startConversation(DialogueBuilder(stages).apply {
        npc(npc, CALM_TALK, "Hi, how can I help you?")
        options {
            op("Who are you?") {
                player(CALM_TALK, "Who are you?")
                npc(npc, CALM_TALK, "I'm a Void Knight, one of the order of Guthix. We are warriors of balance who do Guthix's work here in Gielinor.")
                options {
                    op("Wow, can I join?") {
                        player(AMAZED, "Wow, can I join?")
                        npc(npc, CALM_TALK, "Entry is strictly invite only, however we do need help continuing Guthix's work.")
                        options {
                            op("What kind of work?") { goto("voidWork") }
                            op("Good luck with that.") { player(CALM_TALK, "Good luck with that.") }
                        }
                    }
                    op("What kind of work?") { goto("voidWork") }
                    op("What's 'Gielinor'?") { goto("voidGielinor") }
                    op("Uh huh, sure.") { player(SKEPTICAL, "Uh huh, sure.") }
                }
            }
            op("What is this place?") {
                player(CALM_TALK, "What is this place?")
                npc(npc, CALM_TALK, "This is our outpost. From here we send launches out to the nearby islands to beat back the invaders.")
                options {
                    op("What invaders?") {
                        player(CONFUSED, "What invaders?")
                        npc(npc, CALM_TALK, "Recently there have been breaches into our realm from somewhere else, and strange creatures have been pouring through. We can't let that happen, and we'd be very grateful if you'd help us.")
                        goto("voidProblem")
                    }
                    op("How can I help?") { goto("voidHelp") }
                    op("Good luck with that.") { player(CALM_TALK, "Good luck with that.") }
                }
            }
            op("I'm fine thanks.") {
                player(CALM_TALK, "I'm fine thanks.")
            }
        }
    }.build())
}

@ServerStartupEvent
fun mapVoidKnightsOutpost() {
    onNpcClick(*SQUIRE_SHOPS.keys.toTypedArray(), options = arrayOf("Talk-to")) { (player, npc) -> player.voidSquireShopDialogue(npc) }
    // Registered by name, like their Exchange option in CommendationExchange.kt: an id-keyed handler would hide it.
    onNpcClick("Void Knight", options = arrayOf("Talk-to")) { (player, npc) -> player.voidKnightDialogue(npc) }
}
