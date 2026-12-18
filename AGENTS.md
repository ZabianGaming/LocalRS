# LocalRS project instructions

## Windows development lab

- Use `C:\Tools\LocalRS-lab\Run-Fork.ps1 -SmokeTest` for a background-safe launch check. Add `-Rebuild` when game code changed and the lab needs fresh JARs.
- After pushing a major change or publishing a release, verify the relevant checks and then clean up the lab artifacts created for that work. Recycle superseded release ZIPs, duplicate extracted installs, and disposable test outputs. Keep the latest verified release ZIP and any fixture still referenced by a lab launcher.
- After updater testing, reset the disposable fixture to its baseline and recycle the generated target install once it is no longer selected. Keep the baseline, installed manifest, target manifest, payloads, and shared test saves so the next update test can recreate the target. Preserve saves and local configuration before discarding a test install.
- Check `toolchains/gradle-home/caches/build-cache-1` during cleanup. It contains regenerable task outputs, so recycle it when it has grown unnecessarily and no Gradle build is running. Keep downloaded dependencies, the JDK, and Gradle itself available for offline development.
- Keep the lab's normal game cache, profile, world data, and saves. Scope cleanup to verified paths in `C:\Tools\LocalRS-lab` and leave the user's installed game untouched. Rerun the relevant smoke tests after cleanup and report what was removed or retained.
