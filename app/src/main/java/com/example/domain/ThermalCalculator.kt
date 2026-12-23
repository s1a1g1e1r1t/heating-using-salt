package com.example.domain

import com.example.model.HeatingInput
import com.example.model.HeatingResult
import com.example.model.MaterialCompatibility
import com.example.model.MaterialStatus
import com.example.model.RecipeBreakdown
import kotlin.math.ceil
import kotlin.math.max

/**
 * Physical constants and engineering calculations for Glauber's salt
 * (Sodium sulfate decahydrate, Na₂SO₄·10H₂O) supplemental rural heating.
 */
object ThermalCalculator {

    // Core thermodynamic constants for Na₂SO₄·10H₂O
    const val MELTING_POINT_C = 32.4
    const val LATENT_HEAT_KJ_KG = 251.0           // Theoretical enthalpy of fusion (~251-254 kJ/kg)
    const val SPECIFIC_HEAT_SOLID = 1.93          // kJ/(kg·°C) below 32.4 °C
    const val SPECIFIC_HEAT_LIQUID = 3.31         // kJ/(kg·°C) above 32.4 °C
    const val DENSITY_SOLID_KG_L = 1.464          // kg/L (1464 kg/m³)
    const val DENSITY_LIQUID_KG_L = 1.330         // kg/L (1330 kg/m³) -> ~10% volume expansion
    const val ANHYDROUS_MASS_FRACTION = 0.441     // 44.1% Na₂SO₄
    const val WATER_MASS_FRACTION = 0.559         // 55.9% H₂O

    // Reference comparison constants
    const val WATER_SPECIFIC_HEAT = 4.186         // kJ/(kg·°C)
    const val WATER_DENSITY_KG_L = 1.0            // kg/L
    const val HARDWOOD_CALORIFIC_KWH_KG = 4.0     // Dry oak/hornbeam ~4.0 kWh/kg
    const val REFERENCE_CEILING_HEIGHT_M = 2.6

