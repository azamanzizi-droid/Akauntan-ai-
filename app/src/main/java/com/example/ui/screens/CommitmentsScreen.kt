package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessViewModel
import com.example.data.model.Commitment
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CommitmentsScreen(
    viewModel: BusinessViewModel,
    modifier: Modifier = Modifier
) {
    val commitments by viewModel.commitments.collectAsState()
    var isIncomingTab by remember { mutableStateOf(false) } // false = Hutang Kita (Payable), true = Hutang Pelanggan (Receivable)
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCommitmentToPay by remember { mutableStateOf<Commitment?>(null) }

    // Filtered lists
    val filteredCommitments = remember(commitments, isIncomingTab) {
        commitments.filter { it.isIncoming == isIncomingTab }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Screen Header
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
                        text = "Bil & Komitmen",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("tambah_komitmen_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Baru", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-Navigation Tabs between payable and receivable
            TabRow(
                selectedTabIndex = if (isIncomingTab) 1 else 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = !isIncomingTab,
                    onClick = { isIncomingTab = false },
                    modifier = Modifier.testTag("tab_payable")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowOutward, contentDescription = null, tint = Color(0xFFF43F5E))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Belum Bayar (Payable)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Tab(
                    selected = isIncomingTab,
                    onClick = { isIncomingTab = true },
                    modifier = Modifier.testTag("tab_receivable")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CallReceived, contentDescription = null, tint = Color(0xFF10B981))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Belum Terima (Receivable)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Commitments List
            if (filteredCommitments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Upcoming,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tiada bil atau komitmen berjadual.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredCommitments, key = { it.id }) { commit ->
                        CommitmentItemRow(
                            commitment = commit,
                            onPayClick = { selectedCommitmentToPay = commit },
                            onDeleteClick = { viewModel.deleteCommitment(commit.id) }
                        )
                    }
                }
            }
        }

        // Add Commitment Dialog
        if (showAddDialog) {
            AddCommitmentDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, amount, isIncoming, category, daysOffset ->
                    val dueDateMs = System.currentTimeMillis() + (daysOffset * 24 * 60 * 60 * 1000L)
                    viewModel.insertCommitment(name, amount, dueDateMs, isIncoming, category)
                    showAddDialog = false
                }
            )
        }

        // Process Commitment Payment Dialog
        selectedCommitmentToPay?.let { commit ->
            PayCommitmentDialog(
                commitment = commit,
                onDismiss = { selectedCommitmentToPay = null },
                onConfirmPaid = { method ->
                    viewModel.payCommitment(commit, method)
                    selectedCommitmentToPay = null
                }
            )
        }
    }
}

