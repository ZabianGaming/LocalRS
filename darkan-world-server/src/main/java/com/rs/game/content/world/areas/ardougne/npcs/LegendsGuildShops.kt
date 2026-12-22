package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val FIONELLA = 932
private const val SIEGFRIED_ERKLE = 933

// Source: OSRS wiki, Transcript:Fionella (standard dialogue).
fun Player.fionellaDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you at all?")
        options {
            op("Yes please. What are you selling?") {
                player(CALM_TALK, "Yes please. What are you selling?")
                npc(npc, CALM_TALK, "Take a look.")
                exec { ShopsHandler.openShop(player, "legends_guild_general_store") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Siegfried Erkle (standard dialogue).
fun Player.siegfriedErkleDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hello there and welcome to the shop of useful items. Can I help you at all?")
        label("siegfriedOps")
        options {
            op("What are you selling?") {
                player(CALM_TALK, "What are you selling?")
                npc(npc, CALM_TALK, "Take a look.")
                exec { ShopsHandler.openShop(player, "legends_guild_shop_of_useful_items") }
            }
            op("Do you sell Silverlight?") {
                player(CALM_TALK, "Do you sell Silverlight?")
                npc(npc, CALM_TALK, "Silverlight? No, Sir Prysin of Varrock explained that that was a unique sword and told us to stop selling it. If you want Silverlight, but don't have it, you should speak to him.")
                npc(npc, CALM_TALK, "So would you like to see what else I have?")
                goto("siegfriedOps")
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
                npc(npc, CALM_TALK, "Okay. Well, if you change your mind, do pop back.")
            }
        }
    }
}

@ServerStartupEvent
fun mapLegendsGuildShops() {
    onNpcClick(FIONELLA, options = arrayOf("Talk-to")) { (player, npc) -> player.fionellaDialogue(npc) }
    onNpcClick(SIEGFRIED_ERKLE, options = arrayOf("Talk-to")) { (player, npc) -> player.siegfriedErkleDialogue(npc) }
}
