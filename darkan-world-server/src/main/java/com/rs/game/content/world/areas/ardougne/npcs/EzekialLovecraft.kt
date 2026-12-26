package com.rs.game.content.world.areas.ardougne.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val EZEKIAL_LOVECRAFT = 4856

// Source: OSRS wiki, Transcript:Ezekial Lovecraft (standard dialogue).
fun Player.ezekialLovecraftDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("ezekialStart")
        npc(npc, HAPPY_TALKING, "Well hello there; welcome to our little village. Pray, stay awhile.")
        options {
            op("You know, you sound just like the mayor?") {
                player(CALM_TALK, "You know, you sound just like the mayor?")
                npc(npc, AMAZED, "Really? That's the nicest thing anyone has ever said.")
                npc(npc, HAPPY_TALKING, "I admire him a great deal. He works so hard for this town.")
                player(CALM_TALK, "You look like him as well?")
                npc(npc, CONFUSED, "Hmm, I don't think I do.")
                player(CALM_TALK, "No really, what with the unhealthy skin tone and bulging eyes. The resemblance is uncanny.")
                npc(npc, CALM_TALK, "Well, I haven't spoken to him in a while.  I don't get out much.")
                player(SKEPTICAL, "I can see why.")
                npc(npc, HAPPY_TALKING, "Maybe the Mayor has finally seen how much I admire him and has grown to admire me?")
                player(SKEPTICAL, "Anything's possible I suppose. Wait a minute, you mean you've always looked that odd?")
                npc(npc, ANGRY, "Hey, I resent that!")
                player(CALM_TALK, "I'm sorry, it's just...  Nevermind.")
                goto("ezekialStart")
            }
            op("What do you do here?") {
                player(CALM_TALK, "What do you do here?")
                npc(npc, CALM_TALK, "I supply the local fishermen with the tools and bait they need to do their job.")
                player(CALM_TALK, "Interesting. Have you been doing it long?")
                npc(npc, HAPPY_TALKING, "Why yes, all of my life.  I took over from my father, who inherited the business from his father and so on.")
                npc(npc, HAPPY_TALKING, "In fact, there have been Lovecraft's selling bait for over ten generations.")
                player(AMAZED, "Wow, that's some lineage.")
                npc(npc, HAPPY_TALKING, "Oh yes, we have a long and interesting family history. For one reason or another the Lovecraft's have always been bait sellers or writers.")
                player(CALM_TALK, "Hmm, yes well. I'm sure it's all fascinating, but I...")
                npc(npc, TALKING_ALOT, "Oh very, very fascinating, for instance my great grandfather Howard...")
                player(CALM_TALK, "Yawn. Oh, I'm sorry but I really must be getting on. I think my giraffe needs feeding.")
                npc(npc, CONFUSED, "Your?")
                player(CALM_TALK, "Giraffe. Sorry, but he gets cranky without enough sugar. Bye now!")
                npc(npc, CONFUSED, "Oh right, goodbye.")
            }
            op("Can I buy some fishing supplies please?") {
                player(CALM_TALK, "Can I buy some fishing supplies please?")
                exec { ShopsHandler.openShop(player, "lovecrafts_tackle") }
            }
            op("You are a bit too strange for me. Bye.") {
                player(SKEPTICAL, "You are a bit too strange for me. Bye.")
                npc(npc, SAD_MILD, "Sniff. Yes, everyone says that.")
            }
        }
    }
}

@ServerStartupEvent
fun mapEzekialLovecraft() {
    onNpcClick(EZEKIAL_LOVECRAFT, options = arrayOf("Talk-to")) { (player, npc) -> player.ezekialLovecraftDialogue(npc) }
}
