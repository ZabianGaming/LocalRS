package com.rs.game.content.world.areas.keldagrim.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Audmann (standard dialogue).
fun Player.audmannDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Oh, don't bother me human.")
        player(CONFUSED, "Why not? What's wrong?")
        npc(npc, CALM_TALK, "You are wrong, human. Your attire is outrageous. Your presence is obnoxious.")
        player(CONFUSED, "What? What are you saying?")
        npc(npc, CALM_TALK, "I'm saying you're in my way.")
    }
}

// Source: OSRS wiki, Transcript:Bentamir (standard dialogue).
fun Player.bentamirDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Do you mind? You're in my home.")
        player(CONFUSED, "I'm sorry, should I have knocked?")
        npc(npc, CALM_TALK, "Very funny, human.")
        npc(npc, CALM_TALK, "We can't all live in plush houses, you know. But that doesn't mean us mining dwarves don't work hard.")
        player(CONFUSED, "Where do you do your mining?")
        npc(npc, CALM_TALK, "Normally the coal mine to the north. We need a lot of coal to keep our steam engines going, you know.")
        player(CONFUSED, "Can I do a bit of mining there as well?")
        npc(npc, CALM_TALK, "I'm not sure, but as long as no one notices I don't think anyone is going to care.")
    }
}

// Source: OSRS wiki, Transcript:Blasidar the sculptor (standard dialogue).
fun Player.blasidarTheSculptorDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "The new statue looks beautiful, don't you agree?")
        player(CALM_TALK, "Oh yes, quite.")
        npc(npc, CALM_TALK, "My finest piece of work, without a doubt.")
        player(CONFUSED, "Say, I was wondering, did you do the statues down in the mines as well?")
        npc(npc, CALM_TALK, "What, out with the trolls?")
        npc(npc, CALM_TALK, "If only! But no, they've been there for many thousands of years, actually. Been there before dwarven recorded history.")
        player(CALM_TALK, "No no, I'm sure they weren't there before!")
        npc(npc, CALM_TALK, "Of course they were, don't be silly!")
        player(CALM_TALK, "Alright... my mistake then.")
    }
}

// Source: OSRS wiki, Transcript:Dwarven Engineer (standard dialogue).
fun Player.dwarvenEngineerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I wish you'd just leave me alone.")
        player(CONFUSED, "Why, what's wrong?")
        npc(npc, CALM_TALK, "I was a great engineer once. Still am actually.")
        npc(npc, CALM_TALK, "They just don't let me do the work I do best anymore.")
        player(CONFUSED, "What do you do then?")
        npc(npc, CALM_TALK, "I'm an assistant in this shop. I get all the lousy jobs too.")
        player(CALM_TALK, "Well, I'm sorry to hear that.")
    }
}

// Source: OSRS wiki, Transcript:Factory Manager (standard dialogue).
fun Player.factoryManagerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Don't bother me, can't you see I'm busy?")
        player(CONFUSED, "No, I can't... can I go into the factory?")
        npc(npc, CALM_TALK, "You can go in. The Consortium, in their infinite wisdom, has decided to open up the factory to all and sundry.")
        player(CONFUSED, "How come?")
        npc(npc, CALM_TALK, "We've built a new blast furnace and always have a shortage of people to work on it.")
        player(CALM_TALK, "I'll have a look, thanks.")
        npc(npc, CALM_TALK, "Just don't go causing any trouble, I still run this factory!")
    }
}

// Source: OSRS wiki, Transcript:Factory Worker (standard dialogue).
fun Player.factoryWorkerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "I'm sorry, I'm looking for the blast furnace?")
        npc(npc, CALM_TALK, "Do I look like a guide to you?")
        player(CONFUSED, "No, you look like a hard-working dwarf, but can you please tell me where the blast furnace is?")
        npc(npc, CALM_TALK, "Alright, just head down the stairs, it's easy to find.")
        player(CALM_TALK, "Thanks.")
    }
}

// Source: OSRS wiki, Transcript:Inn Keeper (standard dialogue).
fun Player.innKeeperDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Welcome to the King's Axe inn! What can I help you with?")
        player(CONFUSED, "Can I have some beer please?")
        npc(npc, CALM_TALK, "Go to the bar downstairs. I only deal with residents.")
        player(CONFUSED, "Residents? People live here?")
        npc(npc, CALM_TALK, "No, just guests that stay the night.")
    }
}

