package com.scalablesis.dialer

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scalablesis.dialer.domain.model.CallHistoryFilter
import com.scalablesis.dialer.ui.MainViewModel
import com.scalablesis.dialer.ui.UiEvent
import com.scalablesis.dialer.ui.components.DialerTab
import com.scalablesis.dialer.ui.components.SisAmbientBackground
import com.scalablesis.dialer.ui.components.SisFloatingBottomBar
import com.scalablesis.dialer.ui.screens.AddFavouritePickerSheet
import com.scalablesis.dialer.ui.screens.BlockedNumbersScreen
import com.scalablesis.dialer.ui.screens.CallDetailSheet
import com.scalablesis.dialer.ui.screens.ContactDetailScreen
import com.scalablesis.dialer.ui.screens.ContactsScreen
import com.scalablesis.dialer.ui.screens.HomeScreen
import com.scalablesis.dialer.ui.screens.KeypadScreen
import com.scalablesis.dialer.ui.screens.SettingsScreen
import com.scalablesis.dialer.ui.screens.SimChooserSheet
import com.scalablesis.dialer.ui.screens.SisMenuSheet
import com.scalablesis.dialer.ui.theme.SisDialerTheme
import com.scalablesis.dialer.ui.theme.SisTheme
import dagger.hilt.android.AndroidEntryPoint

private object Routes {
    const val MAIN = "main"
    const val CONTACTS = "contacts"
    const val CONTACT_DETAIL = "contact_detail/{contactId}"
    const val BLOCKED = "blocked"
    const val SETTINGS = "settings"

    fun contactDetail(id: Long) = "contact_detail/$id"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            SisDialerTheme(themeMode = state.preferences.themeMode) {
                val isDark = SisTheme.palette.isDark
                LaunchedEffect(isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                    )
                }

                DialerAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_DIAL, Intent.ACTION_VIEW -> {
                val uri = intent.data
                if (uri != null && uri.scheme == "tel") {
                    viewModel.prefillDialNumber(uri.schemeSpecificPart.orEmpty())
                } else if (intent.action == Intent.ACTION_DIAL) {
                    viewModel.selectTab(DialerTab.KEYPAD)
                }
            }
            else -> {
                if (intent.getStringExtra("open_filter") == "MISSED") {
                    viewModel.selectTab(DialerTab.HOME)
                    viewModel.setCallFilter(CallHistoryFilter.MISSED)
                }
            }
        }
    }
}

