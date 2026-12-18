# Localized Guest Saves Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A guest joins a hosted world with one of their own characters. The
host plays that save in memory, never writes it to its own `saves/`, and sends
every save back to the guest's computer.

**Architecture:** A "save link" connection (type byte `16`) on the host's
existing game port carries the guest's save up and streams saves back down.
On the host, a registry (`GuestSaveRegistry`) owns the linked saves. Login
claims a save from it, and one save router sends guest saves down the link
instead of to disk. On the guest, `GuestSaveLink` uploads the save and writes
the frames it receives. The client roster opens the link before signing in.

**Tech Stack:** Kotlin 2.2 / Java 24, Netty via `rs.darkan:core:2.0.6`
(`Session.write(ByteBuf)`, and `Decoder.decode` returns consumed bytes, with
0 meaning "need more"), Gson, JUnit 5 (new), Swing and obfuscated client
widgets.

**Spec:** `docs/superpowers/specs/2026-12-18-localized-guest-saves-design.md`

## Global Constraints

- Connection type `16`, link protocol version `1`. Integers are big-endian.
  Strings are UTF-8 with a `u32` length prefix.
- Rejection codes: `1` version, `2` invalid name, `3` host character, `4`
  online or linked, `5` owner name, `6` not a JSON object, `7` too large.
  Status `0` means accepted.
- Uploads and frames are capped at 8 MiB (`8 * 1024 * 1024`).
- The host never writes `players/<guest>.json` or `accounts/<guest>.json`.
- No new port, and no change to the obfuscated client login protocol.
- Build with `JAVA_HOME=darkan-world-server/.jdk24`. Run the world-server
  tests with `./gradlew.bat test` from `darkan-world-server`.
- Follow the branch workflow. Add an entry to `docs/releases/unreleased.md`.

## Review Focus

1. **Guest link drops mid-session** (guest quits, network drop, host clicks
   Stop Hosting). Expected: the guest's player is logged out, and the final
   save is dropped rather than written to the host's disk. Tested in Task 2
   (`closedLinkKeepsNameGuestOwnedUntilFinished`).
2. **The guest's player logs out normally.** Expected: the final save
   reaches the guest before the link closes. Tested in Task 2
   (`finishSendsThenCloses`) and Task 3 (`guestSaveGoesToLinkNotDisk`).
3. **The link is accepted but the client login never arrives** (the client
   fails CRC or the guest cancels). Expected: the entry is released when the
   link closes, so the name can link again. Tested in Task 2
   (`closeWithoutLoginReleases`).
4. **A frame arrives truncated or corrupt.** Expected: the guest keeps its
   previous file. Tested in Task 4 (`corruptFrameKeepsPreviousSave`).
5. **An upload arrives over several TCP reads.** Expected: the host waits for
   the rest rather than rejecting. Tested in Task 1
   (`partialUploadNeedsMore`).

---

### Task 1: Wire format and JUnit setup

**Files:**
- Modify: `darkan-world-server/build.gradle.kts` (add
  `testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")`,
  `testRuntimeOnly("org.junit.platform:junit-platform-launcher")`, and
  `tasks.test { useJUnitPlatform() }`)
- Create: `darkan-world-server/src/main/java/com/rs/net/guest/GuestSaveWire.kt`
- Test: `darkan-world-server/src/test/kotlin/com/rs/net/guest/GuestSaveWireTest.kt`

