package com.rs.game.content.quests.elderkiln

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.rs.game.model.entity.player.Controller
import com.rs.utils.json.ControllerAdapter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class HatchEggSaveTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun registerControllers() = ControllerAdapter.init()
    }

    private val gson = GsonBuilder()
        .registerTypeAdapter(Controller::class.java, ControllerAdapter())
        .create()

    @Test
    fun `hatching and dialogue checkpoints round trip without runtime state`() {
        for ((percent, followUp) in listOf(64 to false, 100 to false, 100 to true)) {
            val save = JsonParser.parseString("""
                {"type":"HatchEggController","properties":{
                    "hatchPercent":$percent,"currentSpot":2,"heatLevel":61,"followUp":$followUp
                }}
            """.trimIndent())
            val restored = gson.fromJson(save, Controller::class.java)
            assertInstanceOf(HatchEggController::class.java, restored)
            assertEquals(save, gson.toJsonTree(restored, Controller::class.java))
        }
    }

    @Test
    fun `legacy anonymous save leaves recovery to the saved instance return tile`() {
        assertNull(gson.fromJson("""{"type":"","properties":null}""", Controller::class.java))
    }

    @Test
    fun `anonymous runtime controllers are omitted from saves`() {
        val controller = object : Controller() {
            override fun start() = Unit
        }
        assertEquals("null", gson.toJson(controller, Controller::class.java))
    }
}
