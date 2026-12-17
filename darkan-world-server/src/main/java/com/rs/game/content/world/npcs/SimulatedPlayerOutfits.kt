package com.rs.game.content.world.npcs

import com.rs.game.model.entity.player.Skills
import com.rs.lib.game.Item

internal object SimulatedPlayerOutfits {
    private const val MID_COMBAT_MIN = 35
    private const val VETERAN_COMBAT_MIN = 75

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
        for (id in sets[seed % sets.size]) {
            val item = Item(id)
            val definition = item.definitions
            if (definition.equipSlot < 0 || !definition.isWearItem(bot.appearance.isMale))
                continue
            val requirementsMet = definition.wearingSkillRequiriments?.all { (skill, level) ->
                skill !in 0 until Skills.SIZE || bot.skills.getLevelForXp(skill) >= level
            } ?: true
            if (requirementsMet)
                bot.equipment.setSlot(definition.equipSlot, item)
        }
    }
}
