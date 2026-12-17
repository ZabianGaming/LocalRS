package com.rs.game.content.world.npcs

import com.rs.game.model.entity.player.Skills
import com.rs.lib.game.Item

internal object SimulatedPlayerOutfits {
    private const val MID_COMBAT_MIN = 35
    private const val VETERAN_COMBAT_MIN = 75
    const val DRAGON_PLATEBODY = 14479

    // Existing cache items, with their equipment slots and requirements supplied by the cache.
    private val beginner = listOf(
        intArrayOf(1103, 1075, 1277, 1061),
        intArrayOf(1101, 1067, 1153, 1279, 1173),
        intArrayOf(1129, 1095, 1167, 1059, 1061),
        intArrayOf(577, 1011, 1017, 1381),
        intArrayOf(1103, 1075, 1155, 1061, 1019),
        intArrayOf(581, 1015, 579, 1061, 1027)
    )
    private val casual = listOf(
        intArrayOf(6388, 6390, 1837, 6862, 6863),
        intArrayOf(6384, 6386, 1837, 6392),
        intArrayOf(2926, 2928, 2924, 2930, 2932),
        intArrayOf(1833, 1835, 1837, 6856, 6857),
        intArrayOf(2926, 2928, 1061, 6860, 6861),
        intArrayOf(6384, 6390, 2924, 6858, 6859),
        intArrayOf(1833, 6386, 1837, 2900, 2902),
        intArrayOf(6388, 1835, 1061, 2940, 2942)
    )
    private val skilling = listOf(
        intArrayOf(1757, 6390, 1061, 2900, 1059),
        intArrayOf(1005, 1835, 1837, 6862),
        intArrayOf(2926, 2928, 2924, 2940),
        intArrayOf(1833, 6390, 1061, 6856, 1059),
        intArrayOf(6388, 6386, 1837, 2910, 2912),
        intArrayOf(6384, 6390, 2924, 2920, 2922)
    )
    private val midCombat = listOf(
        intArrayOf(1119, 1069, 1303, 1061),
        intArrayOf(1109, 1071, 1279, 1021),
        intArrayOf(1131, 1097, 1167, 1061)
    )
    private val veteran = listOf(
        intArrayOf(1127, 1079, 1333, 1029),
        intArrayOf(1109, 1071, 4587, 1031),
        intArrayOf(6322, 6324, 6326, 6328, 6330)
    )

    private val exchangeCasual = listOf(
        intArrayOf(),
        intArrayOf(4315),
        intArrayOf(7592, 7593, 7596),
        intArrayOf(4335),
        intArrayOf(),
        intArrayOf(1035, 1033),
        intArrayOf(4365),
        intArrayOf(1757, 6390, 1061),
        intArrayOf(),
        intArrayOf(4399),
        intArrayOf(1833, 1835, 1837, 6862),
        intArrayOf(6384, 6386, 1837, 6392),
        intArrayOf(577, 1011, 1017)
    )

    fun equipExchange(bots: List<SimulatedPlayerBot>) {
        val available = bots.sortedBy { it.username.hashCode() }.toMutableList()

        fun assignOne(ids: IntArray, combatRange: IntRange) {
            val bot = available.firstOrNull { candidate ->
                candidate.skills.combatLevelWithSummoning in combatRange &&
                    ids.all { canEquip(candidate, Item(it)) }
            } ?: return
            available.remove(bot)
            equipItems(bot, ids)
            bot.appearance.generateAppearanceData()
        }

        // Scarce looks stay with the same eligible characters across restarts.
        assignOne(intArrayOf(11335, DRAGON_PLATEBODY, 4087, 11732, 1187), VETERAN_COMBAT_MIN..138)
        assignOne(intArrayOf(1161, 1123, 1073, 1199), 50..85)
        assignOne(intArrayOf(1159, 1121, 1071, 1197), MID_COMBAT_MIN..65)
        assignOne(intArrayOf(1153, 1115, 1067, 1191), 3 until MID_COMBAT_MIN)
        assignOne(intArrayOf(6106, 6107, 6108, 6109, 6110, 6111), 3..138)

        available.forEachIndexed { index, bot ->
            equipItems(bot, exchangeCasual[index % exchangeCasual.size])
            bot.appearance.generateAppearanceData()
        }
    }

    fun equip(bot: SimulatedPlayerBot, seed: Int) {
        val combat = bot.skills.combatLevelWithSummoning
        val sets = when {
            combat < MID_COMBAT_MIN && seed % 3 != 0 -> beginner
            bot.routineKind == BotRoutineKind.SOCIAL -> casual
            bot.routineKind != BotRoutineKind.LOCAL -> skilling
            combat >= MID_COMBAT_MIN && bot.personality.favoriteSkill in setOf("Attack", "Strength", "Defence", "Ranged", "Magic") ->
                if (combat >= VETERAN_COMBAT_MIN) veteran else midCombat
            seed % 3 == 0 -> casual
            else -> skilling
        }
        equipItems(bot, sets[seed % sets.size])
    }

    private fun equipItems(bot: SimulatedPlayerBot, ids: IntArray) {
        for (id in ids) {
            val item = Item(id)
            if (canEquip(bot, item))
                bot.equipment.setSlot(item.definitions.equipSlot, item)
        }
    }

    private fun canEquip(bot: SimulatedPlayerBot, item: Item): Boolean {
        val definition = item.definitions
        return definition.equipSlot >= 0 && definition.isWearItem(bot.appearance.isMale) &&
            definition.wearingSkillRequiriments?.all { (skill, level) ->
                skill !in 0 until Skills.SIZE || bot.skills.getLevelForXp(skill) >= level
            } != false
    }
}
