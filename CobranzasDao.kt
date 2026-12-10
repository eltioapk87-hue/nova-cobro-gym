package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CobranzasDao {
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id")
    fun getClientById(id: Long): Flow<ClientEntity?>

    @Query("SELECT * FROM clients WHERE id = :id LIMIT 1")
    suspend fun getClientByIdDirect(id: Long): ClientEntity?

    @Query("SELECT * FROM clients WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun getClientByNameDirect(name: String): ClientEntity?

    @Query("SELECT COUNT(*) FROM clients")
    suspend fun getClientsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClients(clients: List<ClientEntity>): List<Long>

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    @Query("DELETE FROM clients WHERE id = :id")
    suspend fun deleteClientById(id: Long)

    @Query("SELECT * FROM payments ORDER BY date DESC")
    fun getAllPayments(): Flow<List<PaymentRecordEntity>>

    @Query("SELECT * FROM payments WHERE clientId = :clientId ORDER BY date DESC")
    fun getPaymentsForClient(clientId: Long): Flow<List<PaymentRecordEntity>>

    @Query("SELECT * FROM payments WHERE date >= :startOfDay AND date <= :endOfDay ORDER BY date DESC")
    fun getPaymentsBetween(startOfDay: Long, endOfDay: Long): Flow<List<PaymentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<PaymentRecordEntity>): List<Long>

    @Delete
    suspend fun deletePayment(payment: PaymentRecordEntity)

    @Query("DELETE FROM payments WHERE clientId = :clientId")
    suspend fun deletePaymentsForClient(clientId: Long)

    @Query("DELETE FROM clients")
    suspend fun clearAllClients()

    @Query("DELETE FROM payments")
    suspend fun clearAllPayments()

    @Query("SELECT * FROM body_measurements WHERE clientId = :clientId ORDER BY date DESC")
    fun getMeasurementsForClient(clientId: Long): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurements(measurements: List<BodyMeasurementEntity>): List<Long>

    @Delete
    suspend fun deleteMeasurement(measurement: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements WHERE clientId = :clientId")
    suspend fun deleteMeasurementsForClient(clientId: Long)

    @Query("DELETE FROM body_measurements")
    suspend fun clearAllMeasurements()

    // WhatsApp Reminders & History
    @Query("SELECT * FROM whatsapp_reminders ORDER BY createdAt DESC")
    fun getAllWhatsAppReminders(): Flow<List<WhatsAppReminderEntity>>

    @Query("SELECT * FROM whatsapp_reminders WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getWhatsAppRemindersForClient(clientId: Long): Flow<List<WhatsAppReminderEntity>>

    @Query("SELECT * FROM whatsapp_reminders WHERE clientId = :clientId AND dueDateKey = :dueDateKey AND type IN ('PROXIMO_VENCIMIENTO', 'CUOTA_VENCIDA') ORDER BY createdAt DESC LIMIT 1")
    suspend fun findReminderForDueDate(clientId: Long, dueDateKey: Long): WhatsAppReminderEntity?

    @Query("SELECT * FROM whatsapp_reminders WHERE paymentId = :paymentId AND type = 'AGRADECIMIENTO' LIMIT 1")
    suspend fun findThankYouForPayment(paymentId: Long): WhatsAppReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWhatsAppReminder(reminder: WhatsAppReminderEntity): Long

    @Update
    suspend fun updateWhatsAppReminder(reminder: WhatsAppReminderEntity)

    @Delete
    suspend fun deleteWhatsAppReminder(reminder: WhatsAppReminderEntity)

    @Query("DELETE FROM whatsapp_reminders WHERE clientId = :clientId")
    suspend fun deleteRemindersForClient(clientId: Long)

    @Query("UPDATE clients SET remindersEnabled = :enabled WHERE id = :clientId")
    suspend fun updateClientRemindersEnabled(clientId: Long, enabled: Boolean)

    @Query("SELECT * FROM clients ORDER BY name ASC")
    suspend fun getAllClientsDirect(): List<ClientEntity>

    @Query("SELECT * FROM payments ORDER BY date DESC")
    suspend fun getAllPaymentsDirect(): List<PaymentRecordEntity>

    @Query("SELECT * FROM body_measurements ORDER BY date DESC")
    suspend fun getAllMeasurementsDirect(): List<BodyMeasurementEntity>

    @Query("SELECT * FROM whatsapp_reminders ORDER BY createdAt DESC")
    suspend fun getAllWhatsAppRemindersDirect(): List<WhatsAppReminderEntity>

    @Query("UPDATE clients SET ownerUid = :ownerUid WHERE ownerUid = ''")
    suspend fun claimUnownedClients(ownerUid: String)

    @Query("UPDATE payments SET ownerUid = :ownerUid WHERE ownerUid = ''")
    suspend fun claimUnownedPayments(ownerUid: String)

    @Query("UPDATE body_measurements SET ownerUid = :ownerUid WHERE ownerUid = ''")
    suspend fun claimUnownedMeasurements(ownerUid: String)

    @Query("UPDATE whatsapp_reminders SET ownerUid = :ownerUid WHERE ownerUid = ''")
    suspend fun claimUnownedReminders(ownerUid: String)

    @Query("DELETE FROM body_measurements WHERE ownerUid = :ownerUid")
    suspend fun deleteMeasurementsByOwner(ownerUid: String)

    @Query("DELETE FROM payments WHERE ownerUid = :ownerUid")
    suspend fun deletePaymentsByOwner(ownerUid: String)

    @Query("DELETE FROM whatsapp_reminders WHERE ownerUid = :ownerUid")
    suspend fun deleteRemindersByOwner(ownerUid: String)

    @Query("DELETE FROM clients WHERE ownerUid = :ownerUid")
    suspend fun deleteClientsByOwner(ownerUid: String)

    @Query("DELETE FROM whatsapp_reminders")
    suspend fun clearAllReminders()
}
