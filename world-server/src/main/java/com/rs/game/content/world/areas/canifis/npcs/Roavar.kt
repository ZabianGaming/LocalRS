package com.rs.game.content.world.areas.canifis.npcs

import com.rs.engine.dialogue.HeadE.*
import com.rs.engine.dialogue.startConversation
import com.rs.engine.quest.Quest
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.player.Player
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onNpcClick

private const val ROAVAR = 1042
private const val MOONLIGHT_MEAD = 2955
private const val MEAD_PRICE = 5

// Source: OSRS wiki, Transcript:Roavar (standard dialogue; Morytania gossip before The Blood Moon Rises, which postdates this game).
fun Player.roavarDialogue(npc: NPC) {
    val player = this
    startConversation {
        player(HAPPY_TALKING, "Hello there!")
        npc(npc, HAPPY_TALKING, "Greetings traveller. Welcome to 'The Hair Of The Dog' Tavern. What can I do you for?")
        options {
            op("Can I buy a beer?") {
                player(CALM_TALK, "Can I buy a beer?")
                npc(npc, HAPPY_TALKING, "Well that's my speciality! The local brew's named 'Moonlight Mead' and will set you back 5 gold. Whaddya say? Fancy a pint?")
                options {
                    op("Yes please.") {
                        player(HAPPY_TALKING, "Yes please.")
                        if (player.inventory.hasCoins(MEAD_PRICE)) {
                            npc(npc, HAPPY_TALKING, "Here ya go pal. Enjoy!") {
                                if (player.inventory.hasCoins(MEAD_PRICE)) {
                                    player.inventory.removeCoins(MEAD_PRICE)
                                    player.inventory.addItem(MOONLIGHT_MEAD, 1)
                                }
                            }
                        } else {
                            player(CALM_TALK, "I don't have the money on me right now though... can I start a tab?")
                            npc(npc, CALM_TALK, "You see that sign behind me there?")
                            player(CALM_TALK, "The one that says; 'Please Do Not Ask For Credit As Being Attacked By A Large Angry Werewolf Inn Keeper Often Offends'?")
                            npc(npc, HAPPY_TALKING, "Bingo.")
                        }
                    }
                    op("Actually, no thanks.") {
                        player(CALM_TALK, "Actually, no thanks.")
                        npc(npc, CALM_TALK, "Eh, suit yourself. You're missing out on a genuine taste experience.")
                    }
                }
            }
            op("Can I hear some gossip?") {
                player(CALM_TALK, "Can I hear some gossip?")
                npc(npc, CALM_TALK, "Well, I dunno... The village is kind of on the fringe out here, I dunno how up to date the stuff I hear about is...")
                options {
                    op("Tell me about this village.") {
                        player(CALM_TALK, "Tell me about this village.")
                        npc(npc, CALM_TALK, "You want to know about Canifis? I dunno why, not a lot happens here. We're just your typical everyday down at earth werewolf folk, after all...")
                        player(CONFUSED, "So... everyone here is a werewolf?")
                        npc(npc, HAPPY_TALKING, "Yep. We are as Zamorak made us!")
                        player(CALM_TALK, "You mentioned Zamorak...")
                        npc(npc, HAPPY_TALKING, "Yeah, he's great isn't he? Every year we hold a big festival to give thanks to Zamorak for keeping us well fed and happy here.")
                        npc(npc, CONFUSED, "I hear over in the West they worship Saradomin, but I dunno why! What's he ever done to help out us werewolves, huh?")
                        npc(npc, CONFUSED, "I hear he has all these crazy followers who say things like we shouldn't kill people and eat them! What's up with that?")
                        player(CALM_TALK, "...So when is this festival?")
                        npc(npc, CALM_TALK, "Aaaah, not for a good few months yet. Come and ask me again nearer to the time, I'll keep some extra meat and mead back from the rest for ya pal.")
                    }
                    op("Tell me about the land of Morytania.") {
                        player(CALM_TALK, "Tell me about the land of Morytania.")
                        npc(npc, CALM_TALK, "Well, I don't know what to tell you really... This village is called Canifis and lies on the border between Morytania and Misthalin... so we're kind of on the front line if those Saradominists to the west ever decide to")
                        npc(npc, CALM_TALK, "attack us...")
                        player(SKEPTICAL, "That doesn't seem likely...")
                        npc(npc, CALM_TALK, "No? The Saradominists hate us. It's only thanks to Lord Drakan that these lands are kept safe.")
                        player(CONFUSED, "Lord Drakan? Who is that?")
                        npc(npc, CALM_TALK, "Ahhh... you must be new to these parts if you haven't heard of Lord Drakan! He's the lord of this land, and we all pledge allegiance to him.")
                        npc(npc, CALM_TALK, "In return for our allegiance, and the tithe of course, he keeps our land safe from any invaders and the Saradominists who want to kill us all.")
                        player(CONFUSED, "Tithe? What do you mean?")
                        npc(npc, CALM_TALK, "Ah, well, in return for his protection, we have to give Lord Drakan a share of blood every week. If we don't have any to spare from our hunts, then we need to pick a member of the village to give their life in return")
                        npc(npc, CALM_TALK, "for the blood so that the tithe is fulfilled.")
                        player(AMAZED, "You mean you kill someone you know in order to meet the tithe???")
                        npc(npc, CALM_TALK, "That's right, but only if we haven't managed to get enough spare blood from our hunts. It's kind of severe if you look at it that way, but frankly, I think the price is fair in return for his protection and his tolerance of")
                        npc(npc, CALM_TALK, "our village. He could probably kill us all if he wanted us gone, so keeping on his good side is worth the sacrifice to us. Lucky we're not human really!")
                        player(CONFUSED, "Why's that?")
                        if (player.isQuestComplete(Quest.VAMPYRE_SLAYER))
                            npc(npc, CALM_TALK, "He hates humans! Apparently long ago his brother Draynor was trapped in Misthalin and lost much of his powers, and was recently killed by some human!")
                        else
                            npc(npc, CALM_TALK, "He hates humans! Apparently his brother Draynor is trapped in Misthalin, and adventurous little human wannabe-heroes keep trying to kill him!")
                        npc(npc, CALM_TALK, "Man, I'd hate to be a human around here, that's for sure. Drakan would really enjoy hunting them down and killing them!")
                        player(WORRIED, "Uh... thanks for the info...")
                    }
                    op("Tell me about the shopkeepers here.") {
                        player(CALM_TALK, "Tell me about the shopkeepers here.")
                        npc(npc, CALM_TALK, "Hmmm? Why, who did you want to hear the gossip about?")
                        options {
                            op("Sbott the Tanner.") {
                                player(CALM_TALK, "Tell me what you know about Sbott the Tanner.")
                                npc(npc, CALM_TALK, "Hey, I won't hear a word said bad about that guy! He's an honest and hard-working wolf if I ever met one! He charges a lot for his job, but he's one of the best tanners I've ever seen - and I'm over four hundred")
                                npc(npc, CALM_TALK, "years old! You need stuff tanning, I recommend him!")
                            }
                            op("Rufus the food seller.") {
                                player(CALM_TALK, "Know anything interesting about Rufus the food seller?")
                                npc(npc, CALM_TALK, "Ah yeah... good old Rufus... He's kind of getting on in years and doesn't like to come out of his wolf form so often, but let me tell you this: that guy is a hunter through and through. You seen how much food he")
                                npc(npc, CALM_TALK, "catches a day? That takes real dedication! Some of the young pups think just because a wolf has a bit of grey in his fur then he's past it, but I've seen him put those pups to shame in a hunt! He's a real inspiration to us")
                                npc(npc, CALM_TALK, "all!")
                            }
                            op("Barker the clothes seller.") {
                                player(CALM_TALK, "Got anything to share about Barker the clothes seller?")
                                npc(npc, CALM_TALK, "Eh, I don't like the guy much, but you can't knock the quality of his stock. They're some fine quality threads you can get yourself there.")
                                player(CONFUSED, "What's wrong with him?")
                                npc(npc, CALM_TALK, "Eh... I can't really tell you to be honest. Something about the guy just gets my hackles up everytime he opens his yap, know what I mean?")
                                player(CALM_TALK, "No, not really.")
                                npc(npc, CALM_TALK, "Lucky for you. I can't really explain it, I just don't like the guy. Does great clothes though, you got to give him that.")
                            }
                            op("Fidelio the general store owner.") {
                                player(CALM_TALK, "I bet you have some juicy gossip about Fidelio the general store owner.")
                                npc(npc, CALM_TALK, "That nut job? Oh sure, we all know about him. He was a real firebrand daredevil when he was younger, always taking risks to make himself a quick buck... he got himself caught up in the smuggling trade, sneaking over")
                                npc(npc, CALM_TALK, "the border into Misthalin and pretending to be a human so he could buy exotic items to sell.")
                                player(CONFUSED, "Exotic items? From Misthalin? Like what?")
                                npc(npc, CALM_TALK, "Oh man, you name it! Flour... buckets... tinderboxes... chisels... he could get the lot! He's been doing it so long now though, his nerves are shot.")
                                npc(npc, CALM_TALK, "Nowadays he's a disgrace, he can barely string a sentence together and jumps at his own shadow. Makes you feel ashamed to be a werewolf.")
                            }
                        }
                    }
                    op("Tell me about the temple to the West.") {
                        player(CALM_TALK, "Tell me about the temple to the west.")
                        npc(npc, CALM_TALK, "Well, I'm not old enough to remember the full story behind it, but it was a terrible day for these lands when it was built there.")
                        npc(npc, CALM_TALK, "Apparently, Morytania was once a strong and mighty kingdom, with lands spreading far further west than they do today, and south into the desert as well.")
                        npc(npc, ANGRY, "That was all until the day when a sneak attack by the hated human forces who worship Saradomin burned our villages and slaughtered our peoples in mass. To rub salt into the wound, they then cursed the river as well!")
                        npc(npc, ANGRY, "Luckily they seem to have calmed down somewhat recently, and tend to stay on their side of the river... but the wrong they have done my people will never be forgotten, and will never be forgiven!")
                        player(WORRIED, "So you hate humans?")
                        npc(npc, ANGRY, "Absolutely! If I ever met one I would gobble him up where he stands! And then chew the bones for dessert!")
                        player(WORRIED, "Um, okay, thanks, bye.")
                    }
                }
            }
            op("Can I hear a story?") {
                player(CALM_TALK, "Can I hear a story?")
                npc(npc, CALM_TALK, "A story??? Heh, well the only one I can think of right now is one my dear old mammy told me as a pup...")
                npc(npc, CALM_TALK, "Now how did it go... Ah yes!")
                npc(npc, FOGGY_STORYTELLING, "Once upon a time a brave young wolf was walking through a forest, when he came upon a human dressed all in red. 'Aha!' he thought to himself, 'Here's a nice easy meal!' But the human talked to him, and as he was")
                npc(npc, FOGGY_STORYTELLING, "always taught to be a polite wolf, he spoke back to it.")
                npc(npc, FOGGY_STORYTELLING, "Well, this cunning human told him that there was a better meal that would not run away in a house in the woods. As the brave young wolf could see that this human was not fully grown, he figured maybe he'd")
                npc(npc, FOGGY_STORYTELLING, "better get a better meal at this house, so he ran as fast as his paws could carry him to the house the human told him about... inside he found an old human lying in bed, and although the meat was a little tough, as the")
                npc(npc, FOGGY_STORYTELLING, "human was older than he thought, he had a good meal and decided to sleep it off in the house for awhile. He had not been asleep long though, when he was woken by a knocking at the door. The human in red had followed")
                npc(npc, FOGGY_STORYTELLING, "him to the house! Suspecting a human trap, the brave young wolf put on the old humans clothes and jumped into the bed, so that he could pretend to be human and escape from this terrible trap! Well now, this human")
                npc(npc, FOGGY_STORYTELLING, "dressed in red came into the house, and pretended to believe the brave wolf was really a human, and began to talk to him. But then the human started asking strange questions of the wolf, because the human knew that it")
                npc(npc, FOGGY_STORYTELLING, "was not a human at all! The brave young wolf decided to try and escape, for it was only a young human, and not very strong, so the brave young wolf said he would eat the human if they did not let him escape! As he said")
                npc(npc, FOGGY_STORYTELLING, "this however, the human in red shouted out at him: 'Aha! You are a wolf!' and as the human shouted this another bigger human ran into the room from outside! This bigger human was much stronger and was")
                npc(npc, SAD, "carrying an axe, and the poor young wolf died in this terrible trap made for him by the humans.")
                npc(npc, CALM_TALK, "And do you know what the moral of this story is?")
                player(CONFUSED, "Um... no, not really.")
                npc(npc, HAPPY_TALKING, "It's 'Never trust humans' of course! My dear old mammy told me that story when I was a pup, and I'm still alive and well to tell it to you today!")
                npc(npc, HAPPY_TALKING, "Pretty good story huh?")
                player(SKEPTICAL, "Um... yeah. It was great. Really.")
            }
            op("Nothing thanks.") {
                player(CALM_TALK, "Nothing thanks.")
                npc(npc, CONFUSED, "...I don't know why you talked to me if you don't want anything then...")
            }
        }
    }
}

@ServerStartupEvent
fun mapRoavar() {
    onNpcClick(ROAVAR, options = arrayOf("Talk-to")) { (player, npc) -> player.roavarDialogue(npc) }
}
