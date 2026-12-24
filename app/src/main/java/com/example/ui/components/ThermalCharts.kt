package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ThermalCalculator
import com.example.localization.LocalAppStrings
import com.example.model.HeatingResult
import com.example.ui.theme.FormulaTextStyle
import kotlin.math.max

@Composable
fun OvernightTemperatureChart(
    targetTempC: Double,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val saltColor = MaterialTheme.colorScheme.secondary
    val noSaltColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bandColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)

    // Illustrative 12-hour evening-to-morning room profile (19:00 -> 07:00)
    // Relative delta around target temperature
    val noSaltPoints = listOf(-2.0f, 3.8f, 6.2f, 5.5f, 3.0f, 0.8f, -1.2f, -2.8f, -4.1f, -5.2f, -6.0f, -6.5f)
    val withSaltPoints = listOf(-1.5f, 1.5f, 2.8f, 2.6f, 2.0f, 1.2f, 0.7f, 0.4f, 0.1f, -0.3f, -0.7f, -1.2f)

    val minT = (targetTempC - 8.0).toFloat()
    val maxT = (targetTempC + 8.0).toFloat()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = s.overnightChartTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = s.overnightChartSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
            ) {
                val padLeft = 28.dp.toPx()
                val padRight = 8.dp.toPx()
                val padTop = 10.dp.toPx()
                val padBottom = 18.dp.toPx()
                val chartW = size.width - padLeft - padRight
                val chartH = size.height - padTop - padBottom

                fun yForTemp(temp: Float): Float {
                    val norm = ((temp - minT) / (maxT - minT)).coerceIn(0f, 1f)
                    return padTop + chartH * (1f - norm)
                }

                // Comfort band (target ± 1.5 °C)
                val bandTop = yForTemp((targetTempC + 1.5).toFloat())
                val bandBottom = yForTemp((targetTempC - 1.5).toFloat())
                drawRect(
                    color = bandColor,
                    topLeft = Offset(padLeft, bandTop),
                    size = Size(chartW, bandBottom - bandTop)
                )

                // Horizontal grid lines
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                listOf(-6f, 0f, 6f).forEach { offset ->
                    val y = yForTemp((targetTempC + offset).toFloat())
                    drawLine(
                        color = gridColor,
                        start = Offset(padLeft, y),
                        end = Offset(size.width - padRight, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                // Vertical stove-out divider (at 22:00 -> index 3 of 11)
                val stoveOffX = padLeft + chartW * (3f / 11f)
                drawLine(
                    color = noSaltColor.copy(alpha = 0.45f),
                    start = Offset(stoveOffX, padTop),
                    end = Offset(stoveOffX, padTop + chartH),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = dashEffect
                )

                // Build smooth paths
                fun buildCurve(deltas: List<Float>): Path {
                    val path = Path()
                    val coords = deltas.mapIndexed { idx, d ->
                        val x = padLeft + chartW * (idx.toFloat() / (deltas.size - 1))
                        val y = yForTemp((targetTempC + d).toFloat())
                        Offset(x, y)
                    }
                    path.moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        path.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                    return path
                }

                val noSaltPath = buildCurve(noSaltPoints)
                val saltPath = buildCurve(withSaltPoints)

                // Soft fill under salt curve
                val saltFill = Path().apply {
                    addPath(saltPath)
                    lineTo(padLeft + chartW, padTop + chartH)
                    lineTo(padLeft, padTop + chartH)
                    close()
                }
                drawPath(
                    path = saltFill,
                    brush = Brush.verticalGradient(
                        colors = listOf(saltColor.copy(alpha = 0.22f), Color.Transparent),
                        startY = padTop,
                        endY = padTop + chartH
                    )
                )

                drawPath(
                    path = noSaltPath,
                    color = noSaltColor.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 9f), 0f)
                    )
                )
                drawPath(
                    path = saltPath,
                    color = saltColor,
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("19:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(s.stoveEndLabel, style = MaterialTheme.typography.labelSmall, color = noSaltColor)
                Text("03:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("07:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LegendItem(color = saltColor, label = s.legendWithSalt)
                LegendItem(color = noSaltColor, label = s.legendStoveOnly)
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PhaseChangeEnthalpyChart(
    cursorTempC: Double,
    effectiveLatentFactor: Double,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val saltColor = MaterialTheme.colorScheme.primary
    val waterColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val markerColor = MaterialTheme.colorScheme.tertiary

    val minT = 10.0
    val maxT = 60.0
    val maxQ = ThermalCalculator.saltEnthalpyFrom10C(60.0, effectiveLatentFactor) * 1.08

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.enthalpyChartTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusPill(
                    text = "32.4 °C",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = s.enthalpyChartSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                val padLeft = 10.dp.toPx()
                val padRight = 10.dp.toPx()
                val padTop = 10.dp.toPx()
                val padBottom = 14.dp.toPx()
                val chartW = size.width - padLeft - padRight
                val chartH = size.height - padTop - padBottom

                fun xForT(t: Double): Float = padLeft + chartW * ((t - minT) / (maxT - minT)).toFloat().coerceIn(0f, 1f)
                fun yForQ(q: Double): Float = padTop + chartH * (1f - (q / maxQ).toFloat().coerceIn(0f, 1f))

                // Grid lines
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                listOf(100.0, 200.0, 300.0).forEach { q ->
                    if (q <= maxQ) {
                        val y = yForQ(q)
                        drawLine(gridColor, Offset(padLeft, y), Offset(size.width - padRight, y), 1.dp.toPx(), pathEffect = dash)
                    }
                }

                // Vertical melting line at 32.4 C
                val meltX = xForT(ThermalCalculator.MELTING_POINT_C)
                drawLine(
                    color = saltColor.copy(alpha = 0.28f),
                    start = Offset(meltX, padTop),
                    end = Offset(meltX, padTop + chartH),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dash
                )

                // Water curve (linear)
                val waterPath = Path().apply {
                    moveTo(xForT(minT), yForQ(ThermalCalculator.waterEnthalpyFrom10C(minT)))
                    lineTo(xForT(maxT), yForQ(ThermalCalculator.waterEnthalpyFrom10C(maxT)))
                }
                drawPath(waterPath, waterColor, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))

                // Salt curve (piecewise with vertical latent step at 32.4 C)
                val qMeltStart = ThermalCalculator.SPECIFIC_HEAT_SOLID * (ThermalCalculator.MELTING_POINT_C - minT)
                val qMeltEnd = qMeltStart + ThermalCalculator.LATENT_HEAT_KJ_KG * effectiveLatentFactor
                val qEnd = qMeltEnd + ThermalCalculator.SPECIFIC_HEAT_LIQUID * (maxT - ThermalCalculator.MELTING_POINT_C)

                val saltPath = Path().apply {
                    moveTo(xForT(minT), yForQ(0.0))
                    lineTo(meltX, yForQ(qMeltStart))
                    lineTo(meltX, yForQ(qMeltEnd))
                    lineTo(xForT(maxT), yForQ(qEnd))
                }
                drawPath(saltPath, saltColor, style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))

                // Active cursor line & dots
                val cx = xForT(cursorTempC)
                val saltQ = ThermalCalculator.saltEnthalpyFrom10C(cursorTempC, effectiveLatentFactor)
                val waterQ = ThermalCalculator.waterEnthalpyFrom10C(cursorTempC)
                drawLine(markerColor, Offset(cx, padTop), Offset(cx, padTop + chartH), 1.8.dp.toPx())
                drawCircle(saltColor, radius = 6.dp.toPx(), center = Offset(cx, yForQ(saltQ)))
                drawCircle(Color.White, radius = 2.5.dp.toPx(), center = Offset(cx, yForQ(saltQ)))
                drawCircle(waterColor, radius = 5.dp.toPx(), center = Offset(cx, yForQ(waterQ)))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("10 °C", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(s.meltingPointAxis, style = MaterialTheme.typography.labelSmall, color = saltColor, fontWeight = FontWeight.Bold)
                Text("60 °C", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem(color = saltColor, label = s.legendGlauberSalt)
                LegendItem(color = waterColor, label = s.legendWater)
            }
        }
    }
}

@Composable
fun WaterComparisonBars(
    result: HeatingResult,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val maxMass = max(result.requiredSaltKg, result.equivalentWaterKg).coerceAtLeast(1.0)
    val maxVol = max(result.liquidVolumeLiters, result.equivalentWaterLiters).coerceAtLeast(1.0)
    val saltColor = MaterialTheme.colorScheme.primary
    val waterColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.waterComparisonTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusPill(
                    text = s.waterCompactPill(result.waterVolumeRatio.fmt(1)),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary
                )
            }

            ComparisonBarRow(
                label = s.barSaltMass,
                valueText = "${result.requiredSaltKg.fmt(0)} ${s.unitKg}",
                fraction = (result.requiredSaltKg / maxMass).toFloat(),
                barColor = saltColor,
                trackColor = trackColor
            )
            ComparisonBarRow(
                label = s.barWaterMass,
                valueText = "${result.equivalentWaterKg.fmt(0)} ${s.unitKg}",
                fraction = (result.equivalentWaterKg / maxMass).toFloat(),
                barColor = waterColor,
                trackColor = trackColor
            )
            ComparisonBarRow(
                label = s.barSaltVolume,
                valueText = "${result.liquidVolumeLiters.fmt(0)} ${s.unitL}",
                fraction = (result.liquidVolumeLiters / maxVol).toFloat(),
                barColor = saltColor.copy(alpha = 0.8f),
                trackColor = trackColor
            )
            ComparisonBarRow(
                label = s.barWaterVolume,
                valueText = "${result.equivalentWaterLiters.fmt(0)} ${s.unitL}",
                fraction = (result.equivalentWaterLiters / maxVol).toFloat(),
                barColor = waterColor.copy(alpha = 0.8f),
                trackColor = trackColor
            )
        }
    }
}

@Composable
private fun ComparisonBarRow(
    label: String,
    valueText: String,
    fraction: Float,
    barColor: Color,
    trackColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = FormulaTextStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            drawRoundRect(
                color = trackColor,
                size = size,
                cornerRadius = CornerRadius(size.height / 2f)
            )
            val fillW = (size.width * fraction.coerceIn(0.03f, 1f))
            drawRoundRect(
                color = barColor,
                size = Size(fillW, size.height),
                cornerRadius = CornerRadius(size.height / 2f)
            )
        }
    }
}
