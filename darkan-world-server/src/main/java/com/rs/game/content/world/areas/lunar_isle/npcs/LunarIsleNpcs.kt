package com.rs.game.content.world.areas.lunar_isle.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:'Beefy' Burns (standard dialogue).
fun Player.beefyBurnsDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "What are you cooking?")
        npc(npc, CALM_TALK, "My speciality! What else could I be cooking?")
        player(CONFUSED, "Ok, and your speciality is...?")
        npc(npc, CALM_TALK, "Boiled shark guts with a hint of rosemary and a dash of squid ink.")
        player(CALM_TALK, "I think I'll stick to making my own food.")
        npc(npc, CALM_TALK, "Your loss!")
    }
}

// Source: OSRS wiki, Transcript:'Eagle-eye' Shultz (standard dialogue).
fun Player.eagleEyeShultzDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "What do you do for fun on this ship? You know, when you're not doing pirate stuff.")
        npc(npc, CALM_TALK, "All sorts! Hide and seek, pin the patch on the pirate, walk the plank!")
        player(CONFUSED, "What a life! Wait a minute. 'Walk the plank'? Surely that's a bit dangerous?")
        npc(npc, CALM_TALK, "Well of course, but where's the fun without a few deaths?")
        player(CALM_TALK, "I think I'll stick to Runelink.")
    }
}

// Source: OSRS wiki, Transcript:First mate 'Davey-boy' (standard dialogue).
fun Player.firstMateDaveyBoyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "What does it take to become first mate on a ship?")
        npc(npc, CALM_TALK, "Good question. We have a diplomatic consession at the turn of the financial year. Said pirate is chosen should the existing mate be absent without leave.")
        player(CALM_TALK, "I had no idea. I always figured it was all about popularity.")
        npc(npc, CALM_TALK, "It is. I'm just pulling your leg.")
        player(CALM_TALK, "Oh....")
    }
}

@ServerStartupEvent
fun mapLunarIsleNpcs() {
    onNpcClick(4541, options = arrayOf("Talk-to")) { (player, npc) -> player.beefyBurnsDialogue(npc) }
    onNpcClick(4542, options = arrayOf("Talk-to")) { (player, npc) -> player.eagleEyeShultzDialogue(npc) }
    onNpcClick(4543, options = arrayOf("Talk-to")) { (player, npc) -> player.firstMateDaveyBoyDialogue(npc) }
}
