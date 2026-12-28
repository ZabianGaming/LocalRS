package com.rs.game.content.world.areas.global.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.content.world.areas.fremennik_isles.getFremennikName
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.lib.util.Utils
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: OSRS wiki, Transcript:Army Commander (standard dialogue).
fun Player.armyCommanderDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "All those penguins, what are they doing?")
        npc(npc, CALM_TALK, "Ah, they are doing drills! Getting ready for the invasion. What a glorious day that will be!")
        player(CALM_TALK, "Invasion? Of...")
        npc(npc, CALM_TALK, "Yes, yes, I know we all get excited. But, I need you to get out of the way. Move along!")
    }
}

// Source: OSRS wiki, Transcript:Bailey (standard dialogue).
fun Player.baileyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello Bailey.")
        npc(npc, CALM_TALK, "Well, hello again, ${player.displayName}. What brings you back out here?")
        player(CALM_TALK, "Just looking around.")
        npc(npc, CALM_TALK, "Well, be very careful out there! Those dratted slugs have been joined by giant lobsters!")
    }
}

// Source: OSRS wiki, Transcript:Beigarth (standard dialogue).
fun Player.beigarthDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "If only that gigantic snake hadn't moved in.")
    }
}

// Source: OSRS wiki, Transcript:Bonafido (standard dialogue).
fun Player.bonafidoDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.TOWER_OF_LIFE)) {
            player(CONFUSED, "You still hangin' around the tower?")
            npc(npc, CALM_TALK, "Yeah, we need another job. But til then, we figured we may as well wait ta see what else would turns up.")
            player(CALM_TALK, "Fair enough.")
        } else {
            player(CALM_TALK, "Hi there.")
            npc(npc, CALM_TALK, "A'up, mate, how's it gowin'?")
            player(CALM_TALK, "Not bad, thank you.")
            player(CONFUSED, "What are you building here?")
            npc(npc, CALM_TALK, "Nowt at moment. We're on strike!")
            player(CONFUSED, "You're on strike? Whatever for?")
            npc(npc, CALM_TALK, "Those strange alchemists are up ta somefin', best go ta one ov 'em.")
            player(CALM_TALK, "Oh, okay.")
        }
    }
}

// Source: OSRS wiki, Transcript:Brother Althric (standard dialogue).
fun Player.brotherAlthricDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Very nice rosebushes you have here.")
        npc(npc, CALM_TALK, "Yes, it has taken me many long hours in this garden to bring them to this state of near-perfection.")
    }
}

// Source: OSRS wiki, Transcript:Captain Braindeath (standard dialogue).
fun Player.captainBraindeathDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Fancy some 'rum', ${if (player.appearance.isMale) "lad" else "lass"}? It's still fresh. Well, fresh-ish...")
        player(CALM_TALK, "No... I think I'll pass.")
    }
}

// Source: OSRS wiki, Transcript:Captain Donnie (standard dialogue).
fun Player.captainDonnieDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hey! You!")
        player(CONFUSED, "Who? Me?")
        npc(npc, CALM_TALK, "Aye! Ye!")
        npc(npc, CALM_TALK, "Got any more rum?")
        player(CONFUSED, "What happens if I don't?")
        npc(npc, CALM_TALK, "Then I'll clap ye in Runes!")
        player(CONFUSED, "Don't you mean clap me in irons?")
        npc(npc, CALM_TALK, "No lad, not irons, Runes!")
        npc(npc, CALM_TALK, "We upgraded last week.")
        player(CONFUSED, "Ok, well it's a good job that I have some over here isn't it?")
        npc(npc, CALM_TALK, "Arr, yer a good lad...")
    }
}

