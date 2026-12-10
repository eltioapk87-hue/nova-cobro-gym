package com.example.util

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import com.example.data.ClientEntity
import com.example.data.PaymentRecordEntity
import com.example.data.SantoDomingoTime
import com.example.data.WhatsAppReminderType
import java.text.NumberFormat
import java.util.Locale

object WhatsAppHelper {

    /**
     * Normaliza números telefónicos para enlaces oficiales de WhatsApp (RD / NANP 10 dígitos -> prefijo 1).
     */
    fun formatWhatsAppPhone(phone: String): String {
        val clean = phone.trim()
        if (clean.isBlank()) return ""
        val digits = clean.replace(Regex("[^0-9]"), "")
        if (digits.isBlank()) return ""
        return when {
            digits.length == 10 -> "1$digits"
            digits.length == 11 && digits.startsWith("1") -> digits
            else -> digits
        }
    }

    fun formatMoney(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        return formatter.format(amount)
    }

    /**
     * Verifica si el dispositivo tiene conexión activa a internet.
     */
    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(network) ?: return false
            val hasTransport = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isValidated = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) || hasInternet
            } else {
                hasInternet
            }
            return hasTransport && isValidated
        } else {
            @Suppress("DEPRECATION")
            val info = cm.activeNetworkInfo
            @Suppress("DEPRECATION")
            return info != null && info.isConnected
        }
    }

    /**
     * Construye el mensaje personalizado para recordatorio de próximo vencimiento (estado amarillo)
     * o cuota vencida (estado rojo). Incluye nombre, cuota, fecha de vencimiento y teléfono.
     */
    fun buildReminderMessage(
        client: ClientEntity,
        gymName: String,
        reminderType: String
    ): String {
        val dueDateStr = SantoDomingoTime.formatDate(client.nextDueDate)
        val amountStr = formatMoney(client.membershipFee)
        val phoneDisplay = client.phone.trim().ifBlank { "No registrado" }

        return if (reminderType == WhatsAppReminderType.CUOTA_VENCIDA) {
            """
            Hola ${client.name}, te saludamos de $gymName.
            Te informamos que tienes una cuota vencida de tu plan ${client.membershipType}.
            • Cuota pendiente: RD$ $amountStr
            • Fecha de vencimiento: $dueDateStr
            • Teléfono registrado: $phoneDisplay
            Por favor, realiza tu pago cuando te sea posible o avísanos si ya lo efectuaste. ¡Gracias!
            """.trimIndent()
        } else {
            """
            Hola ${client.name}, te saludamos de $gymName.
            Te recordamos que tu cuota de membresía (${client.membershipType}) está próxima a vencer.
            • Monto de la cuota: RD$ $amountStr
            • Fecha de vencimiento: $dueDateStr
            • Teléfono registrado: $phoneDisplay
            ¡Gracias por entrenar con nosotros!
            """.trimIndent()
        }
    }

    /**
     * Construye el mensaje de confirmación/agradecimiento tras registrar un pago,
     * incluyendo nombre del cliente, saludo de Yael Ortiz, monto, fecha real del pago
     * (America/Santo_Domingo) y próxima fecha de vencimiento.
     */
    fun buildThankYouMessage(
        clientName: String,
        gymName: String,
        payment: PaymentRecordEntity
    ): String {
        val paymentDateStr = SantoDomingoTime.formatDate(payment.date)
        val nextDueMillis = if (payment.nextDueDateAfter > 0L) {
            payment.nextDueDateAfter
        } else {
            SantoDomingoTime.calculateNextDueDate(payment.date, payment.membershipType)
        }
        val nextDueStr = SantoDomingoTime.formatDate(nextDueMillis)
        val amountStr = formatMoney(payment.amount)
        val planLabel = payment.membershipType.trim().lowercase().ifBlank { "mensual" }

        return """
        Hola, ${clientName.trim()}.

        Te saludamos de parte de *Yael Ortiz*.

        ¡Tu factura ha sido pagada correctamente!

        Hemos recibido tu pago de RD$ $amountStr correspondiente a tu plan $planLabel.

        - Fecha de pago: $paymentDateStr.
        - Próxima fecha de pago: $nextDueStr.

        Tu mensualidad se encuentra al día. ¡Gracias por tu pago y por la confianza que depositas en nosotros!

        ¡Te esperamos para seguir entrenando juntos!
        """.trimIndent()
    }

    /**
     * Construye el enlace oficial de WhatsApp (wa.me) con el mensaje prellenado.
     */
    fun buildOfficialWhatsAppUri(phone: String, message: String): Uri {
        val cleanPhone = formatWhatsAppPhone(phone)
        val encodedText = Uri.encode(message)
        return if (cleanPhone.isNotBlank()) {
            Uri.parse("https://wa.me/$cleanPhone?text=$encodedText")
        } else {
            Uri.parse("https://wa.me/?text=$encodedText")
        }
    }

    /**
     * Abre WhatsApp directamente en la conversación del socio con el mensaje escrito,
     * sin enviarlo automáticamente (el usuario mantiene control manual total).
     * Devuelve true si se pudo lanzar una actividad de WhatsApp o navegador para el enlace oficial.
     */
    fun openWhatsAppChat(
        context: Context,
        phone: String,
        message: String
    ): Boolean {
        val uri = buildOfficialWhatsAppUri(phone, message)
        val packagesToTry = listOf("com.whatsapp", "com.whatsapp.w4b", null)

        for (pkg in packagesToTry) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (pkg != null) {
                        setPackage(pkg)
                    }
                }
                context.startActivity(intent)
                return true
            } catch (_: Exception) {
                // Try next handler
            }
        }
        return false
    }
}