// Source: OSRS wiki, Transcript:Professor Manglethorp (standard dialogue).
fun Player.professorManglethorpDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Fascinating, fascinating. It's remarkable what these young dwarves have managed to create. Oh, hello young ${if (player.appearance.isMale) "man" else "woman"}.")
        player(CONFUSED, "Hello, what's a gnome like you doing in a place like this?")
        npc(npc, CALM_TALK, "Ah, well I have been sent by King to talk with the dwarves here and find out more about their recent advances in technology.")
        player(CONFUSED, "Found anything interesting?")
        npc(npc, CALM_TALK, "The rideable carts are a very handy way to get to mining sites, and the Blast Furnace is a magnificent beast of a machine.")
        player(CALM_TALK, "I'll have a look, thanks.")
    }
}

// Source: OSRS wiki, Transcript:Reinald (standard dialogue).
fun Player.reinaldDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Welcome to my home. Is there anything you wanted?")
        player(CONFUSED, "Nothing in particular. Got any sightseeing tips?")
        npc(npc, CALM_TALK, "No, I'm just a factory worker. Don't do tours.")
        player(CALM_TALK, "This doesn't look like a factory.")
        npc(npc, CALM_TALK, "This is my home. I'm off-duty.")
    }
}

// Source: OSRS wiki, Transcript:Rind the gardener (standard dialogue).
fun Player.rindTheGardenerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Come to visit my garden then, have you, human?")
        label("ops1")
        options {
            op("This is your garden?") {
                player(CONFUSED, "This is your garden?")
                npc(npc, CALM_TALK, "No no, not quite. But I do look after it. It's the palace garden, you see. I keep it tidy, keep it living.")
                npc(npc, CALM_TALK, "It's hard to grow much on these hard rocks deep beneath these mountains, you know.")
                player(CONFUSED, "I can imagine. Where do you get all your food from? Or even the soil for this garden?")
                npc(npc, CALM_TALK, "We can grow a little food underground, but most of it comes from the extensive steamcart network that runs beneath the earth.")
                npc(npc, CALM_TALK, "In the Era of Kings, many centuries ago, it was harder of course. Our steam technology was not developed as far yet and getting fresh supplies of food was always a problem.")
                npc(npc, CALM_TALK, "Oh, I'm not boring you, am I?")
                label("ops2")
                options {
                    op("Not at all!") {
                        player(CALM_TALK, "Not at all! Please, go on!")
                        npc(npc, CALM_TALK, "Oh yes, as I was saying, it was difficult to make a decent living here. I'm afraid this garden was rather neglected during that time.")
                        player(CONFUSED, "Why did you dwarves stay so deep under ground, then? Why not simply go above ground?")
                        npc(npc, CALM_TALK, "What, with the wars raging up there?")
                        npc(npc, CALM_TALK, "We dwarves went underground a long time ago, see. For a while the city of Keldagrim was completely cut off from the rest of Gielinor simply waiting out the wars of the humans and the gods.")
                        npc(npc, CALM_TALK, "This made it hard, though, to determine when the wars above the ground were over. Perhaps Keldagrim had remained hidden for far too long.")
                        npc(npc, CALM_TALK, "Only when King Alvis heroically defended the city against an invasion of trolls did we dare to venture out and see how much the world had changed.")
                        npc(npc, CALM_TALK, "Of course, after that...")
                        npc(npc, CALM_TALK, "Ah well, enough history lessons I should say. I must really get back to my gardening.")
                        player(CALM_TALK, "Thanks for the info!")
                    }
                    op("A little, yes.") {
                        player(CALM_TALK, "A little, yes. I don't really know what all this has to do with anything.")
                        npc(npc, CALM_TALK, "I suppose it doesn't, really, it's just the mumblings of an old dwarf.")
                    }
                }
            }
            op("Not really, no.") {
                player(CALM_TALK, "Not really, no.")
                npc(npc, CALM_TALK, "Oh, alright then.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Rowdy dwarf (standard dialogue).
fun Player.rowdyDwarfDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Get OUT of my WAY!")
    }
}

// Source: OSRS wiki, Transcript:The Beast (standard dialogue).
fun Player.theBeastDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello, The Beast! Why do they call you that?")
        npc(npc, CALM_TALK, "...")
        player(CALM_TALK, "Oh, I see.")
    }
}

