package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private val ZOOKEEPERS = arrayOf(28, 7570, 7571)
private val MONKEY_MINDERS = arrayOf(1469, 7572, 7573)
private const val PENGUIN_KEEPER = 6891
private const val MET_MONKEY_MINDER = "MetMonkeyMinder"

// Source: RS3 wiki, Transcript:Zookeeper (no OSRS page).
fun Player.zookeeperDialogue(npc: NPC) {
    startConversation {
        player(HAPPY_TALKING, "Hi!")
        npc(npc, HAPPY_TALKING, "Welcome to the Ardougne Zoo! How can I help you?")
        label("zooOps")
        options {
            op("Do you have any quests for me?") {
                npc(npc, CALM_TALK, "Not at the moment. The explorers that come back from far away lands tell such amazing tales. Make sure you keep eyes and ears open as you may find new places to explore!")
                player(HAPPY_TALKING, "Ooh, I will!")
                goto("zooOps")
            }
            op("Where did you get the animals from?") {
                npc(npc, HAPPY_TALKING, "We get them from all over the place! The most exotic creatures have been brought back by explorers and sold to us.")
            }
            op("Keep up the good work.")
        }
    }
}

// Source: OSRS wiki, Transcript:Monkey minder (standard dialogue).
// The greegree and monkey-cage branches belong to Monkey Madness and are omitted.
fun Player.monkeyMinderDialogue(npc: NPC) {
    val player = this
    val firstTime = getSavingAttributes()[MET_MONKEY_MINDER] == null
    startConversation {
        if (firstTime) {
            player(CALM_TALK, "Hello there.")
            npc(npc, CALM_TALK, if (player.appearance.isMale) "Hello, sir." else "Hello, madam.")
            player(CONFUSED, "I haven't seen Monkey Minders here before...")
            npc(npc, CALM_TALK, "Yes, you wouldn't have. We have newly been posted here.")
            player(CONFUSED, "But why do we need Monkey Minders?")
            npc(npc, WORRIED, "It's entirely necessary: just take a look at the monkeys. They've been multiplying out of control!")
            npc(npc, WORRIED, "Every time we turn our backs another one of them tries to break free. It's almost as if they're plotting to escape!") {
                player.getSavingAttributes()[MET_MONKEY_MINDER] = true
            }
        }
        options {
            op("Why have the monkeys been multiplying?") {
                player(CONFUSED, "Why have the monkeys been multiplying?")
                npc(npc, CALM_TALK, "We just don't know. Perhaps it's the weather. Perhaps it's something in the food. Perhaps it's just that time of year.")
                npc(npc, CALM_TALK, "Your guess is as good as ours.")
            }
            op("What are you going to do about the monkeys?") {
                player(CALM_TALK, "What are you going to do about the monkeys?")
                npc(npc, CALM_TALK, "We're going to post enough men here to be able to contain the monkeys in case they manage to escape.")
                player(CONFUSED, "Is that very likely?")
                npc(npc, SKEPTICAL, "Stranger things have happened in Ardougne.")
            }
        }
    }
}

// Source: RS3 wiki, Transcript:Penguin keeper (no OSRS page).
// The penguin egg offer depends on the pet unlock system and is left for later.
fun Player.penguinKeeperDialogue(npc: NPC) {
    startConversation {
        player(CALM_TALK, "Hello there. How are the penguins doing today?")
        npc(npc, HAPPY_TALKING, "They are doing fine, thanks.")
    }
}

@ServerStartupEvent
fun mapArdougneZoo() {
    onNpcClick(*ZOOKEEPERS, options = arrayOf("Talk-to")) { (player, npc) -> player.zookeeperDialogue(npc) }
    onNpcClick(*MONKEY_MINDERS, options = arrayOf("Talk-to")) { (player, npc) -> player.monkeyMinderDialogue(npc) }
    onNpcClick(PENGUIN_KEEPER, options = arrayOf("Talk-to")) { (player, npc) -> player.penguinKeeperDialogue(npc) }
}
