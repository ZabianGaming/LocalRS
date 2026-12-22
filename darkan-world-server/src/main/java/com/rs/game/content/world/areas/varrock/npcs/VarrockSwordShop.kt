package com.rs.game.content.world.areas.varrock.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val SWORD_SHOP_KEEPER = 551
private const val SWORD_SHOP_ASSISTANT = 552

// Source: OSRS wiki, Transcript:Shop keeper (Varrock Swordshop) and Transcript:Shop assistant (Varrock Swordshop).
// Both share the standard dialogue; the Adventure Path voucher branches are OSRS-only.
fun Player.varrockSwordShopDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hello, bold adventurer! Can I interest you in some swords?")
        options {
            op("Yes, please!") {
                exec { ShopsHandler.openShop(player, "varrock_sword_shop") }
            }
            op("No, I'm okay for swords right now.") {
                player(CALM_TALK, "No, I'm okay for swords right now.")
                npc(npc, CALM_TALK, "Come back if you need any.")
            }
        }
    }
}

@ServerStartupEvent
fun mapVarrockSwordShop() {
    onNpcClick(SWORD_SHOP_KEEPER, SWORD_SHOP_ASSISTANT, options = arrayOf("Talk-to")) { (player, npc) ->
        player.varrockSwordShopDialogue(npc)
    }
}
