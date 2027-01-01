package com.scalablesis.dialer.ui.previews

import android.provider.CallLog
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import com.scalablesis.dialer.domain.CallLogGrouper
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.T9Matcher
import com.scalablesis.dialer.domain.model.CallLogEntry
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.PermissionSnapshot
import com.scalablesis.dialer.domain.model.PhoneNumberItem
import com.scalablesis.dialer.domain.model.SimAccountInfo
import com.scalablesis.dialer.telecom.ActiveCallUiModel
import com.scalablesis.dialer.telecom.AudioRouteOption
import com.scalablesis.dialer.telecom.AudioRouteType
import com.scalablesis.dialer.telecom.CallLifecycleState
import com.scalablesis.dialer.telecom.InCallUiState
import com.scalablesis.dialer.ui.DialerUiState
import com.scalablesis.dialer.ui.components.CallDirectionKind
import com.scalablesis.dialer.ui.components.DialerTab
import com.scalablesis.dialer.ui.components.SisAmbientBackground
import com.scalablesis.dialer.ui.components.SisFloatingBottomBar
import com.scalablesis.dialer.ui.screens.HomeScreen
import com.scalablesis.dialer.ui.screens.InCallScreen
import com.scalablesis.dialer.ui.screens.KeypadScreen
import com.scalablesis.dialer.ui.theme.SisDialerTheme
import com.scalablesis.dialer.ui.theme.ThemeMode
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Sample fixtures strictly for Compose Previews — never referenced at runtime.
 */
private object PreviewFixtures {
    val contacts = listOf(
        ContactItem(
            id = 1,
            lookupKey = "k1",
            displayName = "Amma",
            photoUri = null,
            starred = true,
            primaryNumber = "+919876543210",
            numbers = listOf(PhoneNumberItem("+919876543210", "Mobile", "9876543210", true)),
        ),
        ContactItem(
            id = 2,
            lookupKey = "k2",
            displayName = "Dr. Venkatasubramanian Thirugnanasambandam",
            photoUri = null,
            starred = true,
            primaryNumber = "+919444012345",
            numbers = listOf(PhoneNumberItem("+919444012345", "Clinic", "9444012345", true)),
        ),
        ContactItem(
            id = 3,
            lookupKey = "k3",
            displayName = "Karthik Raja",
            photoUri = null,
            starred = true,
            primaryNumber = "+919840011223",
            numbers = listOf(PhoneNumberItem("+919840011223", "Mobile", "9840011223", true)),
        ),
        ContactItem(
            id = 4,
            lookupKey = "k4",
            displayName = "Ananya S",
            photoUri = null,
            starred = false,
            primaryNumber = "+14155552671",
            numbers = listOf(PhoneNumberItem("+14155552671", "Work", "14155552671", true)),
        ),
    )

    val permsGranted = PermissionSnapshot(
        isDefaultDialer = true,
        hasReadContacts = true,
        hasWriteContacts = true,
        hasReadCallLog = true,
        hasWriteCallLog = true,
        hasCallPhone = true,
        hasReadPhoneState = true,
        hasPostNotifications = true,
        hasBluetoothConnect = true,
        canUseFullScreenIntent = true,
    )

    val sims = listOf(
        SimAccountInfo("1", "c/1", "Jio 5G", 0, true),
        SimAccountInfo("2", "c/2", "Airtel", 1, false),
    )

    fun homeState(): DialerUiState {
        val now = System.currentTimeMillis()
        val entries = listOf(
            CallLogEntry(1, "+919876543210", CallLog.Calls.PRESENTATION_ALLOWED, "Amma", null, 1, CallDirectionKind.MISSED, now - 12 * 60_000L, 0, "1", "Jio 5G"),
            CallLogEntry(2, "+919876543210", CallLog.Calls.PRESENTATION_ALLOWED, "Amma", null, 1, CallDirectionKind.MISSED, now - 25 * 60_000L, 0, "1", "Jio 5G"),
            CallLogEntry(3, "+919444012345", CallLog.Calls.PRESENTATION_ALLOWED, "Dr. Venkatasubramanian Thirugnanasambandam", null, 2, CallDirectionKind.INCOMING, now - 3 * 3600_000L, 145, "2", "Airtel"),
            CallLogEntry(4, "+919840011223", CallLog.Calls.PRESENTATION_ALLOWED, "Karthik Raja", null, 3, CallDirectionKind.OUTGOING, now - 28 * 3600_000L, 64, "1", "Jio 5G"),
            CallLogEntry(5, "", CallLog.Calls.PRESENTATION_RESTRICTED, null, null, null, CallDirectionKind.INCOMING, now - 4 * 86400_000L, 18, "2", "Airtel"),
        )
        return DialerUiState(
            permissions = permsGranted,
            simAccounts = sims,
            contacts = contacts,
            favourites = contacts.filter { it.starred },
            callLogEntries = entries,
            groupedCalls = CallLogGrouper.group(entries, nowMillis = now, region = "IN"),
        )
    }