// Source: OSRS wiki, Transcript:Chief Tess (standard dialogue).
fun Player.chiefTessDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What you want, skinny creature?")
        label("ops1")
        options {
            op("What is this place?") {
                player(CONFUSED, "What is this place?")
                npc(npc, CALM_TALK, "Dis our home. It comfy, though we thinking of maybe getting more space up on land, above. But silly Corsair men live up there an' think dey own whole place.")
                npc(npc, CALM_TALK, "Maybe one day dat gonna change. Tess got plans.")
                player(CALM_TALK, "Thanks.")
            }
            op("I'll leave you alone, sorry.") {
                player(CALM_TALK, "I'll leave you alone, sorry.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Creakyknees (standard dialogue).
fun Player.creakykneesDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Where did you get that lens?")
        npc(npc, CALM_TALK, "From that strange metal thing up on the hill.")
        player(CALM_TALK, "You should give that back!")
        npc(npc, CALM_TALK, "Even if it's cracked?")
        player(CALM_TALK, "Ah, well, I suppose it's of no use. But, still.")
    }
}

// Source: OSRS wiki, Transcript:Cuffs (standard dialogue).
fun Player.cuffsDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello. Nice day for a walk, isn't it?")
        npc(npc, CALM_TALK, "A walk? Oh yes, that's what we're doing. We're just out here for a walk.")
        player(CALM_TALK, "I'm glad you're just out here for a walk. A more suspicious person would think you were waiting here to attack weak-looking travellers.")
        npc(npc, CALM_TALK, "Nope, we'd never do anything like that. Just a band of innocent walkers, that's us.")
        player(CALM_TALK, "Alright, have a nice walk.")
    }
}

// Source: OSRS wiki, Transcript:Donovan the Family Handyman (standard dialogue).
fun Player.donovanTheFamilyHandymanDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I have no interest in talking to gawkers.")
    }
}

// Source: OSRS wiki, Transcript:Greasycheeks (standard dialogue).
fun Player.greasycheeksDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello.")
        npc(npc, CALM_TALK, "Shush! I'm concentrating.")
        player(CALM_TALK, "Oh, sorry.")
    }
}

// Source: OSRS wiki, Transcript:Hobbes (standard dialogue).
fun Player.hobbesDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "This is private property! Please leave!")
    }
}

// Source: OSRS wiki, Transcript:Jeff (standard dialogue).
fun Player.jeffDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Tell me, is the guard still watching us?")
        player(CONFUSED, "Why would you care if there's a guard watching you?")
        npc(npc, CALM_TALK, "Oh, forget it.")
    }
}

// Source: OSRS wiki, Transcript:Khazard warlord (standard dialogue).
fun Player.khazardWarlordDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello, how are you?")
        npc(npc, CALM_TALK, "Don't speak to me you insignificant wretch! Die in the name of Khazard!")
    }
}

// Source: OSRS wiki, Transcript:Louisa (standard dialogue).
fun Player.louisaDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I'm far too upset to talk to random people right now.")
    }
}

// Source: OSRS wiki, Transcript:Mazion (standard dialogue).
fun Player.mazionDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(3)) {
            0 -> {
                npc(npc, CALM_TALK, "Nice weather we're having today!")
            }
            1 -> {
                npc(npc, CALM_TALK, "Hello ${player.displayName}, fine day today!")
            }
            2 -> {
                npc(npc, CALM_TALK, "Please leave me alone, a parrot stole my banana.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Meegle (standard dialogue).
fun Player.meegleDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "So what do you do?")
        npc(npc, CALM_TALK, "I breed Terrorbirds.")
        player(CONFUSED, "Why are they called Terrorbirds?")
        npc(npc, CALM_TALK, "Well, they're supposed to look terrifying but I think they are rather cute.")
        player(CALM_TALK, "I'm sure they are cute, unless they are biting your arm off.")
        npc(npc, CALM_TALK, "Oh they'd never do that - unless I tell them to, of course.")
        player(CALM_TALK, "I'd better stay on your good side then!")
    }
}

// Source: OSRS wiki, Transcript:Metarialus (standard dialogue).
fun Player.metarialusDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello, I wonder if you could help me on this whole brewing thing...")
        npc(npc, CALM_TALK, "Woooo wooo wooooo woooo.")
    }
}

// Source: OSRS wiki, Transcript:Narf (standard dialogue).
fun Player.narfDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "That's a funny name you've got.")
        npc(npc, CALM_TALK, "'Narf'? You think that's funny? At least I don't call myself ${player.displayName}! Where did you get a name like that?")
        player(CALM_TALK, "It seemed like a good idea at the time!")
        npc(npc, CALM_TALK, "Bah!")
    }
}

// Source: OSRS wiki, Transcript:Ogre chieftain (standard dialogue).
fun Player.ogreChieftainDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Grrr! Go away from me, vermin!")
    }
}