    fun calculate(input: HeatingInput): HeatingResult {
        val safeArea = input.roomAreaM2.coerceIn(4.0, 200.0)
        val safeHeight = input.ceilingHeightM.coerceIn(2.0, 5.0)
        val tMin = minOf(input.saltMinTempC, input.saltMaxTempC - 1.0).coerceIn(5.0, 55.0)
        val tMax = maxOf(input.saltMaxTempC, tMin + 1.0).coerceIn(10.0, 75.0)
        val durationH = input.durationHours.coerceIn(0.5, 24.0)
        val share = input.saltShareFraction.coerceIn(0.1, 1.0)
        val headspace = input.headspaceFraction.coerceIn(0.10, 0.30)

        // 1. Room heat loss power: P = S * (h / 2.6) * q * ΔT_room
        val deltaRoom = max(0.0, input.indoorTargetTempC - input.outdoorTempC)
        val heightFactor = safeHeight / REFERENCE_CEILING_HEIGHT_M
        val roomHeatLossWatts = safeArea * heightFactor * input.insulation.specificLossPerM2C * deltaRoom
        val accumulatorPowerWatts = roomHeatLossWatts * share

        // 2. Total thermal energy required for supplemental duration
        // E(kWh) = P(W) * t(h) / 1000 ; E(MJ) = E(kWh) * 3.6
        val totalEnergyKWh = (accumulatorPowerWatts * durationH) / 1000.0
        val totalEnergyMJ = totalEnergyKWh * 3.6

        // 3. Specific heat capacity of 1 kg of Glauber's salt across [tMin .. tMax]
        val effectiveLatent = LATENT_HEAT_KJ_KG * input.mixtureType.effectiveLatentFactor
        val sensibleSolid: Double
        val latent: Double
        val sensibleLiquid: Double

        when {
            tMax <= MELTING_POINT_C -> {
                sensibleSolid = SPECIFIC_HEAT_SOLID * (tMax - tMin)
                latent = 0.0
                sensibleLiquid = 0.0
            }
            tMin >= MELTING_POINT_C -> {
                sensibleSolid = 0.0
                latent = 0.0
                sensibleLiquid = SPECIFIC_HEAT_LIQUID * (tMax - tMin)
            }
            else -> {
                sensibleSolid = SPECIFIC_HEAT_SOLID * (MELTING_POINT_C - tMin)
                latent = effectiveLatent
                sensibleLiquid = SPECIFIC_HEAT_LIQUID * (tMax - MELTING_POINT_C)
            }
        }

        val specificSaltKJ = max(1.0, sensibleSolid + latent + sensibleLiquid)
        val specificSaltMJ = specificSaltKJ / 1000.0

        // 4. Required salt mass
        val requiredSaltKg = if (totalEnergyMJ <= 0.0) 0.0 else totalEnergyMJ / specificSaltMJ

        // 5. Volumes & containers (sized using liquid density + expansion headspace)
        val solidVolL = requiredSaltKg / DENSITY_SOLID_KG_L
        val liquidVolL = requiredSaltKg / DENSITY_LIQUID_KG_L
        val totalContainerVolL = liquidVolL * (1.0 + headspace)
        val usablePerContainer = input.containerOption.capacityLiters / (1.0 + headspace)
        val containerCount = if (requiredSaltKg <= 0.0) 0 else ceil(liquidVolL / usablePerContainer).toInt()
        val totalLoadedWeightKg = requiredSaltKg + containerCount * input.containerOption.emptyWeightKg

        // 6. Firewood required to charge the salt accumulator
        val firewoodKg = if (input.stoveEfficiency <= 0.0) 0.0
        else totalEnergyKWh / (HARDWOOD_CALORIFIC_KWH_KG * input.stoveEfficiency)

        // 7. Comparison with liquid water over the exact same [tMin .. tMax] swing
        val waterDeltaT = max(1.0, tMax - tMin)
        val specificWaterMJ = (WATER_SPECIFIC_HEAT * waterDeltaT) / 1000.0
        val equivalentWaterKg = if (totalEnergyMJ <= 0.0) 0.0 else totalEnergyMJ / specificWaterMJ
        val equivalentWaterLiters = equivalentWaterKg / WATER_DENSITY_KG_L
        val waterMassRatio = if (requiredSaltKg > 0.0) equivalentWaterKg / requiredSaltKg else 0.0
        val waterVolumeRatio = if (liquidVolL > 0.0) equivalentWaterLiters / liquidVolL else 0.0

        // 8. Recipe breakdown (borax nucleator + thickener computed as % of base salt mass)
        val boraxFrac = input.mixtureType.boraxPercent / 100.0
        val thickenerFrac = input.mixtureType.thickenerPercent / 100.0
        val baseSaltKg = requiredSaltKg / (1.0 + boraxFrac + thickenerFrac)
        val recipe = RecipeBreakdown(
            totalMixtureKg = requiredSaltKg,
            baseSaltKg = baseSaltKg,
            anhydrousSaltKg = baseSaltKg * ANHYDROUS_MASS_FRACTION,
            waterKg = baseSaltKg * WATER_MASS_FRACTION,
            boraxKg = baseSaltKg * boraxFrac,
            thickenerKg = baseSaltKg * thickenerFrac
        )

        return HeatingResult(
            deltaRoomC = deltaRoom,
            heightFactor = heightFactor,
            roomHeatLossWatts = roomHeatLossWatts,
            accumulatorPowerWatts = accumulatorPowerWatts,
            totalEnergyMJ = totalEnergyMJ,
            totalEnergyKWh = totalEnergyKWh,
            sensibleSolidKJPerKg = sensibleSolid,
            latentKJPerKg = latent,
            sensibleLiquidKJPerKg = sensibleLiquid,
            specificHeatSaltKJPerKg = specificSaltKJ,
            requiredSaltKg = requiredSaltKg,
            solidVolumeLiters = solidVolL,
            liquidVolumeLiters = liquidVolL,
            recommendedContainerVolumeLiters = totalContainerVolL,
            usableVolumePerContainerLiters = usablePerContainer,
            containerCount = containerCount,
            totalLoadedWeightKg = totalLoadedWeightKg,
            firewoodNeededKg = firewoodKg,
            equivalentWaterKg = equivalentWaterKg,
            equivalentWaterLiters = equivalentWaterLiters,
            waterMassRatio = waterMassRatio,
            waterVolumeRatio = waterVolumeRatio,
            recipe = recipe,
            isHeavyLoadWarning = totalLoadedWeightKg >= 150.0,
            isOverheatTempWarning = tMax >= 60.0,
            isNoPhaseChangeWarning = latent == 0.0
        )
    }

