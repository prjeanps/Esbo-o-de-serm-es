package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.AppDatabase
import com.example.data.manual.ManualActionTarget
import com.example.data.remote.SecuritySettings
import com.example.data.repository.CloudSermonRepository
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.components.AppFooter
import com.example.ui.components.AppHeader
import com.example.ui.components.ParchmentBackground
import com.example.ui.dialogs.AccountSyncDialog
import com.example.ui.dialogs.ManualGuideDialog
import com.example.ui.dialogs.ManualWelcomePromptDialog
import com.example.ui.dialogs.ShareApkDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BibleStudyScreen
import com.example.ui.screens.HomileticsGuideScreen
import com.example.ui.screens.PartnerSupportScreen
import com.example.ui.screens.PasswordLockScreen
import com.example.ui.screens.SavedSermonsScreen
import com.example.ui.screens.SermonEditorScreen
import com.example.ui.screens.WebPortalsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ScriptureGold
import com.example.ui.viewmodel.SermonViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.PulpitAlertNotifier
import com.example.util.attemptAutoSignIn
import com.example.util.authStateFlow
import com.example.util.signOut
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }
    }
}

private sealed interface SecurityGateState {
    data object Loading : SecurityGateState
    data class Ready(val settings: SecuritySettings?) : SecurityGateState
}

@Composable
fun AppNavigation(
    auth: FirebaseAuth = Firebase.auth
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedSessionGate(
                user = user,
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedSessionGate(
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val databaseId = remember(appContext) {
        appContext.getString(R.string.firestore_database_id)
    }
    val db = remember(databaseId) {
        FirebaseFirestore.getInstance(databaseId)
    }
    val cloudRepository = remember(db) {
        CloudSermonRepository(db)
    }

    val securityGateState by remember(cloudRepository, user.uid) {
        cloudRepository.observeSecuritySettings(user.uid)
            .map<SecuritySettings?, SecurityGateState> { SecurityGateState.Ready(it) }
            .catch { emit(SecurityGateState.Ready(null)) }
    }.collectAsStateWithLifecycle(initialValue = SecurityGateState.Loading)

    var isSessionUnlocked by remember(user.uid) { mutableStateOf(false) }

    when (val gate = securityGateState) {
        is SecurityGateState.Loading -> {
            ParchmentBackground {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ScriptureGold)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Sincronizando conta na nuvem...",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        is SecurityGateState.Ready -> {
            val settings = gate.settings
            if (settings != null && settings.lockEnabled && !isSessionUnlocked) {
                PasswordLockScreen(
                    userEmail = user.email ?: "",
                    securitySettings = settings,
                    onUnlockSuccess = { isSessionUnlocked = true },
                    onSignOutClick = onSignOut
                )
            } else {
                val viewModel: SermonViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val dbId = app.getString(R.string.firestore_database_id)
                            val firestore = FirebaseFirestore.getInstance(dbId)
                            val localDao = AppDatabase.getDatabase(app).sermonDao()
                            SermonViewModel(
                                cloudRepository = CloudSermonRepository(firestore),
                                localMigrationDao = localDao,
                                currentUserId = user.uid,
                                onTriggerAlert = {
                                    PulpitAlertNotifier.triggerAlert(app)
                                }
                            )
                        }
                    }
                )
                MainAppContent(
                    viewModel = viewModel,
                    user = user,
                    onLockNow = { isSessionUnlocked = false },
                    onSignOut = onSignOut
                )
            }
        }
    }
}

