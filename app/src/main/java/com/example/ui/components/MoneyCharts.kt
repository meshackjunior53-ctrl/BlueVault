package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CurrencyOption
import com.example.ui.CategorySpendUi
import com.example.ui.DailyCashflowPoint
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.HairlineBlue
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.SteelBlueText
import com.example.util.MoneyFormatter
import com.example.util.accentColor
import kotlin.math.max

@Composable
fun SpendingDonutChart(
    categories: List<CategorySpendUi>,
    totalExpenseCents: Long,
    currency: CurrencyOption,
    hideBalances: Boolean,
    modifier: Modifier = Modifier,
) {
    val sweepProgress = remember { Animatable(0f) }
    LaunchedEffect(categories) {
        sweepProgress.snapTo(0f)
        sweepProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        )
    }

    val trackColor = HairlineBlue.copy(alpha = 0.5f)
    Box(
        modifier = modifier.size(196.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val strokeWidth = 22.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            if (categories.isNotEmpty() && totalExpenseCents > 0L) {
                val gapDegrees = if (categories.size > 1) 4.5f else 0f
                val totalUsable = 360f - (gapDegrees * categories.size)
                var startAngle = -90f
                categories.forEach { item ->
                    val rawSweep = (item.sharePercent * totalUsable).coerceAtLeast(3f)
                    val animatedSweep = rawSweep * sweepProgress.value
                    drawArc(
                        color = item.category.accentColor(),
                        startAngle = startAngle,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    startAngle += rawSweep + gapDegrees
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Total Spent",
                style = MaterialTheme.typography.labelMedium,
                color = SteelBlueText,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = MoneyFormatter.formatCents(
                    cents = totalExpenseCents,
                    currency = currency,
                    masked = hideBalances,
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun WeeklyCashflowChart(
    points: List<DailyCashflowPoint>,
    modifier: Modifier = Modifier,
) {
    val barProgress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        barProgress.snapTo(0f)
        barProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        )
    }

    val maxVal = remember(points) {
        max(
            100L,
            points.maxOfOrNull { max(it.incomeCents, it.expenseCents) } ?: 100L,
        )
    }
    val gridColor = HairlineBlue.copy(alpha = 0.6f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendDot(color = IncomeEmerald, label = "Income")
            LegendDot(color = ExpenseCoral, label = "Expense")
        }
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
        ) {
            val horizontalLines = 3
            for (i in 0..horizontalLines) {
                val y = size.height * (i.toFloat() / horizontalLines.toFloat())
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            if (points.isNotEmpty()) {
                val groupWidth = size.width / points.size
                val barWidth = (groupWidth * 0.24f).coerceIn(6.dp.toPx(), 14.dp.toPx())
                val gap = 4.dp.toPx()
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                points.forEachIndexed { index, point ->
                    val centerX = groupWidth * index + groupWidth / 2f

                    val incomeRatio = (point.incomeCents.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                    val incomeHeight = (size.height - 6.dp.toPx()) * incomeRatio * barProgress.value
                    if (incomeHeight > 1f) {
                        drawRoundRect(
                            color = IncomeEmerald,
                            topLeft = Offset(centerX - barWidth - gap / 2f, size.height - incomeHeight),
                            size = Size(barWidth, incomeHeight),
                            cornerRadius = corner,
                        )
                    } else {
                        drawRoundRect(
                            color = gridColor,
                            topLeft = Offset(centerX - barWidth - gap / 2f, size.height - 3.dp.toPx()),
                            size = Size(barWidth, 3.dp.toPx()),
                            cornerRadius = corner,
                        )
                    }

                    val expenseRatio = (point.expenseCents.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                    val expenseHeight = (size.height - 6.dp.toPx()) * expenseRatio * barProgress.value
                    if (expenseHeight > 1f) {
                        drawRoundRect(
                            color = ExpenseCoral,
                            topLeft = Offset(centerX + gap / 2f, size.height - expenseHeight),
                            size = Size(barWidth, expenseHeight),
                            cornerRadius = corner,
                        )
                    } else {
                        drawRoundRect(
                            color = gridColor,
                            topLeft = Offset(centerX + gap / 2f, size.height - 3.dp.toPx()),
                            size = Size(barWidth, 3.dp.toPx()),
                            cornerRadius = corner,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            points.forEach { point ->
                Text(
                    text = point.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelBlueText,
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SteelBlueText,
        )
    }
}
