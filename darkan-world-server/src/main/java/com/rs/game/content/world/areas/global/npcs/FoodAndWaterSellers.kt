package com.rs.game.content.world.areas.global.npcs

import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val FLOWER_GIRL = 1378
private const val ALI_THE_CARTER = 3030
private const val DURGOK = 5794
private const val GUNDIK = 5796

private const val MIXED_FLOWERS = 2460
private const val WATERSKIN_FULL = 1823
private const val FROGBURGER = 10962
private const val BAT_SHISH = 10964

/** Takes [price] coins and gives [itemId] when the line plays, rechecking the coins at that moment. */
private fun DialogueBuilder.sell(player: Player, price: Int, itemId: Int) = exec {
    if (player.inventory.hasCoins(price)) {
        player.inventory.removeCoins(price)
        player.inventory.addItemDrop(itemId, 1)
    }
}

// Source: OSRS wiki, Transcript:Durgok and Transcript:Gundik (Dorgesh-Kaan market stalls).
private fun Player.dorgeshKaanFoodDialogue(npc: NPC, offer: String, itemId: Int) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, offer)
        options {
            op("Yes please.") {
                player(HAPPY_TALKING, "Yes please!")
                if (player.inventory.hasCoins(10)) {
                    npc(npc, CALM_TALK, "There you go.")
                    sell(player, 10, itemId)
                } else
                    player(SAD_MILD, "But I don't have enough money on me.")
            }
            op("No thanks.") { player(CALM_TALK, "No thanks.") }
        }
    }
}

fun Player.durgokDialogue(npc: NPC) =
    dorgeshKaanFoodDialogue(npc, "Frogburger! There's nothing like grilled frog in a bun. Do you want one? Only 10gp!", FROGBURGER)

fun Player.gundikDialogue(npc: NPC) =
    dorgeshKaanFoodDialogue(npc, "Bat shish kebab! Spicy bat-meat on a stick! How about a bat kebab for 10gp, human?", BAT_SHISH)

// Source: OSRS wiki, Transcript:Flower Girl (before and after Throne of Miscellania).
fun Player.flowerGirlDialogue(npc: NPC) {
    val player = this
    val royal = isQuestComplete(Quest.THRONE_OF_MISCELLANIA)
    startConversation {
        npc(npc, CALM_TALK, if (royal) "Good day, Your Royal Highness." else "Hello.")
        player(CALM_TALK, "Good day. What are you doing?")
        npc(npc, HAPPY_TALKING, if (royal) "I'm selling flowers, 15gp for three. Would you like some, Your Highness?" else "I'm selling flowers, 15gp for three. Would you like some?")
        if (!player.inventory.hasCoins(15)) {
            player(SAD_MILD, "I don't have enough money.")
            return@startConversation
        }
        options {
            op("Yes, please.") {
                player(HAPPY_TALKING, "Yes, please.")
                npc(npc, HAPPY_TALKING, "Thank you! Here you go.")
                sell(player, 15, MIXED_FLOWERS)
            }
            op("No, thank you.") { player(CALM_TALK, "No, thank you.") }
        }
    }
}

// Source: OSRS wiki, Transcript:Ali the Carter (before and after Spirits of the Elid).
fun Player.aliTheCarterDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isQuestComplete(Quest.SPIRITS_OF_ELID)) {
            player(CALM_TALK, "You look glum.")
            npc(npc, SAD_MILD, "Business here really seems to have dried up. I had a good thing going here and you spoiled it.")
            player(CALM_TALK, "Well it serves you right really. Taking advantage of people like that.")
            npc(npc, CALM_TALK, "So want to buy some water?")
            player(CONFUSED, "How much?")
            npc(npc, CALM_TALK, "To you 1000 coins for a waterskin!")
            options {
                op("Ok, I feel sorry for you.") { buyWater(player) }
                op("No thanks.") { player(CALM_TALK, "No thanks.") }
            }
        } else {
            npc(npc, CALM_TALK, "Water, water get your fresh water here, 1000 coins a waterskin, a bargain in these difficult times.")
            options {
                op("That's extortionate! Why so much?") {
                    player(ANGRY, "That's extortionate! Why so much?")
                    npc(npc, CALM_TALK, "Well it's the cheapest water you'll find in this town.")
                }
                op("Ok, I'll buy some!") { buyWater(player) }
                op("I think I'll give it a miss.") { player(CALM_TALK, "I think I'll give it a miss.") }
            }
        }
    }
}

private fun DialogueBuilder.buyWater(player: Player) {
    if (player.inventory.hasCoins(1000)) {
        simple("You buy a full waterskin for 1000 coins!")
        sell(player, 1000, WATERSKIN_FULL)
    } else
        simple("You don't have 1000 coins to buy the water with.")
}

@ServerStartupEvent
fun mapFoodAndWaterSellers() {
    onNpcClick(DURGOK, options = arrayOf("Talk-to")) { (player, npc) -> player.durgokDialogue(npc) }
    onNpcClick(GUNDIK, options = arrayOf("Talk-to")) { (player, npc) -> player.gundikDialogue(npc) }
    onNpcClick(FLOWER_GIRL, options = arrayOf("Talk-to")) { (player, npc) -> player.flowerGirlDialogue(npc) }
    onNpcClick(ALI_THE_CARTER, options = arrayOf("Talk-to")) { (player, npc) -> player.aliTheCarterDialogue(npc) }
}
