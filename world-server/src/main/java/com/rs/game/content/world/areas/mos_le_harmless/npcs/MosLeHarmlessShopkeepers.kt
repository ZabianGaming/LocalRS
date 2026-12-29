package com.rs.game.content.world.areas.mos_le_harmless.npcs

import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val CHARLEY = 3161
private const val SMITH = 3162
private const val JOE = 3163
private const val MAMA = 3164
private const val BOOK_O_PIRACY = 7144
private const val OTHER_INN = "the_other_inn_and(Harpoon Joe's House of 'Rum')"

// Source: OSRS wiki, Transcript:Charley, Transcript:Smith, Transcript:Joe and Transcript:Mama (standard dialogue).
// Without the Book o' Piracy, the pirates of Mos Le'Harmless speak only in pirate cant.
// Smith's cutlass sales are omitted.

private fun DialogueBuilder.pirateCant(player: Player, npc: NPC) {
    player(HAPPY_TALKING, "Hello!")
    npc(npc, CALM_TALK, "Arr? Be ye wantin' te go on account with our gang o' fillibusters?")
    npc(npc, CALM_TALK, "The powder monkey be takin' a caulk after gettin' rowdy on bumboo, so there be plenty of room for ye.")
    player(CONFUSED, "Riiiiight...")
    player(CONFUSED, "I'll just be over here if you need me.")
}

private fun Player.pirateConversation(npc: NPC, block: DialogueBuilder.() -> Unit) {
    val player = this
    startConversation {
        if (!player.inventory.containsItems(BOOK_O_PIRACY)) pirateCant(player, npc) else block()
    }
}

private fun DialogueBuilder.openShop(player: Player, shopKey: String) = exec { ShopsHandler.openShop(player, shopKey) }

fun Player.charleyDialogue(npc: NPC) {
    val player = this
    val lad = if (appearance.isMale) "lad" else "lass"
    pirateConversation(npc) {
        npc(npc, CALM_TALK, "I got fish, you got gold?")
        options {
            op("Yes.") {
                player(CALM_TALK, "Yes.")
                openShop(player, "two_feet_charleys_fish_shop")
            }
            op("Yes, but I don't want your fish.") {
                player(CALM_TALK, "Yes, but I don't want your fish.")
                npc(npc, CONFUSED, "Then what are ye doin' in a fish shop? Looking fer work?")
                player(CALM_TALK, "Possibly, do you have any quests?")
                npc(npc, CONFUSED, "I dunno, I haven't gone through the last catch yet. What sort of a fish is it?")
                player(FRUSTRATED, "A quest isn't a type of fish!")
                npc(npc, ANGRY, "Then I don't have any, and yer wastin' my time!")
            }
            op("What happened to your legs?") {
                player(CONFUSED, "What happened to your legs?")
                npc(npc, CALM_TALK, "Ye wanna know what happened to my legs?")
                npc(npc, ANGRY, "Yer too much of a lilly-livered, hat wearin' landlubber to know what happened to my legs!")
                player(ANGRY, "No I'm not! I've seen some freaky stuff! I can take it!")
                npc(npc, CALM_TALK, "All right, $lad, since yer so insistent, I'll tell ye.")
                npc(npc, CALM_TALK, "See, I was clingin' onto a barrel, me ship havin' just had an encounter with this albatross.")
                npc(npc, CALM_TALK, "The sea was thrashin' and wild, but not so wild that I didn't see the fins of some sharks closin' in on me.")
                npc(npc, CALM_TALK, "I managed to yank a sliver of wood from the barrel just as one of them grabbed me from below, but I slipped down the things throat by about two feet before I managed te kill it.")
                player(AMAZED, "How did you survive?")
                npc(npc, CALM_TALK, "A passin' ship saw the sharks and knew there would be survivors in the water. They sent a longboat and picked me up, but not before the sharks had taken off my legs.")
                npc(npc, CALM_TALK, "And that $lad is why they call me two feet Charley, because they found me jammed two feet down a shark's throat.")
                player(SAD_MILD, "I think I'm gonna be sick...")
                npc(npc, LAUGH, "I knew ye couldn't handle the truth!")
            }
        }
    }
}

fun Player.joeDialogue(npc: NPC) {
    val player = this
    pirateConversation(npc) {
        npc(npc, ANGRY, "Whadda ya want?")
        options {
            op("Whadda ya got?") {
                player(CALM_TALK, "Whadda ya got?")
                npc(npc, CALM_TALK, "We gots grog and we gots food. Here, take a look.")
                openShop(player, OTHER_INN)
            }
            op("Nothing! Honest!") {
                player(SCARED, "Nothing! Honest!")
                npc(npc, ANGRY, "Then stop takin' up me floor space!")
            }
            op("I wanted to know where you got that harpoon hand.") {
                player(CALM_TALK, "I wanted to know where you got that harpoon hand.")
                npc(npc, SKEPTICAL, "Yer new in town aintcha?")
                player(CALM_TALK, "Newish certainly.")
                npc(npc, CALM_TALK, "Well, if ye wants te hear the story, here goes.")
                npc(npc, CALM_TALK, "See, I was walkin' along the docks one day, and this fierce storm blew up.")
                npc(npc, CALM_TALK, "All of a sudden I turn an there, bearin' down on me is this albatross...")
                player(CALM_TALK, "Sorry to interrupt, but I would just like to clear something up.")
                npc(npc, FRUSTRATED, "What? I was just gettin' to the good bit.")
                player(CALM_TALK, "When I said 'I wanted to know where you got that harpoon hand', I meant where did you get it made, or buy it from?")
                npc(npc, ANGRY, "If ye don't wants to hear the story then I ain't gonna tell ye!")
            }
        }
    }
}

fun Player.mamaDialogue(npc: NPC) {
    val player = this
    pirateConversation(npc) {
        npc(npc, HAPPY_TALKING, "Hello stranger, you come for a drink?")
        player(CALM_TALK, "What sort of drinks do you have?")
        npc(npc, CALM_TALK, "We got some cold beers, some warm stews and some 'rum'.")
        player(SKEPTICAL, "Not, Captain Braindeath's 'rum'?")
        npc(npc, HAPPY_TALKING, "Yes! There was some sorta problem at the brewery, but they got it all sorted out now.")
        npc(npc, HAPPY_TALKING, "You wanna buy something?")
        openShop(player, OTHER_INN)
    }
}

fun Player.smithDialogue(npc: NPC) {
    val player = this
    pirateConversation(npc) {
        npc(npc, FRUSTRATED, "Yer standin' in me light stranger. Can I sell ye somethin' that'll make ye move?")
        options {
            op("Probably, let's see what you have.") {
                player(CALM_TALK, "Probably, let's see what you have.")
                openShop(player, "smithing_smiths_shop")
            }
            op("I doubt it.") {
                player(CALM_TALK, "I doubt it.")
                npc(npc, ANGRY, "Then move on stranger.")
            }
        }
    }
}

@ServerStartupEvent
fun mapMosLeHarmlessShopkeepers() {
    onNpcClick(CHARLEY, options = arrayOf("Talk-to")) { (player, npc) -> player.charleyDialogue(npc) }
    onNpcClick(JOE, options = arrayOf("Talk-to")) { (player, npc) -> player.joeDialogue(npc) }
    onNpcClick(MAMA, options = arrayOf("Talk-to")) { (player, npc) -> player.mamaDialogue(npc) }
    onNpcClick(SMITH, options = arrayOf("Talk-to")) { (player, npc) -> player.smithDialogue(npc) }
}
