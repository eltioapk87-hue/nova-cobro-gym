package com.example.data

import com.example.util.WhatsAppHelper
import kotlinx.coroutines.flow.Flow

sealed class PrepareReminderResult {
    data class Ready(val reminder: WhatsAppReminderEntity, val alreadyExisted: Boolean) : PrepareReminderResult()
    data class AlreadyConfirmed(val reminder: WhatsAppReminderEntity) : PrepareReminderResult()
    data class DisabledForClient(val client: ClientEntity) : PrepareReminderResult()
}

class CobranzasRepository(private val dao: CobranzasDao) {

    val allClients: Flow<List<ClientEntity>> = dao.getAllClients()
    val allPayments: Flow<List<PaymentRecordEntity>> = dao.getAllPayments()
    val allWhatsAppReminders: Flow<List<WhatsAppReminderEntity>> = dao.getAllWhatsAppReminders()

    fun getClientById(id: Long): Flow<ClientEntity?> = dao.getClientById(id)

    suspend fun getClientDirect(id: Long, name: String = ""): ClientEntity? {
        if (id > 0) {
            val byId = dao.getClientByIdDirect(id)
            if (byId != null) return byId
        }
        val cleanName = name.trim()
        if (cleanName.isNotBlank()) {
            val byName = dao.getClientByNameDirect(cleanName)
            if (byName != null) return byName
        }
        return null
    }

    fun getMeasurementsForClient(clientId: Long): Flow<List<BodyMeasurementEntity>> =
        dao.getMeasurementsForClient(clientId)

    suspend fun insertMeasurement(measurement: BodyMeasurementEntity): Long =
        dao.insertMeasurement(measurement)

    suspend fun deleteMeasurement(measurement: BodyMeasurementEntity) =
        dao.deleteMeasurement(measurement)

    fun getPaymentsForClient(clientId: Long): Flow<List<PaymentRecordEntity>> =
        dao.getPaymentsForClient(clientId)

    fun getTodayPayments(): Flow<List<PaymentRecordEntity>> {
        val (startOfDay, endOfDay) = getTodayRange()
        return dao.getPaymentsBetween(startOfDay, endOfDay)
    }

    suspend fun insertClient(client: ClientEntity): Long = dao.insertClient(client)

    suspend fun updateClient(client: ClientEntity) = dao.updateClient(client)

    suspend fun setClientRemindersEnabled(clientId: Long, enabled: Boolean) {
        dao.updateClientRemindersEnabled(clientId, enabled)
    }

    suspend fun deleteClient(client: ClientEntity) {
        dao.deleteMeasurementsForClient(client.id)
        dao.deletePaymentsForClient(client.id)
        dao.deleteRemindersForClient(client.id)
        dao.deleteClient(client)
    }

    suspend fun insertPayment(payment: PaymentRecordEntity): Long = dao.insertPayment(payment)

    /**
     * Registra un pago guardando la fecha/hora real del dispositivo en zona horaria
     * America/Santo_Domingo y calcula la próxima fecha de pago tomando como referencia
     * el día real en que se registró el pago y respetando la frecuencia del socio.
     */
    suspend fun recordPayment(
        client: ClientEntity,
        amount: Double,
        membershipType: String,
        paymentMethod: String = "EFECTIVO",
        note: String = "",
        paymentDate: Long = SantoDomingoTime.nowMillis()
    ): PaymentRecordEntity {
        val now = paymentDate
        val newPaidAmount = client.paidAmount + amount

        // Próxima fecha calculada desde la fecha real del pago en America/Santo_Domingo
        val nextDue = calculateNextDueDate(now, membershipType)

        val updatedClient = client.copy(
            paidAmount = newPaidAmount,
            membershipType = membershipType,
            status = "ACTIVO",
            isPaidToday = true,
            lastPaymentDate = now,
            nextDueDate = nextDue
        )
        dao.updateClient(updatedClient)

        val paymentRecord = PaymentRecordEntity(
            clientId = client.id,
            clientName = client.name,
            amount = amount,
            date = now,
            membershipType = membershipType,
            paymentMethod = paymentMethod,
            previousDueDate = client.nextDueDate,
            nextDueDateAfter = nextDue,
            note = note,
            ownerUid = client.ownerUid
        )
        val paymentId = dao.insertPayment(paymentRecord)
        return paymentRecord.copy(id = paymentId)
    }

