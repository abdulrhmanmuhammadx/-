package com.abdulrahman.solidstate2.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdulrahman.solidstate2.admin.ui.theme.AdminBorder
import com.abdulrahman.solidstate2.admin.ui.theme.AdminCyan
import com.abdulrahman.solidstate2.admin.ui.theme.AdminSurface
import com.abdulrahman.solidstate2.admin.ui.theme.AdminSurfaceElevated
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextMuted
import com.abdulrahman.solidstate2.admin.ui.theme.AdminTextPrimary

@Composable
fun AdminCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AdminBorder,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(AdminSurfaceElevated.copy(alpha = 0.92f), AdminSurface.copy(alpha = 0.95f))
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
fun AdminBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun AdminField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    placeholder: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = AdminTextMuted.copy(alpha = 0.5f)) } },
        singleLine = singleLine,
        maxLines = maxLines,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AdminCyan,
            unfocusedBorderColor = AdminBorder,
            focusedTextColor = AdminTextPrimary,
            unfocusedTextColor = AdminTextPrimary,
            focusedLabelColor = AdminCyan,
            unfocusedLabelColor = AdminTextMuted,
            cursorColor = AdminCyan,
            focusedContainerColor = Color(0xFF0A1020),
            unfocusedContainerColor = Color(0xFF0A1020)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun AdminSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = AdminTextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminTextMuted
                )
            }
        }
        trailing?.invoke()
    }
}
