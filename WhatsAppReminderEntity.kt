package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object WhatsAppReminderType {
    const val PROXIMO_VENCIMIENTO = "PROXIMO_VENCIMIENTO"
    const val CUOTA_VENCIDA = "CUOTA_VENCIDA"
    const val AGRADECIMIENTO = "AGRADECIMIENTO"
}

object WhatsAppReminderStatus {
    const val PREPARADO = "PREPARADO"
    const val ABIERTO_EN_WHATSAPP = "ABIERTO_EN_WHATSAPP"
    const val CONFIRMADO_ENVIADO = "CONFIRMADO_ENVIADO"
}

@Entity(
    tableName = "whatsapp_reminders",
    indices = [
        Index(value = ["clientId"]),
        Index(value = ["dueDateKey"]),
        Index(value = ["status"])
    ]
)
data class WhatsAppReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val clientId: Long,
    val clientName: String,
    val clientPhone: String,
    val type: String, // PROXIMO_VENCIMIENTO, CUOTA_VENCIDA, AGRADECIMIENTO
    val status: String = WhatsAppReminderStatus.PREPARADO, // PREPARADO, ABIERTO_EN_WHATSAPP, CONFIRMADO_ENVIADO
    val message: String,
    val amount: Double,
    val dueDateMillis: Long,
    val dueDateKey: Long, // Start of day in America/Santo_Domingo for duplicate prevention per due date
    val paymentId: Long = 0L,
    val paymentDateMillis: Long = 0L,
    val nextDueDateMillis: Long = 0L,
    val pendingOffline: Boolean = false,
    val createdAt: Long = SantoDomingoTime.nowMillis(),
    val openedAt: Long = 0L,
    val confirmedSentAt: Long = 0L,
    val ownerUid: String = ""
)
