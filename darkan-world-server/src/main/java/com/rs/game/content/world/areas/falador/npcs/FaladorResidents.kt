package com.rs.game.content.world.areas.falador.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val MEGAN = 661
private const val LUCY = 662
private const val APPRENTICE_WORKMAN = 3235
private const val WORKMAN = 3236
private const val BEER = 1917
private const val BEER_PRICE = 2

// Source: OSRS wiki, Transcript:Workman (standard dialogue).
fun Player.workmanDialogue(npc: NPC) {
    startConversation {
        player(HAPPY_TALKING, "Hiya.")
        npc(npc, ANGRY, "What do you want? I've got work to do!")
        player(CALM_TALK, "Can you teach me anything?")
        npc(npc, ANGRY, "No - I've got one lousy apprentice already, and that's quite enough hassle! Go away!")
    }
}

// Source: OSRS wiki, Transcript:Apprentice workman (standard dialogue).
fun Player.apprenticeWorkmanDialogue(npc: NPC) {
    startConversation {
        player(HAPPY_TALKING, "Hiya.")
        npc(npc, CALM_TALK, "Sorry, I haven't got time to chat. We've only just finished a collossal order of furniture for the Varrock area, and already there's more work coming in.")
        player(CONFUSED, "Varrock?")
        npc(npc, CALM_TALK, "Yeah, the Council's had it redecorated.")
        npc(WORKMAN, ANGRY, "- Oi - stop gabbing and get that chair finished!")
        npc(npc, WORRIED, "You'd better let me get on with my work.")
        player(CALM_TALK, "Ok, bye.")
    }
}

// Source: OSRS wiki, Transcript:Megan (standard dialogue). The shared dance emote is omitted.
fun Player.meganDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hi! I'm Megan. Welcome to the Party Room!")
        options {
            op("One beer please Megan!") {
                player(HAPPY_TALKING, "One beer please Megan!")
                npc(npc, HAPPY_TALKING, "Coming right up! That's two gold please.")
                if (player.inventory.hasCoins(BEER_PRICE))
                    item(BEER, "Megan has given you a beer.") {
                        if (player.inventory.hasCoins(BEER_PRICE)) {
                            player.inventory.removeCoins(BEER_PRICE)
                            player.inventory.addItem(BEER, 1)
                        }
                    }
                else
                    player(SAD_MILD, "I'm sorry but I don't have enough money!")
            }
            op("Can you dance, Megan?") {
                player(HAPPY_TALKING, "Can you dance, Megan?")
                npc(npc, AMAZED, "Can I dance?!")
                npc(npc, AMAZED, "CAN I dance?!!")
                player(CHEERFUL, "Dance with me Megan!")
            }
            op("Do you have any news?") {
                player(CALM_TALK, "Do you have any news?")
                npc(npc, CALM_TALK, "Not at the moment. I've heard that the known world is expanding as new places are discovered.")
                npc(npc, HAPPY_TALKING, "These are exciting times indeed!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Lucy (standard dialogue).
fun Player.lucyDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hi! I'm Lucy. Welcome to the Party Room!")
        player(HAPPY_TALKING, "One beer please Lucy!")
        npc(npc, HAPPY_TALKING, "Coming right up! That's two gold please.")
        if (player.inventory.hasCoins(BEER_PRICE))
            item(BEER, "Lucy has given you a beer.") {
                if (player.inventory.hasCoins(BEER_PRICE)) {
                    player.inventory.removeCoins(BEER_PRICE)
                    player.inventory.addItem(BEER, 1)
                }
            }
        else
            player(SAD_MILD, "I'm sorry but I don't have enough money!")
    }
}

@ServerStartupEvent
fun mapFaladorResidents() {
    onNpcClick(LUCY, options = arrayOf("Talk-to")) { (player, npc) -> player.lucyDialogue(npc) }
    onNpcClick(WORKMAN, options = arrayOf("Talk-to")) { (player, npc) -> player.workmanDialogue(npc) }
    onNpcClick(APPRENTICE_WORKMAN, options = arrayOf("Talk-to")) { (player, npc) -> player.apprenticeWorkmanDialogue(npc) }
    onNpcClick(MEGAN, options = arrayOf("Talk-to")) { (player, npc) -> player.meganDialogue(npc) }
}
