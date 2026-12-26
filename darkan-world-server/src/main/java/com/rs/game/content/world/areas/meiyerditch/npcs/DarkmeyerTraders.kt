package com.rs.game.content.world.areas.meiyerditch.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val DARKMEYER_TRADER = 14164
private const val DARKMEYER_BLOOD_TRADER = 14165

// Source: RS3 wiki, Transcript:Darkmeyer trader (no OSRS page).
fun Player.darkmeyerTraderDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, ANGRY, "What do you want?")
        player(CALM_TALK, "What do you do here?")
        npc(npc, CALM_TALK, "I bring goods in from outside. Need anything?")
        options {
            op("What have you got?") {
                exec { ShopsHandler.openShop(player, "traders_goods") }
            }
            op("No, thanks.") {
                player(CALM_TALK, "No, thanks.")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Darkmeyer blood trader (no OSRS page).
fun Player.darkmeyerBloodTraderDialogue(npc: NPC) {
    startConversation {
        npc(npc, CALM_TALK, "What'll it be?")
        player(CONFUSED, "Excuse me?")
        npc(npc, CALM_TALK, "A, B, AB? What? I've got fresh; pungent; any temperature or maturity you like.")
        npc(npc, SECRETIVE, "Between you and me, I've even got some exclusive, quality non-Morytanian blood. Misthalin; know what I mean? Keep it between us, mind.")
        player(WORRIED, "I don't think I...")
        npc(npc, ANGRY, "Then stop wasting my time; I don't have all day.")
    }
}

@ServerStartupEvent
fun mapDarkmeyerTraders() {
    onNpcClick(DARKMEYER_TRADER, options = arrayOf("Talk-to")) { (player, npc) -> player.darkmeyerTraderDialogue(npc) }
    onNpcClick(DARKMEYER_BLOOD_TRADER, options = arrayOf("Talk-to")) { (player, npc) -> player.darkmeyerBloodTraderDialogue(npc) }
}
