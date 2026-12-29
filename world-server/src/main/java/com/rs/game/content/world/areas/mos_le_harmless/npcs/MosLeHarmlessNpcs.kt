package com.rs.game.content.world.areas.mos_le_harmless.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Cavey Davey (standard dialogue).
fun Player.caveyDaveyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Be ye mad? There be Horrors in this cave!")
        player(CONFUSED, "What do you mean?")
        npc(npc, CALM_TALK, "Have ye ever heard of the sort of evil, flesh-eatin' horrors that dwell in the darkest pits of the world?")
        npc(npc, CALM_TALK, "The sort of dark, sanity-breakin' THINGS that cause the livin' to drop to their knees and weep for the fate of all creation?")
        npc(npc, CALM_TALK, "Well, have ye?")
        player(CALM_TALK, "Yes, I think I've killed a few of them as well.")
        npc(npc, CALM_TALK, "Well, that's ok then.")
        npc(npc, CALM_TALK, "But, ye'll need a Witchwood Icon from a slayer master if ye want te go in these caves and live.")
        player(CONFUSED, "Why?")
        npc(npc, CALM_TALK, "Well, ye see them Jungle Horrors? Well down in the caves there be Cave Horrors.")
        npc(npc, CALM_TALK, "They are bigger, badder, meaner, and have a howl that freezes the blood in yer veins.")
        npc(npc, CALM_TALK, "Wearin' earmuffs or a helmet won't work, cos them masks they wear make the sound magical. Only thing that works is wearin' a Witchwood Icon.")
        npc(npc, CALM_TALK, "That is, o'course, if ye can see them, cos if ye don't have any light down there then yer likely te be picked te bones by the insects before the Horrors get ye.")
        player(CALM_TALK, "I see, thanks for the warning.")
        npc(npc, CALM_TALK, "Yer welcome.")
    }
}

@ServerStartupEvent
fun mapMosLeHarmlessNpcs() {
    onNpcClick(4358, options = arrayOf("Talk-to")) { (player, npc) -> player.caveyDaveyDialogue(npc) }
}
