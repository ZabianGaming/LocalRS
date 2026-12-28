package com.rs.game.content.world.areas.seers_village.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val RASOLO = 1972

// Source: OSRS wiki, Transcript:Rasolo (before and after Desert Treasure).
// Layered: Desert Treasure is not implemented, so its quest branches and the replacement
// ring of visibility ("I lost that ring you gave me...") are left for when it is.
fun Player.rasoloDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isQuestComplete(Quest.DESERT_TREASURE))
            npc(npc, HAPPY_TALKING, "Many thanks for returning my heirloom to me, adventurer. Would you like to buy something?")
        else
            npc(npc, HAPPY_TALKING, "Greetings friend. I am Rasolo, the famous merchant. Would you care to see my wares?")
        options {
            op("Yes") {
                exec { ShopsHandler.openShop(player, "rasolo_the_wandering_merchant") }
            }
            op("No") {
                player(CALM_TALK, "No, not really.")
                npc(npc, CALM_TALK, "As you wish. I will travel wherever the business takes me.")
            }
        }
    }
}

@ServerStartupEvent
fun mapRasolo() {
    onNpcClick(RASOLO, options = arrayOf("Talk-to")) { (player, npc) -> player.rasoloDialogue(npc) }
}
