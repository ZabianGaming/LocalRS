package com.rs.game.content.world.areas.tree_gnome_village.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val BOLKOY = 471

// Source: OSRS wiki, Transcript:Bolkoy (before and after Tree Gnome Village).
fun Player.bolkoyDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CALM_TALK, "Hello there.")
        if (player.isQuestComplete(Quest.TREE_GNOME_VILLAGE)) {
            npc(npc, HAPPY_TALKING, "Welcome, welcome. It's good to see you again. The village is much safer now you have returned the orbs.")
            npc(npc, HAPPY_TALKING, "By the way, I'm the village shop keeper. Would you like to buy something?")
        } else {
            npc(npc, CALM_TALK, "Hello stranger, new to these parts?")
            npc(npc, CALM_TALK, "I'm Bolkoy by the way. I'm the village shopkeeper. Would you like to buy something?")
        }
        options {
            op("What have you got?") {
                player(CALM_TALK, "What have you got?")
                npc(npc, CALM_TALK, "Take a look.")
                exec { ShopsHandler.openShop(player, "bolkoys_village_shop") }
            }
            op("No thank you.") {
                player(CALM_TALK, "No thank you.")
                npc(npc, CALM_TALK, "Ok, maybe later.")
            }
        }
    }
}

@ServerStartupEvent
fun mapBolkoy() {
    onNpcClick(BOLKOY, options = arrayOf("Talk-to")) { (player, npc) -> player.bolkoyDialogue(npc) }
}
