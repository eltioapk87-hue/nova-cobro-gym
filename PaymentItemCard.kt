package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientEntity
import com.example.data.GymClientStatus
import com.example.data.SantoDomingoTime
import com.example.data.WhatsAppReminderEntity
import com.example.data.WhatsAppReminderStatus
import com.example.data.WhatsAppReminderType
import com.example.ui.CobranzasViewModel
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSilverMuted
import com.example.util.WhatsAppHelper

@Composable
fun PaymentItemCard(
    client: ClientEntity,
    todayStartMillis: Long,
    gymName: String,
    onRecordPaymentClick: (ClientEntity) -> Unit,
    onCardClick: (ClientEntity) -> Unit,
    modifier: Modifier = Modifier,
    reminderForDueDate: WhatsAppReminderEntity? = null,
    onSendWhatsAppReminderClick: ((ClientEntity, String) -> Unit)? = null,
    onConfirmReminderSentClick: ((WhatsAppReminderEntity) -> Unit)? = null
) {
    val context = LocalContext.current
    val gymStatus = client.getGymStatus(todayStartMillis)
    val isPaidToday = client.lastPaymentDate in todayStartMillis..(todayStartMillis + 86400000L - 1)

    // Status colors and badges
    val (statusBg, statusFg, statusText, statusIcon) = when {
        isPaidToday -> {
            Quad(NovaGreen.copy(alpha = 0.15f), NovaGreen, "COBRÓ HOY", Icons.Default.CheckCircle)
        }
        gymStatus == GymClientStatus.VENCIDO -> {
            val daysOverdue = ((todayStartMillis - client.nextDueDate) / (24 * 3600 * 1000)).coerceAtLeast(1)
            Quad(NovaRed.copy(alpha = 0.15f), NovaRed, "VENCIDO ($daysOverdue d)", Icons.Default.ErrorOutline)
        }
        gymStatus == GymClientStatus.PROXIMO_A_VENCER -> {
            val daysLeft = ((client.nextDueDate - todayStartMillis) / (24 * 3600 * 1000)).coerceAtLeast(0)
            val label = if (daysLeft == 0L) "VENCE HOY" else "VENCE EN $daysLeft d"
            Quad(NovaAmber.copy(alpha = 0.15f), NovaAmber, label, Icons.Default.NotificationImportant)
        }
        else -> {
            Quad(NovaBrightBlue.copy(alpha = 0.15f), NovaBrightBlue, "AL DÍA", Icons.Default.CheckCircle)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCardClick(client) }
            .testTag("payment_item_card_${client.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Client Name, Plan Tag & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    // Avatar / Initials Circle
                    Surface(
                        shape = CircleShape,
                        color = NovaElectricBlue.copy(alpha = 0.2f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = client.name.take(2).uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = NovaBrightBlue
                            )
                        }
                    }

                    Column {
                        Text(
                            text = client.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = NovaSilverMuted.copy(alpha = 0.15f),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = client.membershipType,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            if (client.phone.isNotBlank()) {
                                Text(
                                    text = "• ${client.phone}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg,
                    border = BorderStroke(1.dp, statusFg.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusFg,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = statusFg
                        )
                    }
                }
            }

            // Bottom Action Row: Fee amount + Quick Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cuota / Monto y fecha de vencimiento
                Column {
                    Text(
                        text = "CUOTA • Vence ${SantoDomingoTime.formatDate(client.nextDueDate)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$${CobranzasViewModel.formatMoney(client.membershipFee)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        ),
                        color = NovaBrightBlue
                    )
                }

                // Action Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val showsDedicatedWhatsAppSection = !isPaidToday &&
                        (gymStatus == GymClientStatus.PROXIMO_A_VENCER || gymStatus == GymClientStatus.VENCIDO) &&
                        onSendWhatsAppReminderClick != null

                    if (!showsDedicatedWhatsAppSection && client.phone.isNotBlank() && client.remindersEnabled) {
                        IconButton(
                            onClick = {
                                val type = if (gymStatus == GymClientStatus.VENCIDO) {
                                    WhatsAppReminderType.CUOTA_VENCIDA
                                } else {
                                    WhatsAppReminderType.PROXIMO_VENCIMIENTO
                                }
                                if (onSendWhatsAppReminderClick != null) {
                                    onSendWhatsAppReminderClick(client, type)
                                } else {
                                    sendWhatsAppReminder(
                                        context = context,
                                        phone = client.phone,
                                        clientName = client.name,
                                        gymName = gymName,
                                        dueDateMillis = client.nextDueDate,
                                        amount = client.membershipFee,
                                        membershipType = client.membershipType,
                                        isOverdue = gymStatus == GymClientStatus.VENCIDO
                                    )
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .testTag("whatsapp_btn_${client.id}")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = NovaGreen.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, NovaGreen.copy(alpha = 0.4f)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Enviar WhatsApp",
                                        tint = NovaGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Main Action Button
                    if (isPaidToday) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NovaGreen.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, NovaGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = NovaGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "COBRÓ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = NovaGreen
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { onRecordPaymentClick(client) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NovaElectricBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("register_payment_btn_${client.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payment,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "REGISTRAR PAGO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Dedicated WhatsApp Reminder / Overdue Notice Section for Yellow and Red members
            if (!isPaidToday &&
                (gymStatus == GymClientStatus.PROXIMO_A_VENCER || gymStatus == GymClientStatus.VENCIDO) &&
                onSendWhatsAppReminderClick != null
            ) {
                val isOverdue = gymStatus == GymClientStatus.VENCIDO
                val reminderType = if (isOverdue) {
                    WhatsAppReminderType.CUOTA_VENCIDA
                } else {
                    WhatsAppReminderType.PROXIMO_VENCIMIENTO
                }

                if (!client.remindersEnabled) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Recordatorios por WhatsApp desactivados para este socio",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (reminderForDueDate?.status == WhatsAppReminderStatus.CONFIRMADO_ENVIADO) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NovaGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NovaGreen.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_confirmed_badge_${client.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkChatRead,
                                contentDescription = null,
                                tint = NovaGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Recordatorio confirmado como enviado (${SantoDomingoTime.formatDateTime(reminderForDueDate.confirmedSentAt)})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NovaGreen
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val buttonText = if (isOverdue) {
                            "Enviar aviso de cuota vencida"
                        } else {
                            "Enviar recordatorio por WhatsApp"
                        }
                        val buttonColor = if (isOverdue) NovaRed else NovaAmber
                        val buttonContentColor = if (isOverdue) Color.White else Color.Black

                        Button(
                            onClick = { onSendWhatsAppReminderClick(client, reminderType) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = buttonColor,
                                contentColor = buttonContentColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag(
                                    if (isOverdue) "btn_whatsapp_overdue_${client.id}"
                                    else "btn_whatsapp_reminder_${client.id}"
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isOverdue) Icons.Default.Warning else Icons.Default.Send,
                                    contentDescription = buttonText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = buttonText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black
                                    )
                                )
                            }
                        }

                        if (reminderForDueDate?.status == WhatsAppReminderStatus.PREPARADO && reminderForDueDate.pendingOffline) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NovaAmber.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, NovaAmber.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = null,
                                        tint = NovaAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Preparado sin internet • Guardado en bandeja de pendientes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NovaAmber
                                    )
                                }
                            }
                        } else if (reminderForDueDate?.status == WhatsAppReminderStatus.ABIERTO_EN_WHATSAPP && onConfirmReminderSentClick != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Abierto en WhatsApp • Falta confirmar envío",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaBrightBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { onConfirmReminderSentClick(reminderForDueDate) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, NovaGreen),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("btn_confirm_sent_${client.id}")
                                ) {
                                    Text(
                                        text = "Confirmar enviado",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NovaGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

fun sendWhatsAppReminder(
    context: Context,
    phone: String,
    clientName: String,
    gymName: String,
    dueDateMillis: Long,
    amount: Double,
    membershipType: String = "MENSUAL",
    isOverdue: Boolean = false
) {
    val client = ClientEntity(
        name = clientName,
        phone = phone,
        membershipType = membershipType,
        membershipFee = amount,
        nextDueDate = dueDateMillis
    )
    val type = if (isOverdue) WhatsAppReminderType.CUOTA_VENCIDA else WhatsAppReminderType.PROXIMO_VENCIMIENTO
    val message = WhatsAppHelper.buildReminderMessage(client, gymName, type)
    WhatsAppHelper.openWhatsAppChat(context, phone, message)
}
