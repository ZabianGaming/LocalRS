# LocalRS codebase audit and maintenance backlog

**Baseline** `0a5d4ded2f87fb258c992dd421140a1e311ec9cc` on `origin/main`. This was a static maintainer review of the tracked client, world server, legacy launcher, representative gameplay paths, and release tooling. The [source map](source-map.md) gives entry points and a glossary. The [future ideas](development-ideas.md) cover the gameplay recorder, local character launch, desktop packaging and renderer experiments.

## Current state

The checkout contains 1,063 client Java files, 1,502 server Java files, 626 server Kotlin files, and four legacy launcher Java files under the modules’ `src/main` trees. The client README describes a deobfuscated build 727 client. The server has more descriptive gameplay boundaries and mixes Java with Kotlin, while the client contains both named subsystems and many generically named classes. The 580 clearly numbered or short placeholder filenames found earlier are a triage queue. A filename can contain several unrelated responsibilities, and descriptive filenames can also hide unrelated methods.

The offline product includes a client and a world server launched in the same JVM, a compatible game cache, and platform-specific runtime components. The world server also depends on `rs.darkan:core:2.0.6` from a Maven registry. The editable Java/Kotlin sources, compiled cache data and external dependency boundaries each require a different way of tracing behavior. [Client background](../darkan-client/README.md) · [Server build](../darkan-world-server/build.gradle.kts) · [Launch entry point](../darkan-world-server/src/main/java/com/rs/SinglePlayerLauncher.kt)

## Work in priority order

