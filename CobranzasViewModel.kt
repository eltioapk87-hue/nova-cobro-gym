package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BodyMeasurementEntity
import com.example.data.ClientEntity
import com.example.data.CobranzasRepository
import com.example.data.GymClientStatus
import com.example.data.GymPreferences
import com.example.data.PaymentRecordEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Context
import android.net.Uri
import com.example.data.LocalBackupPayload
import com.example.data.LocalBackupRepository
import com.example.data.PrepareReminderResult
import com.example.data.SantoDomingoTime
import com.example.data.WhatsAppReminderEntity
import com.example.data.WhatsAppReminderStatus
import com.example.util.WhatsAppHelper

enum class GymNavTab(val label: String) {
    HOME("Inicio"),
    CLIENTS("Clientes"),
    PAYMENTS("Pagos"),
    UPCOMING("Próximos"),
    SETTINGS("Ajustes")
}

enum class ClientFilter(val label: String) {
    ALL("Todos"),
    AL_DIA("Al día"),
    PROXIMOS("Próximos"),
    VENCIDOS("Vencidos"),
    PAGADOS_HOY("Pagados hoy")
}

data class PendingLocalRestore(
    val payload: LocalBackupPayload,
    val sourceLabel: String,
    val hasBackedUpCurrentData: Boolean = false
)

// Full UI State for Nova Cobro
data class NovaCobroUiState(
    val currentTab: GymNavTab = GymNavTab.HOME,
    val gymName: String = "Nova Cobro",
    val isDarkMode: Boolean = true,
    val totalClientsCount: Int = 0,
    val activeMembersCount: Int = 0,
    val dueTodayCount: Int = 0,
    val overdueCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val todayCollectedAmount: Double = 0.0,
    val monthCollectedAmount: Double = 0.0,
    val allClients: List<ClientEntity> = emptyList(),
    val filteredClients: List<ClientEntity> = emptyList(),
    val paidTodayClients: List<ClientEntity> = emptyList(),
    val dueTodayClients: List<ClientEntity> = emptyList(),
    val upcomingExpiringClients: List<ClientEntity> = emptyList(),
    val overdueClients: List<ClientEntity> = emptyList(),
    val allPayments: List<PaymentRecordEntity> = emptyList(),
    val todayPayments: List<PaymentRecordEntity> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: ClientFilter = ClientFilter.ALL,
    // Dialog & Sheet States
    val isAddClientDialogOpen: Boolean = false,
    val isQuickPaymentDialogOpen: Boolean = false,
    val isMeasurementsHubOpen: Boolean = false,
    val clientForMeasurementsHub: ClientEntity? = null,
    val clientToEdit: ClientEntity? = null,
    val clientForPaymentDialog: ClientEntity? = null,
    val clientForDetailSheet: ClientEntity? = null,
    val clientForMeasurementDialog: ClientEntity? = null,
    val latestReceiptPayment: PaymentRecordEntity? = null,
    val latestReceiptClient: ClientEntity? = null,
    val latestReceiptClientPhone: String = "",
    val isReceiptDialogOpen: Boolean = false,
    val snackbarMessage: String? = null,
    // WhatsApp Reminders, Pending Offline Queue & History
    val allWhatsAppReminders: List<WhatsAppReminderEntity> = emptyList(),
    val pendingWhatsAppReminders: List<WhatsAppReminderEntity> = emptyList(),
    val pendingOfflineCount: Int = 0,
    val reminderAwaitingConfirm: WhatsAppReminderEntity? = null,
    val latestThankYouReminder: WhatsAppReminderEntity? = null,
    val upcomingSelectedSection: Int = 0,
    // Independent Local Backup State (works without Google / Firebase / Internet)
    val lastLocalBackupTimestamp: Long = 0L,
    val lastLocalBackupLocation: String = "",
    val lastLocalBackupSummary: String = "",
    val isLocalBackupBusy: Boolean = false,
    val pendingLocalRestore: PendingLocalRestore? = null
)

