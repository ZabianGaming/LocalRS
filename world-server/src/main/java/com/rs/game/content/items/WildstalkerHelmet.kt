@file:JvmName("WildstalkerHelmet")

package com.rs.game.content.items

import com.rs.Settings
import com.rs.cache.loaders.animations.AnimationDefinitions
import com.rs.engine.dialogue.sendOptionsDialogue
import com.rs.engine.dialogue.startConversation
import com.rs.game.World
import com.rs.game.content.world.areas.wilderness.WildernessController
import com.rs.game.content.world.npcs.PKBotNPC
import com.rs.game.content.world.npcs.SimulatedPlayerBot
import com.rs.game.content.world.npcs.SimulatedPlayerCompanion
import com.rs.game.content.world.npcs.SimulatedPlayerMode
import com.rs.game.model.entity.Entity
import com.rs.game.model.entity.npc.NPC
import com.rs.game.model.entity.npc.NPCBodyMeshModifier
import com.rs.game.model.entity.player.Equipment
import com.rs.game.model.entity.player.Player
import com.rs.game.tasks.WorldTasks
import com.rs.lib.game.Item
import com.rs.lib.game.Tile
import com.rs.plugin.annotations.ServerStartupEvent
import com.rs.plugin.kts.onItemClick
import com.rs.plugin.kts.onNpcClick
import com.rs.utils.EconomyPrices
import com.rs.utils.Ticks
import java.util.Locale

private const val FIRST_TIER = 20801
private const val LAST_TIER = 20806
private val TIER_KILLS = intArrayOf(0, 10, 100, 500, 2000, 5000)
private val MALE_STATUE_MODELS = intArrayOf(117, 124, 129, 135, 195, 111)
private val FEMALE_STATUE_MODELS = intArrayOf(107, 119, 130, 133, 112, 110)
private const val CLAIMED = "wildstalkerHelmetClaimed"
private const val KILLS = "wildstalkerKills"
private const val DEATHS = "wildstalkerDeaths"
private const val STREAK = "wildstalkerStreak"
private const val BEST_KILL = "wildstalkerBestKill"
private const val LOOK = "wildstalkerHelmetLook"
private const val HIDE_RATIO = "wildstalkerHideRatio"
private const val HIDE_STREAK = "wildstalkerHideStreak"
private const val HIDE_BEST_KILL = "wildstalkerHideBestKill"
private const val BRAG_AGAIN = "wildstalkerBragAgain"
private const val STATUE = 3668

@ServerStartupEvent
fun mapWildstalkerHelmet() {
    onItemClick(*(FIRST_TIER..LAST_TIER).toList().toTypedArray(),
        options = arrayOf("Options", "Change-look", "Brag", "Transform")) { event ->
        val (player, helmet, option, equipped) = event
        if (equipped) {
            if (player.equipment.getItem(Equipment.HEAD) !== helmet) return@onItemClick
            when (option) {
                "Brag" -> player.bragWithHelmet(helmet)
                "Transform" -> player.transformWithHelmet(helmet)
            }
        } else {
            when (option) {
                "Options" -> player.wildstalkerOptions(event.slotId, helmet)
                "Change-look" -> player.changeWildstalkerLook(event.slotId, helmet)
            }
        }
    }
    onNpcClick(STATUE, options = arrayOf("Behold")) { event ->
        val statue = event.npc as? WildstalkerStatue ?: return@onNpcClick
        if (statue.isActive()) event.player.showWildstalkerStats(statue.wearer)
    }
}

fun Player.claimWildstalkerHelmet() {
    when {
        ownsWildstalkerHelmet() -> {
            set(CLAIMED, true)
            sendMessage("You already have a Wildstalker helmet in your inventory, equipment or bank.")
        }
        !inventory.hasFreeSlots() ->
            sendMessage("Make room in your inventory before claiming a Wildstalker helmet.")
        inventory.addItem(getI(LOOK, FIRST_TIER).coerceIn(FIRST_TIER, unlockedWildstalkerItem())) -> {
            set(CLAIMED, true)
            sendMessage("Mr. Ex gives you a Wildstalker helmet.")
        }
    }
}

internal fun Player.creditWildstalkerBotKill(deathTile: Tile) {
    if (WildernessController.isAtWild(deathTile)) creditWildstalkerKill()
}

