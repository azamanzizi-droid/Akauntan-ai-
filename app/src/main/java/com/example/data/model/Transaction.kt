package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val description: String,
    val amount: Double,
    val type: String, // INCOME, EXPENSE, CAPITAL, WITHDRAWAL
    val category: String, // e.g. "Jualan", "Gaji", "Sewa", "Utiliti", "Perpajakan", "Modal", "Ambilan", "Lain-lain"
    val paymentMethod: String, // e.g. "Tunai", "Bank", "Kad"
    val date: Long = System.currentTimeMillis()
)
