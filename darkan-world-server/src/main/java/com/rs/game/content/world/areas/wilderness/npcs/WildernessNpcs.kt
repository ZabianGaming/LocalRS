package com.rs.game.content.world.areas.wilderness.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

// Dialogue drafted from the wiki transcripts named on each function and reviewed by hand.

// Source: RS3 wiki, Transcript:Black Heather (standard dialogue).
fun Player.blackHeatherDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "What is it?")
        label("ops1")
        options {
            op("What's your story?") {
                npc(npc, CALM_TALK, "I'm here because I'm not welcome in this world.")
                player(CONFUSED, "What happened?")
                npc(npc, CALM_TALK, "Hmph, why are you so interested?")
                player(CALM_TALK, "Ah... I'm just a curious sort, I suppose.")
                npc(npc, CALM_TALK, "When you're dealt a bad hand in life, sometimes you have to cheat at the game.")
                npc(npc, CALM_TALK, "Someone close to me had to die. I won't say any more.")
                player(CALM_TALK, "Oh... I'm sorry for prying.")
            }
            op("What do you do here?") {
                npc(npc, CALM_TALK, "Isn't it obvious? This is our base of operations.")
                player(CALM_TALK, "Alright, alright. You could be less hostile about it.")
                npc(npc, CALM_TALK, "Don't ask stupid questions.")
            }
            op("Where did you get those weapons?") {
                npc(npc, CALM_TALK, "We know how to handle ourselves. Some, we took from tresspassing outsiders, the rest are spoils from the beasts of these lands. You shouldn't underestimate us.")
                player(CALM_TALK, "That's a fancy staff...")
                npc(npc, CALM_TALK, "Hah, isn't it? Heart torn from the firey wyrms you can find north of here, mounted on an old staff we picked up near the icy northern coast.")
            }
            op("Goodbye.")
        }
    }
}

// Source: RS3 wiki, Transcript:Donny the Lad (standard dialogue).
fun Player.donnyTheLadDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "Yo.")
        label("ops1")
        options {
            op("What's your story?") {
                npc(npc, CALM_TALK, "Not heard of me? Understandable.")
                label("ops2")
                options {
                    op("Aren't you going to expand on that?") {
                        npc(npc, CALM_TALK, "You're getting awfully nosy, matey. Watch your mouth.")
                        player(CALM_TALK, "Sorry, I'm used to people always explaining everything in detail when I ask.")
                    }
                    op("Never mind then.")
                }
            }
            op("Are you recruiting?") {
                npc(npc, CALM_TALK, "Mate, I don't think you're the right sort for us. If you're looking for company go join an adventuring clan.")
                npc(npc, CALM_TALK, "Maybe you'll even find your own band of killers and thieves.")
            }
            op("What are you all doing here?") {
                npc(npc, CALM_TALK, "Surviving, mate. We're wanted men. A lawless land like this suits us fine.")
                npc(npc, CALM_TALK, "The men don't like that these other warband camps have been popping up recently, but the way I see it?")
                npc(npc, CALM_TALK, "It's healthy competition. Besides, they're constantly raided. Goes to show that greed attracts unwanted attention, especially in a place like this.")
            }
            op("Goodbye.")
        }
    }
}

// Source: RS3 wiki, Transcript:Speedy Keith (standard dialogue).
fun Player.speedyKeithDialogue(npc: NPC) {
    val player = this
    startConversation {
        label("start")
        npc(npc, CALM_TALK, "To what do I owe the pleasure?")
        label("ops1")
        options {
            op("What's your story?") {
                npc(npc, CALM_TALK, "I could tell you, but I'd have to kill you.")
                player(CALM_TALK, "Given the circumstances I'm not sure if that's a joke...")
                npc(npc, CALM_TALK, "Right now, I'm not sure either.")
                label("ops2")
                options {
                    op("I'll take the risk.") {
                        npc(npc, CALM_TALK, "Ha, you're bold indeed.")
                        npc(npc, CALM_TALK, "Alright, I'll bite. Used to make a pretty penny evicting a few poor souls from their bodies.")
                        player(CALM_TALK, "An assassin, then.")
                        npc(npc, CALM_TALK, "You'd be surprised how often you'll find 'employment' in a 'civilised' place like Misthalin.")
                        npc(npc, CALM_TALK, "I hadn't thought that someone might eventually take offence. I'm known to the authorities now, a fugitive.")
                        npc(npc, CALM_TALK, "Speaking on the topic, got anyone around these parts you need taking care of? My rates are reasonable.")
                        label("ops3")
                        options {
                            op("I'll keep your offer in mind.") {
                                npc(npc, CALM_TALK, "At your service.")
                            }
                            op("Ah. Erm. No thank you.")
                        }
                    }
                    op("I'll, erm, just let you get back to your business.")
                }
            }
            op("You seem to be pretty welcoming now.") {
                npc(npc, CALM_TALK, "I'm getting a good feeling from you. You're marked by your intentions.")
                player(CALM_TALK, "You can tell, huh? It is a little thrilling, and a little scary.")
                npc(npc, CALM_TALK, "Wonderful isn't it? Blood pumping, adrenaline flowing.")
                npc(npc, CALM_TALK, "We have more trust in someone willing to put themselves at risk. The overly cautious don't belong in these lands.")
            }
            op("How did you get your nickname?") {
                npc(npc, CALM_TALK, "Well, that's a long story.")
                player(CALM_TALK, "Go on.")
                npc(npc, CALM_TALK, "You see...")
                npc(npc, CALM_TALK, "my kills have been described as notably rapid.")
                npc(npc, CALM_TALK, "And my real name?")
                npc(npc, CALM_TALK, "...")
                player(CALM_TALK, "...")
                npc(npc, CALM_TALK, "...")
                player(CALM_TALK, "...")
                npc(npc, CALM_TALK, "...")
                npc(npc, CALM_TALK, "That's Keith.")
                player(CALM_TALK, "...")
            }
            op("Goodbye.")
        }
    }
}

@ServerStartupEvent
fun mapWildernessNpcs() {
    onNpcClick(202, options = arrayOf("Talk-to")) { (player, npc) -> player.blackHeatherDialogue(npc) }
    onNpcClick(203, options = arrayOf("Talk-to")) { (player, npc) -> player.donnyTheLadDialogue(npc) }
    onNpcClick(204, options = arrayOf("Talk-to")) { (player, npc) -> player.speedyKeithDialogue(npc) }
}
