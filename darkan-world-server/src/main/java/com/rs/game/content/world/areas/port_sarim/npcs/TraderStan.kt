package com.rs.game.content.world.areas.port_sarim.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.content.transportation.TravelMethods
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val TRADER_STAN = 4650

// Source: OSRS wiki, Transcript:Trader Stan (standard dialogue).
// Merchant's paint is OSRS-only; the charter map handles destinations and fares itself.
fun Player.traderStanDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you?")
        options {
            op("Yes, who are you?") {
                player(CALM_TALK, "Yes, who are you?")
                npc(npc, HAPPY_TALKING, "Why, I'm Trader Stan, owner and operator of the largest fleet of trading ships and chartered vessels to ever sail the seas!")
                npc(npc, CALM_TALK, "If you want to get to a port in a hurry, then you can charter one of my ships to take you there, if the price is right...")
                player(CALM_TALK, "So, where exactly can I go with your ships?")
                npc(npc, HAPPY_TALKING, "We run ships all over the place. Port Sarim, Catherby, Brimhaven, Musa Point and Port Khazard are just a few of our many destinations!")
                player(CALM_TALK, "If you visit a lot of ports, I take it you have some exotic stuff to trade?")
                npc(npc, HAPPY_TALKING, "We certainly do! My crew and I have access to items bought and sold from around the world. Would you like to take a look? Or would you like to charter a ship?")
                options {
                    op("Yes, let's see what you're trading.") {
                        player(HAPPY_TALKING, "Yes, let's see what you're trading.")
                        exec { ShopsHandler.openShop(player, "trader_stans_trading_post") }
                    }
                    op("Yes, I would like to charter a ship.") {
                        goto("charter")
                    }
                    op("No thanks.") {
                        player(CALM_TALK, "No thanks.")
                    }
                }
            }
            op("Yes, I would like to charter a ship.") {
                label("charter")
                player(CALM_TALK, "Yes, I would like to charter a ship.")
                npc(npc, CALM_TALK, if (player.appearance.isMale) "Certainly, sir. Where would you like to go?" else "Certainly, madam. Where would you like to go?")
                exec { TravelMethods.openCharterInterface(player) }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapTraderStan() {
    // The cache spells this option "Talk-To".
    onNpcClick(TRADER_STAN, options = arrayOf("Talk-To")) { (player, npc) -> player.traderStanDialogue(npc) }
}
