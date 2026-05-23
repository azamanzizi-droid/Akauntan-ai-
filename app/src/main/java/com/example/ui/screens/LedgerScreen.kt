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
import com.example.data.model.Transaction
import com.example.ui.components.ColorCapital
import com.example.ui.components.ColorExpense
import com.example.ui.components.ColorIncome
import com.example.ui.components.ColorWithdrawal
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LedgerScreen(
    viewModel: BusinessViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsState()
    var selectedFilter by remember { mutableStateOf("SEMUA") } // SEMUA, MASUK, KELUAR
    var showAddDialog by remember { mutableStateOf(false) }

    // Filtered transaction lists
    val filteredTransactions = remember(transactions, selectedFilter) {
        when (selectedFilter) {
            "MASUK" -> transactions.filter { it.type == "INCOME" || it.type == "CAPITAL" }
            "KELUAR" -> transactions.filter { it.type == "EXPENSE" || it.type == "WITHDRAWAL" }
            else -> transactions
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Row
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
                        text = "Lejar Perniagaan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("tambah_transaksi_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Daftar Rekod", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "SEMUA",
                    onClick = { selectedFilter = "SEMUA" },
                    label = { Text("Semua") },
                    modifier = Modifier.testTag("filter_semua")
                )
                FilterChip(
                    selected = selectedFilter == "MASUK",
                    onClick = { selectedFilter = "MASUK" },
                    label = { Text("Wang Masuk") },
                    modifier = Modifier.testTag("filter_masuk")
                )
                FilterChip(
                    selected = selectedFilter == "KELUAR",
                    onClick = { selectedFilter = "KELUAR" },
                    label = { Text("Wang Keluar") },
                    modifier = Modifier.testTag("filter_keluar")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Ledger List
            if (filteredTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tiada rekod lejar ditemui.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tap 'Tambah Rekod' untuk merekod transaksi baru.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTransactions, key = { it.id }) { tx ->
                        LedgerRowItem(
                            transaction = tx,
                            onDelete = { viewModel.deleteTransaction(tx.id) }
                        )
                    }
                }
            }
        }

        // Add Transaction Dialog
        if (showAddDialog) {
            AddTransactionDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { desc, amount, type, category, method ->
                    viewModel.insertTransaction(desc, amount, type, category, method)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun LedgerRowItem(
    transaction: Transaction,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val formattedDate = remember(transaction.date) { dateFormat.format(Date(transaction.date)) }

    val (badgeText, badgeColor, prefixIcon) = when (transaction.type) {
        "INCOME" -> Triple("PENDAPATAN", ColorIncome, "+")
        "EXPENSE" -> Triple("BELANJA", ColorExpense, "-")
        "CAPITAL" -> Triple("MODAL", ColorCapital, "+")
        "WITHDRAWAL" -> Triple("AMBILAN", ColorWithdrawal, "-")
        else -> Triple("LAIN", Color.Gray, "")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ledger_item_${transaction.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual indicator colored bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .background(badgeColor, RoundedCornerShape(2.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Details Column
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = transaction.description,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    // Mini badge for category
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = transaction.category,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = formattedDate, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "•  ${transaction.paymentMethod}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Amount Column & Delete Action
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "$prefixIcon RM${String.format("%.2f", transaction.amount)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = badgeColor
                )
                Text(
                    text = badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeColor.copy(alpha = 0.8f)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Padam",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onAdd: (description: String, amount: Double, type: String, category: String, method: String) -> Unit
) {
    var desc by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("INCOME") } // INCOME, EXPENSE, CAPITAL, WITHDRAWAL
    var selectedCategory by remember { mutableStateOf("Jualan") }
    var selectedMethod by remember { mutableStateOf("Bank") }

    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val categories = when (selectedType) {
        "INCOME" -> listOf("Jualan", "Katering", "Komisyen", "Hasil Pelaburan", "Lain-lain")
        "EXPENSE" -> listOf("Sewa", "Gaji", "Utiliti", "Pemasaran", "Runcit & Stok", "Petrol & Logistik", "Alatan Pejabat", "Lain-lain")
        "CAPITAL" -> listOf("Modal Asal", "Suntikan Tambahan", "Lain-lain")
        else -> listOf("Ambilan Peribadi", "Cukai", "Lain-lain")
    }

    // Automatically set default category when type transitions
    LaunchedEffect(selectedType) {
        selectedCategory = categories.first()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Rekod Transaksi Baru", fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Type segmented picker
                Text(text = "Jenis Transaksi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val types = listOf(
                        "INCOME" to "Masuk",
                        "EXPENSE" to "Belaja",
                        "CAPITAL" to "Modal",
                        "WITHDRAWAL" to "Ambilan"
                    )
                    types.forEach { (typeKey, label) ->
                        Button(
                            onClick = { selectedType = typeKey },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedType == typeKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (selectedType == typeKey) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("type_picker_$typeKey")
                        ) {
                            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Amount Section
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Jumlah (RM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_amount"),
                    singleLine = true
                )

                // Description
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Keterangan / Butiran") },
                    placeholder = { Text("cth: 'Bayar sewa meja Mei'") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_desc"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Category Selection Component
                    Column(modifier = Modifier.weight(1f)) {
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
                            Text(text = selectedCategory, fontSize = 13.sp)
                            DropdownMenu(
                                expanded = expandedCat,
                                onDismissRequest = { expandedCat = false }
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            selectedCategory = cat
                                            expandedCat = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Payment Method component
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Mod Penerimaan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        var expandedMethod by remember { mutableStateOf(false) }
                        val methods = listOf("Tunai", "Bank", "Kad")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                                .clickable { expandedMethod = true }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(text = selectedMethod, fontSize = 13.sp)
                            DropdownMenu(
                                expanded = expandedMethod,
                                onDismissRequest = { expandedMethod = false }
                            ) {
                                methods.forEach { meth ->
                                    DropdownMenuItem(
                                        text = { Text(meth) },
                                        onClick = {
                                            selectedMethod = meth
                                            expandedMethod = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (hasError) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull()
                    if (amt == null || amt <= 0) {
                        errorMessage = "Sila masukkan jumlah wang (angka positif) yang sah."
                        hasError = true
                    } else if (desc.isBlank()) {
                        errorMessage = "Sila masukkan keterangan transaksi."
                        hasError = true
                    } else {
                        hasError = false
                        onAdd(desc.trim(), amt, selectedType, selectedCategory, selectedMethod)
                    }
                },
                modifier = Modifier.testTag("submit_transaction")
            ) {
                Text(text = "Rekodkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal")
            }
        }
    )
}
