@file:JvmName("WildstalkerHelmet")

package com.rs.game.content.items

import com.rs.game.model.entity.player.Player

private const val FIRST_TIER = 20801
private const val LAST_TIER = 20806

fun Player.claimWildstalkerHelmet() {
    when {
        (FIRST_TIER..LAST_TIER).any(::containsItem) ->
            sendMessage("You already have a Wildstalker helmet in your inventory, equipment or bank.")
        !inventory.hasFreeSlots() ->
            sendMessage("Make room in your inventory before claiming a Wildstalker helmet.")
        inventory.addItem(FIRST_TIER) ->
            sendMessage("Mr. Ex gives you a Wildstalker helmet.")
    }
}
