package com.example.localization

import com.example.data.CheckItem
import com.example.data.GuideStep
import com.example.data.SafetySection
import com.example.data.SafetySeverity
import com.example.data.ThermalContent
import com.example.domain.ThermalCalculator
import com.example.model.MaterialCompatibility
import com.example.model.MaterialStatus

object LocalizedContent {

    private val englishGuideSteps: List<GuideStep> = listOf(
        GuideStep(
            number = 1,
            title = "Select components & containers",
            subtitle = "What to gather before starting",
            durationHint = "1–2 h",
            details = listOf(
                "Glauber's salt (sodium sulfate decahydrate, Na₂SO₄·10H₂O), technical or pharmaceutical grade. Or anhydrous Na₂SO₄ + clean water (44.1% salt / 55.9% water).",
                "Borax (sodium tetraborate, Na₂B₄O₇·10H₂O) — 3.5% of the pure salt mass. This nucleating agent prevents the salt from staying supercooled in liquid form.",
                "Thickener — 1.5% (CMC, xanthan gum, or bentonite clay). Prevents heavier anhydrous sulfate crystals from settling to the bottom.",
                "Containers labeled HDPE (2) or PP (5) with tight screw caps. Best size is 2–5 L canisters: they warm evenly and are safe to handle."
            ),
            tip = "Avoid regular PET bottles (1) and bare carbon steel or aluminum — sodium sulfate rapidly weakens or corrodes them."
        ),
        GuideStep(
            number = 2,
            title = "Prepare the stabilized mixture",
            subtitle = "How to mix without phase separation",
            durationHint = "40–60 min",
            details = listOf(
                "Put on protective gloves, goggles, and a dust mask before handling borax powder.",
                "Gently warm the salt in a water bath or warm water to 40–45 °C (do NOT boil or place over open flame!). Crystals begin melting at 32.4 °C.",
                "Slowly sprinkle in the measured borax (3.5%) while stirring continuously until evenly dispersed.",
                "Add the thickener (1.5%) and mix thoroughly to a thick gel-like consistency so dense crystals remain suspended."
            ),
            tip = "Exact weights of salt, water, borax, and thickener for your room are calculated live on the Calc tab under Mixture recipe."
        ),
        GuideStep(
            number = 3,
            title = "Fill, leave 20% headspace & label",
            subtitle = "Allowing room for melting expansion",
            durationHint = "30 min",
            details = listOf(
                "Pour the warm (40 °C) mixture through a wide funnel, leaving at least 20% free air space at the top.",
                "Before tightening the cap, gently squeeze flexible HDPE walls by ~5% to expel excess air (lowers internal pressure when heated).",
                "Leak-test each closed canister upside down over a basin for 10 minutes.",
                "Apply a waterproof label in large bold text: \"TECHNICAL SALT (Na₂SO₄ + BORAX) — DO NOT EAT OR DRINK!\". Keep away from children."
            ),
            tip = "Glauber's salt expands by ~10% when melting from solid to liquid. Without headspace, pressure can blow the cap!"
        ),
        GuideStep(
            number = 4,
            title = "Mount safely beside the wood stove",
            subtitle = "40–55 °C warm air zone, never open flame",
            durationHint = "2–3 h",
            details = listOf(
                "Place a sturdy rack (externally coated metal or hardwood) 20–35 cm away from the warm brick stove wall or in its convective airflow.",
                "For a bare cast-iron or steel stove, install a reflective metal heat shield (with an air gap behind it) between stove and canisters so infrared heat never softens plastic.",
                "Leave 3–5 cm air channels between canister rows so warm air circulates freely bottom-to-top (see diagram above).",
                "Verify that your floor or joists support the combined load (e.g., 150–250 kg). Distribute weight across beams."
            ),
            tip = "Anchor the rack to a wall with brackets or screws — heavy canisters must never tip over."
        ),
        GuideStep(
            number = 5,
            title = "Daily cycle: charge & overnight release",
            subtitle = "Using the battery through winter",
            durationHint = "Daily",
            details = listOf(
                "Charging (evening firing, 3–5 h): warm air (40–55 °C) flows past canisters, melting the salt and storing excess stove heat instead of overheating the room.",
                "Temperature check: verify canister surfaces with an IR thermometer or contact probe. Ideal is 42–52 °C; maximum is 55 °C.",
                "Discharging (overnight after fire dies and damper closes): temperature drops to 32.4 °C, salt crystallizes, and releases steady gentle warmth for hours.",
                "To steer warmth toward sleeping areas before morning, open airflow between the rack and bedroom (never drape fabrics over the stove!)."
            ),
            tip = "The salt bank acts as a thermal flywheel: trimming evening overheating and flattening the temperature curve until dawn."
        ),
        GuideStep(
            number = 6,
            title = "Prevent separation & supercooling",
            subtitle = "How to revive a canister that stays cold",
            durationHint = "1–2× / season",
            details = listOf(
                "Separation sign: hard white sediment sits at the bottom beneath clear watery liquid that stores little heat. Usually caused by overheating > 60 °C or insufficient thickener.",
                "Supercooling sign: mixture cools below 25 °C yet stays liquid without releasing heat. Caused by too few nucleation seeds.",
                "How to revive: warm the canister gently to ~45 °C in a tub of warm water, shake vigorously or flip 10–15 times to remix sediment, then let it cool.",
                "Flipping sealed canisters upside down once a month significantly extends cycle life."
            ),
            tip = "A properly stabilized mix (3.5% borax + 1.5% thickener) kept ≤ 55 °C lasts hundreds of heating cycles."
        ),
        GuideStep(
            number = 7,
            title = "Off-season summer storage",
            subtitle = "Preserving canisters for next winter",
            durationHint = "30 min",
            details = listOf(
                "After heating season, inspect every canister for cracks, dried salt crust around threads, or deformation.",
                "Move containers to a cool, dry, shaded space (cellar or pantry) below 25–28 °C so the salt remains solid.",
                "Avoid deep freezing in thin containers; stable +5 to +20 °C maximizes plastic longevity."
            ),
            tip = "Before winter starts, re-check rack anchors, tighten caps, and test your carbon monoxide (CO) detector."
        )
    )

