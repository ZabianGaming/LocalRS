package com.rs.game.content.commands

import com.rs.RuntimeProperties
import com.rs.db.WorldDB
import com.rs.db.local.LocalFileStore
import com.rs.engine.command.Commands
import com.rs.lib.game.Rights
import com.rs.lib.util.Logger
import com.rs.plugin.annotations.ServerStartupEvent
import java.io.IOException

private const val XP_RATE_FILE = "xp-rate.txt"
private const val XP_RATE_PROPERTY = "xpRate"

@ServerStartupEvent(ServerStartupEvent.Priority.SYSTEM)
fun mapXpRateCommands() {
    if (RuntimeProperties.get(XP_RATE_PROPERTY) == null) {
        try {
            val savedRate = LocalFileStore.read(XP_RATE_FILE)?.trim()?.toIntOrNull()
            if (savedRate != null && savedRate > 0)
                RuntimeProperties.set(XP_RATE_PROPERTY, savedRate.toString())
        } catch (error: IOException) {
            Logger.handle(Commands::class.java, "loadXpRate", error)
        }
    }

    Commands.add(Rights.PLAYER, "xprate,setxprate [rate]", "Shows or sets your own XP multiplier, saved with your character.") { player, args ->
        if (args.isEmpty()) {
            player.sendMessage("Your XP rate is ${player.xpRate}x. Use ::xprate <number> to change it.")
            return@add
        }

        val rate = args[0].removeSuffix("x").toIntOrNull()
        if (args.size != 1 || rate == null || rate < 1) {
            player.sendMessage("The XP rate must be a whole number of 1 or more, e.g. ::xprate 25")
            return@add
        }

        player.xpRate = rate
        WorldDB.getPlayers().save(player)
        player.sendMessage("Your XP rate is now ${rate}x.")
    }
}
