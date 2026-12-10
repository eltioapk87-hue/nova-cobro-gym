package com.example.ui

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationImportant
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdInterstitialManager
import com.example.data.SantoDomingoTime
import com.example.ui.components.AddClientDialog
import com.example.ui.components.AddMeasurementDialog
import com.example.ui.components.AdMobBanner
import com.example.ui.components.ClientDetailSheet
import com.example.ui.components.EditClientDialog
import com.example.ui.components.LocalBackupRestoreConfirmationDialog
import com.example.ui.components.MeasurementsHubDialog
import com.example.ui.components.QuickPaymentDialog
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.RecordPaymentDialog
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UpcomingScreen
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaBrightBlue
import com.example.ui.theme.NovaElectricBlue
import com.example.ui.theme.NovaGreen
import com.example.ui.theme.NovaRed

@Composable
fun CobranzasHomeScreen(
    viewModel: CobranzasViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSplash by rememberSaveable { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val activity = context as? Activity

    val createLocalBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { destinationUri ->
        if (destinationUri != null) {
            viewModel.exportLocalBackupToUri(context, destinationUri)
        }
    }

    val openLocalRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { sourceUri ->
        if (sourceUri != null) {
            viewModel.prepareLocalRestoreFromUri(context, sourceUri)
        }
    }

    fun launchSaveLocalBackupPicker() {
        createLocalBackupLauncher.launch(viewModel.generateSuggestedLocalBackupFileName())
    }

    fun launchOpenLocalBackupPicker() {
        openLocalRestoreLauncher.launch(
            arrayOf("application/json", "text/plain", "application/octet-stream")
        )
    }

    fun triggerJsonBackupExport() {
        viewModel.shareLocalBackupJsonAsync(context) { uri ->
            if (uri != null) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Compartir copia de seguridad"))
            }
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Crossfade(
        targetState = showSplash,
        label = "splash_crossfade"
    ) { isSplash ->
        if (isSplash) {
            NovaSplashScreen(
                onSplashFinished = { showSplash = false }
            )
        } else {
            Scaffold(
                modifier = modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AdMobBanner(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        NovaBottomNavigation(
                            currentTab = uiState.currentTab,
                            onTabSelected = { viewModel.selectTab(it) },
                            pendingBadgeCount = uiState.overdueCount + uiState.expiringSoonCount
                        )
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp) // Responsive tablet & desktop constraint
                    ) {
                        AnimatedContent(
                            targetState = uiState.currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content_transition"
                        ) { tab ->
                            when (tab) {
                                GymNavTab.HOME -> {
                                    HomeScreen(
                                        uiState = uiState,
                                        onFilterSelected = { filter ->
                                            viewModel.setFilter(filter)
                                            viewModel.selectTab(GymNavTab.CLIENTS)
                                        },
                                        onAddClientClick = { viewModel.openAddClientDialog() },
                                        onQuickPaymentClick = { viewModel.openQuickPaymentDialog() },
                                        onMeasurementsClick = { viewModel.openMeasurementsHub() },
                                        onRecordPaymentClick = { client -> viewModel.openPaymentDialog(client) },
                                        onClientClick = { client -> viewModel.openClientDetail(client) },
                                        onToggleTheme = { viewModel.toggleDarkMode() },
                                        onSendWhatsAppReminderClick = { client, type ->
                                            viewModel.sendOrQueueWhatsAppReminder(client, type)
                                        },
                                        onConfirmReminderSentClick = { reminder ->
                                            viewModel.confirmReminderSentManually(reminder)
                                        },
                                        onOpenPendingQueueClick = {
                                            viewModel.selectUpcomingSection(1)
                                            viewModel.selectTab(GymNavTab.UPCOMING)
                                        }
                                    )
                                }
                                GymNavTab.CLIENTS -> {
                                    ClientsScreen(
                                        uiState = uiState,
                                        onSearchChange = { viewModel.onSearchQueryChanged(it) },
                                        onFilterSelected = { viewModel.setFilter(it) },
                                        onClientClick = { client -> viewModel.openClientDetail(client) },
                                        onAddClientClick = { viewModel.openAddClientDialog() }
                                    )
                                }
                                 GymNavTab.PAYMENTS -> {
                                    PaymentsScreen(
                                        uiState = uiState,
                                        onReceiptClick = { payment ->
                                            viewModel.openReceiptForPayment(payment)
                                        }
                                    )
                                }
                                GymNavTab.UPCOMING -> {
                                    UpcomingScreen(
                                        uiState = uiState,
                                        onRecordPaymentClick = { client -> viewModel.openPaymentDialog(client) },
                                        onClientClick = { client -> viewModel.openClientDetail(client) },
                                        onSelectSection = { section -> viewModel.selectUpcomingSection(section) },
                                        onSendWhatsAppReminderClick = { client, type ->
                                            viewModel.sendOrQueueWhatsAppReminder(client, type)
                                        },
                                        onOpenPreparedReminderClick = { reminder ->
                                            viewModel.openPreparedReminderInWhatsApp(reminder)
                                        },
                                        onConfirmReminderSentClick = { reminder ->
                                            viewModel.confirmReminderSentManually(reminder)
                                        },
                                        onDeleteReminderClick = { reminder ->
                                            viewModel.deleteWhatsAppReminder(reminder)
                                        }
                                    )
                                }
                                GymNavTab.SETTINGS -> {
                                    SettingsScreen(
                                        uiState = uiState,
                                        onSaveGymName = { name -> viewModel.setGymName(name) },
                                        onToggleTheme = { viewModel.toggleDarkMode() },
                                        onExportLocalBackup = { launchSaveLocalBackupPicker() },
                                        onRestoreLocalBackup = { launchOpenLocalBackupPicker() },
                                        onShareLocalBackup = { triggerJsonBackupExport() },
                                        onShowMessage = { msg -> viewModel.showSnackbar(msg) }
                                    )
                                }

                            }
                        }
                    }
                }

                // Add Client Dialog
                if (uiState.isAddClientDialogOpen) {
                    AddClientDialog(
                        onDismiss = { viewModel.closeAddClientDialog() },
                        onConfirm = { name, phone, type, fee, initialPaid, notes, remindersEnabled ->
                            viewModel.addNewClient(name, phone, type, fee, initialPaid, notes, remindersEnabled)
                            activity?.let { AdInterstitialManager.showInterstitial(it) {} }
                        }
                    )
                }

                // Edit Client Dialog
                uiState.clientToEdit?.let { client ->
                    EditClientDialog(
                        client = client,
                        onDismiss = { viewModel.closeEditClientDialog() },
                        onConfirm = { name, phone, type, fee, nextDue, notes, remindersEnabled ->
                            viewModel.updateClient(client, name, phone, type, fee, nextDue, notes, remindersEnabled)
                        }
                    )
                }

                // Quick Payment Dialog (Search & Record payment for any client)
                if (uiState.isQuickPaymentDialogOpen) {
                    QuickPaymentDialog(
                        allClients = uiState.allClients,
                        preSelectedClient = uiState.clientForPaymentDialog,
                        onDismiss = { viewModel.closeQuickPaymentDialog() },
                        onConfirmPayment = { client, amount, type, method, note, dateMillis ->
                            viewModel.recordQuickPayment(client, amount, type, method, note, dateMillis)
                            activity?.let { AdInterstitialManager.showInterstitial(it) {} }
                        }
                    )
                }

                // Measurements Hub Dialog (Search & View/Add body measurements for any client)
                if (uiState.isMeasurementsHubOpen) {
                    MeasurementsHubDialog(
                        allClients = uiState.allClients,
                        preSelectedClient = uiState.clientForMeasurementsHub,
                        getMeasurementsForClient = { clientId -> viewModel.getMeasurementsForClient(clientId) },
                        onAddMeasurementClick = { client -> viewModel.openAddMeasurementDialog(client) },
                        onDeleteMeasurementClick = { measurement -> viewModel.deleteBodyMeasurement(measurement) },
                        onDismiss = { viewModel.closeMeasurementsHub() }
                    )
                }

                // Record Payment Dialog (From Client Card or Client Detail)
                if (!uiState.isQuickPaymentDialogOpen) {
                    uiState.clientForPaymentDialog?.let { client ->
                        RecordPaymentDialog(
                            client = client,
                            onDismiss = { viewModel.closePaymentDialog() },
                            onConfirm = { amount, type, method, note ->
                                viewModel.recordCustomPayment(client, amount, type, method, note)
                                activity?.let { AdInterstitialManager.showInterstitial(it) {} }
                            }
                        )
                    }
                }

                // Add Measurement Dialog
                uiState.clientForMeasurementDialog?.let { client ->
                    AddMeasurementDialog(
                        client = client,
                        onDismiss = { viewModel.closeAddMeasurementDialog() },
                        onConfirm = { measurement ->
                            viewModel.addBodyMeasurement(measurement)
                            viewModel.closeAddMeasurementDialog()
                        }
                    )
                }

                // Client Detail Sheet
                uiState.clientForDetailSheet?.let { client ->
                    val (todayStartMillis, _) = SantoDomingoTime.getTodayRange()
                    ClientDetailSheet(
                        client = client,
                        todayStartMillis = todayStartMillis,
                        gymName = uiState.gymName,
                        paymentsFlow = viewModel.getPaymentsForClient(client.id),
                        measurementsFlow = viewModel.getMeasurementsForClient(client.id),
                        onDismiss = { viewModel.closeClientDetail() },
                        onRecordPaymentClick = { viewModel.openPaymentDialog(client) },
                        onAddMeasurementClick = { viewModel.openAddMeasurementDialog(client) },
                        onDeleteMeasurementClick = { viewModel.deleteBodyMeasurement(it) },
                        onOpenReceiptClick = { viewModel.openReceiptForPayment(it) },
                        onEditClick = { viewModel.openEditClientDialog(client) },
                        onDeleteClick = { viewModel.deleteClient(client) },
                        onToggleReminders = { targetClient, enabled ->
                            viewModel.toggleClientReminders(targetClient, enabled)
                        }
                    )
                }

                // Receipt Dialog
                if (uiState.isReceiptDialogOpen && uiState.latestReceiptPayment != null) {
                    val payment = uiState.latestReceiptPayment!!
                    val clientMatch = uiState.latestReceiptClient
                        ?: uiState.allClients.find { it.id == payment.clientId }
                        ?: uiState.allClients.find { it.name.trim().equals(payment.clientName.trim(), ignoreCase = true) }
                    val resolvedPhone = uiState.latestReceiptClientPhone.ifBlank {
                        clientMatch?.phone ?: ""
                    }.trim()
                    val matchedThankYou = uiState.latestThankYouReminder
                        ?: uiState.allWhatsAppReminders.firstOrNull {
                            it.paymentId == payment.id && it.type == com.example.data.WhatsAppReminderType.AGRADECIMIENTO
                        }
                    ReceiptDialog(
                        payment = payment,
                        gymName = uiState.gymName,
                        clientPhone = resolvedPhone,
                        client = clientMatch,
                        allClients = uiState.allClients,
                        thankYouReminder = matchedThankYou,
                        onSendThankYouClick = { reminder ->
                            viewModel.openPreparedReminderInWhatsApp(reminder)
                        },
                        onDismiss = { viewModel.closeReceiptDialog() }
                    )
                }

                // Manual Confirmation Dialog after opening WhatsApp (NEVER auto-marks as sent)
                uiState.reminderAwaitingConfirm?.let { pendingConfirm ->
                    AlertDialog(
                        onDismissRequest = { viewModel.dismissManualConfirmDialog() },
                        title = {
                            Text(
                                text = "Confirmar envío por WhatsApp",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = "Se abrió WhatsApp en el chat de ${pendingConfirm.clientName} con el mensaje listo. ¿Confirmas manualmente que ya enviaste el mensaje?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = { viewModel.confirmReminderSentManually(pendingConfirm) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NovaGreen,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("btn_dialog_confirm_whatsapp_sent")
                            ) {
                                Text("Confirmar como enviado", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { viewModel.dismissManualConfirmDialog() },
                                modifier = Modifier.testTag("btn_dialog_leave_whatsapp_pending")
                            ) {
                                Text("Dejar pendiente")
                            }
                        }
                    )
                }

                // Local JSON Backup Restore Confirmation Dialog (works offline without Google)
                uiState.pendingLocalRestore?.let { pendingRestore ->
                    LocalBackupRestoreConfirmationDialog(
                        pendingRestore = pendingRestore,
                        isBusy = uiState.isLocalBackupBusy,
                        hasCurrentDataToBackup = uiState.allClients.isNotEmpty() || uiState.allPayments.isNotEmpty(),
                        onBackupCurrentFirstClick = { launchSaveLocalBackupPicker() },
                        onConfirmRestoreClick = { viewModel.confirmLocalRestoreFromFile() },
                        onDismissClick = { viewModel.dismissLocalRestoreConfirmation() }
                    )
                }
            }
        }
    }
}

@Composable
private fun NovaBottomNavigation(
    currentTab: GymNavTab,
    onTabSelected: (GymNavTab) -> Unit,
    pendingBadgeCount: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 12.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.height(68.dp)
        ) {
            val tabs = listOf(
                NavTabItem(GymNavTab.HOME, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
                NavTabItem(GymNavTab.CLIENTS, "Clientes", Icons.Filled.Group, Icons.Outlined.Group),
                NavTabItem(GymNavTab.PAYMENTS, "Pagos", Icons.Filled.Payments, Icons.Outlined.Payments),
                NavTabItem(GymNavTab.UPCOMING, "Próximos", Icons.Filled.NotificationImportant, Icons.Outlined.NotificationImportant, pendingBadgeCount),
                NavTabItem(GymNavTab.SETTINGS, "Ajustes", Icons.Filled.Settings, Icons.Outlined.Settings)
            )

            tabs.forEach { item ->
                val isSelected = currentTab == item.tab
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(item.tab) },
                    icon = {
                        if (item.badgeCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = NovaRed,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = item.badgeCount.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NovaBrightBlue,
                        selectedTextColor = NovaBrightBlue,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = NovaElectricBlue.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("nav_tab_${item.tab.name}")
                )
            }
        }
    }
}

private data class NavTabItem(
    val tab: GymNavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)
