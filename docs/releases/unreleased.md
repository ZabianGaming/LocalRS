# Unreleased changes

- Show loading progress while the local world starts and report which stage failed if the game cannot start.
- Build the bundled XP-rate command and generic town dialogue into the world server. Custom Kotlin scripts still load from the plugins directory.
- Build and package both game JARs for releases. Remove the two migrated scripts from inherited release archives so their handlers are registered once.
- Remove upstream Darkan server and download addresses from the offline project. Single-player startup omits the unused lobby address, and the optional desktop launcher opens the local installation.
- Simplify the local sign-in form to a username and Play button. Press Enter or click Play to open an existing character or create a new one.
- Save the login screen's Animate background setting with the client preferences.
- Add a local character picker to the title screen using the game's existing interface and chat-head renderer. Select a saved character to play, or create one with an unused username.
