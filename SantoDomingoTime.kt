package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Utilidad centralizada de fecha y hora fijada estrictamente en la zona horaria
 * oficial de República Dominicana (`America/Santo_Domingo`).
 */
object SantoDomingoTime {

    const val TIMEZONE_ID = "America/Santo_Domingo"
    val TIMEZONE: TimeZone = TimeZone.getTimeZone(TIMEZONE_ID)
    val LOCALE: Locale = Locale("es", "DO")

    fun nowMillis(): Long = System.currentTimeMillis()

    fun calendar(millis: Long = nowMillis()): Calendar {
        return Calendar.getInstance(TIMEZONE, LOCALE).apply {
            timeInMillis = millis
        }
    }

    fun getStartOfDay(millis: Long): Long {
        val cal = calendar(millis)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getTodayRange(referenceMillis: Long = nowMillis()): Pair<Long, Long> {
        val cal = calendar(referenceMillis)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startOfDay = cal.timeInMillis

        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endOfDay = cal.timeInMillis

        return Pair(startOfDay, endOfDay)
    }

    fun getMonthStart(referenceMillis: Long = nowMillis()): Long {
        val cal = calendar(referenceMillis)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Calcula la próxima fecha de pago tomando como referencia la fecha real del pago
     * en zona horaria America/Santo_Domingo y respetando la frecuencia del socio.
     */
    fun calculateNextDueDate(paymentMillis: Long, frequency: String): Long {
        val cal = calendar(paymentMillis)
        when (frequency.uppercase().trim()) {
            "QUINCENAL" -> cal.add(Calendar.DAY_OF_YEAR, 15)
            "MENSUAL" -> cal.add(Calendar.MONTH, 1)
            "SEMANAL" -> cal.add(Calendar.DAY_OF_YEAR, 7)
            "DIARIO" -> cal.add(Calendar.DAY_OF_YEAR, 1)
            "BIMESTRAL" -> cal.add(Calendar.MONTH, 2)
            "TRIMESTRAL" -> cal.add(Calendar.MONTH, 3)
            "ANUAL" -> cal.add(Calendar.YEAR, 1)
            else -> cal.add(Calendar.MONTH, 1)
        }
        return cal.timeInMillis
    }

    /**
     * Combina la fecha elegida en un selector (año, mes, día) con la hora real del dispositivo
     * en zona horaria America/Santo_Domingo.
     */
    fun combineDateWithCurrentTime(
        year: Int,
        month: Int,
        dayOfMonth: Int,
        referenceMillis: Long = nowMillis()
    ): Long {
        val current = calendar(referenceMillis)
        val picked = calendar(referenceMillis)
        picked.set(Calendar.YEAR, year)
        picked.set(Calendar.MONTH, month)
        picked.set(Calendar.DAY_OF_MONTH, dayOfMonth)
        picked.set(Calendar.HOUR_OF_DAY, current.get(Calendar.HOUR_OF_DAY))
        picked.set(Calendar.MINUTE, current.get(Calendar.MINUTE))
        picked.set(Calendar.SECOND, current.get(Calendar.SECOND))
        picked.set(Calendar.MILLISECOND, current.get(Calendar.MILLISECOND))
        return picked.timeInMillis
    }

    fun dateFormat(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy", LOCALE).apply {
        timeZone = TIMEZONE
    }

    fun dateTimeFormat(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", LOCALE).apply {
        timeZone = TIMEZONE
    }

    fun dateTimeBulletFormat(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy • HH:mm", LOCALE).apply {
        timeZone = TIMEZONE
    }

    fun timeFormat(): SimpleDateFormat = SimpleDateFormat("hh:mm a", LOCALE).apply {
        timeZone = TIMEZONE
    }

    fun formatDate(millis: Long): String = dateFormat().format(Date(millis))

    fun formatDateTime(millis: Long): String = dateTimeFormat().format(Date(millis))

    fun formatDateTimeBullet(millis: Long): String = dateTimeBulletFormat().format(Date(millis))

    fun formatTime(millis: Long): String = timeFormat().format(Date(millis))
}
