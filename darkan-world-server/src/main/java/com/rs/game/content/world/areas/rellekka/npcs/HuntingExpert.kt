package com.rs.game.content.world.areas.rellekka.npcs

import com.rs.engine.dialogue.Dialogue
import com.rs.engine.dialogue.DialogueBuilder
import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.OptionsBuilder
import com.rs.game.content.Skillcapes
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val HUNTING_EXPERT = 5112

// Source: OSRS wiki, Transcript:Hunting expert (standard dialogue).
// The cape question uses the game's own skillcape offer; the free Hunter kit is OSRS-only and omitted.
fun Player.huntingExpertDialogue(npc: NPC) {
    val player = this
    val stages = mutableMapOf<String, Dialogue>()
    huntingExpertSections(npc, stages)
    startConversation(DialogueBuilder(stages).apply {
        npc(npc, CALM_TALK, "Whoah there, stranger, careful where you're walking. I almost clobbered you there; thought you were a larupia or something.")
        options {
            op("What are you doing here?") {
                player(CONFUSED, "What are you doing here?")
                npc(npc, HAPPY_TALKING, "Me? Oh, I'm just having some fun, capturing wild animals, living on the edge, stuff like that.")
                npc(npc, HAPPY_TALKING, "Hey, want me to teach you how to catch the critters around here? Ain't come across anything yet that I couldn't capture.")
                options {
                    op("Okay, where's a good place to start?") {
                        player(CALM_TALK, "Ok, where's a good place to start?")
                        npc(npc, CALM_TALK, "Your easiest bet around here is probably to go for some of the birds. Go for the crimson swifts; they're the bright red ones that hang around near the coast. They're as obliging as can be, or maybe they're just")
                        npc(npc, CALM_TALK, "plain dumb, but either way they just seem to throw themselves into traps half the time.")
                        player(CALM_TALK, "What sort of traps should I use?")
                        npc(npc, CALM_TALK, "Just use a standard bird snare and you'll be fine. You can get them in any decent shop that sells Hunter gear.")
                        birdSnareExplanation(npc, neat = "Neat huh?")
                        options {
                            op("What other sorts of things are there to catch around here?") { goto("whatToCatch") }
                            op("Thanks for your help.") { goto("thanks") }
                        }
                    }
                    op("What sort of things are there to catch around here?") { goto("whatToCatch") }
                    op("How can I improve my chances of making a capture?") { goto("chances") }
                    op("Where can I get clothes and equipment like yours?") { goto("clothes") }
                    op("I think I'll give it a miss right now.") {
                        player(CALM_TALK, "I think I'll give it a miss right now, thanks.")
                        npc(npc, CALM_TALK, "Suit yourself!")
                    }
                }
            }
            op("What's a larupia?") {
                player(CONFUSED, "What's a larupia?")
                npc(npc, AMAZED, "What's a larupia? You don't know? You mean you really don't recognise the significance of these clothes I'm wearing?")
                player(CALM_TALK, "Well, they're certainly decorative...what about them?")
                npc(npc, HAPPY_TALKING, "Well, these are the furs from a larupia. Caught the creature myself I did, and these make me blend in better, see?")
                npc(npc, HAPPY_TALKING, "If you want to be successful as a hunter you've got to be as stealthy as a kyatt, as quiet as a mouse and blend in like a, well, like a larupia, I guess!")
                options {
                    op("So, what's good to hunt around here?") { goto("whatToCatch") }
                    op("How can I improve my chances of making a capture?") { goto("chances") }
                    op("Where can I get clothes and equipment like yours?") { goto("clothes") }
                }
            }
            opExec("What is that cool cape you're wearing?") { Skillcapes.Hunter.getOffer99CapeDialogue(player, npc.id) }
            op("Ahh, leave me alone you crazy killing person.") {
                player(ANGRY, "Ahh, leave me alone you crazy killing person.")
                npc(npc, LAUGH, "Heh, well I guess it's not everyone's thing.")
            }
        }
    }.build())
}