fun Player.recordWildstalkerWildernessDeath(source: Entity?): Player? {
    if (isHeadless || !isMembersWorld() || !WildernessController.isAtWild(tile)) return null
    val opponent = mostDamageReceivedSourcePlayer?.takeUnless { it === this } ?: source
    when (opponent) {
        is SimulatedPlayerBot -> if (opponent.definition.mode != SimulatedPlayerMode.PK) return null
        is Player -> if (opponent === this || opponent.isHeadless) return null
        is PKBotNPC -> if (opponent is SimulatedPlayerCompanion) return null
        else -> return null
    }
    if (hasClaimedWildstalkerHelmet()) {
        incrementWildstalkerStat(DEATHS)
        set(STREAK, 0)
    }
    return (opponent as? Player)?.takeIf { it.creditWildstalkerKill() }
}

fun Player.recordWildstalkerLoot(loot: List<Item>) {
    if (getI(KILLS, 0) == 0) return
    val value = loot.fold(0L) { total, item ->
        val stackValue = EconomyPrices.getPrice(item.id).coerceAtLeast(0).toLong() * item.amount.coerceAtLeast(0)
        total.coerceAtMost(Long.MAX_VALUE - stackValue) + stackValue
    }
    if (value > getL(BEST_KILL, 0)) set(BEST_KILL, value)
}

fun Player.canWearWildstalkerHelmet(itemId: Int): Boolean {
    if (itemId !in FIRST_TIER..LAST_TIER || itemId <= unlockedWildstalkerItem()) return true
    sendMessage("You need ${TIER_KILLS[itemId - FIRST_TIER]} Wilderness kills to wear this tier.")
    return false
}

private fun Player.creditWildstalkerKill(): Boolean {
    if (isHeadless || !isMembersWorld() || !hasClaimedWildstalkerHelmet()) return false
    val kills = incrementWildstalkerStat(KILLS)
    incrementWildstalkerStat(STREAK)
    sendMessage("Wildstalker helmet: $kills Wilderness ${if (kills == 1) "kill" else "kills"}.")
    val tier = TIER_KILLS.indexOf(kills)
    if (tier > 0) sendMessage("Wildstalker helmet tier ${tier + 1} unlocked. Use Change-look to select it.")
    return true
}

private fun Player.incrementWildstalkerStat(key: String): Int {
    val next = getI(key, 0).coerceAtMost(Int.MAX_VALUE - 1) + 1
    set(key, next)
    return next
}

private fun Player.hasClaimedWildstalkerHelmet(): Boolean {
    if (getBool(CLAIMED)) return true
    if (!ownsWildstalkerHelmet()) return false
    set(CLAIMED, true)
    return true
}

private fun Player.unlockedWildstalkerItem(): Int =
    FIRST_TIER + TIER_KILLS.indexOfLast { it <= getI(KILLS, 0) }.coerceAtLeast(0)

private fun isMembersWorld() = Settings.getConfig().worldInfo.members()

private fun Player.changeWildstalkerLook(slot: Int, helmet: Item) {
    if (!isMembersWorld()) {
        sendMessage("You can only change your Wildstalker helmet's appearance on a members' world.")
        return
    }
    val unlocked = unlockedWildstalkerItem()
    if (unlocked == FIRST_TIER && helmet.id == FIRST_TIER) {
        sendMessage("You need 10 Wilderness kills to unlock the next helmet appearance.")
        return
    }
    sendOptionsDialogue("Choose an unlocked helmet appearance") {
        for (id in FIRST_TIER..unlocked) {
            opExec("Tier ${id - FIRST_TIER + 1}") {
                if (inventory.getItem(slot) === helmet && id <= unlockedWildstalkerItem()) {
                    inventory.replaceItem(id, 1, slot)
                    set(LOOK, id)
                }
            }
        }
    }
}

private fun Player.wildstalkerOptions(slot: Int, helmet: Item) {
    sendOptionsDialogue("Wildstalker helmet") {
        op("View Wilderness stats") {
            simple(*wildstalkerStats(onStatue = false).toTypedArray())
        }
        for ((key, label) in listOf(HIDE_RATIO to "deaths and ratio", HIDE_STREAK to "kill streak",
            HIDE_BEST_KILL to "most valuable kill")) {
            val hidden = getBool(key)
            opExec("${if (hidden) "Show" else "Hide"} $label on statue") {
                if (inventory.getItem(slot) === helmet) set(key, !hidden)
            }
        }
        op("Reset Wildstalker progress") {
            options("Reset all Wildstalker stats and tiers?") {
                opExec("Yes, reset my progress") {
                    if (inventory.getItem(slot) === helmet) {
                        listOf(KILLS, DEATHS, STREAK, BEST_KILL, LOOK).forEach(::delete)
                        inventory.replaceItem(FIRST_TIER, 1, slot)
                        sendMessage("Your Wildstalker helmet stats and tiers have been reset.")
                    }
                }
                op("Keep my progress")
            }
        }
    }
}

