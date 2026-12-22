# Unreleased changes

- Some Varrock players now mine at the Varrock East mine (copper, tin and iron) or the Varrock West mine (clay, tin, iron and silver). They restock their lowest ore, move to the other mine when theirs is worked out, and bank at the nearest Varrock bank. Woodcutters on the west side of Varrock now chop near the Varrock West bank and bank there (#7).
- Some Lumbridge players now fish the River Lum for trout, salmon and pike, or Lumbridge Swamp for shrimp, anchovies, sardines and herring. They pick the spot that refills their lowest stock, climb the castle stairs to bank upstairs, and visit the Grand Exchange by lodestone (#7).
- Woodcutters unlock Draynor willows at level 30 and Seers' Village maples at level 45. They use the local lodestone for cross-region logging trips, bank what they chop, and bring the stock back to the Grand Exchange (#7).
- Catherby fishers choose fishing methods based on low stall stock. Unlocked fish appear in the stall, and real catches refill it when banked. Fishers keep training when stock is full (#7).
- Catherby fishers take their banked catch to the Grand Exchange. For trips between regions, they use the Varrock and Catherby lodestones and walk to their destination (#7).
- Varrock woodcutters make regular trading visits to the Grand Exchange. Individual gatherer stalls can sell eligible items as bank notes (#7).
- Varrock woodcutters replenish their log and oak log stalls by gathering what is low. They train when stock is full, adjust prices based on supply, and keep the coins from sales (#7).
- Give Max his own NPC name and combat level without looking up player highscores (#26).
- Preserve progress when leaving and rejoining the Elder Kiln egg-hatching scene, and remove its duplicate controller warning at startup (#26).
- Use the game's native loading artwork without probing the legacy JPEG decoder. Allow the game's native libraries to load and run Netty without deprecated Unsafe memory access (#26).

- Accept `run.bat --smoke-test` in source checkouts and Windows installations without the updater.
- Use the built game JARs when starting `run.bat` from a Windows source checkout.
- Document post-release cleanup for the Windows development lab.
- Join a hosted world with your own characters. Their progress is saved on your computer instead of the host's (#1).
- Show **Host a Game** and **Join a Game** in the same button style as **Check for Updates**, make the title-screen buttons slightly larger, and frame the sound, settings and quit icons to match, without their old black squares. Their frames light up on hover like the other buttons.
- Publish the in-game updater's incremental files on a separate `updates-` pre-release, so the release page lists only player downloads (#24). Players on v0.19.2 must download this release once; **Check for Updates** works from then on.
- Press Enter to toggle chat typing. Use WASD to move the camera while chat is locked (#2).
- Scroll to zoom the camera, adjust its wheel sensitivity in settings, or scroll over the minimap to zoom the map (#10, #13).
- Hold Shift and click an inventory item to drop it (#11).
- Every player can use `::admincommands` to browse personal cheats for levels, items, XP rates and quests. XP rates affect the player who sets them, and individual quest completion also completes prerequisites (#9, #12).
- Coin pickups, the Gold Accumulator, GE collections, trades and other coin rewards go to the money pouch. Right-click the pouch to withdraw a specific amount (#16).
- Historical late-2011 and early-2012 guide prices are used across the Grand Exchange and price checker. Large-value offers and refunds handle coin amounts correctly (#20).
- Buy items directly from the Grand Exchange with a timed delivery or an instant purchase at a price-based premium. Delivery time scales with the bid and order size, and genuine player trades receive priority. Outstanding offers and uncollected purchases follow the character through local and hosted saves, including time spent offline (#19).
- Sell items to the Grand Exchange without waiting for another player. Sale times scale with the asking price and order size, and eligible general stores offer better immediate payouts than instant GE sales (#18).
- Graphics settings and the completed auto-setup choice survive restarts and game updates. Existing preferences migrate to the local save directory, and the auto-setup option remains available in settings (#22).
- Max is a single roaming NPC who continues his existing skilling tasks. Trade with him to buy his cape and hood for 2,475,000 coins after reaching base level 99 in all 25 skills (#5).
- Press Esc to toggle logout options using the same action as the X button. Open dialogs and inventory or central interfaces close first, while chat and native text-entry prompts retain their existing keyboard behavior (#23).
