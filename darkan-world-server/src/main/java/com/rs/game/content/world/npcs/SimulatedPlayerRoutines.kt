package com.rs.game.content.world.npcs

import com.rs.engine.pathfinder.routeEntityToTile
import com.rs.game.World
import com.rs.game.content.skills.fishing.FishingSpot
import com.rs.game.content.skills.magic.LodestoneAction
import com.rs.game.content.skills.magic.LodestoneAction.Lodestone
import com.rs.game.content.skills.mining.RockType
import com.rs.game.content.skills.woodcutting.TreeType
import com.rs.game.model.entity.player.Equipment
import com.rs.game.model.entity.player.Skills
import com.rs.game.model.gameobject.GameObject
import com.rs.lib.game.Tile
import com.rs.lib.util.Utils
import com.rs.net.decoders.handlers.ObjectHandler
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

internal enum class BotRoutineKind(val isSocial: Boolean = false) {
    LOCAL, SOCIAL(true), EXCHANGE(true), WOODCUTTING, FISHING, MINING;

    companion object {
        fun forBot(definition: SimulatedPlayerDefinition, seed: Int): BotRoutineKind {
            if (definition.mode == SimulatedPlayerMode.PK || definition.plane != 0)
                return LOCAL
            return when (definition.location.lowercase(Locale.ROOT)) {
                "lumbridge" -> if (seed % 3 == 0) FISHING else SOCIAL
                "grand exchange" -> EXCHANGE
                // Miners come from the social third, so existing woodcutters keep their stalls.
                "varrock" -> if (seed % 3 != 0) WOODCUTTING else if (seed % 2 == 0) MINING else SOCIAL
                "catherby" -> if (seed % 5 == 0) SOCIAL else FISHING
                else -> LOCAL
            }
        }
    }
}

internal object WoodcuttingStock {
    private val trees = WoodcuttingSite.entries.flatMap { it.trees }.distinct()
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

private enum class BotTravelRegion(
    val lodestone: Lodestone, private val center: Tile, private val walkingRadius: Int, val approach: Tile? = null
) {
    // Covers both Varrock banks, both mines and the Grand Exchange.
    VARROCK(Lodestone.VARROCK, Tile.of(3220, 3425, 0), 105),
    LUMBRIDGE(Lodestone.LUMBRIDGE, Tile.of(3225, 3200, 0), 60),
    CATHERBY(Lodestone.CATHERBAY, Tile.of(2825, 3441, 0), 35),
    DRAYNOR(Lodestone.DRAYNOR_VILLAGE, Tile.of(3099, 3266, 0), 42, Tile.of(3099, 3270, 0)),
    SEERS(Lodestone.SEERS_VILLAGE, Tile.of(2710, 3490, 0), 40);

    /** Upper floors count as part of the region. The routine takes the stairs between them. */
    fun canWalkFrom(tile: Tile): Boolean = Utils.getDistance(Tile.of(tile.x, tile.y, center.plane), center) <= walkingRadius
}

/** Fishing spots with the methods a fisher uses there. Sites that share a stock also share a bank. */
internal enum class FishingSite(val stock: FishStock, val work: Tile, val methods: Set<FishingSpot>) {
    CATHERBY(FishStock.CATHERBY, Tile.of(2839, 3431, 0), FishStock.CATHERBY.methods),
    LUMBRIDGE_RIVER(FishStock.LUMBRIDGE, Tile.of(3234, 3244, 0), setOf(FishingSpot.FLY_FISHING, FishingSpot.PIKE)),
    LUMBRIDGE_SWAMP(FishStock.LUMBRIDGE, Tile.of(3242, 3152, 0), setOf(FishingSpot.SHRIMP, FishingSpot.SEA_BAIT));

    fun unlocked(level: Int): Boolean = methods.any { it.level <= level }