**Interfaces:**
- Produces:
  - `object GuestSaveWire` with:
    - `const val TYPE = 16`, `VERSION = 1`, `MAX_BYTES = 8 * 1024 * 1024`
    - status constants `ACCEPTED = 0`, `BAD_VERSION = 1`, `BAD_NAME = 2`,
      `HOST_CHARACTER = 3`, `IN_USE = 4`, `OWNER_NAME = 5`, `BAD_SAVE = 6`,
      `TOO_LARGE = 7`
  - `fun encodeUpload(username: String, json: String): ByteArray`, which
    includes the leading `TYPE` byte
  - `sealed interface UploadParse` with variants:
    - `object NeedMore`
    - `data class Rejected(val status: Int)`
    - `data class Complete(val version: Int, val username: String, val json: String, val consumed: Int)`
  - `fun parseUpload(bytes: ByteArray, offset: Int, length: Int): UploadParse`,
    which parses from the version byte (after `TYPE`). `consumed` counts from
    `offset`.
  - `fun encodeFrame(json: String): ByteArray`
  - `fun readFrame(input: java.io.DataInputStream): String?`, which returns
    `null` on clean EOF and throws `IOException` if the length exceeds
    `MAX_BYTES`.
  - `fun statusMessage(status: Int): String` returns the guest-facing copy:
    - `1`: "The host is running a different version."
    - `2`: "That character name is not valid."
    - `3`: "The host already has a character with that name."
    - `4`: "That character is already playing on the host."
    - `5`: "Owner characters can't join another world."
    - `6`: "Your save could not be read."
    - `7`: "Your save is too large to send."

- [ ] **Step 1: Write failing tests**
  - `uploadRoundTrip`: `parseUpload(encodeUpload("zabian", "{\"a\":1}"), 1, size - 1)`
    returns `Complete(1, "zabian", "{\"a\":1}", size - 1)`.
  - `emptySaveRoundTrip`: `json == ""` round-trips.
  - `partialUploadNeedsMore`: every prefix shorter than the full upload
    returns `NeedMore`.
  - `oversizeUploadRejected`: a declared save length of `MAX_BYTES + 1`
    returns `Rejected(TOO_LARGE)` without needing the body.
  - `frameRoundTrip`: `readFrame` over `encodeFrame(x)` returns `x`, and
    then returns `null` at EOF.
- [ ] **Step 2:** Run `./gradlew.bat test --tests "*GuestSaveWireTest*"`.
  Expected: FAIL (unresolved `GuestSaveWire`).
- [ ] **Step 3:** Add the JUnit dependencies and implement `GuestSaveWire`
  with `java.nio.ByteBuffer` reads guarded by remaining-length checks.
- [ ] **Step 4:** Run the same command. Expected: PASS.
- [ ] **Step 5:** Commit: "Add the guest save link wire format".

### Task 2: Host registry of linked guest saves

**Files:**
- Create: `darkan-world-server/src/main/java/com/rs/net/guest/GuestSaveRegistry.kt`
- Test: `darkan-world-server/src/test/kotlin/com/rs/net/guest/GuestSaveRegistryTest.kt`

**Interfaces:**
- Consumes: `GuestSaveWire` status constants and `encodeFrame`.
- Produces:
  - `interface GuestLink { fun send(bytes: ByteArray); fun close(); fun onClose(action: () -> Unit) }`
  - `class GuestSaveRegistry(hostOwns: (String) -> Boolean, isOwnerName: (String) -> Boolean, isOnline: (String) -> Boolean, disconnectPlayer: (String) -> Unit)`
    - `@Synchronized fun register(username: String, peer: InetAddress, link: GuestLink, json: String): Int`
      returns a status. Order of checks: name matches `[a-z0-9_]{1,12}` →
      `isOwnerName` → `hostOwns` → (already registered or `isOnline`).
      Registering hooks `link.onClose`.
    - `@Synchronized fun claim(username: String, peer: InetAddress): String?`
      returns the uploaded JSON once, only for the same peer. It returns
      `null` if there is no entry, the peer is wrong, or the save was
      already claimed.
    - `fun isGuest(username: String): Boolean` is true from `register`
      until `finish` or a release on close.
    - `fun send(username: String, json: String)` writes
      `encodeFrame(json)`. It is a logged no-op if the link has closed.
    - `fun finish(username: String)` sends nothing more, removes the entry
      and closes the link.
  - On link close: if the save was claimed (player in world), the registry
    keeps the entry (still `isGuest`) and calls `disconnectPlayer`. If it was
    never claimed, it releases the entry.
  - `object GuestSaves { @JvmStatic fun get(): GuestSaveRegistry }` is the
    production instance:
    - `hostOwns`: `LocalFileStore.file("players/$n.json").exists() || LocalFileStore.file("accounts/$n.json").exists()`
    - `isOwnerName`: `LocalAccountStore::isOwnerName`
    - `isOnline`: `World.containsPlayer`
    - `disconnectPlayer`: `World.getPlayerByUsername(n)?.forceLogout()`

  Note: `hostOwns` must be checked before `register` creates anything on
  disk.

