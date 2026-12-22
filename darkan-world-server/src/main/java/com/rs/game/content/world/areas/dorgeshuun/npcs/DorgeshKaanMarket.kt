package com.rs.game.content.world.areas.dorgeshuun.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val RELDAK = 5780
private const val MILTOG = 5781
private const val LURGON = 5798

// Source: OSRS wiki, Transcript:Lurgon (standard dialogue).
// The food-selling options depend on the Dorgesh-Kaan gourmet market and council permission, which are not implemented.
fun Player.lurgonDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome, surface-dweller, to the Dorgesh-Kaan marketplace! Are you here to sell your exotic surface foods?")
        options {
            op("Are you selling anything?") {
                player(CALM_TALK, "Are you selling anything?")
                exec { ShopsHandler.openShop(player, "dorgesh-kaan_general_supplies") }
            }
            op("Goodbye.") {
                player(CALM_TALK, "Goodbye.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Miltog (standard dialogue).
fun Player.miltogDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Do you want to buy a lamp, surface-dweller?")
        options {
            op("Yes please.") {
                player(CALM_TALK, "Yes please.")
                exec { ShopsHandler.openShop(player, "miltogs_lamps") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
                npc(npc, CALM_TALK, "Suit yourself.")
            }
            op("Can you fill a lamp with oil please?") {
                player(CALM_TALK, "Can you fill a lamp with oil please?")
                npc(npc, CALM_TALK, "You can do that yourself! Just put some swamp tar in the lamp oil still here and then use the lamp on the still.")
            }
            op("How do the lamps around the city work?") {
                player(CONFUSED, "How do the lamps around the city work?")
                npc(npc, HAPPY_TALKING, "They work by our very own Dorgeshuun magic!")
                npc(npc, CALM_TALK, "Sometimes they don't work very well, though. The light orbs blow and they have to be replaced.")
                npc(npc, CALM_TALK, "If you ever see a lamp that's gone out, you can fix it by replacing the light orb. You can make new light orbs out of glass, and use a piece of wire on them to add the filament.")
                npc(npc, CALM_TALK, "There's a machine in the south of the city that makes the wire you need.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Reldak (standard dialogue).
fun Player.reldakDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Do you want to buy some leather armour?")
        options {
            op("Yes please.") {
                player(CALM_TALK, "Yes please.")
                exec { ShopsHandler.openShop(player, "reldaks_leather_armour") }
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
                npc(npc, HAPPY_TALKING, "Have a good day!")
            }
        }
    }
}

@ServerStartupEvent
fun mapDorgeshKaanMarket() {
    onNpcClick(LURGON, options = arrayOf("Talk-to")) { (player, npc) -> player.lurgonDialogue(npc) }
    onNpcClick(MILTOG, options = arrayOf("Talk-to")) { (player, npc) -> player.miltogDialogue(npc) }
    onNpcClick(RELDAK, options = arrayOf("Talk-to")) { (player, npc) -> player.reldakDialogue(npc) }
}
