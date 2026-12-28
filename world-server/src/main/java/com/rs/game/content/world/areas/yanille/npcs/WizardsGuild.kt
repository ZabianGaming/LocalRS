package com.rs.game.content.world.areas.yanille.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val ZAVISTIC_RARVE = 2059
private const val PROFESSOR_IMBLEWYN = 4586

// Source: OSRS wiki, Transcript:Zavistic Rarve (standard dialogue; greeting after The Hand in the Sand).
fun Player.zavisticRarveDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isQuestComplete(Quest.HAND_IN_SAND)) {
            npc(npc, CALM_TALK, "What are you doing...Oh, it's you...sorry...didn't realise...what can I do for you?")
            npc(npc, HAPPY_TALKING, "Thank you so much for helping to lay Clarence to rest and lock up his murderer!")
        } else {
            npc(npc, FRUSTRATED, "What are you doing bothering me? Don't you think some of us have work to do?")
            player(CONFUSED, "I thought you were here to help?")
            npc(npc, FRUSTRATED, "Well... I am, I suppose, anyway... we're very busy here, hurry up, what do you want?")
        }
        label("zavisticOps")
        options {
            op("What is there to do in the Wizards' Guild?") {
                player(CALM_TALK, "What is there to do in the Wizards' Guild?")
                npc(npc, CALM_TALK, "This is the finest wizards' establishment in the land. We have magic portals to the other towers of wizardry around Gielinor. We have a particularly wide collection of runes in our rune shop. We sell some of the finest")
                npc(npc, CALM_TALK, "mage robes in the land and we have a training area full of zombies for you to practice your magic on.")
                goto("zavisticOps")
            }
            op("What are the requirements to get in the Wizards' Guild?") {
                player(CALM_TALK, "What are the requirements to get in the Wizards' Guild?")
                npc(npc, CALM_TALK, "You need a magic level of 66, the high magic energy level is too dangerous for anyone below that level.")
                goto("zavisticOps")
            }
            op("What do you do in the Guild?") {
                player(CALM_TALK, "What do you do in the Guild?")
                npc(npc, CALM_TALK, "I'm the Grand Secretary for the Wizards' Guild, I have lots of correspondence to keep up with, as well as attending to the discipline of the more problematic guild members.")
                goto("zavisticOps")
            }
            op("Ok, thanks.") {
                player(CALM_TALK, "Ok, thanks.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Professor Imblewyn (standard dialogue).
fun Player.professorImblewynDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CONFUSED, "I didn't realise gnomes were interested in magic.")
        npc(npc, HAPPY_TALKING, "Gnomes are interested in everything, ${if (player.appearance.isMale) "lad" else "lass"}.")
        player(CALM_TALK, "Of course.")
        npc(npc, CALM_TALK, "We have a saying, 'Curiosity killed the cat'. But cats aren't clever enough to understand what they find. Gnomes are.")
        if (player.isQuestComplete(Quest.A_TAIL_OF_TWO_CATS)) {
            player(ANGRY, "Hey! Some of my best friends are cats!")
            npc(npc, SKEPTICAL, "I think that says more about you than cats.")
        }
    }
}

@ServerStartupEvent
fun mapWizardsGuild() {
    onNpcClick(ZAVISTIC_RARVE, options = arrayOf("Talk-to")) { (player, npc) -> player.zavisticRarveDialogue(npc) }
    onNpcClick(PROFESSOR_IMBLEWYN, options = arrayOf("Talk-to")) { (player, npc) -> player.professorImblewynDialogue(npc) }
}