- [ ] **Step 1: Write failing tests** with a fake `GuestLink` that records
  sent bytes, closes, and can fire `onClose`:
  - `registerAcceptsUnknownName` → `ACCEPTED`, and `isGuest` is true.
  - `rejectsHostCharacter`, `rejectsOwnerName`, `rejectsOnlineName`,
    `rejectsSecondRegistration` and `rejectsInvalidName` (for example,
    `"Bad Name"`) return the matching code.
  - `claimOnceFromSamePeer`: the first claim returns the JSON, a second
    returns `null`, and another peer returns `null`.
  - `sendWritesFrame`: the fake receives exactly `encodeFrame(json)`.
  - `closedLinkKeepsNameGuestOwnedUntilFinished`: after claim then close,
    `isGuest` is still true, `disconnectPlayer` was called once, `send` does
    not throw, and after `finish`, `isGuest` is false.
  - `closeWithoutLoginReleases`: after register then close (no claim),
    `isGuest` is false and the name can register again.
  - `finishSendsThenCloses`: `send` then `finish` puts the frame before the
    close in the fake's event log.
- [ ] **Step 2:** Run `--tests "*GuestSaveRegistryTest*"`. Expected: FAIL.
- [ ] **Step 3:** Implement the registry and `GuestSaves`.
- [ ] **Step 4:** Run the tests. Expected: PASS.
- [ ] **Step 5:** Commit: "Track linked guest saves on the host".

### Task 3: Host networking, login and save routing

**Files:**
- Create: `darkan-world-server/src/main/java/com/rs/net/guest/GuestSaveLinkDecoder.kt`
- Create: `darkan-world-server/src/main/java/com/rs/db/local/LocalSaveRouter.kt`
- Modify: `darkan-world-server/src/main/java/com/rs/net/decoders/BaseWorldDecoder.java`
  (`case 16:` → `return GuestSaveLinkDecoder.decode(session, stream);`)
- Modify: `darkan-world-server/src/main/java/com/rs/net/decoders/WorldLoginDecoder.java`
- Modify: `darkan-world-server/src/main/java/com/rs/db/collection/PlayerManager.java`
- Modify: `darkan-world-server/src/main/java/com/rs/game/model/entity/player/Player.java`
  (`realFinish` save callback)
- Test: `darkan-world-server/src/test/kotlin/com/rs/db/local/LocalSaveRouterTest.kt`

**Interfaces:**
- Consumes: `GuestSaveWire.parseUpload`, `GuestSaves.get()`, `GuestLink`.
- Produces:
  - `object GuestSaveLinkDecoder { @JvmStatic fun decode(session: Session, stream: InputStream): Int }`
    - Returns `0` on `NeedMore` and leaves the decoder in place.
    - Otherwise it validates the version (`BAD_VERSION`) and checks that the
      JSON is empty or parses as a JSON object with Gson (`BAD_SAVE`). It
      then calls `register` with a Netty-backed `GuestLink` and writes the
      status byte.
    - Rejected: close the channel and return `-1`.
    - Accepted: install a decoder that discards input, and return
      `consumed + 1` (the type byte).
    - The `GuestLink` writes with `session.write(Unpooled.wrappedBuffer(bytes))`
      and hooks `channel.closeFuture()`.
  - `class LocalSaveRouter(registry: GuestSaveRegistry, disk: (String, String) -> Unit)`
    with `fun write(username: String, json: String)`. Guest names go to
    `registry.send`, and all others go to `disk("players/$username.json", json)`.
  - `object LocalSaves { @JvmStatic fun router(): LocalSaveRouter }` is
    backed by `GuestSaves.get()` and `LocalFileStore::writeAtomic`.
