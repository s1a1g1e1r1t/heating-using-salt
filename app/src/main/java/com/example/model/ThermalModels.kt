package com.example.model

enum class InsulationLevel(
    val label: String,
    val description: String,
    /** Specific heat loss coefficient in W/(m²·°C) for ~2.6 m ceiling height */
    val specificLossPerM2C: Double
) {
    OLD_UNINSULATED(
        label = "Стара хата",
        description = "Цегла/глина без утеплення, старі вікна",
        specificLossPerM2C = 2.6
    ),
    MODERATE(
        label = "Середнє утеплення",
        description = "Мінвата 5 см або утеплена стіна, склопакети",
        specificLossPerM2C = 1.6
    ),
    WELL_INSULATED(
        label = "Добре утеплений",
        description = "Утеплення 10+ см, теплі вікна та горище",
        specificLossPerM2C = 1.0
    )
}

enum class SaltMixtureType(
    val label: String,
    val shortLabel: String,
    val description: String,
    /** Effective latent heat factor accounting for nucleator (borax) and thickener */
    val effectiveLatentFactor: Double,
    val boraxPercent: Double,
    val thickenerPercent: Double
) {
    TECHNICAL_STABILIZED(
        label = "Технічна суміш (рекомендовано)",
        shortLabel = "З бурою",
        description = "Глауберова сіль + 3.5% бури + 1.5% загусника (стабільні цикли)",
        effectiveLatentFactor = 0.90,
        boraxPercent = 3.5,
        thickenerPercent = 1.5
    ),
    PURE_LAB(
        label = "Чиста сіль (теоретична)",
        shortLabel = "Чиста",
        description = "100% Na₂SO₄·10H₂O без добавок (схильна до переохолодження)",
        effectiveLatentFactor = 1.0,
        boraxPercent = 0.0,
        thickenerPercent = 0.0
    )
}

enum class ContainerOption(
    val label: String,
    val materialLabel: String,
    val capacityLiters: Double,
    val emptyWeightKg: Double,
    val isRecommended: Boolean
) {
    HDPE_2L(
        label = "2 л HDPE",
        materialLabel = "Поліетилен (маркування 2)",
        capacityLiters = 2.0,
        emptyWeightKg = 0.08,
        isRecommended = true
    ),
    HDPE_5L(
        label = "5 л HDPE",
        materialLabel = "Каністра HDPE (маркування 2)",
        capacityLiters = 5.0,
        emptyWeightKg = 0.22,
        isRecommended = true
    ),
    HDPE_10L(
        label = "10 л HDPE",
        materialLabel = "Велика каністра HDPE (2)",
        capacityLiters = 10.0,
        emptyWeightKg = 0.48,
        isRecommended = true
    ),
    STAINLESS_1_5L(
        label = "1.5 л нерж.",
        materialLabel = "Нержавіюча сталь AISI 304",
        capacityLiters = 1.5,
        emptyWeightKg = 0.35,
        isRecommended = true
    )
}

enum class RecipeSource(val label: String) {
    DECAHYDRATE("Готова сіль (Na₂SO₄·10H₂O)"),
    ANHYDROUS("Безводний сульфат + вода")
}

data class HeatingInput(
    val presetName: String = "Кімната біля печі",
    val roomAreaM2: Double = 24.0,
    val ceilingHeightM: Double = 2.6,
    val insulation: InsulationLevel = InsulationLevel.MODERATE,
    val outdoorTempC: Double = -8.0,
    val indoorTargetTempC: Double = 20.0,
    val durationHours: Double = 6.0,
    /** Share of room heat loss covered by the salt accumulator (0.25 .. 1.0) */
    val saltShareFraction: Double = 0.40,
    val saltMinTempC: Double = 20.0,
    val saltMaxTempC: Double = 45.0,
    val mixtureType: SaltMixtureType = SaltMixtureType.TECHNICAL_STABILIZED,
    val containerOption: ContainerOption = ContainerOption.HDPE_5L,
    val recipeSource: RecipeSource = RecipeSource.DECAHYDRATE,
    /** Expansion headspace reserve inside sealed container (standard 20%) */
    val headspaceFraction: Double = 0.20,
    /** Wood stove thermal efficiency for firewood charge estimate */
    val stoveEfficiency: Double = 0.60
)

data class RecipeBreakdown(
    val totalMixtureKg: Double,
    val baseSaltKg: Double,
    val anhydrousSaltKg: Double,
    val waterKg: Double,
    val boraxKg: Double,
    val thickenerKg: Double
)

data class HeatingResult(
    val deltaRoomC: Double,
    val heightFactor: Double,
    val roomHeatLossWatts: Double,
    val accumulatorPowerWatts: Double,
    val totalEnergyMJ: Double,
    val totalEnergyKWh: Double,
    /** Specific heat stored per 1 kg of salt in [T_min .. T_max] */
    val sensibleSolidKJPerKg: Double,
    val latentKJPerKg: Double,
    val sensibleLiquidKJPerKg: Double,
    val specificHeatSaltKJPerKg: Double,
    val requiredSaltKg: Double,
    val solidVolumeLiters: Double,
    val liquidVolumeLiters: Double,
    val recommendedContainerVolumeLiters: Double,
    val usableVolumePerContainerLiters: Double,
    val containerCount: Int,
    val totalLoadedWeightKg: Double,
    val firewoodNeededKg: Double,
    val equivalentWaterKg: Double,
    val equivalentWaterLiters: Double,
    val waterMassRatio: Double,
    val waterVolumeRatio: Double,
    val recipe: RecipeBreakdown,
    val isHeavyLoadWarning: Boolean,
    val isOverheatTempWarning: Boolean,
    val isNoPhaseChangeWarning: Boolean
)

data class SavedCalculation(
    val id: String,
    val name: String,
    val timestampMillis: Long,
    val input: HeatingInput,
    val requiredSaltKg: Double,
    val totalEnergyKWh: Double,
    val containerCount: Int
)

enum class MaterialStatus {
    SAFE, CAUTION, FORBIDDEN
}

data class MaterialCompatibility(
    val name: String,
    val code: String,
    val status: MaterialStatus,
    val note: String
)
