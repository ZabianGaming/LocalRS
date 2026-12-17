package com.rs.game.content.world.npcs

import com.rs.game.model.entity.player.Skills
import com.rs.lib.game.Tile
import com.rs.lib.util.Utils
import java.util.Locale

internal enum class BotRoutineKind {
    LOCAL, SOCIAL, WOODCUTTING, FISHING;

    companion object {
        fun forBot(definition: SimulatedPlayerDefinition, seed: Int): BotRoutineKind {
            if (definition.mode == SimulatedPlayerMode.PK || definition.plane != 0)
                return LOCAL
            return when (definition.location.lowercase(Locale.ROOT)) {
                "lumbridge", "grand exchange" -> SOCIAL
                "varrock" -> if (seed % 3 == 0) SOCIAL else WOODCUTTING
                "catherby" -> if (seed % 5 == 0) SOCIAL else FISHING
                else -> LOCAL
            }
        }
    }
}

/** Regional schedules use bounded walk attempts and let existing skill actions finish. */
internal class BotRoutine(private val bot: SimulatedPlayerBot, private val home: Tile, private val seed: Int) {
    private enum class Stop { GATHER, BANK, REST }

    // Work sites and bank approaches are on the same floor and linked by ordinary paths.
    private val work = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> Tile.of(3274, 3416, 0)
        BotRoutineKind.FISHING -> Tile.of(2839, 3431, 0)
        else -> home
    }
    private val bank = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> Tile.of(3253, 3420, 0)
        BotRoutineKind.FISHING -> Tile.of(2809, 3441, 0)
        else -> home
    }
    private val gatheringSkill = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> Skills.WOODCUTTING
        BotRoutineKind.FISHING -> Skills.FISHING
        else -> null
    }
    private var stop = if (gatheringSkill == null) Stop.REST else Stop.GATHER
    private var nextAction = 8L + seed % 40
    private var restUntil = 95L + seed % 95
    private var failures = 0
    private var previousTile: Tile? = null

    fun process(gather: (Int) -> Boolean, deposit: () -> Unit) {
        val tick = bot.tickCounter
        if (tick < nextAction || bot.hasWalkSteps()) return
        nextAction = tick + 12 + seed % 4

        when (stop) {
            Stop.GATHER -> {
                if (bot.inventory.freeSlots < 4) {
                    advance(Stop.BANK)
                } else if (Utils.getDistance(bot.tile, work) > 12) {
                    if (!walkTo(work)) rest()
                } else if (gather(gatheringSkill ?: return)) {
                    failures = 0
                } else if (++failures >= 4) {
                    rest()
                }
            }
            Stop.BANK -> {
                if (Utils.getDistance(bot.tile, bank) <= 2) {
                    deposit()
                    rest()
                } else if (!walkTo(bank)) {
                    rest()
                }
            }
            Stop.REST -> {
                if (tick >= restUntil) {
                    if (gatheringSkill != null) {
                        advance(if (bot.inventory.freeSlots < 4) Stop.BANK else Stop.GATHER)
                    } else {
                        val dx = if ((tick / 100 + seed) % 2L == 0L) 3 else -3
                        val spot = home.transform(dx, seed % 5 - 2, 0)
                        walkTo(spot)
                        rest()
                    }
                }
            }
        }
    }

    fun status(): String = when (stop) {
        Stop.GATHER -> if (gatheringSkill == Skills.FISHING) "heading to the fishing spots" else "looking for trees"
        Stop.BANK -> "taking a load to the bank"
        Stop.REST -> if (gatheringSkill == null) "spending time in town" else "taking a short break"
    }

    private fun walkTo(destination: Tile): Boolean {
        val current = bot.tile
        failures = if (current == previousTile) failures + 1 else 0
        previousTile = current
        if (failures >= 4) return false
        val target = safeSimulatedPlayerTile(destination, seed, 2)
        if (target != null) bot.calcFollow(target, 32, true)
        return true
    }

    private fun advance(next: Stop) {
        stop = next
        failures = 0
        previousTile = null
    }

    private fun rest() {
        advance(Stop.REST)
        restUntil = bot.tickCounter + 70 + seed % 75
    }
}