    fun calculateNextDueDate(baseDate: Long, frequency: String): Long {
        return SantoDomingoTime.calculateNextDueDate(baseDate, frequency)
    }

    /**
     * Prepara o recupera un recordatorio para el socio y vencimiento actual,
     * evitando duplicados para el mismo vencimiento (`dueDateKey`).
     */
    suspend fun prepareOrGetReminderForClient(
        client: ClientEntity,
        gymName: String,
        reminderType: String
    ): PrepareReminderResult {
        if (!client.remindersEnabled) {
            return PrepareReminderResult.DisabledForClient(client)
        }

        val dueDateKey = SantoDomingoTime.getStartOfDay(client.nextDueDate)
        val existing = dao.findReminderForDueDate(client.id, dueDateKey)
        if (existing != null) {
            if (existing.status == WhatsAppReminderStatus.CONFIRMADO_ENVIADO) {
                return PrepareReminderResult.AlreadyConfirmed(existing)
            }
            val refreshedMessage = WhatsAppHelper.buildReminderMessage(client, gymName, reminderType)
            val refreshed = existing.copy(
                clientName = client.name,
                clientPhone = client.phone,
                type = reminderType,
                message = refreshedMessage,
                amount = client.membershipFee,
                dueDateMillis = client.nextDueDate
            )
            dao.updateWhatsAppReminder(refreshed)
            return PrepareReminderResult.Ready(refreshed, alreadyExisted = true)
        }

        val message = WhatsAppHelper.buildReminderMessage(client, gymName, reminderType)
        val created = WhatsAppReminderEntity(
            clientId = client.id,
            clientName = client.name,
            clientPhone = client.phone,
            type = reminderType,
            status = WhatsAppReminderStatus.PREPARADO,
            message = message,
            amount = client.membershipFee,
            dueDateMillis = client.nextDueDate,
            dueDateKey = dueDateKey,
            pendingOffline = false,
            createdAt = SantoDomingoTime.nowMillis(),
            ownerUid = client.ownerUid
        )
        val newId = dao.insertWhatsAppReminder(created)
        return PrepareReminderResult.Ready(created.copy(id = newId), alreadyExisted = false)
    }

    /**
     * Prepara automáticamente un mensaje de agradecimiento tras registrar un pago.
     * Si no hay conexión, lo guarda marcado en bandeja de pendientes offline (`pendingOffline = true`).
     */
    suspend fun prepareThankYouForPayment(
        client: ClientEntity,
        payment: PaymentRecordEntity,
        gymName: String,
        isOnline: Boolean
    ): WhatsAppReminderEntity? {
        if (!client.remindersEnabled) return null

        val existing = dao.findThankYouForPayment(payment.id)
        if (existing != null) return existing

        val message = WhatsAppHelper.buildThankYouMessage(
            clientName = client.name,
            gymName = gymName,
            payment = payment
        )
        val dueDateForKey = if (payment.nextDueDateAfter > 0L) payment.nextDueDateAfter else payment.date
        val entry = WhatsAppReminderEntity(
            clientId = client.id,
            clientName = client.name,
            clientPhone = client.phone,
            type = WhatsAppReminderType.AGRADECIMIENTO,
            status = WhatsAppReminderStatus.PREPARADO,
            message = message,
            amount = payment.amount,
            dueDateMillis = payment.nextDueDateAfter,
            dueDateKey = SantoDomingoTime.getStartOfDay(dueDateForKey),
            paymentId = payment.id,
            paymentDateMillis = payment.date,
            nextDueDateMillis = payment.nextDueDateAfter,
            pendingOffline = !isOnline,
            createdAt = SantoDomingoTime.nowMillis(),
            ownerUid = client.ownerUid
        )
        val id = dao.insertWhatsAppReminder(entry)
        return entry.copy(id = id)
    }