@Composable
private fun DialerAppRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val homeListState = rememberLazyListState()

    var showMenuSheet by remember { mutableStateOf(false) }
    var showAddFavSheet by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshEnvironmentAndData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Launchers
    val runtimePermsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshEnvironmentAndData()
    }

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshEnvironmentAndData()
        // Only request restricted call-log permission AFTER default dialer role is granted.
        if (viewModel.uiState.value.permissions.isDefaultDialer) {
            val perms = buildList {
                add(Manifest.permission.READ_CALL_LOG)
                add(Manifest.permission.WRITE_CALL_LOG)
                add(Manifest.permission.READ_CONTACTS)
                add(Manifest.permission.WRITE_CONTACTS)
                add(Manifest.permission.CALL_PHONE)
                add(Manifest.permission.READ_PHONE_STATE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(Manifest.permission.BLUETOOTH_CONNECT)
                }
            }
            runtimePermsLauncher.launch(perms.toTypedArray())
        }
    }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { res ->
        val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val first = matches?.firstOrNull()
        if (!first.isNullOrBlank()) {
            viewModel.onHomeSearchChange(first)
        }
    }

    fun requestDefaultDialer() {
        val intent = viewModel.createDefaultDialerIntent()
        if (intent != null) {
            runCatching { roleLauncher.launch(intent) }
        }
    }

    fun requestCorePermissions() {
        val perms = buildList {
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.WRITE_CONTACTS)
            add(Manifest.permission.CALL_PHONE)
            add(Manifest.permission.READ_PHONE_STATE)
            if (viewModel.uiState.value.permissions.isDefaultDialer) {
                add(Manifest.permission.READ_CALL_LOG)
                add(Manifest.permission.WRITE_CALL_LOG)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }
        runtimePermsLauncher.launch(perms.toTypedArray())
    }

    fun copyToClipboard(text: String) {
        val cm = context.getSystemService(ClipboardManager::class.java)
        cm?.setPrimaryClip(ClipData.newPlainText("Phone number", text))
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
                UiEvent.RequestCallPhonePermission -> {
                    runtimePermsLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE))
                }
                UiEvent.RequestDefaultDialerRole -> requestDefaultDialer()
                UiEvent.RequestCallLogPermission -> {
                    if (viewModel.uiState.value.permissions.isDefaultDialer) {
                        runtimePermsLauncher.launch(
                            arrayOf(
                                Manifest.permission.READ_CALL_LOG,
                                Manifest.permission.WRITE_CALL_LOG,
                            ),
                        )
                    } else {
                        requestDefaultDialer()
                    }
                }
            }
        }
    }

    SisAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(navController = navController, startDestination = Routes.MAIN) {
                composable(Routes.MAIN) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (state.selectedTab) {
                            DialerTab.HOME -> HomeScreen(
                                state = state,
                                listState = homeListState,
                                onOpenMenu = { showMenuSheet = true },
                                onToggleTheme = viewModel::toggleTheme,
                                onSearchChange = viewModel::onHomeSearchChange,
                                onVoiceSearchClick = {
                                    val voiceIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(
                                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                                        )
                                    }
                                    runCatching { voiceSearchLauncher.launch(voiceIntent) }
                                },
                                onFilterSelect = viewModel::setCallFilter,
                                onCallNumber = { viewModel.requestCall(it) },
                                onOpenCallDetail = viewModel::openCallDetail,
                                onOpenContact = { navController.navigate(Routes.contactDetail(it.id)) },
                                onToggleFavourite = viewModel::toggleFavourite,
                                onMessageNumber = { num ->
                                    runCatching { context.startActivity(viewModel.buildSmsIntent(num)) }
                                },
                                onAddFavouriteClick = { showAddFavSheet = true },
                                onRequestDefaultDialer = ::requestDefaultDialer,
                                onRequestContactsPermission = {
                                    runtimePermsLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.READ_CONTACTS,
                                            Manifest.permission.WRITE_CONTACTS,
                                        ),
                                    )
                                },
                                onRequestCallLogPermission = {
                                    if (state.permissions.isDefaultDialer) {
                                        runtimePermsLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.READ_CALL_LOG,
                                                Manifest.permission.WRITE_CALL_LOG,
                                            ),
                                        )
                                    } else {
                                        requestDefaultDialer()
                                    }
                                },
                                onDismissOnboarding = viewModel::dismissOnboarding,
                            )

                            DialerTab.KEYPAD -> KeypadScreen(
                                state = state,
                                onOpenMenu = { showMenuSheet = true },
                                onToggleTheme = viewModel::toggleTheme,
                                onDialValueChange = viewModel::onDialValueChange,
                                onKeyPress = viewModel::onKeypadDigit,
                                onBackspace = viewModel::onBackspace,
                                onClearAll = viewModel::onClearDial,
                                onPaste = viewModel::onPasteNumber,
                                onVoicemailLongPress = viewModel::onVoicemailLongPress,
                                onCallPressed = viewModel::onKeypadCallPressed,
                                onCallNumber = { viewModel.requestCall(it) },
                                onOpenContact = { navController.navigate(Routes.contactDetail(it.id)) },
                                onSaveNumber = { num ->
                                    runCatching { context.startActivity(viewModel.buildInsertContactIntent(num)) }
                                },
                            )
                        }

                        SisFloatingBottomBar(
                            selectedTab = state.selectedTab,
                            onSelectTab = viewModel::selectTab,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }

                composable(Routes.CONTACTS) {
                    ContactsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleTheme = viewModel::toggleTheme,
                        onSearchChange = viewModel::onContactsSearchChange,
                        onAddContact = {
                            runCatching { context.startActivity(viewModel.buildInsertContactIntent()) }
                        },
                        onOpenContact = { navController.navigate(Routes.contactDetail(it.id)) },
                        onCallNumber = { viewModel.requestCall(it) },
                        onRequestContactsPermission = {
                            runtimePermsLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_CONTACTS,
                                    Manifest.permission.WRITE_CONTACTS,
                                ),
                            )
                        },
                    )
                }

                composable(
                    route = Routes.CONTACT_DETAIL,
                    arguments = listOf(navArgument("contactId") { type = NavType.LongType }),
                ) { entry ->
                    val contactId = entry.arguments?.getLong("contactId") ?: -1L
                    val contact = state.contacts.firstOrNull { it.id == contactId }
                    if (contact != null) {
                        val history = remember(contact, state.callLogEntries) {
                            viewModel.getContactHistory(contact)
                        }
                        val blockedSet = remember(state.blockedNumbers) {
                            state.blockedNumbers.map { it.originalNumber }.toSet()
                        }
                        val primaryNum = contact.primaryNumber
                        ContactDetailScreen(
                            contact = contact,
                            history = history,
                            isDefaultDialer = state.permissions.isDefaultDialer,
                            isBlocked = primaryNum != null && blockedSet.contains(primaryNum),
                            defaultRegion = state.defaultRegion,
                            onBack = { navController.popBackStack() },
                            onToggleTheme = viewModel::toggleTheme,
                            onCall = { viewModel.requestCall(it) },
                            onMessage = { num ->
                                runCatching { context.startActivity(viewModel.buildSmsIntent(num)) }
                            },
                            onCopy = ::copyToClipboard,
                            onToggleFavourite = { viewModel.toggleFavourite(contact) },
                            onEdit = {
                                runCatching { context.startActivity(viewModel.buildEditContactIntent(contact)) }
                            },
                            onShare = {
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(viewModel.buildShareContactIntent(contact), "Share contact"),
                                    )
                                }
                            },
                            onToggleBlock = { num ->
                                if (blockedSet.contains(num)) viewModel.unblockNumber(num) else viewModel.blockNumber(num)
                            },
                            onDelete = {
                                viewModel.deleteContact(contact)
                                navController.popBackStack()
                            },
                        )
                    }
                }

                composable(Routes.BLOCKED) {
                    BlockedNumbersScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleTheme = viewModel::toggleTheme,
                        onBlockNumber = viewModel::blockNumber,
                        onUnblockNumber = viewModel::unblockNumber,
                        onRequestDefaultDialer = ::requestDefaultDialer,
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleTheme = viewModel::toggleTheme,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetOutgoingClip = viewModel::setOutgoingClip,
                        onSetKeypadSound = viewModel::setKeypadSound,
                        onSetKeypadVibration = viewModel::setKeypadVibration,
                        onSetSimPreference = viewModel::setSimPreference,
                        onRequestDefaultDialer = ::requestDefaultDialer,
                        onRequestPermissions = ::requestCorePermissions,
                        onOpenAppSettings = {
                            val appSettings = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null),
                            )
                            runCatching { context.startActivity(appSettings) }
                        },
                        onConfigureVoicemail = {
                            runCatching { context.startActivity(viewModel.buildVoicemailSettingsIntent()) }
                        },
                        onOpenBlocked = { navController.navigate(Routes.BLOCKED) },
                        onOpenContacts = { navController.navigate(Routes.CONTACTS) },
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 16.dp, end = 16.dp),
            )
        }
    }

    if (showMenuSheet) {
        SisMenuSheet(
            isDefaultDialer = state.permissions.isDefaultDialer,
            onDismiss = { showMenuSheet = false },
            onOpenContacts = { navController.navigate(Routes.CONTACTS) },
            onOpenBlocked = { navController.navigate(Routes.BLOCKED) },
            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            onRequestDefaultDialer = ::requestDefaultDialer,
        )
    }

    state.simChooser?.let { chooser ->
        SimChooserSheet(
            number = chooser.number,
            accounts = chooser.accounts,
            onSelect = viewModel::onSimChosen,
            onDismiss = viewModel::dismissSimChooser,
        )
    }

    state.selectedCallDetail?.let { detail ->
        CallDetailSheet(
            group = detail,
            isBlocked = state.isCallDetailBlocked,
            isDefaultDialer = state.permissions.isDefaultDialer,
            canWriteCallLog = state.permissions.hasWriteCallLog,
            onDismiss = viewModel::closeCallDetail,
            onCall = { viewModel.requestCall(detail.number) },
            onMessage = { runCatching { context.startActivity(viewModel.buildSmsIntent(detail.number)) } },
            onCopy = { copyToClipboard(detail.number) },
            onSaveContact = {
                runCatching { context.startActivity(viewModel.buildInsertContactIntent(detail.number)) }
            },
            onOpenContact = { id -> navController.navigate(Routes.contactDetail(id)) },
            onToggleBlock = {
                if (state.isCallDetailBlocked) viewModel.unblockNumber(detail.number) else viewModel.blockNumber(detail.number)
            },
            onDelete = { viewModel.deleteCallGroup(detail) },
        )
    }

    if (showAddFavSheet) {
        AddFavouritePickerSheet(
            contacts = state.contacts,
            onPick = viewModel::toggleFavourite,
            onDismiss = { showAddFavSheet = false },
        )
    }
}
