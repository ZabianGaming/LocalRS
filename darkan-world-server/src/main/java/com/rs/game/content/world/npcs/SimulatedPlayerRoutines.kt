package com.rs.game.content.world.npcs

import com.rs.game.content.skills.magic.LodestoneAction
import com.rs.game.content.skills.magic.LodestoneAction.Lodestone
import com.rs.game.content.skills.woodcutting.TreeType
import com.rs.game.model.entity.player.Equipment
import com.rs.game.model.entity.player.Skills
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

internal object VarrockLogStock {
    val trees = listOf(TreeType.NORMAL, TreeType.OAK)
    val itemIds = trees.map { it.logsId.single() }.toSet()

    fun eligibleTrees(level: Int): List<TreeType> = trees.filter { it.level <= level }

    fun refillTree(level: Int, stock: (Int) -> Int): TreeType? = eligibleTrees(level)
        .map { it to stock(it.logsId.single()) }
        .filter { (_, amount) -> GatheredStallStock.isLow(amount) }
        .minByOrNull { (_, amount) -> amount }?.first
}

internal object GatheredStallStock {
    private const val TARGET = 48
    private const val LOW_STOCK = 12

    fun isLow(stock: Int): Boolean = stock <= LOW_STOCK

    fun remainingSpace(stock: Int): Int = (TARGET - stock).coerceAtLeast(0)

    fun price(basePrice: Int, stock: Int): Int {
        val premium = (basePrice.toLong() * remainingSpace(stock) + TARGET * 2) / (TARGET * 4)
        return (basePrice + premium).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }
}

private enum class BotTravelRegion(val lodestone: Lodestone, private val center: Tile, private val walkingRadius: Int) {
    VARROCK(Lodestone.VARROCK, Tile.of(3200, 3439, 0), 75),
    CATHERBY(Lodestone.CATHERBAY, Tile.of(2825, 3441, 0), 35);

    fun canWalkFrom(tile: Tile): Boolean = tile.plane == center.plane && Utils.getDistance(tile, center) <= walkingRadius
}

