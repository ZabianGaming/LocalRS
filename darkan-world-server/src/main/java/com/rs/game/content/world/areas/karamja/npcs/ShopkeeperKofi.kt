package com.rs.game.content.world.areas.karamja.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val SHOPKEEPER_KOFI = 11674

// Source: RS3 wiki, Transcript:Shopkeeper Kofi (no OSRS page; before and after A Void Dance).
fun Player.shopkeeperKofiDialogue(npc: NPC) {
    val player = this
    val helped = isQuestComplete(Quest.A_VOID_DANCE)
    startConversation {
        if (helped)
            npc(npc, HAPPY_TALKING, "Thanks for helping me out, friend. What can I do for you?")
        else
            npc(npc, CALM_TALK, "Can I help you at all?")
        label("kofiOps")
        options {
            op("What are you selling?") {
                exec { ShopsHandler.openShop(player, "karamja_general_store") }
            }
            op("How should I use your shop?") {
                npc(npc, HAPPY_TALKING, "I'm glad you ask! You can buy as many of the items stocked as you wish. You can also sell most items to the shop.")
                goto("kofiOps")
            }
            if (helped)
                op("Nothing, thanks.") { player(CALM_TALK, "Nothing, thanks.") }
            else
                op("No, thanks.")
        }
    }
}

@ServerStartupEvent
fun mapShopkeeperKofi() {
    onNpcClick(SHOPKEEPER_KOFI, options = arrayOf("Talk-to")) { (player, npc) -> player.shopkeeperKofiDialogue(npc) }
}
