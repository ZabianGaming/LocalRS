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
| 2157 | Hervi | OSRS Transcript:Hervi | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2156 | Randivor | OSRS Transcript:Randivor | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2152 | Santiri | OSRS Transcript:Santiri | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2153 | Saro | OSRS Transcript:Saro | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2151 | Vigr | OSRS Transcript:Vigr | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2160 | Tati | OSRS Transcript:Tati | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2162 | Vermundi | OSRS Transcript:Vermundi | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 2159 | Gulldamar | OSRS Transcript:Gulldamar | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 4248 | Stonemason | OSRS Transcript:Stonemason | keldagrim/npcs/KeldagrimShopkeepers.kt |
| 1393 | Fishmonger | OSRS Transcript:Fishmonger (Miscellania) | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 1369 | Fishmonger | OSRS Transcript:Fishmonger (Etceteria) | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 1394 | Greengrocer | OSRS Transcript:Greengrocer (Miscellania) | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 1370 | Greengrocer | OSRS Transcript:Greengrocer (Etceteria) | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 3922 | Finn | OSRS Transcript:Finn | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 3921 | Halla | OSRS Transcript:Halla | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 3923 | Osvald | OSRS Transcript:Osvald | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 3920 | Runa | OSRS Transcript:Runa | miscellania/npcs/MiscellaniaShopkeepers.kt |
| 1433 | Solihib | OSRS Transcript:Solihib | ape_atoll/npcs/ApeAtollShopkeepers.kt |
| 1434 | Daga | OSRS Transcript:Daga (dragon scimitar sale omitted) | ape_atoll/npcs/ApeAtollShopkeepers.kt |
| 1435 | Tutab | OSRS Transcript:Tutab | ape_atoll/npcs/ApeAtollShopkeepers.kt |
| 1437 | Hamab | OSRS Transcript:Hamab | ape_atoll/npcs/ApeAtollShopkeepers.kt |
| 560 | Jiminua | OSRS Transcript:Jiminua | karamja/npcs/Jiminua.kt |
| 2620 | TzHaar-Hur-Tel | OSRS Transcript:TzHaar-Hur-Tel (JalYt-Ket caste, as existing TzHaar dialogue) | tzhaar/npcs/TzHaarHurShopkeepers.kt |
| 2622 | TzHaar-Hur-Lek | OSRS Transcript:TzHaar-Hur-Lek (JalYt-Ket caste, as existing TzHaar dialogue) | tzhaar/npcs/TzHaarHurShopkeepers.kt |
| 3161 | Charley | OSRS Transcript:Charley | mos_le_harmless/npcs/MosLeHarmlessShopkeepers.kt |
| 3163 | Joe | OSRS Transcript:Joe | mos_le_harmless/npcs/MosLeHarmlessShopkeepers.kt |
| 3164 | Mama | OSRS Transcript:Mama | mos_le_harmless/npcs/MosLeHarmlessShopkeepers.kt |
| 3162 | Smith | OSRS Transcript:Smith (cutlass sales omitted) | mos_le_harmless/npcs/MosLeHarmlessShopkeepers.kt |

## Skipped (excluded systems)

NPCs whose only dialogue depends on quests, minigames, diaries, events or
clues that are outside this work.

| Id | Name | Reason |
|---|---|---|
| 605 | Sir Vyvin | Dialogue depends on the White Knight rank system (Wanted!); no shop is configured for him |
| 1972 | Rasolo | Dialogue depends on Desert Treasure progress |
| 1315 | Fish monger | Dialogue depends on The Fremennik Trials (outerlander refusal before, Fremennik dialogue after); revisit with a quest check |
| 1316 | Fur trader | Dialogue depends on The Fremennik Trials (outerlander refusal before, Fremennik dialogue after); revisit with a quest check |
| 1282 | Sigmund The Merchant | Dialogue depends on The Fremennik Trials (outerlander refusal before, Fremennik dialogue after); revisit with a quest check |
| 1303 | Skulgrimen | Dialogue depends on The Fremennik Trials (outerlander refusal before, Fremennik dialogue after); revisit with a quest check |

## Needs manual review

NPCs with no usable dialogue on the OSRS or RS3 wiki. They are left
unchanged.

