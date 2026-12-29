package com.rs.game.content.world.areas.varrock.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val TRAMP = 11

// Source: OSRS wiki, Transcript:Tramp (standard dialogue).
fun Player.trampDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, SAD_MILD, "Got any spare change, mate?")
        if (player.inventory.hasCoins(1)) {
            options {
                op("Yes, I can spare a little money.") {
                    player(CALM_TALK, "Yes, I can spare a little money.")
                    npc(npc, HAPPY_TALKING, "Thanks, mate!") {
                        if (player.inventory.hasCoins(1))
                            player.inventory.removeCoins(1)
                    }
                }
                op("Sorry, you'll have to earn it yourself, just like I did.") {
                    player(SKEPTICAL, "Sorry, you'll have to earn it yourself, just like I did.")
                    npc(npc, SAD_MILD, "Please yourself.")
                }
            }
        } else {
            player(CALM_TALK, "I haven't got any.")
            npc(npc, SKEPTICAL, "Yeah, right, they all say that.")
        }
    }
}

@ServerStartupEvent
fun mapTramp() {
    onNpcClick(TRAMP, options = arrayOf("Talk-to")) { (player, npc) -> player.trampDialogue(npc) }
}
