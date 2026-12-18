# Future development ideas

These proposals are for the LocalRS fork. See the [codebase audit](codebase-audit.md) for sequencing and the [source map](source-map.md) for entry points.

## Gameplay recorder and source map

Let a maintainer opt in, play normally, and inspect a report showing which code handled specific actions. Use three short sessions to start. Chop an oak and receive XP, kill an NPC and receive a drop, and advance a quest by one stage. Expand to client interfaces after the server trace is useful.

1. Add a passive observer around server event dispatch. Capture which handler actually ran and preserve dispatch order, return values, and exception handling. Existing plugin handlers can consume events, so a new catch-all gameplay handler would be a poor observation point. Add a narrow hook at `QuestManager.setStage` for stage transitions and at the action boundary if dispatch alone misses deferred outcomes.
2. Record opt-in JSON Lines locally. Include a format version, Git revision, session and event IDs, monotonic sequence, tick or timestamp, source side, event kind, stable game IDs, and relevant result. Filter to the human-controlled character. Use a bounded buffer and a background writer, and record any dropped-event count. Exclude input text, chat, passwords, and complete packet payloads. Keep trace output out of Git.
3. Correlate deferred events by explicit action or encounter IDs where available. Otherwise report the relationship as an inference. A click and an XP drop can occur many ticks apart, with bot actions and other player activity interleaved.
4. Add targeted client hooks for interface/component IDs and CS2 script entry points. Capture script starts and relevant transitions without recording every opcode or render frame. A backend observer sees network-visible behavior and server state, while client hooks expose local interface actions.
5. Analyze completed sessions outside the game loop. Resolve observed symbols against the recorded revision and supply the LLM with small source excerpts and matching callers. The project already has a local Ollama workflow for simulated-player chat. Keep the analysis separate from that chat pipeline. Output an action timeline, observed symbols, inferred responsibilities, confidence, and proposed follow-up checks. Keep suggested renames and patches subject to review.

The first version is ready when the three scenarios produce distinct, useful source maps, with recording off by default and existing gameplay outcomes intact. Replay one scenario after a cleanup to compare the relevant event order and outcome. Expand instrumentation only when a specific question needs more evidence.

## Local character launch

Use the current direct-world login flow with the same username-backed save. Start with an explicit launch option for a chosen character. Then consider **Continue** or a local character picker and remove obsolete web or social controls from the screen we ship. Decide separately what logout, disconnect, and startup failure should display. Preserve access to graphics settings and safe-mode recovery.

Verify an existing save, a new character, an invalid name, world startup failure, logout and re-entry, and save-on-close on a disposable save directory before offering a new default. The client must wait until it is ready to enter the world even when the launcher has already started the server. The [source map](source-map.md#startup-login-and-saves) identifies both readiness boundaries.

## Windows desktop packaging

Package the existing client, world, cache and bundled runtime behind a Windows launcher or installer. Give users a shortcut and a clear startup error if dependencies are missing. Keep the application’s save data accessible across upgrades. The client and server already share one Java process, so packaging can keep the existing transport.

The [incremental updater design](incremental-updater.md) covers title-screen updates, per-file release payloads, and save-preserving recovery.

## Rendering and native experiments

Measure startup, frame time, or memory usage before choosing a native subsystem. Capture the renderer, window size and graphics settings alongside each measurement. Treat a higher frame cap as a client timing change because the current cadence also drives logic. Consider a Rust or C++ prototype only for a measured cost with a clear boundary, such as cache decoding if it proves to dominate startup.
