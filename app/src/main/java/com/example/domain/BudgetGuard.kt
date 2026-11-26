package com.example.domain

import com.example.data.local.NovelOsSettings
import com.example.data.model.ImageProviderOption
import com.example.data.model.TextProviderOption
import com.example.data.model.TtsProviderOption

sealed class BudgetReservation {
    data class Approved(val reservedUsd: Double) : BudgetReservation()
    data class Exceeded(
        val estimatedUsd: Double,
        val currentSpentUsd: Double,
        val limitUsd: Double,
        val reason: String
    ) : BudgetReservation()
}

object BudgetGuard {
    fun estimateImageUnitCost(provider: ImageProviderOption): Double = when (provider) {
        ImageProviderOption.MOCK -> 0.0
        ImageProviderOption.GEMINI_IMAGE -> 0.04
        ImageProviderOption.OPENROUTER_IMAGE -> 0.05
    }

    fun estimateTextUnitCost(provider: TextProviderOption): Double = when (provider) {
        TextProviderOption.MOCK -> 0.0
        TextProviderOption.GEMINI -> 0.01
        TextProviderOption.OPENROUTER -> 0.01
    }

    fun estimateTtsUnitCost(provider: TtsProviderOption): Double = when (provider) {
        TtsProviderOption.MOCK_SILENT -> 0.0
        TtsProviderOption.EDGE_TTS -> 0.0 // 100% free, no API key
    }

    fun checkAndReserve(
        currentSpentUsd: Double,
        estimatedStepCostUsd: Double,
        settings: NovelOsSettings
    ): BudgetReservation {
        if (estimatedStepCostUsd <= 0.0) {
            return BudgetReservation.Approved(0.0)
        }
        val projected = currentSpentUsd + estimatedStepCostUsd
        return if (projected > settings.budgetLimitUsd + 1e-6) {
            BudgetReservation.Exceeded(
                estimatedUsd = estimatedStepCostUsd,
                currentSpentUsd = currentSpentUsd,
                limitUsd = settings.budgetLimitUsd,
                reason = "BudgetGuard halted execution: estimated +$${"%.2f".format(estimatedStepCostUsd)} pushes episode spend to $${"%.2f".format(projected)} (limit $${"%.2f".format(settings.budgetLimitUsd)})."
            )
        } else {
            BudgetReservation.Approved(estimatedStepCostUsd)
        }
    }
}