// Source: OSRS wiki, Transcript:Pierre (standard dialogue).
fun Player.pierreDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "The guards told me not to talk to anyone.")
    }
}

// Source: OSRS wiki, Transcript:Private Paldon (standard dialogue).
fun Player.privatePaldonDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi.")
        npc(npc, CALM_TALK, "Shhh. Don't talk to me.")
        player(CONFUSED, "What? Why?")
        npc(npc, CALM_TALK, "If I'm seen slacking off by talking to you, I'll be in deep trouble!")
        player(CALM_TALK, "Oh... Sorry.")
    }
}

// Source: OSRS wiki, Transcript:Private Pendron (standard dialogue).
fun Player.privatePendronDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi there.")
        npc(npc, CALM_TALK, "Don't suppose you've seen a battleaxe around here?")
        player(CALM_TALK, "A battleaxe? Nope, afraid not.")
        npc(npc, CALM_TALK, "The captain is going to kill me if he finds out I've lost my weapon.")
    }
}

// Source: OSRS wiki, Transcript:Private Pierreb (standard dialogue).
fun Player.privatePierrebDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello. So you're just a private?")
        npc(npc, CALM_TALK, "Show some respect! It's more than you'll achieve.")
        player(CALM_TALK, "I beg to differ. I'm in perfect shape!")
        npc(npc, CALM_TALK, "Prove it!")
        player(CONFUSED, "How?")
        npc(npc, CALM_TALK, "Give me five star-jumps!")
        npc(npc, CALM_TALK, "Five sit-ups.")
        npc(npc, CALM_TALK, "Run on the spot!")
        npc(npc, CALM_TALK, "Okay. Maybe you have what it takes. Best you speak with the captain.")
    }
}

// Source: OSRS wiki, Transcript:Professor Onglewip (standard dialogue).
fun Player.professorOnglewipDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Do you live here too?")
        npc(npc, CALM_TALK, "Oh no, I come from the Gnome Stronghold. I've been sent here by King Narnode to learn about human magics.")
        player(CONFUSED, "So where's this Gnome Stronghold?")
        npc(npc, CALM_TALK, "It's in the North West of the continent - a long way away. You should visit us there some time. The food's great, and the company's delightful.")
        player(CALM_TALK, "I'll try and make time for it. Sounds like a nice place.")
        npc(npc, CALM_TALK, "Well, it's full of gnomes. How much nicer could it be?")
    }
}

// Source: OSRS wiki, Transcript:Schoolboy (standard dialogue).
fun Player.schoolboyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(9)) {
            0 -> {
                npc(npc, CALM_TALK, "*sniff* They won't let me take an arrowhead as a souvenir.")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wonder what they're doing behind that rope.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Can you find my teacher? I need the toilet!")
            }
            3 -> {
                npc(npc, CALM_TALK, "*cough* It's so dusty in here.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Teacher! Can we go to the Natural History exhibit now?")
            }
            5 -> {
                npc(npc, CALM_TALK, "Maz...Zar...Za-mor-ak is bestest!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I wanna be an archaeologist when I grow up!")
            }
            7 -> {
                npc(npc, CALM_TALK, "Yaaay! A day off school.")
            }
            8 -> {
                npc(npc, CALM_TALK, "Sada...Sram...Sa-ra-do-min is bestest!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Schoolgirl (standard dialogue).
fun Player.schoolgirlDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        when (Utils.random(9)) {
            0 -> {
                npc(npc, CALM_TALK, "*sniff* They won't let me take an arrowhead as a souvenir.")
            }
            1 -> {
                npc(npc, CALM_TALK, "I wonder what they're doing behind that rope.")
            }
            2 -> {
                npc(npc, CALM_TALK, "Can you find my teacher? I need the toilet!")
            }
            3 -> {
                npc(npc, CALM_TALK, "*cough* It's so dusty in here.")
            }
            4 -> {
                npc(npc, CALM_TALK, "Teacher! Can we go to the Natural History exhibit now?")
            }
            5 -> {
                npc(npc, CALM_TALK, "Maz...Zar...Za-mor-ak is bestest!")
            }
            6 -> {
                npc(npc, CALM_TALK, "I wanna be an archaeologist when I grow up!")
            }
            7 -> {
                npc(npc, CALM_TALK, "Yaaay! A day off school.")
            }
            8 -> {
                npc(npc, CALM_TALK, "Sada...Sram...Sa-ra-do-min is bestest!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Sir Kay (standard dialogue).
fun Player.sirKayDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.MERLINS_CRYSTAL)) {
            npc(npc, CALM_TALK, "Good morrow!")
            npc(npc, CALM_TALK, "Sir Knight! Many thanks for your assistance in restoring Merlin to his former freedom!")
        } else {
            npc(npc, CALM_TALK, "Good morrow!")
            player(CONFUSED, "Morning. Know where an adventurer has to go to find a quest around here?")
            npc(npc, CALM_TALK, "An adventurer eh? There is no service finer than serving the bountiful King Arthur, and I happen to know there's an important quest to fulfill.")
        }
    }
}

// Source: OSRS wiki, Transcript:Sir Pelleas (standard dialogue).
fun Player.sirPelleasDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.MERLINS_CRYSTAL)) {
            npc(npc, CALM_TALK, "Greetings to the court of King Arthur!")
            npc(npc, CALM_TALK, "You are a very talented Knight indeed to have freed Merlin so quickly. You have all of our gratitude.")
        } else {
            npc(npc, CALM_TALK, "Greetings to the court of King Arthur!")
            player(CONFUSED, "Hello. I'm looking for a quest. Who should I talk to?")
            npc(npc, CALM_TALK, "King Arthur will let you know. I believe he has a quest at the moment.")
        }
    }
}

