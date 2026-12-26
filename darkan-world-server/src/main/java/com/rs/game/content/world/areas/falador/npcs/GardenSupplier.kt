package com.rs.game.content.world.areas.falador.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val GARDEN_SUPPLIER = 4251

// Source: OSRS wiki, Transcript:Garden supplier (standard dialogue).
fun Player.gardenSupplierDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Do you want to buy some garden plants?")
        label("gardenOps")
        options {
            op("Yes please!") {
                player(HAPPY_TALKING, "Yes please!")
                exec { ShopsHandler.openShop(player, "garden_centre") }
            }
            op("What are these plants for?") {
                player(CONFUSED, "What are these plants for?")
                npc(npc, CALM_TALK, "For planting in your house's garden, of course!")
                player(CONFUSED, "How do I do that?")
                npc(npc, CALM_TALK, "The same way you make furniture. You'll find plant hotspots in your garden and you just need to have one of my bagged saplings with you when you build at them.")
                player(CALM_TALK, "Ah, I see.")
                npc(npc, HAPPY_TALKING, "So do you want to look at my stock?")
                goto("gardenOps")
            }
            op("No thanks") {
                player(CALM_TALK, "No thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapGardenSupplier() {
    onNpcClick(GARDEN_SUPPLIER, options = arrayOf("Talk-to")) { (player, npc) -> player.gardenSupplierDialogue(npc) }
}
