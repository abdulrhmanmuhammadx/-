package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AiTutorViewModel
import com.example.ai.configureAppCheck
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.ChatRepository
import com.example.data.PreferencesRepository
import com.example.data.StudentRepository
import com.example.ui.ChatViewModel
import com.example.ui.MainShell
import com.example.ui.StudentViewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.ui.components.VideoIntroSplash
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.SolidStateTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE enableEdgeToEdge, setContent, or any ViewModel accessing Firebase.ai
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            SolidStateTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val auth = remember { Firebase.auth }
                val credentialManager = remember(context) { CredentialManager.create(context) }

                var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
                var autoSignInAttempted by remember { mutableStateOf(false) }
                var showIntroVideo by rememberSaveable { mutableStateOf(true) }

                DisposableEffect(auth) {
                    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                        currentUser = firebaseAuth.currentUser
                    }
                    auth.addAuthStateListener(listener)
                    onDispose {
                        auth.removeAuthStateListener(listener)
                    }
                }

                LaunchedEffect(Unit) {
                    if (!autoSignInAttempted && auth.currentUser == null) {
                        autoSignInAttempted = true
                        attemptAutoSignIn(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { currentUser = auth.currentUser },
                            onUnauthenticated = { /* stay on AuthScreen */ },
                            scope = scope
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val user = currentUser
                    if (user == null) {
                        AuthScreen(
                            onAuthSuccess = { currentUser = auth.currentUser }
                        )
                } else {
                    val uid = user.uid

                    key(uid) {
                        val studentViewModel: StudentViewModel = viewModel(
                            key = "student_$uid",
                            factory = viewModelFactory {
                                initializer {
                                    StudentViewModel(
                                        repository = StudentRepository(context.applicationContext),
                                        prefs = PreferencesRepository(context.applicationContext),
                                        initialDisplayName = user.displayName ?: "طالب جامعي",
                                        initialEmail = user.email,
                                        initialAvatarUrl = user.photoUrl?.toString()
                                    )
                                }
                            }
                        )
                        val chatViewModel: ChatViewModel = viewModel(
                            key = "chat_$uid",
                            factory = viewModelFactory {
                                initializer {
                                    ChatViewModel(
                                        repository = ChatRepository(context.applicationContext),
                                        currentUid = uid
                                    )
                                }
                            }
                        )
                        val aiTutorViewModel: AiTutorViewModel = viewModel(key = "ai_$uid")

                        val handleSignOut: () -> Unit = {
                            signOut(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = { currentUser = null }
                            )
                        }

                        MainShell(
                            studentViewModel = studentViewModel,
                            aiTutorViewModel = aiTutorViewModel,
                            chatViewModel = chatViewModel,
                            currentUid = uid,
                            userDisplayName = user.displayName ?: "طالب جامعي",
                            userEmail = user.email,
                            userPhotoUrl = user.photoUrl?.toString(),
                            onSignOut = handleSignOut
                        )
                    }
                    }

                    AnimatedVisibility(
                        visible = showIntroVideo,
                        enter = fadeIn(tween(120)),
                        exit = fadeOut(tween(520))
                    ) {
                        VideoIntroSplash(onFinish = { showIntroVideo = false })
                    }
                }
            }
        }
    }
}