// Source: OSRS wiki, Transcript:Smellytoes (standard dialogue).
fun Player.smellytoesDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hi there.")
        npc(npc, CALM_TALK, "Hey, ids me matesh!")
        player(CONFUSED, "Sorry, have we met?")
        npc(npc, CALM_TALK, "Yeah! you wazsh wiv me in dat pub overy by hill!")
        player(CALM_TALK, "I have no idea what you're going on about.")
        npc(npc, CALM_TALK, "Glad yeeash remembers.")
    }
}

// Source: OSRS wiki, Transcript:Stanford (standard dialogue).
fun Player.stanfordDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Have you no shame? We are all grieving at the moment.")
    }
}

// Source: RS3 wiki, Transcript:Wiglaf (standard dialogue).
fun Player.wiglafDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "I'm sorry, I'm really busy. Maybe next time?")
    }
}

// Source: RS3 wiki, Transcript:Wizard Shug (standard dialogue).
fun Player.wizardShugDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hello?")
        npc(npc, CALM_TALK, "Zzz zzz zzzzz")
        player(CALM_TALK, "He's out like a light.")
    }
}

// Source: OSRS wiki, Transcript:Zandar Horfyre (standard dialogue).
fun Player.zandarHorfyreDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Who are you?")
        npc(npc, CALM_TALK, "My name is Zandar Horfyre, and you ${player.displayName} are trespassing in my tower, not to mention attacking my students! I thank you to leave immediately!")
        label("ops1")
        options {
            op("Ok, I was going anyway.") {
                player(CALM_TALK, "Ok, I was going anyway.")
                npc(npc, CALM_TALK, "Good! And don't forget to close the door behind you!")
            }
            op("No, I think I'll stay for a bit.") {
                player(CALM_TALK, "No, I think I'll stay for a bit.")
                npc(npc, CALM_TALK, "Actually, that wasn't an invitation. I've tried being polite, now we'll do it the hard way!")
                player(CALM_TALK, "Zamorak curse that mage!")
                player(CALM_TALK, "Actually, I guess he already has!")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:'No fingers' (standard dialogue).
fun Player.noFingersDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        if (player.isQuestComplete(Quest.TOWER_OF_LIFE)) {
            player(CALM_TALK, "Hi.")
            npc(npc, CALM_TALK, "Don't suppose you've seen any boots around here? Size nine, steel toed, brown leather...")
            player(CALM_TALK, "Nope, not at all. I'd best be going. Have a nice day. Bye!")
        } else {
            player(CALM_TALK, "You seem to like playing with danger, there.")
            npc(npc, CALM_TALK, "They don't call me 'No-fingers' for nothing!")
            player(CALM_TALK, "Well, correct me if I'm wrong, but you seem to have all your fingers.")
            npc(npc, CALM_TALK, "It may seem that way mate, but I think you'll find I don't have any.")
            player(CONFUSED, "What?")
            npc(npc, CALM_TALK, "These not be fingers. These 'ere be wooden fingers.")
            player(CONFUSED, "Wooden fingers?")
            npc(npc, CALM_TALK, "Yep.")
            player(CONFUSED, "That's not possible, how could you move them?")
            npc(npc, CALM_TALK, "Magic wood.")
            player(CALM_TALK, "Yes, well I think I'd better be going now.")
        }
    }
}

