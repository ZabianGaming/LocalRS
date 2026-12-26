# Missing NPC Dialogue Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Give NPCs whose **Talk-to** currently prints `Nothing interesting happens.<id>` their authentic wiki dialogue, written in the game's standard Kotlin dialogue style.

**Architecture:** One Kotlin file per NPC (or per group sharing a transcript) in `world/areas/<area>/npcs/`, holding a `Player` extension dialogue function and one `@ServerStartupEvent` that registers **Talk-to** by NPC id. Shop options call `ShopsHandler.openShop`. A lab audit harness proves each batch removed its NPCs from the unhandled list.

**Tech Stack:** Kotlin 2.2 / JDK 24, Darkan dialogue DSL (`startConversation`, `HeadE`), plugin DSL (`onNpcClick`), lab toolchain (`Build-Fork.ps1`, `Run-Fork.ps1`).

**Spec:** `docs/superpowers/specs/2026-12-22-npc-dialogue-design.md`

## Global Constraints

- Dialogue text: OSRS wiki first, RS3 wiki fallback, verbatim; trimmed only to remove quest/minigame/diary/event/clue branches and references to content absent from the 2012 game.
- No generic or invented dialogue; no data-driven dialogue player; no runtime wiki access.
- NPCs with no usable wiki dialogue stay unchanged and are listed under **Needs manual review** in `docs/npc-dialogue-coverage.md` (id, name, location, wiki pages checked).
- Register **Talk-to** by NPC id only; never register **Trade** (ShopsHandler owns it).
- Dialogue functions are `fun Player.<name>Dialogue(npc: NPC)`; no classes with `init` blocks, no `Conversation` subclasses; one `map<Name>()` startup function per file.
- Each batch adds a player-facing line tagged `(#6)` to `docs/releases/unreleased.md`.

## Review Focus

- NPC id already has a Talk-to handler elsewhere (quest file keyed by id or name): registering again logs `ERROR: Duplicate NPCClick option methods` — the batch's startup run must show none.
- Talk-to option is spelled `Talk-To` or sits in another slot: the registration's option string must match the cache option exactly, or the click still falls through.
- Shop option inside dialogue uses the wrong shop key: the opened shop must be the one the NPC's right-click **Trade** opens (same JSON key).
- Shared names (Richard 1783 vs Richard 2306, Shopkeeper/Shop assistant ids): only the audited id gets the dialogue.
- Bank PIN gate: `openShop` returns false when the PIN check is pending; the dialogue must not claim the shop opened in a following line.

---

### Task 1: Audit harness as a regression check, and coverage checklist

**Files:**
- Create (lab, not in Git): `C:\Tools\LocalRS-lab\NpcDialogueAudit.java`, `C:\Tools\LocalRS-lab\Run-NpcDialogueAudit.ps1`
- Create: `docs/npc-dialogue-coverage.md`

**Interfaces:**
- Produces: `Run-NpcDialogueAudit.ps1 [-ExpectHandled <int[]>]` — boots the world from the checkout's built JAR with `darkan-world-server` as working directory, writes `logs\npc-dialogue-audit.tsv`, prints `AUDIT DONE: ... Talk-to missing rows=N`, exits 1 if any `-ExpectHandled` id still has an unhandled Talk-to (matched case-insensitively).

- [ ] Step 1: Move the scratchpad harness into the lab, add the `--expect-handled` argument and case-insensitive `talk-to` matching, and the wrapper script.
- [ ] Step 2: Run with `-ExpectHandled 1783`. Expected: exit 1, `Richard (1783)` reported missing. Record baseline count (1,204 Talk-to rows) in the checklist.
- [ ] Step 3: Write `docs/npc-dialogue-coverage.md` with sections **Fixed**, **Skipped (excluded systems)**, **Needs manual review**, and the 122 shop/exchange NPCs as the open list.
- [ ] Step 4: Commit the checklist.

### Task 2: Wilderness team cape sellers

**Files:**
- Create: `darkan-world-server/src/main/java/com/rs/game/content/world/areas/wilderness/npcs/CapeSellers.kt`

**Interfaces:**
- Consumes: Task 1 audit; shop keys from `data/items/shops/team_cape_*_shop.json`.
- Produces: `fun Player.wildernessCapeSellerDialogue(npc: NPC)`, `fun mapWildernessCapeSellers()`.

- [ ] Step 1: Run audit with `-ExpectHandled 1778,1779,1780,1781,1782,1783,1784,1785,1786,1787`. Expected: exit 1.
- [ ] Step 2: Fetch the transcript (OSRS, then RS3); map each NPC id to its shop key.
- [ ] Step 3: Implement the dialogue and registration.
- [ ] Step 4: `Build-Fork.ps1`, then the audit with the same ids. Expected: exit 0, no duplicate-handler errors, Talk-to rows reduced by 10.
- [ ] Step 5: Update checklist and release notes; commit; push.

### Task 3: Major city shops

Same shape as Task 2, one file per NPC or shared transcript, in each NPC's area folder. Ids: Horvik 549, Lowe 550, Shopkeeper 551, Shop assistant 552, Sir Vyvin 605, Party Pete 659, Garden supplier 4251, Trader Stan 4650, Fat Tony 596, Gaius 586, Jatix 587, Zenesha 589, Beefy Bill 246, Romily Weaklax 3205, Fairy shopkeeper 534, Fairy shop assistant 535, Magic Store owner 461, Pet shop owner 6892, Richard 2306, Alice 2307, Vanessa 2305, Fionella 932, Siegfried Erkle 933, Roachey 592, Rasolo 1972, Helemos 797, Ezekial Lovecraft 4856.

- [ ] Steps as Task 2 (failing audit → transcripts → implement → passing audit and build → checklist, notes, commit, push). Commit per area when practical.

### Task 4: Regional shop groups

Remaining shop/exchange NPCs from the audit's Trade/Shop/Exchange list (Keldagrim, Rellekka, Etceteria/Miscellania, Waterbirth, Shilo/Ape Atoll, Port Phasmatys, TzHaar, Burthorpe, Pest Control, Tirannwn, Meiyerditch, ogres, desert and the rest), one commit per region.

- [ ] Steps as Task 2 per region. When this task finishes, all 122 shop/exchange NPCs are either Fixed or listed as Skipped/Needs manual review; open the PR to `main` with `Closes #6`.

### Task 5: Non-shop NPCs with simple transcripts

- [ ] Step 1: From the audit TSV, list non-shop Talk-to rows for towns first; add them to the checklist's open list.
- [ ] Step 2: Work through them per area as in Task 2, sending those without usable dialogue to **Needs manual review**.
