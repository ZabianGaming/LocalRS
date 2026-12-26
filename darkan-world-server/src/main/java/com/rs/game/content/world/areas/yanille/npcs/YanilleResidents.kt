package com.rs.game.content.world.areas.yanille.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.content.skills.runecrafting.RunecraftingAltar
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val WIZARD_DISTENTOR = 462
private const val COLONEL_RADICK = 878

// Source: OSRS wiki, Transcript:Wizard Distentor (standard dialogue).
// The essence teleport follows the game's existing rule: it needs Rune Mysteries.
fun Player.wizardDistentorDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to the Magicians' Guild!")
        player(CALM_TALK, "Hello there.")
        npc(npc, CALM_TALK, "What can I do for you?")
        options {
            op("Nothing thanks, I'm just looking around.") {
                player(CALM_TALK, "Nothing thanks, I'm just looking around.")
                npc(npc, CALM_TALK, "That's fine with me.")
            }
            if (player.isQuestComplete(Quest.RUNE_MYSTERIES))
                op("Can you teleport me to the Rune Essence?") {
                    player(CALM_TALK, "Can you teleport me to the Rune Essence?")
                    exec { RunecraftingAltar.handleEssTele(player, npc) }
                }
        }
    }
}

// Source: OSRS wiki, Transcript:Colonel Radick (standard dialogue). Answering "Foe!" makes him attack.
fun Player.colonelRadickDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, SKEPTICAL, "Who goes there? Friend or foe?")
        options {
            op("Friend") {
                player(CALM_TALK, "Friend.")
                npc(npc, CALM_TALK, "Ok good to hear it.")
            }
            op("Foe!") {
                player(ANGRY, "Foe!")
                npc(npc, ANGRY, "Oh righty...")
                exec { npc.combat.setTarget(player) }
            }
            op("Why is this town so heavily defended?") {
                player(CONFUSED, "Why is this town so heavily defended?")
                npc(npc, CALM_TALK, "Yanille is on the southwest border of Kandarin, Beyond here you go into the Feldip hills which is major Ogre territory. Our job is to defend Yanille from the ogres.")
            }
        }
    }
}

@ServerStartupEvent
fun mapYanilleResidents() {
    onNpcClick(WIZARD_DISTENTOR, options = arrayOf("Talk-to")) { (player, npc) -> player.wizardDistentorDialogue(npc) }
    onNpcClick(COLONEL_RADICK, options = arrayOf("Talk-to")) { (player, npc) -> player.colonelRadickDialogue(npc) }
}
