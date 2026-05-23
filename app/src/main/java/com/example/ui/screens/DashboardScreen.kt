package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessViewModel
import com.example.ui.components.InteractiveCashflowBarChart
import com.example.ui.components.InteractiveCategoryDonutChart

@Composable
fun DashboardScreen(
    viewModel: BusinessViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.dashboardState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Welcoming & Overview Headers
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AKAUNTAN AI",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Pentas Utama",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.seedDemoData() },
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                        .testTag("seed_demo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat Demo Data",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MY",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Key Metric Grid: Net Profit & Net Cash Flow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Net Profit Card
            MetricSummaryCard(
                title = "Untung / Rugi Bersih",
                amount = state.netProfit,
                icon = Icons.Default.TrendingUp,
                iconBg = if (state.netProfit >= 0) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                iconColor = if (state.netProfit >= 0) Color(0xFF059669) else Color(0xFFDC2626),
                subtitle = "Format: Hasil - Belanja",
                modifier = Modifier.weight(1f)
            )

            // Net Cash Flow Card
            MetricSummaryCard(
                title = "Aliran Tunai Bersih",
                amount = state.netCashFlow,
                icon = Icons.Default.AccountBalanceWallet,
                iconBg = if (state.netCashFlow >= 0) Color(0xFFDBEAFE) else Color(0xFFFEF3C7),
                iconColor = if (state.netCashFlow >= 0) Color(0xFF2563EB) else Color(0xFFD97706),
                subtitle = "Format: Tunai Masuk - Keluar",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ledger Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SmallMetricLabel(title = "Hasil (Income)", amount = state.totalIncome, color = Color(0xFF10B981))
                Spacer(modifier = Modifier.height(6.dp))
                SmallMetricLabel(title = "Modal Disuntik", amount = state.totalCapital, color = Color(0xFF3B82F6))
            }
            Column(modifier = Modifier.weight(1f)) {
                SmallMetricLabel(title = "Belanja (Expense)", amount = state.totalExpense, color = Color(0xFFF43F5E))
                Spacer(modifier = Modifier.height(6.dp))
                SmallMetricLabel(title = "Ambilan Pemilik", amount = state.totalWithdrawal, color = Color(0xFFF59E0B))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Custom drawn interactive charts
        InteractiveCashflowBarChart(
            transactions = state.transactions,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        InteractiveCategoryDonutChart(
            transactions = state.transactions,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Receivables and Payables Overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Status Bil & Komitmen Menanti",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(imageVector = Icons.Default.Info, contentDescription = "Selesai", tint = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "Belum Terima (Receivable)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "RM${String.format("%.2f", state.receivablesPending)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF3B82F6)
                        )
                    }
                    Column {
                        Text(text = "Belum Bayar (Payable)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "RM${String.format("%.2f", state.payablesPending)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFF43F5E)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Reset and clear tools section
        TextButton(
            onClick = { viewModel.resetAllData() },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .testTag("reset_all_data_button")
        ) {
            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Dibersihkan")
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Padam & Kosongkan Semua Lejar", fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun MetricSummaryCard(
    title: String,
    amount: Double,
    icon: ImageVector,
    iconBg: Color,
    iconColor: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(iconBg, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = "RM${String.format("%.2f", amount)}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = if (amount >= 0) MaterialTheme.colorScheme.primary else Color(0xFFF43F5E)
                )
                Text(
                    text = subtitle,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun SmallMetricLabel(
    title: String,
    amount: Double,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            Text(
                text = "RM${String.format("%.2f", amount)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