// Source: OSRS wiki, Transcript:Armod (standard dialogue).
fun Player.armodDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "And we'd planned it so well, too.")
    }
}

// Source: OSRS wiki, Transcript:Bunkwicket (standard dialogue).
fun Player.bunkwicketDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "How does it feel to be back home?")
        npc(npc, CALM_TALK, "Ayyy ... *hiccup* ... Ish been sho long sinsh I've ... *hiccup* ... ad a deshent cocktail!")
        player(CALM_TALK, "Glad to see you enjoying yourself... I guess.")
    }
}

// Source: OSRS wiki, Transcript:Clay golem (standard dialogue).
fun Player.clayGolemDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Thank you for helping me. A golem can have no greater satisfaction than knowing that its task is complete.")
        player(CONFUSED, "But the whole city is destroyed! Doesn't that bother you?")
        npc(npc, CALM_TALK, "I was never programmed to appreciate the city. My only purpose was the destruction of the demon, and that is achieved!")
    }
}

// Source: OSRS wiki, Transcript:Clothears (standard dialogue).
fun Player.clothearsDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        simple("The little goblin appear to be fast asleep, and yet still fishing...")
        player(CALM_TALK, "I think I'd rather not wake him.")
    }
}

// Source: OSRS wiki, Transcript:Jokul (standard dialogue).
fun Player.jokulDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "You are unusually helpful for an outerlander, ${getFremennikName(player)}.")
        player(CALM_TALK, "Ehm, thanks... I guess.")
    }
}

// Source: OSRS wiki, Transcript:Kanel (standard dialogue).
fun Player.kanelDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello youngster!")
        simple("The child is too busy playing to take any notice.")
    }
}

// Source: OSRS wiki, Transcript:Kent (standard dialogue).
fun Player.kentDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello there, ${player.displayName}!")
        player(CALM_TALK, "Hello again Kent.")
        npc(npc, CALM_TALK, "I never did get the chance to thank you properly for saving Kennith and myself.")
        player(CALM_TALK, "Oh, don't be silly, it was nothing really.")
        npc(npc, CALM_TALK, "Play it down if you will. It was a truly brave thing you did.")
        player(CALM_TALK, "I only did what anyone would have done in my position. I have to go now, take care.")
        npc(npc, CALM_TALK, "You too, ${player.displayName}. Goodbye.")
    }
}

// Source: OSRS wiki, Transcript:Philop (standard dialogue).
fun Player.philopDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello youngster!")
        simple("The child is too busy playing to take any notice.")
    }
}

// Source: OSRS wiki, Transcript:Ranging Guild Doorman (standard dialogue).
fun Player.rangingGuildDoormanDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CALM_TALK, "Hello there.")
        npc(npc, CALM_TALK, "Greetings. If you are an experienced archer, you may want to visit the guild here...")
    }
}

// Source: OSRS wiki, Transcript:Reinn (standard dialogue).
fun Player.reinnDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "That idiot Armod should never have burned his diary!")
    }
}

// Source: OSRS wiki, Transcript:Signy (standard dialogue).
fun Player.signyDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "We didn't mean it to go wrong, you know...")
    }
}

