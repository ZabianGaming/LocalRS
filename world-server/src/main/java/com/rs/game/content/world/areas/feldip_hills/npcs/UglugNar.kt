package com.rs.game.content.world.areas.feldip_hills.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val UGLUG_NAR = 2039

// Source: OSRS wiki, Transcript:Uglug Nar (before and after Zogre Flesh Eaters).
// Layered: Zogre Flesh Eaters is not implemented. After the quest his shop is treated as unlocked,
// matching his Trade option; selling him Relicym's balm to unlock it is left for when the quest exists.
fun Player.uglugNarDialogue(npc: NPC) {
    val player = this
    startConversation {
        if (player.isQuestComplete(Quest.ZOGRE_FLESH_EATERS)) {
            options {
                op("Hello again.") {
                    player(HAPPY_TALKING, "Hello again.")
                    npc(npc, HAPPY_TALKING, "Hey yous creature...yous did good fings gedin that glug-glugs for da sickies! All is ogries pepels are not gettin dead cos of you.")
                }
                op("What are you selling?") {
                    player(CALM_TALK, "What are you selling?")
                    npc(npc, HAPPY_TALKING, "Me's showin' you da stufsies for yous creatures!")
                    exec { ShopsHandler.openShop(player, "uglugs_stuffsies") }
                }
                op("Ok, thanks.") { player(CALM_TALK, "Ok, thanks.") }
            }
        } else {
            options {
                op("Hey, what's going on here?") {
                    player(CONFUSED, "Hey, what's going on here?")
                    npc(npc, SAD, "Dem's dead ogre's come out of da ground...dey's makin' da rest of us into sick-uns ...and dead-uns.")
                    player(WORRIED, "That doesn't sound good!")
                    npc(npc, CALM_TALK, "Grish want's da person go down der - see what's what!")
                }
                op("What are you selling?") {
                    npc(npc, CALM_TALK, "Me's not got no glug-glugs to sell, yous bring me da sickies glug-glug den me's open da stufsies for ya.")
                }
                op("Ok, thanks.") { player(CALM_TALK, "Ok, thanks.") }
            }
        }
    }
}

@ServerStartupEvent
fun mapUglugNar() {
    onNpcClick(UGLUG_NAR, options = arrayOf("Talk-to")) { (player, npc) -> player.uglugNarDialogue(npc) }
}
