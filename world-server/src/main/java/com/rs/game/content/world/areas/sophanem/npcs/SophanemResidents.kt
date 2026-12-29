package com.rs.game.content.world.areas.sophanem.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val EMBALMER = 1980
private const val CARPENTER = 1981

// Source: OSRS wiki, Transcript:Embalmer and Transcript:Carpenter (standard dialogue after
// Icthlarin's Little Helper and after Contact!).
// Layered: their pre-quest dialogue is part of Icthlarin's Little Helper, which is not implemented, so a
// player who has not met its requirements gets the game's usual reply. The Embalmer's post-Contact! shop
// has no data in this game, so its option is left out.
fun Player.embalmerDialogue(npc: NPC) {
    if (!isQuestComplete(Quest.ICTHLARINS_LITTLE_HELPER)) {
        sendMessage("Nothing interesting happens.")
        return
    }
    startConversation {
        player(CALM_TALK, "Hi.")
        npc(npc, CALM_TALK, "Hello again. Do you need something?")
        player(CALM_TALK, "No thanks.")
        npc(npc, CALM_TALK, "Well I'm afraid I can't stop to talk right now. Lots to do.")
    }
}

fun Player.carpenterDialogue(npc: NPC) {
    val player = this
    if (!isQuestComplete(Quest.ICTHLARINS_LITTLE_HELPER)) {
        sendMessage("Nothing interesting happens.")
        return
    }
    startConversation {
        player(CALM_TALK, "Hey there. How're you holding up?")
        npc(npc, CALM_TALK, "Not too bad. Still, I hope we can get rid of these spots soon.")
        if (player.isQuestComplete(Quest.CONTACT)) {
            npc(npc, CALM_TALK, "The embalmer has been importing a soothing balm from a merchant called Ali M. It's meant to stop the itching.")
            player(CONFUSED, "Does it work?")
            npc(npc, SKEPTICAL, "Not even remotely, but it sure does keep the flies away.")
        }
    }
}

@ServerStartupEvent
fun mapSophanemResidents() {
    onNpcClick(EMBALMER, options = arrayOf("Talk-to")) { (player, npc) -> player.embalmerDialogue(npc) }
    onNpcClick(CARPENTER, options = arrayOf("Talk-to")) { (player, npc) -> player.carpenterDialogue(npc) }
}
