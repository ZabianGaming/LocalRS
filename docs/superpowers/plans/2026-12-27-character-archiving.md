# Character Archiving Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let players delete a character from the title screen with two confirmations, archiving its save and retiring its name.

**Architecture:** A server-side `CharacterArchive` moves a character's files under `saves/archived/` and answers whether a name is archived. Name creation, login, guest joins and late writes check it. The client's `LocalCharacterMenu` gains two confirmation views and calls the archive through the launcher's existing reflection bridge.

**Tech Stack:** Kotlin and Java 24, JUnit 5 (world server), `JavaExec` check classes (client).

**Spec:** `docs/superpowers/specs/2026-12-27-character-archiving-design.md`

## Global Constraints

- Archive layout: `saves/archived/{accounts,players,highscores}/<name>.json`.
- Names are normalized: lowercase, spaces as underscores, `[a-z0-9_]{1,12}`.
- Never overwrite an archived file. Never leave a character half moved after a failure.
- Exact copy:
  - `Delete <name>? This character will be removed from your list, and the name can't be used again.`
  - `Type <name> to confirm.`
  - `That name doesn't match.`
  - `That username belongs to a deleted character.`
  - `That character is still playing or logging out. Try again shortly.`
  - `Could not delete the character. Check the launcher output.`
- The client has no build dependency on the server; the launcher wires them by reflection.
- Set `JAVA_HOME` to the lab's JDK 24 under `C:\Tools\LocalRS-lab\toolchains`. Run tests with `gradlew.bat test` in the relevant module.

## Review Focus

1. **Delete is clicked and the row's select action fires too.** Expected: only the confirmation opens. The two hit areas don't overlap. Checked in Task 3.
2. **Enter is pressed during either step.** Expected: step 1 ignores it; step 2 checks the typed name and never logs in or creates a character. Checked in Task 3.
3. **An autosave or highscore write lands after archiving.** Expected: it is dropped. Tested in Task 2 (`archivedNameNeverWritesDisk`).
4. **A move fails halfway, for example because a file is locked.** Expected: files already moved return to place. Tested in Task 1 (`failedMoveRestoresEverything`).
5. **A character was created but never entered the world, so it has only an account marker.** Expected: it archives normally. Tested in Task 1 (`archivesUnfinishedCharacter`).

---

### Task 1: Character archive

**Files:**
- Create: `darkan-world-server/src/main/java/com/rs/db/local/CharacterArchive.kt`
- Test: `darkan-world-server/src/test/kotlin/com/rs/db/local/CharacterArchiveTest.kt`

**Interfaces:**
- Produces: `class CharacterArchive(private val root: () -> File, private val inUse: (String) -> Boolean)` with `fun isArchived(username: String): Boolean` and `fun archive(username: String): String?` (null on success, otherwise the player-facing message).

- [ ] **Step 1: Write the failing tests.** Use `@TempDir`, and a `save(path)` helper that writes `path` as the file's contents.

| Test | Setup | Assertions |
| --- | --- | --- |
| `movesEveryFile` | all three files for `zezima` and all three for `other` | returns null; the three `zezima` files are under `archived/` with their contents intact and gone from the originals; `other` is untouched; `isArchived("zezima")` is true and `isArchived("other")` is false |
| `archivesUnfinishedCharacter` | `accounts/zezima.json` only | returns null; `isArchived` is true |
| `archivesSaveWithoutMarker` | `players/zezima.json` only | returns null; `isArchived` is true |
| `refusesCharacterInUse` | `inUse = { true }` | returns the "still playing or logging out" message; no file moved |
| `failedMoveRestoresEverything` | all three files, plus an existing `archived/players/zezima.json` containing `old` | returns the "Could not delete" message; all three originals are in place; the archived file still contains `old`; `archived/accounts/zezima.json` is absent |
| `rejectsUnknownOrInvalidNames` | empty root | `archive("nobody")` and `archive("../world")` return the "Could not delete" message; `isArchived("../world")` is false |

