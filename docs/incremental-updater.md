# LocalRS incremental updater design

This is the original design and acceptance plan. Version 0.19.2 shipped title-screen updates for Windows x64. The [updater guide](incremental-update-tools.md) describes the shipped behavior, including the current save and configuration handling. The wider platform support and migration goals below are design targets.

The title screen will let a player check for a stable release, see the download size, and install it into the same LocalRS folder. The launcher will download only the managed files that differ from the target release. Local characters and world progress will continue to use the same save directory.

## What a release publishes

| Artifact | Purpose |
| --- | --- |
| Full archive and checksum for each platform | Fresh installations and manual recovery. Includes the client, server, cache assets, bundled Java, and launchers. |
| Complete update manifest for each platform | Describes the target installation, including files unchanged since the previous release. |
| Downloadable payloads for changed files | Supplies exact release bytes. A client-only change can ship one client JAR. |
| Tagged source snapshot and source diff from the previous release | Lets developers inspect or build the release. The in-game updater uses the compiled payloads. |

Generate the full archive and manifest from the same staged platform tree after packaging transformations. This includes Windows batch line endings and Unix executable markers. A manifest entry for unchanged content keeps its original download reference. A file that changes gets a new payload. Keep referenced payloads available for as long as a supported manifest needs them. CI should check that the target release can be built from its manifest and older installed files before publishing the manifest and assets together. [Release workflow](../.github/workflows/release.yml) · [Release repacker](../tools/repack-release.py) · [GitHub release API](https://docs.github.com/en/rest/releases/releases#get-the-latest-release)

### Manifest contract

| Field | Required behavior |
| --- | --- |
| Schema version | Reject unsupported formats before offering installation. |
| Release version and commit | Tie the manifest to the published tag. Compare versions numerically to avoid ordering errors such as `0.19.10` before `0.19.9`. |
| Platform and architecture | Match the installed build. Use the manifest for that platform even on machines that run it under emulation. |
| Minimum bootstrap version | If this installation cannot apply the release, direct the player to the full archive. |
| Managed path, SHA-256, byte count, and file mode where applicable | Identify the exact target file. Use the byte count to plan transfers and preserve executable modes. |
| Payload reference | Identify a release asset in the official fork. Resolve the reference against GitHub release metadata. |

Compare the target manifest against the installed files. Reuse a verified file with the same hash, including one already downloaded during an earlier attempt. Download the target bytes for each remaining path and verify the final size and SHA-256. Files removed from a newer manifest disappear from its managed tree. Because every manifest describes the full target, an installation can skip intermediate versions and a missing managed file can be repaired from the same source.

Use the official fork over HTTPS as the first version's trust source. Verify GitHub's asset digest for the manifest and the manifest's file hashes for the payloads. Enforce canonical relative paths and reject traversal, absolute paths, collisions on case-insensitive file systems, and unexpected links before any write. Limit updates to declared managed paths inside the installation and run with the player's existing permissions. Keep the full archive available if release metadata or a required payload is unavailable. [GitHub release asset metadata](https://docs.github.com/en/rest/releases/assets)

## Installation layout and data ownership

Keep a stable launcher, a shared save directory, and versioned game files inside the player's existing LocalRS folder. The launcher chooses the active version from a local record. The updater can assemble a candidate version beside the active version and switch that record after verification. A player opens the same shortcut and save folder after an update.

| File type | Update behavior |
| --- | --- |
| Client and server JARs, shipped data, game assets, bundled runtime | Managed by the manifest. Stage the target version and reuse verified bytes from the previous version. |
| `saves/` or the configured save path | Shared across versions. Keep account markers, player files, bot and world state, XP settings, and other saves out of the manifest. |
| Graphics preferences, animated background setting, and client profile files | Keep in a persistent writable location. Preserve the user's preferences when a cache asset changes. |
| Custom world configuration, JSON overrides, and plugins | Keep as local data or explicit overrides of shipped defaults. Import existing overrides during migration. |
| Logs and updater recovery files | Write outside the managed version tree so they survive a failed launch. |

Character progress already lives under a configurable save root. Configuration and preferences currently have write paths inside `world/data` and the game cache, so the initial updater-enabled release needs to separate those writes from the managed files. Inventory other generated cache or world files the same way. Retain legacy overrides through migration, including edited shipped data, and surface conflicts with new defaults instead of silently discarding customizations. An installation predating the updater needs the full updater-enabled release once. Offer to import its local data and verify the import on a copy of the old installation. [Save and data settings](../darkan-world-server/src/main/java/com/rs/Settings.java:241) · [Local character storage](../darkan-world-server/src/main/java/com/rs/db/local/LocalCharacters.kt) · [Client preferences](../darkan-client/src/main/java/com/rs/jagex/ParticleArchive1Def.java:15)

## Title-screen interaction

Place **Check for Updates** alongside the title controls and verify its position in fixed and resizable layouts. Build the button, dialogs, and progress display with the game's existing button sprites, panel styles, fonts, focus behavior, and input hooks. The character picker and title settings are the references for appearance and keyboard behavior.

1. **Check for Updates** checks the stable channel on demand. The character picker remains available during the request. An offline or failed check gives a clear message and a retry action.
2. If an update is available, show the installed and target versions, release notes, and the sum of the required download bytes. Offer **Download** and **Back**.
3. Show download and verification progress. **Cancel** returns to the title screen and leaves verified downloads available for retry.
4. After staging, offer **Restart & Install**. A host must end the multiplayer session before applying the update. The game returns to the title screen after a successful restart.
5. If installation fails, restart the previous version when recovery succeeds and show what happened. If recovery requires a manual install, link to the matching full archive.

Use the existing title interface and input routing for the UI. Keep network requests, hashing, and file I/O off the game and render threads. [Title interface integration](../darkan-client/src/main/java/com/rs/jagex/LocalMultiplayerMenu.java:24) · [Login input routing](../darkan-client/src/main/java/com/rs/jagex/LocalLogin.java)

## Install and recover

1. Acquire an installation lock for staging and record the target version. Validate disk headroom for the candidate tree, downloads, and retained version. Stage on the same volume as the installation and verify every managed file.
2. On **Restart & Install**, ask the local world to stop admitting guests, finish saving, and exit normally. Give the helper the expected installation, target manifest, and old process identity. Wait for that process to exit and acquire exclusive access before switching versions. A failed save or blocked shutdown leaves the current version active.
3. Run the helper from outside the tree it is activating. Keep a durable record of the previous and candidate versions, then atomically replace the active-version record. Launch the candidate in a mode that reports startup success when the world and title screen are ready, before enabling character entry. A bound game port alone is insufficient.
4. After startup succeeds, mark the update complete and enable play. Retain the previous runnable version for recovery. If startup fails, restore the previous pointer and restart it against the same save directory. On interruption, the stable launcher reads the recovery record and resolves the pending switch on its next start. Discard staged files only after recovery or cancellation is safe.
5. Start with releases whose save format remains readable by the prior version. Future incompatible migrations need their own backup and rollback contract. A binary rollback must never silently restore an old copy of a player's saves. [Local launch and final save](../darkan-world-server/src/main/java/com/rs/SinglePlayerLauncher.kt) · [Synchronous world save](../darkan-world-server/src/main/java/com/rs/Launcher.java:162)

## Implementation and release checks

| Stage | Deliverable | Acceptance check |
| --- | --- | --- |
| 1. Packaging and planner | Manifest schema, full archive staging, compiled file payloads, source diff, and a command-line planner | A client-only or server-only update downloads exactly the matching JAR. A skipped-version update reuses unchanged files. A removed file is absent from the candidate. An incremental installation matches the managed hashes of the full archive. |
| 2. Windows install and recovery | Version-aware bootstrap, helper, portable state layout, and legacy migration in an isolated lab | Upgrade from a copied real release containing multiple saves. Sign in and verify inventory, skills, and quest progress. Verify graphics preferences, a custom world port, and plugins. Interrupt download, staging, switching, and first startup. Confirm recovery and unchanged save files before play resumes. |
| 3. In-game interface | Native title controls, update and progress dialogs, restart handoff, and an offline path | Use `Run-Fork.ps1` and an extracted package. Exercise fixed and resizable layouts, keyboard input, cancellation, retry, a connected guest, and relaunch into the verified version. |
| 4. Release integration | GitHub asset publication and per-platform launcher checks | Verify release publication with an isolated test channel before enabling it for stable builds. Validate Windows first, then the same lifecycle on Linux and Intel macOS before enabling in-game installs on those platforms. Each platform keeps its full download available. |

Also test a wrong platform, stale version, unsupported schema or bootstrap, missing asset, bad digest, path collision, insufficient space, locked file, and simultaneous launcher starts. The updater should fail before changing the active version or recover to a known runnable version after a switch. The [platform smoke workflow](../.github/workflows/platform-smoke.yml) runs the repackaged Windows batch launcher.
