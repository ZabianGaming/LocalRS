package com.rs.game.content.world.areas.seers_village.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Poison Salesman (standard dialogue).
fun Player.poisonSalesmanDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        label("ops1")
        options {
            if (player.isQuestComplete(Quest.MURDER_MYSTERY)) op("Talk about the Murder Mystery Quest") {
                npc(npc, CALM_TALK, "I hear you're pretty smart to have solved the Sinclair Murder!")
            }
            if (player.isQuestComplete(Quest.FREMENNIK_TRIALS)) op("Talk about the Fremennik Trials") {
                player(CALM_TALK, "Hello.")
                npc(npc, CALM_TALK, "Howdy! Thanks for buying all that low alcohol beer from me! Now I have the funds to whip up a new batch of my patented multipurpose poison!")
                npc(npc, CALM_TALK, "Maybe I can take your name and add it to my mailing list for potential purchasers of Peter Potter's patented multipurpose poison?")
                player(CALM_TALK, "Thanks, but no thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapSeersVillageNpcs() {
    onNpcClick(820, options = arrayOf("Talk-to")) { (player, npc) -> player.poisonSalesmanDialogue(npc) }
}
