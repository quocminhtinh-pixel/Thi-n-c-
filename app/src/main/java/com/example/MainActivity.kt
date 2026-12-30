package com.example

import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GUEST_USER_ID
import com.example.data.LocalThienCoRepository
import com.example.data.ThienCoLocalDatabase
import com.example.data.ThienCoRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.ui.components.CelestialBackdrop
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChartsScreen
import com.example.ui.screens.DivinationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.OracleAiScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.IndigoCardElevated
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ThienCoTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.ThienCoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ThienCoTheme {
                ThienCoAppRoot()
            }
        }
    }
}

private fun AppTab.icon(): ImageVector = when (this) {
    AppTab.HOME -> Icons.Default.Home
    AppTab.CHARTS -> Icons.Default.Explore
    AppTab.DIVINATION -> Icons.Default.Style
    AppTab.ORACLE -> Icons.Default.AutoAwesome
    AppTab.JOURNAL -> Icons.AutoMirrored.Filled.MenuBook
}

private const val PREFS_NAME = "thien_co_prefs"
private const val KEY_GUEST_MODE = "guest_mode_enabled"

@Composable
private fun ThienCoAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val prefs = remember(context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestMode by remember {
        mutableStateOf(prefs.getBoolean(KEY_GUEST_MODE, false))
    }

    fun setGuestModePersisted(enabled: Boolean) {
        guestMode = enabled
        prefs.edit().putBoolean(KEY_GUEST_MODE, enabled).apply()
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null && !guestMode) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { /* Stay on AuthScreen */ }
            )
        }
    }

    val user = currentUser
    when {
        user != null -> {
            val app = context.applicationContext as Application
            LaunchedEffect(user.uid) {
                setGuestModePersisted(false)
                try {
                    val localRepo = LocalThienCoRepository(
                        ThienCoLocalDatabase.getInstance(app).guestDao()
                    )
                    val cloudRepo = ThienCoRepository(
                        db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    )
                    val migrated = localRepo.migrateAllToCloud(cloudRepo, user.uid)
                    if (migrated > 0) {
                        Log.i("ThienCo", "Migrated $migrated guest records to Firestore.")
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("ThienCo", "Guest migration skipped or failed: ${e.message}")
                }
            }

            key(user.uid) {
                val vm: ThienCoViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            ThienCoViewModel(
                                repository = ThienCoRepository(db = db),
                                currentUserId = user.uid,
                                isGuestMode = false
                            )
                        }
                    }
                )
                MainThienCoShell(
                    viewModel = vm,
                    onSignedOut = {
                        currentUser = null
                        setGuestModePersisted(false)
                    },
                    onGoogleSignInSuccess = {
                        currentUser = Firebase.auth.currentUser
                        setGuestModePersisted(false)
                    }
                )
            }
        }

        guestMode -> {
            val app = context.applicationContext as Application
            key(GUEST_USER_ID) {
                val vm: ThienCoViewModel = viewModel(
                    key = GUEST_USER_ID,
                    factory = viewModelFactory {
                        initializer {
                            val localDb = ThienCoLocalDatabase.getInstance(app)
                            ThienCoViewModel(
                                repository = LocalThienCoRepository(localDb.guestDao()),
                                currentUserId = GUEST_USER_ID,
                                isGuestMode = true
                            )
                        }
                    }
                )
                MainThienCoShell(
                    viewModel = vm,
                    onSignedOut = {
                        setGuestModePersisted(false)
                    },
                    onGoogleSignInSuccess = {
                        currentUser = Firebase.auth.currentUser
                        setGuestModePersisted(false)
                    }
                )
            }
        }

        else -> {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    setGuestModePersisted(false)
                },
                onContinueAsGuest = {
                    setGuestModePersisted(true)
                }
            )
        }
    }
}

@Composable
private fun MainThienCoShell(
    viewModel: ThienCoViewModel,
    onSignedOut: () -> Unit,
    onGoogleSignInSuccess: () -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = selectedTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CelestialBackdrop()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = IndigoCardElevated,
                            contentColor = IvoryText,
                            actionColor = ChampagneGold
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = ObsidianVoid.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon(),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = AntiqueGold,
                                        unselectedIconColor = DimText,
                                        unselectedTextColor = DimText
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = ObsidianVoid.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            Spacer(Modifier.height(16.dp))
                            AppTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon(),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = AntiqueGold,
                                        unselectedIconColor = DimText,
                                        unselectedTextColor = DimText
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (selectedTab) {
                            AppTab.HOME -> HomeScreen(viewModel)
                            AppTab.CHARTS -> ChartsScreen(viewModel)
                            AppTab.DIVINATION -> DivinationScreen(viewModel)
                            AppTab.ORACLE -> OracleAiScreen(viewModel)
                            AppTab.JOURNAL -> JournalScreen(
                                viewModel = viewModel,
                                onSignedOut = onSignedOut,
                                onGoogleSignInSuccess = onGoogleSignInSuccess
                            )
                        }
                    }
                }
            }
        }
    }
}
