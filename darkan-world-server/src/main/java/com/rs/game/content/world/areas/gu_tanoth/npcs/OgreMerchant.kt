package com.rs.game.content.world.areas.gu_tanoth.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val OGRE_MERCHANT = 874

// Source: OSRS wiki, Transcript:Ogre merchant (standard dialogue).
fun Player.ogreMerchantDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Does the little creature want to buy sumfin'?")
        options {
            op("Yes I do.") {
                player(CALM_TALK, "Yes I do.")
                npc(npc, HAPPY_TALKING, "Welcome to Grud's Herblore Stall.")
                exec { ShopsHandler.openShop(player, "gruds_herblore_stall") }
            }
            op("No I don't.") {
                player(CALM_TALK, "No, I don't.")
                npc(npc, CALM_TALK, "Suit yourself.")
            }
        }
    }
}

@ServerStartupEvent
fun mapOgreMerchant() {
    onNpcClick(OGRE_MERCHANT, options = arrayOf("Talk-to")) { (player, npc) -> player.ogreMerchantDialogue(npc) }
}
