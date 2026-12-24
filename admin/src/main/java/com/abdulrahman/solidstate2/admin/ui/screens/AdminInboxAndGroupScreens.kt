package com.abdulrahman.solidstate2.admin.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdulrahman.solidstate2.admin.data.DirectMessage
import com.abdulrahman.solidstate2.admin.data.GroupMessage
import com.abdulrahman.solidstate2.admin.data.TeacherThread
import com.abdulrahman.solidstate2.admin.ui.theme.AdminAmber
import com.abdulrahman.solidstate2.admin.ui.theme.AdminCyan
import com.abdulrahman.solidstate2.admin.ui.theme.AdminEmerald
import com.abdulrahman.solidstate2.admin.ui.theme.AdminRose
import com.abdulrahman.solidstate2.admin.ui.theme.AdminSurfaceElevated
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextMuted
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextPrimary

@Composable
fun AdminInboxScreen(
    threads: List<TeacherThread>,
    selectedThread: TeacherThread?,
    messages: List<DirectMessage>,
    onSelectThread: (TeacherThread?) -> Unit,
    onSendReply: (TeacherThread, String) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onDeleteThread: (String) -> Unit
) {
    if (selectedThread != null) {
        BackHandler { onSelectThread(null) }
        var replyDraft by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { onSelectThread(null) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع للمحادثات",
                            tint = AdminCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedThread.studentName.ifBlank { "طالب" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AdminTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "محادثة خاصة مباشرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminTextMuted
                        )
                    }
                    IconButton(
                        onClick = { onDeleteThread(selectedThread.studentId) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "حذف المحادثة",
                            tint = AdminRose
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val bg = if (msg.isTeacher) AdminCyan.copy(alpha = 0.16f) else AdminSurfaceElevated
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isTeacher) Arrangement.Start else Arrangement.End
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(bg)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (msg.isTeacher) "الأستاذ" else msg.senderName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (msg.isTeacher) AdminCyan else AdminAmber
                                )
                                IconButton(
                                    onClick = { onDeleteMessage(selectedThread.studentId, msg.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "حذف الرسالة",
                                        tint = AdminRose.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                color = AdminTextPrimary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminField(
                    value = replyDraft,
                    onValueChange = { replyDraft = it },
                    label = "رد الأستاذ...",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_direct_reply_input")
                )
                Button(
                    onClick = {
                        val txt = replyDraft.trim()
                        if (txt.isNotEmpty()) {
                            onSendReply(selectedThread, txt)
                            replyDraft = ""
                        }
                    },
                    enabled = replyDraft.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminCyan, contentColor = Color(0xFF04101D)),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("admin_direct_reply_send"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال الرد")
                }
            }
        }
        return
    }

    var onlyUnread by remember { mutableStateOf(false) }
    val filtered = remember(threads, onlyUnread) {
        if (onlyUnread) threads.filter { it.hasUnreadForTeacher } else threads
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "رسائل الطلاب الخاصة",
                subtitle = "${threads.count { it.hasUnreadForTeacher }} محادثة بانتظار الرد"
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !onlyUnread,
                    onClick = { onlyUnread = false },
                    label = { Text("الكل (${threads.size})") }
                )
                FilterChip(
                    selected = onlyUnread,
                    onClick = { onlyUnread = true },
                    label = { Text("بانتظار الرد") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                AdminCard {
                    Text(
                        text = if (onlyUnread) "لا توجد رسائل غير مقروءة." else "لا توجد محادثات طلاب بعد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminTextMuted
                    )
                }
            }
        } else {
            items(filtered, key = { it.studentId }) { thread ->
                AdminCard(
                    borderColor = if (thread.hasUnreadForTeacher) AdminAmber.copy(alpha = 0.6f) else Color(0x26FFFFFF),
                    modifier = Modifier.clickable { onSelectThread(thread) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (thread.hasUnreadForTeacher) {
                                Icon(
                                    imageVector = Icons.Rounded.MarkChatUnread,
                                    contentDescription = "غير مقروءة",
                                    tint = AdminAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = thread.studentName.ifBlank { "طالب" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (thread.hasUnreadForTeacher) {
                            AdminBadge("جديد", AdminAmber)
                        }
                    }
                    Text(
                        text = thread.lastMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = AdminTextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AdminGroupChatScreen(
    messages: List<GroupMessage>,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AdminSectionHeader(
            title = "المحادثة الجماعية",
            subtitle = "الرسائل التي ترسلها تظهر للجميع بشارة الأستاذ"
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    AdminCard {
                        Text(
                            text = "لا توجد رسائل جماعية بعد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AdminTextMuted
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    AdminCard(
                        borderColor = if (msg.isTeacher) AdminCyan.copy(alpha = 0.5f) else Color(0x22FFFFFF),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (msg.isTeacher) AdminCyan else AdminTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (msg.isTeacher) {
                                    AdminBadge("الأستاذ", AdminEmerald)
                                }
                            }
                            IconButton(
                                onClick = { onDeleteMessage(msg.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "حذف الرسالة",
                                    tint = AdminRose
                                )
                            }
                        }
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AdminTextPrimary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminField(
                value = draft,
                onValueChange = { draft = it },
                label = "اكتب إعلاناً أو رسالة للطلاب...",
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_group_input")
            )
            Button(
                onClick = {
                    val txt = draft.trim()
                    if (txt.isNotEmpty()) {
                        onSendMessage(txt)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AdminCyan, contentColor = Color(0xFF04101D)),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("admin_group_send"),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال")
            }
        }
    }
}
