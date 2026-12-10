package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val phone: String = "",
    val joinDate: Long = System.currentTimeMillis(),
    val membershipType: String = "MENSUAL", // QUINCENAL, MENSUAL, SEMANAL, DIARIO, PERSONALIZADO
    val membershipFee: Double = 500.0, // Monto de cuota / membresía
    val paidAmount: Double = 0.0, // Histórico acumulado pagado
    val lastPaymentDate: Long = 0L, // Fecha de último pago
    val nextDueDate: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000), // Próxima fecha de pago
    val notes: String = "",
    val status: String = "ACTIVO", // ACTIVO, INACTIVO
    val isPaidToday: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val remindersEnabled: Boolean = true,
    val ownerUid: String = ""
) {
    // Determine gym membership status based on due date
    fun getGymStatus(todayStartMillis: Long): GymClientStatus {
        val threeDaysInFuture = todayStartMillis + (3L * 24 * 60 * 60 * 1000)
        return when {
            status == "INACTIVO" -> GymClientStatus.INACTIVO
            nextDueDate < todayStartMillis -> GymClientStatus.VENCIDO
            nextDueDate <= threeDaysInFuture -> GymClientStatus.PROXIMO_A_VENCER
            else -> GymClientStatus.AL_DIA
        }
    }
}

enum class GymClientStatus(val label: String) {
    AL_DIA("Al día"),
    PROXIMO_A_VENCER("Próximo a vencer"),
    VENCIDO("Vencido"),
    INACTIVO("Inactivo")
}
