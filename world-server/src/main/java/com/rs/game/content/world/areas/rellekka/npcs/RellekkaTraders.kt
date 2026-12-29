package com.rs.game.content.world.areas.rellekka.npcs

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

private const val SIGMUND_THE_MERCHANT = 1282
private const val SKULGRIMEN = 1303
private const val FISH_MONGER = 1315
private const val FUR_TRADER = 1316

// Source: OSRS wiki, Transcript:Fish monger, Transcript:Fur trader (Rellekka), Transcript:Sigmund The Merchant
// and Transcript:Skulgrimen. Rellekka's traders only deal with Fremenniks, so the dialogue depends on
// The Fremennik Trials. Stall-theft reactions belong to Thieving and are omitted.

private fun Player.isFremennik() = isQuestComplete(Quest.FREMENNIK_TRIALS)

private fun DialogueBuilder.openShop(player: Player, shopKey: String) = exec { ShopsHandler.openShop(player, shopKey) }

fun Player.rellekkaFishMongerDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isFremennik()) {
            npc(npc, HAPPY_TALKING, "Hello there ${getFremennikName(player)}. Looking for fresh fish?")
            openShop(player, "fremennik_fishmonger")
        } else {
            npc(npc, ANGRY, "I don't sell to outerlanders.")
            exec { player.sendMessage("Only Fremenniks may purchase fish here.") }
        }
    }
}

fun Player.rellekkaFurTraderDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isFremennik()) {
            npc(npc, HAPPY_TALKING, "Welcome back ${getFremennikName(player)}! Have you seen the furs I have today?")
            openShop(player, "fremennik_fur_trader")
        } else {
            npc(npc, ANGRY, "I don't sell to outerlanders.")
            exec { player.sendMessage("Only Fremenniks may purchase furs here.") }
        }
    }
}

fun Player.sigmundTheMerchantDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (!player.isFremennik()) {
            player(CALM_TALK, "Hiya.")
            npc(npc, CALM_TALK, "Hello outerlander. By the laws of our tribe, I am afraid I may not speak to you without the express permission of the chieftain.")
            return@startConversation
        }
        val name = getFremennikName(player)
        player(HAPPY_TALKING, "Hello there!")
        npc(npc, HAPPY_TALKING, "Greetings again ${if (player.appearance.isMale) "brother" else "sister"} $name! What can I do for you this day?")
        options {
            op("Can I see your wares?") {
                player(CALM_TALK, "Can I see your wares?")
                npc(npc, HAPPY_TALKING, "Certainly, $name.")
                openShop(player, "sigmund_the_merchant")
            }
            op("Nothing thanks.") {
                player(CALM_TALK, "Nothing thanks.")
                npc(npc, HAPPY_TALKING, "Well, feel free to stop by anytime that you wish $name. You are always welcome here!")
            }
        }
    }
}

fun Player.skulgrimenDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isFremennik()) {
            npc(npc, HAPPY_TALKING, "Hello again ${getFremennikName(player)}. Come to see what's for sale?")
            openShop(player, "skulgrimens_battle_gear")
        } else {
            player(HAPPY_TALKING, "Hello!")
            npc(npc, CALM_TALK, "Sorry. I can't sell weapons to outerlanders. Wouldn't be right. Against our beliefs.")
            exec { player.sendMessage("Only Fremenniks may purchase weapons and armour here.") }
        }
    }
}

@ServerStartupEvent
fun mapRellekkaTraders() {
    onNpcClick(FISH_MONGER, options = arrayOf("Talk-to")) { (player, npc) -> player.rellekkaFishMongerDialogue(npc) }
    onNpcClick(FUR_TRADER, options = arrayOf("Talk-to")) { (player, npc) -> player.rellekkaFurTraderDialogue(npc) }
    onNpcClick(SIGMUND_THE_MERCHANT, options = arrayOf("Talk-to")) { (player, npc) -> player.sigmundTheMerchantDialogue(npc) }
    onNpcClick(SKULGRIMEN, options = arrayOf("Talk-to")) { (player, npc) -> player.skulgrimenDialogue(npc) }
}
