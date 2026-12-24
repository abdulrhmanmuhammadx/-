package com.abdulrahman.solidstate2.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abdulrahman.solidstate2.admin.data.AdminCatalog
import com.abdulrahman.solidstate2.admin.data.CustomLecture
import com.abdulrahman.solidstate2.admin.data.CustomSubject
import com.abdulrahman.solidstate2.admin.data.LectureComment
import com.abdulrahman.solidstate2.admin.data.LectureOverride
import com.abdulrahman.solidstate2.admin.ui.theme.AdminAmber
import com.abdulrahman.solidstate2.admin.ui.theme.AdminCyan
import com.abdulrahman.solidstate2.admin.ui.theme.AdminEmerald
import com.abdulrahman.solidstate2.admin.ui.theme.AdminRose
import com.abdulrahman.solidstate2.admin.ui.theme.AdminSurface
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextMuted
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextPrimary

@Composable
fun AdminSubjectsScreen(
    subjects: List<CustomSubject>,
    onSaveSubject: (existingId: String?, yearId: String, name: String, teacher: String) -> Unit,
    onDeleteSubject: (String) -> Unit
) {
    var editing by remember { mutableStateOf<CustomSubject?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "المواد والمقررات",
                subtitle = "أضف أو عدّل المواد المضافة في السنوات الأربع",
                trailing = {
                    Button(
                        onClick = {
                            editing = null
                            showDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminCyan, contentColor = Color(0xFF04101D))
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("مادة جديدة")
                    }
                }
            )
        }

        if (subjects.isEmpty()) {
            item {
                AdminCard {
                    Text(
                        text = "لا توجد مواد مضافة بعد (المواد الأساسية تظهر تلقائياً في تطبيق الطالب).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminTextMuted
                    )
                }
            }
        } else {
            items(subjects, key = { it.subjectId.ifBlank { it.id } }) { subj ->
                val yearLabel = AdminCatalog.years.firstOrNull { it.first == subj.yearId }?.second ?: subj.yearId
                AdminCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = subj.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AdminTextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AdminBadge(yearLabel, AdminCyan)
                                Text(
                                    text = subj.teacher,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AdminTextMuted
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                editing = subj
                                showDialog = true
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تعديل المادة", tint = AdminCyan)
                        }
                        IconButton(
                            onClick = { onDeleteSubject(subj.subjectId.ifBlank { subj.id }) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف المادة", tint = AdminRose)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        SubjectEditorDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { yearId, name, teacher ->
                onSaveSubject(editing?.subjectId?.ifBlank { editing?.id }, yearId, name, teacher)
                showDialog = false
            }
        )
    }
}

