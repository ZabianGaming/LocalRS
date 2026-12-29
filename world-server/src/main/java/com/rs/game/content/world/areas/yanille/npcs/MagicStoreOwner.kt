package com.rs.game.content.world.areas.yanille.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val MAGIC_STORE_OWNER = 461

// Source: RS3 wiki, Transcript:Magic Store owner (no OSRS transcript).
fun Player.magicStoreOwnerDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Welcome to the Magic Guild Store. Would you like to buy some magic supplies?")
        options {
            op("Yes please.") {
                player(CALM_TALK, "Yes please.")
                exec { ShopsHandler.openShop(player, "magic_guild_store_runes") }
            }
            op("No thank you.") {
                player(CALM_TALK, "No thank you.")
            }
        }
    }
}

@ServerStartupEvent
fun mapMagicStoreOwner() {
    onNpcClick(MAGIC_STORE_OWNER, options = arrayOf("Talk-to")) { (player, npc) -> player.magicStoreOwnerDialogue(npc) }
}