// Source: OSRS wiki, Transcript:Sir Gawain (standard dialogue).
fun Player.sirGawainDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Good day to you!")
        label("ops1")
        options {
            op("Good day.") {
                player(CALM_TALK, "Good day.")
            }
            op("Know you of any quests sir knight?") {
                player(CONFUSED, "Know you of any quests sir knight?")
                npc(npc, CALM_TALK, "The king is the man to talk to if you want a quest.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Waymottin (standard dialogue).
fun Player.waymottinDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        player(CONFUSED, "Hi Waymottin, what are you up to?")
        npc(npc, CALM_TALK, "Someone has to keep an eye on Bunkwicket!")
        player(CALM_TALK, "Well, try to enjoy yourself.")
        npc(npc, CALM_TALK, "Ha, no chance!")
    }
}

// Source: RS3 wiki, Transcript:Babe (standard dialogue).
fun Player.babeDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "*Sniff* *sniffle* *snort* Ah-choo!")
        npc(8078, CALM_TALK, "I wouldn't get too close to her if I were you. I gave her a portion of that goulash, so she's on the mend, but she still might be a bit contagious.")
    }
}

// Source: OSRS wiki, Transcript:Wizard Frumscone (standard dialogue).
fun Player.wizardFrumsconeDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Do you like my magic Zombies? Feel free to kill them, there's plenty more where these came from!")
        if (player.isQuestComplete(Quest.SWAN_SONG)) {
            player(CALM_TALK, "I spoke to the necromancer like you suggested...")
            npc(npc, CALM_TALK, "Please - let's not talk about it. Distentor and Zavistic would get very annoyed if they found I'd sent you to a necromancer.")
            player(CALM_TALK, "Ok, fair enough.")
        }
    }
}

// Source: RS3 wiki, Transcript:Strykewyrm hunter (standard dialogue).
fun Player.strykewyrmHunterDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hey, are you going to the abbey?")
        label("ops1")
        options {
            op("The abbey?") {
                player(CONFUSED, "The abbey?")
                npc(npc, CALM_TALK, "The Abbey of Saint Elspeth? It's the only place that path leads.")
                npc(npc, CALM_TALK, "Well, if you're heading to the abbey, you should keep your ears open. Their music is famous all over the world.")
                npc(npc, CALM_TALK, "I can hear 'em sometimes, when the wind is right. Times like that, I don't mind I'm not catching any strykewyrms.")
            }
            op("Yes.") {
                player(CALM_TALK, "Yes.")
                npc(npc, CALM_TALK, "Well, if you're heading to the abbey, you should keep your ears open. Their music is famous all over the world.")
                npc(npc, CALM_TALK, "I can hear 'em sometimes, when the wind is right. Times like that, I don't mind I'm not catching any strykewyrms.")
            }
            op("No.") {
                player(CALM_TALK, "No.")
                npc(npc, CALM_TALK, "Well, you're going the wrong way, then. The only place that path leads is the abbey.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Millie Miller (standard dialogue).
fun Player.millieMillerDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Hello Adventurer. Welcome to Mill Lane Mill. Can I help you?")
        label("ops1")
        options {
            op("Who are you?") {
                player(CONFUSED, "Who are you?")
                npc(npc, CALM_TALK, "I'm Miss Millicent Miller the Miller of Mill Lane Mill. Our family have been milling flour for generations.")
                player(CALM_TALK, "It's a good business to be in. People will always need flour.")
                player(CONFUSED, "How do I mill flour?")
                goto("millFlour")
            }
            op("What is this place?") {
                player(CONFUSED, "What is this place?")
                npc(npc, CALM_TALK, "This is Mill Lane Mill. Millers of the finest flour in Gielinor, and home to the Miller family for many generations")
                npc(npc, CALM_TALK, "We take grain from the field nearby and mill into flour.")
                player(CONFUSED, "How do I mill flour?")
                goto("millFlour")
            }
            op("How do I mill flour?") {
                player(CONFUSED, "How do I mill flour?")
                label("millFlour")
                npc(npc, CALM_TALK, "Making flour is pretty easy. First of all you need to get some grain. You can pick some from wheat fields. There is one just outside the Mill, but there are many others scattered across Gielinor. Feel free to pick wheat")
                npc(npc, CALM_TALK, "from our field! There always seems to be plenty of wheat there.")
                player(CONFUSED, "Then I bring my wheat here?")
                npc(npc, CALM_TALK, "Yes, or one of the other mills in Gielinor. They all work the same way. Just take your grain to the top floor of the mill (up two ladders, there are three floors including this one) and then place some grain into the hopper.")
                npc(npc, CALM_TALK, "Then you need to start the grinding process by pulling the hopper lever. You can add more grain, but each time you add grain you have to pull the hopper lever again.")
                player(CONFUSED, "So where does the flour go then?")
                npc(npc, CALM_TALK, "The flour appears in this room here, you'll need a pot to put the flour into. One pot will hold the flour made by one load of grain")
                npc(npc, CALM_TALK, "And that's it! You now have some pots of finely ground flour of the highest quality. Ideal for making tasty cakes or delicous bread. I'm not a cook so you'll have to ask a cook to find out how to bake things.")
                player(CALM_TALK, "Great! Thanks for your help.")
            }
            op("I'm fine, thanks.") {
                player(CALM_TALK, "I'm fine, thanks.")
            }
        }
    }
}

// Source: OSRS wiki, Transcript:Local Gnome (standard dialogue).
fun Player.localGnomeDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(CALM_TALK, "Hello.")
        if (player.isQuestComplete(Quest.TREE_GNOME_VILLAGE)) {
            npc(npc, CALM_TALK, "You're the best!")
            player(CALM_TALK, "Thanks.")
            npc(npc, CALM_TALK, "Well I'm better. Hee hee.")
        } else {
            npc(npc, CALM_TALK, "Lardi dee, lardi da.")
            player(CONFUSED, "Are you alright?")
            npc(npc, CALM_TALK, "Hee hee, lardi da, lardi dee.")
        }
    }
}

