# Unreleased changes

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
