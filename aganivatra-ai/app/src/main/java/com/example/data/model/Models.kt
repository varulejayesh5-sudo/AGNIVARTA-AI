package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val model: String = "Aganivatra 3.5 Flash",
    val projectId: String? = null,
    val isTemporary: Boolean = false,
    val isPinned: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val codeSnippet: String? = null,
    val language: String? = null,
    val imageUrl: String? = null,
    val isImageGeneration: Boolean = false,
    val isThinking: Boolean = false,
    val attachmentName: String? = null,
    val attachmentSize: String? = null,
    val attachmentExt: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val tag: String = "General",
    val memoryMode: String = "Default", // "Default" | "Project-only"
    val createdAt: Long = System.currentTimeMillis(),
    val isShared: Boolean = false
)

@Entity(tableName = "library_items")
data class LibraryItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: String, // "image" | "file" | "code"
    val uriOrDrawable: String,
    val sizeText: String = "1.2 MB",
    val timestamp: Long = System.currentTimeMillis()
)

data class UserProfile(
    val name: String = "Darshan Mali",
    val username: String = "dmali451807",
    val email: String = "dmali451807@gmail.com",
    val avatarInitials: String = "DM",
    val plan: String = "Plus", // "Free", "Go", "Plus"
    val memoryEnabled: Boolean = true,
    val fastAnswers: Boolean = true,
    val baseStyleTone: String = "Default (Concise & Helpful)",
    val customInstructions: String = "Prioritize clean modular code and direct answers.",
    val nickname: String = "Darshan",
    val occupation: String = "Software Engineer",
    val voiceName: String = "Spruce",
    val voiceModel: String = "Live",
    val voiceLanguage: String = "Auto-detect"
)

data class AiModelInfo(
    val id: String,
    val name: String,
    val tag: String,
    val description: String,
    val iconName: String,
    val isPro: Boolean = false
)