/** Builds the branches reached with goto; each registers its label in [stages]. */
private fun huntingExpertSections(npc: NPC, stages: MutableMap<String, Dialogue>) {
    fun section(block: DialogueBuilder.() -> Unit) = DialogueBuilder(stages).apply(block).build()
    section {
        label("whatToCatch")
        player(CALM_TALK, "What sort of things are there to catch around here?")
        npc(npc, CALM_TALK, "What're you interested in? You've got anything from birds for beginners up to larupias for the pros, not to mention weasels, butterflies, barb-tails and chinchompas.")
        label("creatures")
        options {
            op("How would I go about catching birds?") {
                player(CALM_TALK, "How would I go about catching birds?")
                npc(npc, CALM_TALK, "There are a couple of varieties that you can try your hand at catching around here, but the technique for both is essentially the same. You need to set up a bird snare.")
                birdSnareExplanation(npc, neat = "Neat, huh?")
                options { creatureFollowUp() }
            }
            op("How do I get hold of a weasel?") {
                player(CALM_TALK, "How do I get hold of a weasel?")
                npc(npc, CALM_TALK, "Not with large quantities of rice and treacle as many people would have you believe. Besides, the Feldip weasel isn't technically a weasel, but, as is typical with any sort of colloquial name, it's been called that often enough")
                npc(npc, CALM_TALK, "now that it's stuck.")
                npc(npc, CALM_TALK, "Anyway, the Feldip weasel's main survival technique is in hiding; other than that, it's pretty stupid. So, if you can actually find one, then you've probably got a fairly good chance of catching one.")
                player(CALM_TALK, "And how would I actually go about finding one?")
                npc(npc, CALM_TALK, "The best place to start would probably be just south of here. You'll find lots of kebbit burrows there. Take a close look at some of them, follow the trails and you can't go far wrong.")
                options { creatureFollowUp() }
            }
            op("Well, seeing as you seem to like larupias so much...") {
                player(CALM_TALK, "Well, seeing as you seem to like larupias so much...")
                npc(npc, HAPPY_TALKING, "Ah yes, yes, larupias are fun; just think of them as big kittens.")
                player(SKEPTICAL, "Uh huh, big kittens that just want to rip your throat out!")
                npc(npc, HAPPY_TALKING, "Indeed, and you can use this to your advantage. If a larupia is keen to chase you then let it; that way you can happily lead it straight into your trap without any fuss or waiting around.")
                player(CALM_TALK, "Into what sort of trap should I lead it?")
                npc(npc, CALM_TALK, "A pit trap should do you. There are some appropriate pits to the east of here that you can use. Cover one with a few logs and branches, tease the kitty and then lead it to the pit. Simple.")
                options { creatureFollowUp() }
            }
            op("More...") {
                options {
                    op("Barb-tails sound interesting.") {
                        player(CALM_TALK, "Barb-tails sound interesting.")
                        npc(npc, CALM_TALK, "They do sound interesting, don't they? Unfortunately, they're actually just another type of kebbit; those things get everywhere. Still, the tails of these particular kebbits can be useful for fishing.")
                        player(CALM_TALK, "So, how would I go about catching one them?")
                        npc(npc, CALM_TALK, "Just squash them with a boulder, quick and simple.")
                        player(SKEPTICAL, "What, you mean just pick up some boulders and start throwing them at kebbits? That doesn't sound simple.")
                        npc(npc, LAUGH, "No silly, you let the creature squash itself. Just use some sticks to hold a boulder in a nice precarious position, place some bait underneath and let the creature knock itself out.")
                        options { creatureFollowUp() }
                    }
                    op("What on earth is a chinchompa?") {
                        player(CONFUSED, "What on earth is a chinchompa?")
                        npc(npc, HAPPY_TALKING, "Awwww, chinchompas are great. They're highly volatile little balls of fluff. Cute as you like, but for some reason they do have this tendency to spontaneously combust.")
                        player(AMAZED, "What? Why?")
                        npc(npc, CALM_TALK, "Probably something to do with the fact they'll eat anything and everything, especially spicy food.")
                        npc(npc, CALM_TALK, "Anyways, if you want to capture a chinchompa, I suggest using a box trap. That way, if the little fluffball does explode, then at least most of the blast will be contained within the box.")
                        options { creatureFollowUp() }
                    }
                    op("Somehow butterflies don't strike me as your sort of thing.") {
                        player(SKEPTICAL, "Somehow butterflies don't strike me as your sort of thing.")
                        npc(npc, CALM_TALK, "Not really, but some people like them. The ones around here are at least vaguely interesting, though. The black ones are supposedly magical butterflies.")
                        player(CONFUSED, "Doesn't that make them harder to catch?")
                        npc(npc, CALM_TALK, "Not particularly; you can still catch them using an ordinary butterfly net. Oh, and you'll probably need some butterfly jars in which to keep them as well.")
                        options { creatureFollowUp() }
                    }
                    op("Back...") { goto("creatures") }
                }
            }
        }
    }
    section {
        label("chances")
        player(CALM_TALK, "How can I improve my chances of making a capture?")
        npc(npc, CALM_TALK, "There are four key factors that will affect your chances: what bait you use, how close to the trap you are, your appearance and your smell.")
        label("chanceOps")
        options {
            op("How does bait help?") {
                player(CALM_TALK, "How does bait help?")
                npc(npc, CALM_TALK, "Unfortunately, creatures don't just jump into traps for the fun of it nearly as often as we as Hunters might like. However, it is possible to improve those odds. If you can find the right bait to use on your trap,")
                npc(npc, CALM_TALK, "something your prey really craves, then hunger overrides fear and the creature is just that little bit more likely to bounce to its furry little doom.")
                goto("chanceOps")
            }
            op("Why is it important how close I am to the trap?") {
                player(CALM_TALK, "Why is it important how close I am to the trap?")
                npc(npc, CALM_TALK, "However well you might be blending in, if you're standing with your nose pressed right up against your own trap, the poor little critters ain't going to go anywhere near it. So, you need to make sure you put")
                npc(npc, CALM_TALK, "a sensible distance - I'd say at least four strides - between yourself and your trap.")
                goto("chanceOps")
            }
            op("Why would the creatures care about my appearance?") {
                player(CONFUSED, "Why would the creatures care about my appearance?")
                npc(npc, CALM_TALK, "You're a human. From the point of view of a lot of creatures, you're big and scary. So, it'd be best if the furry little monsters didn't notice you. You need to blend in like the creatures themselves.")
                player(CALM_TALK, "And how do I do that?")
                npc(npc, CALM_TALK, "Easy, dress up like one of them. Even easier, dress up using the furs of the creatures themselves; then you're bound to get the colour right. And, I suppose, if you don't fancy just slinging a dead fur over your")
                npc(npc, CALM_TALK, "shoulders, you can probably get them made into something more appealing. I hear there are tailors in Varrock who are good at that sort of thing.")
                goto("chanceOps")
            }
            op("What's wrong with my smell!?") {
                player(ANGRY, "What's wrong with my smell!?")
                npc(npc, CALM_TALK, "I'm sure there's nothing wrong with your smell...from a human point of view. But to your prey, any trap that you've set up will reek of human, and that's going to work against you if you don't do anything about it.")
                player(CALM_TALK, "So what should I do?")
                npc(npc, CALM_TALK, "You need to mask that lovely human scent of yours with something else. Smoke works well. Take a lit torch and waft it around the trap a bit. You'll quickly overpower most of the other smells around the trap.")
                goto("chanceOps")
            }
        }
    }
    section {
        label("clothes")
        player(CALM_TALK, "Where can I get clothes and equipment like yours?")
        npc(npc, CALM_TALK, "Well, the equipment isn't too hard to get hold of. You've got specialist shops like Aleck's in Yanille that'll see you right. He's a bit pricey, mind, but it's pretty decent kit.")
        npc(npc, CALM_TALK, "The clothing is a tad trickier to get hold of, the materials required being rather difficult to seperate from their reluctant owners.")
        npc(npc, CALM_TALK, "But, if you can get the furs, there are shops like the tailor's in east Varrock that can help you.")
    }
    section {
        label("thanks")
        player(HAPPY_TALKING, "Thanks for your help.")
        npc(npc, HAPPY_TALKING, "Not a problem, any time.")
    }
}

private fun DialogueBuilder.birdSnareExplanation(npc: NPC, neat: String) {
    player(CONFUSED, "How do they work, then?")
    npc(npc, CALM_TALK, "Well, they're kind of sneaky, really. You've got a tall post with what appears to be a little perch sticking out the side. Now, the bird will see this as somewhere to sit, but the perch is actually rigged such that when the bird")
    npc(npc, CALM_TALK, "lands on it, it'll drop away.")
    npc(npc, HAPPY_TALKING, "Further, as the perch drops, it releases a noose that tightens around the bird's feet and captures it. $neat")
    npc(npc, CALM_TALK, "So, was there anything else you wanted to ask about?")
}

private fun OptionsBuilder.creatureFollowUp() {
    op("I'd like to ask about another creature...") { goto("creatures") }
    op("How can I improve my chances of making a capture?") { goto("chances") }
    op("Where can I get clothes and equipment like yours?") { goto("clothes") }
    op("Thanks for your help.") { goto("thanks") }
}

@ServerStartupEvent
fun mapHuntingExpert() {
    onNpcClick(HUNTING_EXPERT, options = arrayOf("Talk-to")) { (player, npc) -> player.huntingExpertDialogue(npc) }
}