- Changes:
  - `PlayerManager.saveSync`, single-player branch: call
    `LocalSaves.router().write(account.getUsername(), json)` in place of the
    direct `writeAtomic`.
  - `WorldLoginDecoder.login`, single-player and `!LocalPeerAccess.isLocal(session)`:
    1. Normalize the name with `Utils.formatPlayerNameForProtocol`.
    2. Call `GuestSaves.get().claim(name, peerAddress)`. If it returns
       `null`, send client packet `3` and return.
    3. Build `new Account(name)` with `Rights.PLAYER`. Do not call
       `LocalAccountStore.authenticate`.
    4. Decode the player with `JsonFileManager.fromJSONString(json, Player.class)`.
       An empty save means `new Player(account)`, and a decode failure sends
       packet `13`.
    5. Continue the existing `World.containsPlayer` → `player.init` path.

    Local sessions keep today's path unchanged.
  - `Player.realFinish`: inside the existing `save(this, () -> { … })`
    callback, call `GuestSaves.get().finish(getUsername())` when single-player
    mode is on. `finish` is a no-op for non-guests.

- [ ] **Step 1: Write failing tests**
  - `guestSaveGoesToLinkNotDisk`: register `"guest"` on a fake link, then
    call `router.write("guest", "{}")`. The fake received `encodeFrame("{}")`
    and the disk lambda was never called.
  - `hostSaveGoesToDisk`: `router.write("host", "{}")` calls
    `disk("players/host.json", "{}")`.
  - `closedGuestLinkNeverFallsBackToDisk`: after claim then close,
    `router.write("guest", …)` still never calls the disk lambda.
- [ ] **Step 2:** Run `--tests "*LocalSaveRouterTest*"`. Expected: FAIL.
- [ ] **Step 3:** Implement the router, the decoder and the four
  modifications above.
- [ ] **Step 4:** Run `./gradlew.bat test compileJava compileKotlin`.
  Expected: all tests pass and the build succeeds.
- [ ] **Step 5:** Commit: "Load and save guest characters through the save link".

### Task 4: Guest-side save link

**Files:**
- Create: `darkan-world-server/src/main/java/com/rs/net/guest/GuestSaveLink.kt`
- Test: `darkan-world-server/src/test/kotlin/com/rs/net/guest/GuestSaveLinkTest.kt`

**Interfaces:**
- Consumes: `GuestSaveWire` (`encodeUpload`, `readFrame`, `statusMessage`).
- Produces:
  - `class GuestSaveLink(read: (String) -> String?, write: (String, String) -> Unit)`
    - `fun open(target: InetSocketAddress, username: String): String?`
      returns `null` when accepted, otherwise the `statusMessage` text, or
      "Could not reach the host's world." on an I/O failure.
    - It uploads `read("players/$username.json") ?: ""`, using a 2500 ms
      connect and status timeout.
    - Once accepted, it sets the socket timeout to 0 and starts a daemon
      thread named `guest-save-link-<username>`. Each frame that parses as
      a JSON object is passed to `write("players/$username.json", json)`.
      Other frames are logged and skipped.
    - Opening again for a new character closes the previous socket.
    - `fun close()`.
  - `object GuestSaveLinks { @JvmStatic fun local(): GuestSaveLink }` is
    backed by `LocalFileStore::read` and `LocalFileStore::writeAtomic`.

- [ ] **Step 1: Write failing tests** against a `ServerSocket` on loopback
  that plays the host:
  - `uploadsLocalSaveAndWritesPushedFrames`: the server reads type `16` and
    the upload, then asserts username `"zabian"` and JSON `"{\"v\":1}"`. It
    replies `0`, then pushes `encodeFrame("{\"v\":2}")`. `open` returns
    `null`, and within 2 s `write` was called with
    `("players/zabian.json", "{\"v\":2}")`.
  - `rejectionReturnsMessage`: the server replies `3`. `open` returns
    "The host already has a character with that name.", and `write` is
    never called.
  - `corruptFrameKeepsPreviousSave`: the server pushes
    `encodeFrame("not json")` then `encodeFrame("{\"v\":3}")`. `write` is
    called only with `{"v":3}`.
  - `unreachableHostReturnsMessage`: a closed port returns "Could not reach
    the host's world."
