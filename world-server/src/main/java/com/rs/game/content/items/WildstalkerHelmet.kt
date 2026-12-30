@file:JvmName("WildstalkerHelmet")

package com.rs.game.content.items

import com.rs.game.content.world.areas.wilderness.WildernessController
import com.rs.game.model.entity.player.Player
import com.rs.lib.game.Tile

private const val FIRST_TIER = 20801
private const val LAST_TIER = 20806
private const val CLAIMED = "wildstalkerHelmetClaimed"
private const val KILLS = "wildstalkerKills"

fun Player.claimWildstalkerHelmet() {
    when {
        ownsWildstalkerHelmet() -> {
            set(CLAIMED, true)
            sendMessage("You already have a Wildstalker helmet in your inventory, equipment or bank.")
        }
        !inventory.hasFreeSlots() ->
            sendMessage("Make room in your inventory before claiming a Wildstalker helmet.")
        inventory.addItem(FIRST_TIER) -> {
            set(CLAIMED, true)
            sendMessage("Mr. Ex gives you a Wildstalker helmet.")
        }
    }
}

internal fun Player.creditWildstalkerBotKill(deathTile: Tile) {
    if (isHeadless || !WildernessController.isAtWild(deathTile)) return
    if (!getBool(CLAIMED)) {
        if (!ownsWildstalkerHelmet()) return
        set(CLAIMED, true)
    }

    val kills = getI(KILLS, 0) + 1
    set(KILLS, kills)
    sendMessage("Wildstalker helmet: $kills Wilderness ${if (kills == 1) "kill" else "kills"}.")
}

private fun Player.ownsWildstalkerHelmet() = (FIRST_TIER..LAST_TIER).any(::containsItem)
