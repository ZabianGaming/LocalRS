package com.rs.game.content.commands

import com.rs.Settings
import com.rs.db.local.LocalFileStore
import com.rs.engine.command.Commands
import com.rs.lib.game.Rights
import com.rs.lib.util.Logger
import com.rs.plugin.annotations.ServerStartupEvent
import java.io.IOException

private const val XP_RATE_FILE = "xp-rate.txt"
private const val XP_RATE_PROPERTY = "darkan.xpRate"

@ServerStartupEvent(ServerStartupEvent.Priority.SYSTEM)
fun mapXpRateCommands() {
    if (System.getProperty(XP_RATE_PROPERTY) == null) {
        try {
            val savedRate = LocalFileStore.read(XP_RATE_FILE)?.trim()?.toIntOrNull()
            if (savedRate != null && savedRate > 0)
                System.setProperty(XP_RATE_PROPERTY, savedRate.toString())
        } catch (error: IOException) {
            Logger.handle(Commands::class.java, "loadXpRate", error)
        }
    }

    Commands.add(Rights.PLAYER, "xprate,setxprate [rate]", "Shows or sets the XP rate multiplier (saved between sessions).") { player, args ->
        if (args.isEmpty()) {
            player.sendMessage("Your XP rate is ${Settings.getConfig().xpRate}x. Use ::xprate <number> to change it.")
            return@add
        }

        val rate = args[0].removeSuffix("x").toIntOrNull()
        if (rate == null || rate < 1) {
            player.sendMessage("The XP rate must be a whole number of 1 or more, e.g. ::xprate 25")
            return@add
        }

        try {
            LocalFileStore.writeAtomic(XP_RATE_FILE, rate.toString())
        } catch (error: IOException) {
            Logger.handle(Commands::class.java, "saveXpRate", error)
            player.sendMessage("The XP rate could not be saved. Check the launcher output.")
            return@add
        }
        System.setProperty(XP_RATE_PROPERTY, rate.toString())
        player.sendMessage("XP rate set to ${rate}x.")
    }
}