@Composable
fun CommitmentItemRow(
    commitment: Commitment,
    onPayClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val formattedDate = remember(commitment.dueDate) { dateFormat.format(Date(commitment.dueDate)) }

    val daysLeft = ((commitment.dueDate - System.currentTimeMillis()) / (24 * 60 * 60 * 1000L)).toInt()

    val cardColor = if (commitment.status == "PAID") {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("commitment_row_${commitment.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Details
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = commitment.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (commitment.status == "PAID") MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = commitment.category,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Due: $formattedDate",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (commitment.status == "PENDING") {
                            val alertColor = when {
                                daysLeft < 0 -> Color(0xFFEF4444) // Overdue RED
                                daysLeft <= 2 -> Color(0xFFF59E0B) // Amber
                                else -> MaterialTheme.colorScheme.secondary
                            }
                            val alertLabel = when {
                                daysLeft < 0 -> "TERLEWAT ${-daysLeft} HARI"
                                daysLeft == 0 -> "HARI INI!"
                                else -> "$daysLeft hari lagi"
                            }
                            Text(
                                text = "• $alertLabel",
                                fontSize = 11.sp,
                                color = alertColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Right Amount & Status
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "RM${String.format("%.2f", commitment.amount)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = if (commitment.status == "PAID") MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (commitment.status == "PAID") Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (commitment.status == "PAID") "TELAH SELESAI" else "BELUM SELESAI",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (commitment.status == "PAID") Color(0xFF069669) else Color(0xFFDC2626)
                        )
                    }
                }
            }

            // Quick actions if pending
            if (commitment.status == "PENDING") {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Padam", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onPayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("pay_action_${commitment.id}")
                    ) {
                        Icon(
                            imageVector = if (commitment.isIncoming) Icons.Default.CurrencyExchange else Icons.Default.OfflinePin,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (commitment.isIncoming) "Terima Dana" else "Lunas Sekarang",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddCommitmentDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, amount: Double, isIncoming: Boolean, category: String, daysOffset: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var isIncoming by remember { mutableStateOf(false) } // Receivable vs Payable
    var category by remember { mutableStateOf("Utiliti") }
    var daysUntilDueStr by remember { mutableStateOf("7") } // Days from now

    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val categories = if (isIncoming) {
        listOf("Jualan", "Katering", "Servis", "Lain-lain")
    } else {
        listOf("Utiliti", "Gaji", "Sewa", "Pemasaran", "Runcit & Stok", "Alat Pejabat", "Lain-lain")
    }

    LaunchedEffect(isIncoming) {
        category = categories.first()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Rancang Bil / Komitmen Baru", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Selection Switch between Payable and Receivable
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { isIncoming = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isIncoming) Color(0xFFFDE8E8) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (!isIncoming) Color(0xFF9B1C1C) else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_payable")
                    ) {
                        Text(text = "Belum Bayar", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    Button(
                        onClick = { isIncoming = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isIncoming) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isIncoming) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_receivable")
                    ) {
                        Text(text = "Belum Terima", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Komitmen/Invois") },
                    placeholder = { Text("cth: 'Gaji Fatimah' atau 'Invois Restoran Amin'") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_input_name"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Jumlah (RM)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bill_input_amount"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = daysUntilDueStr,
                        onValueChange = { daysUntilDueStr = it },
                        label = { Text("Tempoh (Hari)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("cth: 7") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bill_input_days"),
                        singleLine = true
                    )
                }

                // Category Selection
                Text(text = "Kategori", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                var expandedCat by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        .clickable { expandedCat = true }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(text = category, fontSize = 13.sp)
                    DropdownMenu(
                        expanded = expandedCat,
                        onDismissRequest = { expandedCat = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }

                if (hasError) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull()
                    val days = daysUntilDueStr.toIntOrNull()
                    if (amt == null || amt <= 0) {
                        errorMessage = "Sila masukkan jumlah bil RM yang sah."
                        hasError = true
                    } else if (name.isBlank()) {
                        errorMessage = "Sila berikan nama/tajuk komitmen."
                        hasError = true
                    } else if (days == null || days < 0) {
                        errorMessage = "Sila masukkan hari tempoh (0 atau lebih) yang sah."
                        hasError = true
                    } else {
                        hasError = false
                        onAdd(name.trim(), amt, isIncoming, category, days)
                    }
                },
                modifier = Modifier.testTag("submit_bill_commitment")
            ) {
                Text(text = "Simpan Jadual")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal")
            }
        }
    )
}

@Composable
fun PayCommitmentDialog(
    commitment: Commitment,
    onDismiss: () -> Unit,
    onConfirmPaid: (paymentMethod: String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("Bank") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Selesaikan Pembayaran", fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Sahkan bahawa bil \"${commitment.name}\" bernilai RM${String.format("%.2f", commitment.amount)} telah dijelaskan secara penuh.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Sistem akan melabel bil ini sebagai 'TELAH SELESAI' dan memasukkan catatan perakaunan yang sepadan secara automatik ke dalam lejar akaun perniagaan anda.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(text = "Pilih Mod Transaksi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val methods = listOf("Tunai", "Bank", "Kad")
                    methods.forEach { method ->
                        Button(
                            onClick = { selectedMethod = method },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedMethod == method) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selectedMethod == method) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = method, fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPaid(selectedMethod) },
                modifier = Modifier.testTag("confirm_pembayaran_action")
            ) {
                Text(text = "Sahkan Selesai")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal")
            }
        }
    )
}
