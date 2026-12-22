# Missing NPC dialogue (issue #6) — design

## Intent

Talking to many NPCs prints `Nothing interesting happens.<id>` instead of a
conversation. Richard, the Wilderness team cape seller north of Edgeville, is
the reported case: his **Trade** option opens his shop, but **Talk-to** has no
handler. The goal is to add these missing conversations the way the game
already stores dialogue, so they read as if they had always been there. Full
coverage of every line is not required; each fixed NPC should feel complete in
the role it plays in this game.

## Current state

- Dialogue lives in code. Each NPC that talks has a click registration
  (`onNpcClick(<ids>, options = arrayOf("Talk-to"))`) and a conversation
  written with the `startConversation {}` DSL (about 330 Kotlin files) or a
  legacy Java `Conversation` subclass (about 295 files). There is no dialogue
  data file.
- Shops are data. `data/items/shops/*.json` lists stock and `npcIds`;
  `ShopsHandler` registers a global **Trade**/**Shop** handler that opens the
  shop for those NPCs. Nothing registers **Talk-to** for them.
- An unhandled click falls through to `NPCHandler.handleOption1`, which prints
  the error message.
- An audit that boots the world and replays `NPCClickEvent.getMethod()` over
  every spawned NPC found **1,204** NPC ids with an unhandled Talk-to (786
  names). **122** of them are shop or exchange NPCs whose other options work,
  including all ten Wilderness cape sellers (ids 1778–1787).

## Goals

- Every NPC fixed under this work answers **Talk-to** with its own authentic
  conversation, written in the project's standard Kotlin dialogue style.
- Shopkeepers' conversations lead to their shop the way the original game
  does (for example "Do you want to trade?" opens the shop).
- The audit can be re-run to show the remaining count going down.

## Non-goals

- Covering every NPC in the audit, or every branch of an NPC's dialogue.
- Minigame, achievement-diary, holiday-event, treasure-trail or other
  branches that depend on systems unrelated to the NPC's everyday role, and
  quest branches for quests that are not implemented (see Layered
  quest-dependent dialogue).
- Changing shop stock, prices or the existing **Trade** behaviour.
- Converting existing Java dialogue to Kotlin.

## Anti-goals

- No generic or invented fallback dialogue ("Can I help you?" injected for
  every shop NPC, a catch-all neutral line, or a data-driven dialogue player).
  That would be a workaround layered over the game rather than the game's own
  content.
- No runtime dependency on the wiki. The game stays fully offline.
- No dialogue that mentions content absent from this 2012-era game (for
  example OSRS-only areas, items or updates).

## Approaches considered

1. **Hand-written Kotlin per NPC (chosen).** Each NPC gets a dialogue function
   in the existing style, registered with `onNpcClick`. Matches how every
   current NPC works and how the original content is stored. Costs one file
   per NPC or NPC group.
2. **Data file plus a generic dialogue player.** One JSON file of transcripts
   played by a single loader. Scales well but introduces a second, non-native
   way of storing dialogue. Rejected as a workaround.
3. **Script that generates Kotlin from transcripts.** Saves typing but still
   commits machine-shaped code; transcripts need judgement (expressions,
   trimming, era fixes) anyway. Rejected in favour of writing each by hand,
   using the wiki as the reference.

## Design

### Source of dialogue

1. **OSRS wiki first** (`oldschool.runescape.wiki`, `Transcript:<NPC>` page,
   or the NPC page's dialogue section).
2. **RS3 wiki as fallback** (`runescape.wiki`) when the NPC did not exist in
   OSRS. Prefer the oldest revision of the text that matches the 2012 game
   when the current text references later updates.
3. If neither wiki has usable dialogue for the NPC's role, the NPC is left
   unchanged and listed under **Needs manual review** in the coverage
   checklist (see Tracking). Nothing is invented.

Wiki text is reproduced verbatim, including spelling and punctuation, except
where it must be trimmed to the NPC's role or adjusted to remove references
to content not in this game.

### What to keep from a transcript

- Greeting, the main option menu, and the branches about the NPC's job, shop,
  location or background.
- Options that open the shop call `ShopsHandler.openShop(player, "<key>")`
  with the NPC's existing shop key from `data/items/shops`.
- Drop branches that need minigame state, diaries, items or systems not tied
  to the NPC's role. If an option exists only for such a branch, omit the
  option.
- Do not skip an NPC because some of its dialogue is quest-related. Ship its
  generic options now and layer the quest-dependent parts (see below).

### Layered quest-dependent dialogue

- Generic greetings and role options ship unconditionally.
- A quest-specific option or branch is written only when its quest is
  implemented (`Quest.X.isImplemented()`), and is gated on the player's
  progress (`isQuestComplete`, `questManager.getStage`). Branches for quests
  that are not implemented are left out, not stubbed.
- When the greeting or role dialogue depends on whether a quest is complete
  (for example the Rellekka traders before and after The Fremennik Trials),
  choose the variant with `isQuestComplete`, as the rest of the game does. For
  a quest that is not implemented, it returns true once the player meets the
  quest's requirements or has cheat-completed it with `::admincommands`, which
  is how the game already unlocks content behind missing quests.
- Mid-quest branches (talking to the NPC during a quest step) are written only
  for implemented quests.
- Each NPC's Talk-to is registered in exactly one place, its dialogue file.
  Quest work later adds its branch to that dialogue (or exposes a function the
  dialogue calls) instead of registering a second Talk-to handler, which would
  log a duplicate or shadow the first.
- Omitted branches are recorded in the NPC's file comment and the coverage
  checklist with the transcript section that holds them, so they can be filled
  in when the quest is implemented.
- Register by the same key type (id or name) as any existing handler for that
  NPC's other options: an id-keyed handler hides name-keyed ones.
- Where a transcript has several variants for the same role (for example a
  random greeting), keep them when they are simple to reproduce.

### Code style

Follow `darkan-world-server/CLAUDE.md` for new Kotlin:

- One file per NPC, or per group of NPCs that share one transcript (for
  example the ten Wilderness cape sellers, the Keldagrim stall keepers if
  they share text), placed in
  `src/main/java/com/rs/game/content/world/areas/<area>/npcs/`.
- Conversations are `Player` extension functions
  (`fun Player.richardCapeSellerDialogue(npc: NPC)`), not classes with an
  `init` block.
- One `@ServerStartupEvent fun map<Name>()` per file registers **Talk-to** by
  NPC id (ids, not names, because names such as "Richard" and "Shopkeeper"
  are shared by unrelated NPCs).
- Do not register **Trade**; the existing `ShopsHandler` handler keeps doing
  it.
- `HeadE` expressions are chosen to fit the tone of each line, since the wiki
  does not record them.

### Order of work

Work proceeds in batches, each a focused commit:

1. Wilderness team cape sellers (William, Ian, Larry, Darren, Edward, Richard,
   Neil, Edmond, Simon, Sam).
2. Major city shops: Varrock (Horvik, Lowe, general store shopkeeper and
   assistant), Falador (Sir Vyvin, Party Pete, Garden supplier), Port Sarim,
   Draynor, Lumbridge, Al Kharid, Ardougne, Yanille, Seers' Village and
   Catherby shops on the list.
3. Regional shop groups: Keldagrim, Rellekka, Etceteria/Miscellania,
   Waterbirth, Shilo/Ape Atoll, Port Phasmatys, TzHaar, Burthorpe, Pest
   Control, Prifddinas/Tirannwn, Meiyerditch, ogre traders and the rest of the
   122 shop and exchange NPCs.
4. Non-shop NPCs from the audit whose role is clear and whose transcript is
   simple, in order of how often players meet them (towns before remote
   areas).

### Verification

- Keep the audit harness (`NpcDialogueAudit.java`) in the Windows lab beside
  the other startup checks and record the baseline (1,204 Talk-to rows, 122
  shop NPCs). Re-run it after each batch; fixed NPCs must disappear and no new
  rows may appear.
- Build with `Run-Fork.ps1 -SmokeTest -Rebuild`; startup must not log
  duplicate NPCClick handler errors.
- Spot-check each batch in game: Talk-to plays the conversation, the trade
  option inside it opens the right shop, and right-click **Trade** still works.

### Tracking and release notes

- Keep a checklist in `docs/npc-dialogue-coverage.md`: fixed NPCs, NPCs
  skipped because their dialogue depends on excluded systems, and a **Needs
  manual review** section for NPCs with no usable wiki dialogue (id, name,
  location, wiki pages checked).
- Add a player-facing entry to `docs/releases/unreleased.md` per batch,
  tagged `#6`.
- The pull request to `main` that completes the shop batches includes
  `Closes #6`. Non-shop NPCs may continue under a follow-up issue.

## Left to the builder

- Exact file grouping within an area and function names.
- Choice of `HeadE` expressions.
- Judgement on trimming a branch, provided the reason fits the rules above and
  is noted in the coverage checklist when an NPC is skipped or only partly
  covered.
