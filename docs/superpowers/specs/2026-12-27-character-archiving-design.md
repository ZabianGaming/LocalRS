# Character deletion by archiving

Issue: #3. Status: approved 2026-12-27.

## Intent

Players can remove a character from the title screen's **Select character**
list. Two separate confirmations stop it from happening by accident, and the
save is archived so a mistake can be undone. Saves are about 10-15 KB for the
lab's test characters, so keeping them costs little.

## Behavior

- Each character row has a **Delete** button. It is hidden while joining
  another player's world.
- Step 1 says: "Delete zezima? This character will be removed from your list,
  and the name can't be used again." The buttons are **Continue** and **Cancel**.
- Step 2 says: "Type zezima to confirm." The buttons are **Delete** and
  **Cancel**. Case is ignored, and spaces match underscores. A wrong name shows
  an error and changes nothing.
- On success, the updated list is shown.
- The save, account marker and highscore are archived. Outstanding Grand
  Exchange offers stay inside the save and stop trading.
- An archived name can't be created ("That username belongs to a deleted
  character."), logged in with, or used by a guest joining this world.
- A character that is still in the world or playing in a friend's world can't
  be deleted.
- If archiving fails, the character stays on the list and the player sees why.
- Restoring is a documented manual step: move the files back.

## Non-goals

An in-game delete option, a restore button, permanent erasure, and removing the
character from shared world data such as clans.

## Approaches

1. **Move the files to `saves/archived/` (chosen).** The roster and Grand
   Exchange only read the normal folders, so the character disappears from both
   without further checks.
2. **Mark the character as hidden in place.** Moves no files, but the roster,
   login and Grand Exchange would each need to check the mark. Missing one
   could bring the character back or keep its offers trading.

## Calls made by the builder

- The archive mirrors the normal layout:
  `saves/archived/{accounts,players,highscores}/<name>.json`. A name is
  archived while its `accounts` or `players` file is there.
- Existing archived files are never overwritten. A failed move is rolled back.
- A late save or highscore write for an archived name is dropped.
