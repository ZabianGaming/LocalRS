# Localized guest saves (issue #1)

## Intent

A player who joins a friend's world plays their own character, and that
character's progress is saved on the joining player's own computer. Hosting
never reads, writes, or mixes up another player's save. Friends can play
together without a character being stuck on someone else's machine.

Acceptance criteria from the issue:

- A player's save loads correctly whether they host or join.
- Hosting doesn't overwrite or mix up another player's save.

## How it works today

- A guest's process runs only a client against the host. The host's
  `WorldLoginDecoder` → `PlayerManager` loads and saves every character,
  including the guest's, from the host's `saves/players/<name>.json`.
- A guest who joins from the title screen still has their own world running
  in the same JVM, so their own `LocalFileStore` is available.
- A guest can sign in as any ordinary character stored on the host.
- All player saves pass through `PlayerManager.saveSync` (periodic autosave,
  logout via `Player.realFinish`, and the final-save hook).

## Goals

- The guest picks one of their own characters when joining.
- The guest's save travels to the host at sign-in. The host plays it in
  memory and never writes it under its own `saves/`.
- Every host-side save of a guest (each 30-second autosave and at logout) is
  sent back to the guest, which writes it locally with
  `LocalFileStore.writeAtomic`.
- The host refuses a guest whose name already belongs to a host character or
  is already online, and refuses remote sign-ins that did not supply a save.

## Non-goals

- Shared world state (Grand Exchange, clans, highscores, world data) stays the
  host's.
- Protecting against a guest who edits their own save. Sessions are private
  between invited friends.
- More than one invited guest. The current one-invite limit stays as it is.

## Anti-goals

- The host writing a guest's progress into the host's `saves/players/`.
- A remote session ever loading a host-owned character.
- Opening an extra firewall port.

## Accepted limitation

Progress made since the guest's last received save is lost if the host
crashes. With a 30-second autosave that window is small. The owner accepted
this.

## Approaches considered

1. **Save link on the existing game port (chosen).** The guest's process
   opens a second connection to the host's game port. That connection starts
   with a new connection-type byte (`16`, beside the existing `14` login and
   `15` grab). It uploads the save and stays open, and the host pushes each
   save back down it. This uses no new port, keeps the obfuscated client
   protocol unchanged, and lives in readable Kotlin on both ends.
2. **Embed the save in the client login packet.** This means changing the
   obfuscated client login encoder and the login block size, and there is
   still no channel to send saves back during play. Rejected.
3. **A separate sync port or HTTP service.** This needs a second firewall
   rule on the host and duplicates the peer-invite checks. Rejected.

## Design

### Wire format (save link, connection type 16)

All integers are big-endian. Strings are UTF-8, prefixed with a 4-byte length.

Guest → host, once:

```
u8   16                 connection type
u8   1                  link protocol version
str  username           normalized protocol name
u32  saveLength         0 = new character with no save yet
u8[] save JSON
```

Host → guest:

```
u8   status             0 = accepted, otherwise a rejection code (below)
then, repeatedly while accepted:
u32  frameLength
u8[] save JSON          the complete current save
```

Rejection codes: `1` unsupported version, `2` invalid name, `3` name belongs
to a host character, `4` already online or linked, `5` owner name, `6` save
could not be decoded, `7` save too large. Frames and uploads are capped
at 8 MiB.

### Host side (`darkan-world-server`)

- `BaseWorldDecoder` routes type `16` to a new `GuestSaveLinkDecoder`, after
  the existing `LocalPeerAccess.allows` check. The decoder buffers the upload,
  validates it, and registers it with `GuestSaves`.
- `GuestSaves` (new, `com.rs.db.local`) is a registry of linked guest saves,
  keyed by normalized username. Each entry holds the peer address, the link
  channel and the uploaded JSON. It provides:
  - `register(name, address, channel, json)`, which enforces the rejection
    rules above;
  - `claim(name, address)`, which returns the uploaded JSON once for login;
  - `isGuest(name)`;
  - `send(name, json)`, which writes a frame to the link;
  - `release(name)`.

  Closing a link releases its entry and disconnects that guest's player.
- `WorldLoginDecoder` (single-player branch): a non-local session must
  `claim` a registered save for its username from the same peer address, or
  the login is refused. A claimed save is decoded in place of
  `PlayerManager`'s file lookup. An empty save means a fresh `Player`. Guests
  skip `LocalAccountStore.authenticate`, so no account marker is written on
  the host.
- `PlayerManager.saveSync`: in single-player mode, when
  `GuestSaves.isGuest(username)` is true, the JSON is sent down the link
  instead of being written to disk. After a guest's logout save, the link is
  released and closed.
- Host characters are unaffected: local sessions keep today's path.

### Guest side

- `GuestSaveLink` (new, world-server Kotlin, runs in the guest's JVM) opens
  the link with `java.net.Socket`, uploads `players/<name>.json` (empty if the
  character has only an account marker) and waits for the status byte. A
  daemon thread then writes each received frame with
  `LocalFileStore.writeAtomic("players/<name>.json", …)`. A frame that does
  not parse as JSON is discarded and logged, and the previous save is kept.
- `SinglePlayerLauncher` hands the client a hook,
  `BiFunction<InetSocketAddress, String, String?>` (returns an error message
  or `null`), through `LocalMultiplayerMenu.configure`. In `--join` mode the
  launcher starts the guest's settings and save store without starting a
  world, and installs the same hook.
- In the client, selecting a character while `guestTarget()` is set opens the
  link before the login click script runs, so the game connection starts
  only after the host accepts the save. If the link is rejected, the login
  stops and the title screen shows the message.
- `LocalCharacterMenu` in guest mode shows the player's own roster (with
  **Back to local**) instead of a free-text name field. Selecting a character
  joins with it.

## Testing

- JUnit tests for the world server (none exist yet, so add the JUnit
  platform to `build.gradle.kts`):
  - wire-format encode and decode round trip;
  - `GuestSaves` rules: duplicate names, host-owned names, owner names,
    wrong peer address, claim-once;
  - `PlayerManager.saveSync` routing for a guest name never touches the
    host's `players/` folder (temporary save root);
  - loopback end to end: `GuestSaveLink` against a minimal host link
    endpoint, with the upload received and a pushed frame written to the
    guest's temporary save root.
- Manual: two installations on one LAN. The guest joins with an existing
  character, plays past an autosave and logs out. The guest's file changes,
  and the host's `saves/players/` has no file for that guest.

## Left to the builder

- Exact class placement for the client hook wiring and the widget changes to
  `LocalCharacterMenu`.
- How the rejection message is surfaced on the title screen. Reuse the
  existing login status text.
- The release note entry in `docs/releases/unreleased.md` and the README's
  multiplayer section, which currently says the host keeps all player saves.
