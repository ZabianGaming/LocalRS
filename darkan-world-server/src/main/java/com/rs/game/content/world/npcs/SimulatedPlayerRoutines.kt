package com.rs.game.content.world.npcs

import com.rs.game.model.entity.player.Skills
import com.rs.game.model.entity.player.Equipment
import com.rs.lib.game.Tile
import com.rs.lib.util.Utils
import java.util.Locale
import kotlin.random.Random

internal enum class BotRoutineKind(val isSocial: Boolean = false) {
    LOCAL, SOCIAL(true), EXCHANGE(true), WOODCUTTING, FISHING;

    companion object {
        fun forBot(definition: SimulatedPlayerDefinition, seed: Int): BotRoutineKind {
            if (definition.mode == SimulatedPlayerMode.PK || definition.plane != 0)
                return LOCAL
            return when (definition.location.lowercase(Locale.ROOT)) {
                "lumbridge" -> SOCIAL
                "grand exchange" -> EXCHANGE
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

    private val exchange = if (bot.routineKind == BotRoutineKind.EXCHANGE) ExchangeWalk(bot, seed) else null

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
        if (exchange != null) {
            exchange.process()
            return
        }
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

    fun status(): String = exchange?.status() ?: when (stop) {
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

private class ExchangeWalk(private val bot: SimulatedPlayerBot, private val seed: Int) {
    private enum class Waypoint(val tile: Tile, val description: String) {
        COUNTERS(Tile.of(3164, 3487, 0), "the Exchange counters"),
        NORTH(Tile.of(3164, 3496, 0), "the north walkway"),
        EAST(Tile.of(3174, 3487, 0), "the east plaza"),
        SOUTH(Tile.of(3164, 3476, 0), "the south entrance"),
        WEST(Tile.of(3154, 3487, 0), "the west walkway")
    }

    private val random = Random(seed)
    private val wearsDragon = bot.equipment.get(Equipment.CHEST)?.id == SimulatedPlayerOutfits.DRAGON_PLATEBODY
    private var direction = if (random.nextBoolean()) 1 else -1
    private var waypointIndex = if (wearsDragon) (-direction).mod(Waypoint.entries.size)
        else random.nextInt(Waypoint.entries.size)
    private var nextMove = if (random.nextInt(3) == 0) random.nextLong(18, 50) else random.nextLong(2, 17)
    private var stopsLeft = random.nextInt(2, 5)
    private var destination: Tile? = null
    private var legStart: Tile? = null
    private var atStop: Waypoint? = null

    fun process() {
        val tick = bot.tickCounter
        if (tick < nextMove || bot.hasWalkSteps()) return

        val target = destination
        if (target != null) {
            if (Utils.getDistance(bot.tile, target) <= 1) {
                arrive(tick)
                return
            }
            if (bot.tile != legStart && queueWalk(target)) return
            // A blocked or truncated route made no progress. Try a different stop now.
            destination = null
        }

        waypointIndex = (waypointIndex + direction).mod(Waypoint.entries.size)
        val waypoint = Waypoint.entries[waypointIndex]
        val approach = waypoint.tile.transform(random.nextInt(-2, 3), random.nextInt(-2, 3), 0)
        val candidate = safeSimulatedPlayerTile(approach, seed, maxRadius = 2)
        if (candidate != null && Utils.getDistance(bot.tile, candidate) > 2 && queueWalk(candidate)) {
            destination = candidate
            atStop = null
        } else {
            nextMove = tick + 2
        }
    }

    private fun queueWalk(target: Tile): Boolean {
        legStart = bot.tile
        return bot.calcFollow(target, 24, true) && bot.hasWalkSteps()
    }

    private fun arrive(tick: Long) {
        destination = null
        val waypoint = Waypoint.entries[waypointIndex]
        atStop = waypoint
        stopsLeft--
        if (wearsDragon && waypoint == Waypoint.COUNTERS) {
            nextMove = tick + random.nextLong(45, 75)
        } else if (stopsLeft <= 0) {
            nextMove = tick + random.nextLong(22, 52)
        } else {
            nextMove = tick + random.nextLong(4, 12)
            return
        }
        stopsLeft = random.nextInt(2, 5)
        if (random.nextInt(3) == 0) direction = -direction
    }

    fun status(): String {
        if (destination != null) return "walking to ${Waypoint.entries[waypointIndex].description}"
        return atStop?.let { "lingering by ${it.description}" } ?: "spending time at the Exchange"
    }
}
