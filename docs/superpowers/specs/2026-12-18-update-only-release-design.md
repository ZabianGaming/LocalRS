# Updates-only releases for incremental payloads

Issue #24. Short design, approved in conversation on 2026-12-18.

## Intent

Version releases are filling up with `localrs-<sha256>.bin` payloads (40 of 46 assets on v0.19.2). Players should see only the downloads they need. The `.bin` files exist only for the in-game updater, so they move to a separate updates-only release per version, and the updater fetches them from there.

## How skipped versions work

Each `.bin` is a complete copy of one changed file, not a diff, so nothing is concatenated. Every release's manifest lists every managed file. A changed file points at the release hosting its payload, and unchanged files carry their earlier payload reference forward from the previous manifest. A player on v0.19.1 updating to v0.19.4 downloads only the files that differ from their installation, each from whichever release hosts it, and a file changed in several releases is downloaded once, in its newest form. This already works today; only the hosting location changes.

## Approaches

- **One updates release per version (chosen).** `updates-vX.Y.Z` holds only that version's new payloads. It stays small, matches the per-version history, and each one can be cleaned up on its own.
- **One permanent `updates` release.** Simpler URLs, but it grows without limit and hits GitHub's 1,000-asset cap.
- Bundling payloads into one archive, or hosting outside GitHub, were ruled out in the issue.

## Design

- `release-update.py build` takes `--payload-out <dir>` and writes new payloads there instead of next to the manifest. A new payload's `release` is `updates-<version>`.
- Manifests accept a payload `release` of either `updates-vX.Y.Z` or a plain `vX.Y.Z`. The plain form keeps the payloads already published on v0.19.2 and earlier working when later manifests carry them forward. Either way, the embedded version must not be newer than the manifest's.
- The updater downloads `https://github.com/ZabianGaming/LocalRS/releases/download/<release>/<asset>`, which already works for both forms.
- The release workflow publishes `updates-<version>` first as a pre-release that is never marked latest, then the version release with only the archives, checksums, manifest and source patch. Publishing in that order means the latest manifest never points at payloads that aren't uploaded yet. When a version has no new payloads, no updates release is created. The asset count and size checks apply to both.
- A draft can't be used for the "hidden" release, because draft assets can't be downloaded anonymously. A pre-release is excluded from the "latest release" lookup the updater uses and from the workflow's previous-release lookup.

## Compatibility

Nobody runs a version older than v0.19.2. Installed v0.19.2 updaters reject the `updates-` form at the check step, before downloading, and show the generic update error. Players move to the first release built this way by hand, as planned.

## Non-goals

- Removing the existing `.bin` assets from v0.19.2 and earlier. Later manifests still reference them, so they stay until a later decision re-homes them.
- Changing the download plan, verification or install transaction.
