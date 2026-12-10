package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClientEntity
import com.example.data.SantoDomingoTime
import com.example.data.WhatsAppReminderEntity
import com.example.data.WhatsAppReminderType
import com.example.ui.ClientFilter
import com.example.ui.NovaCobroUiState
import com.example.ui.components.AdMobNativeAd
import com.example.ui.components.MetricsCard
import com.example.ui.components.PaymentItemCard
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaCyanGlow
import com.example.ui.theme.NovaDeepElectric
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaMidnightDark
import com.example.ui.theme.NovaRed
import com.example.ui.theme.NovaSilverMetallic
import com.example.ui.theme.NovaSilverMuted
import com.example.ui.theme.NovaSilverPure

@Composable
fun HomeScreen(
    uiState: NovaCobroUiState,
    onFilterSelected: (ClientFilter) -> Unit,
    onAddClientClick: () -> Unit,
    onQuickPaymentClick: () -> Unit,
    onMeasurementsClick: () -> Unit,
    onRecordPaymentClick: (ClientEntity) -> Unit,
    onClientClick: (ClientEntity) -> Unit,
    onToggleTheme: () -> Unit,
    onSendWhatsAppReminderClick: (ClientEntity, String) -> Unit = { _, _ -> },
    onConfirmReminderSentClick: (WhatsAppReminderEntity) -> Unit = {},
    onOpenPendingQueueClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val (todayStartMillis, _) = SantoDomingoTime.getTodayRange()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("home_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header: Brand, Gym Name & Sun/Moon Mode Toggle
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Logo Image
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0D1E38),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NovaElectricBlue.copy(alpha = 0.5f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.nova_cobro_icon_1788034513146),
                            contentDescription = "Logo Nova Cobro",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Column {
                        // Animated Elegant Bluish Shimmer: NOVA -> COBRO
                        val infiniteTransition = rememberInfiniteTransition(label = "nova_cobro_shimmer")
                        val shimmerTranslate by infiniteTransition.animateFloat(
                            initialValue = -250f,
                            targetValue = 650f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 3500, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "shimmer_translate"
                        )

                        val baseTextColor = if (uiState.isDarkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                        val blueShimmerColors = listOf(
                            baseTextColor,
                            baseTextColor,
                            NovaDeepElectric,
                            NovaElectricBlue,
                            NovaBrightBlue,
                            NovaCyanGlow,
                            Color.White,
                            NovaCyanGlow,
                            NovaBrightBlue,
                            NovaElectricBlue,
                            baseTextColor,
                            baseTextColor
                        )

                        val shimmerBrush = Brush.linearGradient(
                            colors = blueShimmerColors,
                            start = Offset(shimmerTranslate, 0f),
                            end = Offset(shimmerTranslate + 220f, 0f)
                        )

                        Text(
                            text = "NOVA COBRO",
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                fontSize = 20.sp,
                                brush = shimmerBrush
                            ),
                            modifier = Modifier.testTag("nova_cobro_brand_title")
                        )
                        Text(
                            text = uiState.gymName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = NovaBrightBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Sun / Moon Mode Toggle Button (☀️ / 🌙)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("theme_toggle_button")
                    ) {
                        if (uiState.isDarkMode) {
                            Icon(
                                imageVector = Icons.Default.LightMode,
                                contentDescription = "Modo Claro",
                                tint = NovaAmber,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = "Modo Oscuro",
                                tint = NovaElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Metrics Banner: Total Miembros, Cobrado Hoy, Total Mes, Próximos, Vencidos
        item {
            MetricsCard(
                totalClients = uiState.totalClientsCount,
                collectedToday = uiState.todayCollectedAmount,
                collectedMonth = uiState.monthCollectedAmount,
                expiringSoon = uiState.expiringSoonCount,
                overdue = uiState.overdueCount,
                activeFilter = uiState.activeFilter,
                onFilterSelected = onFilterSelected
            )
        }

        // Responsive Action Buttons: [+ NUEVO CLIENTE] [REGISTRAR PAGO] [MEDICIONES]
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isCompact = maxWidth < 420.dp

                if (isCompact) {
                    // Two rows layout for compact phones:
                    // Row 1: [+ NUEVO CLIENTE] [REGISTRAR PAGO]
                    // Row 2: [MEDICIONES CORPORALES]
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // BOTÓN 1: + NUEVO CLIENTE
                            Button(
                                onClick = onAddClientClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_add_new_client_main"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NovaElectricBlue,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "+ CLIENTE",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // BOTÓN 2: REGISTRAR PAGO
                            Button(
                                onClick = onQuickPaymentClick,
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(48.dp)
                                    .testTag("btn_quick_payment_main"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NovaGreen,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Payments,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "REGISTRAR PAGO",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.5.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // BOTÓN 3: MEDICIONES CORPORALES
                        Surface(
                            onClick = onMeasurementsClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("btn_measurements_main"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, NovaBrightBlue.copy(alpha = 0.4f)),
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Straighten,
                                    contentDescription = null,
                                    tint = NovaBrightBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MEDICIONES CORPORALES",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp,
                                        fontSize = 12.5.sp
                                    ),
                                    color = NovaBrightBlue
                                )
                            }
                        }
                    }
                } else {
                    // Single row layout for wider screens / tablets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // BOTÓN 1: + NUEVO CLIENTE
                        Button(
                            onClick = onAddClientClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_add_new_client_main"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NovaElectricBlue,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "+ NUEVO CLIENTE",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        // BOTÓN 2: REGISTRAR PAGO
                        Button(
                            onClick = onQuickPaymentClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_quick_payment_main"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NovaGreen,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "REGISTRAR PAGO",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        // BOTÓN 3: MEDICIONES
                        Surface(
                            onClick = onMeasurementsClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_measurements_main"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(1.dp, NovaBrightBlue.copy(alpha = 0.5f)),
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Straighten,
                                    contentDescription = null,
                                    tint = NovaBrightBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MEDICIONES",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp,
                                        fontSize = 12.sp
                                    ),
                                    color = NovaBrightBlue,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Native Ad Unit (displayed when loaded, collapses to 0 height if not loaded)
        item {
            AdMobNativeAd(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        // Bandeja de pendientes WhatsApp (si hay mensajes guardados sin conexión)
        if (uiState.pendingOfflineCount > 0) {
            item {
                Surface(
                    onClick = onOpenPendingQueueClick,
                    shape = RoundedCornerShape(14.dp),
                    color = NovaAmber.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NovaAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_pending_whatsapp_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bandeja de pendientes WhatsApp",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                color = NovaAmber
                            )
                            Text(
                                text = "${uiState.pendingOfflineCount} mensaje(s) guardados sin internet listos para revisar",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "ABRIR",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = NovaAmber
                        )
                    }
                }
            }
        }

        // 🔴 PAGOS VENCIDOS SECTION (Priority 1)
        if (uiState.overdueClients.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "🔴 PAGOS VENCIDOS",
                    count = uiState.overdueClients.size,
                    color = NovaRed
                )
            }

            items(uiState.overdueClients, key = { "overdue_${it.id}" }) { client ->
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

        // 🔔 PRÓXIMOS A VENCER SECTION (Todos los usuarios marcados en amarillo con campana)
        val upcomingClients = uiState.upcomingExpiringClients.distinctBy { it.id }
        if (upcomingClients.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "🔔 PRÓXIMOS A VENCER",
                    count = upcomingClients.size,
                    color = NovaAmber
                )
            }

            items(upcomingClients, key = { "upcoming_${it.id}" }) { client ->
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

        // ✅ COBRADOS HOY SECTION
        if (uiState.paidTodayClients.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "✅ COBRADOS HOY",
                    count = uiState.paidTodayClients.size,
                    color = NovaGreen
                )
            }

            items(uiState.paidTodayClients, key = { "paid_today_${it.id}" }) { client ->
                PaymentItemCard(
                    client = client,
                    todayStartMillis = todayStartMillis,
                    gymName = uiState.gymName,
                    onRecordPaymentClick = onRecordPaymentClick,
                    onCardClick = onClientClick
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontSize = 13.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = color.copy(alpha = 0.15f)
        ) {
            Text(
                text = "$count clientes",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = color,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
