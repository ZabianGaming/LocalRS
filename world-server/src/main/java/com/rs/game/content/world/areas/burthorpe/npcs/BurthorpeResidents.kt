package com.rs.game.content.world.areas.burthorpe.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

/** Breoca, Ocga, Penda, Hygd, Ceolburg and Hild share one set of random lines. */
private val BURTHORPE_RESIDENTS = arrayOf(1084, 1085, 1087, 1088, 1089, 1090)

private val BEFORE_DEATH_PLATEAU = arrayOf(
    "Let me at 'em!", "Trolls? Schmolls!", "The trolls are coming!", "The trolls took my baby son!",
    "Welcome to Burthorpe!", "Trolls!", "Hello stranger.", "Go away!", "Run!", "Hi!",
    "The Imperial Guard can no longer protect us!", "The White Knights will soon have control!",
)

private val AFTER_DEATH_PLATEAU = arrayOf(
    "I heard about what you did, thank you!", "The White Knights are still going to take over.",
    "I hear the Imperial Guard are preparing an attack!", "Thank you so much!", "Surely we are safe now!",
)

// Source: OSRS wiki, Transcript:Breoca (and the identical Ocga, Penda, Hygd, Ceolburg and Hild transcripts).
fun Player.burthorpeResidentDialogue(npc: NPC) {
    val lines = if (isQuestComplete(Quest.DEATH_PLATEAU)) AFTER_DEATH_PLATEAU else BEFORE_DEATH_PLATEAU
    val line = lines[Utils.random(lines.size)]
    startConversation {
        player(HAPPY_TALKING, "Hi!")
        npc(npc, CALM_TALK, line)
        if (line == "Welcome to Burthorpe!")
            player(HAPPY_TALKING, "Thanks!")
    }
}

@ServerStartupEvent
fun mapBurthorpeResidents() {
    onNpcClick(*BURTHORPE_RESIDENTS, options = arrayOf("Talk-to")) { (player, npc) -> player.burthorpeResidentDialogue(npc) }
}
