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

## Skipped (excluded systems)

NPCs whose only dialogue depends on quests, minigames, diaries, events or
clues that are outside this work.

| Id | Name | Reason |
|---|---|---|

## Needs manual review

NPCs with no usable dialogue on the OSRS or RS3 wiki. They are left
unchanged.

| Id | Name | Location (x,y,plane) | Wiki pages checked |
|---|---|---|---|

## Open: shop and exchange NPCs

| Id | Name | Location (x,y,plane) | Working options |
|---|---|---|---|
| 14862 | Alfred Stonemason | 2894,3453,0 | Trade |
| 2307 | Alice | 3627,3526,0 | Trade |
| 3541 | Aurel | 3517,3241,0 | Trade |
| 246 | Beefy Bill | 3180,3320,0 | Trade |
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
| 4856 | Ezekial Lovecraft | 2732,3290,0 | Shop |
| 535 | Fairy shop assistant | 2376,4447,0 | Trade |
| 534 | Fairy shopkeeper | 2375,4449,0 | Trade |
| 596 | Fat Tony | 3036,3707,0 | Trade |
| 3922 | Finn | 2508,10260,0 | Trade |
| 932 | Fionella | 2725,3378,1 | Trade |
| 1315 | Fish monger | 2646,3675,0 | Trade |
| 1393 | Fishmonger | 2518,3866,0 | Trade |
| 1369 | Fishmonger | 2605,3876,0 | Trade |
| 1316 | Fur trader | 2640,3675,0 | Trade |
| 2520 | Gabooty | 2785,3066,0 | Trade-Co-op|Trade-Drinks |
| 586 | Gaius | 2922,3575,0 | Trade |
| 4251 | Garden supplier | 3014,3382,0 | Trade |
| 2357 | Gethin | 2335,3158,1 | Trade |
| 851 | Gnome Waiter | 2448,3503,1 | Trade |
| 1394 | Greengrocer | 2516,3864,0 | Trade |
| 1370 | Greengrocer | 2602,3876,0 | Trade |
| 2159 | Gulldamar | 2885,10196,0 | Trade |
| 602 | Gulluck | 2468,3486,2 | Trade |
| 3921 | Halla | 2506,10250,0 | Trade |
| 1437 | Hamab | 2781,2793,0 | Trade |
| 797 | Helemos | 2911,3515,1 | Trade |
| 2157 | Hervi | 2887,10212,0 | Trade |
| 4362 | Honest Jimmy | 3812,3021,0 | Trade |
| 549 | Horvik | 3229,3438,0 | Trade |
| 5112 | Hunting expert | 2710,3830,1 | Trade |
| 566 | Irksol | 2481,4471,0 | Trade |
| 14868 | Jacquelyn Manslaughter | 2909,3423,0 | Trade |
| 587 | Jatix | 2888,3415,0 | Trade |
| 560 | Jiminua | 2766,3122,0 | Trade |
| 3163 | Joe | 3666,2990,0 | Trade |
| 564 | Jukat | 2483,4453,0 | Trade |
| 5111 | Leon | 2567,3085,0 | Trade |
| 550 | Lowe | 3232,3423,0 | Trade |
| 903 | Lundail | 2535,4719,0 | Trade |
| 5798 | Lurgon | 2717,5315,0 | Trade |
| 14866 | Magestix | 2931,3449,0 | Trade |
| 461 | Magic Store owner | 2595,3087,1 | Trade |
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
| 659 | Party Pete | 3052,3373,0 | Trade |
| 6892 | Pet shop owner | 2576,3078,0 | Trade |
| 544 | Ranael | 3316,3164,0 | Trade |
| 2156 | Randivor | 2892,10212,0 | Trade |
| 1972 | Rasolo | 2535,3432,0 | Trade |
| 7601 | Reggie | 1697,5605,0 | Trade |
| 5780 | Reldak | 2722,5313,0 | Trade |
| 2306 | Richard | 2646,3364,0 | Trade |
| 4518 | Rimae Sirsalis | 2104,3907,0 | Trade |
| 592 | Roachey | 2588,3405,0 | Trade |
| 1042 | Roavar | 3493,3471,0 | Trade |
| 601 | Rometti | 2482,3510,1 | Trade |
| 3205 | Romily Weaklax | 3139,3448,0 | Trade |
| 1038 | Rufus | 3507,3496,0 | Trade |
| 3920 | Runa | 2528,10259,0 | Trade |
| 2152 | Santiri | 2830,10230,0 | Trade |
| 2153 | Saro | 2827,10199,0 | Trade |
| 3038 | Seddu | 3407,2926,0 | Trade |
| 552 | Shop assistant | 3205,3399,0 | Trade |
| 11674 | Shopkeeper Kofi | 2902,3150,0 | Trade |
| 551 | Shopkeeper | 3203,3397,0 | Trade |
| 933 | Siegfried Erkle | 2725,3381,2 | Trade |
| 1282 | Sigmund The Merchant | 2641,3680,0 | Trade |
| 605 | Sir Vyvin | 2983,3335,2 | Trade |
| 1303 | Skulgrimen | 2663,3694,0 | Trade |
| 3162 | Smith | 3689,2954,0 | Trade |
| 11226 | Smuggler | 983,1125,0 | Trade |
| 1433 | Solihib | 2769,2789,0 | Trade |
| 3799 | Squire | 2646,2663,0 | Trade |
| 3798 | Squire | 2659,2652,0 | Trade |
| 3796 | Squire | 2667,2659,0 | Trade |
| 4248 | Stonemason | 2848,10182,0 | Trade |
| 2160 | Tati | 2926,10212,0 | Trade |
| 4650 | Trader Stan | 3033,3193,0 | Trade |
| 1435 | Tutab | 2757,2770,0 | Trade |
| 2622 | TzHaar-Hur-Lek | 4689,5173,0 | Trade |
| 2623 | TzHaar-Hur-Roh | 4655,5172,0 | Trade |
| 2620 | TzHaar-Hur-Tel | 4701,5153,0 | Trade |
| 2039 | Uglug Nar | 2442,3049,0 | Trade |
| 2305 | Vanessa | 2821,3463,0 | Trade |
| 2162 | Vermundi | 2886,10186,0 | Trade |
| 2151 | Vigr | 2871,10209,0 | Trade |
| 3786 | Void Knight | 2647,2660,0 | Exchange |
| 5956 | Void Knight | 2652,2660,0 | Exchange |
| 3789 | Void Knight | 2653,2652,0 | Exchange |
| 3788 | Void Knight | 2658,2647,0 | Exchange |
| 589 | Zenesha | 2660,3291,0 | Trade |
