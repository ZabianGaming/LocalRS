# NPC dialogue coverage (issue #6)

Tracks the NPCs whose **Talk-to** printed `Nothing interesting happens.<id>`.
See the design in `docs/superpowers/specs/2026-12-22-npc-dialogue-design.md`.

Re-check with the Windows lab audit, which boots the world and reports every
spawned NPC whose options have no handler:

```powershell
C:\Tools\LocalRS-lab\Run-NpcDialogueAudit.ps1 -ExpectHandled <id>,<id>
```

Baseline on 2026-12-22: 4,233 spawned NPC ids; 1,222 with an unhandled
Talk-to (including 18 spelled `Talk-To`); 121 of those are shop or exchange
NPCs whose other options already work.

## Fixed

| Id | Name | Source | File |
|---|---|---|---|
| 1778 | William | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1779 | Ian | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1780 | Larry | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1781 | Darren | OSRS Transcript:Richard (merchant) (shared cape seller text; Darren has no OSRS transcript) | wilderness/npcs/WildernessCapeSellers.kt |
| 1782 | Edward | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1783 | Richard | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1784 | Neil | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1785 | Edmond | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1786 | Simon | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 1787 | Sam | OSRS Transcript:Richard (merchant) (shared cape seller text) | wilderness/npcs/WildernessCapeSellers.kt |
| 549 | Horvik | OSRS Transcript:Horvik | varrock/npcs/Horvik.kt |
| 550 | Lowe | OSRS Transcript:Lowe | varrock/npcs/Lowe.kt |
| 551 | Shopkeeper | OSRS Transcript:Shop keeper (Varrock Swordshop) | varrock/npcs/VarrockSwordShop.kt |
| 552 | Shop assistant | OSRS Transcript:Shop assistant (Varrock Swordshop) | varrock/npcs/VarrockSwordShop.kt |
| 3205 | Romily Weaklax | OSRS Transcript:Romily Weaklax (pie errands omitted) | varrock/npcs/RomilyWeaklax.kt |
| 659 | Party Pete | OSRS Transcript:Party Pete | falador/npcs/PartyPete.kt |
| 4251 | Garden supplier | OSRS Transcript:Garden supplier | falador/npcs/GardenSupplier.kt |
| 4650 | Trader Stan | OSRS Transcript:Trader Stan (Merchant's paint and charter item checks omitted) | port_sarim/npcs/TraderStan.kt |
| 596 | Fat Tony | OSRS Transcript:Fat Tony | wilderness/npcs/FatTony.kt |
| 586 | Gaius | OSRS Transcript:Gaius | burthorpe/npcs/Gaius.kt |
| 797 | Helemos | OSRS Transcript:Helemos | burthorpe/npcs/Helemos.kt |
| 587 | Jatix | OSRS Transcript:Jatix | taverley/npcs/Jatix.kt |
| 589 | Zenesha | OSRS Transcript:Zenesha | ardougne/npcs/Zenesha.kt |
| 932 | Fionella | OSRS Transcript:Fionella | ardougne/npcs/LegendsGuildShops.kt |
| 933 | Siegfried Erkle | OSRS Transcript:Siegfried Erkle | ardougne/npcs/LegendsGuildShops.kt |
| 592 | Roachey | OSRS Transcript:Roachey | ardougne/npcs/Roachey.kt |
| 4856 | Ezekial Lovecraft | OSRS Transcript:Ezekial Lovecraft | ardougne/npcs/EzekialLovecraft.kt |
| 461 | Magic Store owner | RS3 Transcript:Magic Store owner | yanille/npcs/MagicStoreOwner.kt |
| 534 | Fairy shopkeeper | RS3 Transcript:Fairy shopkeeper | zanaris/npcs/ZanarisGeneralStore.kt |
| 535 | Fairy shop assistant | OSRS Transcript:Fairy shop assistant | zanaris/npcs/ZanarisGeneralStore.kt |
| 2305 | Vanessa | OSRS Transcript:Vanessa | global/npcs/FarmingShopkeepers.kt |
| 2306 | Richard | OSRS Transcript:Richard (Ardougne) | global/npcs/FarmingShopkeepers.kt |
| 2307 | Alice | OSRS Transcript:Alice (Animal Magnetism variant omitted) | global/npcs/FarmingShopkeepers.kt |

## Skipped (excluded systems)

NPCs whose only dialogue depends on quests, minigames, diaries, events or
clues that are outside this work.

| Id | Name | Reason |
|---|---|---|
| 605 | Sir Vyvin | Dialogue depends on the White Knight rank system (Wanted!); no shop is configured for him |
| 1972 | Rasolo | Dialogue depends on Desert Treasure progress |

## Needs manual review

NPCs with no usable dialogue on the OSRS or RS3 wiki. They are left
unchanged.

| Id | Name | Location (x,y,plane) | Wiki pages checked |
|---|---|---|---|
| 246 | Beefy Bill | 3180,3320,0 | RS3 Transcript:Beefy Bill (no OSRS page). Dialogue offers his item-banking service, which this game does not implement |
| 6892 | Pet shop owner | 2576,3078,0 | RS3 Transcript:Pet shop owner (Yanille) (no OSRS page). Main option sells puppies through the Pick a Puppy interface, which this game does not implement |

## Open: shop and exchange NPCs

| Id | Name | Location (x,y,plane) | Working options |
|---|---|---|---|
| 14862 | Alfred Stonemason | 2894,3453,0 | Trade |
| 3541 | Aurel | 3517,3241,0 | Trade |
| 471 | Bolkoy | 2527,3161,1 | Trade |
| 12195 | Captain Ethar | 2644,2676,0 | Exchange |
| 1981 | Carpenter | 3313,2770,0 | Trade |
| 3161 | Charley | 3673,2970,0 | Trade |
| 1434 | Daga | 2759,2775,0 | Trade |
| 2356 | Dalldav | 2324,3164,0 | Trade |
| 14165 | Darkmeyer blood trader | 3603,3345,0 | Trade |
| 14164 | Darkmeyer trader | 3669,3380,0 | Trade |
| 1980 | Embalmer | 3287,2754,0 | Trade |
| 2352 | Eudav | 2334,3182,0 | Trade |
| 3922 | Finn | 2508,10260,0 | Trade |
| 1315 | Fish monger | 2646,3675,0 | Trade |
| 1393 | Fishmonger | 2518,3866,0 | Trade |
| 1369 | Fishmonger | 2605,3876,0 | Trade |
| 1316 | Fur trader | 2640,3675,0 | Trade |
| 2520 | Gabooty | 2785,3066,0 | Trade-Co-op|Trade-Drinks |
| 2357 | Gethin | 2335,3158,1 | Trade |
| 851 | Gnome Waiter | 2448,3503,1 | Trade |
| 1394 | Greengrocer | 2516,3864,0 | Trade |
| 1370 | Greengrocer | 2602,3876,0 | Trade |
| 2159 | Gulldamar | 2885,10196,0 | Trade |
| 602 | Gulluck | 2468,3486,2 | Trade |
| 3921 | Halla | 2506,10250,0 | Trade |
| 1437 | Hamab | 2781,2793,0 | Trade |
| 2157 | Hervi | 2887,10212,0 | Trade |
| 4362 | Honest Jimmy | 3812,3021,0 | Trade |
| 5112 | Hunting expert | 2710,3830,1 | Trade |
| 566 | Irksol | 2481,4471,0 | Trade |
| 14868 | Jacquelyn Manslaughter | 2909,3423,0 | Trade |
| 560 | Jiminua | 2766,3122,0 | Trade |
| 3163 | Joe | 3666,2990,0 | Trade |
| 564 | Jukat | 2483,4453,0 | Trade |
| 5111 | Leon | 2567,3085,0 | Trade |
| 903 | Lundail | 2535,4719,0 | Trade |
| 5798 | Lurgon | 2717,5315,0 | Trade |
| 14866 | Magestix | 2931,3449,0 | Trade |
| 3164 | Mama | 3663,2980,0 | Trade |
| 4516 | Melana Moonlander | 2095,3906,0 | Trade |
| 14620 | Merchant | 4623,5453,3 | Trade|Exchange |
| 14881 | Mess Sergeant Ramsey | 2896,3442,0 | Trade |
| 3166 | Mike | 3695,2978,0 | Trade |
| 5781 | Miltog | 2723,5321,0 | Trade |
| 874 | Ogre merchant | 2528,3048,0 | Trade |
| 875 | Ogre trader | 2513,3034,0 | Trade |
| 876 | Ogre trader | 2525,3043,0 | Trade |
| 2564 | Ordan | 1935,4967,0 | Trade |
| 2353 | Oronwen | 2324,3179,0 | Trade |
| 3923 | Osvald | 2521,10251,0 | Trade |
| 544 | Ranael | 3316,3164,0 | Trade |
| 2156 | Randivor | 2892,10212,0 | Trade |
| 7601 | Reggie | 1697,5605,0 | Trade |
| 5780 | Reldak | 2722,5313,0 | Trade |
| 4518 | Rimae Sirsalis | 2104,3907,0 | Trade |
| 1042 | Roavar | 3493,3471,0 | Trade |
| 601 | Rometti | 2482,3510,1 | Trade |
| 1038 | Rufus | 3507,3496,0 | Trade |
| 3920 | Runa | 2528,10259,0 | Trade |
| 2152 | Santiri | 2830,10230,0 | Trade |
| 2153 | Saro | 2827,10199,0 | Trade |
| 3038 | Seddu | 3407,2926,0 | Trade |
| 11674 | Shopkeeper Kofi | 2902,3150,0 | Trade |
| 1282 | Sigmund The Merchant | 2641,3680,0 | Trade |
| 1303 | Skulgrimen | 2663,3694,0 | Trade |
| 3162 | Smith | 3689,2954,0 | Trade |
| 11226 | Smuggler | 983,1125,0 | Trade |
| 1433 | Solihib | 2769,2789,0 | Trade |
| 3799 | Squire | 2646,2663,0 | Trade |
| 3798 | Squire | 2659,2652,0 | Trade |
| 3796 | Squire | 2667,2659,0 | Trade |
| 4248 | Stonemason | 2848,10182,0 | Trade |
| 2160 | Tati | 2926,10212,0 | Trade |
| 1435 | Tutab | 2757,2770,0 | Trade |
| 2622 | TzHaar-Hur-Lek | 4689,5173,0 | Trade |
| 2623 | TzHaar-Hur-Roh | 4655,5172,0 | Trade |
| 2620 | TzHaar-Hur-Tel | 4701,5153,0 | Trade |
| 2039 | Uglug Nar | 2442,3049,0 | Trade |
| 2162 | Vermundi | 2886,10186,0 | Trade |
| 2151 | Vigr | 2871,10209,0 | Trade |
| 3786 | Void Knight | 2647,2660,0 | Exchange |
| 5956 | Void Knight | 2652,2660,0 | Exchange |
| 3789 | Void Knight | 2653,2652,0 | Exchange |
| 3788 | Void Knight | 2658,2647,0 | Exchange |