@Composable
fun MainAppContent(
    viewModel: SermonViewModel,
    user: FirebaseUser,
    onLockNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val activeSermon by viewModel.activeSermon.collectAsStateWithLifecycle()
    val allSermons by viewModel.allSermons.collectAsStateWithLifecycle()
    val sermonsUiState by viewModel.sermonsUiState.collectAsStateWithLifecycle()
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()
    val securitySettings by viewModel.securitySettings.collectAsStateWithLifecycle()
    val workspaceState by viewModel.workspaceState.collectAsStateWithLifecycle()
    val isCloudPendingWrites by viewModel.isCloudPendingWrites.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val manualPrefs = remember(context) {
        context.getSharedPreferences("manual_prefs", Context.MODE_PRIVATE)
    }
    val manualDismissedKey = "manual_prompt_dismissed_${user.uid}"

    val selectedNavIndex = workspaceState.selectedNavIndex.coerceIn(0, 5)
    var showShareApkDialog by remember { mutableStateOf(false) }
    var showAccountSyncDialog by remember { mutableStateOf(false) }
    var showWelcomeManualPrompt by remember(user.uid) {
        mutableStateOf(!manualPrefs.getBoolean(manualDismissedKey, false))
    }
    var showManualGuideDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.syncNow()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.flushPendingChanges()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            viewModel.flushPendingChanges()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun selectNavTab(index: Int) {
        viewModel.flushPendingChanges()
        viewModel.updateSelectedNavIndex(index)
    }

    val activeError = syncError ?: (sermonsUiState as? UiState.Error)?.message

    ParchmentBackground {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("main_scaffold"),
            containerColor = Color.Transparent,
            topBar = {
                AppHeader(
                    isPasswordProtected = securitySettings?.lockEnabled == true,
                    onManualClick = { showManualGuideDialog = true },
                    onAccountSyncClick = { showAccountSyncDialog = true },
                    onShareApkClick = { showShareApkDialog = true }
                )
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AppFooter(
                        isSaved = activeSermon.isSaved,
                        lastSavedTime = activeSermon.lastSavedFormatted,
                        isCloudPendingWrites = isCloudPendingWrites,
                        isRefreshing = isRefreshing,
                        onSyncNowClick = { viewModel.syncNow() }
                    )

                    AppBottomNavigationBar(
                        selectedNavIndex = selectedNavIndex,
                        onSelectTab = { selectNavTab(it) }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (activeError != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.clearSyncError() }) {
                                Text("OK")
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (selectedNavIndex) {
                        0 -> SermonEditorScreen(
                            viewModel = viewModel,
                            activeSermon = activeSermon,
                            allSermons = allSermons,
                            onNavigateToBibleStudy = { selectNavTab(1) }
                        )
                        1 -> BibleStudyScreen(
                            onInsertVerseIntoSermon = { verseFormatted, target ->
                                viewModel.insertVerse(verseFormatted, target)
                                selectNavTab(0)
                            },
                            syncedTab = workspaceState.bibleTab,
                            onTabChange = { viewModel.updateBibleTab(it) },
                            syncedSearchQuery = workspaceState.bibleSearchQuery,
                            onSearchQueryChange = { viewModel.updateBibleSearchQuery(it) },
                            syncedTheme = workspaceState.bibleSelectedTheme,
                            onThemeChange = { viewModel.updateBibleSelectedTheme(it) },
                            syncedBookId = workspaceState.bibleSelectedBookId,
                            syncedChapter = workspaceState.bibleSelectedChapter,
                            onBookChapterChange = { bookId, chapter ->
                                viewModel.updateBibleBookChapter(bookId, chapter)
                            }
                        )
                        2 -> SavedSermonsScreen(
                            sermons = allSermons,
                            currentSermonId = activeSermon.id,
                            viewModel = viewModel,
                            onSelectSermon = { id ->
                                viewModel.loadSermon(id)
                                selectNavTab(0)
                            },
                            onNewSermon = {
                                viewModel.createNewSermon()
                                selectNavTab(0)
                            },
                            onDuplicateSermon = { sermon ->
                                viewModel.duplicateSermon(sermon)
                                selectNavTab(0)
                            },
                            onDeleteSermon = { id ->
                                viewModel.deleteSermon(id)
                            }
                        )
                        3 -> HomileticsGuideScreen()
                        4 -> WebPortalsScreen(
                            syncedPortalId = workspaceState.selectedPortalId,
                            syncedPortalUrl = workspaceState.portalCurrentUrl,
                            onPortalSelectionChanged = { portalId, url ->
                                viewModel.updatePortalSelection(portalId, url)
                            }
                        )
                        5 -> PartnerSupportScreen()
                    }
                }
            }
        }

        if (showShareApkDialog) {
            ShareApkDialog(
                onDismiss = { showShareApkDialog = false }
            )
        }

        if (showAccountSyncDialog) {
            AccountSyncDialog(
                userEmail = user.email ?: "",
                userName = user.displayName ?: "",
                securitySettings = securitySettings,
                onSavePassword = { password, hint, onResult ->
                    viewModel.saveSecurityPassword(password, hint, onResult)
                },
                onDisablePassword = { onResult ->
                    viewModel.disableSecurityPassword(onResult)
                },
                onLockNow = onLockNow,
                onSignOut = onSignOut,
                onDismiss = { showAccountSyncDialog = false }
            )
        }

        if (showWelcomeManualPrompt && !showManualGuideDialog) {
            ManualWelcomePromptDialog(
                onOpenManual = {
                    manualPrefs.edit().putBoolean(manualDismissedKey, true).apply()
                    showWelcomeManualPrompt = false
                    showManualGuideDialog = true
                },
                onSkipForever = {
                    manualPrefs.edit().putBoolean(manualDismissedKey, true).apply()
                    showWelcomeManualPrompt = false
                },
                onAskLater = {
                    showWelcomeManualPrompt = false
                }
            )
        }

        if (showManualGuideDialog) {
            ManualGuideDialog(
                onNavigateToTarget = { target ->
                    showManualGuideDialog = false
                    when (target) {
                        ManualActionTarget.TAB_EDITOR -> selectNavTab(0)
                        ManualActionTarget.TAB_BIBLE_STUDY -> selectNavTab(1)
                        ManualActionTarget.TAB_SAVED_SERMONS -> selectNavTab(2)
                        ManualActionTarget.TAB_HOMILETICS -> selectNavTab(3)
                        ManualActionTarget.TAB_PORTALS -> selectNavTab(4)
                        ManualActionTarget.TAB_PARTNERS -> selectNavTab(5)
                        ManualActionTarget.DIALOG_ACCOUNT_SYNC -> showAccountSyncDialog = true
                        ManualActionTarget.DIALOG_SHARE_APK -> showShareApkDialog = true
                    }
                },
                onDismiss = { showManualGuideDialog = false }
            )
        }
    }
}
