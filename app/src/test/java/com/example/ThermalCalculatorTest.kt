package com.example

import com.example.domain.ThermalCalculator
import com.example.model.ContainerOption
import com.example.model.HeatingInput
import com.example.model.InsulationLevel
import com.example.model.SaltMixtureType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThermalCalculatorTest {

    @Test
    fun phaseChangeWindowMatchesExpectedSpecificHeat() {
        val input = HeatingInput(
            roomAreaM2 = 24.0,
            ceilingHeightM = 2.6,
            insulation = InsulationLevel.MODERATE,
            outdoorTempC = -8.0,
            indoorTargetTempC = 20.0,
            durationHours = 6.0,
            saltShareFraction = 0.40,
            saltMinTempC = 20.0,
            saltMaxTempC = 40.0,
            mixtureType = SaltMixtureType.PURE_LAB,
            containerOption = ContainerOption.HDPE_5L,
            headspaceFraction = 0.20
        )
        val result = ThermalCalculator.calculate(input)

        // Expected pure Na2SO4·10H2O over 20 -> 40 °C:
        // 1.93*(32.4-20) + 251 + 3.31*(40-32.4) = 23.932 + 251 + 25.156 = 300.088 kJ/kg
        assertEquals(300.088, result.specificHeatSaltKJPerKg, 0.05)
        assertTrue("Salt should store significantly more heat than water", result.waterMassRatio > 3.5)
        assertFalse(result.isNoPhaseChangeWarning)
        assertFalse(result.isOverheatTempWarning)
    }

    @Test
    fun warningsTriggerWhenOverheatingOrNoPhaseChange() {
        val overheat = ThermalCalculator.calculate(
            HeatingInput(saltMinTempC = 35.0, saltMaxTempC = 64.0)
        )
        assertTrue(overheat.isOverheatTempWarning)
        assertTrue(overheat.isNoPhaseChangeWarning)
        assertEquals(0.0, overheat.latentKJPerKg, 0.001)
    }

    @Test
    fun recipeMassBalancesWithAnhydrousWaterAndAdditives() {
        val input = HeatingInput(
            roomAreaM2 = 20.0,
            durationHours = 6.0,
            mixtureType = SaltMixtureType.TECHNICAL_STABILIZED
        )
        val result = ThermalCalculator.calculate(input)
        val rec = result.recipe

        assertEquals(rec.baseSaltKg, rec.anhydrousSaltKg + rec.waterKg, 0.001)
        assertEquals(rec.totalMixtureKg, rec.baseSaltKg + rec.boraxKg + rec.thickenerKg, 0.001)
        assertTrue(result.recommendedContainerVolumeLiters > result.liquidVolumeLiters * 1.19)
    }
}