- [ ] **Step 2:** Run `--tests "*GuestSaveLinkTest*"`. Expected: FAIL.
- [ ] **Step 3:** Implement `GuestSaveLink`.
- [ ] **Step 4:** Run the tests. Expected: PASS.
- [ ] **Step 5:** Commit: "Send and receive guest saves from the joining player".

### Task 5: Client roster for guests and launcher wiring

**Files:**
- Modify: `darkan-client/src/main/java/com/rs/jagex/LocalMultiplayerMenu.java`
- Modify: `darkan-client/src/main/java/com/rs/jagex/LocalCharacterMenu.java`
- Modify: `darkan-world-server/src/main/java/com/rs/SinglePlayerLauncher.kt`
- Modify: `README.md` (private multiplayer section),
  `docs/releases/unreleased.md`

**Interfaces:**
- Consumes: `GuestSaveLinks.local().open(target, username): String?`.
- Produces:
  - `LocalMultiplayerMenu.configureGuestSaves(BiFunction<InetSocketAddress, String, String> openLink)`
    (public static). The function returns an error or `null`.
  - `LocalMultiplayerMenu.presetGuest(InetSocketAddress target)` (public
    static) sets `guestTarget` for `--join`.
  - `static String openGuestLink(String username)`, package-private, returns
    an error or `null`. It returns `null` when no guest target or hook is set.
- Changes:
  - `LocalCharacterMenu.update()`: guest mode no longer forces
    `enteringName`. The roster shows with the title
    `"Join " + host`, the create button is hidden, and the back button reads
    "Back to local".
  - `LocalCharacterMenu.handle` `SELECT`: in guest mode, call
    `openGuestLink(name)`. On error, show it in the status widget used for
    `loadFailed` and return `null`. Otherwise set the username and return
    `LOGIN_CLICK_SCRIPT`.
  - Check `rosterVisible()`: it is used by `LocalLogin` key handling, so
    it should now also be true in guest mode.
  - `SinglePlayerLauncher`:
    - Normal start: call `configureGuestSaves` beside the existing
      `LocalMultiplayerMenu.configure`, passing
      `BiFunction { t, n -> GuestSaveLinks.local().open(t, n) }`.
    - `--join` branch: configure `LocalCharacterMenu` (roster and reserve),
      call `configureGuestSaves` and `presetGuest(joinTarget)`, then call
      `launchClient`.
  - README: replace "The host keeps all player saves and world progress" and
    the "select any ordinary character on the host" warning with the new
    behavior. Guests play their own characters, and progress returns to
    their computer every autosave and at logout. The host keeps world
    progress such as the Grand Exchange and clans. A host crash loses up
    to the last 30 seconds of guest progress. Both players need this
    version.
  - unreleased.md: "Joining a hosted world now uses your own characters and
    saves their progress on your computer (#1)."

- [ ] **Step 1:** Build both modules:
  `gradle -p darkan-world-server shadowJar` and
  `gradle -p darkan-client shadowJar` (use each module's wrapper). Expected:
  success.
- [ ] **Step 2:** Run all world-server tests. Expected: PASS.
- [ ] **Step 3: Manual two-install check.** Use two copies of a release
  layout with separate `saves/`, both on loopback-distinct LAN addresses or
  two machines.
  1. The guest joins with an existing character.
  2. The guest gains XP, waits more than 30 s, then logs out.
  3. Expected: the guest's `saves/players/<name>.json` reflects the XP, and
     the host's `saves/players/` and `saves/accounts/` have no file for that
     name.
  4. A guest whose name matches a host character sees "The host already has
     a character with that name."
- [ ] **Step 4:** Commit: "Join hosted worlds with your own characters".
