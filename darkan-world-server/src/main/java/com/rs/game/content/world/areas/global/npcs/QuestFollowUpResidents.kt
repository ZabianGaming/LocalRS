package com.rs.game.content.world.areas.global.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val BERNALD = 2580
private const val MARIS = 3292

// Source: OSRS wiki, Transcript:Bernald (before and after Garden of Tranquillity, which is not implemented;
// the quest's own dialogue is left for when it is).
fun Player.bernaldDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isQuestComplete(Quest.GARDEN_OF_TRANQUILITY)) {
            player(CALM_TALK, "How are your grapes coming along?")
            npc(npc, HAPPY_TALKING, "Marvellously, thanks to your help, ${player.displayName}!")
        } else {
            npc(npc, WORRIED, "Do you know anything about grapevine diseases?")
            player(CALM_TALK, "No, I'm afraid I don't.")
            npc(npc, SAD_MILD, "Oh that's a shame. I hope I find someone soon, otherwise I could lose all this year's crops.")
        }
    }
}

// Source: OSRS wiki, Transcript:Maris (before and after Vampyre Slayer).
fun Player.marisDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isQuestComplete(Quest.VAMPYRE_SLAYER)) {
            npc(npc, CALM_TALK, "Hello there. My husband says we have you to thank for Count Draynor being no more. I must admit, I'm not totally sure he was actually a threat, but if it helps Morgan sleep at night...")
            player(HAPPY_TALKING, "Happy to have helped.")
        } else {
            npc(npc, CALM_TALK, "Oh, hello there. What brings you here?")
            player(CALM_TALK, "I'm just looking around.")
            npc(npc, CALM_TALK, "Oh... Fair enough...")
        }
    }
}

@ServerStartupEvent
fun mapQuestFollowUpResidents() {
    onNpcClick(BERNALD, options = arrayOf("Talk-to")) { (player, npc) -> player.bernaldDialogue(npc) }
    onNpcClick(MARIS, options = arrayOf("Talk-to")) { (player, npc) -> player.marisDialogue(npc) }
}
