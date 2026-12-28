package com.rs.game.content.world.areas.burgh_de_rott.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val AUREL = 3541

// Source: OSRS wiki, Transcript:Aurel (standard dialogue after In Aid of the Myreque).
// Layered: In Aid of the Myreque is not implemented, and the wiki has no pre-quest dialogue for him, so a
// player who has not met its requirements gets the game's usual reply. The lost Gadderhammer resale is left
// for when the quest exists.
fun Player.aurelDialogue(npc: NPC) {
    val player = this
    if (!isQuestComplete(Quest.IN_AID_OF_MYREQUE)) {
        sendMessage("Nothing interesting happens.")
        return
    }
    startConversation {
        npc(npc, HAPPY_TALKING, "Hey it's the hero! Thank you so much for saving us from Gadderanks. And the town is looking lovely as well. You've done a great job!")
        player(HAPPY_TALKING, "You're more than welcome.")
        label("aurelOps")
        options {
            op("What do you do here?") {
                player(CALM_TALK, "What do you do here?")
                npc(npc, CALM_TALK, "I'm Aurel the village store owner.")
                player(CALM_TALK, "Can you open the shop for me please?")
                exec { ShopsHandler.openShop(player, "aurels_supplies") }
            }
            op("How do you like your town?") {
                player(CALM_TALK, "How do you like your town?")
                npc(npc, HAPPY_TALKING, "It's just perfect, thanks so much for your efforts.")
                goto("aurelOps")
            }
            op("What's happening around here?") {
                player(CALM_TALK, "What's happening around here?")
                npc(npc, SAD_MILD, "Oh, not much really. We're all still hiding from the vampyres and eking out a living from this terrible place.")
                npc(npc, CALM_TALK, "Hopefully soon we'll be strong enough to make the journey across the Salve.")
                goto("aurelOps")
            }
            op("Is there anything I can do to help out?") {
                player(CALM_TALK, "Is there anything I can do to help out?")
                npc(npc, HAPPY_TALKING, "Not as far as I know. We have some basic amenities now which is so very useful and we're all incredibly grateful to you.")
                npc(npc, HAPPY_TALKING, "I've never really seen or known a hero before, so I have nothing to compare one to, but I suspect in most people's judgement, you would be one! I for one am very pleased to have met you.")
                goto("aurelOps")
            }
            op("I'd best be off.") {
                player(CALM_TALK, "I'd best be off.")
            }
        }
    }
}

@ServerStartupEvent
fun mapAurel() {
    onNpcClick(AUREL, options = arrayOf("Talk-to")) { (player, npc) -> player.aurelDialogue(npc) }
}
