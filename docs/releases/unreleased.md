# Unreleased changes

- Show loading progress while the local world starts and report which stage failed if the game cannot start.
- Build the bundled XP-rate command and generic town dialogue into the world server. Custom Kotlin scripts still load from the plugins directory.
- Build and package both game JARs for releases. Remove the two migrated scripts from inherited release archives so their handlers are registered once.
