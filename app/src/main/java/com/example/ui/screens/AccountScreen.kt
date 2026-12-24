package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CourseSeedData
import com.example.data.LectureProgress
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HexagonalLatticeWatermark
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorderHi
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraSurface
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary

@Composable
fun AccountScreen(
    displayName: String,
    email: String?,
    remotePhotoUrl: String?,
    localAvatarUri: String?,
    progressList: List<LectureProgress>,
    onPickAvatarUri: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onPickAvatarUri(uri.toString())
        }
    }

    val completedCount = progressList.count { it.completed }
    val quizzesDoneCount = progressList.count { it.bestScore > 0 }
    val animCompleted by animateIntAsState(
        targetValue = completedCount,
        animationSpec = tween(700),
        label = "count_completed"
    )
    val animQuizzes by animateIntAsState(
        targetValue = quizzesDoneCount,
        animationSpec = tween(700),
        label = "count_quizzes"
    )
    val avatarModel = localAvatarUri?.takeIf { it.isNotBlank() } ?: remotePhotoUrl?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StaggeredEntrance(index = 0) {
        GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = AuroraCyan) {
            HexagonalLatticeWatermark(
                modifier = Modifier
                    .size(116.dp)
                    .align(Alignment.TopStart)
                    .graphicsLayer {
                        translationX = (-16).dp.toPx()
                        translationY = (-16).dp.toPx()
                    }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .testTag("avatar_upload_container")
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.5.dp, AuroraCyanBorderHi, RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarModel != null) {
                            AsyncImage(
                                model = avatarModel,
                                contentDescription = "صورة الطالب",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "صورة الطالب",
                                tint = AuroraCyanLight,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(AuroraSurface)
                            .border(1.dp, AuroraCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "تغيير الصورة الشخصية",
                            tint = AuroraCyanLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = displayName.ifBlank { "طالب" },
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    if (!email.isNullOrBlank()) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = AuroraTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                GlassButton(
                    onClick = onSignOut,
                    borderColor = AuroraRose.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = AuroraRose, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل الخروج", style = MaterialTheme.typography.labelLarge, color = AuroraRose)
                }
            }
        }
        }

        // Progress Statistics
        StaggeredEntrance(index = 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(modifier = Modifier.weight(1f), glowColor = AuroraCyan) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = animCompleted.toString(),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = AuroraCyanLight
                    )
                    Text(
                        text = "محاضرات مكتملة",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTextMuted
                    )
                }
            }

            GlassCard(modifier = Modifier.weight(1f), glowColor = AuroraEmerald) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = animQuizzes.toString(),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = AuroraEmerald
                    )
                    Text(
                        text = "اختبارات منجزة",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTextMuted
                    )
                }
            }
        }
        }

        // Minimal Contact Card
        StaggeredEntrance(index = 2) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "الدعم والتواصل",
                        style = MaterialTheme.typography.titleSmall,
                        color = AuroraCyanLight
                    )
                    Text(
                        text = "واتساب: ${CourseSeedData.WHATSAPP_DISPLAY}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTextMuted
                    )
                }
                GlassButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(CourseSeedData.WHATSAPP_URL)))
                        }
                    },
                    borderColor = AuroraEmerald.copy(alpha = 0.45f),
                    modifier = Modifier.testTag("account_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = AuroraEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تواصل واتساب", style = MaterialTheme.typography.labelMedium, color = AuroraEmerald)
                }
            }
        }
        }
    }
}
