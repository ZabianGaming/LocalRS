package com.rs.game.content.world.areas.wilderness.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val FAT_TONY = 596

// Source: OSRS wiki, Transcript:Fat Tony (standard dialogue).
fun Player.fatTonyDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, FRUSTRATED, "Go away I'm very busy!")
        options {
            op("Sorry to disturb you.") {
                player(CALM_TALK, "Sorry to disturb you.")
            }
            op("What are you busy doing?") {
                player(CONFUSED, "What are you busy doing?")
                npc(npc, CALM_TALK, "I'm cooking pizzas for the people in this camp.")
                npc(npc, FRUSTRATED, "Not that these louts appreciate my gourmet cooking!")
                label("busyOps")
                options {
                    op("So what is a gourmet chef doing cooking for bandits?") {
                        player(CONFUSED, "So what is a gourmet chef doing cooking for bandits?")
                        npc(npc, ANGRY, "Well I'm an outlaw. I was accused of giving the king food poisoning! The thought of it! I think he just drank too much wine that night.")
                        npc(npc, CALM_TALK, "I had to flee the kingdom of Misthalin! The bandits give me refuge here as long as I cook for them.")
                        goto("busyOps")
                    }
                    op("Can I have some pizza too?") {
                        player(HAPPY_TALKING, "Can I have some pizza too?")
                        npc(npc, SKEPTICAL, "Well this pizza is really meant to be for the bandits. I guess I could sell you some pizza bases though")
                        options {
                            op("Yes, Okay.") {
                                player(CALM_TALK, "Yes, Okay.")
                                exec { ShopsHandler.openShop(player, "tonys_pizza_bases") }
                            }
                            op("Oh if I have to pay I don't want any.") {
                                player(CALM_TALK, "Oh if I have to pay I don't want any.")
                            }
                        }
                    }
                    op("Okay, I'll leave you to it.") {
                        player(CALM_TALK, "Okay, I'll leave you to it.")
                    }
                }
            }
            op("Have you anything to sell?") {
                player(CALM_TALK, "Have you anything to sell?")
                npc(npc, CALM_TALK, "Well I guess I can sell you some half made pizzas.")
                exec { ShopsHandler.openShop(player, "tonys_pizza_bases") }
            }
        }
    }
}

@ServerStartupEvent
fun mapFatTony() {
    onNpcClick(FAT_TONY, options = arrayOf("Talk-to")) { (player, npc) -> player.fatTonyDialogue(npc) }
}
