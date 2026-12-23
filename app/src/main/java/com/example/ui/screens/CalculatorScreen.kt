package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ThermalCalculator
import com.example.model.ContainerOption
import com.example.model.InsulationLevel
import com.example.model.RecipeSource
import com.example.model.SaltMixtureType
import com.example.ui.components.FormulaBlockCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.WaterComparisonBars
import com.example.ui.components.fmt
import com.example.ui.components.fmtTemp
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MetricValueTextStyle
import com.example.viewmodel.ThermalUiState
import com.example.viewmodel.ThermalViewModel
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    uiState: ThermalUiState,
    viewModel: ThermalViewModel,
    modifier: Modifier = Modifier
) {
    val input = uiState.input
    val result = uiState.result
    val semantic = LocalSemanticColors.current

    var showSaveDialog by remember { mutableStateOf(false) }
    var presetNameDraft by remember { mutableStateOf("") }
    var showFormulasExpanded by remember { mutableStateOf(false) }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Зберегти розрахунок") },
            text = {
                OutlinedTextField(
                    value = presetNameDraft,
                    onValueChange = { presetNameDraft = it },
                    label = { Text("Назва кімнати / об'єкта") },
                    placeholder = { Text("Напр., Спальня, Літня кухня") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preset_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentPreset(presetNameDraft)
                        presetNameDraft = ""
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_preset_button")
                ) {
                    Text("Зберегти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Скасувати")
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Калькулятор солі",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Точний підбір маси, об'єму, тари та рецепту",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { viewModel.resetDefaults() },
                        modifier = Modifier.testTag("reset_calc_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_reset_defaults),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live Result Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "НЕОБХІДНО ГЛАУБЕРОВОЇ СОЛІ",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            StatusPill(
                                text = "${result.totalEnergyKWh.fmt(1)} кВт·год (${result.totalEnergyMJ.fmt(1)} МДж)",
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = result.requiredSaltKg.fmt(1),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "кг суміші",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ResultMiniPill(
                                title = "Тара (${input.containerOption.label})",
                                value = "${result.containerCount} шт",
                                modifier = Modifier.weight(1f)
                            )
                            ResultMiniPill(
                                title = "Об'єм з зазором",
                                value = "${result.recommendedContainerVolumeLiters.fmt(0)} л",
                                modifier = Modifier.weight(1f)
                            )
                            ResultMiniPill(
                                title = "Загальна вага",
                                value = "${result.totalLoadedWeightKg.fmt(0)} кг",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Заряд дровами (ККД ${(input.stoveEfficiency * 100).toInt()}%): ~${result.firewoodNeededKg.fmt(1)} кг",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "P=${result.accumulatorPowerWatts.fmt(0)} Вт",
                                style = FormulaTextStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Dynamic Warnings
                        if (result.isOverheatTempWarning || result.isHeavyLoadWarning || result.isNoPhaseChangeWarning) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (result.isOverheatTempWarning) {
                                    WarningStrip(
                                        text = "Увага: T макс ≥ 60 °C прискорює розшарування солі і небезпечна для пластику! Тримайте 40–55 °C."
                                    )
                                }
                                if (result.isNoPhaseChangeWarning) {
                                    WarningStrip(
                                        text = "Робочий діапазон не перетинає точку плавлення 32.4 °C — фазовий перехід не задіяно!"
                                    )
                                }
                                if (result.isHeavyLoadWarning) {
                                    WarningStrip(
                                        text = "Велика вага (${result.totalLoadedWeightKg.fmt(0)} кг)! Перевірте міцність підлоги та балок перекриття."
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    presetNameDraft = input.presetName
                                    showSaveDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_preset_button")
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Зберегти")
                            }
                            OutlinedButton(
                                onClick = { showFormulasExpanded = !showFormulasExpanded },
                                modifier = Modifier.testTag("toggle_inline_formulas_button")
                            ) {
                                Text(if (showFormulasExpanded) "Сховати" else "Формули")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (showFormulasExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Collapsible Inline Formula Substitution
            item {
                AnimatedVisibility(visible = showFormulasExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormulaBlockCard(
                            title = "1. Тепловтрати та енергія",
                            equation = "Q = S·(h/2.6)·q·ΔT·η·t·0.0036 [МДж]",
                            substitution = "Q = ${input.roomAreaM2.fmt(0)}·${result.heightFactor.fmt(2)}·${input.insulation.specificLossPerM2C}·${result.deltaRoomC.fmt(0)}·${input.saltShareFraction.fmt(2)}·${input.durationHours.fmt(0)}·0.0036",
                            resultText = "${result.totalEnergyMJ.fmt(2)} МДж",
                            explanation = "Енергія для підтримки кімнати після згасання печі"
                        )
                        FormulaBlockCard(
                            title = "2. Теплоємність 1 кг солі",
                            equation = "q = cₛ·(32.4−Tₘᵢₙ) + ΔH·k + cₗ·(Tₘₐₓ−32.4)",
                            substitution = "q = ${result.sensibleSolidKJPerKg.fmt(1)} + ${result.latentKJPerKg.fmt(1)} + ${result.sensibleLiquidKJPerKg.fmt(1)}",
                            resultText = "${result.specificHeatSaltKJPerKg.fmt(1)} кДж/кг",
                            explanation = "У циклі ${input.saltMinTempC.fmt(0)}–${input.saltMaxTempC.fmt(0)} °C",
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                        FormulaBlockCard(
                            title = "3. Маса солі",
                            equation = "m = Q / (q / 1000) [кг]",
                            substitution = "m = ${result.totalEnergyMJ.fmt(2)} / ${(result.specificHeatSaltKJPerKg / 1000.0).fmt(3)}",
                            resultText = "${result.requiredSaltKg.fmt(1)} кг",
                            explanation = "При ρ рідкої = 1.33 кг/л і зазорі ${(input.headspaceFraction * 100).toInt()}%",
                            accentColor = semantic.safe
                        )
                    }
                }
            }

            // Input Section 1: Room & Climate
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Кімната та клімат",
                            subtitle = "Оцінка тепловтрат будинку",
                            icon = Icons.Filled.Home
                        )

                        LabeledSlider(
                            label = "Площа кімнати",
                            valueText = "${input.roomAreaM2.fmt(0)} м²",
                            value = input.roomAreaM2.toFloat(),
                            range = 8f..80f,
                            steps = 35,
                            onValueChange = { viewModel.updateArea((it / 2.0).roundToInt() * 2.0) },
                            testTag = "area_slider"
                        )
                        LabeledSlider(
                            label = "Висота стелі",
                            valueText = "${input.ceilingHeightM.fmt(1)} м",
                            value = input.ceilingHeightM.toFloat(),
                            range = 2.0f..3.6f,
                            steps = 15,
                            onValueChange = { viewModel.updateCeilingHeight((it * 10).roundToInt() / 10.0) },
                            testTag = "height_slider"
                        )

                        Text(
                            text = "Рівень утеплення",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InsulationLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = input.insulation == level,
                                    onClick = { viewModel.updateInsulation(level) },
                                    label = { Text(level.label) },
                                    modifier = Modifier.testTag("insulation_${level.name.lowercase()}")
                                )
                            }
                        }
                        Text(
                            text = "${input.insulation.description} (q = ${input.insulation.specificLossPerM2C} Вт/(м²·°C))",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        LabeledSlider(
                            label = "Температура надворі",
                            valueText = input.outdoorTempC.fmtTemp(),
                            value = input.outdoorTempC.toFloat(),
                            range = -25f..5f,
                            steps = 29,
                            onValueChange = { viewModel.updateOutdoorTemp(it.roundToInt().toDouble()) },
                            testTag = "outdoor_temp_slider"
                        )
                        LabeledSlider(
                            label = "Бажана температура в домі",
                            valueText = input.indoorTargetTempC.fmtTemp(),
                            value = input.indoorTargetTempC.toFloat(),
                            range = 16f..24f,
                            steps = 7,
                            onValueChange = { viewModel.updateIndoorTemp(it.roundToInt().toDouble()) },
                            testTag = "indoor_temp_slider"
                        )
                        LabeledSlider(
                            label = "Тривалість підтримки тепла",
                            valueText = "${input.durationHours.fmt(0)} год",
                            value = input.durationHours.toFloat(),
                            range = 2f..12f,
                            steps = 9,
                            onValueChange = { viewModel.updateDuration(it.roundToInt().toDouble()) },
                            testTag = "duration_slider"
                        )
                        LabeledSlider(
                            label = "Частка тепла від солі (решта — цегла печі)",
                            valueText = "${(input.saltShareFraction * 100).roundToInt()}%",
                            value = (input.saltShareFraction * 100).toFloat(),
                            range = 20f..100f,
                            steps = 15,
                            onValueChange = { viewModel.updateSaltShare(((it / 5.0).roundToInt() * 5) / 100.0) },
                            testTag = "salt_share_slider"
                        )
                    }
                }
            }

            // Input Section 2: Salt Cycle & Containers
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Робочий цикл і тара",
                            subtitle = "Температурне вікно навколо 32.4 °C",
                            icon = Icons.Outlined.Thermostat
                        )

                        LabeledSlider(
                            label = "Нижня температура (після охолодження)",
                            valueText = "${input.saltMinTempC.fmt(0)} °C",
                            value = input.saltMinTempC.toFloat(),
                            range = 15f..36f,
                            steps = 20,
                            onValueChange = {
                                val minV = it.roundToInt().toDouble()
                                viewModel.updateSaltTempRange(minV, maxOf(input.saltMaxTempC, minV + 5.0))
                            },
                            testTag = "salt_min_temp_slider"
                        )
                        LabeledSlider(
                            label = "Максимальний нагрів (безпечно до 55 °C)",
                            valueText = "${input.saltMaxTempC.fmt(0)} °C",
                            value = input.saltMaxTempC.toFloat(),
                            range = 30f..65f,
                            steps = 34,
                            onValueChange = {
                                val maxV = it.roundToInt().toDouble()
                                viewModel.updateSaltTempRange(minOf(input.saltMinTempC, maxV - 5.0), maxV)
                            },
                            testTag = "salt_max_temp_slider"
                        )
                        LabeledSlider(
                            label = "Повітряний зазор у тарі (розширення)",
                            valueText = "${(input.headspaceFraction * 100).roundToInt()}%",
                            value = (input.headspaceFraction * 100).toFloat(),
                            range = 15f..30f,
                            steps = 14,
                            onValueChange = { viewModel.updateHeadspace(it.roundToInt() / 100.0) },
                            testTag = "headspace_slider"
                        )

                        Text(
                            text = "Склад суміші",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SaltMixtureType.entries.forEach { mix ->
                                FilterChip(
                                    selected = input.mixtureType == mix,
                                    onClick = { viewModel.updateMixtureType(mix) },
                                    label = { Text(mix.shortLabel) },
                                    modifier = Modifier.testTag("mix_${mix.name.lowercase()}")
                                )
                            }
                        }
                        Text(
                            text = input.mixtureType.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "Тип тари",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ContainerOption.entries.forEach { option ->
                                FilterChip(
                                    selected = input.containerOption == option,
                                    onClick = { viewModel.updateContainerOption(option) },
                                    label = { Text(option.label) },
                                    modifier = Modifier.testTag("container_${option.name.lowercase()}")
                                )
                            }
                        }
                        Text(
                            text = "${input.containerOption.materialLabel} • корисний об'єм ~${result.usableVolumePerContainerLiters.fmt(2)} л/шт",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Recipe Breakdown Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Рецепт приготування суміші",
                            subtitle = "На повну масу ${result.requiredSaltKg.fmt(1)} кг",
                            icon = Icons.Filled.Science
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecipeSource.entries.forEach { src ->
                                FilterChip(
                                    selected = input.recipeSource == src,
                                    onClick = { viewModel.updateRecipeSource(src) },
                                    label = { Text(src.label) },
                                    modifier = Modifier.testTag("recipe_${src.name.lowercase()}")
                                )
                            }
                        }

                        val rec = result.recipe
                        if (input.recipeSource == RecipeSource.DECAHYDRATE) {
                            RecipeRow("Глауберова сіль (Na₂SO₄·10H₂O)", "${rec.baseSaltKg.fmt(2)} кг")
                        } else {
                            RecipeRow("Безводний Na₂SO₄ (44.1%)", "${rec.anhydrousSaltKg.fmt(2)} кг")
                            RecipeRow("Чиста вода H₂O (55.9%)", "${rec.waterKg.fmt(2)} л")
                        }
                        if (input.mixtureType == SaltMixtureType.TECHNICAL_STABILIZED) {
                            RecipeRow("Бура Na₂B₄O₇·10H₂O (3.5%)", "${(rec.boraxKg * 1000).fmt(0)} г (${rec.boraxKg.fmt(2)} кг)")
                            RecipeRow("Загусник КМЦ / бентоніт (1.5%)", "${(rec.thickenerKg * 1000).fmt(0)} г (${rec.thickenerKg.fmt(2)} кг)")
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        RecipeRow(
                            label = "Разом готової суміші",
                            value = "${rec.totalMixtureKg.fmt(2)} кг",
                            highlight = true
                        )
                        Text(
                            text = "Середнє завантаження на 1 ємність (${input.containerOption.label}): ~${if (result.containerCount > 0) (rec.totalMixtureKg / result.containerCount).fmt(1) else "0.0"} кг.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Water Comparison Bars
            item {
                WaterComparisonBars(result = result)
            }

            // Saved Presets Section
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader(
                            title = "Збережені розрахунки",
                            subtitle = "Доступні без інтернету на цьому пристрої",
                            icon = Icons.Outlined.History
                        )
                        if (uiState.savedPresets.isEmpty()) {
                            Text(
                                text = "Поки немає збережених кімнат. Натисніть «Зберегти» у картці результату, щоб порівняти різні приміщення будинку.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            uiState.savedPresets.forEach { preset ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.loadPreset(preset) }
                                        .testTag("saved_preset_${preset.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = preset.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${preset.input.roomAreaM2.fmt(0)} м² • ${preset.requiredSaltKg.fmt(0)} кг • ${preset.containerCount} шт • ${preset.totalEnergyKWh.fmt(1)} кВт·год",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.deletePreset(preset.id) },
                                            modifier = Modifier.testTag("delete_preset_${preset.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = stringResource(R.string.cd_delete_preset),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueText,
                style = FormulaTextStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ResultMiniPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MetricValueTextStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WarningStrip(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

@Composable
private fun RecipeRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (highlight) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = FormulaTextStyle.copy(fontWeight = FontWeight.Bold),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
