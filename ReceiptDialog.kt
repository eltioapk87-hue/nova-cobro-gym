package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ClientEntity
import com.example.data.PaymentRecordEntity
import com.example.data.SantoDomingoTime
import com.example.data.WhatsAppReminderEntity
import com.example.data.WhatsAppReminderStatus
import com.example.ui.CobranzasViewModel
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.util.WhatsAppHelper
import java.util.Date

@Composable
fun ReceiptDialog(
    payment: PaymentRecordEntity,
    gymName: String,
    clientPhone: String = "",
    client: ClientEntity? = null,
    allClients: List<ClientEntity> = emptyList(),
    thankYouReminder: WhatsAppReminderEntity? = null,
    onSendThankYouClick: (WhatsAppReminderEntity) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val effectivePhone = clientPhone.ifBlank {
        client?.phone
            ?: allClients.find { it.id == payment.clientId }?.phone
            ?: allClients.find { it.name.trim().equals(payment.clientName.trim(), ignoreCase = true) }?.phone
            ?: ""
    }.trim()
    val dateFormat = SantoDomingoTime.dateFormat()
    val dateTimeFormat = SantoDomingoTime.dateTimeFormat()

    val paymentDateStr = dateFormat.format(Date(payment.date))
    val paymentDateTimeStr = dateTimeFormat.format(Date(payment.date))
    val nextDueStr = if (payment.nextDueDateAfter > 0) dateFormat.format(Date(payment.nextDueDateAfter)) else "Próximo periodo"
    val periodStr = "$paymentDateStr - $nextDueStr"
    val receiptNumber = String.format("%06d", payment.id.coerceAtLeast(1))

    val whatsAppMessage = WhatsAppHelper.buildThankYouMessage(
        clientName = payment.clientName,
        gymName = gymName,
        payment = payment
    )

    val detailedShareText = """
--------------------------------
          $gymName
       COMPROBANTE DE PAGO

Cliente: ${payment.clientName}

Plan: ${payment.membershipType}
Periodo: $periodStr

Monto pagado: RD$${CobranzasViewModel.formatMoney(payment.amount)}
Método: ${payment.paymentMethod}

Fecha de pago: $paymentDateStr
Próximo pago: $nextDueStr

Recibo #$receiptNumber

         [ PAGADO ]
--------------------------------
¡Gracias por tu pago y preferencia!
    """.trimIndent()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
                .testTag("receipt_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Bar with Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECIBO #$receiptNumber",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = NovaBrightBlue
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Success Badge & Gym Title
                Surface(
                    shape = CircleShape,
                    color = NovaGreen.copy(alpha = 0.15f),
                    border = BorderStroke(2.dp, NovaGreen),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NovaGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = gymName.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        ),
                        color = NovaBrightBlue
                    )
                    Text(
                        text = "COMPROBANTE DE PAGO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Receipt Container Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Amount Banner
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "MONTO PAGADO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "RD$ ${CobranzasViewModel.formatMoney(payment.amount)}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp
                                ),
                                color = NovaGreen
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = NovaGreen.copy(alpha = 0.2f),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = "PAGADO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp
                                    ),
                                    color = NovaGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline)
                        )

                        ReceiptRow(label = "Cliente", value = payment.clientName)
                        if (effectivePhone.isNotBlank()) {
                            ReceiptRow(label = "Teléfono", value = effectivePhone)
                        }
                        ReceiptRow(label = "Plan", value = payment.membershipType)
                        ReceiptRow(label = "Periodo", value = periodStr)
                        ReceiptRow(label = "Método", value = payment.paymentMethod)
                        ReceiptRow(label = "Fecha de pago", value = paymentDateTimeStr)
                        ReceiptRow(label = "Próximo pago", value = nextDueStr, isHighlight = true)
                        if (payment.note.isNotBlank()) {
                            ReceiptRow(label = "Concepto / Nota", value = payment.note)
                        }
                    }
                }

                // Agradecimiento automático preparado (con control manual o cola sin internet)
                if (thankYouReminder != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (thankYouReminder.pendingOffline) NovaAmber.copy(alpha = 0.12f) else NovaElectricBlue.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            if (thankYouReminder.pendingOffline) NovaAmber.copy(alpha = 0.5f) else NovaBrightBlue.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("receipt_thank_you_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = when {
                                    thankYouReminder.status == WhatsAppReminderStatus.CONFIRMADO_ENVIADO ->
                                        "Agradecimiento confirmado como enviado ✓"
                                    thankYouReminder.pendingOffline ->
                                        "Agradecimiento preparado (sin internet • en bandeja de pendientes)"
                                    else ->
                                        "Mensaje de agradecimiento preparado (próximo pago: $nextDueStr)"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (thankYouReminder.pendingOffline) NovaAmber else NovaBrightBlue
                            )
                            if (thankYouReminder.status != WhatsAppReminderStatus.CONFIRMADO_ENVIADO && effectivePhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onSendThankYouClick(thankYouReminder) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, NovaBrightBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                        .testTag("btn_send_thank_you_whatsapp")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp), tint = NovaBrightBlue)
                                        Text(
                                            text = "Enviar agradecimiento por WhatsApp",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = NovaBrightBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // WhatsApp & Share Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val formattedPhone = formatWhatsAppPhone(effectivePhone)

                    // Send via WhatsApp Button
                    Button(
                        onClick = {
                            if (formattedPhone.isNotBlank()) {
                                val url = "https://api.whatsapp.com/send?phone=$formattedPhone&text=" + Uri.encode(whatsAppMessage)
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                        setPackage("com.whatsapp")
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        context.startActivity(intent)
                                    } catch (e2: Exception) {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            putExtra(Intent.EXTRA_TEXT, whatsAppMessage)
                                            putExtra("address", formattedPhone)
                                            putExtra(Intent.EXTRA_PHONE_NUMBER, formattedPhone)
                                            putExtra("android.intent.extra.PHONE_NUMBER", formattedPhone)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Enviar Comprobante"))
                                    }
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "El cliente no tiene un número de teléfono registrado",
                                    Toast.LENGTH_LONG
                                ).show()
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, whatsAppMessage)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Compartir Comprobante"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NovaGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("btn_send_receipt_whatsapp")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("ENVIAR POR WHATSAPP", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                        }
                    }

                    // Share generic intent & Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (formattedPhone.isNotBlank()) {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, detailedShareText)
                                        putExtra("address", formattedPhone)
                                        putExtra(Intent.EXTRA_PHONE_NUMBER, formattedPhone)
                                        putExtra("android.intent.extra.PHONE_NUMBER", formattedPhone)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Compartir Recibo"))
                                } else {
                                    Toast.makeText(
                                        context,
                                        "El cliente no tiene un número de teléfono registrado",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, detailedShareText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Compartir Recibo"))
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("btn_share_receipt")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("Compartir", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text("Cerrar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Bold,
                fontSize = 12.sp
            ),
            color = if (isHighlight) NovaBrightBlue else MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Normalizes phone numbers for WhatsApp URL scheme.
 * In Dominican Republic and NANP (USA/Canada/PR), numbers are 10 digits (809, 829, 849, etc.).
 * WhatsApp's international format requires the country code '1' prefix without '+' or '0'.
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