    private val englishGuideChecklist: List<CheckItem> = listOf(
        CheckItem("g_salt", "Glauber's salt purchased (or Na₂SO₄ + water)"),
        CheckItem("g_borax", "Borax (3.5%) and thickener (1.5%) measured"),
        CheckItem("g_hdpe", "HDPE (2) or PP (5) canisters ready — no PET"),
        CheckItem("g_gap", "All canisters filled ≤ 80% (20% headspace)"),
        CheckItem("g_label", "Warning labels attached (\"TECHNICAL SALT — DO NOT EAT!\")"),
        CheckItem("g_rack", "Sturdy rack placed 20–35 cm from stove wall"),
        CheckItem("g_therm", "Thermometer ready to monitor ≤ 55 °C zone")
    )

    private val englishSafetySections: List<SafetySection> = listOf(
        SafetySection(
            id = "thermal",
            title = "Thermal & fire safety",
            badge = "CRITICAL",
            severity = SafetySeverity.CRITICAL,
            points = listOf(
                "NEVER place canisters directly on a cooktop, cast-iron body, flue pipe, or firebox door! Surfaces reach 200–450 °C.",
                "Safe air temperature around containers is 40–55 °C. If plastic feels soft or emits odor, move the rack back and add a metal heat shield immediately.",
                "Never cover the rack or stove with synthetic fabrics, towels, paper, or cardboard.",
                "Maintain safe fire clearance in front of the stove door (at least 1 m clear space)."
            )
        ),
        SafetySection(
            id = "pressure",
            title = "Pressure, expansion & sealing",
            badge = "WARNING",
            severity = SafetySeverity.WARNING,
            points = listOf(
                "Glauber's salt expands ~10% when melting. Always leave 15–20% empty air headspace!",
                "Never seal glass jars completely full below 30 °C — warming to 50 °C builds dangerous internal pressure.",
                "Use only HDPE (code 2), PP (5), or stainless steel. Plain steel and aluminum corrode quickly.",
                "If a canister visibly bulges, let it cool, open the cap wearing gloves to relieve pressure, and verify fill level."
            )
        ),
        SafetySection(
            id = "co_vent",
            title = "Ventilation & carbon monoxide (CO)",
            badge = "CRITICAL",
            severity = SafetySeverity.CRITICAL,
            points = listOf(
                "Install a battery-powered carbon monoxide (CO) detector in every room heated by a wood stove!",
                "The salt rack must never block the flue damper, natural air vents, or stove clean-out doors.",
                "Keep airflow gaps around every canister (do not pack them tightly against walls or each other)."
            )
        ),
        SafetySection(
            id = "chemical",
            title = "Chemical safety: salt & borax",
            badge = "CHEMICAL",
            severity = SafetySeverity.CHEMICAL,
            points = listOf(
                "Glauber's salt is non-flammable and low-toxicity, but acts as a strong laxative if swallowed and irritates eyes and skin.",
                "Borax (sodium tetraborate) stabilizer is TOXIC if ingested and its dust irritates the respiratory tract!",
                "Always wear gloves, eye protection, and a dust mask in a well-ventilated area when preparing the mixture.",
                "Clearly label every container (\"NOT FOR FOOD — TECHNICAL SALT\") and keep away from children and pets."
            )
        ),
        SafetySection(
            id = "load",
            title = "Structural load & stability",
            badge = "WARNING",
            severity = SafetySeverity.WARNING,
            points = listOf(
                "100 L of liquid solution weighs ~133 kg before adding canister and rack weight! Check wooden floor joists before loading.",
                "Load bottom shelves first for a low center of gravity and bolt the rack to a solid wall.",
                "Place canisters inside shallow plastic drip trays to catch any accidental leaks."
            )
        ),
        SafetySection(
            id = "first_aid",
            title = "First aid & spill response",
            badge = "FIRST AID",
            severity = SafetySeverity.FIRST_AID,
            points = listOf(
                "Eye contact: rinse immediately with plenty of cool clean water for 15 minutes with eyelids held open. Seek medical care if irritation persists.",
                "Skin contact: wash thoroughly with warm water and soap.",
                "Accidental swallowing: rinse mouth, drink a glass of water, do NOT induce vomiting unless advised by medics, and seek medical attention right away (especially if borax is present!).",
                "Spills/leaks: let liquid cool and crystallize solid. Scoop mechanically into a sealed bag and wipe residue with a damp cloth. Do not dump large amounts containing borax into wells, streams, or septic tanks!"
            )
        )
    )

