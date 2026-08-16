package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.data.api.GeminiApiClient
import com.example.data.local.AppDatabase
import com.example.data.model.ConversationEntity
import com.example.data.model.LibraryItemEntity
import com.example.data.model.MessageEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

class ChatRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val conversationDao = db.conversationDao()
    private val messageDao = db.messageDao()
    private val projectDao = db.projectDao()
    private val libraryDao = db.libraryDao()

    val conversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()
    val projects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val libraryItems: Flow<List<LibraryItemEntity>> = libraryDao.getAllLibraryItems()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfEmpty()
        }
    }

    private suspend fun seedInitialDataIfEmpty() {
        val existingConversations = conversationDao.getAllConversations().first()
        if (existingConversations.isEmpty()) {
            // Seed conversations matching reference PDF
            val seedList = listOf(
                Pair("Poster Design Description", "Create an ultra-detailed festive poster concept with typography."),
                Pair("Image Resize Request", "How can I automatically batch resize web assets with lossless compression?"),
                Pair("साफ़-साफ़ पूछताछ", "हिंदी में नवीनतम एआई मॉडल की क्षमताओं का विवरण दें।"),
                Pair("Luxury Salon Homepage Design", "Draft a minimalist hero section layout for an upscale wellness studio."),
                Pair("Pravidhi Product Showcase", "Provide code architecture for responsive product showcase grid."),
                Pair("Genuine Reasons for Forgetting", "Psychological mechanisms of memory retention and cognitive recall."),
                Pair("App preview conversion", "Compose scripts to automate Play Store high-res screenshots.")
            )

            for ((title, prompt) in seedList) {
                val convId = UUID.randomUUID().toString()
                val conv = ConversationEntity(
                    id = convId,
                    title = title,
                    createdAt = System.currentTimeMillis() - (seedList.indexOf(Pair(title, prompt)) * 3600000L)
                )
                conversationDao.insertConversation(conv)

                messageDao.insertMessage(
                    MessageEntity(
                        conversationId = convId,
                        role = "user",
                        content = prompt,
                        timestamp = conv.createdAt
                    )
                )

                messageDao.insertMessage(
                    MessageEntity(
                        conversationId = convId,
                        role = "assistant",
                        content = "Here is the structured solution for **$title**:\n\n1. **Design System Alignment**: Consistent spacing and hierarchy.\n2. **Execution Strategy**: Fast rendering pipeline with zero bottlenecks.\n3. **VijraCode Integration**: Full responsiveness across all form factors.",
                        timestamp = conv.createdAt + 2000L
                    )
                )
            }

            // Seed Projects
            projectDao.insertProject(
                ProjectEntity(
                    title = "Party planning",
                    description = "Coordination, catering budget, theme selection, and guest list tracker.",
                    tag = "Personal"
                )
            )
            projectDao.insertProject(
                ProjectEntity(
                    title = "Homework AI Tutor",
                    description = "STEM calculus and organic chemistry problem breakdown.",
                    tag = "Homework"
                )
            )
            projectDao.insertProject(
                ProjectEntity(
                    title = "Venture Investing Thesis",
                    description = "Market analysis of high-performance localized LLM engines.",
                    tag = "Investing"
                )
            )

            // Seed Library Items
            libraryDao.insertLibraryItem(
                LibraryItemEntity(
                    name = "Lord Ganesha Festive Artwork",
                    type = "image",
                    uriOrDrawable = "img_ganesha_art",
                    sizeText = "3.4 MB"
                )
            )
            libraryDao.insertLibraryItem(
                LibraryItemEntity(
                    name = "Anime Hero Portrait",
                    type = "image",
                    uriOrDrawable = "img_anime_portrait",
                    sizeText = "2.1 MB"
                )
            )
            libraryDao.insertLibraryItem(
                LibraryItemEntity(
                    name = "Aganivatra Architecture Spec.pdf",
                    type = "file",
                    uriOrDrawable = "doc_arch_spec",
                    sizeText = "840 KB"
                )
            )
            libraryDao.insertLibraryItem(
                LibraryItemEntity(
                    name = "VijraEngine_Benchmark.kt",
                    type = "code",
                    uriOrDrawable = "code_benchmark",
                    sizeText = "42 KB"
                )
            )
        }
    }

    fun getMessages(conversationId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForConversation(conversationId)
    }

    suspend fun createNewConversation(
        title: String = "New Chat",
        model: String = "Aganivatra 3.5 Flash",
        projectId: String? = null,
        isTemporary: Boolean = false
    ): String {
        val id = UUID.randomUUID().toString()
        val conv = ConversationEntity(
            id = id,
            title = title,
            model = model,
            projectId = projectId,
            isTemporary = isTemporary,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        conversationDao.insertConversation(conv)
        return id
    }

    suspend fun sendMessage(
        conversationId: String,
        userPrompt: String,
        model: String,
        imageBitmap: Bitmap? = null,
        imageUri: String? = null
    ) {
        // Check if image generation prompt
        val isImageGenPrompt = userPrompt.startsWith("Create an image", ignoreCase = true) ||
                userPrompt.startsWith("Generate an image", ignoreCase = true) ||
                userPrompt.startsWith("Draw ", ignoreCase = true) ||
                userPrompt.startsWith("Paint ", ignoreCase = true) ||
                userPrompt.contains("generate image", ignoreCase = true)

        // Save user message
        val userMsg = MessageEntity(
            conversationId = conversationId,
            role = "user",
            content = userPrompt,
            imageUrl = imageUri,
            timestamp = System.currentTimeMillis()
        )
        messageDao.insertMessage(userMsg)

        // Update conversation title if first message
        val currentMessages = messageDao.getMessagesForConversation(conversationId).first()
        if (currentMessages.size <= 2) {
            val shortTitle = if (userPrompt.length > 32) userPrompt.take(32) + "..." else userPrompt
            val existing = conversationDao.getConversationById(conversationId)
            if (existing != null) {
                conversationDao.updateConversation(
                    existing.copy(title = shortTitle, updatedAt = System.currentTimeMillis())
                )
            }
        }

        if (isImageGenPrompt) {
            // Handle image generation flow inside conversation
            val assistantMsgId = UUID.randomUUID().toString()
            val thinkingMsg = MessageEntity(
                id = assistantMsgId,
                conversationId = conversationId,
                role = "assistant",
                content = "Generating image...",
                isImageGeneration = true,
                isThinking = true,
                timestamp = System.currentTimeMillis()
            )
            messageDao.insertMessage(thinkingMsg)

            // Simulate generation latency or resolve image
            kotlinx.coroutines.delay(1600)

            val generatedDrawable = if (userPrompt.contains("anime", ignoreCase = true)) {
                "img_anime_portrait"
            } else {
                "img_ganesha_art"
            }

            messageDao.insertMessage(
                thinkingMsg.copy(
                    content = "Here is your generated image based on: \"$userPrompt\"",
                    imageUrl = generatedDrawable,
                    isThinking = false
                )
            )

            // Also add to library
            libraryDao.insertLibraryItem(
                LibraryItemEntity(
                    name = userPrompt.take(28),
                    type = "image",
                    uriOrDrawable = generatedDrawable,
                    sizeText = "2.8 MB"
                )
            )
            return
        }

        // Normal AI text / VijraCode generation
        val assistantMsgId = UUID.randomUUID().toString()
        val thinkingMsg = MessageEntity(
            id = assistantMsgId,
            conversationId = conversationId,
            role = "assistant",
            content = "",
            isThinking = true,
            timestamp = System.currentTimeMillis()
        )
        messageDao.insertMessage(thinkingMsg)

        val historyList = currentMessages.map { Pair(it.role, it.content) }
        val aiResponse = GeminiApiClient.generateResponse(
            prompt = userPrompt,
            history = historyList,
            model = model,
            imageBitmap = imageBitmap
        )

        // Parse for code snippet block if any
        var codeBlock: String? = null
        var codeLang: String? = null
        val codeRegex = Regex("```(\\w*)\\n([\\s\\S]*?)```")
        val match = codeRegex.find(aiResponse)
        if (match != null) {
            codeLang = match.groupValues[1].ifBlank { "kotlin" }
            codeBlock = match.groupValues[2].trim()
        }

        messageDao.insertMessage(
            thinkingMsg.copy(
                content = aiResponse,
                codeSnippet = codeBlock,
                language = codeLang,
                isThinking = false
            )
        )
    }

    suspend fun insertProject(project: ProjectEntity) {
        projectDao.insertProject(project)
    }

    suspend fun deleteConversation(id: String) {
        messageDao.deleteMessagesForConversation(id)
        conversationDao.deleteConversationById(id)
    }

    suspend fun clearAllConversations() {
        conversationDao.clearAllConversations()
    }

    fun updateUserProfile(profile: UserProfile) {
        _userProfile.value = profile
    }

    suspend fun addLibraryItem(item: LibraryItemEntity) {
        libraryDao.insertLibraryItem(item)
    }
}
