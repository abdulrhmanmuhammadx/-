package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.StudentNote
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.BlochWaveGlyph
import com.example.ui.components.GlassCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotesScreen(
    notes: List<StudentNote>,
    onAddNote: (title: String, body: String) -> Unit,
    onDeleteNote: (noteId: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ملاحظاتي الدراسية",
                    style = MaterialTheme.typography.titleMedium,
                    color = AuroraCyanLight
                )
                BlochWaveGlyph(modifier = Modifier.size(width = 76.dp, height = 28.dp))
            }
            Text(
                text = "احفظ القوانين والأسئلة المهمة للرجوع إليها بسرعة قبل الامتحان",
                style = MaterialTheme.typography.bodySmall,
                color = AuroraTextMuted
            )
        }

        StaggeredEntrance(index = 0) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("عنوان الملاحظة", style = MaterialTheme.typography.labelSmall) },
                    placeholder = { Text("مثال: ماغنتون بور أو تردد لارمور", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = AuroraCyanBorder,
                        focusedTextColor = AuroraTextPrimary,
                        unfocusedTextColor = AuroraTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(4000) },
                    label = { Text("القانون أو الملخص", style = MaterialTheme.typography.labelSmall) },
                    placeholder = { Text("اكتب القانون أو الفكرة هنا...", style = MaterialTheme.typography.bodySmall) },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AuroraCyan,
                        unfocusedBorderColor = AuroraCyanBorder,
                        focusedTextColor = AuroraTextPrimary,
                        unfocusedTextColor = AuroraTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_body_input")
                )

                AccentGradientButton(
                    onClick = {
                        onAddNote(title.trim(), body.trim())
                        if (title.isNotBlank() || body.isNotBlank()) {
                            title = ""
                            body = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_note_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ الملاحظة", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
        }

        if (notes.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = AuroraCyan.copy(alpha = 0.6f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "لا توجد ملاحظات محفوظة بعد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            notes.forEachIndexed { idx, note ->
                StaggeredEntrance(index = 1 + idx) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_card_${note.id}")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(22.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(AuroraCyan)
                                )
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AuroraTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier.testTag("delete_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "حذف الملاحظة",
                                        tint = AuroraRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (note.body.isNotBlank()) {
                                Text(
                                    text = note.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AuroraTextMuted
                                )
                            }
                            val dateText = note.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "الآن"
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraCyan.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}