private fun Player.wildstalkerStats(onStatue: Boolean): List<String> = buildList {
    val kills = getI(KILLS, 0)
    val deaths = getI(DEATHS, 0)
    add("$displayName's Wilderness record")
    if (onStatue && getBool(HIDE_RATIO)) {
        add("Kills: $kills")
    } else {
        add("Kills: $kills | Deaths: $deaths")
        val ratio = if (deaths == 0) "—" else String.format(Locale.ROOT, "%.2f", kills.toDouble() / deaths)
        add("Kill/death ratio: $ratio")
    }
    if (!onStatue || !getBool(HIDE_STREAK)) add("Current kill streak: ${getI(STREAK, 0)}")
    if (!onStatue || !getBool(HIDE_BEST_KILL)) {
        val best = getL(BEST_KILL, 0)
        val value = if (best > 0) String.format(Locale.US, "%,d coins", best) else "None"
        add("Most valuable kill: $value")
    }
}

private fun Player.showWildstalkerStats(wearer: Player) {
    startConversation { simple(*wearer.wildstalkerStats(onStatue = true).toTypedArray()) }
}

private fun Player.canUseWildstalkerEmote(helmet: Item): Boolean {
    if (isDead || isLocked || appearance.isHidden || emotesManager.isAnimating) return false
    if (helmet.id in (FIRST_TIER + 1)..unlockedWildstalkerItem()) return true
    sendMessage("You need to wear an unlocked tier 2 or higher Wildstalker helmet to do that.")
    return false
}

private fun Player.bragWithHelmet(helmet: Item) {
    if (!canUseWildstalkerEmote(helmet)) return
    val tick = World.getServerTicks()
    if (tick < tempAttribs.getL(BRAG_AGAIN)) {
        sendMessage("You can only brag once every 15 seconds.")
        return
    }
    val (animation, graphic) = when (helmet.id - FIRST_TIER) {
        1, 2 -> 534 to 121
        3, 4 -> 412 to 121
        else -> 361 to 122
    }
    stopAll()
    anim(animation)
    spotAnim(graphic)
    emotesManager.setNextEmoteEnd(AnimationDefinitions.getDefs(animation).emoteGameTicks)
    tempAttribs.setL(BRAG_AGAIN, tick + Ticks.fromSeconds(15))
}

private fun Player.transformWithHelmet(helmet: Item) {
    if (!canUseWildstalkerEmote(helmet)) return
    if (inCombat()) {
        sendMessage("You can't transform while in combat.")
        return
    }
    stopAll()
    val statue = WildstalkerStatue(this, helmet)
    statue.spawn()
    if (statue.hasFinished()) return
    statue.setFaceAngle(faceAngle)
    appearance.setHidden(true)
    WorldTasks.scheduleTimer { tick ->
        if (tick < Ticks.fromSeconds(30) && statue.isActive()) {
            true
        } else {
            statue.permanentlyDelete()
            appearance.setHidden(false)
            false
        }
    }
}

private class WildstalkerStatue(val wearer: Player, private val helmet: Item) : NPC(STATUE, Tile.of(wearer.tile)) {
    init {
        setRandomWalk(false)
        setCanAggroNPCs(false)
        setPermName("${wearer.displayName}'s Wildstalker statue")
        val models = if (wearer.appearance.isMale) MALE_STATUE_MODELS else FEMALE_STATUE_MODELS
        bodyMeshModifier = NPCBodyMeshModifier(definitions).setModel(0, models[helmet.id - FIRST_TIER])
    }

    override fun canBeAttackedBy(player: Player) = false
    override fun blocksOtherNpcs() = false

    fun isActive() = !hasFinished() && !wearer.hasFinished() && !wearer.isDead &&
        wearer.tile == tile && !wearer.inCombat() && wearer.equipment.getItem(Equipment.HEAD) === helmet
}

private fun Player.ownsWildstalkerHelmet() = (FIRST_TIER..LAST_TIER).any(::containsItem)
