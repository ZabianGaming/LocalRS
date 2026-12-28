# Issue #25 dialogue review

This review for [issue #25](https://github.com/ZabianGaming/LocalRS/issues/25) is based on the source at `71badcc1`. The two in-game cleanup batches have been applied. The optional launcher packaging row remains open.

## Remove whole dialogue boxes

| Where | Boxes to remove | What the player sees next |
| --- | --- | --- |
| Tutorial Island guide, introduction | The two boxes beginning “I would also suggest reading through some of the” and “contains maps and helpful tips”. Both describe the website and Knowledge Base. | The prompt to click the flashing spanner. Continue advances to `OPEN_SETTINGS`. |
| Brother Brace, Friends and Ignores | The box beginning “Yes, you should read the rules of conduct on the website”. | Keep the player's question. Open the following box with “Yes. Always try to be courteous to other players. Remember, there are real people behind the characters you meet.” Keep the rest of the exchange and the `LEAVE_CHURCH_AREA` callback. |
| Terrova, leaving Tutorial Island | The box beginning “If all else fails, visit the [server name] website” and the later removal of Lumbridge-specific directions and map-icon boxes. | A mainland welcome with signpost and Home Teleport advice. The default start is Burthorpe and the actual destination is configurable. The welcome still handles teleporting, ending the tutorial, restoring tabs, granting starter items and awarding the achievement. Both Yes and No remain available. |

## Reword dialogue and tutorial prompts

| Where | Proposed wording |
| --- | --- |
| Combat Instructor, first Wilderness recap box after the wealth warning | “Players can attack each other in the Wilderness. It's the haunt of many player killers, or PKers.” |
| Combat Instructor, following Wilderness recap box | “The Wilderness works differently from the rest of Gielinor. Be ready for other players to attack you.” Keep the warning and level-range instructions that follow. |
| Financial Advisor, quest income | “Now, the next way to earn money quickly is by doing quests. Many people will reward you for helping them.” |
| Master Chef, range recap | “Some foods can only be cooked on a range. Right-click the food you want to cook, select 'Use', then left-click the range.” |
| Master Chef, music recap | “Ah, yes. The music was created by the great bards Ian and Adam. As you explore Gielinor, you'll unlock more tunes. Click a tune in the music menu to listen to it.” |
| Survival Expert, fishing recap | “Ah, yes. Fishing! It's one of the most popular hobbies in Gielinor.” |
| Kaqemeex, Herblore explanation, vial instruction | Keep the existing instructions to fill the vial and add the ingredients. Remove the preceding website reference. |
| Kaqemeex, Herblore explanation, farewell | “Good luck with your Herblore, adventurer.” Keep the preceding explanation of level requirements and the player's reply. |
| Tutorial Island, `TALK_TO_GUIDE` | “To start the tutorial, left-click the Tutorial Guide in this room. Look for the flashing yellow arrow above his head. If you can't see him, use the arrow keys to rotate the view.” |
| Tutorial Island, `TALK_TO_GUIDE_2` | “Talk to the Tutorial Guide to continue.” |
| Tutorial Island, `LEAVE_SURVIVAL_EXPERT` | “Well done, you've just cooked your first meal.” |
| Tutorial Island, `OPEN_BANK` | “This is the bank, where you can store your valuables.” Keep the directions to the booth and how to open it. |

## Messages, names, and interface text

| Where | Proposed change |
| --- | --- |
| Tutorial Island guide NPC, ID 945 | Use “Tutorial Guide”, matching both tutorial prompts. |
| Tutorial completion and Skippy's skip route | Keep both world announcements. Use “[player] has just joined Single RS 2012!” with the configured display name. |
| Both `Player` welcome messages | Use “Welcome to Single RS 2012.” with the configured display name. Default to the project title and normalize the legacy default in existing world configs. Preserve custom world names. |
| `Bank`, interfaces 11, 13 and 762 | Use “Bank Deposit Box” for interface 11 and “Bank of Gielinor” for the other two. |
| Ectofuntus, unrecognized bone meal | “You can't offer this bone meal at the Ectofuntus.” Keep the early return before item removal. |
| Reaper, Rewards | “You can still earn Reaper points. Rewards are currently unavailable.” |
| Xuan's title shop | Remove the “Voter” listing and its “Voted” requirement. Share the row mapping between the labels and button handler. Characters already using the title keep it until they change or clear it. |
| Client interface and CS2 text | Preserve the original cache wording and stop opening the obsolete default game website from legacy client actions. |
| Fullscreen window and client game display name | Use “Single RS 2012 Full Screen” and “Single RS 2012”. The client game ID stays the same. |
| Optional desktop launcher packaging | Use “Single RS 2012” for display metadata. Check the legacy installer and desktop packages when reviewing their filenames and identifiers. The active launcher error dialog already says “LocalRS Launcher”. |

The current branch has no server-name reference in `PenguinHASController.kt`. The service-term search found Xuan's title and the two Discord prompts above. The donation dialogue in Draynor describes the in-game Restoration Fund. Keep it, along with dungeon party votes and the in-game voting-hat items.

A read-only search of decoded files from the lab cache found no literal Darkan or Discord matches in the scanned configuration, interface, CS2, NPC, object, item and quick-chat data. That check covers embedded strings. Rendered interface text and images still need a playthrough.

## Dialogue sources

- The OSRS history records the change from RuneScape Guide to Gielinor Guide. Its tutorial guide confirms the flashing arrow and settings instructions. This project uses the approved name “Tutorial Guide”. [OSRS Tutorial Island](https://oldschool.runescape.wiki/w/Tutorial_Island) · [OSRS Learning the Ropes](https://oldschool.runescape.wiki/w/Learning_the_Ropes)
- The RS3 history documents Terrova's former Lumbridge destination. The 2012 Troll Warzone update documents a Burthorpe start. LocalRS uses Burthorpe by default, with a configurable arrival tile. The revised welcome accommodates that setting. [RS3 Tutorial Island](https://runescape.wiki/w/Tutorial_Island) · [Troll Warzone update](https://runescape.wiki/w/Update:Troll_Warzone)
- Kaqemeex's wiki entries identify him as the Herblore teacher. The potion guide confirms the water vial, guam and eye of newt used in his existing example. The matching post-quest transcript was unavailable, so the vial instruction comes from the existing dialogue. [OSRS Kaqemeex](https://oldschool.runescape.wiki/w/Kaqemeex) · [RS3 Kaqemeex](https://runescape.wiki/w/Kaqemeex) · [RS3 potion guide](https://runescape.wiki/w/Potion)
- The Ectofuntus error and Reaper response are LocalRS-specific. RS3's Soul Reaper debuted in 2014 with a working rewards shop, so its reward dialogue would describe features this build lacks. [OSRS Ectofuntus](https://oldschool.runescape.wiki/w/Ectofuntus) · [RS3 Soul Reaper](https://runescape.wiki/w/Soul_Reaper)

## Implementation checks

- Start Tutorial Island, open settings, and advance past Brother Brace. Check the guide name against both instructions.
- Accept and decline Terrova's mainland offer. Check the welcome, configured arrival, starter items, restored tabs and the achievement on acceptance. Exercise Skippy's skip path separately.
- Open the bank and deposit box, inspect Xuan's title rows and click a neighboring title, and check the Reaper Rewards response.
- Check the title screen, fullscreen title and affected interfaces with a fresh config and a saved config containing the old default.
- Before renaming code and build identifiers, map compatibility for properties, reflection, launcher and updater arguments, and release packaging. The client game key also contributes to the preference filename and to a generated web URL. Review these callers before renaming it. Check legacy data lookup for `.darkanrs` and the MongoDB name. Keep the GPL notices and upstream data attribution.