// Source: OSRS wiki, Transcript:Tombar (standard dialogue).
fun Player.tombarDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Say, aren't you a bit tall for a dwarf?")
        npc(npc, CALM_TALK, "Was there anything in particular you wanted?")
        label("ops1")
        options {
            op("I'd like a quest please.") {
                player(CALM_TALK, "I'd like a quest please.")
                npc(npc, CALM_TALK, "I have nothing to do for you, I'm afraid. Ask around town, though, there are always people who need some work done around here.")
            }
            op("No, I just like talking to strangers.") {
                player(CALM_TALK, "No, I just like talking to strangers.")
                npc(npc, CALM_TALK, "Well I don't.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Ulifed (standard dialogue).
fun Player.ulifedDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Say, aren't you the human who got arrested here the other day, by the boat?")
        player(CALM_TALK, "Yes, but we cleared up the whole situation.")
        npc(npc, CALM_TALK, "Right, right.")
    }
}

// Source: OSRS wiki, Transcript:Wemund (standard dialogue).
fun Player.wemundDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What can I interest you in? Need any pipes? I make very sturdy pipes.")
        player(CONFUSED, "No, not really... what kind of shop is this anyway?")
        npc(npc, CALM_TALK, "Why, it's Wemund's Wrench Warehouse. Wemund, that's me.")
        npc(npc, CALM_TALK, "I don't really sell just wrenches, you know, I sell anything related to the maintenance of dwarven steam machines.")
        npc(npc, CALM_TALK, "Sometimes I do repair work as well. Or I send my assistant.")
        player(CONFUSED, "Who's he then?")
        npc(npc, CALM_TALK, "Oh, he's right over there... used to work in the mines to the south, poor lad. Made a bit of a mess of things I believe.")
        npc(npc, CALM_TALK, "So what'll it be then? Got any ship engines to repair?")
        player(CALM_TALK, "Thanks, but I don't think your services are required.")
    }
}

// Source: OSRS wiki, Transcript:Black Guard Berserker (standard dialogue).
fun Player.blackGuardBerserkerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(5)) {
            0 -> {
                npc(npc, CALM_TALK, "Obey the law!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Stay out of trouble!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Out of the way, human!")
            }
            3 -> {
                npc(npc, CALM_TALK, "I'm keeping an eye on you!")
            }
            4 -> {
                simple("The guard ignores you.")
            }
        }
    }
}

@ServerStartupEvent
fun mapKeldagrimNpcs() {
    onNpcClick(2201, options = arrayOf("Talk-to")) { (player, npc) -> player.audmannDialogue(npc) }
    onNpcClick(2192, options = arrayOf("Talk-to")) { (player, npc) -> player.bentamirDialogue(npc) }
    onNpcClick(2141, options = arrayOf("Talk-to")) { (player, npc) -> player.blasidarTheSculptorDialogue(npc) }
    onNpcClick(1840, options = arrayOf("Talk-to")) { (player, npc) -> player.dwarvenEngineerDialogue(npc) }
    onNpcClick(2171, options = arrayOf("Talk-to")) { (player, npc) -> player.factoryManagerDialogue(npc) }
    onNpcClick(2172, 2173, 2174, 2175, options = arrayOf("Talk-to")) { (player, npc) -> player.factoryWorkerDialogue(npc) }
    onNpcClick(2177, options = arrayOf("Talk-to")) { (player, npc) -> player.innKeeperDialogue(npc) }
    onNpcClick(4583, options = arrayOf("Talk-to")) { (player, npc) -> player.professorManglethorpDialogue(npc) }
    onNpcClick(2194, options = arrayOf("Talk-to")) { (player, npc) -> player.reinaldDialogue(npc) }
    onNpcClick(2170, options = arrayOf("Talk-to")) { (player, npc) -> player.rindTheGardenerDialogue(npc) }
    onNpcClick(2187, options = arrayOf("Talk-to")) { (player, npc) -> player.rowdyDwarfDialogue(npc) }
    onNpcClick(2941, options = arrayOf("Talk-to")) { (player, npc) -> player.theBeastDialogue(npc) }
    onNpcClick(2199, options = arrayOf("Talk-to")) { (player, npc) -> player.tombarDialogue(npc) }
    onNpcClick(2193, options = arrayOf("Talk-to")) { (player, npc) -> player.ulifedDialogue(npc) }
    onNpcClick(2155, options = arrayOf("Talk-to")) { (player, npc) -> player.wemundDialogue(npc) }
    onNpcClick(2134, 2135, 2136, options = arrayOf("Talk-to")) { (player, npc) -> player.blackGuardBerserkerDialogue(npc) }
}