    /**
     * Enthalpy curve value relative to 10 °C baseline (used for plotting Q vs T).
     */
    fun saltEnthalpyFrom10C(tempC: Double, effectiveLatentFactor: Double = 0.90): Double {
        val base = 10.0
        val t = tempC.coerceAtLeast(base)
        val latent = LATENT_HEAT_KJ_KG * effectiveLatentFactor
        return when {
            t < MELTING_POINT_C -> SPECIFIC_HEAT_SOLID * (t - base)
            t == MELTING_POINT_C -> SPECIFIC_HEAT_SOLID * (MELTING_POINT_C - base) + latent * 0.5
            else -> SPECIFIC_HEAT_SOLID * (MELTING_POINT_C - base) + latent + SPECIFIC_HEAT_LIQUID * (t - MELTING_POINT_C)
        }
    }

    fun waterEnthalpyFrom10C(tempC: Double): Double {
        val base = 10.0
        return WATER_SPECIFIC_HEAT * (tempC.coerceAtLeast(base) - base)
    }

    val materialCompatibilityList: List<MaterialCompatibility> = listOf(
        MaterialCompatibility(
            name = "HDPE (Поліетилен високої щільності)",
            code = "Маркування 2",
            status = MaterialStatus.SAFE,
            note = "Найкращий вибір для дому: хімічно стійкий, витримує до 80 °C, не кородує і не крихкий."
        ),
        MaterialCompatibility(
            name = "PP (Поліпропілен)",
            code = "Маркування 5",
            status = MaterialStatus.SAFE,
            note = "Стійкий до сульфату натрію та температури до 100 °C. Підходить для жорстких каністр і труб."
        ),
        MaterialCompatibility(
            name = "Нержавіюча сталь AISI 304 / 316",
            code = "Метал",
            status = MaterialStatus.SAFE,
            note = "Висока теплопровідність та довговічність. Добре підходить для заводських модулів."
        ),
        MaterialCompatibility(
            name = "Скло (банки з кришками твіст-офф)",
            code = "Скло",
            status = MaterialStatus.CAUTION,
            note = "Хімічно інертне, але крихке! Кришки ржавіють від солі, є ризик бою та розливу."
        ),
        MaterialCompatibility(
            name = "PET (Звичайні пластикові пляшки)",
            code = "Маркування 1",
            status = MaterialStatus.CAUTION,
            note = "Деформуються вже при 55–60 °C і пропускають вологу з часом. Лише для тимчасових тестів <45 °C."
        ),
        MaterialCompatibility(
            name = "Чорна / оцинкована сталь",
            code = "Метал",
            status = MaterialStatus.FORBIDDEN,
            note = "Швидка електрохімічна корозія в розчині Na₂SO₄ — неминуче протікання."
        ),
        MaterialCompatibility(
            name = "Алюміній",
            code = "Метал",
            status = MaterialStatus.FORBIDDEN,
            note = "Інтенсивно руйнується сульфатом натрію особливо з добавками бури."
        )
    )
}
