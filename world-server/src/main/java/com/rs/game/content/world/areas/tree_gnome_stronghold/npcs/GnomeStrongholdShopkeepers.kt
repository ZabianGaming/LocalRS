package com.rs.game.content.world.areas.tree_gnome_stronghold.npcs

import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val ROMETTI = 601
private const val GULLUCK = 602
private const val GNOME_WAITER = 851

// Source: OSRS wiki, Transcript:Gnome Waiter (standard dialogue).
// The "sell some dishes" option only appears while carrying gnome food made for the restaurant, and is omitted.
fun Player.gnomeWaiterDialogue(npc: NPC) {
    val player = this
    val title = if (appearance.isMale) "sir" else "madam"
    startConversation {
        player(CALM_TALK, "Hello.")
        npc(npc, HAPPY_TALKING, "Hello $title, can I tempt you with any of the dishes on our new menu?")
        options {
            op("I'll take a look.") {
                player(CALM_TALK, "I'll take a look.")
                npc(npc, CALM_TALK, "I hope you like what you see. Although all these premade dishes are good to eat - they were made by the last human assistant chef. He wasn't up to Chef's exacting standards - and you may find that they will")
                npc(npc, CALM_TALK, "not be accepted by some people as the 'real' thing.")
                openShop(player, "giannes_resturant")
            }
            op("Not really.") {
                player(CALM_TALK, "Not really.")
                npc(npc, CALM_TALK, "That's your choice $title, enjoy your stay.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Gulluck (standard dialogue).
fun Player.gulluckDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CALM_TALK, "Hello.")
        npc(npc, HAPPY_TALKING, "Good day brave adventurer! Could I interest you in my fine selection of weapons?")
        options {
            op("I'll take a look.") {
                player(CALM_TALK, "I'll take a look.")
                openShop(player, "gulluck_and_sons")
            }
            op("No thanks.") {
                player(CALM_TALK, "No thanks.")
                npc(npc, ANGRY, "Grrrr!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Rometti (standard dialogue).
fun Player.romettiDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CALM_TALK, "Hello.")
        npc(npc, HAPPY_TALKING, "Hello traveller. Have a look at my latest range of gnome fashion. Rometti is the ultimate label in gnome high society.")
        player(SKEPTICAL, "Really.")
        npc(npc, HAPPY_TALKING, "Pastels are all the rage this season.")
        options {
            op("I've no time for fashion.") {
                player(CALM_TALK, "I've no time for fashion.")
                npc(npc, SKEPTICAL, "Hmm... I did wonder.")
            }
            op("OK then, let's have a look.") {
                player(CALM_TALK, "OK then, let's have a look.")
                openShop(player, "romettis_fine_fashions")
            }
        }
    }
}

private fun DialogueBuilder.openShop(player: Player, shopKey: String) = exec { ShopsHandler.openShop(player, shopKey) }

@ServerStartupEvent
fun mapGnomeStrongholdShopkeepers() {
    onNpcClick(GNOME_WAITER, options = arrayOf("Talk-to")) { (player, npc) -> player.gnomeWaiterDialogue(npc) }
    onNpcClick(GULLUCK, options = arrayOf("Talk-to")) { (player, npc) -> player.gulluckDialogue(npc) }
    onNpcClick(ROMETTI, options = arrayOf("Talk-to")) { (player, npc) -> player.romettiDialogue(npc) }
}
