package com.rs.game.content.world.areas.draynor.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Jail guard (standard dialogue).
fun Player.jailGuardDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hi, who are you guarding here?")
        npc(npc, CALM_TALK, "Can't say, all very secret. You should get out of here. I am not supposed to talk while I guard.")
        label("ops1")
        options {
            op("Hey, chill out, I won't cause you trouble.") {
                player(CALM_TALK, "Hey, chill out, I won't cause you trouble. I was just wondering what you do to relax.")
                npc(npc, CALM_TALK, "You never relax with these people, but it's a good career for a young man.")
            }
            op("I had better leave, I don't want trouble.") {
                player(CALM_TALK, "I had better leave, I don't want trouble.")
                npc(npc, CALM_TALK, "Thanks, I appreciate that. Talking on duty can be punishable by having your mouth stitched up. These are tough people, no mistake.")
            }
        }
    }
}

@ServerStartupEvent
fun mapDraynorNpcs() {
    onNpcClick(447, 448, 449, options = arrayOf("Talk-to")) { (player, npc) -> player.jailGuardDialogue(npc) }
}