/** Regional schedules use bounded walk attempts and let existing skill actions finish. */
internal class BotRoutine(private val bot: SimulatedPlayerBot, private val home: Tile, private val seed: Int) {
    private enum class Stop { GATHER, BANK, REST, TO_EXCHANGE, TRADING, FROM_EXCHANGE }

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
    private val westVarrockRoute = listOf(
        Tile.of(3184, 3431, 0),
        Tile.of(3170, 3458, 0),
        Tile.of(3165, 3478, 0),
        Tile.of(3158 + seed % 15, 3484 + seed % 6, 0)
    )
    // Woodcutters come from the east bank. Fishers walk north from the Varrock lodestone.
    private val exchangeRoute = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> listOf(bank, Tile.of(3221, 3429, 0)) + westVarrockRoute
        BotRoutineKind.FISHING -> listOf(Tile.of(3210, 3415, 0)) + westVarrockRoute
        else -> emptyList()
    }
    private val interregional = bot.routineKind == BotRoutineKind.FISHING
    private val saleProducts = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> VarrockLogStock.itemIds
        BotRoutineKind.FISHING -> SimulatedPlayerStall.fishProducts
        else -> emptySet()
    }
    private var stop = if (gatheringSkill == null) Stop.REST else Stop.GATHER
    private var nextAction = 8L + seed % 40
    private var restUntil = 95L + seed % 95
    private var failures = 0
    private var previousTile: Tile? = null
    private var refillTree: TreeType? = null
    private var exchangeLeg = 0
    private var nextExchangeVisit = 150L + seed % 180

    fun process(gather: (Int, TreeType?) -> Boolean, deposit: () -> Unit, clearSurplus: () -> Unit) {
        if (exchange != null) {
            exchange.process()
            return
        }
        val tick = bot.tickCounter
        if (tick < nextAction || bot.hasWalkSteps()) return
        val movingBetweenSites = stop == Stop.TO_EXCHANGE || stop == Stop.FROM_EXCHANGE
        nextAction = tick + if (movingBetweenSites) 3 else 12 + seed % 4

        when (stop) {
            Stop.GATHER -> {
                if (bot.inventory.freeSlots < 4) clearSurplus()
                if (bot.inventory.freeSlots < 4) {
                    advance(Stop.BANK)
                } else if (exchangeVisitDue(tick)) {
                    startExchangeVisit()
                } else if (Utils.getDistance(bot.tile, work) > 12) {
                    if (!walkTo(work)) rest()
                } else if (gather(gatheringSkill ?: return, selectRefillTree())) {
                    failures = 0
                } else if (++failures >= 4) {
                    // A depleted or inaccessible stand should not halt ordinary training.
                    if (refillTree != null && gather(gatheringSkill, null)) failures = 0 else rest()
                }
            }
            Stop.BANK -> {
                if (Utils.getDistance(bot.tile, bank) <= 2) {
                    deposit()
                    if (exchangeVisitDue(tick)) {
                        startExchangeVisit(fromBank = true)
                    } else rest()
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
            Stop.TO_EXCHANGE -> {
                if ((!interregional || reachRegion(BotTravelRegion.VARROCK)) && walkExchangeLeg(1)) {
                    advance(Stop.TRADING)
                    restUntil = tick + 125 + seed % 80
                }
            }
            Stop.TRADING -> {
                if (tick >= restUntil) {
                    exchangeLeg = exchangeRoute.lastIndex - 1
                    advance(Stop.FROM_EXCHANGE)
                }
            }
            Stop.FROM_EXCHANGE -> {
                val arrived = if (interregional) {
                    reachRegion(BotTravelRegion.CATHERBY) && walkExchangeWaypoint(work)
                } else walkExchangeLeg(-1)
                if (arrived) {
                    nextExchangeVisit = tick + 500 + seed % 300
                    advance(Stop.GATHER)
                }
            }
        }
    }

    fun status(): String = exchange?.status() ?: when (stop) {
        Stop.GATHER -> when (refillTree) {
            TreeType.NORMAL -> "gathering logs to restock"
            TreeType.OAK -> "gathering oak logs to restock"
            else -> if (gatheringSkill == Skills.FISHING) "heading to the fishing spots" else "looking for trees"
        }
        Stop.BANK -> "taking a load to the bank"
        Stop.REST -> if (gatheringSkill == null) "spending time in town" else "taking a short break"
        Stop.TO_EXCHANGE -> "taking supplies to the Grand Exchange"
        Stop.TRADING -> "selling supplies at the Grand Exchange"
        Stop.FROM_EXCHANGE -> if (interregional) "returning to the Catherby fishing spots" else "walking back to the Varrock trees"
    }

    private fun exchangeVisitDue(tick: Long): Boolean = exchangeRoute.isNotEmpty() && tick >= nextExchangeVisit &&
        SimulatedPlayerActivityManager.bankedStock(bot).any { (id, amount) -> id in saleProducts && amount > 0 }

    private fun startExchangeVisit(fromBank: Boolean = false) {
        exchangeLeg = when {
            interregional && BotTravelRegion.VARROCK.canWalkFrom(bot.tile) ->
                exchangeRoute.indices.minBy { Utils.getDistance(bot.tile, exchangeRoute[it]) }
            !interregional && fromBank -> 1
            else -> 0
        }
        advance(Stop.TO_EXCHANGE)
    }

    private fun reachRegion(region: BotTravelRegion): Boolean {
        if (region.canWalkFrom(bot.tile)) return true
        if (!bot.unlockedLodestone(region.lodestone)) bot.unlockLodestone(region.lodestone, null)
        bot.actionManager.setAction(LodestoneAction(region.lodestone.tile))
        // The activity manager waits for the cast and arrival to finish. Back off if it is interrupted.
        nextAction = bot.tickCounter + 30
        return false
    }

    private fun walkExchangeLeg(direction: Int): Boolean {
        val waypoint = exchangeRoute.getOrNull(exchangeLeg) ?: return true
        if (walkExchangeWaypoint(waypoint)) exchangeLeg += direction
        return false
    }

    private fun walkExchangeWaypoint(waypoint: Tile): Boolean {
        if (bot.plane == waypoint.plane && Utils.getDistance(bot.tile, waypoint) <= 2) {
            failures = 0
            previousTile = null
            return true
        } else if (!walkTo(waypoint)) {
            // Leave time for temporary obstacles and other traffic to clear before retrying.
            nextAction = bot.tickCounter + 40 + seed % 30
            failures = 0
            previousTile = null
        }
        return false
    }

    private fun selectRefillTree(): TreeType? {
        if (bot.routineKind != BotRoutineKind.WOODCUTTING) return null
        val stock = SimulatedPlayerActivityManager.bankedStock(bot)
        val existing = refillTree
        if (existing != null && GatheredStallStock.remainingSpace(stock[existing.logsId.single()] ?: 0) > 0)
            return existing
        return VarrockLogStock.refillTree(bot.skills.getLevelForXp(Skills.WOODCUTTING)) { stock[it] ?: 0 }
            .also { refillTree = it }
    }

    private fun walkTo(destination: Tile): Boolean {
        if (bot.plane != destination.plane) return false
        val current = bot.tile
        failures = if (current == previousTile) failures + 1 else 0
        previousTile = current
        if (failures >= 4) return false
        val target = safeSimulatedPlayerTile(destination, seed + failures, 2)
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
        NORTHWEST(Tile.of(3153, 3500, 0), "the northwest trading corner"),
        NORTHEAST(Tile.of(3175, 3500, 0), "the northeast trading corner"),
        SOUTHEAST(Tile.of(3177, 3481, 0), "the southeast trading corner"),
        SOUTHWEST(Tile.of(3153, 3482, 0), "the southwest trading corner")
    }

    private val random = Random(seed)
    private val wearsDragon = bot.equipment.get(Equipment.CHEST)?.id == SimulatedPlayerOutfits.DRAGON_PLATEBODY
    private var direction = if (random.nextBoolean()) 1 else -1
    private var waypointIndex = if (wearsDragon) (-direction).mod(Waypoint.entries.size)
        else random.nextInt(Waypoint.entries.size)
    private var nextMove = if (random.nextInt(3) == 0) random.nextLong(18, 50) else random.nextLong(2, 17)
    private var stopsLeft = random.nextInt(1, 4)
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
        if (wearsDragon) {
            nextMove = tick + random.nextLong(75, 111)
        } else if (stopsLeft <= 0) {
            nextMove = tick + random.nextLong(46, 82)
        } else {
            nextMove = tick + random.nextLong(18, 35)
            return
        }
        stopsLeft = random.nextInt(1, 4)
        if (random.nextInt(3) == 0) direction = -direction
    }

    fun status(): String {
        if (destination != null) return "walking to ${Waypoint.entries[waypointIndex].description}"
        return atStop?.let { "lingering by ${it.description}" } ?: "spending time at the Exchange"
    }
}