    companion object {
        fun sites(stock: FishStock): List<FishingSite> = entries.filter { it.stock === stock }

        /** The site whose methods can refill the lowest eligible stock, or null when nothing is low. */
        fun refillSite(stock: FishStock, level: Int, amount: (Int) -> Int): FishingSite? = sites(stock)
            .mapNotNull { site -> site.methods.mapNotNull { stock.lowestStock(it, level, amount) }.minOrNull()?.let { site to it } }
            .minByOrNull { it.second }?.first
    }
}

/** Castle staircases keep the same footprint on every floor, so one tile list serves each level. */
private val lumbridgeCastleStairs = listOf(Tile.of(3204, 3207, 0), Tile.of(3204, 3229, 0))
private val lumbridgeCastleBank = Tile.of(3208, 3220, 2)

private val varrockEastBank = Tile.of(3253, 3420, 0)
private val varrockWestBank = Tile.of(3185, 3438, 0)
private val varrockSouthCrossing = Tile.of(3214, 3388, 0)

/** Varrock mines. Tin and iron are found at both, so a miner can move when one mine is worked out. */
internal enum class MiningSite(val work: Tile, vararg rockTypes: RockType) {
    VARROCK_EAST(Tile.of(3286, 3366, 0), RockType.COPPER, RockType.TIN, RockType.IRON),
    VARROCK_WEST(Tile.of(3180, 3371, 0), RockType.CLAY, RockType.TIN, RockType.IRON, RockType.SILVER);

    val rocks = rockTypes.toList()
    val bank: Tile get() = if (this == VARROCK_EAST) varrockEastBank else varrockWestBank

    companion object {
        /** The home mine when it has the ore, otherwise another mine that does. */
        fun forRock(rock: RockType, home: MiningSite, avoid: MiningSite? = null): MiningSite? =
            listOf(home, *entries.toTypedArray()).distinct().firstOrNull { it != avoid && rock in it.rocks }
    }
}

private enum class WoodcuttingSite(val region: BotTravelRegion, val work: Tile, val bank: Tile, vararg treeTypes: TreeType) {
    VARROCK(BotTravelRegion.VARROCK, Tile.of(3274, 3416, 0), varrockEastBank, TreeType.NORMAL, TreeType.OAK),
    VARROCK_WEST(BotTravelRegion.VARROCK, Tile.of(3166, 3418, 0), varrockWestBank, TreeType.NORMAL, TreeType.OAK),
    DRAYNOR(BotTravelRegion.DRAYNOR, Tile.of(3087, 3235, 0), Tile.of(3091, 3243, 0), TreeType.WILLOW),
    SEERS(BotTravelRegion.SEERS, Tile.of(2724, 3502, 0), Tile.of(2725, 3491, 0), TreeType.MAPLE);

    val trees = treeTypes.toList()

    companion object {
        fun forTree(tree: TreeType, home: WoodcuttingSite): WoodcuttingSite =
            if (tree in home.trees) home else entries.first { tree in it.trees }
    }
}

/** Regional schedules use bounded walk attempts and let existing skill actions finish. */
internal class BotRoutine(private val bot: SimulatedPlayerBot, private val home: Tile, private val seed: Int) {
    private enum class Stop { GATHER, BANK, REST, TO_EXCHANGE, TRADING, FROM_EXCHANGE }

    private val exchange = if (bot.routineKind == BotRoutineKind.EXCHANGE) ExchangeWalk(bot, seed) else null