@Composable
private fun SubjectEditorDialog(
    initial: CustomSubject?,
    onDismiss: () -> Unit,
    onSave: (yearId: String, name: String, teacher: String) -> Unit
) {
    var yearId by remember { mutableStateOf(initial?.yearId ?: "y1") }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var teacher by remember { mutableStateOf(initial?.teacher ?: AdminCatalog.TEACHER_NAME) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminSurface,
        title = { Text(if (initial == null) "إضافة مادة جديدة" else "تعديل المادة", color = AdminTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اختر السنة الدراسية", style = MaterialTheme.typography.labelMedium, color = AdminTextMuted)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AdminCatalog.years.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { (id, label) ->
                                FilterChip(
                                    selected = yearId == id,
                                    onClick = { yearId = id },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
                AdminField(value = name, onValueChange = { name = it }, label = "اسم المادة")
                AdminField(value = teacher, onValueChange = { teacher = it }, label = "اسم المدرس")
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(yearId, name, teacher) },
                enabled = name.isNotBlank()
            ) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun AdminLecturesScreen(
    customSubjects: List<CustomSubject>,
    customLectures: List<CustomLecture>,
    overrides: List<LectureOverride>,
    commentsLectureId: String?,
    lectureComments: List<LectureComment>,
    onSaveCustomLecture: (String?, String, Int, String, String, String?, String?, String?, String?, String?, Boolean) -> Unit,
    onDeleteCustomLecture: (String) -> Unit,
    onSaveOverride: (String, String?, String?, String?, String?, String?, String?, Boolean) -> Unit,
    onOpenComments: (String?) -> Unit,
    onPostTeacherComment: (String, String) -> Unit,
    onDeleteComment: (String, String) -> Unit
) {
    val overrideMap = remember(overrides) { overrides.associateBy { it.lectureId.ifBlank { it.id } } }
    val allSubjects = remember(customSubjects) {
        AdminCatalog.seedSubjects + customSubjects.map { it.subjectId.ifBlank { it.id } to it.name }
    }

    var editingCustom by remember { mutableStateOf<CustomLecture?>(null) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var editingSeedId by remember { mutableStateOf<String?>(null) }
    var editingSeedTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "المحاضرات والتعليقات",
                subtitle = "إدارة الروابط والجودات (720/480/360) والقفل والتعليقات",
                trailing = {
                    Button(
                        onClick = {
                            editingCustom = null
                            showCustomDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminCyan, contentColor = Color(0xFF04101D))
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("محاضرة")
                    }
                }
            )
        }

        item {
            Text(
                text = "المحاضرات الأساسية",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = AdminCyan
            )
        }

        items(AdminCatalog.seedLectures, key = { it.id }) { lec ->
            val ov = overrideMap[lec.id]
            val locked = ov?.lockedByAdmin == true
            AdminCard(borderColor = if (locked) AdminRose.copy(alpha = 0.45f) else Color(0x26FFFFFF)) {
                Text(
                    text = lec.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AdminTextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        AdminBadge(if (locked) "مقفلة" else "متاحة", if (locked) AdminRose else AdminEmerald)
                        Text(
                            text = ov?.durationOverride?.ifBlank { lec.duration } ?: lec.duration,
                            style = MaterialTheme.typography.labelSmall,
                            color = AdminTextMuted
                        )
                    }
                    Row {
                        IconButton(onClick = { onOpenComments(lec.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "التعليقات", tint = AdminAmber)
                        }
                        IconButton(
                            onClick = {
                                editingSeedId = lec.id
                                editingSeedTitle = lec.title
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تعديل الروابط والقفل", tint = AdminCyan)
                        }
                        IconButton(
                            onClick = {
                                onSaveOverride(
                                    lec.id, ov?.videoUrl, ov?.driveUrl720, ov?.driveUrl480,
                                    ov?.driveUrl360, ov?.thumbnailUrl, ov?.durationOverride, !locked
                                )
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (locked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                contentDescription = if (locked) "فتح" else "قفل",
                                tint = if (locked) AdminEmerald else AdminRose
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "المحاضرات المضافة (${customLectures.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = AdminCyan,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (customLectures.isEmpty()) {
            item {
                AdminCard {
                    Text(
                        text = "لا توجد محاضرات مضافة بعد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AdminTextMuted
                    )
                }
            }
        } else {
            items(customLectures, key = { it.lectureId.ifBlank { it.id } }) { lec ->
                val lid = lec.lectureId.ifBlank { lec.id }
                val subjName = allSubjects.firstOrNull { it.first == lec.subjectId }?.second ?: lec.subjectId
                AdminCard(borderColor = if (lec.lockedByAdmin) AdminRose.copy(alpha = 0.45f) else Color(0x26FFFFFF)) {
                    Text(
                        text = "${lec.order}. ${lec.title}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AdminTextPrimary
                    )
                    Text(text = "$subjName • ${lec.duration}", style = MaterialTheme.typography.bodySmall, color = AdminTextMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminBadge(if (lec.lockedByAdmin) "مقفلة" else "متاحة", if (lec.lockedByAdmin) AdminRose else AdminEmerald)
                        Row {
                            IconButton(onClick = { onOpenComments(lid) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "التعليقات", tint = AdminAmber)
                            }
                            IconButton(
                                onClick = {
                                    editingCustom = lec
                                    showCustomDialog = true
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "تعديل", tint = AdminCyan)
                            }
                            IconButton(onClick = { onDeleteCustomLecture(lid) }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = AdminRose)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomDialog) {
        CustomLectureEditorDialog(
            initial = editingCustom,
            subjects = allSubjects,
            onDismiss = { showCustomDialog = false },
            onSave = { subjectId, order, title, duration, dUrl, d720, d480, d360, thumb, locked ->
                onSaveCustomLecture(
                    editingCustom?.lectureId?.ifBlank { editingCustom?.id },
                    subjectId, order, title, duration, dUrl, d720, d480, d360, thumb, locked
                )
                showCustomDialog = false
            }
        )
    }

    editingSeedId?.let { seedId ->
        val ov = overrideMap[seedId]
        SeedOverrideDialog(
            title = editingSeedTitle,
            initial = ov,
            onDismiss = { editingSeedId = null },
            onSave = { vUrl, d720, d480, d360, thumb, duration, locked ->
                onSaveOverride(seedId, vUrl, d720, d480, d360, thumb, duration, locked)
                editingSeedId = null
            }
        )
    }

    commentsLectureId?.let { lid ->
        CommentsModerationDialog(
            lectureId = lid,
            comments = lectureComments,
            onDismiss = { onOpenComments(null) },
            onPostComment = { text -> onPostTeacherComment(lid, text) },
            onDeleteComment = { cid -> onDeleteComment(lid, cid) }
        )
    }
}

@Composable
private fun CustomLectureEditorDialog(
    initial: CustomLecture?,
    subjects: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onSave: (String, Int, String, String, String?, String?, String?, String?, String?, Boolean) -> Unit
) {
    var subjectId by remember { mutableStateOf(initial?.subjectId ?: subjects.firstOrNull()?.first ?: "s_ss2") }
    var orderText by remember { mutableStateOf((initial?.order ?: 1).toString()) }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var duration by remember { mutableStateOf(initial?.duration ?: "30 دقيقة") }
    var driveUrl by remember { mutableStateOf(initial?.driveUrl.orEmpty()) }
    var d720 by remember { mutableStateOf(initial?.driveUrl720.orEmpty()) }
    var d480 by remember { mutableStateOf(initial?.driveUrl480.orEmpty()) }
    var d360 by remember { mutableStateOf(initial?.driveUrl360.orEmpty()) }
    var thumb by remember { mutableStateOf(initial?.thumbnailUrl.orEmpty()) }
    var locked by remember { mutableStateOf(initial?.lockedByAdmin ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminSurface,
        title = { Text(if (initial == null) "إضافة محاضرة" else "تعديل المحاضرة", color = AdminTextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjects.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { (id, name) ->
                            FilterChip(
                                selected = subjectId == id,
                                onClick = { subjectId = id },
                                label = { Text(name, maxLines = 1) }
                            )
                        }
                    }
                }
                AdminField(value = title, onValueChange = { title = it }, label = "عنوان المحاضرة")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminField(value = orderText, onValueChange = { orderText = it.filter(Char::isDigit) }, label = "الترتيب", modifier = Modifier.weight(0.4f))
                    AdminField(value = duration, onValueChange = { duration = it }, label = "المدة", modifier = Modifier.weight(0.6f))
                }
                AdminField(value = driveUrl, onValueChange = { driveUrl = it }, label = "رابط الفيديو الرئيسي (اختياري)")
                AdminField(value = d720, onValueChange = { d720 = it }, label = "رابط 720p (اختياري)")
                AdminField(value = d480, onValueChange = { d480 = it }, label = "رابط 480p (اختياري)")
                AdminField(value = d360, onValueChange = { d360 = it }, label = "رابط 360p (اختياري)")
                AdminField(value = thumb, onValueChange = { thumb = it }, label = "رابط الصورة المصغرة https://")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("قفل المحاضرة مؤقتاً", color = AdminTextPrimary)
                    Switch(checked = locked, onCheckedChange = { locked = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(subjectId, orderText.toIntOrNull() ?: 1, title, duration, driveUrl, d720, d480, d360, thumb, locked)
                },
                enabled = title.isNotBlank()
            ) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun SeedOverrideDialog(
    title: String,
    initial: LectureOverride?,
    onDismiss: () -> Unit,
    onSave: (String?, String?, String?, String?, String?, String?, Boolean) -> Unit
) {
    var videoUrl by remember { mutableStateOf(initial?.videoUrl.orEmpty()) }
    var d720 by remember { mutableStateOf(initial?.driveUrl720.orEmpty()) }
    var d480 by remember { mutableStateOf(initial?.driveUrl480.orEmpty()) }
    var d360 by remember { mutableStateOf(initial?.driveUrl360.orEmpty()) }
    var thumb by remember { mutableStateOf(initial?.thumbnailUrl.orEmpty()) }
    var duration by remember { mutableStateOf(initial?.durationOverride.orEmpty()) }
    var locked by remember { mutableStateOf(initial?.lockedByAdmin ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminSurface,
        title = { Text(title, color = AdminTextPrimary, style = MaterialTheme.typography.titleSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminField(value = duration, onValueChange = { duration = it }, label = "تعديل المدة (اختياري)")
                AdminField(value = videoUrl, onValueChange = { videoUrl = it }, label = "رابط الفيديو الرئيسي")
                AdminField(value = d720, onValueChange = { d720 = it }, label = "رابط 720p")
                AdminField(value = d480, onValueChange = { d480 = it }, label = "رابط 480p")
                AdminField(value = d360, onValueChange = { d360 = it }, label = "رابط 360p")
                AdminField(value = thumb, onValueChange = { thumb = it }, label = "رابط الصورة المصغرة https://")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("قفل المحاضرة", color = AdminTextPrimary)
                    Switch(checked = locked, onCheckedChange = { locked = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(videoUrl, d720, d480, d360, thumb, duration, locked) }) {
                Text("حفظ التحديث")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun CommentsModerationDialog(
    lectureId: String,
    comments: List<LectureComment>,
    onDismiss: () -> Unit,
    onPostComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminSurface,
        title = { Text("تعليقات المحاضرة ($lectureId)", color = AdminTextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (comments.isEmpty()) {
                    Text("لا توجد تعليقات بعد.", color = AdminTextMuted)
                } else {
                    comments.forEach { c ->
                        AdminCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (c.authorIsTeacher) "${c.authorName} (الأستاذ)" else c.authorName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (c.authorIsTeacher) AdminCyan else AdminTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteComment(c.id) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف التعليق", tint = AdminRose)
                                }
                            }
                            Text(c.text, style = MaterialTheme.typography.bodySmall, color = AdminTextPrimary)
                        }
                    }
                }
                AdminField(value = draft, onValueChange = { draft = it }, label = "إضافة رد الأستاذ...")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val t = draft.trim()
                    if (t.isNotEmpty()) {
                        onPostComment(t)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank()
            ) { Text("إرسال رد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}
