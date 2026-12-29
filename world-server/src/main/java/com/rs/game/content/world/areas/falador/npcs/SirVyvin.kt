package com.rs.game.content.world.areas.falador.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val SIR_VYVIN = 605

// Source: OSRS wiki, Transcript:Sir Vyvin (standard dialogue).
// Layered: the White Knight armoury depends on Wanted! and White Knight ranks, which are not implemented,
// so every player gets the unranked answer. Add the ranked branches here when that system exists.
fun Player.sirVyvinDialogue(npc: NPC) {
    startConversation {
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Greetings traveller.")
        options {
            op("Do you have anything to trade?") {
                player(CALM_TALK, "Do you have anything to trade?")
                npc(npc, CALM_TALK, "No, I'm sorry.")
            }
            op("Why are there so many knights in this city?") {
                player(CONFUSED, "Why are there so many knights in this city?")
                npc(npc, CALM_TALK, "We are the White Knights of Falador. We are the most powerful order of knights in the land. We are helping the king Vallance rule the kingdom as he is getting old and tired.")
            }
            op("Can I just distract you for a minute?") {
                player(CALM_TALK, "Can I just talk to you very slowly for a few minutes, while I distract you, so that my friend over there can do something while you're busy being distracted by me?")
                npc(npc, CONFUSED, "... ...what?")
                npc(npc, CONFUSED, "I'm... not sure what you're asking me... you want to join the White Knights?")
                player(CALM_TALK, "Nope. I'm just trying to distract you.")
                npc(npc, SKEPTICAL, "... ...you are very odd.")
                player(HAPPY_TALKING, "So can I distract you some more?")
                npc(npc, SKEPTICAL, "... ...I don't think I want to talk to you anymore.")
                player(HAPPY_TALKING, "Ok. My work here is done. 'Bye!")
            }
        }
    }
}

@ServerStartupEvent
fun mapSirVyvin() {
    onNpcClick(SIR_VYVIN, options = arrayOf("Talk-to")) { (player, npc) -> player.sirVyvinDialogue(npc) }
}
