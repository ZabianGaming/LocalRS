package com.rs.game.content.world.areas.taverley.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.shop.ShopsHandler

private const val MAGESTIX = 14866
private const val MESS_SERGEANT_RAMSEY = 14881

// Source: RS3 wiki, Transcript:Magestix (historical dialogue, the closest to this game; no OSRS page).
fun Player.magestixDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, HAPPY_TALKING, "If you want to bring forth magical creatures from the ether, you've come to the right place!")
        label("magestixOps")
        options {
            op("I need summoning supplies.") {
                exec { ShopsHandler.openShop(player, "taverly_summoning_shop") }
            }
            op("Tell me more about summoning.") {
                npc(npc, CALM_TALK, "There is another world, beside this one. That world is filled with wondrous creatures, great and small. Summoning is the art of drawing those creatures forth to serve you. By combining rare reagents with our spirit shards, you can create pouches to perform this act.")
                goto("magestixOps")
            }
        }
    }
}

private val RAMSEY_GREETINGS = arrayOf(
    "Where is the library? What am I saying? I mean where is the cheese? Can I help you?",
    "Where is the grapefruit? Has anyone seen my grapefruit? Can I help you?",
    "What happened to the meat I've been stacking? Who took it? Can I help you?",
    "I had a tray of hors d'oevres here a moment ago! Where are they? Can I help you?",
    "Where are my trousers? Oh! I'm wearing them! Can I help you?",
    "Where is the mouse? This recipe requires a mouse! Wait, not a mouse, a moose! Wait, not a moose, some mousse! Can I help you?",
)

// Source: RS3 wiki, Transcript:Cook Ramsey (Mess Sergeant Ramsey in the Pick and Lute; no OSRS page).
// The later "skill menu" tutorial option is omitted.
fun Player.messSergeantRamseyDialogue(npc: NPC) {
    val player = this
    startConversation {
        npc(npc, CONFUSED, RAMSEY_GREETINGS[Utils.random(RAMSEY_GREETINGS.size)])
        options {
            op("I need cooking supplies.") {
                exec { ShopsHandler.openShop(player, "mess_sergeant_ramseys_cooking_supplies_shop") }
            }
            op("Tell me more about cooking.") {
                npc(npc, CALM_TALK, "Cooking is how you turn all of your fine but inedible ingredients into something you can eat. Eating is important, especially when you've been wounded in battle.")
                npc(npc, CALM_TALK, "You'll find a lot of food items in the world. Cook everything you find! Cook things that seem like no one would ever eat them.")
                npc(npc, CALM_TALK, "The only way to get better at it is to practice. So cook all the fish you catch, all the potatoes you grow, and your skill will improve.")
                npc(npc, CALM_TALK, "Better cooks make better food, but of course you need better ingredients. Fishing and farming can help you with that.")
            }
            op("Farewell.")
        }
    }
}

@ServerStartupEvent
fun mapTaverleyShopkeepers() {
    onNpcClick(MAGESTIX, options = arrayOf("Talk-to")) { (player, npc) -> player.magestixDialogue(npc) }
    onNpcClick(MESS_SERGEANT_RAMSEY, options = arrayOf("Talk-to")) { (player, npc) -> player.messSergeantRamseyDialogue(npc) }
}
