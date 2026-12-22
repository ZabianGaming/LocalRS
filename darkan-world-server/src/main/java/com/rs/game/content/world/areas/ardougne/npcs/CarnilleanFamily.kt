package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val CERIL_CARNILLEAN = 885
private const val HENRYETA_CARNILLEAN = 889

// Source: OSRS wiki, Transcript:Ceril Carnillean and Transcript:Henryeta Carnillean.
// Layered: Hazeel Cult is not implemented, so the quest itself and the Hazeel side's dialogue are left out.
// After the quest, the Carnillean side's dialogue is used.
fun Player.cerilCarnilleanDialogue(npc: NPC) {
    if (!isQuestComplete(Quest.HAZEEL_CULT)) {
        sendMessage("Nothing interesting happens.")
        return
    }
    startConversation {
        player(HAPPY_TALKING, "Hello, Ceril.")
        npc(npc, HAPPY_TALKING, "Hello again, adventurer! It's good to see you! If it wasn't for your quick thinking, the treacherous Jones would have probably poisoned my family and I by now! We are in your debt.")
        player(HAPPY_TALKING, "Don't worry about it! A good deed is its own reward. And that money didn't hurt either.")
    }
}

fun Player.henryetaCarnilleanDialogue(npc: NPC) {
    val questDone = isQuestComplete(Quest.HAZEEL_CULT)
    startConversation {
        player(CALM_TALK, "Hello.")
        if (questDone) {
            npc(npc, HAPPY_TALKING, "Hello again, adventurer. Since you dealt with those horrible cultists, things have vastly improved for us around here!")
            player(HAPPY_TALKING, "I'm happy to have helped.")
        } else {
            npc(npc, SKEPTICAL, "Oh, hello. If you wish to look around the Carnillean family home, please refrain from touching anything with those grubby hands of yours.")
            player(CALM_TALK, "Okay...")
        }
    }
}

@ServerStartupEvent
fun mapCarnilleanFamily() {
    onNpcClick(CERIL_CARNILLEAN, options = arrayOf("Talk-to")) { (player, npc) -> player.cerilCarnilleanDialogue(npc) }
    onNpcClick(HENRYETA_CARNILLEAN, options = arrayOf("Talk-to")) { (player, npc) -> player.henryetaCarnilleanDialogue(npc) }
}
