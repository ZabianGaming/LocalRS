package com.rs.game.content.world.areas.miscellania.npcs

import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.content.world.areas.fremennik_isles.getFremennikName
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val ETCETERIA_FISHMONGER = 1369
private const val ETCETERIA_GREENGROCER = 1370
private const val MISCELLANIA_FISHMONGER = 1393
private const val MISCELLANIA_GREENGROCER = 1394
private const val RUNA = 3920
private const val HALLA = 3921
private const val FINN = 3922
private const val OSVALD = 3923

// Source: OSRS wiki, Transcript:Fishmonger and Transcript:Greengrocer (Miscellania and Etceteria dialogue).
// The kingdom approval question is omitted because kingdom approval is not implemented.

fun Player.miscellaniaFishmongerDialogue(npc: NPC) {
    val player = this
    val royal = isQuestComplete(Quest.THRONE_OF_MISCELLANIA)
    startConversation {
        npc(npc, HAPPY_TALKING, if (royal) "Greetings, Your Royal Highness. Get your fresh fish here!" else "Greetings. Get your fresh fish here!")
        npc(npc, SECRETIVE, "I've heard that the Etceterian fish is stored in a cow shed.")
        openShop(player, "island_fishmonger")
    }
}

fun Player.miscellaniaGreengrocerDialogue(npc: NPC) {
    val player = this
    val greeting = when {
        isQuestComplete(Quest.THRONE_OF_MISCELLANIA) -> "Welcome, Your Royal Highness."
        appearance.isMale -> "Welcome, Sir."
        else -> "Welcome, Madam."
    }
    startConversation {
        npc(npc, HAPPY_TALKING, "$greeting I sell only the finest and freshest vegetables!")
        openShop(player, "greengrocer_of_miscellania")
    }
}

fun Player.etceteriaFishmongerDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome ${getFremennikName(player)}. My fish is fresher than any in Miscellania!")
        openShop(player, "etceteria_fish")
    }
}

fun Player.etceteriaGreengrocerDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Hello ${getFremennikName(player)}. You've come to the right place for yer greens!")
        openShop(player, "island_greengrocer")
    }
}

// Source: OSRS wiki, Transcript:Finn, Transcript:Halla, Transcript:Osvald and Transcript:Runa (standard dialogue).
// The Miscellania dungeon is only reachable after Royal Trouble, so the post-quest greetings apply.

fun Player.finnDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Can I help you, Your Royal Highness?")
        options {
            op("Yes please. What are you selling?") {
                player(CALM_TALK, "Yes please. What are you selling?")
                openShop(player, "miscellanian_general_store")
            }
            op("No thanks.") { player(CALM_TALK, "No thanks.") }
            op("What's it like living down here?") {
                player(CALM_TALK, "What's it like living down here?")
                npc(npc, CALM_TALK, "A lot drier in the winter than it is above ground.")
            }
        }
    }
}

fun Player.hallaDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to Miscellania's first clothing store! We sell clothing made especially for Fremenniks and Dwarves.")
        npc(npc, CALM_TALK, "Can I help you with anything, Your Royal Highness?")
        options {
            op("I'd like to look at what you have for sale.") {
                player(CALM_TALK, "I'd like to look at what you have for sale.")
                openShop(player, "miscellanian_clothes_shop")
            }
            op("No thank you, I'm fine.") { player(CALM_TALK, "No thank you, I'm fine.") }
            op("What's it like living down here?") {
                player(CALM_TALK, "What's it like living down here?")
                npc(npc, HAPPY_TALKING, "It's very spacious down here. One of the dwarves said that the caves go on for miles!")
                npc(npc, SAD_MILD, "The only problem I find is that the lighting's not very good, which means I make mistakes when cutting cloth.")
            }
        }
    }
}

fun Player.osvaldDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to the Miscellania food store. We've only opened recently.")
        npc(npc, CALM_TALK, "Would you like to buy anything, Your Royal Highness?")
        options {
            op("Could you show me what you have for sale?") {
                player(CALM_TALK, "Could you show me what you have for sale?")
                openShop(player, "miscellanian_food_shop")
            }
            op("No thank you, I don't need food just now.") { player(CALM_TALK, "No thank you, I don't need food just now.") }
            op("What's it like living down here?") {
                player(CALM_TALK, "What's it like living down here?")
                npc(npc, HAPPY_TALKING, "The town's thriving. I'm sure it'll soon be as busy as Rellekka!")
            }
        }
    }
}

fun Player.runaDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Would you like to try some fine Miscellanian ale, Your Royal Highness?")
        npc(npc, CALM_TALK, "Well, I say Miscellanian, but it's actually brewed on the mainland.")
        npc(npc, HAPPY_TALKING, "Would you like to try some anyway?")
        options {
            op("Yes, please.") {
                player(HAPPY_TALKING, "Yes, please.")
                openShop(player, "the_esoterican_arms")
            }
            op("No, thank you.") { player(CALM_TALK, "No, thank you.") }
            op("What's it like living down here?") {
                player(CALM_TALK, "What's it like living down here?")
                npc(npc, HAPPY_TALKING, "Business is booming!")
                npc(npc, SAD_MILD, "Now, if only I hadn't taken a loss with the beer I sold to those teenagers.")
            }
        }
    }
}

private fun DialogueBuilder.openShop(player: Player, shopKey: String) = exec { ShopsHandler.openShop(player, shopKey) }

@ServerStartupEvent
fun mapMiscellaniaShopkeepers() {
    onNpcClick(MISCELLANIA_FISHMONGER, options = arrayOf("Talk-to")) { (player, npc) -> player.miscellaniaFishmongerDialogue(npc) }
    onNpcClick(MISCELLANIA_GREENGROCER, options = arrayOf("Talk-to")) { (player, npc) -> player.miscellaniaGreengrocerDialogue(npc) }
    onNpcClick(ETCETERIA_FISHMONGER, options = arrayOf("Talk-to")) { (player, npc) -> player.etceteriaFishmongerDialogue(npc) }
    onNpcClick(ETCETERIA_GREENGROCER, options = arrayOf("Talk-to")) { (player, npc) -> player.etceteriaGreengrocerDialogue(npc) }
    onNpcClick(FINN, options = arrayOf("Talk-to")) { (player, npc) -> player.finnDialogue(npc) }
    onNpcClick(HALLA, options = arrayOf("Talk-to")) { (player, npc) -> player.hallaDialogue(npc) }
    onNpcClick(OSVALD, options = arrayOf("Talk-to")) { (player, npc) -> player.osvaldDialogue(npc) }
    onNpcClick(RUNA, options = arrayOf("Talk-to")) { (player, npc) -> player.runaDialogue(npc) }
}
