package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MessageEntity

@Composable
fun MessageItem(
    message: MessageEntity,
    onReadAloud: (String) -> Unit,
    onRegenerate: () -> Unit,
    onRunCodeInVijra: (String, String?) -> Unit,
    onEditPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    if (isUser) {
        // User Message - Right Aligned
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End) {
                // Attached File if user sent document or file
                if (!message.attachmentName.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .widthIn(max = 280.dp)
                    ) {
                        FileAttachmentCard(
                            file = FileAttachmentData(
                                fileName = message.attachmentName,
                                fileSize = message.attachmentSize ?: "1.2 MB",
                                fileExtension = message.attachmentExt ?: "pdf"
                            ),
                            onClick = {
                                Toast.makeText(context, "Opening ${message.attachmentName}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                // Attached Image if user sent image
                if (!message.imageUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .size(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        val drawableRes = when (message.imageUrl) {
                            "img_ganesha_art" -> R.drawable.img_ganesha_art
                            "img_anime_portrait" -> R.drawable.img_anime_portrait
                            else -> R.drawable.ic_aganivatra_logo
                        }
                        Image(
                            painter = painterResource(id = drawableRes),
                            contentDescription = "User Attachment",
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 280.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp))
                        .background(Color(0xFFE0EDFF))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("user_message_bubble")
                ) {
                    Text(
                        text = message.content,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A),
                        lineHeight = 21.sp
                    )
                }
            }
        }
    } else {
        // Assistant Message - Left Aligned
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_aganivatra_logo),
                    contentDescription = "Aganivatra AI Avatar",
                    modifier = Modifier.size(20.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (message.isThinking) {
                    // Polished Thinking State
                    ThinkingIndicator()
                } else {
                    // Generated Image Mode
                    if (message.isImageGeneration && !message.imageUrl.isNullOrBlank()) {
                        ImageGenerationCard(
                            prompt = message.content,
                            drawableName = message.imageUrl,
                            onSave = { Toast.makeText(context, "Saved to your Library", Toast.LENGTH_SHORT).show() },
                            onShare = { shareImage(context, message.content) },
                            onRegenerate = onRegenerate,
                            onEditPrompt = { onEditPrompt(message.content) }
                        )
                    } else {
                        // File Attachment if any
                        if (!message.attachmentName.isNullOrBlank()) {
                            FileAttachmentCard(
                                file = FileAttachmentData(
                                    fileName = message.attachmentName,
                                    fileSize = message.attachmentSize ?: "1.2 MB",
                                    fileExtension = message.attachmentExt ?: "pdf"
                                ),
                                onClick = {
                                    Toast.makeText(context, "Opening ${message.attachmentName}", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        // Markdown content parsing (paragraphs, code blocks)
                        MessageContentRenderer(
                            content = message.content,
                            onRunCodeInVijra = onRunCodeInVijra
                        )

                        // Action Buttons Bar
                        Row(
                            modifier = Modifier
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(message.content))
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("copy_response_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy text",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            IconButton(
                                onClick = { onReadAloud(message.content) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("read_aloud_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Read aloud",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            IconButton(
                                onClick = onRegenerate,
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("regenerate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Regenerate",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, message.content)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share AI Response"))
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("share_response_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThinkingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking_dots")
    val dot1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Thinking",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF00D2FF).copy(alpha = dot1))
        )
        Spacer(modifier = Modifier.width(3.dp))
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF00D2FF).copy(alpha = dot2))
        )
        Spacer(modifier = Modifier.width(3.dp))
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF00D2FF).copy(alpha = dot3))
        )
    }
}

@Composable
fun ImageGenerationCard(
    prompt: String,
    drawableName: String,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onRegenerate: () -> Unit,
    onEditPrompt: () -> Unit
) {
    val drawableRes = when (drawableName) {
        "img_anime_portrait" -> R.drawable.img_anime_portrait
        else -> R.drawable.img_ganesha_art
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = prompt,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = prompt,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Card Action Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onSave, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = "Save", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onRegenerate, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Regenerate", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onEditPrompt() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Edit Prompt", fontSize = 12.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun MessageContentRenderer(
    content: String,
    onRunCodeInVijra: (String, String?) -> Unit
) {
    val codeBlockRegex = Regex("```(\\w*)\\n([\\s\\S]*?)```")
    var lastIndex = 0
    val matches = codeBlockRegex.findAll(content)

    for (match in matches) {
        val beforeCode = content.substring(lastIndex, match.range.first).trim()
        if (beforeCode.isNotBlank()) {
            Text(
                text = beforeCode,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        val lang = match.groupValues[1]
        val codeText = match.groupValues[2]

        CodeBlockView(
            code = codeText,
            language = lang,
            onRunInVijraCode = { onRunCodeInVijra(codeText, lang) },
            modifier = Modifier.padding(vertical = 4.dp)
        )

        lastIndex = match.range.last + 1
    }

    if (lastIndex < content.length) {
        val remaining = content.substring(lastIndex).trim()
        if (remaining.isNotBlank()) {
            Text(
                text = remaining,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun shareImage(context: Context, caption: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Generated with Aganivatra AI: $caption")
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Generated Image"))
}
