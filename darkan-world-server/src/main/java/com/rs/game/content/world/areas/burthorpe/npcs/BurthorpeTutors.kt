package com.rs.game.content.world.areas.burthorpe.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val DRILL_SERGEANT_HARTMAN = 14852
private const val CHAPLAIN_SARAH = 14887
private const val FRED_BINDER = 14912
private const val FOPPISH_PIERRE = 15086
private const val ROPE = 954

// Source: RS3 wiki, Transcript:Drill Sergeant Hartman (no OSRS page). The later "skills menu" option is omitted.
fun Player.drillSergeantHartmanDialogue(npc: NPC) {
    startConversation {
        npc(npc, ANGRY, "Everyone needs to keep themselves in tip-top shape! All the time! Soldier? Artisan? I don't care! Let's work out!")
        label("hartmanOps")
        options {
            op("I want to train agility.") {
                npc(npc, ANGRY, "You get on that assault course and you RUN AROUND IT UNTIL YOUR LUNGS BURN! GO! GO! GO!")
                goto("hartmanOps")
            }
            op("Tell me more about agility.") {
                npc(npc, ANGRY, "Have you ever heard the expression 'a healthy mind in a healthy body'? Well, I haven't! But that doesn't mean we shouldn't EXERCISE!")
                npc(npc, CALM_TALK, "A well-exercised body can take shortcuts that those weak and strange people can't manage. Not to mention, you can run farther and you'll need less rest!")
                goto("hartmanOps")
            }
            op("I'll let you get on with your work-out.")
        }
    }
}

// Source: RS3 wiki, Transcript:Sister Sarah (as Chaplain Sarah in Burthorpe; no OSRS page). The "skills menu" option is omitted.
fun Player.chaplainSarahDialogue(npc: NPC) {
    startConversation {
        npc(npc, CALM_TALK, "Enter and be welcome in this place of prayer.")
        label("sarahOps")
        options {
            op("Tell me more about prayer.") {
                npc(npc, CALM_TALK, "Saradomin will answer your prayers if your heart is true. The faithful receive great bounty; their abilities in combat bolstered by their belief.")
                npc(npc, CALM_TALK, "The most hallowed of powers is almost-complete immunity to a form of combat: melee, ranged or magic.")
                npc(npc, CALM_TALK, "I wish that piety itself were enough, but you must also demonstrate it through works. Bury the bones of the dead to show your commitment.")
                goto("sarahOps")
            }
            op("Farewell.")
        }
    }
}

// Source: RS3 wiki, Transcript:Fred Binder (no OSRS page).
fun Player.fredBinderDialogue(npc: NPC) {
    val player = this
    val hasRope = inventory.containsItems(ROPE)
    startConversation {
        if (hasRope) {
            npc(npc, HAPPY_TALKING, "Hey you! Yes you! How would you like... Oh, you already have some...")
            player(CONFUSED, "Sorry, what?")
            npc(npc, CALM_TALK, "I was going to give you some rope, but it looks like you have plenty.")
        } else {
            npc(npc, HAPPY_TALKING, "Hey you! You there! Have some free rope!") {
                if (!player.inventory.containsItems(ROPE))
                    player.inventory.addItemDrop(ROPE, 1)
            }
        }
        player(CONFUSED, "Who are you, and why are you giving away free rope?")
        npc(npc, SECRETIVE, "I could get into a lot of trouble if I told you that.")
        player(CONFUSED, "Uh... All right?")
        npc(npc, HAPPY_TALKING, "Bye!")
    }
}

// Source: RS3 wiki, Transcript:Foppish Pierre (before Let Them Eat Pie, which this game does not include).
fun Player.foppishPierreDialogue(npc: NPC) {
    startConversation {
        player(HAPPY_TALKING, "Hello!")
        npc(npc, SKEPTICAL, "Oh, are you addressing...me?")
        player(CONFUSED, "Well, yes?")
        npc(npc, SKEPTICAL, "Oh dear...This will never do.")
        player(CONFUSED, "What are you talking about?")
        npc(npc, SKEPTICAL, "I was right. This will never do. I mean...look at yourself. How, by any stretch of the imagination, am I supposed to...converse...with one such as yourself?")
        player(CALM_TALK, "Well, you could flap your mouth about while making words into a sentence.")
        npc(npc, SKEPTICAL, "Oh...you are so lower class. I've become used to dealing with better people than you since I became fabulously wealthy. Thank goodness I have my pomander of expensive spices, your odour was beginning to make me feel light-headed.")
        player(ANGRY, "Hey!")
        npc(npc, CALM_TALK, "I'm sorry, I can't hear it when poor people are upset. Toodle-pip.")
    }
}

@ServerStartupEvent
fun mapBurthorpeTutors() {
    onNpcClick(DRILL_SERGEANT_HARTMAN, options = arrayOf("Talk-to")) { (player, npc) -> player.drillSergeantHartmanDialogue(npc) }
    onNpcClick(CHAPLAIN_SARAH, options = arrayOf("Talk-to")) { (player, npc) -> player.chaplainSarahDialogue(npc) }
    onNpcClick(FRED_BINDER, options = arrayOf("Talk-to")) { (player, npc) -> player.fredBinderDialogue(npc) }
    onNpcClick(FOPPISH_PIERRE, options = arrayOf("Talk-to")) { (player, npc) -> player.foppishPierreDialogue(npc) }
}