    fun keypadState(): DialerUiState = DialerUiState(
        selectedTab = DialerTab.KEYPAD,
        permissions = permsGranted,
        simAccounts = sims,
        contacts = contacts,
        dialValue = TextFieldValue("2662", TextRange(4)),
        dialFormattedPreview = PhoneFormatter.formatForDisplay("2662", "IN"),
        t9Matches = T9Matcher.search(contacts, "2662"),
    )

    fun incomingCallState() = InCallUiState(
        primaryCall = ActiveCallUiModel(
            id = "c1",
            number = "+919876543210",
            formattedNumber = "+91 98765 43210",
            displayName = "Amma",
            isSpecialPresentation = false,
            photoUri = null,
            simLabel = "Jio 5G",
            state = CallLifecycleState.RINGING,
            connectTimeMillis = 0L,
            canHold = true,
            canSupportHold = true,
            canMute = true,
            canRespondViaText = true,
            canMerge = false,
            isConference = false,
            cannedResponses = listOf("I'll call you back soon.", "In class right now."),
            disconnectReason = null,
        ),
        isInCallUiActive = true,
    )

    fun activeCallState() = InCallUiState(
        primaryCall = ActiveCallUiModel(
            id = "c1",
            number = "+919444012345",
            formattedNumber = "+91 94440 12345",
            displayName = "Dr. Venkatasubramanian Thirugnanasambandam",
            isSpecialPresentation = false,
            photoUri = null,
            simLabel = "Airtel",
            state = CallLifecycleState.ACTIVE,
            connectTimeMillis = System.currentTimeMillis() - 125_000L,
            canHold = true,
            canSupportHold = true,
            canMute = true,
            canRespondViaText = false,
            canMerge = true,
            isConference = false,
            cannedResponses = emptyList(),
            disconnectReason = null,
        ),
        secondaryCall = ActiveCallUiModel(
            id = "c2",
            number = "+919876543210",
            formattedNumber = "+91 98765 43210",
            displayName = "Amma",
            isSpecialPresentation = false,
            photoUri = null,
            simLabel = "Jio 5G",
            state = CallLifecycleState.HOLDING,
            connectTimeMillis = System.currentTimeMillis() - 320_000L,
            canHold = true,
            canSupportHold = true,
            canMute = true,
            canRespondViaText = false,
            canMerge = true,
            isConference = false,
            cannedResponses = emptyList(),
            disconnectReason = null,
        ),
        isMuted = true,
        activeAudioRoute = AudioRouteOption("bt", AudioRouteType.BLUETOOTH, "Pixel Buds"),
        availableAudioRoutes = listOf(
            AudioRouteOption("ep", AudioRouteType.EARPIECE, "Phone"),
            AudioRouteOption("sp", AudioRouteType.SPEAKER, "Speaker"),
            AudioRouteOption("bt", AudioRouteType.BLUETOOTH, "Pixel Buds"),
        ),
        canSwap = true,
        canMerge = true,
        isInCallUiActive = true,
    )
}

