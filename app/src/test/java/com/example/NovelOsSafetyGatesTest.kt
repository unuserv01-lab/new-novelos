package com.example

import com.example.data.local.NovelOsSettings
import com.example.data.local.SeedData
import com.example.data.model.ImageProviderOption
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import com.example.domain.BudgetGuard
import com.example.domain.BudgetReservation
import com.example.domain.ScriptValidator
import com.example.domain.SecretRedactor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NovelOsSafetyGatesTest {

    @Test
    fun seededRegresiAndZenoPassValidation() {
        val projects = SeedData.projects()
        val chars = SeedData.characters()

        val regProj = projects.first { it.id == SeedData.PROJ_REGRESI }
        val regCast = chars.filter { it.projectId == regProj.id }
        val regShots = SeedData.regresiPanels()
        val regLines = SeedData.regresiLines().groupBy { it.shotId }
        val regWithLines = regShots.map {
            com.example.data.local.ShotWithLines(it, regLines[it.id].orEmpty(), emptyList())
        }
        val regResult = ScriptValidator.validateEpisode(regProj, regCast, regWithLines, PipelineMode.V1_MANHWA)
        assertTrue("Regresi seed should validate cleanly: ${regResult.issues}", regResult.isValid)
        assertEquals(12, regShots.size)

        val zenoProj = projects.first { it.id == SeedData.PROJ_ZENO }
        val zenoCast = chars.filter { it.projectId == zenoProj.id }
        val zenoShots = SeedData.zenoShots()
        val zenoLines = SeedData.zenoLines().groupBy { it.shotId }
        val zenoWithLines = zenoShots.map {
            com.example.data.local.ShotWithLines(it, zenoLines[it.id].orEmpty(), emptyList())
        }
        val zenoResult = ScriptValidator.validateEpisode(zenoProj, zenoCast, zenoWithLines, PipelineMode.V2_VIDEO)
        assertTrue("Zeno seed should validate cleanly: ${zenoResult.issues}", zenoResult.isValid)
        assertEquals(6, zenoShots.size)
    }

    @Test
    fun unknownSpeakerAndLongLineFailBeforeRender() {
        val regProj = SeedData.projects().first { it.id == SeedData.PROJ_REGRESI }
        val regCast = SeedData.characters().filter { it.projectId == regProj.id }
        val shot = SeedData.regresiPanels().first()
        val badLine = com.example.data.local.ScriptLineEntity(
            id = "bad_1",
            shotId = shot.id,
            orderIndex = 1,
            kind = LineKind.DIALOGUE,
            speakerName = "UnknownStranger",
            emotionTone = "angry",
            text = "A".repeat(401),
            bubbleX = 0.5f,
            bubbleY = 0.5f
        )
        val result = ScriptValidator.validateEpisode(
            regProj,
            regCast,
            listOf(com.example.data.local.ShotWithLines(shot, listOf(badLine), emptyList())),
            PipelineMode.V1_MANHWA
        )
        assertFalse(result.isValid)
        assertTrue(result.issues.any { it.message.contains("400") })
        assertTrue(result.issues.any { it.message.contains("Unknown speaker") })
    }

    @Test
    fun budgetGuardHaltsWhenZeroCapExceeded() {
        val settings = NovelOsSettings(
            imageProvider = ImageProviderOption.GEMINI_IMAGE,
            budgetLimitUsd = 0.0
        )
        val cost = BudgetGuard.estimateImageUnitCost(settings.imageProvider)
        val res = BudgetGuard.checkAndReserve(0.0, cost, settings)
        assertTrue(res is BudgetReservation.Exceeded)
    }

    @Test
    fun secretRedactorNeverLeaksKeys() {
        val key = "AIzaSyExampleSecretKey1234567890"
        val msg = SecretRedactor.redact("Auth failed with token $key on endpoint", key)
        assertFalse(msg.contains(key))
    }
}