    suspend fun markReminderPendingOffline(reminder: WhatsAppReminderEntity): WhatsAppReminderEntity {
        val updated = reminder.copy(
            status = if (reminder.status == WhatsAppReminderStatus.CONFIRMADO_ENVIADO) {
                WhatsAppReminderStatus.CONFIRMADO_ENVIADO
            } else {
                WhatsAppReminderStatus.PREPARADO
            },
            pendingOffline = true
        )
        dao.updateWhatsAppReminder(updated)
        return updated
    }

    suspend fun markReminderOpenedInWhatsApp(reminder: WhatsAppReminderEntity): WhatsAppReminderEntity {
        val now = SantoDomingoTime.nowMillis()
        val updated = reminder.copy(
            status = if (reminder.status == WhatsAppReminderStatus.CONFIRMADO_ENVIADO) {
                WhatsAppReminderStatus.CONFIRMADO_ENVIADO
            } else {
                WhatsAppReminderStatus.ABIERTO_EN_WHATSAPP
            },
            pendingOffline = false,
            openedAt = if (reminder.openedAt > 0L) reminder.openedAt else now
        )
        dao.updateWhatsAppReminder(updated)
        return updated
    }

    suspend fun confirmReminderSentManually(reminder: WhatsAppReminderEntity): WhatsAppReminderEntity {
        val now = SantoDomingoTime.nowMillis()
        val updated = reminder.copy(
            status = WhatsAppReminderStatus.CONFIRMADO_ENVIADO,
            pendingOffline = false,
            openedAt = if (reminder.openedAt > 0L) reminder.openedAt else now,
            confirmedSentAt = now
        )
        dao.updateWhatsAppReminder(updated)
        return updated
    }

    suspend fun deleteWhatsAppReminder(reminder: WhatsAppReminderEntity) {
        dao.deleteWhatsAppReminder(reminder)
    }

    suspend fun getAllClientsDirect(): List<ClientEntity> =
        dao.getAllClientsDirect()

    suspend fun getAllPaymentsDirect(): List<PaymentRecordEntity> =
        dao.getAllPaymentsDirect()

    suspend fun getAllMeasurementsDirect(): List<BodyMeasurementEntity> =
        dao.getAllMeasurementsDirect()

    suspend fun getAllWhatsAppRemindersDirect(): List<WhatsAppReminderEntity> =
        dao.getAllWhatsAppRemindersDirect()

    suspend fun claimUnownedDataForOwner(uid: String) {
        if (uid.isBlank()) return
        dao.claimUnownedClients(uid)
        dao.claimUnownedPayments(uid)
        dao.claimUnownedMeasurements(uid)
        dao.claimUnownedReminders(uid)
    }

    /**
     * Deletes local records belonging strictly to [uid].
     * Unowned legacy/offline records (`ownerUid == ""`) are deleted ONLY when [includeUnownedLocalData]
     * is true (the deleting user owned/used the local workspace). Records explicitly tagged with a
     * different `ownerUid` are never touched.
     */
    suspend fun deleteLocalDataForAccount(uid: String, includeUnownedLocalData: Boolean) {
        if (uid.isNotBlank()) {
            dao.deleteMeasurementsByOwner(uid)
            dao.deletePaymentsByOwner(uid)
            dao.deleteRemindersByOwner(uid)
            dao.deleteClientsByOwner(uid)
        }
        if (includeUnownedLocalData) {
            dao.deleteMeasurementsByOwner("")
            dao.deletePaymentsByOwner("")
            dao.deleteRemindersByOwner("")
            dao.deleteClientsByOwner("")
        }
    }

    suspend fun clearDatabase() {
        dao.clearAllMeasurements()
        dao.clearAllPayments()
        dao.clearAllReminders()
        dao.clearAllClients()
    }

    companion object {
        fun getTodayRange(): Pair<Long, Long> {
            return SantoDomingoTime.getTodayRange()
        }
    }
}
