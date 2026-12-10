package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.data.SantoDomingoTime
import com.example.data.WhatsAppReminderEntity
import com.example.data.WhatsAppReminderStatus
import com.example.data.WhatsAppReminderType
import com.example.ui.NovaCobroUiState
import com.example.ui.components.PaymentItemCard
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaRed
import com.example.util.WhatsAppHelper

@Composable
fun UpcomingScreen(
    uiState: NovaCobroUiState,
    onRecordPaymentClick: (ClientEntity) -> Unit,
    onClientClick: (ClientEntity) -> Unit,
    onSelectSection: (Int) -> Unit = {},
    onSendWhatsAppReminderClick: (ClientEntity, String) -> Unit = { _, _ -> },
    onOpenPreparedReminderClick: (WhatsAppReminderEntity) -> Unit = {},
    onConfirmReminderSentClick: (WhatsAppReminderEntity) -> Unit = {},
    onDeleteReminderClick: (WhatsAppReminderEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val (todayStartMillis, _) = SantoDomingoTime.getTodayRange()
    val selectedSection = uiState.upcomingSelectedSection.coerceIn(0, 2)
    val isOnline = WhatsAppHelper.isInternetAvailable(context)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("upcoming_screen_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationImportant,
                    contentDescription = null,
                    tint = NovaAmber,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "PRÓXIMOS & WHATSAPP",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NovaAmber.copy(alpha = 0.15f)
            ) {
                Text(
                    text = "${uiState.overdueClients.size + uiState.upcomingExpiringClients.size} por cobrar",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NovaAmber,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Sub-Tabs: Por cobrar | Pendientes | Historial
        TabRow(
            selectedTabIndex = selectedSection,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedSection]),
                    color = NovaBrightBlue,
                    height = 3.dp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = selectedSection == 0,
                onClick = { onSelectSection(0) },
                modifier = Modifier.testTag("upcoming_tab_due"),
                text = {
                    Text(
                        text = "Cobros (${uiState.overdueClients.size + uiState.upcomingExpiringClients.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selectedSection == 0) FontWeight.Black else FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selectedContentColor = NovaBrightBlue,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Tab(
                selected = selectedSection == 1,
                onClick = { onSelectSection(1) },
                modifier = Modifier.testTag("upcoming_tab_pending"),
                text = {
                    Text(
                        text = "Pendientes (${uiState.pendingWhatsAppReminders.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selectedSection == 1) FontWeight.Black else FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selectedContentColor = NovaAmber,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Tab(
                selected = selectedSection == 2,
                onClick = { onSelectSection(2) },
                modifier = Modifier.testTag("upcoming_tab_history"),
                text = {
                    Text(
                        text = "Historial (${uiState.allWhatsAppReminders.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selectedSection == 2) FontWeight.Black else FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selectedContentColor = NovaGreen,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        when (selectedSection) {
            0 -> {
                if (uiState.overdueClients.isEmpty() && uiState.upcomingExpiringClients.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "¡Excelente! Todos los miembros están al día",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Vencidos Priority
                        if (uiState.overdueClients.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🔴 MEMBRESÍAS VENCIDAS",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp
                                        ),
                                        color = NovaRed
                                    )
                                    Text(
                                        text = "${uiState.overdueClients.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NovaRed
                                    )
                                }
                            }

                            items(uiState.overdueClients, key = { "upcoming_overdue_${it.id}" }) { client ->
                                val dueKey = SantoDomingoTime.getStartOfDay(client.nextDueDate)
                                val reminder = uiState.allWhatsAppReminders.firstOrNull {
                                    it.clientId == client.id &&
                                        it.dueDateKey == dueKey &&
                                        (it.type == WhatsAppReminderType.PROXIMO_VENCIMIENTO || it.type == WhatsAppReminderType.CUOTA_VENCIDA)
                                }
                                PaymentItemCard(
                                    client = client,
                                    todayStartMillis = todayStartMillis,
                                    gymName = uiState.gymName,
                                    onRecordPaymentClick = onRecordPaymentClick,
                                    onCardClick = onClientClick,
                                    reminderForDueDate = reminder,
                                    onSendWhatsAppReminderClick = onSendWhatsAppReminderClick,
                                    onConfirmReminderSentClick = onConfirmReminderSentClick
                                )
                            }
                        }

                        // Vencen en los próximos días (Próximos)
                        val proximosClients = uiState.upcomingExpiringClients
                        if (proximosClients.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⏳ PRÓXIMOS A VENCER (CAMPANA)",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp
                                        ),
                                        color = NovaAmber
                                    )
                                    Text(
                                        text = "${proximosClients.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NovaAmber
                                    )
                                }
                            }

                            items(proximosClients, key = { "upcoming_expiring_${it.id}" }) { client ->
                                val dueKey = SantoDomingoTime.getStartOfDay(client.nextDueDate)
                                val reminder = uiState.allWhatsAppReminders.firstOrNull {
                                    it.clientId == client.id &&
                                        it.dueDateKey == dueKey &&
                                        (it.type == WhatsAppReminderType.PROXIMO_VENCIMIENTO || it.type == WhatsAppReminderType.CUOTA_VENCIDA)
                                }
                                PaymentItemCard(
                                    client = client,
                                    todayStartMillis = todayStartMillis,
                                    gymName = uiState.gymName,
                                    onRecordPaymentClick = onRecordPaymentClick,
                                    onCardClick = onClientClick,
                                    reminderForDueDate = reminder,
                                    onSendWhatsAppReminderClick = onSendWhatsAppReminderClick,
                                    onConfirmReminderSentClick = onConfirmReminderSentClick
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }

            1 -> {
                // BANDEJA DE PENDIENTES (Sin internet o abiertos pendientes de confirmación manual)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOnline) NovaGreen.copy(alpha = 0.12f) else NovaAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, if (isOnline) NovaGreen.copy(alpha = 0.4f) else NovaAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = if (isOnline) NovaGreen else NovaAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isOnline) {
                                "Conexión detectada. Puedes abrir cada mensaje en WhatsApp y enviarlo manualmente."
                            } else {
                                "Sin conexión a internet. Los mensajes preparados se guardan aquí para enviarlos cuando vuelvas a estar conectado."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (uiState.pendingWhatsAppReminders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay mensajes pendientes en la bandeja",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("pending_reminders_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.pendingWhatsAppReminders, key = { "pending_${it.id}" }) { reminder ->
                            WhatsAppReminderLogCard(
                                reminder = reminder,
                                onOpenInWhatsApp = { onOpenPreparedReminderClick(reminder) },
                                onConfirmSent = { onConfirmReminderSentClick(reminder) },
                                onDelete = { onDeleteReminderClick(reminder) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
            }

            else -> {
                // HISTORIAL COMPLETO DE RECORDATORIOS Y AGRADECIMIENTOS
                if (uiState.allWhatsAppReminders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Aún no hay historial de recordatorios ni agradecimientos",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("history_reminders_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.allWhatsAppReminders, key = { "history_${it.id}" }) { reminder ->
                            WhatsAppReminderLogCard(
                                reminder = reminder,
                                onOpenInWhatsApp = { onOpenPreparedReminderClick(reminder) },
                                onConfirmSent = { onConfirmReminderSentClick(reminder) },
                                onDelete = { onDeleteReminderClick(reminder) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsAppReminderLogCard(
    reminder: WhatsAppReminderEntity,
    onOpenInWhatsApp: () -> Unit,
    onConfirmSent: () -> Unit,
    onDelete: () -> Unit
) {
    val (typeLabel, typeColor) = when (reminder.type) {
        WhatsAppReminderType.CUOTA_VENCIDA -> "Cuota vencida" to NovaRed
        WhatsAppReminderType.AGRADECIMIENTO -> "Agradecimiento de pago" to NovaBrightBlue
        else -> "Próximo vencimiento" to NovaAmber
    }

    val (statusLabel, statusColor, statusIcon) = when (reminder.status) {
        WhatsAppReminderStatus.CONFIRMADO_ENVIADO ->
            Triple("Confirmado como enviado", NovaGreen, Icons.Default.CheckCircle)
        WhatsAppReminderStatus.ABIERTO_EN_WHATSAPP ->
            Triple("Abierto en WhatsApp", NovaBrightBlue, Icons.Default.OpenInNew)
        else ->
            Triple(
                if (reminder.pendingOffline) "Preparado (sin internet)" else "Preparado",
                NovaAmber,
                if (reminder.pendingOffline) Icons.Default.CloudOff else Icons.Default.ScheduleSend
            )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("whatsapp_reminder_card_${reminder.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.clientName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${reminder.clientPhone.ifBlank { "Sin teléfono" }} • ${SantoDomingoTime.formatDateTime(reminder.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar registro",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Type + Status pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = typeColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, typeColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = typeColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = statusColor
                        )
                    }
                }
            }

            // Message preview
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = reminder.message,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }

            if (reminder.status == WhatsAppReminderStatus.CONFIRMADO_ENVIADO && reminder.confirmedSentAt > 0L) {
                Text(
                    text = "Confirmado manualmente: ${SantoDomingoTime.formatDateTime(reminder.confirmedSentAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaGreen
                )
            } else if (reminder.status == WhatsAppReminderStatus.ABIERTO_EN_WHATSAPP && reminder.openedAt > 0L) {
                Text(
                    text = "Abierto en WhatsApp: ${SantoDomingoTime.formatDateTime(reminder.openedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaBrightBlue
                )
            }

            // Manual Action Row (Abrir en WhatsApp + Confirmar enviado)
            if (reminder.status != WhatsAppReminderStatus.CONFIRMADO_ENVIADO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenInWhatsApp,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NovaElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .testTag("btn_open_pending_whatsapp_${reminder.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Abrir WhatsApp",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onConfirmSent,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NovaGreen),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .testTag("btn_confirm_pending_sent_${reminder.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.MarkChatRead, contentDescription = null, modifier = Modifier.size(14.dp), tint = NovaGreen)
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
