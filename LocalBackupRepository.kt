package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.roundToLong

data class LocalBackupPayload(
    val version: Int,
    val timestamp: Long,
    val gymName: String,
    val defaultMonthlyFee: Double?,
    val defaultBiweeklyFee: Double?,
    val isDarkMode: Boolean?,
    val clients: List<ClientEntity>,
    val payments: List<PaymentRecordEntity>,
    val measurements: List<BodyMeasurementEntity>,
    val reminders: List<WhatsAppReminderEntity>
)

data class LocalRestoreSummary(
    val clientsRestored: Int,
    val paymentsRestored: Int,
    val measurementsRestored: Int,
    val remindersRestored: Int,
    val duplicatesSkipped: Int
)

/**
 * Repositorio de copias de seguridad locales 100% independiente de Google,
 * Firebase Authentication, Firestore e Internet.
 *
 * Opera mediante archivos JSON estándar y Storage Access Framework (SAF)
 * para permitir guardar y restaurar fuera del almacenamiento privado de la app.
 */
class LocalBackupRepository {

    fun suggestedFileName(timestamp: Long = SantoDomingoTime.nowMillis()): String {
        val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", SantoDomingoTime.LOCALE).apply {
            timeZone = SantoDomingoTime.TIMEZONE
        }.format(Date(timestamp))
        return "NovaCobro_Backup_$dateStr.json"
    }

    suspend fun exportToDestinationUri(
        context: Context,
        destinationUri: Uri,
        json: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val stream = context.contentResolver.openOutputStream(destinationUri, "wt")
                ?: context.contentResolver.openOutputStream(destinationUri)
                ?: return@withContext Result.failure(
                    IllegalStateException("No se pudo abrir la ubicación seleccionada para guardar el archivo.")
                )
            stream.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            val displayLocation = resolveUriDisplayLocation(context, destinationUri)
            Result.success(displayLocation)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun readFromSourceUri(
        context: Context,
        sourceUri: Uri
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        try {
            val stream = context.contentResolver.openInputStream(sourceUri)
                ?: return@withContext Result.failure(
                    IllegalStateException("No se pudo leer el archivo seleccionado.")
                )
            val content = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val sourceLabel = resolveUriDisplayLocation(context, sourceUri)
            Result.success(content to sourceLabel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportShareableJsonFile(
        context: Context,
        json: String,
        timestamp: Long = SantoDomingoTime.nowMillis()
    ): Result<Pair<Uri, String>> = withContext(Dispatchers.IO) {
        try {
            val fileName = suggestedFileName(timestamp)
            val backupDir = File(context.filesDir, "backups")
            if (!backupDir.exists()) backupDir.mkdirs()

            val file = File(backupDir, fileName)
            FileOutputStream(file).use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            }

            val shareUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            Result.success(shareUri to "Compartido ($fileName)")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreIntoDatabase(
        db: AppDatabase,
        dao: CobranzasDao,
        payload: LocalBackupPayload,
        currentOwnerUid: String = "",
        gymPreferences: GymPreferences? = null,
        replaceExisting: Boolean = true
    ): Result<LocalRestoreSummary> = withContext(Dispatchers.IO) {
        try {
            val summary = db.withTransaction {
                if (replaceExisting) {
                    dao.clearAllMeasurements()
                    dao.clearAllPayments()
                    dao.clearAllReminders()
                    dao.clearAllClients()
                }

                val existingClients = dao.getAllClientsDirect().toMutableList()
                val existingPayments = dao.getAllPaymentsDirect().toMutableList()
                val existingMeasurements = dao.getAllMeasurementsDirect().toMutableList()
                val existingReminders = dao.getAllWhatsAppRemindersDirect().toMutableList()

                var duplicatesSkipped = 0
                val clientIdMap = mutableMapOf<Long, Long>()
                val clientNameIdMap = mutableMapOf<String, Long>()
                var clientsInserted = 0

                val clientKeys = existingClients.associateBy { clientNaturalKey(it) }.toMutableMap()

                for (backupClient in payload.clients) {
                    val key = clientNaturalKey(backupClient)
                    val already = clientKeys[key]
                    if (already != null) {
                        duplicatesSkipped++
                        if (backupClient.id > 0L) {
                            clientIdMap[backupClient.id] = already.id
                        }
                        clientNameIdMap[backupClient.name.trim().lowercase()] = already.id
                    } else {
                        val toInsert = backupClient.copy(
                            id = 0L, // Always allocate clean non-colliding ID
                            ownerUid = currentOwnerUid
                        )
                        val newId = dao.insertClient(toInsert)
                        val inserted = toInsert.copy(id = newId)
                        clientKeys[key] = inserted
                        existingClients.add(inserted)
                        clientsInserted++
                        if (backupClient.id > 0L) {
                            clientIdMap[backupClient.id] = newId
                        }
                        clientNameIdMap[backupClient.name.trim().lowercase()] = newId
                    }
                }

                val paymentKeys = existingPayments.associateBy { paymentNaturalKey(it) }.toMutableMap()
                val paymentIdMap = mutableMapOf<Long, Long>()
                var paymentsInserted = 0

                for (backupPayment in payload.payments) {
                    val resolvedClientId = clientIdMap[backupPayment.clientId]
                        ?: clientNameIdMap[backupPayment.clientName.trim().lowercase()]
                        ?: backupPayment.clientId
                    val normalized = backupPayment.copy(
                        id = 0L,
                        clientId = resolvedClientId,
                        ownerUid = currentOwnerUid
                    )
                    val key = paymentNaturalKey(normalized)
                    val alreadyPayment = paymentKeys[key]
                    if (alreadyPayment != null) {
                        duplicatesSkipped++
                        if (backupPayment.id > 0L) {
                            paymentIdMap[backupPayment.id] = alreadyPayment.id
                        }
                    } else {
                        val newPaymentId = dao.insertPayment(normalized)
                        val insertedPayment = normalized.copy(id = newPaymentId)
                        paymentKeys[key] = insertedPayment
                        existingPayments.add(insertedPayment)
                        paymentsInserted++
                        if (backupPayment.id > 0L) {
                            paymentIdMap[backupPayment.id] = newPaymentId
                        }
                    }
                }

                val validClientIds = existingClients.map { it.id }.toSet()
                val measurementKeys = existingMeasurements.map { measurementNaturalKey(it) }.toMutableSet()
                var measurementsInserted = 0

                for (backupMeasurement in payload.measurements) {
                    val resolvedClientId = clientIdMap[backupMeasurement.clientId]
                        ?: backupMeasurement.clientId
                    if (resolvedClientId !in validClientIds) {
                        continue
                    }
                    val normalized = backupMeasurement.copy(
                        id = 0L,
                        clientId = resolvedClientId,
                        ownerUid = currentOwnerUid
                    )
                    val key = measurementNaturalKey(normalized)
                    if (key in measurementKeys) {
                        duplicatesSkipped++
                    } else {
                        val newMId = dao.insertMeasurement(normalized)
                        measurementKeys.add(key)
                        existingMeasurements.add(normalized.copy(id = newMId))
                        measurementsInserted++
                    }
                }

                val reminderKeys = existingReminders.map { reminderNaturalKey(it) }.toMutableSet()
                var remindersInserted = 0

                for (backupReminder in payload.reminders) {
                    val resolvedClientId = clientIdMap[backupReminder.clientId]
                        ?: clientNameIdMap[backupReminder.clientName.trim().lowercase()]
                        ?: backupReminder.clientId
                    val resolvedPaymentId = if (backupReminder.paymentId > 0L) {
                        paymentIdMap[backupReminder.paymentId] ?: backupReminder.paymentId
                    } else {
                        0L
                    }
                    val normalized = backupReminder.copy(
                        id = 0L,
                        clientId = resolvedClientId,
                        paymentId = resolvedPaymentId,
                        ownerUid = currentOwnerUid
                    )
                    val key = reminderNaturalKey(normalized)
                    if (key in reminderKeys) {
                        duplicatesSkipped++
                    } else {
                        val newRId = dao.insertWhatsAppReminder(normalized)
                        reminderKeys.add(key)
                        existingReminders.add(normalized.copy(id = newRId))
                        remindersInserted++
                    }
                }

                LocalRestoreSummary(
                    clientsRestored = clientsInserted,
                    paymentsRestored = paymentsInserted,
                    measurementsRestored = measurementsInserted,
                    remindersRestored = remindersInserted,
                    duplicatesSkipped = duplicatesSkipped
                )
            }

            if (gymPreferences != null) {
                if (payload.gymName.isNotBlank()) {
                    gymPreferences.setGymName(payload.gymName)
                }
                if (payload.defaultMonthlyFee != null && payload.defaultBiweeklyFee != null) {
                    gymPreferences.setDefaultFees(payload.defaultMonthlyFee, payload.defaultBiweeklyFee)
                }
                payload.isDarkMode?.let { gymPreferences.setDarkMode(it) }
                gymPreferences.setDemoDataCleaned(true)
            }

            Result.success(summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val CURRENT_BACKUP_VERSION = 2

        fun buildJsonBackup(
            clients: List<ClientEntity>,
            payments: List<PaymentRecordEntity>,
            measurements: List<BodyMeasurementEntity>,
            reminders: List<WhatsAppReminderEntity>,
            gymName: String,
            defaultMonthlyFee: Double? = null,
            defaultBiweeklyFee: Double? = null,
            isDarkMode: Boolean? = null,
            timestamp: Long = SantoDomingoTime.nowMillis()
        ): String {
            val root = JSONObject()
            root.put("version", CURRENT_BACKUP_VERSION)
            root.put("appPackage", "com.aistudio.cobranzas.kxmp")
            root.put("timestamp", timestamp)
            root.put("gymName", gymName)

            val settingsObj = JSONObject()
            settingsObj.put("gymName", gymName)
            defaultMonthlyFee?.let { settingsObj.put("defaultMonthlyFee", it) }
            defaultBiweeklyFee?.let { settingsObj.put("defaultBiweeklyFee", it) }
            isDarkMode?.let { settingsObj.put("isDarkMode", it) }
            root.put("settings", settingsObj)

            val clientsArr = JSONArray()
            for (c in clients) {
                val obj = JSONObject()
                obj.put("id", c.id)
                obj.put("name", c.name)
                obj.put("phone", c.phone)
                obj.put("joinDate", c.joinDate)
                obj.put("membershipType", c.membershipType)
                obj.put("membershipFee", c.membershipFee)
                obj.put("paidAmount", c.paidAmount)
                obj.put("lastPaymentDate", c.lastPaymentDate)
                obj.put("nextDueDate", c.nextDueDate)
                obj.put("notes", c.notes)
                obj.put("status", c.status)
                obj.put("isPaidToday", c.isPaidToday)
                obj.put("createdAt", c.createdAt)
                obj.put("remindersEnabled", c.remindersEnabled)
                clientsArr.put(obj)
            }
            root.put("clients", clientsArr)

            val paymentsArr = JSONArray()
            for (p in payments) {
                val obj = JSONObject()
                obj.put("id", p.id)
                obj.put("clientId", p.clientId)
                obj.put("clientName", p.clientName)
                obj.put("amount", p.amount)
                obj.put("date", p.date)
                obj.put("membershipType", p.membershipType)
                obj.put("paymentMethod", p.paymentMethod)
                obj.put("previousDueDate", p.previousDueDate)
                obj.put("nextDueDateAfter", p.nextDueDateAfter)
                obj.put("note", p.note)
                paymentsArr.put(obj)
            }
            root.put("payments", paymentsArr)

            val measurementsArr = JSONArray()
            for (m in measurements) {
                val obj = JSONObject()
                obj.put("id", m.id)
                obj.put("clientId", m.clientId)
                obj.put("date", m.date)
                m.weight?.let { obj.put("weight", it) }
                m.chest?.let { obj.put("chest", it) }
                m.arm1?.let { obj.put("arm1", it) }
                m.arm2?.let { obj.put("arm2", it) }
                m.abdomen?.let { obj.put("abdomen", it) }
                m.glutes?.let { obj.put("glutes", it) }
                m.thigh1?.let { obj.put("thigh1", it) }
                m.thigh2?.let { obj.put("thigh2", it) }
                m.calf1?.let { obj.put("calf1", it) }
                m.calf2?.let { obj.put("calf2", it) }
                m.leg1?.let { obj.put("leg1", it) }
                m.leg2?.let { obj.put("leg2", it) }
                obj.put("mondayPlan", m.mondayPlan)
                obj.put("tuesdayPlan", m.tuesdayPlan)
                obj.put("wednesdayPlan", m.wednesdayPlan)
                obj.put("thursdayPlan", m.thursdayPlan)
                obj.put("fridayPlan", m.fridayPlan)
                obj.put("saturdayPlan", m.saturdayPlan)
                obj.put("notes", m.notes)
                measurementsArr.put(obj)
            }
            root.put("measurements", measurementsArr)

            val remindersArr = JSONArray()
            for (r in reminders) {
                val obj = JSONObject()
                obj.put("id", r.id)
                obj.put("clientId", r.clientId)
                obj.put("clientName", r.clientName)
                obj.put("clientPhone", r.clientPhone)
                obj.put("type", r.type)
                obj.put("status", r.status)
                obj.put("message", r.message)
                obj.put("amount", r.amount)
                obj.put("dueDateMillis", r.dueDateMillis)
                obj.put("dueDateKey", r.dueDateKey)
                obj.put("paymentId", r.paymentId)
                obj.put("paymentDateMillis", r.paymentDateMillis)
                obj.put("nextDueDateMillis", r.nextDueDateMillis)
                obj.put("pendingOffline", r.pendingOffline)
                obj.put("createdAt", r.createdAt)
                obj.put("openedAt", r.openedAt)
                obj.put("confirmedSentAt", r.confirmedSentAt)
                remindersArr.put(obj)
            }
            root.put("reminders", remindersArr)

            return root.toString()
        }

        fun validateAndParseJson(rawJson: String): Result<LocalBackupPayload> {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("El archivo seleccionado está vacío."))
            }

            val root = try {
                JSONObject(trimmed)
            } catch (e: Exception) {
                return Result.failure(IllegalArgumentException("El archivo no tiene formato JSON válido."))
            }

            if (!root.has("clients") || root.optJSONArray("clients") == null) {
                return Result.failure(
                    IllegalArgumentException("Estructura inválida: falta la lista de clientes de NOVA COBRO.")
                )
            }
            if (root.has("payments") && root.optJSONArray("payments") == null) {
                return Result.failure(
                    IllegalArgumentException("Estructura inválida: el formato de pagos está dañado.")
                )
            }
            if (root.has("measurements") && root.optJSONArray("measurements") == null) {
                return Result.failure(
                    IllegalArgumentException("Estructura inválida: el formato de mediciones está dañado.")
                )
            }
            if (root.has("reminders") && root.optJSONArray("reminders") == null) {
                return Result.failure(
                    IllegalArgumentException("Estructura inválida: el formato de recordatorios está dañado.")
                )
            }

            val version = root.optInt("version", 1)
            if (version <= 0) {
                return Result.failure(IllegalArgumentException("Versión de copia de seguridad no válida."))
            }

            val settingsObj = root.optJSONObject("settings")
            val gymName = settingsObj?.optString("gymName", "")?.takeIf { it.isNotBlank() }
                ?: root.optString("gymName", "Nova Cobro")
            val defaultMonthlyFee = settingsObj?.let {
                if (it.has("defaultMonthlyFee") && !it.isNull("defaultMonthlyFee")) it.optDouble("defaultMonthlyFee") else null
            }?.takeIf { it.isFinite() && it >= 0.0 }
            val defaultBiweeklyFee = settingsObj?.let {
                if (it.has("defaultBiweeklyFee") && !it.isNull("defaultBiweeklyFee")) it.optDouble("defaultBiweeklyFee") else null
            }?.takeIf { it.isFinite() && it >= 0.0 }
            val isDarkMode = settingsObj?.let {
                if (it.has("isDarkMode") && !it.isNull("isDarkMode")) it.optBoolean("isDarkMode") else null
            }
            val timestamp = root.optLong("timestamp", 0L)

            val clientsArr = root.getJSONArray("clients")
            val clients = mutableListOf<ClientEntity>()
            for (i in 0 until clientsArr.length()) {
                val c = clientsArr.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("Cliente inválido en posición ${i + 1}."))
                val name = c.optString("name", "").trim()
                if (name.isBlank()) {
                    return Result.failure(IllegalArgumentException("El cliente #${i + 1} no tiene nombre válido."))
                }
                val fee = c.optDouble("membershipFee", 500.0)
                val paid = c.optDouble("paidAmount", 0.0)
                if (!fee.isFinite() || fee < 0.0 || !paid.isFinite() || paid < 0.0) {
                    return Result.failure(IllegalArgumentException("Importe inválido en el cliente $name."))
                }
                clients.add(
                    ClientEntity(
                        id = c.optLong("id", 0L),
                        name = name,
                        phone = c.optString("phone", ""),
                        joinDate = c.optLong("joinDate", SantoDomingoTime.nowMillis()),
                        membershipType = c.optString("membershipType", "MENSUAL"),
                        membershipFee = fee,
                        paidAmount = paid,
                        lastPaymentDate = c.optLong("lastPaymentDate", 0L),
                        nextDueDate = c.optLong("nextDueDate", SantoDomingoTime.nowMillis()),
                        notes = c.optString("notes", ""),
                        status = c.optString("status", "ACTIVO"),
                        isPaidToday = c.optBoolean("isPaidToday", false),
                        createdAt = c.optLong("createdAt", SantoDomingoTime.nowMillis()),
                        remindersEnabled = c.optBoolean("remindersEnabled", true)
                    )
                )
            }

            val paymentsArr = root.optJSONArray("payments") ?: JSONArray()
            val payments = mutableListOf<PaymentRecordEntity>()
            for (i in 0 until paymentsArr.length()) {
                val p = paymentsArr.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("Pago inválido en posición ${i + 1}."))
                val amount = p.optDouble("amount", Double.NaN)
                val clientName = p.optString("clientName", "").trim()
                if (!amount.isFinite() || amount < 0.0 || clientName.isBlank()) {
                    return Result.failure(IllegalArgumentException("Datos de pago incompletos en posición ${i + 1}."))
                }
                payments.add(
                    PaymentRecordEntity(
                        id = p.optLong("id", 0L),
                        clientId = p.optLong("clientId", 0L),
                        clientName = clientName,
                        amount = amount,
                        date = p.optLong("date", SantoDomingoTime.nowMillis()),
                        membershipType = p.optString("membershipType", "MENSUAL"),
                        paymentMethod = p.optString("paymentMethod", "EFECTIVO"),
                        previousDueDate = p.optLong("previousDueDate", 0L),
                        nextDueDateAfter = p.optLong("nextDueDateAfter", 0L),
                        note = p.optString("note", "")
                    )
                )
            }

            val measurementsArr = root.optJSONArray("measurements") ?: JSONArray()
            val measurements = mutableListOf<BodyMeasurementEntity>()
            for (i in 0 until measurementsArr.length()) {
                val m = measurementsArr.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("Medición inválida en posición ${i + 1}."))
                fun optDoubleOrNull(key: String): Double? =
                    if (m.has(key) && !m.isNull(key)) m.optDouble(key).takeIf { it.isFinite() } else null

                measurements.add(
                    BodyMeasurementEntity(
                        id = m.optLong("id", 0L),
                        clientId = m.optLong("clientId", 0L),
                        date = m.optLong("date", SantoDomingoTime.nowMillis()),
                        weight = optDoubleOrNull("weight"),
                        chest = optDoubleOrNull("chest"),
                        arm1 = optDoubleOrNull("arm1"),
                        arm2 = optDoubleOrNull("arm2"),
                        abdomen = optDoubleOrNull("abdomen"),
                        glutes = optDoubleOrNull("glutes"),
                        thigh1 = optDoubleOrNull("thigh1"),
                        thigh2 = optDoubleOrNull("thigh2"),
                        calf1 = optDoubleOrNull("calf1"),
                        calf2 = optDoubleOrNull("calf2"),
                        leg1 = optDoubleOrNull("leg1"),
                        leg2 = optDoubleOrNull("leg2"),
                        mondayPlan = m.optString("mondayPlan", ""),
                        tuesdayPlan = m.optString("tuesdayPlan", ""),
                        wednesdayPlan = m.optString("wednesdayPlan", ""),
                        thursdayPlan = m.optString("thursdayPlan", ""),
                        fridayPlan = m.optString("fridayPlan", ""),
                        saturdayPlan = m.optString("saturdayPlan", ""),
                        notes = m.optString("notes", "")
                    )
                )
            }

            val remindersArr = root.optJSONArray("reminders") ?: JSONArray()
            val reminders = mutableListOf<WhatsAppReminderEntity>()
            for (i in 0 until remindersArr.length()) {
                val r = remindersArr.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("Recordatorio inválido en posición ${i + 1}."))
                val clientName = r.optString("clientName", "").trim()
                val message = r.optString("message", "")
                if (clientName.isBlank() && message.isBlank()) {
                    return Result.failure(IllegalArgumentException("Recordatorio incompleto en posición ${i + 1}."))
                }
                reminders.add(
                    WhatsAppReminderEntity(
                        id = r.optLong("id", 0L),
                        clientId = r.optLong("clientId", 0L),
                        clientName = clientName,
                        clientPhone = r.optString("clientPhone", ""),
                        type = r.optString("type", WhatsAppReminderType.PROXIMO_VENCIMIENTO),
                        status = r.optString("status", WhatsAppReminderStatus.PREPARADO),
                        message = message,
                        amount = r.optDouble("amount", 0.0).let { if (it.isFinite() && it >= 0.0) it else 0.0 },
                        dueDateMillis = r.optLong("dueDateMillis", 0L),
                        dueDateKey = r.optLong("dueDateKey", 0L),
                        paymentId = r.optLong("paymentId", 0L),
                        paymentDateMillis = r.optLong("paymentDateMillis", 0L),
                        nextDueDateMillis = r.optLong("nextDueDateMillis", 0L),
                        pendingOffline = r.optBoolean("pendingOffline", false),
                        createdAt = r.optLong("createdAt", SantoDomingoTime.nowMillis()),
                        openedAt = r.optLong("openedAt", 0L),
                        confirmedSentAt = r.optLong("confirmedSentAt", 0L)
                    )
                )
            }

            return Result.success(
                LocalBackupPayload(
                    version = version,
                    timestamp = timestamp,
                    gymName = gymName,
                    defaultMonthlyFee = defaultMonthlyFee,
                    defaultBiweeklyFee = defaultBiweeklyFee,
                    isDarkMode = isDarkMode,
                    clients = clients,
                    payments = payments,
                    measurements = measurements,
                    reminders = reminders
                )
            )
        }

        fun resolveUriDisplayLocation(context: Context, uri: Uri): String {
            var displayName: String? = null
            try {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            displayName = cursor.getString(idx)
                        }
                    }
                }
            } catch (_: Exception) {
            }

            val fileName = displayName?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "copia_seguridad.json"

            val folderHint = when {
                uri.scheme == "file" -> {
                    uri.path?.substringBeforeLast('/')?.substringAfterLast('/')
                        ?.takeIf { it.isNotBlank() } ?: "Archivo local"
                }
                DocumentsContract.isDocumentUri(context, uri) -> {
                    val docId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull().orEmpty()
                    val authority = uri.authority.orEmpty()
                    when {
                        authority.contains("downloads", ignoreCase = true) || docId.contains("Download", ignoreCase = true) ->
                            "Descargas"
                        docId.startsWith("primary:") -> {
                            val rel = docId.removePrefix("primary:").substringBeforeLast('/', "")
                            when {
                                rel.isBlank() -> "Almacenamiento interno"
                                rel.equals("Documents", ignoreCase = true) -> "Documentos"
                                rel.equals("Download", ignoreCase = true) -> "Descargas"
                                else -> rel
                            }
                        }
                        authority.contains("google.android.apps.docs", ignoreCase = true) -> "Google Drive"
                        else -> "Almacenamiento compartido"
                    }
                }
                else -> "Ubicación seleccionada"
            }

            return if (fileName.contains(folderHint, ignoreCase = true)) {
                fileName
            } else {
                "$folderHint / $fileName"
            }
        }

        private fun clientNaturalKey(c: ClientEntity): String {
            val normName = c.name.trim().lowercase()
            val normPhone = c.phone.filter { it.isDigit() }
            return if (normPhone.isNotBlank()) {
                "$normName|$normPhone"
            } else {
                "$normName|join:${c.joinDate}"
            }
        }

        private fun paymentNaturalKey(p: PaymentRecordEntity): String {
            val cents = (p.amount * 100.0).roundToLong()
            return "${p.clientId}|${p.date}|$cents|${p.membershipType.trim().uppercase()}|${p.paymentMethod.trim().uppercase()}"
        }

        private fun measurementNaturalKey(m: BodyMeasurementEntity): String {
            return "${m.clientId}|${m.date}|${m.weight}|${m.chest}|${m.abdomen}|${m.notes.trim()}"
        }

        private fun reminderNaturalKey(r: WhatsAppReminderEntity): String {
            return "${r.clientId}|${r.type}|${r.dueDateKey}|${r.paymentId}|${r.createdAt}"
        }
    }
}