- [ ] **Step 2: Run** `gradlew.bat test --tests "*CharacterArchiveTest"`. Expected: compilation fails because `CharacterArchive` is missing.
- [ ] **Step 3: Implement `CharacterArchive`.** Move in the order `accounts`, `players`, `highscores`, skipping absent sources, with `Files.move` and no `REPLACE_EXISTING`. On an exception, log it with `Logger.handle` and move the completed files back in reverse order. Validate names with `LocalAccountStore.validName`.
- [ ] **Step 4: Run the same command.** Expected: 6 tests pass.
- [ ] **Step 5: Commit** as `Add an archive for deleted characters (#3)`.

### Task 2: Retire archived names on the server

**Files:**
- Modify: `darkan-world-server/src/main/java/com/rs/db/local/LocalAccountStore.kt`
- Modify: `darkan-world-server/src/main/java/com/rs/db/local/LocalCharacters.kt`
- Modify: `darkan-world-server/src/main/java/com/rs/db/local/LocalSaveRouter.kt`
- Modify: `darkan-world-server/src/main/java/com/rs/db/collection/HighscoresManager.java`
- Modify: `darkan-world-server/src/main/java/com/rs/net/guest/GuestSaves.kt`
- Test: `darkan-world-server/src/test/kotlin/com/rs/db/local/LocalSaveRouterTest.kt`
- Test: `darkan-world-server/src/test/kotlin/com/rs/db/local/ArchivedNameTest.kt`

**Interfaces:**
- Consumes: `CharacterArchive` from Task 1.
- Produces: `LocalCharacters.isArchived(username: String): Boolean` and `LocalCharacters.archive(username: String): String?`, both `@JvmStatic`.
- Produces: `LocalAccountStore.reserve(rawUsername: String): String?`. It returns null once reserved, or the message to show. It still throws `IllegalArgumentException` for an invalid name.
- Produces: `LocalSaveRouter(registry, isArchived: (String) -> Boolean, disk)`.

- [ ] **Step 1: Write the failing tests.**
  - `LocalSaveRouterTest.archivedNameNeverWritesDisk`: with `isArchived = { it == "gone" }`, writing `gone` leaves `diskWrites` empty and writing `host` still reaches disk. Update the existing router construction.
  - `ArchivedNameTest`: point the `darkan.save.path` system property at a `@TempDir` and restore it afterwards. With `archived/accounts/zezima.json` present:
    - `reserve("Zezima")` returns `That username belongs to a deleted character.` and creates no marker.
    - `authenticate("zezima", "")` returns null and creates no marker.
    - `reserve("fresh")` returns null, and a second call returns `That username already exists.`
- [ ] **Step 2: Run** `gradlew.bat test --tests "*LocalSaveRouterTest" --tests "*ArchivedNameTest"`. Expected: compilation fails on the new signatures.
- [ ] **Step 3: Implement.**
  - `LocalCharacters` owns the `CharacterArchive`. Its `inUse` is `GuestSaveLinks.isAway(name) || World.containsPlayer(name)`. `archive` runs inside `WorldDB.getGE().withMarketLock`, the lock saves and logins already use.
  - `authenticate` and `reserve` check `isArchived` before touching a marker.
  - `LocalSaveRouter` and the single-player branch of `HighscoresManager.saveSync` drop writes for archived names. The router logs a warning.
  - `hostOwns` in `GuestSaves` also returns true for archived names.
- [ ] **Step 4: Run** `gradlew.bat test`. Expected: the full suite passes.
- [ ] **Step 5: Leave uncommitted.** The launcher still passes `reserve` as a `Predicate`, so this is committed with Task 3's bridge.

### Task 3: Title screen confirmations

**Files:**
- Modify: `darkan-client/src/main/java/com/rs/jagex/LocalCharacterMenu.java`
- Modify: `darkan-client/src/main/java/com/rs/jagex/LocalLogin.java`
- Modify: `darkan-world-server/src/main/java/com/rs/SinglePlayerLauncher.kt`
- Modify: `darkan-client/build.gradle.kts`
- Test: `darkan-client/src/test/java/com/rs/jagex/CharacterDeletionTest.java`

