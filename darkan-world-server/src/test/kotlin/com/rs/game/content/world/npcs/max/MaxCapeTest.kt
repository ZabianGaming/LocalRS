package com.rs.game.content.world.npcs.max

import com.rs.game.model.entity.player.Skills
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MaxCapeTest {
    @Test
    fun `cape requires base level 99 in every skill including dungeoneering`() {
        val skills = Skills()
        for (skill in Skills.SKILL_NAME.indices) {
            skills.setXp(skill, Skills.getXPForLevel(99).toDouble())
        }

        assertTrue(skills.isMaxed(false, false))
        assertFalse(skills.isMaxed(true, false)) // Completionist cape still requires 120 Dungeoneering.

        for (skill in Skills.SKILL_NAME.indices) {
            skills.setXp(skill, Skills.getXPForLevel(99).toDouble() - 1)
            skills.set(skill, 99)
            assertFalse(skills.isMaxed(false, false), "A boosted level must not qualify for skill $skill")
            skills.setXp(skill, Skills.getXPForLevel(99).toDouble())
        }
        assertTrue(skills.isMaxed(false, false))
        assertEquals(2_475_000, MaxD.CAPE_PRICE)
    }
}