private data class DialogState(
    val currentTab: GymNavTab = GymNavTab.HOME,
    val isAddClientDialogOpen: Boolean = false,
    val isQuickPaymentDialogOpen: Boolean = false,
    val isMeasurementsHubOpen: Boolean = false,
    val clientForMeasurementsHub: ClientEntity? = null,
    val clientToEdit: ClientEntity? = null,
    val clientForPaymentDialog: ClientEntity? = null,
    val clientForDetailSheet: ClientEntity? = null,
    val clientForMeasurementDialog: ClientEntity? = null,
    val latestReceiptPayment: PaymentRecordEntity? = null,
    val latestReceiptClient: ClientEntity? = null,
    val latestReceiptClientPhone: String = "",
    val isReceiptDialogOpen: Boolean = false,
    val snackbarMessage: String? = null,
    val reminderAwaitingConfirm: WhatsAppReminderEntity? = null,
    val latestThankYouReminder: WhatsAppReminderEntity? = null,
    val upcomingSelectedSection: Int = 0,
    val isLocalBackupBusy: Boolean = false,
    val pendingLocalRestore: PendingLocalRestore? = null
)

class CobranzasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CobranzasRepository
    val gymPreferences: GymPreferences
    val localBackupRepository: LocalBackupRepository = LocalBackupRepository()

    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow(ClientFilter.ALL)
    private val _dialogState = MutableStateFlow(DialogState())

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CobranzasRepository(db.cobranzasDao())
        gymPreferences = GymPreferences(application)

        // Ensure demo data is cleaned on startup/update
        viewModelScope.launch {
            if (!gymPreferences.hasCleanedDemoData) {
                repository.clearDatabase()
                gymPreferences.setDemoDataCleaned(true)
            }
        }
    }

    private val localBackupPrefFlow = combine(
        gymPreferences.lastLocalBackupTimestamp,
        gymPreferences.lastLocalBackupLocation,
        gymPreferences.lastLocalBackupSummary
    ) { time, location, summary ->
        Triple(time, location, summary)
    }

    private val preferencesFlow = combine(
        gymPreferences.gymName,
        gymPreferences.isDarkMode,
        localBackupPrefFlow
    ) { name, isDark, localPref ->
        PrefData(
            gymName = name,
            isDarkMode = isDark,
            lastLocalBackupTimestamp = localPref.first,
            lastLocalBackupLocation = localPref.second,
            lastLocalBackupSummary = localPref.third
        )
    }

    private data class PrefData(
        val gymName: String,
        val isDarkMode: Boolean,
        val lastLocalBackupTimestamp: Long,
        val lastLocalBackupLocation: String,
        val lastLocalBackupSummary: String
    )

    private val baseDataFlow = combine(
        repository.allClients,
        repository.allPayments,
        repository.getTodayPayments(),
        repository.allWhatsAppReminders,
        preferencesFlow
    ) { clients, allPayments, todayPayments, allReminders, pref ->
        val (startOfToday, endOfToday) = SantoDomingoTime.getTodayRange()
        val threeDaysAhead = startOfToday + (3L * 24 * 3600 * 1000)

        // Today Collected
        val todayTotal = todayPayments.sumOf { it.amount }

        // Month Collected (en zona horaria America/Santo_Domingo)
        val startOfMonth = SantoDomingoTime.getMonthStart()
        val monthTotal = allPayments.filter { it.date >= startOfMonth }.sumOf { it.amount }

        // Categorize clients cleanly aligned with getGymStatus (matching badge colors)
        val paidToday = clients.filter { it.lastPaymentDate in startOfToday..endOfToday }
        val dueToday = clients.filter { it.lastPaymentDate !in startOfToday..endOfToday && it.nextDueDate in startOfToday..endOfToday }
        val expiringSoon = clients.filter {
            it.status == "ACTIVO" &&
            it.lastPaymentDate !in startOfToday..endOfToday &&
            it.getGymStatus(startOfToday) == GymClientStatus.PROXIMO_A_VENCER
        }
        val overdue = clients.filter {
            it.status == "ACTIVO" &&
            it.lastPaymentDate !in startOfToday..endOfToday &&
            it.getGymStatus(startOfToday) == GymClientStatus.VENCIDO
        }
        val activeCount = clients.count { it.status == "ACTIVO" }
        val pendingReminders = allReminders.filter {
            it.status != WhatsAppReminderStatus.CONFIRMADO_ENVIADO
        }

        Tuple5(
            clients = clients,
            allPayments = allPayments,
            todayPayments = todayPayments,
            allReminders = allReminders,
            pendingReminders = pendingReminders,
            todayTotal = todayTotal,
            monthTotal = monthTotal,
            paidToday = paidToday,
            dueToday = dueToday,
            expiringSoon = expiringSoon,
            overdue = overdue,
            activeCount = activeCount,
            gymName = pref.gymName,
            isDarkMode = pref.isDarkMode,
            lastLocalBackupTimestamp = pref.lastLocalBackupTimestamp,
            lastLocalBackupLocation = pref.lastLocalBackupLocation,
            lastLocalBackupSummary = pref.lastLocalBackupSummary,
            startOfToday = startOfToday,
            endOfToday = endOfToday,
            threeDaysAhead = threeDaysAhead
        )
    }

    private data class Tuple5(
        val clients: List<ClientEntity>,
        val allPayments: List<PaymentRecordEntity>,
        val todayPayments: List<PaymentRecordEntity>,
        val allReminders: List<WhatsAppReminderEntity>,
        val pendingReminders: List<WhatsAppReminderEntity>,
        val todayTotal: Double,
        val monthTotal: Double,
        val paidToday: List<ClientEntity>,
        val dueToday: List<ClientEntity>,
        val expiringSoon: List<ClientEntity>,
        val overdue: List<ClientEntity>,
        val activeCount: Int,
        val gymName: String,
        val isDarkMode: Boolean,
        val lastLocalBackupTimestamp: Long,
        val lastLocalBackupLocation: String,
        val lastLocalBackupSummary: String,
        val startOfToday: Long,
        val endOfToday: Long,
        val threeDaysAhead: Long
    )

    private val combinedWithFilter = combine(
        baseDataFlow,
        _searchQuery,
        _activeFilter,
        _dialogState
    ) { base, query, filter, dialog ->
        val filtered = base.clients.filter { client ->
            val matchesQuery = query.isBlank() ||
                client.name.contains(query, ignoreCase = true) ||
                client.phone.contains(query, ignoreCase = true) ||
                client.membershipType.contains(query, ignoreCase = true) ||
                client.notes.contains(query, ignoreCase = true)

            val status = client.getGymStatus(base.startOfToday)
            val hasPaidToday = client.lastPaymentDate in base.startOfToday..base.endOfToday
            val matchesFilter = when (filter) {
                ClientFilter.ALL -> true
                ClientFilter.AL_DIA -> (status == GymClientStatus.AL_DIA && client.status == "ACTIVO") || hasPaidToday
                ClientFilter.PROXIMOS -> status == GymClientStatus.PROXIMO_A_VENCER && !hasPaidToday && client.status == "ACTIVO"
                ClientFilter.VENCIDOS -> status == GymClientStatus.VENCIDO && !hasPaidToday && client.status == "ACTIVO"
                ClientFilter.PAGADOS_HOY -> hasPaidToday
            }
            matchesQuery && matchesFilter
        }

        NovaCobroUiState(
            currentTab = dialog.currentTab,
            gymName = base.gymName,
            isDarkMode = base.isDarkMode,
            totalClientsCount = base.clients.size,
            activeMembersCount = base.activeCount,
            dueTodayCount = base.dueToday.size,
            overdueCount = base.overdue.size,
            expiringSoonCount = base.expiringSoon.size,
            todayCollectedAmount = base.todayTotal,
            monthCollectedAmount = base.monthTotal,
            allClients = base.clients,
            filteredClients = filtered,
            paidTodayClients = base.paidToday,
            dueTodayClients = base.dueToday,
            upcomingExpiringClients = base.expiringSoon,
            overdueClients = base.overdue,
            allPayments = base.allPayments,
            todayPayments = base.todayPayments,
            searchQuery = query,
            activeFilter = filter,
            isAddClientDialogOpen = dialog.isAddClientDialogOpen,
            isQuickPaymentDialogOpen = dialog.isQuickPaymentDialogOpen,
            isMeasurementsHubOpen = dialog.isMeasurementsHubOpen,
            clientForMeasurementsHub = dialog.clientForMeasurementsHub,
            clientToEdit = dialog.clientToEdit,
            clientForPaymentDialog = dialog.clientForPaymentDialog,
            clientForDetailSheet = dialog.clientForDetailSheet,
            clientForMeasurementDialog = dialog.clientForMeasurementDialog,
            latestReceiptPayment = dialog.latestReceiptPayment,
            latestReceiptClient = dialog.latestReceiptClient,
            latestReceiptClientPhone = dialog.latestReceiptClientPhone,
            isReceiptDialogOpen = dialog.isReceiptDialogOpen,
            snackbarMessage = dialog.snackbarMessage,
            allWhatsAppReminders = base.allReminders,
            pendingWhatsAppReminders = base.pendingReminders,
            pendingOfflineCount = base.pendingReminders.count { it.pendingOffline },
            reminderAwaitingConfirm = dialog.reminderAwaitingConfirm,
            latestThankYouReminder = dialog.latestThankYouReminder,
            upcomingSelectedSection = dialog.upcomingSelectedSection,
            lastLocalBackupTimestamp = base.lastLocalBackupTimestamp,
            lastLocalBackupLocation = base.lastLocalBackupLocation,
            lastLocalBackupSummary = base.lastLocalBackupSummary,
            isLocalBackupBusy = dialog.isLocalBackupBusy,
            pendingLocalRestore = dialog.pendingLocalRestore
        )
    }

    val uiState: StateFlow<NovaCobroUiState> = combinedWithFilter.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NovaCobroUiState()
    )

    // Navigation Tab
    fun selectTab(tab: GymNavTab) {
        _dialogState.value = _dialogState.value.copy(currentTab = tab)
    }

    fun selectUpcomingSection(section: Int) {
        _dialogState.value = _dialogState.value.copy(upcomingSelectedSection = section)
    }

    // Search & Filter
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: ClientFilter) {
        _activeFilter.value = filter
    }

    // Theme & Gym Name Customization
    fun toggleDarkMode() {
        gymPreferences.toggleTheme()
    }

    fun setGymName(name: String) {
        gymPreferences.setGymName(name)
        _dialogState.value = _dialogState.value.copy(
            snackbarMessage = "Nombre actualizado a: ${gymPreferences.gymName.value}"
        )
    }

    // Dialog Controls
    fun openAddClientDialog() {
        _dialogState.value = _dialogState.value.copy(isAddClientDialogOpen = true)
    }

    fun closeAddClientDialog() {
        _dialogState.value = _dialogState.value.copy(isAddClientDialogOpen = false)
    }

    fun openQuickPaymentDialog(client: ClientEntity? = null) {
        _dialogState.value = _dialogState.value.copy(
            isQuickPaymentDialogOpen = true,
            clientForPaymentDialog = client
        )
    }

    fun closeQuickPaymentDialog() {
        _dialogState.value = _dialogState.value.copy(
            isQuickPaymentDialogOpen = false,
            clientForPaymentDialog = null
        )
    }

    fun openMeasurementsHub(client: ClientEntity? = null) {
        _dialogState.value = _dialogState.value.copy(
            isMeasurementsHubOpen = true,
            clientForMeasurementsHub = client
        )
    }

    fun closeMeasurementsHub() {
        _dialogState.value = _dialogState.value.copy(
            isMeasurementsHubOpen = false,
            clientForMeasurementsHub = null
        )
    }

    fun openEditClientDialog(client: ClientEntity) {
        _dialogState.value = _dialogState.value.copy(
            clientToEdit = client,
            clientForDetailSheet = null
        )
    }

    fun closeEditClientDialog() {
        _dialogState.value = _dialogState.value.copy(clientToEdit = null)
    }

    fun openPaymentDialog(client: ClientEntity) {
        _dialogState.value = _dialogState.value.copy(
            clientForPaymentDialog = client,
            clientForDetailSheet = null
        )
    }

    fun closePaymentDialog() {
        _dialogState.value = _dialogState.value.copy(clientForPaymentDialog = null)
    }

    fun openClientDetail(client: ClientEntity) {
        _dialogState.value = _dialogState.value.copy(clientForDetailSheet = client)
    }

    fun closeClientDetail() {
        _dialogState.value = _dialogState.value.copy(clientForDetailSheet = null)
    }

    fun openAddMeasurementDialog(client: ClientEntity) {
        _dialogState.value = _dialogState.value.copy(clientForMeasurementDialog = client)
    }

    fun closeAddMeasurementDialog() {
        _dialogState.value = _dialogState.value.copy(clientForMeasurementDialog = null)
    }

    fun openReceiptForPayment(payment: PaymentRecordEntity) {
        viewModelScope.launch {
            val client = repository.getClientDirect(payment.clientId, payment.clientName)
                ?: uiState.value.allClients.find { it.id == payment.clientId }
                ?: uiState.value.allClients.find { it.name.trim().equals(payment.clientName.trim(), ignoreCase = true) }
            val phone = client?.phone?.trim() ?: ""
            _dialogState.value = _dialogState.value.copy(
                latestReceiptPayment = payment,
                latestReceiptClient = client,
                latestReceiptClientPhone = phone,
                isReceiptDialogOpen = true
            )
        }
    }

    fun closeReceiptDialog() {
        _dialogState.value = _dialogState.value.copy(
            isReceiptDialogOpen = false,
            latestReceiptPayment = null,
            latestReceiptClient = null,
            latestReceiptClientPhone = "",
            latestThankYouReminder = null
        )
    }

    fun showSnackbar(message: String) {
        _dialogState.value = _dialogState.value.copy(snackbarMessage = message)
    }

    fun clearSnackbar() {
        _dialogState.value = _dialogState.value.copy(snackbarMessage = null)
    }

    // Actions
    fun quickCollect(client: ClientEntity) {
        viewModelScope.launch {
            val now = SantoDomingoTime.nowMillis()
            val payment = repository.recordPayment(
                client = client,
                amount = client.membershipFee,
                membershipType = client.membershipType,
                paymentMethod = "EFECTIVO",
                note = "Cobro rápido de membresía ${client.membershipType.lowercase()}",
                paymentDate = now
            )
            val isOnline = WhatsAppHelper.isInternetAvailable(getApplication())
            val thankYou = repository.prepareThankYouForPayment(
                client = client.copy(nextDueDate = payment.nextDueDateAfter),
                payment = payment,
                gymName = gymPreferences.gymName.value,
                isOnline = isOnline
            )
            val offlineSuffix = if (thankYou != null && !isOnline) {
                " • Agradecimiento guardado en bandeja de pendientes"
            } else ""
            _dialogState.value = _dialogState.value.copy(
                latestReceiptPayment = payment,
                latestReceiptClient = client,
                latestReceiptClientPhone = client.phone,
                latestThankYouReminder = thankYou,
                isReceiptDialogOpen = true,
                snackbarMessage = "Cobro registrado: RD$${formatMoney(client.membershipFee)} (${client.name})$offlineSuffix"
            )
        }
    }

    fun recordCustomPayment(
        client: ClientEntity,
        amount: Double,
        membershipType: String,
        paymentMethod: String,
        note: String
    ) {
        viewModelScope.launch {
            val now = SantoDomingoTime.nowMillis()
            val payment = repository.recordPayment(
                client = client,
                amount = amount,
                membershipType = membershipType,
                paymentMethod = paymentMethod,
                note = note,
                paymentDate = now
            )
            val isOnline = WhatsAppHelper.isInternetAvailable(getApplication())
            val thankYou = repository.prepareThankYouForPayment(
                client = client.copy(membershipType = membershipType, nextDueDate = payment.nextDueDateAfter),
                payment = payment,
                gymName = gymPreferences.gymName.value,
                isOnline = isOnline
            )
            val offlineSuffix = if (thankYou != null && !isOnline) {
                " • Agradecimiento en bandeja de pendientes"
            } else ""
            _dialogState.value = _dialogState.value.copy(
                clientForPaymentDialog = null,
                latestReceiptPayment = payment,
                latestReceiptClient = client,
                latestReceiptClientPhone = client.phone,
                latestThankYouReminder = thankYou,
                isReceiptDialogOpen = true,
                snackbarMessage = "Pago de RD$${formatMoney(amount)} registrado exitosamente$offlineSuffix"
            )
        }
    }

    fun recordQuickPayment(
        client: ClientEntity,
        amount: Double,
        membershipType: String,
        paymentMethod: String,
        note: String,
        paymentDate: Long
    ) {
        viewModelScope.launch {
            val payment = repository.recordPayment(
                client = client,
                amount = amount,
                membershipType = membershipType,
                paymentMethod = paymentMethod,
                note = note,
                paymentDate = paymentDate
            )
            val isOnline = WhatsAppHelper.isInternetAvailable(getApplication())
            val thankYou = repository.prepareThankYouForPayment(
                client = client.copy(membershipType = membershipType, nextDueDate = payment.nextDueDateAfter),
                payment = payment,
                gymName = gymPreferences.gymName.value,
                isOnline = isOnline
            )
            val offlineSuffix = if (thankYou != null && !isOnline) {
                " • Agradecimiento en bandeja de pendientes"
            } else ""
            _dialogState.value = _dialogState.value.copy(
                isQuickPaymentDialogOpen = false,
                clientForPaymentDialog = null,
                latestReceiptPayment = payment,
                latestReceiptClient = client,
                latestReceiptClientPhone = client.phone,
                latestThankYouReminder = thankYou,
                isReceiptDialogOpen = true,
                snackbarMessage = "Pago de RD$${formatMoney(amount)} registrado para ${client.name}$offlineSuffix"
            )
        }
    }

    fun addNewClient(
        name: String,
        phone: String,
        membershipType: String,
        fee: Double,
        initialPaymentPaid: Boolean,
        notes: String,
        remindersEnabled: Boolean = true
    ) {
        viewModelScope.launch {
            val now = SantoDomingoTime.nowMillis()
            val nextDue = repository.calculateNextDueDate(now, membershipType)

            val newClient = ClientEntity(
                name = name.trim(),
                phone = phone.trim(),
                joinDate = now,
                membershipType = membershipType,
                membershipFee = fee,
                paidAmount = if (initialPaymentPaid) fee else 0.0,
                lastPaymentDate = if (initialPaymentPaid) now else 0L,
                nextDueDate = nextDue,
                isPaidToday = initialPaymentPaid,
                notes = notes.trim(),
                remindersEnabled = remindersEnabled,
                ownerUid = ""
            )
            val clientId = repository.insertClient(newClient)
            val savedClient = newClient.copy(id = clientId)

            if (initialPaymentPaid) {
                val payment = PaymentRecordEntity(
                    clientId = clientId,
                    clientName = newClient.name,
                    amount = fee,
                    date = now,
                    membershipType = membershipType,
                    paymentMethod = "EFECTIVO",
                    nextDueDateAfter = nextDue,
                    note = "Pago inicial de inscripción",
                    ownerUid = ""
                )
                val paymentId = repository.insertPayment(payment)
                val savedPayment = payment.copy(id = paymentId)
                val isOnline = WhatsAppHelper.isInternetAvailable(getApplication())
                repository.prepareThankYouForPayment(
                    client = savedClient,
                    payment = savedPayment,
                    gymName = gymPreferences.gymName.value,
                    isOnline = isOnline
                )
            }

            _dialogState.value = _dialogState.value.copy(
                isAddClientDialogOpen = false,
                snackbarMessage = "Miembro $name agregado exitosamente"
            )
        }
    }

    fun updateClient(
        client: ClientEntity,
        name: String,
        phone: String,
        membershipType: String,
        fee: Double,
        nextDueDate: Long,
        notes: String,
        remindersEnabled: Boolean = client.remindersEnabled
    ) {
        viewModelScope.launch {
            val updated = client.copy(
                name = name.trim(),
                phone = phone.trim(),
                membershipType = membershipType,
                membershipFee = fee,
                nextDueDate = nextDueDate,
                notes = notes.trim(),
                remindersEnabled = remindersEnabled
            )
            repository.updateClient(updated)
            _dialogState.value = _dialogState.value.copy(
                clientToEdit = null,
                snackbarMessage = "Datos de $name actualizados"
            )
        }
    }

    // --- WHATSAPP REMINDERS & THANK-YOU ACTIONS (CONTROL MANUAL) ---

    fun toggleClientReminders(client: ClientEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.setClientRemindersEnabled(client.id, enabled)
            val currentDetail = _dialogState.value.clientForDetailSheet
            if (currentDetail != null && currentDetail.id == client.id) {
                _dialogState.value = _dialogState.value.copy(
                    clientForDetailSheet = currentDetail.copy(remindersEnabled = enabled)
                )
            }
            showSnackbar(
                if (enabled) "Recordatorios WhatsApp activados para ${client.name}"
                else "Recordatorios WhatsApp desactivados para ${client.name}"
            )
        }
    }

    fun sendOrQueueWhatsAppReminder(client: ClientEntity, reminderType: String) {
        viewModelScope.launch {
            if (!client.remindersEnabled) {
                showSnackbar("Los recordatorios están desactivados para ${client.name}")
                return@launch
            }
            if (client.phone.isBlank()) {
                showSnackbar("${client.name} no tiene teléfono registrado para WhatsApp")
                return@launch
            }

            when (val result = repository.prepareOrGetReminderForClient(
                client = client,
                gymName = gymPreferences.gymName.value,
                reminderType = reminderType
            )) {
                is PrepareReminderResult.DisabledForClient -> {
                    showSnackbar("Los recordatorios están desactivados para ${client.name}")
                }
                is PrepareReminderResult.AlreadyConfirmed -> {
                    val dueStr = SantoDomingoTime.formatDate(result.reminder.dueDateMillis)
                    showSnackbar("Ya confirmaste el recordatorio para este vencimiento ($dueStr)")
                }
                is PrepareReminderResult.Ready -> {
                    openOrQueueReminderInternal(result.reminder)
                }
            }
        }
    }

    fun openPreparedReminderInWhatsApp(reminder: WhatsAppReminderEntity) {
        viewModelScope.launch {
            openOrQueueReminderInternal(reminder)
        }
    }

    private suspend fun openOrQueueReminderInternal(reminder: WhatsAppReminderEntity) {
        if (reminder.clientPhone.isBlank()) {
            showSnackbar("${reminder.clientName} no tiene teléfono registrado")
            return
        }

        val isOnline = WhatsAppHelper.isInternetAvailable(getApplication())
        if (!isOnline) {
            repository.markReminderPendingOffline(reminder)
            showSnackbar("Sin internet: mensaje de ${reminder.clientName} guardado en bandeja de pendientes")
            return
        }

        val opened = WhatsAppHelper.openWhatsAppChat(
            context = getApplication(),
            phone = reminder.clientPhone,
            message = reminder.message
        )
        if (opened) {
            val updated = repository.markReminderOpenedInWhatsApp(reminder)
            _dialogState.value = _dialogState.value.copy(
                reminderAwaitingConfirm = updated
            )
        } else {
            repository.markReminderPendingOffline(reminder)
            showSnackbar("No se pudo abrir WhatsApp. Guardado en bandeja de pendientes.")
        }
    }

    fun confirmReminderSentManually(reminder: WhatsAppReminderEntity) {
        viewModelScope.launch {
            repository.confirmReminderSentManually(reminder)
            _dialogState.value = _dialogState.value.copy(
                reminderAwaitingConfirm = null,
                snackbarMessage = "Envío confirmado manualmente para ${reminder.clientName}"
            )
        }
    }

    fun dismissManualConfirmDialog() {
        _dialogState.value = _dialogState.value.copy(
            reminderAwaitingConfirm = null
        )
    }

    fun deleteWhatsAppReminder(reminder: WhatsAppReminderEntity) {
        viewModelScope.launch {
            repository.deleteWhatsAppReminder(reminder)
            showSnackbar("Registro eliminado de WhatsApp")
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.deleteClient(client)
            _dialogState.value = _dialogState.value.copy(
                clientForDetailSheet = null,
                clientToEdit = null,
                snackbarMessage = "Cliente ${client.name} eliminado"
            )
        }
    }

    fun getPaymentsForClient(clientId: Long) = repository.getPaymentsForClient(clientId)


    fun getMeasurementsForClient(clientId: Long) = repository.getMeasurementsForClient(clientId)

    fun addBodyMeasurement(measurement: BodyMeasurementEntity) {
        viewModelScope.launch {
            repository.insertMeasurement(measurement)
            _dialogState.value = _dialogState.value.copy(
                snackbarMessage = "Medición corporal guardada exitosamente"
            )
        }
    }

    fun deleteBodyMeasurement(measurement: BodyMeasurementEntity) {
        viewModelScope.launch {
            repository.deleteMeasurement(measurement)
            _dialogState.value = _dialogState.value.copy(
                snackbarMessage = "Medición eliminada"
            )
        }
    }

    // --- LOCAL JSON BACKUP & RESTORE ACTIONS (100% OFFLINE & INDEPENDENT) ---

    fun generateSuggestedLocalBackupFileName(): String =
        localBackupRepository.suggestedFileName()

    private suspend fun buildCurrentLocalBackupSnapshot(): Pair<String, String> {
        val clients = repository.getAllClientsDirect()
        val payments = repository.getAllPaymentsDirect()
        val measurements = repository.getAllMeasurementsDirect()
        val reminders = repository.getAllWhatsAppRemindersDirect()
        val now = SantoDomingoTime.nowMillis()
        val json = LocalBackupRepository.buildJsonBackup(
            clients = clients,
            payments = payments,
            measurements = measurements,
            reminders = reminders,
            gymName = gymPreferences.gymName.value,
            defaultMonthlyFee = gymPreferences.defaultMonthlyFee.value,
            defaultBiweeklyFee = gymPreferences.defaultBiweeklyFee.value,
            isDarkMode = gymPreferences.isDarkMode.value,
            timestamp = now
        )
        val summary = "${clients.size} clientes • ${payments.size} pagos • ${measurements.size} mediciones • ${reminders.size} recordatorios"
        return json to summary
    }

    fun exportLocalBackupToUri(context: Context, destinationUri: Uri) {
        viewModelScope.launch {
            _dialogState.value = _dialogState.value.copy(isLocalBackupBusy = true)
            val now = SantoDomingoTime.nowMillis()
            val (json, summary) = buildCurrentLocalBackupSnapshot()
            val result = localBackupRepository.exportToDestinationUri(context, destinationUri, json)
            if (result.isSuccess) {
                val location = result.getOrThrow()
                gymPreferences.setLastLocalBackup(now, location, summary)
                val updatedPending = _dialogState.value.pendingLocalRestore?.copy(hasBackedUpCurrentData = true)
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    pendingLocalRestore = updatedPending,
                    snackbarMessage = "Copia local guardada en: $location"
                )
            } else {
                val err = result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el archivo"
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    snackbarMessage = "Error al exportar copia local: $err"
                )
            }
        }
    }

    fun shareLocalBackupJsonAsync(context: Context, onReadyToShare: (Uri?) -> Unit) {
        viewModelScope.launch {
            _dialogState.value = _dialogState.value.copy(isLocalBackupBusy = true)
            val now = SantoDomingoTime.nowMillis()
            val (json, summary) = buildCurrentLocalBackupSnapshot()
            val result = localBackupRepository.exportShareableJsonFile(context, json, now)
            if (result.isSuccess) {
                val (shareUri, locationLabel) = result.getOrThrow()
                gymPreferences.setLastLocalBackup(now, locationLabel, summary)
                _dialogState.value = _dialogState.value.copy(isLocalBackupBusy = false)
                onReadyToShare(shareUri)
            } else {
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    snackbarMessage = "Error al preparar la copia para compartir"
                )
                onReadyToShare(null)
            }
        }
    }

    fun prepareLocalRestoreFromUri(context: Context, sourceUri: Uri) {
        viewModelScope.launch {
            _dialogState.value = _dialogState.value.copy(isLocalBackupBusy = true)
            val readRes = localBackupRepository.readFromSourceUri(context, sourceUri)
            if (readRes.isFailure) {
                val err = readRes.exceptionOrNull()?.localizedMessage ?: "No se pudo leer el archivo"
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    snackbarMessage = "Error al abrir copia: $err"
                )
                return@launch
            }

            val (rawJson, sourceLabel) = readRes.getOrThrow()
            val parsed = LocalBackupRepository.validateAndParseJson(rawJson)
            if (parsed.isFailure) {
                val err = parsed.exceptionOrNull()?.localizedMessage ?: "El archivo no es una copia válida de NOVA COBRO"
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    snackbarMessage = err
                )
                return@launch
            }

            _dialogState.value = _dialogState.value.copy(
                isLocalBackupBusy = false,
                pendingLocalRestore = PendingLocalRestore(
                    payload = parsed.getOrThrow(),
                    sourceLabel = sourceLabel
                )
            )
        }
    }

    fun dismissLocalRestoreConfirmation() {
        if (_dialogState.value.isLocalBackupBusy) return
        _dialogState.value = _dialogState.value.copy(pendingLocalRestore = null)
    }

    fun confirmLocalRestoreFromFile() {
        val pending = _dialogState.value.pendingLocalRestore ?: return
        viewModelScope.launch {
            _dialogState.value = _dialogState.value.copy(isLocalBackupBusy = true)
            val db = AppDatabase.getDatabase(getApplication())
            val res = localBackupRepository.restoreIntoDatabase(
                db = db,
                dao = db.cobranzasDao(),
                payload = pending.payload,
                currentOwnerUid = "",
                gymPreferences = gymPreferences,
                replaceExisting = true
            )
            if (res.isSuccess) {
                val s = res.getOrThrow()
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    pendingLocalRestore = null,
                    snackbarMessage = "Restaurados: ${s.clientsRestored} clientes, ${s.paymentsRestored} pagos, ${s.measurementsRestored} mediciones, ${s.remindersRestored} recordatorios"
                )
            } else {
                val err = res.exceptionOrNull()?.localizedMessage ?: "Error al restaurar copia"
                _dialogState.value = _dialogState.value.copy(
                    isLocalBackupBusy = false,
                    snackbarMessage = "Error al restaurar: $err"
                )
            }
        }
    }

    companion object {
        fun formatMoney(amount: Double): String {
            return String.format("%,.0f", amount)
        }
    }
}