| Id | Name | Location (x,y,plane) | Wiki pages checked |
|---|---|---|---|
| 246 | Beefy Bill | 3180,3320,0 | RS3 Transcript:Beefy Bill (no OSRS page). Dialogue offers his item-banking service, which this game does not implement |
| 6892 | Pet shop owner | 2576,3078,0 | RS3 Transcript:Pet shop owner (Yanille) (no OSRS page). Main option sells puppies through the Pick a Puppy interface, which this game does not implement |
| 3166 | Mike | 3695,2978,0 | OSRS Transcript:Mike. Dialogue opens Dodgy Mike's Second Hand Clothing, which has no shop data in this game |
| 2623 | TzHaar-Hur-Roh | 4655,5172,0 | RS3 Transcript:TzHaar-Hur-Roh only (no OSRS page). Its dialogue honours players as TokHaar after the Fight Kiln, which needs a caste check |

## Open: shop and exchange NPCs

| Id | Name | Location (x,y,plane) | Working options |
|---|---|---|---|
| 14862 | Alfred Stonemason | 2894,3453,0 | Trade |
| 3541 | Aurel | 3517,3241,0 | Trade |
| 471 | Bolkoy | 2527,3161,1 | Trade |
| 12195 | Captain Ethar | 2644,2676,0 | Exchange |
| 1981 | Carpenter | 3313,2770,0 | Trade |
| 2356 | Dalldav | 2324,3164,0 | Trade |
| 14165 | Darkmeyer blood trader | 3603,3345,0 | Trade |
| 14164 | Darkmeyer trader | 3669,3380,0 | Trade |
| 1980 | Embalmer | 3287,2754,0 | Trade |
| 2352 | Eudav | 2334,3182,0 | Trade |
| 2520 | Gabooty | 2785,3066,0 | Trade-Co-op|Trade-Drinks |
| 2357 | Gethin | 2335,3158,1 | Trade |
| 851 | Gnome Waiter | 2448,3503,1 | Trade |
| 602 | Gulluck | 2468,3486,2 | Trade |
| 4362 | Honest Jimmy | 3812,3021,0 | Trade |
| 5112 | Hunting expert | 2710,3830,1 | Trade |
| 566 | Irksol | 2481,4471,0 | Trade |
| 14868 | Jacquelyn Manslaughter | 2909,3423,0 | Trade |
| 564 | Jukat | 2483,4453,0 | Trade |
| 5111 | Leon | 2567,3085,0 | Trade |
| 903 | Lundail | 2535,4719,0 | Trade |
| 5798 | Lurgon | 2717,5315,0 | Trade |
| 14866 | Magestix | 2931,3449,0 | Trade |
| 4516 | Melana Moonlander | 2095,3906,0 | Trade |
| 14620 | Merchant | 4623,5453,3 | Trade|Exchange |
| 14881 | Mess Sergeant Ramsey | 2896,3442,0 | Trade |
| 5781 | Miltog | 2723,5321,0 | Trade |
| 874 | Ogre merchant | 2528,3048,0 | Trade |
| 875 | Ogre trader | 2513,3034,0 | Trade |
| 876 | Ogre trader | 2525,3043,0 | Trade |
| 2564 | Ordan | 1935,4967,0 | Trade |
| 2353 | Oronwen | 2324,3179,0 | Trade |
| 544 | Ranael | 3316,3164,0 | Trade |
| 7601 | Reggie | 1697,5605,0 | Trade |
| 5780 | Reldak | 2722,5313,0 | Trade |
| 4518 | Rimae Sirsalis | 2104,3907,0 | Trade |
| 1042 | Roavar | 3493,3471,0 | Trade |
| 601 | Rometti | 2482,3510,1 | Trade |
| 1038 | Rufus | 3507,3496,0 | Trade |
| 3038 | Seddu | 3407,2926,0 | Trade |
| 11674 | Shopkeeper Kofi | 2902,3150,0 | Trade |
| 11226 | Smuggler | 983,1125,0 | Trade |
| 3799 | Squire | 2646,2663,0 | Trade |
| 3798 | Squire | 2659,2652,0 | Trade |
| 3796 | Squire | 2667,2659,0 | Trade |
| 2039 | Uglug Nar | 2442,3049,0 | Trade |
| 3786 | Void Knight | 2647,2660,0 | Exchange |
| 5956 | Void Knight | 2652,2660,0 | Exchange |
| 3789 | Void Knight | 2653,2652,0 | Exchange |
| 3788 | Void Knight | 2658,2647,0 | Exchange |
