package com.rs.game.content.world.areas.keldagrim.npcs

import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val VIGR = 2151
private const val SANTIRI = 2152
private const val SARO = 2153
private const val RANDIVOR = 2156
private const val HERVI = 2157
private const val GULLDAMAR = 2159
private const val TATI = 2160
private const val VERMUNDI = 2162
private const val STONEMASON = 4248

// Source: OSRS wiki transcripts for each Keldagrim shopkeeper (standard dialogue).
// Keldagrim task requests and stall-theft reactions belong to other systems and are omitted.

fun Player.herviDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Greetings, human... can I interest you in some fine gems?")
        options {
            op("Show me the wares!") {
                player(HAPPY_TALKING, "Show me the wares!")
                openShop(player, "green_gemstone_gems")
            }
            op("No thanks.") { player(CALM_TALK, "No thanks.") }
        }
    }
}

fun Player.randivorDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to my stall! Come and buy some tasty bread, freshly baked just 2 months ago!")
        options {
            op("Sounds delicious!") {
                player(HAPPY_TALKING, "Sounds delicious!")
                openShop(player, "keldagrims_best_bread")
            }
            op("I think I'll pass.") { player(SKEPTICAL, "I think I'll pass.") }
        }
    }
}

fun Player.santiriDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome, human, to the Quality Weapons Shop! Can I interest you in a purchase?")
        options {
            op("Yes, I'm looking for some weapons.") {
                player(CALM_TALK, "Yes, I'm looking for some weapons.")
                openShop(player, "quality_weapons_shop")
            }
            op("No thanks.") { player(CALM_TALK, "No thanks.") }
        }
    }
}

fun Player.saroDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to my store, human! Are you interested in buying anything?")
        options {
            op("Yes, I'm looking for some armour.") {
                player(CALM_TALK, "Yes, I'm looking for some armour.")
                openShop(player, "quality_armour_shop")
            }
            op("No thanks.") { player(CALM_TALK, "No thanks.") }
        }
    }
}

fun Player.vigrDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, ANGRY, "What do you want, human?")
        player(CONFUSED, "Ehm, anything on offer?")
        npc(npc, ANGRY, "Can you wield a warhammer? If not, then go away.")
        options {
            op("Of course I can.") {
                player(CALM_TALK, "Of course I can.")
                openShop(player, "vigrs_warhammers")
            }
            op("I can, but I won't.") {
                player(CALM_TALK, "I can, but I won't.")
                npc(npc, SKEPTICAL, "Yeah, right.")
            }
        }
    }
}

fun Player.tatiDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, ANGRY, "What'you want?")
        options {
            op("Do you have any pickaxes?") {
                player(CALM_TALK, "Do you-")
                npc(npc, ANGRY, "What? Speak up, I can't hear you!")
                player(CALM_TALK, "Uhm... I'm just looking for some pickaxes! Do you have any?")
                npc(npc, ANGRY, "Do I have any pickaxes? Do I? Of course I do, this is a pickaxe shop, isn't it!")
                openShop(player, "pickaxeismine")
            }
            op("Do you have any quests?") {
                player(CALM_TALK, "Do you-")
                npc(npc, ANGRY, "What? Stop mumbling!")
                player(CALM_TALK, "I want a quest!")
                npc(npc, FRUSTRATED, "I don't have any lousy quests... I've got someone who's helping me already!")
                npc(npc, FRUSTRATED, "Well, I say helping... he takes his merry time to do his chores, my son does.")
                player(CALM_TALK, "Then perhaps I can help in some way?")
                npc(npc, SKEPTICAL, "Pfft, I doubt it... maybe when my son fouls up again, but not now.")
            }
            op("Nothing really.") {
                player(CALM_TALK, "Nothing really.")
                npc(npc, ANGRY, "Then clear off!")
            }
        }
    }
}

fun Player.vermundiDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Welcome to my clothes stall, can I help you with anything?")
        options {
            op("Yes, what clothes do you have in stock?") {
                player(CALM_TALK, "Yes, what clothes do you have in stock?")
                npc(npc, CALM_TALK, "Not a lot, I'm afraid, most of what I produce goes to my sister. Her shop is in Keldagrim-West.")
                player(CALM_TALK, "Well, show me what you do have then.")
                openShop(player, "vermundis_clothes_stall")
            }
            op("No, I'm just browsing.") { player(CALM_TALK, "No, I'm just browsing.") }
        }
    }
}

fun Player.gulldamarDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "Finest silver in all of Keldagrim, come and see!")
        options {
            op("Right, what do you have?") {
                player(CALM_TALK, "Right, what do you have?")
                npc(npc, HAPPY_TALKING, "Silver, what else!")
                openShop(player, "silver_cog_silver_stall")
            }
            op("Not interested, thanks.") { player(CALM_TALK, "No thanks.") }
        }
    }
}

fun Player.keldagrimStonemasonDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CALM_TALK, "Do you want to buy any stone for building? Or gold leaf?")
        label("stonemasonOps")
        options {
            op("Yes please") { openShop(player, "keldagrim_stonemason") }
            op("No thanks") { player(CALM_TALK, "No thanks.") }
            op("What kind of stone do you sell?") {
                player(CALM_TALK, "What kind of stone do you sell?")
                npc(npc, CALM_TALK, "A few kinds. Limestone, of course. Here in Keldagrim we're surrounded by the stuff so I can practically give it away! You'll be able to build some kinds of furniture out of that.")
                npc(npc, CALM_TALK, "Marble is much better, of course, but it costs a lot for me to get hold of it. You can make some beautiful pieces of furniture out of that.")
                npc(npc, CALM_TALK, "I also sell gold leaf, which can be used to decorate furniture made of marble or mahogany.")
                npc(npc, CALM_TALK, "Then for the very special furniture I sell these magic stones. Only the most skilled builders can work them, but they can create a few amazing pieces of furniture with them.")
                npc(npc, CALM_TALK, "So, do you want to buy anything?")
                goto("stonemasonOps")
            }
        }
    }
}

private fun DialogueBuilder.openShop(player: Player, shopKey: String) = exec { ShopsHandler.openShop(player, shopKey) }

@ServerStartupEvent
fun mapKeldagrimShopkeepers() {
    onNpcClick(HERVI, options = arrayOf("Talk-to")) { (player, npc) -> player.herviDialogue(npc) }
    onNpcClick(RANDIVOR, options = arrayOf("Talk-to")) { (player, npc) -> player.randivorDialogue(npc) }
    onNpcClick(SANTIRI, options = arrayOf("Talk-to")) { (player, npc) -> player.santiriDialogue(npc) }
    onNpcClick(SARO, options = arrayOf("Talk-to")) { (player, npc) -> player.saroDialogue(npc) }
    onNpcClick(VIGR, options = arrayOf("Talk-to")) { (player, npc) -> player.vigrDialogue(npc) }
    onNpcClick(TATI, options = arrayOf("Talk-to")) { (player, npc) -> player.tatiDialogue(npc) }
    onNpcClick(VERMUNDI, options = arrayOf("Talk-to")) { (player, npc) -> player.vermundiDialogue(npc) }
    onNpcClick(GULLDAMAR, options = arrayOf("Talk-to")) { (player, npc) -> player.gulldamarDialogue(npc) }
    onNpcClick(STONEMASON, options = arrayOf("Talk-to")) { (player, npc) -> player.keldagrimStonemasonDialogue(npc) }
}
