package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FileAttachmentData(
    val fileName: String,
    val fileSize: String,
    val fileExtension: String,
    val fileType: FileType = FileType.DOCUMENT
)

enum class FileType {
    PDF,
    CODE,
    DOCUMENT,
    SPREADSHEET,
    IMAGE,
    GENERIC
}

@Composable
fun FileAttachmentCard(
    file: FileAttachmentData,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val (icon, badgeColor) = getFileIconAndColor(file.fileExtension, file.fileType)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("file_attachment_${file.fileName.take(8).lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        // Document Icon Box
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = file.fileExtension.uppercase(),
                tint = badgeColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = file.fileName,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = file.fileExtension.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )

                Text(
                    text = "  •  ${file.fileSize}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getFileIconAndColor(extension: String, type: FileType): Pair<ImageVector, Color> {
    val ext = extension.lowercase().trimStart('.')
    return when {
        ext == "pdf" || type == FileType.PDF -> Pair(Icons.Default.PictureAsPdf, Color(0xFFDC2626))
        ext in listOf("kt", "java", "py", "js", "ts", "cpp", "json", "xml", "html", "css") || type == FileType.CODE -> Pair(Icons.Default.Code, Color(0xFF2563EB))
        ext in listOf("xlsx", "xls", "csv") || type == FileType.SPREADSHEET -> Pair(Icons.Default.TableChart, Color(0xFF16A34A))
        ext in listOf("png", "jpg", "jpeg", "webp", "svg") || type == FileType.IMAGE -> Pair(Icons.Default.Image, Color(0xFF7C3AED))
        ext in listOf("doc", "docx", "txt", "md") || type == FileType.DOCUMENT -> Pair(Icons.Default.Description, Color(0xFF0284C7))
        else -> Pair(Icons.Default.InsertDriveFile, Color(0xFF64748B))
    }
}
