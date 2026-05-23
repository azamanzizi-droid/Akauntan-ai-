package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "commitments")
data class Commitment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amount: Double,
    val dueDate: Long,
    val status: String, // PENDING (Belum Bayar), PAID (Telah Bayar)
    val isIncoming: Boolean, // true = Akaun Belum Terima (Incoming/Receivable), false = Akaun Belum Bayar (Outgoing/Payable)
    val category: String
)
