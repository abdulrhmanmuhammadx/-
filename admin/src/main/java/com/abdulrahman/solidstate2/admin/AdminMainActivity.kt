package com.abdulrahman.solidstate2.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.abdulrahman.solidstate2.admin.auth.isFirebaseConfigured
import com.abdulrahman.solidstate2.admin.auth.signInWithGoogle
import com.abdulrahman.solidstate2.admin.auth.signOutAdmin
import com.abdulrahman.solidstate2.admin.data.AdminCatalog
import com.abdulrahman.solidstate2.admin.data.AdminRepository
import com.abdulrahman.solidstate2.admin.ui.AdminViewModel
import com.abdulrahman.solidstate2.admin.ui.screens.AdminAuthScreen
import com.abdulrahman.solidstate2.admin.ui.screens.AdminConfigScreen
import com.abdulrahman.solidstate2.admin.ui.screens.AdminGroupChatScreen
import com.abdulrahman.solidstate2.admin.ui.screens.AdminInboxScreen
import com.abdulrahman.solidstate2.admin.ui.screens.AdminLecturesScreen
import com.abdulrahman.solidstate2.admin.ui.screens.AdminSubjectsScreen
import com.abdulrahman.solidstate2.admin.ui.theme.AdminBg
import com.abdulrahman.solidstate2.admin.ui.theme.AdminEmerald
import com.abdulrahman.solidstate2.admin.ui.theme.AdminRose
import com.abdulrahman.solidstate2.admin.ui.theme.AdminSurface
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextPrimary
import com.abdulrahman.solidstate2.admin.ui.theme.SolidStateAdminTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

private enum class AdminTab(val label: String, val icon: ImageVector) {
    INBOX("الرسائل", Icons.Rounded.Inbox),
    GROUP("المجموعة", Icons.Rounded.Forum),
    SUBJECTS("المواد", Icons.Rounded.Book),
    LECTURES("المحاضرات", Icons.Rounded.VideoLibrary),
    CONFIG("الإعدادات", Icons.Rounded.Settings)
}

class AdminMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolidStateAdminTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val credentialManager = remember(context) { CredentialManager.create(context) }
                val firebaseReady = remember { isFirebaseConfigured(context) }
                var authError by remember { mutableStateOf<String?>(null) }
                var currentUser by remember {
                    mutableStateOf<FirebaseUser?>(
                        if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth.currentUser else null
                    )
                }

                DisposableEffect(firebaseReady) {
                    if (!firebaseReady) return@DisposableEffect onDispose {}
                    val auth = Firebase.auth
                    val listener = FirebaseAuth.AuthStateListener { currentUser = it.currentUser }
                    auth.addAuthStateListener(listener)
                    onDispose { auth.removeAuthStateListener(listener) }
                }

                val user = currentUser
                val isAuthorizedAdmin = user?.email.equals(AdminCatalog.ADMIN_EMAIL, ignoreCase = true)

                if (user == null || !isAuthorizedAdmin) {
                    val unauthorizedMsg = if (user != null && !isAuthorizedAdmin) {
                        "هذا الحساب (${user.email}) غير مصرح له بالدخول. سجّل الدخول بحساب الأستاذ فقط."
                    } else null
                    AdminAuthScreen(
                        firebaseReady = firebaseReady,
                        errorMessage = authError ?: unauthorizedMsg,
                        onGoogleSignIn = {
                            authError = null
                            signInWithGoogle(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onSuccess = {
                                    val signedIn = Firebase.auth.currentUser
                                    if (!signedIn?.email.equals(AdminCatalog.ADMIN_EMAIL, ignoreCase = true)) {
                                        authError = "هذا الحساب غير مصرح له بالإدارة."
                                        signOutAdmin(context, credentialManager, scope) { currentUser = null }
                                    } else {
                                        currentUser = signedIn
                                    }
                                },
                                onError = { authError = it }
                            )
                        }
                    )
                } else {
                    key(user.uid) {
                        val vm: AdminViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { AdminViewModel(AdminRepository(context.applicationContext)) }
                            }
                        )
                        AdminDashboardShell(
                            viewModel = vm,
                            onSignOut = {
                                signOutAdmin(context, credentialManager, scope) { currentUser = null }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDashboardShell(
    viewModel: AdminViewModel,
    onSignOut: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(AdminTab.INBOX) }
    val snackbarHostState = remember { SnackbarHostState() }

    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isError by viewModel.isError.collectAsStateWithLifecycle()
    val courseConfig by viewModel.courseConfig.collectAsStateWithLifecycle()
    val subjects by viewModel.customSubjects.collectAsStateWithLifecycle()
    val lectures by viewModel.customLectures.collectAsStateWithLifecycle()
    val overrides by viewModel.lectureOverrides.collectAsStateWithLifecycle()
    val groupMessages by viewModel.groupMessages.collectAsStateWithLifecycle()
    val threads by viewModel.threads.collectAsStateWithLifecycle()
    val selectedThread by viewModel.selectedThread.collectAsStateWithLifecycle()
    val threadMessages by viewModel.threadMessages.collectAsStateWithLifecycle()
    val commentsLectureId by viewModel.commentsLectureId.collectAsStateWithLifecycle()
    val lectureComments by viewModel.lectureComments.collectAsStateWithLifecycle()

    val unreadCount = threads.count { it.hasUnreadForTeacher }

    LaunchedEffect(statusMsg) {
        val msg = statusMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatus()
    }

    Scaffold(
        containerColor = AdminBg,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (isError) AdminRose else AdminEmerald,
                    contentColor = Color(0xFF04101D)
                )
            }
        },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminSurface,
                    titleContentColor = AdminTextPrimary
                ),
                title = {
                    Text(
                        text = "لوحة الأستاذ عبد الرحمن",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                actions = {
                    IconButton(onClick = onSignOut, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "تسجيل الخروج",
                            tint = AdminRose
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = AdminSurface) {
                AdminTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        icon = {
                            if (tab == AdminTab.INBOX && unreadCount > 0) {
                                BadgedBox(badge = { Badge { Text("$unreadCount") } }) {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            } else {
                                Icon(tab.icon, contentDescription = tab.label)
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (activeTab) {
                AdminTab.INBOX -> AdminInboxScreen(
                    threads = threads,
                    selectedThread = selectedThread,
                    messages = threadMessages,
                    onSelectThread = viewModel::selectThread,
                    onSendReply = viewModel::sendDirectReply,
                    onDeleteMessage = viewModel::deleteDirectMessage,
                    onDeleteThread = viewModel::deleteThread
                )
                AdminTab.GROUP -> AdminGroupChatScreen(
                    messages = groupMessages,
                    onSendMessage = viewModel::sendGroupMessage,
                    onDeleteMessage = viewModel::deleteGroupMessage
                )
                AdminTab.SUBJECTS -> AdminSubjectsScreen(
                    subjects = subjects,
                    onSaveSubject = viewModel::saveSubject,
                    onDeleteSubject = viewModel::deleteSubject
                )
                AdminTab.LECTURES -> AdminLecturesScreen(
                    customSubjects = subjects,
                    customLectures = lectures,
                    overrides = overrides,
                    commentsLectureId = commentsLectureId,
                    lectureComments = lectureComments,
                    onSaveCustomLecture = viewModel::saveCustomLecture,
                    onDeleteCustomLecture = viewModel::deleteCustomLecture,
                    onSaveOverride = viewModel::saveLectureOverride,
                    onOpenComments = viewModel::openComments,
                    onPostTeacherComment = viewModel::postTeacherComment,
                    onDeleteComment = viewModel::deleteLectureComment
                )
                AdminTab.CONFIG -> AdminConfigScreen(
                    config = courseConfig,
                    onSaveConfig = viewModel::saveCourseConfig
                )
            }
        }
    }
}