    // Varrock gatherers split between the east and west sides of the city.
    private val westSide = (seed / 7) % 2 == 1
    private val homeWoodcuttingSite = if (westSide) WoodcuttingSite.VARROCK_WEST else WoodcuttingSite.VARROCK
    private var woodcuttingSite = homeWoodcuttingSite
    private val homeMiningSite = if (westSide) MiningSite.VARROCK_WEST else MiningSite.VARROCK_EAST
    internal var miningSite = homeMiningSite
        private set
    private var refillRock: RockType? = null
    private var depletedMine: MiningSite? = null
    /** The ores this miner looks for at the current mine. */
    internal val miningRocks: List<RockType> get() = refillRock?.takeIf { it in miningSite.rocks }?.let(::listOf) ?: miningSite.rocks
    internal var fishingSite = bot.fishStock?.let { FishingSite.sites(it).first() } ?: FishingSite.CATHERBY
        private set
    private val inLumbridge: Boolean get() = fishingSite.stock === FishStock.LUMBRIDGE
    private val work: Tile get() = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> woodcuttingSite.work
        BotRoutineKind.FISHING -> fishingSite.work
        BotRoutineKind.MINING -> miningSite.work
        else -> home
    }
    private val bank: Tile get() = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> woodcuttingSite.bank
        BotRoutineKind.FISHING -> if (inLumbridge) lumbridgeCastleBank else Tile.of(2809, 3441, 0)
        BotRoutineKind.MINING -> miningSite.bank
        else -> home
    }
    private val stairs: List<Tile> get() = if (bot.routineKind == BotRoutineKind.FISHING && inLumbridge) lumbridgeCastleStairs else emptyList()
    private val gatheringSkill = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> Skills.WOODCUTTING
        BotRoutineKind.FISHING -> Skills.FISHING
        BotRoutineKind.MINING -> Skills.MINING
        else -> null
    }
    private val westVarrockRoute = listOf(
        Tile.of(3184, 3431, 0),
        Tile.of(3170, 3458, 0),
        Tile.of(3165, 3478, 0),
        Tile.of(3158 + seed % 15, 3484 + seed % 6, 0)
    )
    private val eastVarrockExchangeRoute = listOf(varrockEastBank, Tile.of(3221, 3429, 0)) + westVarrockRoute
    private val westVarrockExchangeRoute = listOf(varrockWestBank) + westVarrockRoute
    /** Walking routes start at the bank used by the current site, so a return trip ends there. */
    private val varrockExchangeRoute: List<Tile> get() =
        if (bank == varrockWestBank) westVarrockExchangeRoute else eastVarrockExchangeRoute
    private val lodestoneExchangeRoute = listOf(Tile.of(3210, 3415, 0)) + westVarrockRoute
    private val workRegion: BotTravelRegion? get() = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> woodcuttingSite.region
        BotRoutineKind.FISHING -> if (inLumbridge) BotTravelRegion.LUMBRIDGE else BotTravelRegion.CATHERBY
        BotRoutineKind.MINING -> BotTravelRegion.VARROCK
        else -> null
    }
    private var exchangeRoute = emptyList<Tile>()
    private val saleProducts = when (bot.routineKind) {
        BotRoutineKind.WOODCUTTING -> WoodcuttingStock.itemIds
        BotRoutineKind.FISHING -> SimulatedPlayerStall.fishProducts
        BotRoutineKind.MINING -> MiningStock.itemIds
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
    private var climbAttempts = 0
    private var nextEscape = 0L

    fun process(gather: (Int, List<TreeType>) -> Boolean, deposit: () -> Unit, clearSurplus: () -> Unit) {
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
                    // Bank a partly filled load first, so it is for sale during the visit.
                    if (saleProducts.any { bot.inventory.containsItem(it) }) advance(Stop.BANK) else startExchangeVisit()
                } else if (!chooseGatheringSite() || !reachWorkRegion() || !reachPlane(work.plane)) {
                    return
                } else if (!atWorkSite()) {
                    if (!walkTo(siteApproach(work))) escapeOrRest()
                } else if (gather(gatheringSkill ?: return, refillTree?.let(::listOf) ?: woodcuttingSite.trees)) {
                    failures = 0
                } else if (++failures >= 4) {
                    // A depleted or inaccessible stand should not halt ordinary training.
                    if (bot.routineKind == BotRoutineKind.MINING) {
                        if (!moveToAnotherMine()) rest()
                        failures = 0
                    } else if (refillTree != null && woodcuttingSite.trees.size > 1 && gather(gatheringSkill, woodcuttingSite.trees))
                        failures = 0
                    else rest()
                }
            }
            Stop.BANK -> {
                if (!reachWorkRegion() || !reachPlane(bank.plane)) return
                if (Utils.getDistance(bot.tile, bank) <= 2) {
                    val restocked = refillTree?.logsId?.single()
                    val before = restocked?.let { bot.bank.getItem(it)?.amount } ?: 0
                    deposit()
                    depletedMine = null
                    val remoteRestock = workRegion != BotTravelRegion.VARROCK && restocked != null &&
                        (bot.bank.getItem(restocked)?.amount ?: 0) > before
                    if (remoteRestock || exchangeVisitDue(tick)) startExchangeVisit() else rest()
                } else if (!walkTo(siteApproach(bank))) {
                    escapeOrRest()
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
                if (reachRegion(BotTravelRegion.VARROCK) && walkExchangeLeg(1)) {
                    advance(Stop.TRADING)
                    restUntil = tick + 125 + seed % 80
                }
            }
            Stop.TRADING -> {
                if (tick >= restUntil) {
                    if (bot.routineKind == BotRoutineKind.WOODCUTTING) {
                        refillTree = null
                        selectRefillTree()?.let { woodcuttingSite = WoodcuttingSite.forTree(it, homeWoodcuttingSite) }
                    }
                    if (bot.routineKind == BotRoutineKind.MINING) {
                        refillRock = null
                        selectRefillRock()?.let { rock -> MiningSite.forRock(rock, homeMiningSite)?.let { miningSite = it } }
                    }
                    exchangeRoute = varrockExchangeRoute
                    exchangeLeg = exchangeRoute.lastIndex - 1
                    advance(Stop.FROM_EXCHANGE)
                }
            }
            Stop.FROM_EXCHANGE -> {
                val arrived = if (workRegion != BotTravelRegion.VARROCK) {
                    reachWorkRegion() && walkExchangeWaypoint(siteApproach(work)) && Utils.getDistance(bot.tile, work) <= 2
                } else walkExchangeLeg(-1)
                if (arrived) {
                    nextExchangeVisit = tick + 500 + seed % 300
                    advance(Stop.GATHER)
                }
            }
        }
    }

    fun status(): String = exchange?.status() ?: when (stop) {
        Stop.GATHER -> if (gatheringSkill == Skills.MINING) {
            val mine = if (miningSite == MiningSite.VARROCK_EAST) "Varrock East mine" else "Varrock West mine"
            refillRock?.let { "mining ${it.name.lowercase()} to restock at the $mine" } ?: "mining at the $mine"
        } else when (refillTree) {
            TreeType.NORMAL -> "gathering logs to restock${varrockSide()}"
            TreeType.OAK -> "gathering oak logs to restock${varrockSide()}"
        TreeType.WILLOW -> "gathering willow logs in Draynor"
        TreeType.MAPLE -> "gathering maple logs in Seers' Village"
            else -> when {
                gatheringSkill != Skills.FISHING -> "looking for trees"
                bot.plane != work.plane -> "heading down from the Lumbridge Castle bank"
                fishingSite == FishingSite.LUMBRIDGE_RIVER -> "fishing in the River Lum"
                fishingSite == FishingSite.LUMBRIDGE_SWAMP -> "fishing in Lumbridge Swamp"
                else -> "heading to the fishing spots"
            }
        }
        Stop.BANK -> if (stairs.isNotEmpty()) "taking a catch to the Lumbridge Castle bank" else "taking a load to the bank"
        Stop.REST -> if (gatheringSkill == null) "spending time in town" else "taking a short break"
        Stop.TO_EXCHANGE -> "taking supplies to the Grand Exchange"
        Stop.TRADING -> "selling supplies at the Grand Exchange"
        Stop.FROM_EXCHANGE -> when (workRegion) {
            BotTravelRegion.CATHERBY -> "returning to the Catherby fishing spots"
            BotTravelRegion.LUMBRIDGE -> "returning to the Lumbridge fishing spots"
            BotTravelRegion.DRAYNOR -> "heading to the Draynor willows"
            BotTravelRegion.SEERS -> "heading to the Seers' Village maples"
            else -> when (bot.routineKind) {
                BotRoutineKind.MINING -> "walking back to the Varrock ${if (miningSite == MiningSite.VARROCK_EAST) "East" else "West"} mine"
                else -> "walking back to the Varrock trees"
            }
        }
    }

    private fun exchangeVisitDue(tick: Long): Boolean = saleProducts.isNotEmpty() && tick >= nextExchangeVisit &&
        SimulatedPlayerActivityManager.bankedStock(bot).any { (id, amount) -> id in saleProducts && amount > 0 }

    private fun startExchangeVisit() {
        exchangeRoute = if (workRegion == BotTravelRegion.VARROCK) varrockExchangeRoute else lodestoneExchangeRoute
        exchangeLeg = if (BotTravelRegion.VARROCK.canWalkFrom(bot.tile))
            exchangeRoute.indices.minBy { Utils.getDistance(bot.tile, exchangeRoute[it]) } else 0
        advance(Stop.TO_EXCHANGE)
    }

    /** A site behind a wall is only reached once the walk around it is short. */
    private fun atWorkSite(): Boolean {
        if (bot.plane != work.plane || Utils.getDistance(bot.tile, work) > 12) return false
        val route = routeEntityToTile(bot, work)
        if (!route.success) return false
        var steps = 0
        var x = bot.x
        var y = bot.y
        for (corner in route.coords) {
            steps += maxOf(abs(corner.x - x), abs(corner.y - y))
            x = corner.x
            y = corner.y
        }
        return steps <= 20
    }

    /** Uses the home teleport when the bot is walled in, instead of retrying the same walk forever. */
    private fun escapeOrRest() {
        val region = workRegion
        val tick = bot.tickCounter
        if (region == null || tick < nextEscape) {
            rest()
            return
        }
        nextEscape = tick + 500
        failures = 0
        previousTile = null
        castLodestone(region)
    }

    private fun reachWorkRegion(): Boolean = workRegion?.let(::reachRegion) ?: true

    private fun siteApproach(destination: Tile): Tile {
        // A walk between the two mines is too long for one path search, so it passes south of the city.
        val crossesVarrock = bot.routineKind == BotRoutineKind.MINING &&
            (bot.x - varrockSouthCrossing.x) * (destination.x - varrockSouthCrossing.x) < 0 &&
            Utils.getDistance(bot.tile, varrockSouthCrossing) > 6
        if (crossesVarrock && Utils.getDistance(bot.tile, destination) > 60) return varrockSouthCrossing
        return workRegion?.approach?.takeIf { Utils.getDistance(bot.tile, destination) > 50 } ?: destination
    }

    private fun varrockSide(): String = when (woodcuttingSite) {
        WoodcuttingSite.VARROCK -> " east of Varrock"
        WoodcuttingSite.VARROCK_WEST -> " west of Varrock"
        else -> ""
    }

    private fun selectRefillRock(): RockType? {
        val stock = SimulatedPlayerActivityManager.bankedStock(bot)
        refillRock?.let { if (GatheredStallStock.remainingSpace(stock[it.oreId] ?: 0) > 0) return it }
        return MiningStock.refillRock(bot.skills.getLevelForXp(Skills.MINING)) { stock[it] ?: 0 }.also { refillRock = it }
    }

    /** Both mines bank in Varrock, so a miner can change mines without banking first. */
    private fun chooseMiningSite() {
        val rock = selectRefillRock() ?: return
        if (rock !in miningSite.rocks || miningSite == depletedMine)
            MiningSite.forRock(rock, homeMiningSite, depletedMine)?.let { miningSite = it }
    }

    /** Moves to another mine that has the ore being restocked when the current rocks are worked out. */
    private fun moveToAnotherMine(): Boolean {
        val rock = refillRock ?: miningSite.rocks.first()
        val next = MiningSite.forRock(rock, homeMiningSite, avoid = miningSite) ?: return false
        depletedMine = miningSite
        miningSite = next
        return true
    }

    private fun chooseGatheringSite(): Boolean {
        if (bot.routineKind == BotRoutineKind.MINING) {
            chooseMiningSite()
            return true
        }
        if (bot.routineKind == BotRoutineKind.FISHING) {
            chooseFishingSite()
            return true
        }
        val tree = selectRefillTree() ?: return true
        val site = WoodcuttingSite.forTree(tree, homeWoodcuttingSite)
        if (woodcuttingSite != site && woodcuttingSite.trees.any { kind ->
                val id = kind.logsId.single()
                bot.inventory.containsItem(id) && GatheredStallStock.remainingSpace(bot.bank.getItem(id)?.amount ?: 0) > 0
            }) {
            advance(Stop.BANK)
            return false
        }
        woodcuttingSite = site
        return true
    }

    /** Sites that share a bank need no bank trip when the fisher moves between them. */
    private fun chooseFishingSite() {
        val stock = bot.fishStock ?: return
        val level = bot.skills.getLevelForXp(Skills.FISHING)
        val banked = SimulatedPlayerActivityManager.bankedStock(bot)
        fishingSite = FishingSite.refillSite(stock, level) { banked[it] ?: 0 }
            ?: fishingSite.takeIf { it.unlocked(level) }
            ?: FishingSite.sites(stock).firstOrNull { it.unlocked(level) }
            ?: fishingSite
    }

    /** Climbs one floor at a time with the staircase's own handler, trying the other staircase if one is unreachable. */
    private fun reachPlane(plane: Int): Boolean {
        if (bot.plane == plane || stairs.isEmpty()) {
            climbAttempts = 0
            return bot.plane == plane
        }
        if (climbAttempts >= stairs.size * 2) {
            climbAttempts = 0
            rest()
            return false
        }
        val option = if (plane > bot.plane) "Climb-up" else "Climb-down"
        val preferred = stairs.indices.minBy { Utils.getDistance(Tile.of(bot.x, bot.y, 0), stairs[it]) }
        val base = stairs[(preferred + climbAttempts / 2) % stairs.size]
        val tile = Tile.of(base.x, base.y, bot.plane)
        climbAttempts++
        val staircase = World.getAllObjectsInChunkRange(tile.chunkId, 1).firstOrNull {
            it.tile == tile &&
                it.definitions.options?.any { name -> name.equals(option, ignoreCase = true) } == true
        } ?: return false
        useObjectOption(staircase, option)
        nextAction = bot.tickCounter + 4
        return false
    }

    private fun useObjectOption(obj: GameObject, option: String) {
        when (obj.definitions.options.orEmpty().indexOfFirst { it?.equals(option, ignoreCase = true) == true }) {
            0 -> ObjectHandler.handleOption1(bot, obj)
            1 -> ObjectHandler.handleOption2(bot, obj)
            2 -> ObjectHandler.handleOption3(bot, obj)
            3 -> ObjectHandler.handleOption4(bot, obj)
            4 -> ObjectHandler.handleOption5(bot, obj)
        }
    }

    private fun reachRegion(region: BotTravelRegion): Boolean {
        if (region.canWalkFrom(bot.tile)) return true
        castLodestone(region)
        return false
    }

    private fun castLodestone(region: BotTravelRegion) {
        if (!bot.unlockedLodestone(region.lodestone)) bot.unlockLodestone(region.lodestone, null)
        bot.actionManager.setAction(LodestoneAction(region.lodestone.tile))
        // The activity manager waits for the cast and arrival to finish. Back off if it is interrupted.
        nextAction = bot.tickCounter + 30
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
        return WoodcuttingStock.refillTree(bot.skills.getLevelForXp(Skills.WOODCUTTING)) { stock[it] ?: 0 }
            .also { refillTree = it }
    }

    private fun walkTo(destination: Tile): Boolean {
        if (bot.plane != destination.plane) return false
        val current = bot.tile
        failures = if (current == previousTile) failures + 1 else 0
        previousTile = current
        if (failures >= 4) return false
        val target = safeSimulatedPlayerTile(destination, seed + failures, 2)
        if (target != null) bot.walkLongRoute(target)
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
