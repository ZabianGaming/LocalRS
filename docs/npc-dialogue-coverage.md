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

After the shop pass: 1,127 Talk-to rows remain (95 shop NPCs fixed) and other
unhandled options are unchanged at 173. Compare both numbers after each batch:
a handler registered by NPC id hides handlers registered by that NPC's name, so
an id registration can break another option (the Void Knights' Exchange is
registered by name, so their Talk-to is too).

## Fixed

Shop and exchange NPCs first, then other NPCs in the order they were done.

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
| 851 | Gnome Waiter | OSRS Transcript:Gnome Waiter (sell-dishes option omitted) | tree_gnome_stronghold/npcs/GnomeStrongholdShopkeepers.kt |
| 602 | Gulluck | OSRS Transcript:Gulluck | tree_gnome_stronghold/npcs/GnomeStrongholdShopkeepers.kt |
| 601 | Rometti | OSRS Transcript:Rometti | tree_gnome_stronghold/npcs/GnomeStrongholdShopkeepers.kt |
| 471 | Bolkoy | OSRS Transcript:Bolkoy (before and after Tree Gnome Village) | tree_gnome_village/npcs/Bolkoy.kt |
| 11674 | Shopkeeper Kofi | RS3 Transcript:Shopkeeper Kofi (before and after A Void Dance) | karamja/npcs/ShopkeeperKofi.kt |
| 874 | Ogre merchant | OSRS Transcript:Ogre merchant | gu_tanoth/npcs/OgreMerchant.kt |
| 3038 | Seddu | OSRS Transcript:Seddu | nardah/npcs/Seddu.kt |
| 544 | Ranael | OSRS Transcript:Ranael | al_kharid/npcs/Ranael.kt |
| 566 | Irksol | OSRS Transcript:Irksol | zanaris/npcs/ZanarisMarket.kt |
| 564 | Jukat | OSRS Transcript:Jukat | zanaris/npcs/ZanarisMarket.kt |
| 903 | Lundail | OSRS Transcript:Lundail (diary rune claim omitted) | wilderness/npcs/Lundail.kt |
| 1038 | Rufus | OSRS Transcript:Rufus | canifis/npcs/Rufus.kt |
| 1042 | Roavar | OSRS Transcript:Roavar (pre-Blood Moon Rises gossip) | canifis/npcs/Roavar.kt |
| 5798 | Lurgon | OSRS Transcript:Lurgon (food-market options omitted) | dorgeshuun/npcs/DorgeshKaanMarket.kt |
| 5781 | Miltog | OSRS Transcript:Miltog | dorgeshuun/npcs/DorgeshKaanMarket.kt |
| 5780 | Reldak | OSRS Transcript:Reldak | dorgeshuun/npcs/DorgeshKaanMarket.kt |
| 4516 | Melana Moonlander | OSRS Transcript:Melana Moonlander | lunar_isle/npcs/MoonClanShopkeepers.kt |
| 4518 | Rimae Sirsalis | OSRS Transcript:Rimae Sirsalis | lunar_isle/npcs/MoonClanShopkeepers.kt |
| 2564 | Ordan | OSRS Transcript:Ordan | keldagrim/npcs/Ordan.kt |
| 2356 | Dalldav | OSRS Transcript:Dalldav | tirannwn/npcs/LletyaShopkeepers.kt |
| 2352 | Eudav | OSRS Transcript:Eudav | tirannwn/npcs/LletyaShopkeepers.kt |
| 2353 | Oronwen | OSRS Transcript:Oronwen | tirannwn/npcs/LletyaShopkeepers.kt |
| 5112 | Hunting expert | OSRS Transcript:Hunting expert (cape uses the game's skillcape offer; Hunter kit omitted) | rellekka/npcs/HuntingExpert.kt |
| 14866 | Magestix | RS3 Transcript:Magestix (historical dialogue) | taverley/npcs/TaverleyShopkeepers.kt |
| 14881 | Mess Sergeant Ramsey | RS3 Transcript:Cook Ramsey (skill-menu option omitted) | taverley/npcs/TaverleyShopkeepers.kt |
| 14164 | Darkmeyer trader | RS3 Transcript:Darkmeyer trader | meiyerditch/npcs/DarkmeyerTraders.kt |
| 14165 | Darkmeyer blood trader | RS3 Transcript:Darkmeyer blood trader | meiyerditch/npcs/DarkmeyerTraders.kt |
| 3786 | Void Knight | OSRS Transcript:Void Knight (registered by name with their Exchange option) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 3788 | Void Knight | OSRS Transcript:Void Knight (registered by name with their Exchange option) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 3789 | Void Knight | OSRS Transcript:Void Knight (registered by name with their Exchange option) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 5956 | Void Knight | OSRS Transcript:Void Knight (registered by name with their Exchange option) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 3796 | Squire | OSRS Transcript:Squire (Void Knights ranged shop) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 3798 | Squire | OSRS Transcript:Squire (Void Knights magic shop) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 3799 | Squire | OSRS Transcript:Squire (Void Knights general store) | void_knights_outpost/npcs/VoidKnightsOutpost.kt |
| 1315 | Fish monger | OSRS Transcript:Fish monger (before/after Fremennik Trials) | rellekka/npcs/RellekkaTraders.kt |
| 1316 | Fur trader | OSRS Transcript:Fur trader (Rellekka) (before/after Fremennik Trials) | rellekka/npcs/RellekkaTraders.kt |
| 1282 | Sigmund The Merchant | OSRS Transcript:Sigmund The Merchant (before/after Fremennik Trials) | rellekka/npcs/RellekkaTraders.kt |
| 1303 | Skulgrimen | OSRS Transcript:Skulgrimen (before/after Fremennik Trials) | rellekka/npcs/RellekkaTraders.kt |
| 605 | Sir Vyvin | OSRS Transcript:Sir Vyvin (layered: White Knight armoury ranks deferred) | falador/npcs/SirVyvin.kt |
| 1972 | Rasolo | OSRS Transcript:Rasolo (layered: Desert Treasure ring replacement deferred) | seers_village/npcs/Rasolo.kt |
| 2039 | Uglug Nar | OSRS Transcript:Uglug Nar (layered: balm shop unlock deferred) | feldip_hills/npcs/UglugNar.kt |
| 3541 | Aurel | OSRS Transcript:Aurel (layered: post-quest only; Gadderhammer resale deferred) | burgh_de_rott/npcs/Aurel.kt |
| 1980 | Embalmer | OSRS Transcript:Embalmer (layered: post-quest only; Contact! shop has no data) | sophanem/npcs/SophanemResidents.kt |
| 1981 | Carpenter | OSRS Transcript:Carpenter (layered: post-quest only) | sophanem/npcs/SophanemResidents.kt |
| 3236 | Workman | OSRS Transcript:Workman | falador/npcs/FaladorResidents.kt |
| 3235 | Apprentice workman | OSRS Transcript:Apprentice workman | falador/npcs/FaladorResidents.kt |
| 661 | Megan | OSRS Transcript:Megan (sells beer; dance emote omitted) | falador/npcs/FaladorResidents.kt |
| 1084 | Breoca | OSRS Transcript:Breoca (random lines before/after Death Plateau) | burthorpe/npcs/BurthorpeResidents.kt |
| 1085 | Ocga | OSRS Transcript:Ocga | burthorpe/npcs/BurthorpeResidents.kt |
| 1087 | Penda | OSRS Transcript:Penda | burthorpe/npcs/BurthorpeResidents.kt |
| 1088 | Hygd | OSRS Transcript:Hygd | burthorpe/npcs/BurthorpeResidents.kt |
| 1089 | Ceolburg | OSRS Transcript:Ceolburg | burthorpe/npcs/BurthorpeResidents.kt |
| 1090 | Hild | OSRS Transcript:Hild (Tale of Two Cats amulet branch omitted) | burthorpe/npcs/BurthorpeResidents.kt |
| 462 | Wizard Distentor | OSRS Transcript:Wizard Distentor (essence teleport after Rune Mysteries) | yanille/npcs/YanilleResidents.kt |
| 878 | Colonel Radick | OSRS Transcript:Colonel Radick | yanille/npcs/YanilleResidents.kt |
| 885 | Ceril Carnillean | OSRS Transcript:Ceril Carnillean (layered: after Hazeel Cult, Carnillean side) | ardougne/npcs/CarnilleanFamily.kt |
| 889 | Henryeta Carnillean | OSRS Transcript:Henryeta Carnillean (layered: Carnillean side after quest) | ardougne/npcs/CarnilleanFamily.kt |
| 2580 | Bernald | OSRS Transcript:Bernald (layered: before/after Garden of Tranquillity) | global/npcs/QuestFollowUpResidents.kt |
| 3292 | Maris | OSRS Transcript:Maris (before/after Vampyre Slayer) | global/npcs/QuestFollowUpResidents.kt |
| 662 | Lucy | OSRS Transcript:Lucy (sells beer) | falador/npcs/FaladorResidents.kt |
| 11 | Tramp | OSRS Transcript:Tramp (asked-again variant omitted) | varrock/npcs/Tramp.kt |
| 28 | Zookeeper | RS3 Transcript:Zookeeper | ardougne/npcs/ArdougneZoo.kt |
| 7570 | Zookeeper | RS3 Transcript:Zookeeper | ardougne/npcs/ArdougneZoo.kt |
| 7571 | Zookeeper | RS3 Transcript:Zookeeper | ardougne/npcs/ArdougneZoo.kt |
| 1469 | Monkey minder | OSRS Transcript:Monkey minder (greegree branches omitted) | ardougne/npcs/ArdougneZoo.kt |
| 7572 | Monkey minder | OSRS Transcript:Monkey minder | ardougne/npcs/ArdougneZoo.kt |
| 7573 | Monkey minder | OSRS Transcript:Monkey minder | ardougne/npcs/ArdougneZoo.kt |
| 6891 | Penguin keeper | RS3 Transcript:Penguin keeper (penguin egg offer deferred) | ardougne/npcs/ArdougneZoo.kt |
| 2059 | Zavistic Rarve | OSRS Transcript:Zavistic Rarve (layered: greeting after The Hand in the Sand) | yanille/npcs/WizardsGuild.kt |
| 4586 | Professor Imblewyn | OSRS Transcript:Professor Imblewyn | yanille/npcs/WizardsGuild.kt |
| 1798 | Phantuwti Fanstuwi Farsight | OSRS Transcript:Phantuwti Fanstuwi Farsight | seers_village/npcs/PhantuwtiFanstuwiFarsight.kt |
| 14852 | Drill Sergeant Hartman | RS3 Transcript:Drill Sergeant Hartman (skills-menu option omitted) | burthorpe/npcs/BurthorpeTutors.kt |
| 14887 | Chaplain Sarah | RS3 Transcript:Sister Sarah (skills-menu option omitted) | burthorpe/npcs/BurthorpeTutors.kt |
| 14912 | Fred Binder | RS3 Transcript:Fred Binder (gives a rope) | burthorpe/npcs/BurthorpeTutors.kt |
| 15086 | Foppish Pierre | RS3 Transcript:Foppish Pierre (before Let Them Eat Pie) | burthorpe/npcs/BurthorpeTutors.kt |
| 6036 | Alexis | OSRS Transcript:Alexis | canifis/npcs/CanifisNpcs.kt |
| 6026 | Boris | OSRS Transcript:Boris | canifis/npcs/CanifisNpcs.kt |
| 6031 | Eduard | OSRS Transcript:Eduard | canifis/npcs/CanifisNpcs.kt |
| 6038 | Galina | OSRS Transcript:Galina | canifis/npcs/CanifisNpcs.kt |
| 6033 | Georgy | OSRS Transcript:Georgy | canifis/npcs/CanifisNpcs.kt |
| 6027 | Imre | OSRS Transcript:Imre | canifis/npcs/CanifisNpcs.kt |
| 6035 | Irina | OSRS Transcript:Irina | canifis/npcs/CanifisNpcs.kt |
| 6029 | Joseph | OSRS Transcript:Joseph | canifis/npcs/CanifisNpcs.kt |
| 6040 | Ksenia | OSRS Transcript:Ksenia | canifis/npcs/CanifisNpcs.kt |
| 6032 | Lev | OSRS Transcript:Lev | canifis/npcs/CanifisNpcs.kt |
| 6045 | Liliya | OSRS Transcript:Liliya | canifis/npcs/CanifisNpcs.kt |
| 6037 | Milla | OSRS Transcript:Milla | canifis/npcs/CanifisNpcs.kt |
| 6042 | Nikita | OSRS Transcript:Nikita | canifis/npcs/CanifisNpcs.kt |
| 6030 | Nikolai | OSRS Transcript:Nikolai | canifis/npcs/CanifisNpcs.kt |
| 6039 | Sofiya | OSRS Transcript:Sofiya | canifis/npcs/CanifisNpcs.kt |
| 6034 | Svetlana | OSRS Transcript:Svetlana | canifis/npcs/CanifisNpcs.kt |
| 6043 | Vera | OSRS Transcript:Vera | canifis/npcs/CanifisNpcs.kt |
| 6041 | Yadviga | OSRS Transcript:Yadviga | canifis/npcs/CanifisNpcs.kt |
| 6028 | Yuri | OSRS Transcript:Yuri | canifis/npcs/CanifisNpcs.kt |
| 6044 | Zoja | OSRS Transcript:Zoja | canifis/npcs/CanifisNpcs.kt |
| 1381 | Alrik | OSRS Transcript:Alrik | miscellania/npcs/MiscellaniaNpcs.kt |
| 1390 | Broddi | OSRS Transcript:Broddi | miscellania/npcs/MiscellaniaNpcs.kt |
| 3916 | Carpenter Kjallak | OSRS Transcript:Carpenter Kjallak | miscellania/npcs/MiscellaniaNpcs.kt |
| 1376 | Derrik | OSRS Transcript:Derrik | miscellania/npcs/MiscellaniaNpcs.kt |
| 1380 | Einar | OSRS Transcript:Einar | miscellania/npcs/MiscellaniaNpcs.kt |
| 3937 | Ferd | OSRS Transcript:Ferd | miscellania/npcs/MiscellaniaNpcs.kt |
| 1397 | Fisherman Frodi | OSRS Transcript:Fisherman Frodi | miscellania/npcs/MiscellaniaNpcs.kt |
| 1362 | Haming | OSRS Transcript:Haming | miscellania/npcs/MiscellaniaNpcs.kt |
| 3926 | Ingrid | OSRS Transcript:Ingrid | miscellania/npcs/MiscellaniaNpcs.kt |
| 1395 | Lumberjack Leif | OSRS Transcript:Lumberjack Leif | miscellania/npcs/MiscellaniaNpcs.kt |
| 1396 | Miner Magnus | OSRS Transcript:Miner Magnus | miscellania/npcs/MiscellaniaNpcs.kt |
| 1363 | Moldof | OSRS Transcript:Moldof | miscellania/npcs/MiscellaniaNpcs.kt |
| 1392 | Ragnvald | OSRS Transcript:Ragnvald | miscellania/npcs/MiscellaniaNpcs.kt |
| 1386 | Rannveig | OSRS Transcript:Rannveig | miscellania/npcs/MiscellaniaNpcs.kt |
| 3924 | Runolf | OSRS Transcript:Runolf | miscellania/npcs/MiscellaniaNpcs.kt |
| 1387 | Thora | OSRS Transcript:Thora | miscellania/npcs/MiscellaniaNpcs.kt |
| 3927 | Thora | OSRS Transcript:Thora | miscellania/npcs/MiscellaniaNpcs.kt |
| 1382 | Thorhild | OSRS Transcript:Thorhild | miscellania/npcs/MiscellaniaNpcs.kt |
| 3925 | Tjorvi | OSRS Transcript:Tjorvi | miscellania/npcs/MiscellaniaNpcs.kt |
| 1388 | Valgerd | OSRS Transcript:Valgerd | miscellania/npcs/MiscellaniaNpcs.kt |
| 2201 | Audmann | OSRS Transcript:Audmann | keldagrim/npcs/KeldagrimNpcs.kt |
| 2192 | Bentamir | OSRS Transcript:Bentamir | keldagrim/npcs/KeldagrimNpcs.kt |
| 2141 | Blasidar the sculptor | OSRS Transcript:Blasidar the sculptor | keldagrim/npcs/KeldagrimNpcs.kt |
| 5807 | Bozin | RS3 Transcript:Bozin | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5815 | Caldi | RS3 Transcript:Caldi | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 1840 | Dwarven Engineer | OSRS Transcript:Dwarven Engineer | keldagrim/npcs/KeldagrimNpcs.kt |
| 5817 | Elzik | RS3 Transcript:Elzik | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 2171 | Factory Manager | OSRS Transcript:Factory Manager | keldagrim/npcs/KeldagrimNpcs.kt |
| 2172 | Factory Worker | OSRS Transcript:Factory Worker | keldagrim/npcs/KeldagrimNpcs.kt |
| 2173 | Factory Worker | OSRS Transcript:Factory Worker | keldagrim/npcs/KeldagrimNpcs.kt |
| 2174 | Factory Worker | OSRS Transcript:Factory Worker | keldagrim/npcs/KeldagrimNpcs.kt |
| 2175 | Factory Worker | OSRS Transcript:Factory Worker | keldagrim/npcs/KeldagrimNpcs.kt |
| 5809 | Fandon | RS3 Transcript:Fandon | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5789 | Gourmet | OSRS Transcript:Gourmet | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5790 | Gourmet | OSRS Transcript:Gourmet | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5811 | Horgon | RS3 Transcript:Horgon | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5819 | Inglin | RS3 Transcript:Inglin | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 2177 | Inn Keeper | OSRS Transcript:Inn Keeper | keldagrim/npcs/KeldagrimNpcs.kt |
| 5821 | Kenti | RS3 Transcript:Kenti | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5813 | Lorzan | RS3 Transcript:Lorzan | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5805 | Nipper | OSRS Transcript:Nipper | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5806 | Nipper | OSRS Transcript:Nipper | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 4583 | Professor Manglethorp | OSRS Transcript:Professor Manglethorp | keldagrim/npcs/KeldagrimNpcs.kt |
| 2194 | Reinald | OSRS Transcript:Reinald | keldagrim/npcs/KeldagrimNpcs.kt |
| 2170 | Rind the gardener | OSRS Transcript:Rind the gardener | keldagrim/npcs/KeldagrimNpcs.kt |
| 2187 | Rowdy dwarf | OSRS Transcript:Rowdy dwarf | keldagrim/npcs/KeldagrimNpcs.kt |
| 2941 | The Beast | OSRS Transcript:The Beast | keldagrim/npcs/KeldagrimNpcs.kt |
| 2199 | Tombar | OSRS Transcript:Tombar | keldagrim/npcs/KeldagrimNpcs.kt |
| 5804 | Tyke | OSRS Transcript:Tyke | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 2193 | Ulifed | OSRS Transcript:Ulifed | keldagrim/npcs/KeldagrimNpcs.kt |
| 5771 | Ur-vass | OSRS Transcript:Ur-vass | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 2155 | Wemund | OSRS Transcript:Wemund | keldagrim/npcs/KeldagrimNpcs.kt |
| 4582 | Ambassador Ferrnook | OSRS Transcript:Ambassador Ferrnook | varrock/npcs/VarrockNpcs.kt |
| 2365 | Arvel | OSRS Transcript:Arvel | tirannwn/npcs/TirannwnNpcs.kt |
| 3115 | Blaec | OSRS Transcript:Blaec | zanaris/npcs/ZanarisNpcs.kt |
| 4601 | Burkor | OSRS Transcript:Burkor | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 3302 | Co-ordinator | OSRS Transcript:Co-ordinator | zanaris/npcs/ZanarisNpcs.kt |
| 4584 | Damwin | OSRS Transcript:Damwin | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 4591 | Eebel | OSRS Transcript:Eebel | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 1199 | Elf Tracker | OSRS Transcript:Elf Tracker | tirannwn/npcs/TirannwnNpcs.kt |
| 2368 | Eoin | OSRS Transcript:Eoin | tirannwn/npcs/TirannwnNpcs.kt |
| 4592 | Ermin | OSRS Transcript:Ermin | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 4455 | Fairy Fixit | OSRS Transcript:Fairy Fixit | zanaris/npcs/ZanarisNpcs.kt |
| 3322 | Fairy chef | OSRS Transcript:Fairy chef | zanaris/npcs/ZanarisNpcs.kt |
| 676 | Femi | OSRS Transcript:Femi | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 4602 | Froono | OSRS Transcript:Froono | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 479 | Gnome troop | OSRS Transcript:Gnome troop | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 480 | Gnome troop | OSRS Transcript:Gnome troop | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 2363 | Goreu | OSRS Transcript:Goreu | tirannwn/npcs/TirannwnNpcs.kt |
| 4600 | Guard Vemmeldo | OSRS Transcript:Guard Vemmeldo | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 2369 | Iona | OSRS Transcript:Iona | tirannwn/npcs/TirannwnNpcs.kt |
| 447 | Jail guard | OSRS Transcript:Jail guard | draynor/npcs/DraynorNpcs.kt |
| 448 | Jail guard | OSRS Transcript:Jail guard | draynor/npcs/DraynorNpcs.kt |
| 449 | Jail guard | OSRS Transcript:Jail guard | draynor/npcs/DraynorNpcs.kt |
| 2366 | Mawrth | OSRS Transcript:Mawrth | tirannwn/npcs/TirannwnNpcs.kt |
| 452 | Seth Groats | OSRS Transcript:Seth Groats | lumbridge/npcs/LumbridgeNpcs.kt |
| 4575 | Spang | OSRS Transcript:Spang | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 4574 | Tamble | OSRS Transcript:Tamble | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 968 | Afrah | OSRS Transcript:Afrah | al_kharid/npcs/AlKharidNpcs.kt |
| 4580 | Ambassador Gimblewap | OSRS Transcript:Ambassador Gimblewap | ardougne/npcs/ArdougneNpcs.kt |
| 1239 | Bedabin Nomad Fighter | OSRS Transcript:Bedabin Nomad Fighter | desert/npcs/DesertNpcs.kt |
| 967 | Dalal | OSRS Transcript:Dalal | al_kharid/npcs/AlKharidNpcs.kt |
| 1461 | Elder Guard | OSRS Transcript:Elder Guard | ape_atoll/npcs/ApeAtollNpcs.kt |
| 1462 | Elder Guard | OSRS Transcript:Elder Guard | ape_atoll/npcs/ApeAtollNpcs.kt |
| 870 | Enclave guard | OSRS Transcript:Enclave guard | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 3029 | Ghaslor the Elder | OSRS Transcript:Ghaslor the Elder | desert/npcs/DesertNpcs.kt |
| 2041 | Grug | OSRS Transcript:Grug | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 2065 | Gruh | OSRS Transcript:Gruh | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 1438 | Hafuba | OSRS Transcript:Hafuba | ape_atoll/npcs/ApeAtollNpcs.kt |
| 964 | Ima | OSRS Transcript:Ima | al_kharid/npcs/AlKharidNpcs.kt |
| 966 | Jadid | OSRS Transcript:Jadid | al_kharid/npcs/AlKharidNpcs.kt |
| 1413 | Lumo | OSRS Transcript:Lumo | ape_atoll/npcs/ApeAtollNpcs.kt |
| 3035 | Meskhenet | OSRS Transcript:Meskhenet | desert/npcs/DesertNpcs.kt |
| 1450 | Muruwoi | OSRS Transcript:Muruwoi | ape_atoll/npcs/ApeAtollNpcs.kt |
| 1447 | Padulah | OSRS Transcript:Padulah | ape_atoll/npcs/ApeAtollNpcs.kt |
| 2040 | Pilg | OSRS Transcript:Pilg | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 965 | Sabeil | OSRS Transcript:Sabeil | al_kharid/npcs/AlKharidNpcs.kt |
| 877 | Tower guard | OSRS Transcript:Tower guard | yanille/npcs/YanilleNpcs.kt |
| 1431 | Trefaji | OSRS Transcript:Trefaji | ape_atoll/npcs/ApeAtollNpcs.kt |
| 3031 | Usi | OSRS Transcript:Usi | desert/npcs/DesertNpcs.kt |
| 1449 | Uwogo | OSRS Transcript:Uwogo | ape_atoll/npcs/ApeAtollNpcs.kt |
| 1152 | Weird Old Man | OSRS Transcript:Weird Old Man | desert/npcs/DesertNpcs.kt |
| 3036 | Zahra | OSRS Transcript:Zahra | desert/npcs/DesertNpcs.kt |
| 963 | Zahwa | OSRS Transcript:Zahwa | al_kharid/npcs/AlKharidNpcs.kt |
| 5448 | Army Commander | OSRS Transcript:Army Commander | global/npcs/GlobalNpcs.kt |
| 695 | Bailey | OSRS Transcript:Bailey | global/npcs/GlobalNpcs.kt |
| 3931 | Beigarth | OSRS Transcript:Beigarth | global/npcs/GlobalNpcs.kt |
| 5580 | Bonafido | OSRS Transcript:Bonafido | global/npcs/GlobalNpcs.kt |
| 2588 | Brother Althric | OSRS Transcript:Brother Althric | global/npcs/GlobalNpcs.kt |
| 2827 | Captain Braindeath | OSRS Transcript:Captain Braindeath | global/npcs/GlobalNpcs.kt |
| 2830 | Captain Donnie | OSRS Transcript:Captain Donnie | global/npcs/GlobalNpcs.kt |
| 7051 | Chief Tess | OSRS Transcript:Chief Tess | global/npcs/GlobalNpcs.kt |
| 6129 | Creakyknees | OSRS Transcript:Creakyknees | global/npcs/GlobalNpcs.kt |
| 3237 | Cuffs | OSRS Transcript:Cuffs | global/npcs/GlobalNpcs.kt |
| 3825 | Devin Mendelberg | OSRS Transcript:Devin Mendelberg | piscatoris/npcs/PiscatorisNpcs.kt |
| 806 | Donovan the Family Handyman | OSRS Transcript:Donovan the Family Handyman | global/npcs/GlobalNpcs.kt |
| 2939 | Dron | OSRS Transcript:Dron | rellekka/npcs/RellekkaNpcs.kt |
| 3823 | Franklin Caranos | OSRS Transcript:Franklin Caranos | piscatoris/npcs/PiscatorisNpcs.kt |
| 1277 | Fridgeir | OSRS Transcript:Fridgeir | rellekka/npcs/RellekkaNpcs.kt |
| 3826 | George Laxmeister | OSRS Transcript:George Laxmeister | piscatoris/npcs/PiscatorisNpcs.kt |
| 6127 | Greasycheeks | OSRS Transcript:Greasycheeks | global/npcs/GlobalNpcs.kt |
| 5511 | Gunnar Holdstrom | OSRS Transcript:Gunnar Holdstrom | fremennik_isles/npcs/FremennikIslesNpcs.kt |
| 808 | Hobbes | OSRS Transcript:Hobbes | global/npcs/GlobalNpcs.kt |
| 3240 | Jeff | OSRS Transcript:Jeff | global/npcs/GlobalNpcs.kt |
| 477 | Khazard warlord | OSRS Transcript:Khazard warlord | global/npcs/GlobalNpcs.kt |
| 809 | Louisa | OSRS Transcript:Louisa | global/npcs/GlobalNpcs.kt |
| 3114 | Mazion | OSRS Transcript:Mazion | global/npcs/GlobalNpcs.kt |
| 4597 | Meegle | OSRS Transcript:Meegle | global/npcs/GlobalNpcs.kt |
| 2322 | Metarialus | OSRS Transcript:Metarialus | global/npcs/GlobalNpcs.kt |
| 3238 | Narf | OSRS Transcript:Narf | global/npcs/GlobalNpcs.kt |
| 852 | Ogre chieftain | OSRS Transcript:Ogre chieftain | global/npcs/GlobalNpcs.kt |
| 1274 | Ospak | OSRS Transcript:Ospak | rellekka/npcs/RellekkaNpcs.kt |
| 807 | Pierre | OSRS Transcript:Pierre | global/npcs/GlobalNpcs.kt |
| 5034 | Private Paldon | OSRS Transcript:Private Paldon | global/npcs/GlobalNpcs.kt |
| 5032 | Private Pendron | OSRS Transcript:Private Pendron | global/npcs/GlobalNpcs.kt |
| 5033 | Private Pierreb | OSRS Transcript:Private Pierreb | global/npcs/GlobalNpcs.kt |
| 4585 | Professor Onglewip | OSRS Transcript:Professor Onglewip | global/npcs/GlobalNpcs.kt |
| 3827 | Ramara du Croissant | OSRS Transcript:Ramara du Croissant | piscatoris/npcs/PiscatorisNpcs.kt |
| 5945 | Schoolboy | OSRS Transcript:Schoolboy | global/npcs/GlobalNpcs.kt |
| 5946 | Schoolboy | OSRS Transcript:Schoolboy | global/npcs/GlobalNpcs.kt |
| 10 | Schoolgirl | OSRS Transcript:Schoolgirl | global/npcs/GlobalNpcs.kt |
| 5984 | Schoolgirl | OSRS Transcript:Schoolgirl | global/npcs/GlobalNpcs.kt |
| 6168 | Sir Kay | OSRS Transcript:Sir Kay | global/npcs/GlobalNpcs.kt |
| 6166 | Sir Pelleas | OSRS Transcript:Sir Pelleas | global/npcs/GlobalNpcs.kt |
| 6128 | Smellytoes | OSRS Transcript:Smellytoes | global/npcs/GlobalNpcs.kt |
| 811 | Stanford | OSRS Transcript:Stanford | global/npcs/GlobalNpcs.kt |
| 1275 | Styrmir | OSRS Transcript:Styrmir | rellekka/npcs/RellekkaNpcs.kt |
| 1054 | Ulizius | OSRS Transcript:Ulizius | morytania/npcs/MorytaniaNpcs.kt |
| 9716 | Wiglaf | RS3 Transcript:Wiglaf | global/npcs/GlobalNpcs.kt |
| 5027 | Wizard Shug | RS3 Transcript:Wizard Shug | global/npcs/GlobalNpcs.kt |
| 3308 | Zandar Horfyre | OSRS Transcript:Zandar Horfyre | global/npcs/GlobalNpcs.kt |
| 1871 | Ali the Hag | OSRS Transcript:Ali the Hag | desert/npcs/DesertNpcs.kt |
| 3040 | Awusah the Mayor | OSRS Transcript:Awusah the Mayor | desert/npcs/DesertNpcs.kt |
| 834 | Bedabin Nomad Guard | OSRS Transcript:Bedabin Nomad Guard | desert/npcs/DesertNpcs.kt |
| 1766 | Female slave | OSRS Transcript:Female slave | desert/npcs/DesertNpcs.kt |
| 1791 | Female slave | OSRS Transcript:Female slave | desert/npcs/DesertNpcs.kt |
| 4977 | Female slave | OSRS Transcript:Female slave | desert/npcs/DesertNpcs.kt |
| 4978 | Female slave | OSRS Transcript:Female slave | desert/npcs/DesertNpcs.kt |
| 3034 | Habibah | OSRS Transcript:Habibah | desert/npcs/DesertNpcs.kt |
| 1008 | Hamid | OSRS Transcript:Hamid | al_kharid/npcs/AlKharidNpcs.kt |
| 1420 | Karam | OSRS Transcript:Karam | ape_atoll/npcs/ApeAtollNpcs.kt |
| 1422 | Karam | OSRS Transcript:Karam | ape_atoll/npcs/ApeAtollNpcs.kt |
| 6318 | Longramble | OSRS Transcript:Longramble | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 1753 | Male slave | OSRS Transcript:Male slave | desert/npcs/DesertNpcs.kt |
| 1768 | Male slave | OSRS Transcript:Male slave | desert/npcs/DesertNpcs.kt |
| 4975 | Male slave | OSRS Transcript:Male slave | desert/npcs/DesertNpcs.kt |
| 4976 | Male slave | OSRS Transcript:Male slave | desert/npcs/DesertNpcs.kt |
| 3032 | Nkuku | OSRS Transcript:Nkuku | desert/npcs/DesertNpcs.kt |
| 1451 | Sleeping Monkey | OSRS Transcript:Sleeping Monkey | ape_atoll/npcs/ApeAtollNpcs.kt |
| 1453 | The Monkey's Uncle | OSRS Transcript:The Monkey's Uncle | ape_atoll/npcs/ApeAtollNpcs.kt |
| 5590 | 'No fingers' | OSRS Transcript:'No fingers' | global/npcs/GlobalNpcs.kt |
| 3930 | Armod | OSRS Transcript:Armod | global/npcs/GlobalNpcs.kt |
| 1423 | Bunkwicket | OSRS Transcript:Bunkwicket | global/npcs/GlobalNpcs.kt |
| 1910 | Clay golem | OSRS Transcript:Clay golem | global/npcs/GlobalNpcs.kt |
| 6130 | Clothears | OSRS Transcript:Clothears | global/npcs/GlobalNpcs.kt |
| 1810 | Jokul | OSRS Transcript:Jokul | global/npcs/GlobalNpcs.kt |
| 784 | Kanel | OSRS Transcript:Kanel | global/npcs/GlobalNpcs.kt |
| 701 | Kent | OSRS Transcript:Kent | global/npcs/GlobalNpcs.kt |
| 782 | Philop | OSRS Transcript:Philop | global/npcs/GlobalNpcs.kt |
| 679 | Ranging Guild Doorman | OSRS Transcript:Ranging Guild Doorman | global/npcs/GlobalNpcs.kt |
| 3932 | Reinn | OSRS Transcript:Reinn | global/npcs/GlobalNpcs.kt |
| 3928 | Signy | OSRS Transcript:Signy | global/npcs/GlobalNpcs.kt |
| 6167 | Sir Gawain | OSRS Transcript:Sir Gawain | global/npcs/GlobalNpcs.kt |
| 1424 | Waymottin | OSRS Transcript:Waymottin | global/npcs/GlobalNpcs.kt |
| 4541 | 'Beefy' Burns | OSRS Transcript:'Beefy' Burns | lunar_isle/npcs/LunarIsleNpcs.kt |
| 4542 | 'Eagle-eye' Shultz | OSRS Transcript:'Eagle-eye' Shultz | lunar_isle/npcs/LunarIsleNpcs.kt |
| 672 | Anita | OSRS Transcript:Anita | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 2134 | Black Guard Berserker | OSRS Transcript:Black Guard Berserker | keldagrim/npcs/KeldagrimNpcs.kt |
| 2135 | Black Guard Berserker | OSRS Transcript:Black Guard Berserker | keldagrim/npcs/KeldagrimNpcs.kt |
| 2136 | Black Guard Berserker | OSRS Transcript:Black Guard Berserker | keldagrim/npcs/KeldagrimNpcs.kt |
| 4358 | Cavey Davey | OSRS Transcript:Cavey Davey | mos_le_harmless/npcs/MosLeHarmlessNpcs.kt |
| 3917 | Farmer Fromund | OSRS Transcript:Farmer Fromund | miscellania/npcs/MiscellaniaNpcs.kt |
| 4543 | First mate 'Davey-boy' | OSRS Transcript:First mate 'Davey-boy' | lunar_isle/npcs/LunarIsleNpcs.kt |
| 1427 | G.L.O. Caranock | OSRS Transcript:G.L.O. Caranock | karamja/npcs/KaramjaNpcs.kt |
| 1703 | Ghost sailor | OSRS Transcript:Ghost sailor | port_phasmatys/npcs/PortPhasmatysNpcs.kt |
| 5478 | King Gjuki Sorvott IV | OSRS Transcript:King Gjuki Sorvott IV | fremennik_isles/npcs/FremennikIslesNpcs.kt |
| 1920 | Malak | OSRS Transcript:Malak | canifis/npcs/CanifisNpcs.kt |
| 2621 | Olaf Hradson | OSRS Transcript:Olaf Hradson | rellekka/npcs/RellekkaNpcs.kt |
| 4599 | Sarble | OSRS Transcript:Sarble | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 4598 | Wurbel | OSRS Transcript:Wurbel | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 5803 | Young 'un | OSRS Transcript:Young 'un | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 2364 | Ysgawyn | OSRS Transcript:Ysgawyn | tirannwn/npcs/TirannwnNpcs.kt |
| 3933 | Alviss | OSRS Transcript:Alviss | miscellania/npcs/MiscellaniaNpcs.kt |
| 1361 | Arnor | OSRS Transcript:Arnor | miscellania/npcs/MiscellaniaNpcs.kt |
| 1366 | Ashild | OSRS Transcript:Ashild | miscellania/npcs/MiscellaniaNpcs.kt |
| 8204 | Babe | RS3 Transcript:Babe | global/npcs/GlobalNpcs.kt |
| 4588 | Dalila | OSRS Transcript:Dalila | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 3934 | Fullangr | OSRS Transcript:Fullangr | miscellania/npcs/MiscellaniaNpcs.kt |
| 2063 | Gargh | OSRS Transcript:Gargh | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 2189 | Haera | OSRS Transcript:Haera | keldagrim/npcs/KeldagrimNpcs.kt |
| 2188 | Hegir | OSRS Transcript:Hegir | keldagrim/npcs/KeldagrimNpcs.kt |
| 1364 | Helga | OSRS Transcript:Helga | miscellania/npcs/MiscellaniaNpcs.kt |
| 3935 | Jari | OSRS Transcript:Jari | miscellania/npcs/MiscellaniaNpcs.kt |
| 1365 | Matilda | OSRS Transcript:Matilda | miscellania/npcs/MiscellaniaNpcs.kt |
| 2200 | Odmar | OSRS Transcript:Odmar | keldagrim/npcs/KeldagrimNpcs.kt |
| 4587 | Perrdur | OSRS Transcript:Perrdur | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 2190 | Runvastr | OSRS Transcript:Runvastr | keldagrim/npcs/KeldagrimNpcs.kt |
| 2064 | Scarg | OSRS Transcript:Scarg | feldip_hills/npcs/FeldipHillsNpcs.kt |
| 8786 | Thak | RS3 Transcript:Thak | keldagrim/npcs/KeldagrimNpcs.kt |
| 4573 | Timble | OSRS Transcript:Timble | tree_gnome_stronghold/npcs/TreeGnomeStrongholdNpcs.kt |
| 5772 | Ur-taal | OSRS Transcript:Ur-taal | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 5770 | Ur-zek | OSRS Transcript:Ur-zek | dorgeshuun/npcs/DorgeshuunNpcs.kt |
| 460 | Wizard Frumscone | OSRS Transcript:Wizard Frumscone | global/npcs/GlobalNpcs.kt |
| 202 | Black Heather | RS3 Transcript:Black Heather | wilderness/npcs/WildernessNpcs.kt |
| 203 | Donny the Lad | RS3 Transcript:Donny the Lad | wilderness/npcs/WildernessNpcs.kt |
| 204 | Speedy Keith | RS3 Transcript:Speedy Keith | wilderness/npcs/WildernessNpcs.kt |
| 820 | Poison Salesman | OSRS Transcript:Poison Salesman | seers_village/npcs/SeersVillageNpcs.kt |
| 14621 | Strykewyrm hunter | RS3 Transcript:Strykewyrm hunter | global/npcs/GlobalNpcs.kt |
| 3806 | Millie Miller | OSRS Transcript:Millie Miller | global/npcs/GlobalNpcs.kt |
| 485 | Local Gnome | OSRS Transcript:Local Gnome | global/npcs/GlobalNpcs.kt |
| 5794 | Durgok | OSRS Transcript:Durgok (sells frogburgers) | global/npcs/FoodAndWaterSellers.kt |
| 5796 | Gundik | OSRS Transcript:Gundik (sells bat shish kebabs) | global/npcs/FoodAndWaterSellers.kt |
| 1378 | Flower Girl | OSRS Transcript:Flower Girl (sells flowers; before/after Throne of Miscellania) | global/npcs/FoodAndWaterSellers.kt |
| 3030 | Ali the Carter | OSRS Transcript:Ali the Carter (sells waterskins; before/after Spirits of the Elid) | global/npcs/FoodAndWaterSellers.kt |

## Skipped (excluded systems)

NPCs whose dialogue belongs to a minigame or other system outside this work.
Quest-dependent NPCs are layered instead (see the design doc).

| Id | Name | Reason |
|---|---|---|
| 2520 | Gabooty | Dialogue is built around the Tai Bwo Wannai favour and trading-stick system |
| 12195 | Captain Ethar | Dialogue belongs to the Conquest minigame |
| 4362 | Honest Jimmy | Dialogue belongs to the Trouble Brewing minigame |
| 11226 | Smuggler | Dialogue belongs to Dungeoneering |

## Needs manual review

NPCs with no usable dialogue on the OSRS or RS3 wiki. They are left
unchanged.

| Id | Name | Location (x,y,plane) | Wiki pages checked |
|---|---|---|---|
| 246 | Beefy Bill | 3180,3320,0 | RS3 Transcript:Beefy Bill (no OSRS page). Dialogue offers his item-banking service, which this game does not implement |
| 6892 | Pet shop owner | 2576,3078,0 | RS3 Transcript:Pet shop owner (Yanille) (no OSRS page). Main option sells puppies through the Pick a Puppy interface, which this game does not implement |
| 3166 | Mike | 3695,2978,0 | OSRS Transcript:Mike. Dialogue opens Dodgy Mike's Second Hand Clothing, which has no shop data in this game |
| 2623 | TzHaar-Hur-Roh | 4655,5172,0 | RS3 Transcript:TzHaar-Hur-Roh only (no OSRS page). Its dialogue honours players as TokHaar after the Fight Kiln, which needs a caste check |
| 5111 | Leon | 2567,3085,0 | OSRS Transcript:Leon. His own crossbow shop and bolt-making service are not implemented; Trade opens Aleck's Hunter Emporium |
| 14862 | Alfred Stonemason | 2894,3453,0 | RS3 Transcript:Alfred Stonemason only covers the later house redecoration service |
| 14868 | Jacquelyn Manslaughter | 2909,3423,0 | No transcript on either wiki |
| 14620 | Merchant | 4623,5453,3 | RS3 Transcript:Merchant (Polypore Dungeon). Long dialogue with spore and flake services and a costume sale that are not implemented |
| 2357 | Gethin | 2335,3158,1 | OSRS Transcript:Gethin. Dialogue opens a shop that has no data in this game |
| 7601 | Reggie | 1697,5605,0 | RS3 Transcript:Reggie. Dialogue opens his Fist of Guthix shop, which has no data in this game |
| 875 | Ogre trader | 2513,3034,0 | OSRS Transcript:Ogre trader. Lines depend on whether he runs a food or empty stall, which the data does not show |
| 876 | Ogre trader | 2525,3043,0 | OSRS Transcript:Ogre trader. Lines depend on whether he runs a food or empty stall, which the data does not show |

## Backlog: single NPCs with short transcripts

Transcripts exist but need hand work (services, travel, item checks, disguises
or mid-quest stages). Listed so the next pass starts here.

| Ids | Name | Transcript | What it needs |
|---|---|---|---|
| 5591 | 'Gummy' | Transcript:'Gummy' | Tower of Life variants |
| 959 | A'abla | Transcript:A'abla | action: A'abla heals you for 21 Hitpoints. |
| 1257, 1258, 1261, 1262 | Afflicted | Transcript:Afflicted | action: The Afflicted says one random phrase as described below. |
| 1902 | Ali the Operator | Transcript:Ali the Operator | action: above |
| 6787 | Assistant archaeologist Kerner | Transcript:Assistant archaeologist Kerner | unparsed: ''(continues with [[Transcript:Lead archaeologist Abigail/Lead archaeo |
| 3155 | Bill Teach | Transcript:Bill Teach | action: Continues in [[Transcript:Cabin Fever]] |
| 2094 | Blue Opal Secretary | Transcript:Blue Opal Secretary | action: The player is offered a task; see [[Transcript:The Giant Dwa |
| 2098 | Brown Engine Secretary | Transcript:Brown Engine Secretary | action: The player is offered a task; see [[Transcript:The Giant Dwa |
| 6522 | Brugsen Bursen | Transcript:Brugsen Bursen | action: (Brugsen's price checker interface opens.) |
| 407 | Captain Bentley | Transcript:Captain Bentley | Travel between Pirates' Cove and Lunar Isle |
| 831 | Captain Siad | Transcript:Captain Siad | conditional option: If the player has completed Pandemonium |
| 2073, 2074 | Cave goblin guard | Transcript:Cave goblin guard | The Lost Tribe stages and city gate |
| 3104, 3105, 3106, 3107 | Charmed Warrior | Transcript:Charmed Warrior | Variant depends on the warrior's colour and shield |
| 1439 | Denadu | Transcript:Denadu | Depends on monkeyspeak or a greegree disguise |
| 6769 | Doorman | Transcript:Doorman | Gated on Icthlarin's Little Helper |
| 2169 | Dromund | Transcript:Dromund | Forgettable Tale stages |
| 2140 | Dromund's cat | Transcript:Dromund's cat | Forgettable Tale stages |
| 1429 | Dugopul | Transcript:Dugopul | unparsed: (guards appear and try to apprehend the player) |
| 8329, 8330 | Elite Black Knight | Transcript:Elite Black Knight | no dialogue parsed |
| 958 | Fadli | Transcript:Fadli | action: previous2 |
| 6523 | Farid Morrisane (ores) | Transcript:Farid Morrisane (ores) | unparsed: '''Farid Morrisane (ores):{{anchor/new-trader}}''' Hmmm, a new trader. |
| 231 | Forester | Transcript:Forester | template: {{RSFont/He doesn't seem interested in talking to you.}} |
| 9709 | Fremennik warrior | Transcript:Fremennik warrior | action: above |
| 2196 | Gauss | Transcript:Gauss | action: An animation plays when the player and Gauss clink glasses t |
| 1702 | Ghost banker | Transcript:Ghost banker | action: (Collection Box interface opens.) |
| 66, 67, 68 | Gnome | Transcript:Gnome | unparsed: The gnome is too busy to talk. |
| 168, 169 | Gnome woman | Transcript:Gnome woman | template: {{tbox/pic=King worm detail.png/The gnome gives you a worm}} |
| 2095 | Green Gemstone Secretary | Transcript:Green Gemstone Secretary | action: The player is offered a task; see [[Transcript:The Giant Dwa |
| 792 | Grip | Transcript:Grip | action: above |
| 902 | Gundai | Transcript:Gundai | opens shop but NPC has no shop data |
| 1383 | Halla | Transcript:Halla | Duplicate of the Miscellania dungeon Halla |
| 263 | Hengrad | Transcript:Hengrad | Depends on Khazard armour disguise |
| 698, 700 | Holgart | Transcript:Holgart | Mid-quest Sea Slug and Slug Menace states |
| 962 | Jaraah | Transcript:Jaraah | action: Jaraah heals you for 21 Hitpoints. |
| 2195 | Karl | Transcript:Karl | template: {{tcond/During The Giant Dwarf:}} |
| 260 | Kelvin | Transcript:Kelvin | Depends on Khazard armour disguise |
| 2198 | Kjut | Transcript:Kjut | action: receives=kebab |
| 1440 | Lofu | Transcript:Lofu | Depends on monkeyspeak or a greegree disguise |
| 4537 | Lokar Searunner | Transcript:Lokar Searunner | Fremennik Trials travel dialogue |
| 1278 | Longhall Bouncer | Transcript:Longhall Bouncer | Fremennik Trials stage dialogue |
| 1171 | Lubufu | Transcript:Lubufu | Tai Bwo Wannai first-meeting state |
| 830 | Mercenary Captain | Transcript:Mercenary Captain | The Tourist Trap stages |
| 5782 | Mernik | Transcript:Mernik | conditional option: After Another Slice of H.A.M. |
| 5988 | Miazrqa | Transcript:Miazrqa | Grim Tales stages |
| 1452 | Monkey Child | Transcript:Monkey Child | Monkey Madness talisman exchange |
| 2197 | Myndill | Transcript:Myndill | template: {{Tcond/If the player is partway through The Giant Dwarf:}} |
| 15085 | Nails Newton | Transcript:Nails Newton | action: see/Let Them Eat Pie#Hired to steal |
| 3046 | Nardah Banker | Transcript:Nardah Banker | action: Bank interface opens. |
| 2943 | Pox | Transcript:Pox | Needs a catspeak amulet check |
| 1982 | Raetul | Transcript:Raetul | template: {{tact/opens=Raetul and Co's Cloth Store}}<!-- This name opened, witho |
| 6526 | Relobo Blinyo (logs) | Transcript:Relobo Blinyo (logs) | action: Grand Exchange: Logs opens |
| 3103 | Rewards Guardian | Transcript:Rewards Guardian | placeholder/template in line: You have [number] catalytic energy and [number] elemental energy. You can use th |
| 960 | Sabreen | Transcript:Sabreen | action: Sabreen heals you for 21 Hitpoints. |
| 514 | Seravel | Transcript:Seravel | template: {{tcond/If the player has at least 25gp:}} |
| 1983 | Siamun | Transcript:Siamun | no dialogue parsed |
| 2097 | Silver Cog Secretary | Transcript:Silver Cog Secretary | action: The player is offered a task; see [[Transcript:The Giant Dwa |
| 4519 | Sirsal Banker | Transcript:Sirsal Banker | action: (Collect interface opens.) |
| 262 | Slave fighter | Transcript:Slave fighter | Fight Arena stages |
| 5531 | Sorceress | Transcript:Sorceress | action: The player is teleported outside the Sorceress's house |
| 5987 | Sylas | Transcript:Sylas | template: {{tcond/If the player doesn't have the dwarven helmet in their invento |
| 5944, 5947 | Teacher and pupil | Transcript:Teacher and pupil | other speaker: Pupil |
| 1454 | The Monkey's Aunt | Transcript:The Monkey's Aunt | unparsed: (monkey guards appear and attempt to capture the player) |
| 1276 | Torbrund | Transcript:Torbrund | Fremennik Trials stage dialogue |
| 684, 685, 686, 687 | Tower Advisor | Transcript:Tower Advisor | template: {{tcond/If the player's Ranged level is 50 or lower:}} |
| 2127 | Trade Referee | Transcript:Trade Referee | other speaker: Octagon Referee |
| 7767, 7768 | TzHaar-Hur | Transcript:TzHaar-Hur | no dialogue parsed |
| 7753 | TzHaar-Mej | Transcript:TzHaar-Mej | no dialogue parsed |
| 2096 | White Chisel Secretary | Transcript:White Chisel Secretary | action: The player is offered a task; see [[Transcript:The Giant Dwa |
| 2093 | Yellow Fortune Secretary | Transcript:Yellow Fortune Secretary | action: The player is offered a task; see [[Transcript:The Giant Dwa |
| 3037 | Zahur | Transcript:Zahur | template: {{tcond/First time dialogue:}} |

## Open: shop and exchange NPCs

All shop and exchange NPCs from the baseline are fixed, skipped or awaiting
manual review.

| Id | Name | Location (x,y,plane) | Working options |
|---|---|---|---|
