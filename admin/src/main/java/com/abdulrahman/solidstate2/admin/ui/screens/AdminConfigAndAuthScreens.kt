package com.abdulrahman.solidstate2.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdulrahman.solidstate2.admin.data.AdminCatalog
import com.abdulrahman.solidstate2.admin.data.CourseConfig
import com.abdulrahman.solidstate2.admin.ui.theme.AdminAmber
import com.abdulrahman.solidstate2.admin.ui.theme.AdminBg
import com.abdulrahman.solidstate2.admin.ui.theme.AdminBgDeep
import com.abdulrahman.solidstate2.admin.ui.theme.AdminCyan
import com.abdulrahman.solidstate2.admin.ui.theme.AdminRose
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextMuted
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextPrimary
import com.abdulrahman.solidstate2.admin.ui.theme.AdminViolet

@Composable
fun AdminAuthScreen(
    firebaseReady: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AdminBgDeep, AdminBg)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        AdminCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(AdminCyan.copy(alpha = 0.25f), AdminViolet.copy(alpha = 0.25f))))
                        .border(1.dp, AdminCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "لوحة الأستاذ",
                        tint = AdminCyan,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "تطبيق التحكم والإدارة",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = AdminTextPrimary
                )
                Text(
                    text = "${AdminCatalog.TEACHER_NAME} — إدارة المنصة مباشرةً بدون متصفح أو مفاتيح API",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminTextMuted,
                    textAlign = TextAlign.Center
                )

                if (!firebaseReady) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AdminAmber.copy(alpha = 0.12f))
                            .border(1.dp, AdminAmber.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = AdminAmber, modifier = Modifier.size(20.dp))
                        Text(
                            text = "لربط تطبيق التحكم بـ Firebase لمرة واحدة:\n1. من Firebase Console اختر مشروع solid-state-app.\n2. أضف تطبيق Android باسم الحزمة:\ncom.abdulrahman.solidstate2.admin\n3. نزّل ملف google-services.json وضعه داخل مجلد admin ثم أعد البناء.",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = AdminAmber
                        )
                    }
                }

                Button(
                    onClick = onGoogleSignIn,
                    enabled = firebaseReady,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCyan, contentColor = Color(0xFF04101D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("admin_google_sign_in")
                ) {
                    Text(
                        text = "تسجيل الدخول بحساب Google",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = AdminRose,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "الحساب المصرح له فقط: ${AdminCatalog.ADMIN_EMAIL}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminTextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun AdminConfigScreen(
    config: CourseConfig?,
    onSaveConfig: (
        countdownTitle: String,
        countdownTargetEpochMs: Long,
        bannerCaption: String?,
        bannerImageUrl: String?,
        cloudflareBaseUrl: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf(config?.countdownTitle ?: "الامتحانات النظرية — الفصل الثاني") }
    var targetEpochMs by remember {
        mutableLongStateOf(config?.countdownTargetEpochMs ?: (System.currentTimeMillis() + 18L * 86_400_000L))
    }
    var caption by remember { mutableStateOf(config?.bannerCaption.orEmpty()) }
    var bannerImg by remember { mutableStateOf(config?.bannerImageUrl.orEmpty()) }
    var cfUrl by remember { mutableStateOf(config?.cloudflareBaseUrl.orEmpty()) }

    LaunchedEffect(config) {
        if (config != null) {
            title = config.countdownTitle
            targetEpochMs = config.countdownTargetEpochMs
            caption = config.bannerCaption.orEmpty()
            bannerImg = config.bannerImageUrl.orEmpty()
            cfUrl = config.cloudflareBaseUrl.orEmpty()
        }
    }

    val daysLeft = ((targetEpochMs - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AdminSectionHeader(
            title = "الإعدادات والخبر العاجل",
            subtitle = "يصل الخبر مباشرةً إلى الشريط العلوي (Dynamic Island) في تطبيق الطلاب"
        )

        AdminCard {
            AdminField(value = title, onValueChange = { title = it }, label = "عنوان العد التنازلي")
            Text(
                text = "الأيام المتبقية حالياً: $daysLeft يوم",
                style = MaterialTheme.typography.bodySmall,
                color = AdminCyan
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(7L to "+7 أيام", 14L to "+14 يوم", 30L to "+30 يوم").forEach { (days, label) ->
                    OutlinedButton(
                        onClick = { targetEpochMs = System.currentTimeMillis() + days * 86_400_000L },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, fontSize = 11.5.sp, maxLines = 1)
                    }
                }
            }
        }

        AdminCard {
            AdminField(
                value = caption,
                onValueChange = { caption = it },
                label = "نص الخبر / الإعلان (يظهر في الجزيرة التفاعلية)",
                singleLine = false,
                maxLines = 3
            )
            AdminField(
                value = bannerImg,
                onValueChange = { bannerImg = it },
                label = "رابط صورة البانر https:// (اختياري)"
            )
            AdminField(
                value = cfUrl,
                onValueChange = { cfUrl = it },
                label = "رابط Cloudflare Base URL (اختياري)"
            )
        }

        Button(
            onClick = { onSaveConfig(title, targetEpochMs, caption, bannerImg, cfUrl) },
            enabled = title.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = AdminCyan, contentColor = Color(0xFF04101D)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("admin_save_config_button")
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("حفظ ونشر الإعدادات والخبر", modifier = Modifier.padding(start = 6.dp), fontWeight = FontWeight.Bold)
        }
    }
}
