package com.rs.game.content.world.areas.zanaris.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val JUKAT = 564
private const val IRKSOL = 566

// Source: OSRS wiki, Transcript:Irksol (standard dialogue).
fun Player.irksolDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Selling ruby rings! The best deals on rings in over twenty four hundred planes of existence!")
        options {
            op("I'm interested in these deals.") {
                player(CALM_TALK, "I'm interested in these deals.")
                npc(npc, HAPPY_TALKING, "Aha! A connoisseur! Check out these beauties!")
                exec { ShopsHandler.openShop(player, "irksols_ruby_rings") }
            }
            op("No thanks, just browsing.") {
                player(CALM_TALK, "No thanks, just browsing.")
                npc(npc, CALM_TALK, "Fair enough.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Jukat (standard dialogue).
fun Player.jukatDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Dragon swords! Here, Dragon swords! Straight from Frenaskrae!")
        options {
            op("Yes please.") {
                player(HAPPY_TALKING, "Yes please!")
                exec { ShopsHandler.openShop(player, "jukats_dragonsword_shop") }
            }
            op("No thanks, I'm just browsing.") {
                player(CALM_TALK, "No thanks, I'm just browsing.")
            }
        }
    }
}

@ServerStartupEvent
fun mapZanarisMarket() {
    onNpcClick(IRKSOL, options = arrayOf("Talk-to")) { (player, npc) -> player.irksolDialogue(npc) }
    onNpcClick(JUKAT, options = arrayOf("Talk-to")) { (player, npc) -> player.jukatDialogue(npc) }
}
