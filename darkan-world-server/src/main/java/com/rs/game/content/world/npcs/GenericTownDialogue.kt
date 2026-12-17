package com.rs.game.content.world.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private val townReplies = listOf(
    HAPPY_TALKING to "I'm fine!",
    CALM_TALK to "I think we need a new king. The one we've got isn't good.",
    CALM_TALK to "Not too bad. But I'm quite worried about the goblin population these days.",
    CONFUSED to "Who are you?..",
    HAPPY_TALKING to "Hello.",
    NERVOUS to "I've heard there are many fearsome creatures that dwell underground...",
    WORRIED to "I'm a little worried. I hear that people are killing citizens at random."
)

@ServerStartupEvent
fun mapGenericTownDialogue() {
    onNpcClick("Man", "Woman", options = arrayOf("Talk-to")) { event ->
        val (expression, reply) = townReplies.random()
        event.player.startConversation {
            player(HAPPY_TALKING, "Hello, how's it going?")
            npc(event.npc.id, expression, reply)
        }
    }
}
