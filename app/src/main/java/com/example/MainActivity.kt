package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.configureAppCheck
import com.example.data.ai.CareerAiService
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOut
import com.example.data.preferences.ThemePreferences
import com.example.data.repository.CareerRepository
import com.example.ui.CareerOsShell
import com.example.ui.screens.LandingAndAuthScreen
import com.example.ui.theme.CareerOSTheme
import com.example.ui.viewmodel.CareerOsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureAppCheck(this, intent)

        val themePrefs = ThemePreferences(applicationContext)

        setContent {
            val prefs by themePrefs.workspacePrefs.collectAsStateWithLifecycle(
                initialValue = com.example.data.preferences.WorkspacePreferences()
            )
            val isDarkTheme = prefs.isDarkTheme
            val currentUser by remember { Firebase.auth.authStateFlow() }
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            var inDemoMode by rememberSaveable { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            val credentialManager = remember(this) { CredentialManager.create(this) }

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = this@MainActivity,
                    credentialManager = credentialManager,
                    onAuthSuccess = { inDemoMode = false },
                    onUnauthenticated = {},
                    scope = scope
                )
            }

            CareerOSTheme(darkTheme = isDarkTheme) {
                val activeUser = currentUser
                if (activeUser == null && !inDemoMode) {
                    LandingAndAuthScreen(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { scope.launch { themePrefs.setDarkTheme(!isDarkTheme) } },
                        onAuthSuccess = { inDemoMode = false },
                        onEnterDemoMode = { inDemoMode = true }
                    )
                } else {
                    val isDemoSession = activeUser == null && inDemoMode
                    val sessionKey = activeUser?.uid ?: "demo_student_01"

                    key(sessionKey) {
                        val aiService = remember { CareerAiService() }
                        val repository = remember(sessionKey, isDemoSession) {
                            if (isDemoSession) null else CareerRepository(applicationContext)
                        }
                        val vm: CareerOsViewModel = viewModel(
                            key = sessionKey,
                            factory = viewModelFactory {
                                initializer {
                                    CareerOsViewModel(
                                        repository = repository,
                                        aiService = aiService,
                                        currentUserId = sessionKey,
                                        isDemoMode = isDemoSession,
                                        authDisplayName = activeUser?.displayName.orEmpty(),
                                        authEmail = activeUser?.email.orEmpty()
                                    )
                                }
                            }
                        )

                        CareerOsShell(
                            viewModel = vm,
                            prefs = prefs,
                            onToggleTheme = { scope.launch { themePrefs.setDarkTheme(!isDarkTheme) } },
                            onSelectCoachTone = { tone -> scope.launch { themePrefs.setAiCoachTone(tone) } },
                            onSelectReadinessTarget = { target -> scope.launch { themePrefs.setReadinessTarget(target) } },
                            onSelectDailyGoal = { mins -> scope.launch { themePrefs.setDailyGoalMinutes(mins) } },
                            onToggleCompactCards = { scope.launch { themePrefs.setCompactCards(!prefs.compactCards) } },
                            onSignOutOrExitDemo = {
                                if (isDemoSession) {
                                    inDemoMode = false
                                } else {
                                    signOut(credentialManager, scope) {
                                        inDemoMode = false
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