    private val englishPreLaunchChecks: List<CheckItem> = listOf(
        CheckItem("s_no_contact", "Canisters DO NOT touch hot stove walls or flue pipe", isCritical = true),
        CheckItem("s_temp_zone", "Air temperature at the rack stays ≤ 55 °C", isCritical = true),
        CheckItem("s_headspace", "All containers keep 15–20% empty expansion headspace", isCritical = true),
        CheckItem("s_co", "Working CO detector is installed in the room", isCritical = true),
        CheckItem("s_labels", "All canisters are leak-free and labeled (\"DO NOT EAT!\")", isCritical = true),
        CheckItem("s_stability", "Rack supports full weight and is anchored to the wall", isCritical = false),
        CheckItem("s_tray", "Drip tray is placed beneath canisters for leaks", isCritical = false)
    )

    private val englishMaterials: List<MaterialCompatibility> = listOf(
        MaterialCompatibility(
            name = "HDPE (High-Density Polyethylene)",
            code = "Code 2",
            status = MaterialStatus.SAFE,
            note = "Best home choice: chemically resistant, safe up to 80 °C, corrosion-free, and durable."
        ),
        MaterialCompatibility(
            name = "PP (Polypropylene)",
            code = "Code 5",
            status = MaterialStatus.SAFE,
            note = "Resistant to sodium sulfate and up to 100 °C. Ideal for rigid canisters and tubes."
        ),
        MaterialCompatibility(
            name = "Stainless Steel AISI 304 / 316",
            code = "Metal",
            status = MaterialStatus.SAFE,
            note = "High thermal conductivity and long life. Great for engineered thermal modules."
        ),
        MaterialCompatibility(
            name = "Glass (twist-off jars)",
            code = "Glass",
            status = MaterialStatus.CAUTION,
            note = "Chemically inert, but fragile! Metal lids rust from salt and breakage causes spills."
        ),
        MaterialCompatibility(
            name = "PET (Standard beverage bottles)",
            code = "Code 1",
            status = MaterialStatus.CAUTION,
            note = "Deforms at 55–60 °C and slowly leaks vapor. Short-term testing below 45 °C only."
        ),
        MaterialCompatibility(
            name = "Carbon / Galvanized Steel",
            code = "Metal",
            status = MaterialStatus.FORBIDDEN,
            note = "Rapid electrochemical corrosion in Na₂SO₄ solution — guaranteed leaking."
        ),
        MaterialCompatibility(
            name = "Aluminum",
            code = "Metal",
            status = MaterialStatus.FORBIDDEN,
            note = "Aggressively attacked by sodium sulfate, especially with borax added."
        )
    )

    fun guideSteps(language: AppLanguage): List<GuideStep> =
        if (language == AppLanguage.EN) englishGuideSteps else ThermalContent.guideSteps

    fun guideChecklist(language: AppLanguage): List<CheckItem> =
        if (language == AppLanguage.EN) englishGuideChecklist else ThermalContent.guideChecklist

    fun safetySections(language: AppLanguage): List<SafetySection> =
        if (language == AppLanguage.EN) englishSafetySections else ThermalContent.safetySections

    fun preLaunchSafetyChecks(language: AppLanguage): List<CheckItem> =
        if (language == AppLanguage.EN) englishPreLaunchChecks else ThermalContent.preLaunchSafetyChecks

    fun materials(language: AppLanguage): List<MaterialCompatibility> =
        if (language == AppLanguage.EN) englishMaterials else ThermalCalculator.materialCompatibilityList
}
