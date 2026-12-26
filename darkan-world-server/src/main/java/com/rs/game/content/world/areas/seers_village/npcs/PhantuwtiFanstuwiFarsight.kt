package com.rs.game.content.world.areas.seers_village.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val PHANTUWTI_FANSTUWI_FARSIGHT = 1798

// Source: OSRS wiki, Transcript:Phantuwti Fanstuwi Farsight (standard dialogue; the corrupted kiteshield claim is OSRS-only).
fun Player.phantuwtiDialogue(npc: NPC) {
    startConversation {
        label("phantuwtiOps")
        options {
            op("Hello, what is this place?") {
                player(CALM_TALK, "Hello, what is this place?")
                npc(npc, HAPPY_TALKING, "This is Seers Village! We're an organisation of mystically gifted people with the power of foresight...we see things that have yet to come to pass.")
                goto("phantuwtiOps")
            }
            op("What do you do here?") {
                player(CALM_TALK, "What do you do here?")
                npc(npc, CALM_TALK, "A lot of our time is spent addressing everyday sorts of things, plus we meditate a lot and enhance our powers of mystical foresight.")
                goto("phantuwtiOps")
            }
            op("Do you have any quests?") {
                player(CALM_TALK, "Do you have any quests?")
                npc(npc, CALM_TALK, "Unfortunately no, sorry, but if adventure is what you seek, try checking through your quest list!")
                goto("phantuwtiOps")
            }
            op("Ok, thanks.") {
                player(CALM_TALK, "Ok, thanks.")
            }
        }
    }
}

@ServerStartupEvent
fun mapPhantuwtiFanstuwiFarsight() {
    onNpcClick(PHANTUWTI_FANSTUWI_FARSIGHT, options = arrayOf("Talk-to")) { (player, npc) -> player.phantuwtiDialogue(npc) }
}
