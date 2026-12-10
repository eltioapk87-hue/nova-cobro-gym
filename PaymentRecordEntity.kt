package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val clientId: Long,
    val clientName: String,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val membershipType: String = "MENSUAL",
    val paymentMethod: String = "EFECTIVO", // EFECTIVO, TRANSFERENCIA, TARJETA, OTRO
    val previousDueDate: Long = 0L,
    val nextDueDateAfter: Long = 0L,
    val note: String = "",
    val ownerUid: String = ""
)
