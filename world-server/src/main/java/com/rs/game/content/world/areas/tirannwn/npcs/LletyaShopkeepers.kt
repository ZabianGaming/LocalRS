package com.rs.game.content.world.areas.tirannwn.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val EUDAV = 2352
private const val ORONWEN = 2353
private const val DALLDAV = 2356

// Source: OSRS wiki, Transcript:Dalldav (standard dialogue).
fun Player.dalldavDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you at all?")
        options {
            op("Yes please. What are you selling?") {
                exec { ShopsHandler.openShop(player, "lletya_archery_shop") }
            }
            op("Why do you sell this stuff?") {
                player(CONFUSED, "Why do you sell this stuff? The Crystal Bow is so much better.")
                npc(npc, CALM_TALK, "We keep all these old toys to train our children with, but if people will part with coins for them, then they are theirs!")
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Eudav (standard dialogue).
fun Player.eudavDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you at all?")
        options {
            op("Yes please. What are you selling?") {
                exec { ShopsHandler.openShop(player, "lletya_general_store") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Oronwen (standard dialogue).
fun Player.oronwenDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Hello, can I help?")
        options {
            op("Yes please. What are you selling?") {
                player(CALM_TALK, "Yes please. What are you selling?")
                exec { ShopsHandler.openShop(player, "lletya_seamstress") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapLletyaShopkeepers() {
    onNpcClick(DALLDAV, options = arrayOf("Talk-to")) { (player, npc) -> player.dalldavDialogue(npc) }
    onNpcClick(EUDAV, options = arrayOf("Talk-to")) { (player, npc) -> player.eudavDialogue(npc) }
    onNpcClick(ORONWEN, options = arrayOf("Talk-to")) { (player, npc) -> player.oronwenDialogue(npc) }
}
