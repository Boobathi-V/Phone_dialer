package com.scalablesis.dialer.ui

import android.content.Context
import android.content.Intent
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scalablesis.dialer.data.BlockedNumbersRepository
import com.scalablesis.dialer.data.CallLogRepository
import com.scalablesis.dialer.data.ContactsRepository
import com.scalablesis.dialer.data.DialerPreferences
import com.scalablesis.dialer.data.PreferencesRepository
import com.scalablesis.dialer.domain.CallLogGrouper
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.SimDecision
import com.scalablesis.dialer.domain.SimSelectionPolicy
import com.scalablesis.dialer.domain.T9Matcher
import com.scalablesis.dialer.domain.model.BlockedNumberItem
import com.scalablesis.dialer.domain.model.CallHistoryFilter
import com.scalablesis.dialer.domain.model.CallLogBucket
import com.scalablesis.dialer.domain.model.CallLogEntry
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.GroupedCallEntry
import com.scalablesis.dialer.domain.model.PermissionSnapshot
import com.scalablesis.dialer.domain.model.SimAccountInfo
import com.scalablesis.dialer.domain.model.SimPreferenceMode
import com.scalablesis.dialer.domain.model.T9MatchResult
import com.scalablesis.dialer.telecom.PhoneCallPlacer
import com.scalablesis.dialer.telecom.PlaceCallResult
import com.scalablesis.dialer.telecom.TelecomRoleAndSimHelper
import com.scalablesis.dialer.ui.components.CallDirectionKind
import com.scalablesis.dialer.ui.components.DialerTab
import com.scalablesis.dialer.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

data class SimChooserState(
    val number: String,
    val accounts: List<SimAccountInfo>,
)

data class DialerUiState(
    val selectedTab: DialerTab = DialerTab.HOME,
    val preferences: DialerPreferences = DialerPreferences(),
    val permissions: PermissionSnapshot = PermissionSnapshot(
        isDefaultDialer = false,
        hasReadContacts = false,
        hasWriteContacts = false,
        hasReadCallLog = false,
        hasWriteCallLog = false,
        hasCallPhone = false,
        hasReadPhoneState = false,
        hasPostNotifications = true,
        hasBluetoothConnect = true,
        canUseFullScreenIntent = true,
    ),
    val hasTelephony: Boolean = true,
    val voiceSearchAvailable: Boolean = false,
    val simAccounts: List<SimAccountInfo> = emptyList(),
    val voicemailNumber: String? = null,
    val contacts: List<ContactItem> = emptyList(),
    val contactSections: Map<String, List<ContactItem>> = emptyMap(),
    val favourites: List<ContactItem> = emptyList(),
    val callLogEntries: List<CallLogEntry> = emptyList(),
    val groupedCalls: Map<CallLogBucket, List<GroupedCallEntry>> = emptyMap(),
    val homeMatchingContacts: List<ContactItem> = emptyList(),
    val selectedFilter: CallHistoryFilter = CallHistoryFilter.ALL,
    val homeSearchQuery: String = "",
    val contactsSearchQuery: String = "",
    val dialValue: TextFieldValue = TextFieldValue(""),
    val dialFormattedPreview: String = "",
    val t9Matches: List<T9MatchResult> = emptyList(),
    val blockedNumbers: List<BlockedNumberItem> = emptyList(),
    val simChooser: SimChooserState? = null,
    val selectedCallDetail: GroupedCallEntry? = null,
    val isCallDetailBlocked: Boolean = false,
    val isLoadingContacts: Boolean = false,
    val isLoadingCallLog: Boolean = false,
    val roleLostBannerVisible: Boolean = false,
    val defaultRegion: String = "IN",
)

