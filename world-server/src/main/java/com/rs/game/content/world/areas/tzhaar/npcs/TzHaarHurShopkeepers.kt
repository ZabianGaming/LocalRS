package com.rs.game.content.world.areas.tzhaar.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private val TZHAAR_HUR_SHOPS = mapOf(
    2620 to "tzhaarhurtels_equipment_store",
    2622 to "tzhaarhurleks_ore_and_gem_store",
)

// Source: OSRS wiki, Transcript:TzHaar-Hur-Tel and Transcript:TzHaar-Hur-Lek (standard dialogue).
// Like the existing TzHaar dialogue (TzHaarMejKah), every player is addressed by the JalYt-Ket caste.
fun Player.tzhaarHurShopkeeperDialogue(npc: NPC) {
    val player = this
    val shop = TZHAAR_HUR_SHOPS[npc.id] ?: return
    val caste = "JalYt-Ket-$displayName"
    startConversation {
        npc(npc, CALM_TALK, "Can I help you $caste?")
        options {
            op("What do you have to trade?") {
                exec { ShopsHandler.openShop(player, shop) }
            }
            op("What did you call me?") {
                npc(npc, CONFUSED, "Are you not $caste?")
                player(CONFUSED, "What's a 'JalYt-Ket'?")
                npc(npc, CALM_TALK, "That what you are... you tough and strong no?")
                player(CALM_TALK, "Well yes I suppose I am...")
                npc(npc, HAPPY_TALKING, "Then you JalYt-Ket!")
                options {
                    op("What are you then?") {
                        player(CONFUSED, "What are you then?")
                        npc(npc, CALM_TALK, "Silly JalYt, I am TzHaar-Hur, one of the crafters for this city.")
                        npc(npc, CALM_TALK, "There are the wise TzHaar-Mej who guide us, the mighty TzHaar-Ket who guard us, and the swift TzHaar-Xil who hunt for our food.")
                    }
                    op("Thanks for explaining it.") {
                        player(CALM_TALK, "Thanks for explaining it.")
                    }
                    op("I guess so...") {
                        player(CALM_TALK, "I guess so...")
                        npc(npc, CALM_TALK, "Well then, no problems.")
                    }
                    op("No I'm not!") {
                        player(ANGRY, "No I'm not!")
                        npc(npc, LAUGH, "What ever you say, crazy JalYt!")
                    }
                }
            }
            op("No I'm fine thanks.") {
                player(CALM_TALK, "No I'm fine thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapTzHaarHurShopkeepers() {
    onNpcClick(*TZHAAR_HUR_SHOPS.keys.toTypedArray(), options = arrayOf("Talk-to")) { (player, npc) ->
        player.tzhaarHurShopkeeperDialogue(npc)
    }
}
