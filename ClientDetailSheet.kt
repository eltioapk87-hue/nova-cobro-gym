package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BodyMeasurementEntity
import com.example.data.ClientEntity
import com.example.data.GymClientStatus
import com.example.data.PaymentRecordEntity
import com.example.data.SantoDomingoTime
import com.example.util.WhatsAppHelper
import com.example.ui.CobranzasViewModel
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSilverMuted
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun ClientDetailSheet(
    client: ClientEntity,
    todayStartMillis: Long,
    gymName: String,
    paymentsFlow: Flow<List<PaymentRecordEntity>>,
    measurementsFlow: Flow<List<BodyMeasurementEntity>>,
    onDismiss: () -> Unit,
    onRecordPaymentClick: (ClientEntity) -> Unit,
    onAddMeasurementClick: () -> Unit,
    onDeleteMeasurementClick: (BodyMeasurementEntity) -> Unit,
    onOpenReceiptClick: (PaymentRecordEntity) -> Unit,
    onEditClick: (ClientEntity) -> Unit,
    onDeleteClick: (ClientEntity) -> Unit,
    onToggleReminders: (ClientEntity, Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val payments by paymentsFlow.collectAsState(initial = emptyList())
    val measurements by measurementsFlow.collectAsState(initial = emptyList())
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val dateFormat = SantoDomingoTime.dateFormat()
    val timeFormat = SantoDomingoTime.dateTimeFormat()
    val dueDateStr = dateFormat.format(Date(client.nextDueDate))
    val joinDateStr = dateFormat.format(Date(client.joinDate))
    val lastPaymentStr = if (client.lastPaymentDate > 0) dateFormat.format(Date(client.lastPaymentDate)) else "Sin pagos"

    val gymStatus = client.getGymStatus(todayStartMillis)
    val (statusColor, statusLabel) = when (gymStatus) {
        GymClientStatus.AL_DIA -> NovaGreen to "Al día"
        GymClientStatus.PROXIMO_A_VENCER -> NovaAmber to "Próximo a vencer"
        GymClientStatus.VENCIDO -> NovaRed to "Vencido"
        GymClientStatus.INACTIVO -> NovaSilverMuted to "Inactivo"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(680.dp)
                .padding(vertical = 12.dp)
                .testTag("client_detail_sheet"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Top Header: Client Info & Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = statusColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.5f)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = client.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    ),
                                    color = statusColor
                                )
                            }
                        }
                        Column {
                            Text(
                                text = client.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = statusColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = statusLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp
                                    ),
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onEditClick(client) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = NovaBrightBlue
                            )
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = NovaRed
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3-Tab Selector: PERFIL Y PLAN | PAGOS Y RECIBOS | MEDIDAS CORPORALES
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = NovaBrightBlue,
                            height = 3.dp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                "DATOS Y PLAN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selectedTab == 0) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        },
                        selectedContentColor = NovaBrightBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                "PAGOS (${payments.size})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selectedTab == 1) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        },
                        selectedContentColor = NovaBrightBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                "MEDICIONES (${measurements.size})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selectedTab == 2) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        },
                        selectedContentColor = NovaBrightBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Content Based on Selected Tab
                when (selectedTab) {
                    0 -> {
                        // TAB 1: DATOS DEL CLIENTE & PLAN
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Quick Action Buttons (Call, WhatsApp, Cobrar)
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (client.phone.isNotBlank()) {
                                        Button(
                                            onClick = {
                                                val cleanPhone = client.phone.replace(Regex("[^0-9]"), "")
                                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
                                                context.startActivity(intent)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Text("Llamar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                val cleanPhone = formatWhatsAppPhone(client.phone)
                                                val msg = "Hola ${client.name}, te saludamos de $gymName. Tu plan ${client.membershipType} vence el $dueDateStr por un monto de RD$ ${CobranzasViewModel.formatMoney(client.membershipFee)}."
                                                val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=" + Uri.encode(msg))
                                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                                try {
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        putExtra(Intent.EXTRA_TEXT, msg)
                                                        type = "text/plain"
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, "WhatsApp"))
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NovaGreen.copy(alpha = 0.2f),
                                                contentColor = NovaGreen
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Text("WhatsApp", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { onRecordPaymentClick(client) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NovaElectricBlue,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .height(40.dp)
                                            .testTag("detail_register_payment_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Text("Cobrar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }

                            // SECCIÓN PLAN
                            item {
                                SectionLabel("PLAN & ESTADO")
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DetailItemRow(label = "Tipo de Plan", value = "Plan ${client.membershipType}")
                                        DetailItemRow(label = "Monto de cuota", value = "RD$ ${CobranzasViewModel.formatMoney(client.membershipFee)}")
                                        DetailItemRow(label = "Último Pago", value = lastPaymentStr)
                                        DetailItemRow(label = "Próximo Pago", value = dueDateStr, isHighlight = true, highlightColor = statusColor)
                                        DetailItemRow(label = "Estado", value = statusLabel, isHighlight = true, highlightColor = statusColor)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Recordatorios WhatsApp",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Switch(
                                                checked = client.remindersEnabled,
                                                onCheckedChange = { onToggleReminders(client, it) },
                                                colors = SwitchDefaults.colors(checkedTrackColor = NovaGreen),
                                                modifier = Modifier.testTag("switch_client_reminders_${client.id}")
                                            )
                                        }
                                    }
                                }
                            }

                            // SECCIÓN DATOS DEL CLIENTE
                            item {
                                SectionLabel("DATOS DEL CLIENTE")
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DetailItemRow(label = "Nombre", value = client.name)
                                        DetailItemRow(label = "Teléfono", value = client.phone.ifBlank { "No registrado" })
                                        DetailItemRow(label = "Fecha de registro", value = joinDateStr)
                                        DetailItemRow(label = "Total acumulado pagado", value = "RD$ ${CobranzasViewModel.formatMoney(client.paidAmount)}")
                                    }
                                }
                            }

                            if (client.notes.isNotBlank()) {
                                item {
                                    SectionLabel("OBSERVACIONES")
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Notes,
                                                contentDescription = null,
                                                tint = NovaBrightBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = client.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // TAB 2: PAGOS Y FACTURAS
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "HISTORIAL DE PAGOS (${payments.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onRecordPaymentClick(client) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NovaElectricBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("+ Registrar Pago", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (payments.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No hay registros de pago previos",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(payments, key = { it.id }) { payment ->
                                        PaymentHistoryCard(
                                            payment = payment,
                                            timeFormat = timeFormat,
                                            onViewReceipt = { onOpenReceiptClick(payment) },
                                            onSendWhatsApp = {
                                                val cleanPhone = formatWhatsAppPhone(client.phone)
                                                val msg = WhatsAppHelper.buildThankYouMessage(
                                                    clientName = client.name,
                                                    gymName = gymName,
                                                    payment = payment
                                                )
                                                val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=" + Uri.encode(msg))
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                                } catch (e: Exception) {
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        putExtra(Intent.EXTRA_TEXT, msg)
                                                        type = "text/plain"
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, "Enviar Comprobante"))
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // TAB 3: MEDIDAS CORPORALES
                        BodyMeasurementsView(
                            client = client,
                            measurements = measurements,
                            onAddMeasurementClick = onAddMeasurementClick,
                            onDeleteMeasurementClick = onDeleteMeasurementClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar Cliente") },
            text = { Text("¿Estás seguro de que deseas eliminar a ${client.name}? Esta acción eliminará también su historial de pagos y mediciones.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteClick(client)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NovaRed)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            fontSize = 10.sp
        ),
        color = NovaBrightBlue,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun DetailItemRow(
    label: String,
    value: String,
    isHighlight: Boolean = false,
    highlightColor: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Bold
            ),
            color = if (isHighlight) highlightColor else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PaymentHistoryCard(
    payment: PaymentRecordEntity,
    timeFormat: SimpleDateFormat,
    onViewReceipt: () -> Unit,
    onSendWhatsApp: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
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
                Column {
                    Text(
                        text = "Membresía ${payment.membershipType} • ${payment.paymentMethod}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = timeFormat.format(Date(payment.date)),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "RD$ ${CobranzasViewModel.formatMoney(payment.amount)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                    color = NovaGreen
                )
            }

            // Receipt & WhatsApp Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text("Ver Recibo", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }

                Button(
                    onClick = onSendWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaGreen.copy(alpha = 0.2f),
                        contentColor = NovaGreen
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text("WhatsApp", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