@Composable
private fun PreviewHome(mode: ThemeMode) {
    SisDialerTheme(themeMode = mode) {
        SisAmbientBackground {
            Box(Modifier.fillMaxSize()) {
                HomeScreen(
                    state = PreviewFixtures.homeState(),
                    listState = rememberLazyListState(),
                    onOpenMenu = {},
                    onToggleTheme = {},
                    onSearchChange = {},
                    onVoiceSearchClick = {},
                    onFilterSelect = {},
                    onCallNumber = {},
                    onOpenCallDetail = {},
                    onOpenContact = {},
                    onToggleFavourite = {},
                    onMessageNumber = {},
                    onAddFavouriteClick = {},
                    onRequestDefaultDialer = {},
                    onRequestContactsPermission = {},
                    onRequestCallLogPermission = {},
                    onDismissOnboarding = {},
                )
                SisFloatingBottomBar(
                    selectedTab = DialerTab.HOME,
                    onSelectTab = {},
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

@Preview(name = "Home Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun HomeLightPreview() = PreviewHome(ThemeMode.LIGHT)

@Preview(name = "Home Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun HomeDarkPreview() = PreviewHome(ThemeMode.DARK)

@Preview(name = "Home Narrow 320dp", showBackground = true, widthDp = 320, heightDp = 640)
@Composable
fun HomeNarrowPreview() = PreviewHome(ThemeMode.LIGHT)

@Preview(name = "Home Large Text", showBackground = true, widthDp = 393, heightDp = 852, fontScale = 1.5f)
@Composable
fun HomeLargeTextPreview() = PreviewHome(ThemeMode.LIGHT)

@Composable
private fun PreviewKeypad(mode: ThemeMode) {
    SisDialerTheme(themeMode = mode) {
        SisAmbientBackground {
            Box(Modifier.fillMaxSize()) {
                KeypadScreen(
                    state = PreviewFixtures.keypadState(),
                    onOpenMenu = {},
                    onToggleTheme = {},
                    onDialValueChange = {},
                    onKeyPress = {},
                    onBackspace = {},
                    onClearAll = {},
                    onPaste = {},
                    onVoicemailLongPress = {},
                    onCallPressed = {},
                    onCallNumber = {},
                    onOpenContact = {},
                    onSaveNumber = {},
                )
                SisFloatingBottomBar(
                    selectedTab = DialerTab.KEYPAD,
                    onSelectTab = {},
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

@Preview(name = "Keypad Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun KeypadLightPreview() = PreviewKeypad(ThemeMode.LIGHT)

@Preview(name = "Keypad Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun KeypadDarkPreview() = PreviewKeypad(ThemeMode.DARK)

@Preview(name = "Incoming Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun IncomingLightPreview() {
    SisDialerTheme(themeMode = ThemeMode.LIGHT) {
        InCallScreen(
            uiState = PreviewFixtures.incomingCallState(),
            isKeyguardLocked = false,
            onAnswer = {}, onDecline = {}, onDeclineWithMessage = {}, onEndCall = {},
            onToggleMute = {}, onToggleHold = {}, onSelectAudioRoute = {},
            onPlayDtmf = {}, onStopDtmf = {}, onAddCall = {}, onSwapCalls = {}, onMergeCalls = {},
        )
    }
}

@Preview(name = "Incoming Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun IncomingDarkPreview() {
    SisDialerTheme(themeMode = ThemeMode.DARK) {
        InCallScreen(
            uiState = PreviewFixtures.incomingCallState(),
            isKeyguardLocked = true,
            onAnswer = {}, onDecline = {}, onDeclineWithMessage = {}, onEndCall = {},
            onToggleMute = {}, onToggleHold = {}, onSelectAudioRoute = {},
            onPlayDtmf = {}, onStopDtmf = {}, onAddCall = {}, onSwapCalls = {}, onMergeCalls = {},
        )
    }
}

@Preview(name = "Active Call Light (Long Name)", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ActiveLightPreview() {
    SisDialerTheme(themeMode = ThemeMode.LIGHT) {
        InCallScreen(
            uiState = PreviewFixtures.activeCallState(),
            isKeyguardLocked = false,
            onAnswer = {}, onDecline = {}, onDeclineWithMessage = {}, onEndCall = {},
            onToggleMute = {}, onToggleHold = {}, onSelectAudioRoute = {},
            onPlayDtmf = {}, onStopDtmf = {}, onAddCall = {}, onSwapCalls = {}, onMergeCalls = {},
        )
    }
}

@Preview(name = "Active Call Dark (Large Text)", showBackground = true, widthDp = 393, heightDp = 852, fontScale = 1.4f)
@Composable
fun ActiveDarkLargeTextPreview() {
    SisDialerTheme(themeMode = ThemeMode.DARK) {
        InCallScreen(
            uiState = PreviewFixtures.activeCallState(),
            isKeyguardLocked = false,
            onAnswer = {}, onDecline = {}, onDeclineWithMessage = {}, onEndCall = {},
            onToggleMute = {}, onToggleHold = {}, onSelectAudioRoute = {},
            onPlayDtmf = {}, onStopDtmf = {}, onAddCall = {}, onSwapCalls = {}, onMergeCalls = {},
        )
    }
}