@ServerStartupEvent
fun mapGlobalNpcs() {
    onNpcClick(5448, options = arrayOf("Talk-to")) { (player, npc) -> player.armyCommanderDialogue(npc) }
    onNpcClick(695, options = arrayOf("Talk-to")) { (player, npc) -> player.baileyDialogue(npc) }
    onNpcClick(3931, options = arrayOf("Talk-to")) { (player, npc) -> player.beigarthDialogue(npc) }
    onNpcClick(5580, options = arrayOf("Talk-to")) { (player, npc) -> player.bonafidoDialogue(npc) }
    onNpcClick(2588, options = arrayOf("Talk-to")) { (player, npc) -> player.brotherAlthricDialogue(npc) }
    onNpcClick(2827, options = arrayOf("Talk-to")) { (player, npc) -> player.captainBraindeathDialogue(npc) }
    onNpcClick(2830, options = arrayOf("Talk-to")) { (player, npc) -> player.captainDonnieDialogue(npc) }
    onNpcClick(7051, options = arrayOf("Talk-to")) { (player, npc) -> player.chiefTessDialogue(npc) }
    onNpcClick(6129, options = arrayOf("Talk-to")) { (player, npc) -> player.creakykneesDialogue(npc) }
    onNpcClick(3237, options = arrayOf("Talk-to")) { (player, npc) -> player.cuffsDialogue(npc) }
    onNpcClick(806, options = arrayOf("Talk-to")) { (player, npc) -> player.donovanTheFamilyHandymanDialogue(npc) }
    onNpcClick(6127, options = arrayOf("Talk-to")) { (player, npc) -> player.greasycheeksDialogue(npc) }
    onNpcClick(808, options = arrayOf("Talk-to")) { (player, npc) -> player.hobbesDialogue(npc) }
    onNpcClick(3240, options = arrayOf("Talk-to")) { (player, npc) -> player.jeffDialogue(npc) }
    onNpcClick(477, options = arrayOf("Talk-to")) { (player, npc) -> player.khazardWarlordDialogue(npc) }
    onNpcClick(809, options = arrayOf("Talk-to")) { (player, npc) -> player.louisaDialogue(npc) }
    onNpcClick(3114, options = arrayOf("Talk-to")) { (player, npc) -> player.mazionDialogue(npc) }
    onNpcClick(4597, options = arrayOf("Talk-to")) { (player, npc) -> player.meegleDialogue(npc) }
    onNpcClick(2322, options = arrayOf("Talk-to")) { (player, npc) -> player.metarialusDialogue(npc) }
    onNpcClick(3238, options = arrayOf("Talk-to")) { (player, npc) -> player.narfDialogue(npc) }
    onNpcClick(852, options = arrayOf("Talk-to")) { (player, npc) -> player.ogreChieftainDialogue(npc) }
    onNpcClick(807, options = arrayOf("Talk-to")) { (player, npc) -> player.pierreDialogue(npc) }
    onNpcClick(5034, options = arrayOf("Talk-to")) { (player, npc) -> player.privatePaldonDialogue(npc) }
    onNpcClick(5032, options = arrayOf("Talk-to")) { (player, npc) -> player.privatePendronDialogue(npc) }
    onNpcClick(5033, options = arrayOf("Talk-to")) { (player, npc) -> player.privatePierrebDialogue(npc) }
    onNpcClick(4585, options = arrayOf("Talk-to")) { (player, npc) -> player.professorOnglewipDialogue(npc) }
    onNpcClick(5945, 5946, options = arrayOf("Talk-to")) { (player, npc) -> player.schoolboyDialogue(npc) }
    onNpcClick(10, 5984, options = arrayOf("Talk-to")) { (player, npc) -> player.schoolgirlDialogue(npc) }
    onNpcClick(6168, options = arrayOf("Talk-to")) { (player, npc) -> player.sirKayDialogue(npc) }
    onNpcClick(6166, options = arrayOf("Talk-to")) { (player, npc) -> player.sirPelleasDialogue(npc) }
    onNpcClick(6128, options = arrayOf("Talk-to")) { (player, npc) -> player.smellytoesDialogue(npc) }
    onNpcClick(811, options = arrayOf("Talk-to")) { (player, npc) -> player.stanfordDialogue(npc) }
    onNpcClick(9716, options = arrayOf("Talk-to")) { (player, npc) -> player.wiglafDialogue(npc) }
    onNpcClick(5027, options = arrayOf("Talk-to")) { (player, npc) -> player.wizardShugDialogue(npc) }
    onNpcClick(3308, options = arrayOf("Talk-to")) { (player, npc) -> player.zandarHorfyreDialogue(npc) }
    onNpcClick(5590, options = arrayOf("Talk-to")) { (player, npc) -> player.noFingersDialogue(npc) }
    onNpcClick(3930, options = arrayOf("Talk-to")) { (player, npc) -> player.armodDialogue(npc) }
    onNpcClick(1423, options = arrayOf("Talk-to")) { (player, npc) -> player.bunkwicketDialogue(npc) }
    onNpcClick(1910, options = arrayOf("Talk-to")) { (player, npc) -> player.clayGolemDialogue(npc) }
    onNpcClick(6130, options = arrayOf("Talk-to")) { (player, npc) -> player.clothearsDialogue(npc) }
    onNpcClick(1810, options = arrayOf("Talk-to")) { (player, npc) -> player.jokulDialogue(npc) }
    onNpcClick(784, options = arrayOf("Talk-to")) { (player, npc) -> player.kanelDialogue(npc) }
    onNpcClick(701, options = arrayOf("Talk-to")) { (player, npc) -> player.kentDialogue(npc) }
    onNpcClick(782, options = arrayOf("Talk-to")) { (player, npc) -> player.philopDialogue(npc) }
    onNpcClick(679, options = arrayOf("Talk-to")) { (player, npc) -> player.rangingGuildDoormanDialogue(npc) }
    onNpcClick(3932, options = arrayOf("Talk-to")) { (player, npc) -> player.reinnDialogue(npc) }
    onNpcClick(3928, options = arrayOf("Talk-to")) { (player, npc) -> player.signyDialogue(npc) }
    onNpcClick(6167, options = arrayOf("Talk-to")) { (player, npc) -> player.sirGawainDialogue(npc) }
    onNpcClick(1424, options = arrayOf("Talk-to")) { (player, npc) -> player.waymottinDialogue(npc) }
    onNpcClick(8204, options = arrayOf("Talk-to")) { (player, npc) -> player.babeDialogue(npc) }
    onNpcClick(460, options = arrayOf("Talk-to")) { (player, npc) -> player.wizardFrumsconeDialogue(npc) }
    onNpcClick(14621, options = arrayOf("Talk-to")) { (player, npc) -> player.strykewyrmHunterDialogue(npc) }
    onNpcClick(3806, options = arrayOf("Talk-to")) { (player, npc) -> player.millieMillerDialogue(npc) }
    onNpcClick(485, options = arrayOf("Talk-to")) { (player, npc) -> player.localGnomeDialogue(npc) }
}