sealed class UiEvent {
    data class Snackbar(val message: String) : UiEvent()
    data object RequestCallPhonePermission : UiEvent()
    data object RequestDefaultDialerRole : UiEvent()
    data object RequestCallLogPermission : UiEvent()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val contactsRepository: ContactsRepository,
    private val callLogRepository: CallLogRepository,
    private val blockedNumbersRepository: BlockedNumbersRepository,
    private val roleAndSimHelper: TelecomRoleAndSimHelper,
    private val phoneCallPlacer: PhoneCallPlacer,
) : ViewModel() {

    private val region = PhoneFormatter.defaultRegion(Locale.getDefault().country)
    private var refreshJob: Job? = null
    private var historyJob: Job? = null
    private var contactsJob: Job? = null
    private var dialJob: Job? = null
    private val searchPool = Dispatchers.Default.limitedParallelism(2)
    private var previouslyDefaultDialer: Boolean? = null

    private val _uiState = MutableStateFlow(
        DialerUiState(
            hasTelephony = roleAndSimHelper.hasTelephonyFeature(),
            voiceSearchAvailable = roleAndSimHelper.isVoiceSearchAvailable(),
            defaultRegion = region,
        ),
    )
    val uiState: StateFlow<DialerUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        // MainActivity refreshes on ON_RESUME, including the first launch.
    }

    /**
     * Re-checks default phone role, runtime permissions, SIM accounts, contacts, and call log.
     * Immediately drops call-log state if the default phone role is revoked.
     */
    fun refreshEnvironmentAndData() {
        val perms = roleAndSimHelper.readPermissionsSnapshot()
        val roleJustLost = previouslyDefaultDialer == true && !perms.isDefaultDialer
        previouslyDefaultDialer = perms.isDefaultDialer

        refreshJob?.cancel()
        historyJob?.cancel()
        contactsJob?.cancel()
        dialJob?.cancel()
        _uiState.update { state ->
            state.copy(
                permissions = perms,
                roleLostBannerVisible = roleJustLost || (state.roleLostBannerVisible && !perms.isDefaultDialer),
                isLoadingContacts = perms.hasReadContacts,
                isLoadingCallLog = perms.canReadCallLogNow,
                contacts = if (perms.hasReadContacts) state.contacts else emptyList(),
                favourites = if (perms.hasReadContacts) state.favourites else emptyList(),
                contactSections = if (perms.hasReadContacts) state.contactSections else emptyMap(),
                t9Matches = if (perms.hasReadContacts) state.t9Matches else emptyList(),
                homeMatchingContacts = if (perms.hasReadContacts) state.homeMatchingContacts else emptyList(),
                callLogEntries = if (perms.canReadCallLogNow) state.callLogEntries else emptyList(),
                groupedCalls = if (perms.canReadCallLogNow) state.groupedCalls else emptyMap(),
                selectedCallDetail = if (perms.canReadCallLogNow) state.selectedCallDetail else null,
                blockedNumbers = if (perms.isDefaultDialer) state.blockedNumbers else emptyList(),
            )
        }
        if (roleJustLost) emitSnackbar("Default phone role removed. History access stopped.")
        refreshJob = viewModelScope.launch {
            val (sims, voicemail) = withContext(Dispatchers.IO) {
                roleAndSimHelper.getSimAccounts() to roleAndSimHelper.getVoicemailNumber()
            }
            _uiState.update { it.copy(simAccounts = sims, voicemailNumber = voicemail) }
            val contacts = if (perms.hasReadContacts) contactsRepository.loadContacts() else emptyList()
            val favs = withContext(Dispatchers.Default) { contacts.filter { it.starred } }
            _uiState.update { it.copy(contacts = contacts, favourites = favs, isLoadingContacts = false) }
            scheduleContacts()
            scheduleDialSearch()
            val logs = if (perms.canReadCallLogNow) {
                callLogRepository.loadRecentCalls(perms.isDefaultDialer, perms.hasReadCallLog, contacts, sims)
            } else emptyList()
            _uiState.update { it.copy(callLogEntries = logs) }
            scheduleHistory()
            if (perms.isDefaultDialer) {
                val blocked = blockedNumbersRepository.loadBlockedNumbers(true)
                _uiState.update { it.copy(blockedNumbers = blocked) }
            }
        }
    }

    // Keep keystrokes on Main and move contact scans, formatting and grouping to workers.
    // A cancelled job cannot publish a late result for a previous filter or permission set.
    private fun scheduleHistory() {
        historyJob?.cancel()
        val input = _uiState.value
        historyJob = viewModelScope.launch {
            val (groups, matches) = withContext(searchPool) {
                recomputeGroupedCalls(input.callLogEntries, input.selectedFilter, input.homeSearchQuery) to
                    filterHomeContacts(input.contacts, input.homeSearchQuery)
            }
            _uiState.update { it.copy(groupedCalls = groups, homeMatchingContacts = matches, isLoadingCallLog = false) }
        }
    }

    private fun scheduleContacts() {
        contactsJob?.cancel()
        val input = _uiState.value
        contactsJob = viewModelScope.launch {
            val sections = withContext(searchPool) {
                val q = input.contactsSearchQuery.trim().lowercase()
                val digits = PhoneFormatter.digitsOnly(q)
                input.contacts.asSequence().filter { c ->
                    q.isEmpty() || c.displayName.contains(q, ignoreCase = true) ||
                        c.numbers.any { n ->
                            n.number.contains(q, ignoreCase = true) ||
                                (digits.isNotEmpty() && PhoneFormatter.digitsOnly(n.number).contains(digits))
                        }
                }.groupBy { c ->
                    val first = c.displayName.trim().firstOrNull()?.uppercaseChar()
                    if (first != null && first in 'A'..'Z') first.toString() else "#"
                }.toSortedMap(compareBy<String> { if (it == "#") "ZZ" else it })
            }
            _uiState.update { it.copy(contactSections = sections) }
        }
    }

    private fun scheduleDialSearch() {
        dialJob?.cancel()
        val input = _uiState.value
        val digits = input.dialValue.text
        if (digits.isBlank()) return
        dialJob = viewModelScope.launch {
            val (display, matches) = withContext(searchPool) {
                PhoneFormatter.formatForDisplay(digits, region) to T9Matcher.search(input.contacts, digits)
            }
            _uiState.update { it.copy(dialFormattedPreview = display, t9Matches = matches) }
        }
    }

    fun selectTab(tab: DialerTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleTheme() {
        val current = _uiState.value.preferences.themeMode
        val next = when (current) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        setThemeMode(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setOutgoingClip(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setOutgoingClipEnabled(enabled) }
    }

    fun setKeypadSound(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeypadSoundEnabled(enabled) }
    }

    fun setKeypadVibration(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeypadVibrationEnabled(enabled) }
    }

    fun setSimPreference(mode: SimPreferenceMode, accountId: String?) {
        viewModelScope.launch { preferencesRepository.setSimPreference(mode, accountId) }
    }

    fun dismissOnboarding() {
        viewModelScope.launch { preferencesRepository.setOnboardingDismissed(true) }
    }

    fun setCallFilter(filter: CallHistoryFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        scheduleHistory()
    }

    fun onHomeSearchChange(query: String) {
        _uiState.update { it.copy(homeSearchQuery = query) }
        scheduleHistory()
    }

    fun onContactsSearchChange(query: String) {
        _uiState.update { it.copy(contactsSearchQuery = query) }
        scheduleContacts()
    }

    /**
     * Prefills digits from ACTION_DIAL / ACTION_VIEW tel: URIs without auto-calling.
     */
    fun prefillDialNumber(raw: String) {
        val cleaned = PhoneFormatter.stripNonDialChars(raw)
        if (cleaned.isEmpty()) return
        val newValue = TextFieldValue(text = cleaned, selection = TextRange(cleaned.length))
        updateDialValueInternal(newValue)
        _uiState.update { it.copy(selectedTab = DialerTab.KEYPAD) }
    }

    fun onDialValueChange(value: TextFieldValue) {
        val cleaned = PhoneFormatter.stripNonDialChars(value.text)
        val clampedCursor = value.selection.end.coerceIn(0, cleaned.length)
        val clampedStart = value.selection.start.coerceIn(0, cleaned.length)
        updateDialValueInternal(
            TextFieldValue(
                text = cleaned,
                selection = TextRange(clampedStart, clampedCursor),
            ),
        )
    }

    fun onKeypadDigit(char: Char) {
        val current = _uiState.value.dialValue
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val updated = buildString {
            append(current.text.substring(0, start))
            append(char)
            append(current.text.substring(end))
        }
        val newCursor = start + 1
        updateDialValueInternal(TextFieldValue(text = updated, selection = TextRange(newCursor)))
    }

    fun onBackspace() {
        val current = _uiState.value.dialValue
        if (current.text.isEmpty()) return
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val (updated, newCursor) = if (start != end) {
            current.text.removeRange(start, end) to start
        } else if (start > 0) {
            current.text.removeRange(start - 1, start) to (start - 1)
        } else {
            return
        }
        updateDialValueInternal(TextFieldValue(text = updated, selection = TextRange(newCursor)))
    }

    fun onClearDial() {
        updateDialValueInternal(TextFieldValue("", TextRange.Zero))
    }

    fun onPasteNumber(raw: String) {
        val cleaned = PhoneFormatter.stripNonDialChars(raw)
        if (cleaned.isEmpty()) {
            emitSnackbar("Clipboard does not contain a phone number.")
            return
        }
        val current = _uiState.value.dialValue
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val updated = buildString {
            append(current.text.substring(0, start))
            append(cleaned)
            append(current.text.substring(end))
        }
        updateDialValueInternal(
            TextFieldValue(text = updated, selection = TextRange(start + cleaned.length)),
        )
    }

    /**
     * Empty Call press recalls the last dialled number without placing a call.
     */
    fun onKeypadCallPressed() {
        val typed = _uiState.value.dialValue.text
        if (typed.isBlank()) {
            recallLastDialed()
            return
        }
        requestCall(typed)
    }

    private fun recallLastDialed() {
        val fromLog = _uiState.value.callLogEntries
            .firstOrNull { it.direction == CallDirectionKind.OUTGOING && it.number.isNotBlank() }
            ?.number
        val recalled = fromLog ?: _uiState.value.preferences.lastDialedNumber
        if (recalled.isNotBlank()) {
            val cleaned = PhoneFormatter.stripNonDialChars(recalled)
            updateDialValueInternal(TextFieldValue(cleaned, TextRange(cleaned.length)))
        } else {
            emitSnackbar("No recent dialled number yet.")
        }
    }

    fun onVoicemailLongPress() {
        val vm = _uiState.value.voicemailNumber
        if (!vm.isNullOrBlank()) {
            requestCall(vm)
        } else {
            emitSnackbar("No voicemail number configured. Set it in Settings → Voicemail.")
        }
    }

    fun requestCall(rawNumber: String, explicitSim: SimAccountInfo? = null) {
        val cleaned = PhoneFormatter.stripNonDialChars(rawNumber)
        if (cleaned.isEmpty()) return

        // Emergency numbers go straight through Android's system routing.
        if (roleAndSimHelper.isEmergencyNumber(cleaned)) {
            phoneCallPlacer.placeCall(cleaned)
            return
        }

        val state = _uiState.value
        if (!state.permissions.hasCallPhone) {
            emitSnackbar("Allow Phone permission to place calls.")
            viewModelScope.launch { _events.emit(UiEvent.RequestCallPhonePermission) }
            return
        }

        val decision = SimSelectionPolicy.decide(
            accounts = state.simAccounts,
            preferenceMode = state.preferences.simPreferenceMode,
            preferredAccountId = state.preferences.preferredSimId,
            explicitAccount = explicitSim,
        )

        when (decision) {
            is SimDecision.UseAccount -> executePlaceCall(cleaned, decision.account)
            SimDecision.UseSystemDefault -> executePlaceCall(cleaned, null)
            SimDecision.NoSimAvailable -> {
                if (!state.hasTelephony) {
                    emitSnackbar("Calling isn't available on this device.")
                } else {
                    executePlaceCall(cleaned, null)
                }
            }
            is SimDecision.AskUser -> {
                _uiState.update { it.copy(simChooser = SimChooserState(cleaned, decision.accounts)) }
            }
        }
    }

    fun onSimChosen(sim: SimAccountInfo) {
        val number = _uiState.value.simChooser?.number ?: return
        _uiState.update { it.copy(simChooser = null) }
        executePlaceCall(number, sim)
    }

    fun dismissSimChooser() {
        _uiState.update { it.copy(simChooser = null) }
    }

    private fun executePlaceCall(cleaned: String, sim: SimAccountInfo?) {
        val result = phoneCallPlacer.placeCall(cleaned, sim)
        when (result) {
            PlaceCallResult.Placed -> {
                viewModelScope.launch { preferencesRepository.setLastDialedNumber(cleaned) }
            }
            PlaceCallResult.RoutedEmergencyToSystem -> Unit
            PlaceCallResult.MissingPermission -> {
                viewModelScope.launch { _events.emit(UiEvent.RequestCallPhonePermission) }
            }
            PlaceCallResult.EmptyNumber -> Unit
            PlaceCallResult.Failed -> emitSnackbar("Unable to place call right now.")
        }
    }

    fun openCallDetail(group: GroupedCallEntry) {
        _uiState.update { it.copy(selectedCallDetail = group, isCallDetailBlocked = false) }
        if (group.number.isNotBlank() && _uiState.value.permissions.isDefaultDialer) {
            viewModelScope.launch {
                val blocked = blockedNumbersRepository.isBlocked(group.number, true)
                _uiState.update { it.copy(isCallDetailBlocked = blocked) }
            }
        }
    }

    fun closeCallDetail() {
        _uiState.update { it.copy(selectedCallDetail = null) }
    }

    fun toggleFavourite(contact: ContactItem) {
        if (!_uiState.value.permissions.hasWriteContacts) {
            emitSnackbar("Contacts write permission is needed to update favourites.")
            return
        }
        viewModelScope.launch {
            val ok = contactsRepository.setStarred(contact.id, !contact.starred)
            if (ok) {
                refreshEnvironmentAndData()
            } else {
                emitSnackbar("Could not update favourite status.")
            }
        }
    }

    fun deleteContact(contact: ContactItem) {
        if (!_uiState.value.permissions.hasWriteContacts) {
            emitSnackbar("Contacts write permission is needed to delete contacts.")
            return
        }
        viewModelScope.launch {
            val ok = contactsRepository.deleteContact(contact.id)
            if (ok) {
                emitSnackbar("Contact deleted.")
                refreshEnvironmentAndData()
            } else {
                emitSnackbar("Could not delete contact.")
            }
        }
    }

    fun deleteCallGroup(group: GroupedCallEntry) {
        val perms = _uiState.value.permissions
        if (!perms.isDefaultDialer || !perms.hasWriteCallLog) {
            emitSnackbar("Set Phone as default to delete call history.")
            return
        }
        viewModelScope.launch {
            val ok = callLogRepository.deleteCallLogIds(group.ids, perms.isDefaultDialer, perms.hasWriteCallLog)
            if (ok) {
                closeCallDetail()
                refreshEnvironmentAndData()
                emitSnackbar("Call history entry deleted.")
            } else {
                emitSnackbar("Could not delete call history entry.")
            }
        }
    }

    fun blockNumber(number: String) {
        if (!_uiState.value.permissions.isDefaultDialer) {
            emitSnackbar("Set Phone as default to block numbers.")
            return
        }
        viewModelScope.launch {
            val ok = blockedNumbersRepository.blockNumber(number, true)
            if (ok) {
                emitSnackbar("Number blocked.")
                refreshEnvironmentAndData()
                if (_uiState.value.selectedCallDetail?.number == number) {
                    _uiState.update { it.copy(isCallDetailBlocked = true) }
                }
            } else {
                emitSnackbar("Unable to block this number.")
            }
        }
    }

    fun unblockNumber(number: String) {
        if (!_uiState.value.permissions.isDefaultDialer) return
        viewModelScope.launch {
            val ok = blockedNumbersRepository.unblockNumber(number, true)
            if (ok) {
                emitSnackbar("Number unblocked.")
                refreshEnvironmentAndData()
                if (_uiState.value.selectedCallDetail?.number == number) {
                    _uiState.update { it.copy(isCallDetailBlocked = false) }
                }
            } else {
                emitSnackbar("Unable to unblock this number.")
            }
        }
    }

    fun createDefaultDialerIntent(): Intent? = roleAndSimHelper.createRequestDefaultDialerIntent()
    fun buildInsertContactIntent(number: String? = null): Intent = contactsRepository.buildInsertContactIntent(number)
    fun buildEditContactIntent(contact: ContactItem): Intent =
        contactsRepository.buildEditContactIntent(contact.id, contact.lookupKey)
    fun buildShareContactIntent(contact: ContactItem): Intent = contactsRepository.buildShareContactIntent(contact)
    fun buildSmsIntent(number: String): Intent = contactsRepository.buildSmsIntent(number)
    fun buildVoicemailSettingsIntent(): Intent = roleAndSimHelper.buildVoicemailSettingsIntent()

    fun getContactHistory(contact: ContactItem): List<CallLogEntry> {
        val keys = contact.numbers.map { it.normalized }.filter { it.isNotEmpty() }.toSet()
        if (keys.isEmpty()) return emptyList()
        return _uiState.value.callLogEntries.filter { entry ->
            entry.contactId == contact.id ||
                keys.contains(PhoneFormatter.comparisonKey(entry.number))
        }
    }

    private fun updateDialValueInternal(newValue: TextFieldValue) {
        val changed = newValue.text != _uiState.value.dialValue.text
        _uiState.update {
            if (changed) it.copy(dialValue = newValue, dialFormattedPreview = "", t9Matches = emptyList())
            else it.copy(dialValue = newValue)
        }
        if (changed) scheduleDialSearch()
    }

    private fun recomputeGroupedCalls(
        entries: List<CallLogEntry>,
        filter: CallHistoryFilter,
        query: String,
    ): Map<CallLogBucket, List<GroupedCallEntry>> {
        val byFilter = CallLogGrouper.filter(entries, filter)
        val trimmed = query.trim().lowercase()
        val matched = if (trimmed.isEmpty()) {
            byFilter
        } else {
            val digits = PhoneFormatter.digitsOnly(trimmed)
            byFilter.filter { e ->
                (e.displayName?.lowercase()?.contains(trimmed) == true) ||
                    e.number.lowercase().contains(trimmed) ||
                    (digits.isNotEmpty() && PhoneFormatter.digitsOnly(e.number).contains(digits))
            }
        }
        return CallLogGrouper.group(matched, region = region)
    }

    private fun filterHomeContacts(contacts: List<ContactItem>, query: String): List<ContactItem> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return emptyList()
        val digits = PhoneFormatter.digitsOnly(trimmed)
        return contacts.asSequence().filter { c ->
            c.displayName.lowercase().contains(trimmed) ||
                c.numbers.any { n ->
                    n.number.lowercase().contains(trimmed) ||
                        (digits.isNotEmpty() && PhoneFormatter.digitsOnly(n.number).contains(digits))
                }
        }.take(8).toList()
    }

    private fun emitSnackbar(message: String) {
        viewModelScope.launch { _events.emit(UiEvent.Snackbar(message)) }
    }
}
