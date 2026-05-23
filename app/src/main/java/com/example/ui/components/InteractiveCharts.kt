package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Transaction

// Beautiful emerald green and coral red for accounting vibes
val ColorIncome = Color(0xFF10B981) // Emerald Green
val ColorExpense = Color(0xFFF43F5E) // Rose/Coral Red
val ColorCapital = Color(0xFF3B82F6) // Bright Blue
val ColorWithdrawal = Color(0xFFF59E0B) // Amber Yellow

@Composable
fun InteractiveCashflowBarChart(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier
) {
    // Group transactions by month or simple categories, or show a simple comparative bar chart
    val incomeTotal = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }.toFloat()
    val expenseIncurred = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }.toFloat()
    val capitalTotal = transactions.filter { it.type == "CAPITAL" }.sumOf { it.amount }.toFloat()
    val withdrawalTotal = transactions.filter { it.type == "WITHDRAWAL" }.sumOf { it.amount }.toFloat()

    val maxVal = maxOf(incomeTotal + capitalTotal, expenseIncurred + withdrawalTotal, 1000f)

    var triggerAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(transactions) {
        triggerAnimation = true
    }

    val animatedIncomeFactor by animateFloatAsState(
        targetValue = if (triggerAnimation) incomeTotal / maxVal else 0F,
        animationSpec = tween(durationMillis = 800)
    )

    val animatedCapitalFactor by animateFloatAsState(
        targetValue = if (triggerAnimation) capitalTotal / maxVal else 0F,
        animationSpec = tween(durationMillis = 800)
    )

    val animatedExpenseFactor by animateFloatAsState(
        targetValue = if (triggerAnimation) expenseIncurred / maxVal else 0F,
        animationSpec = tween(durationMillis = 800)
    )

    val animatedWithdrawalFactor by animateFloatAsState(
        targetValue = if (triggerAnimation) withdrawalTotal / maxVal else 0F,
        animationSpec = tween(durationMillis = 800)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = "Analisis Aliran Wang Masuk vs Keluar (RM)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Berdasarkan keseluruhan rekod lejar",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                val axisYStart = 0f
                val axisYEnd = canvasHeight - 40f
                val axisLineColor = Color.LightGray.copy(alpha = 0.5f)

                // Draw base axis lines
                drawLine(
                    color = axisLineColor,
                    start = Offset(0f, axisYEnd),
                    end = Offset(canvasWidth, axisYEnd),
                    strokeWidth = 2.dp.toPx()
                )

                // Mid lines guidelines
                drawLine(
                    color = axisLineColor.copy(alpha = 0.2f),
                    start = Offset(0f, axisYEnd / 2),
                    end = Offset(canvasWidth, axisYEnd / 2),
                    strokeWidth = 1.dp.toPx()
                )

                val barWidth = canvasWidth * 0.22f
                val gap = canvasWidth * 0.15f

                // --- 1. BAR FOR CASH-IN (Stack Income + Capital) ---
                val xIn = (canvasWidth / 2f) - barWidth - (gap / 2)
                
                // Draw Capital part (bottom segment)
                val hCapital = axisYEnd * animatedCapitalFactor
                if (hCapital > 0) {
                    drawRect(
                        color = ColorCapital,
                        topLeft = Offset(xIn, axisYEnd - hCapital),
                        size = Size(barWidth, hCapital)
                    )
                }

                // Draw Income part (top segment stacked on capital)
                val hIncome = axisYEnd * animatedIncomeFactor
                if (hIncome > 0) {
                    drawRect(
                        color = ColorIncome,
                        topLeft = Offset(xIn, axisYEnd - hCapital - hIncome),
                        size = Size(barWidth, hIncome)
                    )
                }

                // --- 2. BAR FOR CASH-OUT (Stack Expense + Withdrawal) ---
                val xOut = xIn + barWidth + gap
                
                // Draw Withdrawal part (bottom segment)
                val hWithdrawal = axisYEnd * animatedWithdrawalFactor
                if (hWithdrawal > 0) {
                    drawRect(
                        color = ColorWithdrawal,
                        topLeft = Offset(xOut, axisYEnd - hWithdrawal),
                        size = Size(barWidth, hWithdrawal)
                    )
                }

                // Draw Expense part (top segment stacked on withdrawal)
                val hExpense = axisYEnd * animatedExpenseFactor
                if (hExpense > 0) {
                    drawRect(
                        color = ColorExpense,
                        topLeft = Offset(xOut, axisYEnd - hWithdrawal - hExpense),
                        size = Size(barWidth, hExpense)
                    )
                }
            }

            // Let's add text overlays for labels in compose rows under the canvas instead of canvas text to support auto-scaling
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Wang Masuk",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "RM${String.format("%.2f", incomeTotal + capitalTotal)}",
                    fontSize = 13.sp,
                    color = ColorIncome,
                    fontWeight = FontWeight.Black
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Wang Keluar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "RM${String.format("%.2f", expenseIncurred + withdrawalTotal)}",
                    fontSize = 13.sp,
                    color = ColorExpense,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Legend details
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            LegendItem(label = "Pendapatan", color = ColorIncome)
            Spacer(modifier = Modifier.width(12.dp))
            LegendItem(label = "Modal", color = ColorCapital)
            Spacer(modifier = Modifier.width(12.dp))
            LegendItem(label = "Belanja", color = ColorExpense)
            Spacer(modifier = Modifier.width(12.dp))
            LegendItem(label = "Ambilan", color = ColorWithdrawal)
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun InteractiveCategoryDonutChart(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier
) {
    val expenses = transactions.filter { it.type == "EXPENSE" }
    val categoriesMap = expenses.groupBy { it.category }.mapValues { entry ->
        entry.value.sumOf { it.amount }
    }.filter { it.value > 0 }

    val totalExpense = categoriesMap.values.sum()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = "Pecahan Kategori Belanja",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Pembahagian perbelanjaan semasa",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (categoriesMap.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tiada rekod belanja dikesan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Animated Donut Chart
                var triggerAnimation by remember { mutableStateOf(false) }
                LaunchedEffect(transactions) {
                    triggerAnimation = true
                }

                val animatedProgress by animateFloatAsState(
                    targetValue = if (triggerAnimation) 1f else 0F,
                    animationSpec = tween(durationMillis = 1000)
                )

                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val colorsList = listOf(
                        Color(0xFFEF4444), // Red
                        Color(0xFFF59E0B), // Yellow/Amber
                        Color(0xFF3B82F6), // Blue
                        Color(0xFF8B5CF6), // Purple
                        Color(0xFFEC4899), // Pink
                        Color(0xFF10B981), // Emerald
                        Color(0xFF06B6D4), // Cyan
                        Color(0xFF6B7280)  // Gray
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        var startAngle = -90f
                        val gapAngle = 1f // spacer between slices

                        categoriesMap.entries.forEachIndexed { index, entry ->
                            val proportion = (entry.value / totalExpense).toFloat()
                            val sweepAngle = proportion * 360f

                            if (sweepAngle > 0) {
                                drawArc(
                                    color = colorsList[index % colorsList.size],
                                    startAngle = startAngle,
                                    sweepAngle = (sweepAngle - gapAngle) * animatedProgress,
                                    useCenter = false,
                                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                                )
                                startAngle += sweepAngle
                            }
                        }
                    }

                    // Inside texts
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Jumlah", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "RM${String.format("%.0f", totalExpense)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Legend List
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    val colorsList = listOf(
                        Color(0xFFEF4444),
                        Color(0xFFF59E0B),
                        Color(0xFF3B82F6),
                        Color(0xFF8B5CF6),
                        Color(0xFFEC4899),
                        Color(0xFF10B981),
                        Color(0xFF06B6D4),
                        Color(0xFF6B7280)
                    )

                    categoriesMap.entries.take(5).forEachIndexed { index, entry ->
                        val percent = (entry.value / totalExpense) * 100
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(colorsList[index % colorsList.size], RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${entry.key} (${String.format("%.0f", percent)}%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1F)
                            )
                            Text(
                                text = "RM${String.format("%.0f", entry.value)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (categoriesMap.size > 5) {
                        Text(
                            text = "+ ${categoriesMap.size - 5} kategori lain",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