| Priority | Work item | Why it belongs here |
| --- | --- | --- |
| First | [Make a fresh checkout build and launch predictably](#1-make-a-fresh-checkout-build-and-launch-predictably) | New maintainers need the same baseline before touching gameplay. |
| First | [Publish both rebuilt JARs for source releases](#2-publish-both-rebuilt-jars-for-source-releases) | A release can currently contain a new client and an older world. This matters for the upcoming login work. |
| First | [Expand the launch checks](#3-expand-the-launch-checks) | The current smoke check verifies build/classpath and fixture presence. It does not exercise the runtime path that upcoming work changes. |
| Next | [Establish login and persistence baselines](#4-establish-login-and-persistence-baselines) | A local character flow needs known behavior for saves, recovery and logout. |
| Next | [Make targeted client naming changes](#5-make-targeted-client-naming-changes) | Improve the first feature’s source area in small, verifiable commits. |
| Later | [Separate cache edits from Java changes](#6-separate-cache-edits-from-java-changes) | Obsolete widgets need actual cache IDs and a reproducible patch process. |
| Later | [Make renderer diagnosis repeatable](#7-make-renderer-diagnosis-repeatable) | Stable renderer and frame measurements establish what to improve. |
| Later | [Capture gameplay evidence without changing behavior](#8-capture-gameplay-evidence-without-changing-behavior) | Data from ordinary play can drive later source mapping and verification. |

### 1. Make a fresh checkout build and launch predictably

**Observed.** Both build helpers invoke checked-in `gradlew` scripts. The Windows wrappers expect `gradle/wrapper/gradle-wrapper.jar`, but Git tracks only the wrapper properties. `git check-ignore -v` confirms that `*.jar` excludes the missing wrapper JARs. CI avoids this by installing Gradle 8.14.3 and calling `gradle` directly. On Unix, `run.sh` can select the literal `java` through its PATH fallback, then rejects it with a file executability test. That test checks a path in the current directory and never resolves PATH. Source instructions also need to distinguish the full compatible cache from the empty marker used in CI. [Windows build script](../build-offline.bat) · [Unix build script](../build-offline.sh) · [Unix launcher](../run.sh) · [Wrapper properties](../darkan-client/gradle/wrapper/gradle-wrapper.properties) · [Ignore rules](../.gitignore)

**Next change.** Decide whether to vendor the verified official wrapper launch JARs with narrow ignore exceptions, or to standardize on an installed Gradle 8.14.3 and update both platform scripts and CI together. Fix the Unix runtime selection by resolving the executable before validating it. Document who provides the compatible cache, runtime and any platform-native files. Keep generated JARs and the cache outside Git. Reconcile `CLAUDE.md` with the build and source where it differs, including the actual core dependency and which instructions describe hosted mode. Verify which configuration file the source and release launchers read instead of assuming the tracked root `data/worldConfig.json` is authoritative in both layouts. [Server guidance](../darkan-world-server/CLAUDE.md) · [Configuration resolution](../darkan-world-server/src/main/java/com/rs/Settings.java)

**Done when.** A clean Windows and Unix checkout can build both expected JARs with the documented prerequisites. A source launch with Java only on PATH behaves as documented. The launch uses the intended world data and reports a clear missing-cache error. Also check that runtime-generated configuration in the working directory does not end up staged with source edits.

### 2. Publish both rebuilt JARs for source releases

**Observed.** The manual workflow builds the client and repacks the previous platform release. The repacker replaces `client.jar`, release documentation and supported graphics preference bytes; it carries the previous `world/world-server.jar` and world data forward. Packaging scripts and data inherited from the base remain subject to the same issue when they change in the source tree. A release tag can therefore point at current source while the packaged server still runs older code. The release flow was written for a client graphics update. [Release workflow](../.github/workflows/release.yml) · [Repacker replacement list](../tools/repack-release.py)

**Next change.** Rebuild client and world from the release ref. Explicitly inventory which files are inherited from the base release and which ship from the current checkout. Define how platform launchers and curated world data are staged and avoid bringing in save files or logs. Add an archive-content check that fails when a required updated path is absent. Keep `GamePreferences.encode` and the repacker's versioned byte offsets in sync when the format changes. [Preference encoding](../darkan-client/src/main/java/com/rs/jagex/GamePreferences.java)

**Done when.** In every packaged archive, both JARs match the builds from the release ref, intended world data and scripts match the staging manifest, cache and runtime files are present, and archive checks and checksums are reproducible without publishing a test release.

### 3. Expand the launch checks

**Observed.** The root platform workflow runs on manual dispatch and selected pushes to `main`. It builds both JARs for Windows, Linux and Intel macOS. The smoke path checks Java version, a cache filename, bot settings, classpath and a simulated-player account invariant. It intentionally creates a zero-byte cache marker. It never runs the world startup, reads a real cache archive, initializes a renderer, logs in a player, or round-trips a character save. No tracked `src/test` tree was found in the three Gradle modules. The server's `utils/bench` classes are benchmarks. [Platform smoke workflow](../.github/workflows/platform-smoke.yml) · [Smoke entry point](../darkan-world-server/src/main/java/com/rs/SinglePlayerLauncher.kt)

**Next change.** Keep the fast marker check and run it before merging changes to build and runtime paths. Include workflow and launcher paths in the check triggers when they affect builds. Add a few focused checks for save outcomes and packaging once work touches them. Keep an opt-in manual scenario using a compatible cache and disposable saves for the entry into the world and the two main renderer paths.

**Done when.** A clean change can be checked before merge. Results distinguish compile/package, lightweight smoke, and real-cache gameplay checks. Add fixture or manual instructions for any release step CI cannot run with the cache available in Git.

### 4. Establish login and persistence baselines

**Observed.** The launcher tests socket readiness before loading the client. `IndexLoaders` still needs resources and initializes graphics later. Local accounts and player records are separate JSON files under the save root. Passwords are ignored locally. `WorldLoginDecoder` distinguishes load failure from absence and checks for an already active character. The client window exits the JVM on close, the launcher has a final-save hook, player logout has its own save path, and periodic saves continue during play. [Startup and persistence trace](source-map.md#startup-login-and-saves)

**Next change.** With a disposable cache copy and save root, record the current login, logout, reconnect and close behavior. Make the character choice and automatic entry distinct from startup and renderer readiness. Keep the existing protocol for first-pass local launch. When examining persistence, separately check the save-file replacement and the consistency of the serialized snapshot. The writer serializes file writes but periodic saving and window-close saving can overlap in time, and the write fallback currently catches every `Exception`. Treat lost updates and concurrent mutation as questions to test. For a character list, decide how to display account markers with no character, corrupt saves and configured owner accounts. Keep any old credential-helper removal a separate cleanup from behavior changes. [Local file writer](../darkan-world-server/src/main/java/com/rs/db/local/LocalFileStore.kt) · [Player load and save](../darkan-world-server/src/main/java/com/rs/db/collection/PlayerManager.java)

**Done when.** Verify new and existing characters, invalid names, duplicate entry, an invalid save without overwriting it, login after logout, a refused startup connection, closing soon after a progress change, and reopening with the expected progress. Record what happens when Safe Mode is active. Keep real player saves out of these checks.

### 5. Make targeted client naming changes

**Observed.** The login, interface-loading and CS2 paths cross generically named classes and methods in unexpected owners. A source-wide rename would also touch reflection boundaries and public names. Server plugins discover annotated fields and startup methods dynamically, and the launcher resolves the desktop client by class name. Cache layouts, packet opcodes and save fields have compatibility implications. [Client glossary](source-map.md#obfuscated-symbol-glossary) · [Plugin loader](../darkan-world-server/src/main/java/com/rs/plugin/PluginManager.java) · [Reflective client entry point](../darkan-world-server/src/main/java/com/rs/SinglePlayerLauncher.kt)

**Next change.** Map the callers of `ParticleArchive1Def.worldLogin`, `MaterialProp35.lobbyLogin`, and `Class455.method7558` first. Keep a rename or method move small enough to review separately from a game behavior change. For parallel UI work, start with the direct responsibilities of `Class46.method935` and the interface/script load helpers. Keep candidate names in the source map until other callers and the expected behavior agree.

**Done when.** One bounded flow has clear method names, any stale symbol map entries are updated, the build is clean and the relevant baseline scenario reproduces. Changes to name-dependent lookup or external formats have explicit compatibility coverage.

### 6. Separate cache edits from Java changes

**Observed.** Login UI IDs come from entity defaults and its interface components are loaded from cache archives. The cache itself is absent in the source checkout. The existing `CS2ScriptPacker` provides a source example for script writes, and login CRC checks depend on the cache both sides see. Source inspection does not identify the specific Facebook or website widget IDs. [Cache and interface map](source-map.md#cache-scripts-and-interface-behavior)

**Next change.** Inspect a known compatible cache copy and record the interface, component, script and sprite IDs for the old controls. If keeping the old screen, create a reproducible edit procedure against an identified cache revision. For a replacement screen, trace which original startup assumptions still depend on the login interface. Store the edit description or tooling and its inputs in source control where appropriate. Keep the cache binaries outside Git.

**Done when.** A maintainer can reproduce the intended interface change from the same base cache, confirm the expected controls and links, and enter the local world with matching client/server cache data. The old interface can still be restored from an unmodified copy.

### 7. Make renderer diagnosis repeatable

**Observed.** The reported 1080p slowdown happened in Safe Mode and improved to 50 FPS after selecting OpenGL. The Java software path explains the affected run better than the OpenGL effects. Separately, uncapped resizable size and full-resolution OpenGL effects are plausible costs for an OpenGL session. The code couples the nominal 20 ms frame target to client logic work. The world loop is separate. [Graphics and timing trace](source-map.md#graphics-and-timing)

**Next change.** Establish a manual comparison in the same scene for fixed and 1080p resizable, Safe Mode and OpenGL, and Bloom on/off under OpenGL. Record toolkit from startup output, driver or adapter when available, actual canvas size and settings. Use frame timing before making renderer changes. Treat work to raise the cap and separate the client logic cadence as its own project.

**Done when.** A second run can reproduce the baseline with the same inputs, and any later performance claim identifies its renderer and settings. Keep client FPS separate from world tick duration.

### 8. Capture gameplay evidence without changing behavior

**Observed.** The server has mapped and fallback event handlers. Some interactions make separate attempts before and after walking to a target. Other outcomes, such as an XP reward, arrive on a later tick, and client-only scripts are outside the server's observation. The server also has a JFR-based slow-tick diagnostic that is separate from local gameplay tracing and can attach recordings to a configured staff webhook. [Plugin dispatch](../darkan-world-server/src/main/java/com/rs/plugin/PluginManager.java) · [Mapped dispatch](../darkan-world-server/src/main/java/com/rs/plugin/PluginMethodRepository.java) · [Existing tick diagnostics](../darkan-world-server/src/main/java/com/rs/engine/thread/WorldThread.java)

**Next change.** Follow the [gameplay recorder proposal](development-ideas.md#gameplay-recorder-and-source-map). Use passive instrumentation at dispatch and outcome boundaries. Use an opt-in local recorder for human-controlled actions and analyze recordings after play. Keep the observed sequence and source references available alongside any suggested names so a maintainer can check the report independently.

**Done when.** A real playthrough captures woodcutting, one combat outcome and one quest transition. Reports distinguish the player’s intent, successful handling, deferred outcomes, and any inferred link between events. The disabled path leaves normal gameplay and filesystem output as before.

## Practical handoff

Start with the fresh-checkout build and release tasks. In parallel with baseline documentation, prepare a disposable local installation for real-cache validation. Then take the local character flow as the first narrow gameplay change. Commit behavioral changes separately from method moves or renames. Update the source map when entry points move or a trace establishes a new responsibility.

This audit used tracked source, Git configuration and file inventory. The current repacker was also run against temporary ZIP and TAR fixtures. Both confirmed that it replaces the client and adjusts preferences while carrying the old world JAR, world data, launcher and cache bytes forward. The Markdown link check covered the new docs and their README entry points.

This checkout lacked a complete cache and Java was unavailable on PATH, so the audit did not compile the game, launch it, exercise save handling or measure gameplay. Use the acceptance checks above for follow-up validation, particularly where a source observation has a runtime consequence.
