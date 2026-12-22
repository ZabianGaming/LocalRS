package com.rs.game.content.world.areas.zanaris.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val FAIRY_SHOPKEEPER = 534
private const val FAIRY_SHOP_ASSISTANT = 535
private const val ZANARIS_GENERAL_STORE = "zanaris_general_store"

// Source: RS3 wiki, Transcript:Fairy shopkeeper (no OSRS transcript).
fun Player.fairyShopkeeperDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you at all?")
        label("fairyShopOps")
        options {
            op("Yes, please. What are you selling?") {
                exec { ShopsHandler.openShop(player, ZANARIS_GENERAL_STORE) }
            }
            op("How should I use your shop?") {
                npc(npc, HAPPY_TALKING, "I'm glad you ask! You can buy as many of the items stocked as you wish. You can also sell most items to the shop.")
                goto("fairyShopOps")
            }
            op("No, thanks.")
        }
    }
}

// Source: OSRS wiki, Transcript:Fairy shop assistant (standard dialogue).
fun Player.fairyShopAssistantDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you at all?")
        options {
            op("Yes please. What are you selling?") {
                exec { ShopsHandler.openShop(player, ZANARIS_GENERAL_STORE) }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapZanarisGeneralStore() {
    onNpcClick(FAIRY_SHOPKEEPER, options = arrayOf("Talk-to")) { (player, npc) -> player.fairyShopkeeperDialogue(npc) }
    onNpcClick(FAIRY_SHOP_ASSISTANT, options = arrayOf("Talk-to")) { (player, npc) -> player.fairyShopAssistantDialogue(npc) }
}