**Interfaces:**
- Consumes: `LocalCharacters.archive` and `LocalAccountStore.reserve` from Task 2.
- Produces: `LocalCharacterMenu.configure(Supplier<Map<String, byte[]>> roster, Function<String, String> reserve, Function<String, String> archive)`. Both functions return null on success or a message.
- Produces: `static boolean confirmsDeletion(String typed, String character)`.

- [ ] **Step 1: Write the failing check.** `CharacterDeletionTest` follows `ShiftClickDropTest`'s `main` and `check` style, and is registered in `build.gradle.kts` as `characterDeletionTest` and added to `tasks.test`. `confirmsDeletion` is true for `("zezima","zezima")`, `("ZeZima","zezima")`, `(" Iron Man ","iron_man")` and `("iron_man","iron_man")`. It is false for `(null,"zezima")`, `("","zezima")`, `("zezim","zezima")` and `("zezima1","zezima")`.
- [ ] **Step 2: Run** `gradlew.bat characterDeletionTest` in `darkan-client`. Expected: compilation fails because `confirmsDeletion` is missing.
- [ ] **Step 3: Implement the menu.**
  - Replace `creating` with `enum View { ROSTER, CREATE, DELETE_WARNING, DELETE_CONFIRM }`, plus a `deleting` name field.
  - Add actions `OPEN_DELETE = -112`, `CONTINUE_DELETE = -113` and `CONFIRM_DELETE = -114`, and include them in `handles`. Codes -106 to -111 belong to other menus.
  - Narrow each row's select button to 163 px and place a 52 px **Delete** button beside it at x 190. The two must not overlap. Grow the widget array to match.
  - `DELETE_WARNING` hides the rows and name field, and shows the warning in `status`. The primary button is **Continue** and `back` reads **Cancel**.
  - `DELETE_CONFIRM` reuses the name field, cleared on entry, with **Delete** as the primary button. `LocalLogin.componentText` gets the `Type <name> to confirm.` label from the menu instead of `Username:`.
  - `rosterVisible` is true in `ROSTER` and `DELETE_WARNING`, so keys are ignored there. In `DELETE_CONFIRM`, Enter runs the same path as the **Delete** button, before any login or creation code.
  - Errors in `DELETE_CONFIRM` use the existing username error component. `BACK`, success and `showGuestSignIn` all clear `deleting` and return to `ROSTER`.
  - `playLabel` returns the primary label for the current view, since the cache script rewrites it.
- [ ] **Step 4: Update `configureCharacterMenu`** in the launcher to pass the roster, `LocalAccountStore::reserve` and `LocalCharacters::archive` as `java.util.function.Function`.
- [ ] **Step 5: Run** `gradlew.bat test` in both modules. Expected: both pass.
- [ ] **Step 6: Check it in the lab** with a rebuilt client and disposable characters:
  - Delete opens only the warning, and Cancel works at both steps.
  - Enter does nothing at step 1. At step 2 with a wrong name it shows the error.
  - The correct name removes the row and leaves the files under `saves/archived/`.
  - Recreating the name shows the deleted-character message.
  - Deleting straight after logging out during combat is refused.
  - A 12-character name and a second page of characters lay out cleanly.
- [ ] **Step 7: Commit** Tasks 2 and 3 as `Delete characters from the title screen with two confirmations (#3)`.

### Task 4: Documentation and delivery

**Files:**
- Modify: `README.md`, `docs/source-map.md`, `docs/releases/unreleased.md`

- [ ] **Step 1: README.** Beside the character list paragraph, describe **Delete**. Under "Saves and backups", explain restoring: close the game, then **move** (not copy) `<name>.json` from each folder in `saves/archived/` to the matching folder in `saves/`. A copy left behind keeps the name blocked.
- [ ] **Step 2: Source map.** Add `CharacterArchive` to startup step 6.
- [ ] **Step 3: Release note.** Add one player-facing entry ending in `(#3)`.
- [ ] **Step 4: Test the restore steps** in the lab: the restored character is listed and signs in with its progress.
- [ ] **Step 5: Commit** as `Document deleting and restoring characters (#3)`, fetch, push the branch and verify the remote SHA. The later pull request to `main` includes `Closes #3`.
