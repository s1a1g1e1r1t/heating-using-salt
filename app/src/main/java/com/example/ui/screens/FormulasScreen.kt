package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ThermalCalculator
import com.example.model.MaterialStatus
import com.example.ui.components.FormulaBlockCard
import com.example.ui.components.PhaseChangeEnthalpyChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.fmt
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LocalSemanticColors
import com.example.viewmodel.ThermalUiState
import com.example.viewmodel.ThermalViewModel

@Composable
fun FormulasScreen(
    uiState: ThermalUiState,
    viewModel: ThermalViewModel,
    modifier: Modifier = Modifier
) {
    val input = uiState.input
    val result = uiState.result
    val cursorT = uiState.formulaCursorTempC
    val semantic = LocalSemanticColors.current

    val saltQ = ThermalCalculator.saltEnthalpyFrom10C(cursorT, input.mixtureType.effectiveLatentFactor)
    val waterQ = ThermalCalculator.waterEnthalpyFrom10C(cursorT)
    val phaseLabel = when {
        cursorT < ThermalCalculator.MELTING_POINT_C - 0.3 -> "Тверда фаза (кристали)"
        cursorT > ThermalCalculator.MELTING_POINT_C + 0.3 -> "Рідка фаза (розчин)"
        else -> "Фазовий перехід (плавлення)"
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Формули та фізика",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Усі розрахунки оновлюються наживо з вашого калькулятора",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Visual Salt Crystal Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_salt_crystals),
                            contentDescription = stringResource(R.string.cd_salt_crystals),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.68f),
                                            Color.Black.copy(alpha = 0.15f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Na₂SO₄·10H₂O",
                                style = FormulaTextStyle.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = MaterialTheme.typography.titleLarge.fontSize
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "44.1% Na₂SO₄ + 55.9% H₂O\ncₛ = 1.93 | cₗ = 3.31 кДж/(кг·°C)\nρₛ = 1.46 | ρₗ = 1.33 кг/л",
                                style = FormulaTextStyle,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Interactive Enthalpy Curve
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PhaseChangeEnthalpyChart(
                        cursorTempC = cursorT,
                        effectiveLatentFactor = input.mixtureType.effectiveLatentFactor
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Курсор: ${cursorT.fmt(1)} °C",
                                    style = FormulaTextStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatusPill(
                                    text = phaseLabel,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Slider(
                                value = cursorT.toFloat(),
                                onValueChange = { viewModel.updateFormulaCursorTemp(it.toDouble()) },
                                valueRange = 10f..60f,
                                modifier = Modifier.testTag("enthalpy_cursor_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Сіль (від 10 °C): ${saltQ.fmt(1)} кДж/кг",
                                    style = FormulaTextStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Вода: ${waterQ.fmt(1)} кДж/кг",
                                    style = FormulaTextStyle,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }

            // Live Integrated Formulas
            item {
                SectionHeader(
                    title = "Інтегровані формули проєкту",
                    subtitle = "Підставлені числа для ${input.roomAreaM2.fmt(0)} м² і ${input.durationHours.fmt(0)} год",
                    icon = Icons.Filled.Functions
                )
            }

            item {
                FormulaBlockCard(
                    title = "1. Потужність тепловтрат кімнати",
                    equation = "Pвтрат = S · (h / 2.6) · qпит · (Tвнутр − Tзовн)",
                    substitution = "P = ${input.roomAreaM2.fmt(0)} · (${input.ceilingHeightM.fmt(1)} / 2.6) · ${input.insulation.specificLossPerM2C} · ${result.deltaRoomC.fmt(0)}",
                    resultText = "${result.roomHeatLossWatts.fmt(0)} Вт",
                    explanation = "Для солі беремо частку ${(input.saltShareFraction * 100).toInt()}% = ${result.accumulatorPowerWatts.fmt(0)} Вт"
                )
            }

            item {
                FormulaBlockCard(
                    title = "2. Необхідна теплова енергія",
                    equation = "Qпотр = (Pакум · t) / 1000 [кВт·год];  QМДж = QкВт·г · 3.6",
                    substitution = "Q = (${result.accumulatorPowerWatts.fmt(0)} · ${input.durationHours.fmt(0)}) / 1000 = ${result.totalEnergyKWh.fmt(2)} кВт·год",
                    resultText = "${result.totalEnergyMJ.fmt(2)} МДж",
                    explanation = "Тепло, яке сіль має віддати після затухання дров",
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
            }

            item {
                FormulaBlockCard(
                    title = "3. Питома теплоємність глауберової солі",
                    equation = "qсолі = cₛ·(32.4 − Tₘᵢₙ) + ΔHf·kеф + cₗ·(Tₘₐₓ − 32.4)",
                    substitution = "q = 1.93·(${(ThermalCalculator.MELTING_POINT_C - input.saltMinTempC).coerceAtLeast(0.0).fmt(1)}) + 251·${input.mixtureType.effectiveLatentFactor.fmt(2)} + 3.31·(${(input.saltMaxTempC - ThermalCalculator.MELTING_POINT_C).coerceAtLeast(0.0).fmt(1)})",
                    resultText = "${result.specificHeatSaltKJPerKg.fmt(1)} кДж/кг",
                    explanation = "kеф = ${input.mixtureType.effectiveLatentFactor} (${input.mixtureType.shortLabel})",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }

            item {
                FormulaBlockCard(
                    title = "4. Розрахунок маси солі",
                    equation = "mсолі = Qпотр(МДж) / (qсолі / 1000)",
                    substitution = "m = ${result.totalEnergyMJ.fmt(2)} / ${(result.specificHeatSaltKJPerKg / 1000.0).fmt(3)}",
                    resultText = "${result.requiredSaltKg.fmt(1)} кг",
                    explanation = "Базова формула для закупівлі та фасування"
                )
            }

            item {
                FormulaBlockCard(
                    title = "5. Об'єм з температурним зазором",
                    equation = "Vрідк = m / ρₗ ;  Vтари = Vрідк · (1 + zзазор)",
                    substitution = "Vрідк = ${result.requiredSaltKg.fmt(1)} / 1.33 = ${result.liquidVolumeLiters.fmt(1)} л;  × ${(1.0 + input.headspaceFraction).fmt(2)}",
                    resultText = "${result.recommendedContainerVolumeLiters.fmt(1)} л",
                    explanation = "Мінімум ${result.containerCount} ємностей по ${input.containerOption.label}",
                    accentColor = semantic.safe
                )
            }

            item {
                FormulaBlockCard(
                    title = "6. Оцінка витрати сухих дров для зарядки",
                    equation = "mдров = QкВт·год / (qдров · ηпечі)",
                    substitution = "mдров = ${result.totalEnergyKWh.fmt(2)} / (4.0 · ${input.stoveEfficiency.fmt(2)})",
                    resultText = "${result.firewoodNeededKg.fmt(1)} кг",
                    explanation = "Для сухого дуба/граба (~4.0 кВт·год/кг)",
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
            }

            item {
                FormulaBlockCard(
                    title = "7. Пропорція безводного сульфату та бури",
                    equation = "Na₂SO₄ = 0.441·m₀ ;  H₂O = 0.559·m₀ ;  Бура = 0.035·m₀",
                    substitution = "Na₂SO₄ = ${result.recipe.anhydrousSaltKg.fmt(1)} кг | H₂O = ${result.recipe.waterKg.fmt(1)} л | Бура = ${(result.recipe.boraxKg * 1000).fmt(0)} г",
                    resultText = "m₀ = ${result.recipe.baseSaltKg.fmt(1)} кг",
                    explanation = "Плюс 1.5% загусника (${(result.recipe.thickenerKg * 1000).fmt(0)} г) проти розшарування",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }

            // Material Compatibility Table
            item {
                SectionHeader(
                    title = "Сумісність матеріалів тари",
                    subtitle = "Що безпечно контактує з розчином Na₂SO₄",
                    icon = Icons.Filled.Science
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThermalCalculator.materialCompatibilityList.forEach { mat ->
                            val (statusColor, statusBg, icon) = when (mat.status) {
                                MaterialStatus.SAFE -> Triple(semantic.safe, semantic.safeContainer, Icons.Filled.CheckCircle)
                                MaterialStatus.CAUTION -> Triple(semantic.caution, semantic.cautionContainer, Icons.Filled.Warning)
                                MaterialStatus.FORBIDDEN -> Triple(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.errorContainer, Icons.Filled.Cancel)
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(statusBg, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = mat.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            StatusPill(
                                                text = mat.code,
                                                containerColor = statusBg,
                                                contentColor = statusColor
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = mat.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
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
