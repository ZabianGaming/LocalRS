package com.rs.game.content.world.areas.canifis.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val RUFUS = 1038

// Source: OSRS wiki, Transcript:Rufus (standard dialogue).
fun Player.rufusDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(HAPPY_TALKING, "Hi!")
        npc(npc, HAPPY_TALKING, "Grrreetings frrriend! Welcome to my worrrld famous food emporrrium! All my meats are so frrresh you'd swear you killed them yourrrself!")
        options {
            op("Why do you only sell meats?") {
                player(CONFUSED, "Why do you only sell meats?")
                npc(npc, CONFUSED, "What? Why, what else would you want to eat? What kind of lycanthrrrope are you anyway?")
                player(CALM_TALK, "...A vegetarian one?")
                npc(npc, CONFUSED, "Vegetarrrian...?")
                player(CALM_TALK, "Never mind.")
            }
            op("Do you sell cooked food?") {
                player(CALM_TALK, "Do you sell cooked food?")
                npc(npc, SKEPTICAL, "Cooked food? Who would want that? You lose all the flavourrr of the meat when you can't taste the blood!")
            }
            op("Can I buy some food?") {
                player(CALM_TALK, "Can I buy some food?")
                npc(npc, HAPPY_TALKING, "Cerrrtainly!")
                exec { ShopsHandler.openShop(player, "rufuss_meat_emporium") }
            }
        }
    }
}

@ServerStartupEvent
fun mapRufus() {
    onNpcClick(RUFUS, options = arrayOf("Talk-to")) { (player, npc) -> player.rufusDialogue(npc) }
}
