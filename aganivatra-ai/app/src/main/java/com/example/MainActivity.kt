package com.example

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.audio.SpeechManager
import com.example.data.model.ConversationEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.UserProfile
import com.example.data.repository.ChatRepository
import com.example.ui.screens.AiModelsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CameraAnalysisScreen
import com.example.ui.screens.ImagesScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveVoiceScreen
import com.example.ui.screens.MainChatScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TermsPrivacyScreen
import com.example.ui.screens.VijraCodeScreen
import com.example.ui.theme.AganivatraTheme
import kotlinx.coroutines.launch

sealed class Screen {
    data object Landing : Screen()
    data object Auth : Screen()
    data class MainChat(val initialPrompt: String? = null) : Screen()
    data object Images : Screen()
    data object Library : Screen()
    data object Projects : Screen()
    data class VijraCode(val code: String? = null, val language: String? = null) : Screen()
    data object AiModels : Screen()
    data object Settings : Screen()
    data object LiveVoice : Screen()
    data object CameraAnalysis : Screen()
    data class Legal(val title: String) : Screen()
}

class MainActivity : ComponentActivity() {
    private lateinit var repository: ChatRepository
    private lateinit var speechManager: SpeechManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = ChatRepository(applicationContext)
        speechManager = SpeechManager(applicationContext)

        enableEdgeToEdge()
        setContent {
            AganivatraTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AganivatraApp(repository = repository, speechManager = speechManager)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechManager.destroy()
    }
}

@Composable
fun AganivatraApp(
    repository: ChatRepository,
    speechManager: SpeechManager
) {
    val scope = rememberCoroutineScope()

    val conversations by repository.conversations.collectAsState(initial = emptyList())
    val projects by repository.projects.collectAsState(initial = emptyList())
    val libraryItems by repository.libraryItems.collectAsState(initial = emptyList())
    val userProfile by repository.userProfile.collectAsState(initial = UserProfile())

    var currentScreen by remember { mutableStateOf<Screen>(Screen.MainChat()) }
    var currentConversationId by remember { mutableStateOf<String?>(null) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var isTemporaryChat by remember { mutableStateOf(false) }
    var selectedModel by remember { mutableStateOf("Aganivatra 3.5 Flash") }
    var isGenerating by remember { mutableStateOf(false) }

    // Resolve current conversation messages
    val activeConvId = currentConversationId ?: conversations.firstOrNull()?.id ?: ""
    val messages by repository.getMessages(activeConvId).collectAsState(initial = emptyList())
    val currentConv = conversations.firstOrNull { it.id == activeConvId }

    // Intercept back presses
    BackHandler(enabled = currentScreen !is Screen.MainChat && currentScreen !is Screen.Landing) {
        currentScreen = Screen.MainChat()
    }

    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            is Screen.Landing -> {
                LandingScreen(
                    onContinueWithGoogle = {
                        isLoggedIn = true
                        currentScreen = Screen.MainChat()
                    },
                    onLoginOrSignUp = {
                        currentScreen = Screen.Auth
                    },
                    onContinueGuest = {
                        isLoggedIn = false
                        currentScreen = Screen.MainChat()
                    },
                    onTermsClick = {
                        currentScreen = Screen.Legal("Terms of Service")
                    },
                    onPrivacyClick = {
                        currentScreen = Screen.Legal("Privacy Policy")
                    }
                )
            }

            is Screen.Auth -> {
                AuthScreen(
                    onBack = { currentScreen = Screen.Landing },
                    onContinueEmail = { email ->
                        repository.updateUserProfile(
                            userProfile.copy(
                                email = email,
                                name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                                avatarInitials = email.take(2).uppercase()
                            )
                        )
                        isLoggedIn = true
                        currentScreen = Screen.MainChat()
                    },
                    onContinueGoogle = {
                        isLoggedIn = true
                        currentScreen = Screen.MainChat()
                    },
                    onTermsClick = {
                        currentScreen = Screen.Legal("Terms of Service")
                    },
                    onPrivacyClick = {
                        currentScreen = Screen.Legal("Privacy Policy")
                    }
                )
            }

            is Screen.MainChat -> {
                MainChatScreen(
                    currentConversation = currentConv,
                    conversations = conversations,
                    messages = messages,
                    isGenerating = isGenerating,
                    onSendMessage = { prompt, bitmap, uri ->
                        scope.launch {
                            isGenerating = true
                            var convId = activeConvId
                            if (convId.isBlank()) {
                                convId = repository.createNewConversation(
                                    title = if (prompt.length > 28) prompt.take(28) + "..." else prompt,
                                    model = selectedModel,
                                    isTemporary = isTemporaryChat
                                )
                                currentConversationId = convId
                            }

                            repository.sendMessage(
                                conversationId = convId,
                                userPrompt = prompt,
                                model = selectedModel,
                                imageBitmap = bitmap,
                                imageUri = uri
                            )
                            isGenerating = false
                        }
                    },
                    onStopGenerating = {
                        isGenerating = false
                    },
                    onSelectConversation = { id ->
                        currentConversationId = id
                    },
                    onDeleteConversation = { id ->
                        scope.launch {
                            repository.deleteConversation(id)
                            if (currentConversationId == id) {
                                currentConversationId = conversations.firstOrNull { it.id != id }?.id
                            }
                        }
                    },
                    onNewChat = {
                        scope.launch {
                            val newId = repository.createNewConversation(
                                title = "New Chat",
                                model = selectedModel,
                                isTemporary = isTemporaryChat
                            )
                            currentConversationId = newId
                        }
                    },
                    onModelChange = { model ->
                        selectedModel = model
                    },
                    onReadAloud = { text ->
                        speechManager.speak(text)
                    },
                    onRegenerate = {
                        val lastUserMsg = messages.lastOrNull { it.role == "user" }
                        if (lastUserMsg != null) {
                            scope.launch {
                                isGenerating = true
                                repository.sendMessage(
                                    conversationId = activeConvId,
                                    userPrompt = lastUserMsg.content,
                                    model = selectedModel
                                )
                                isGenerating = false
                            }
                        }
                    },
                    onRunCodeInVijra = { code, lang ->
                        currentScreen = Screen.VijraCode(code = code, language = lang)
                    },
                    onNavigateImages = { currentScreen = Screen.Images },
                    onNavigateLibrary = { currentScreen = Screen.Library },
                    onNavigateProjects = { currentScreen = Screen.Projects },
                    onNavigateVijraCode = { currentScreen = Screen.VijraCode() },
                    onNavigateModels = { currentScreen = Screen.AiModels },
                    onNavigateSettings = { currentScreen = Screen.Settings },
                    onNavigateLiveVoice = { currentScreen = Screen.LiveVoice },
                    onNavigateCamera = { currentScreen = Screen.CameraAnalysis },
                    onNavigateTerms = { currentScreen = Screen.Legal("Terms of Service") },
                    onNavigatePrivacy = { currentScreen = Screen.Legal("Privacy Policy") },
                    onUpgradePlus = {
                        repository.updateUserProfile(userProfile.copy(plan = "Plus"))
                    },
                    onGoogleSignInSuccess = { name, email, initials ->
                        repository.updateUserProfile(
                            userProfile.copy(name = name, email = email, avatarInitials = initials)
                        )
                        isLoggedIn = true
                    },
                    isLoggedIn = isLoggedIn,
                    userProfile = userProfile,
                    isTemporaryChat = isTemporaryChat,
                    onToggleTemporaryChat = { isTemporaryChat = !isTemporaryChat },
                    initialPrompt = screen.initialPrompt
                )
            }

            is Screen.Images -> {
                val imageItems = libraryItems.filter { it.type == "image" }
                ImagesScreen(
                    libraryImages = imageItems,
                    onBack = { currentScreen = Screen.MainChat() },
                    onGenerateNewImage = { prompt ->
                        currentScreen = Screen.MainChat(initialPrompt = prompt)
                    },
                    onOpenInChat = { prompt ->
                        currentScreen = Screen.MainChat(initialPrompt = prompt)
                    }
                )
            }

            is Screen.Library -> {
                LibraryScreen(
                    libraryItems = libraryItems,
                    onBack = { currentScreen = Screen.MainChat() },
                    onOpenItemInChat = { prompt ->
                        currentScreen = Screen.MainChat(initialPrompt = prompt)
                    }
                )
            }

            is Screen.Projects -> {
                ProjectsScreen(
                    projects = projects,
                    onBack = { currentScreen = Screen.MainChat() },
                    onCreateProject = { title, desc, tag ->
                        scope.launch {
                            repository.insertProject(
                                ProjectEntity(title = title, description = desc, tag = tag)
                            )
                        }
                    },
                    onOpenProjectChat = { proj ->
                        scope.launch {
                            val id = repository.createNewConversation(
                                title = proj.title,
                                projectId = proj.id
                            )
                            currentConversationId = id
                            currentScreen = Screen.MainChat()
                        }
                    }
                )
            }

            is Screen.VijraCode -> {
                VijraCodeScreen(
                    initialCode = screen.code,
                    initialLanguage = screen.language,
                    onBack = { currentScreen = Screen.MainChat() }
                )
            }

            is Screen.AiModels -> {
                AiModelsScreen(
                    currentModel = selectedModel,
                    onModelSelect = { model ->
                        selectedModel = model
                        currentScreen = Screen.MainChat()
                    },
                    onBack = { currentScreen = Screen.MainChat() },
                    onUpgradePlus = {
                        repository.updateUserProfile(userProfile.copy(plan = "Plus"))
                    }
                )
            }

            is Screen.Settings -> {
                SettingsScreen(
                    userProfile = userProfile,
                    onUpdateProfile = { updated ->
                        repository.updateUserProfile(updated)
                    },
                    onBack = { currentScreen = Screen.MainChat() },
                    onClearAllData = {
                        scope.launch {
                            repository.clearAllConversations()
                            currentConversationId = null
                        }
                    },
                    onLogout = {
                        isLoggedIn = false
                        currentScreen = Screen.Landing
                    },
                    onUpgradePlus = {
                        repository.updateUserProfile(userProfile.copy(plan = "Plus"))
                    },
                    onNavigateTerms = { currentScreen = Screen.Legal("Terms of Service") },
                    onNavigatePrivacy = { currentScreen = Screen.Legal("Privacy Policy") }
                )
            }

            is Screen.LiveVoice -> {
                LiveVoiceScreen(
                    onClose = { currentScreen = Screen.MainChat() },
                    onSendTranscriptToChat = { transcript ->
                        currentScreen = Screen.MainChat(initialPrompt = transcript)
                    }
                )
            }

            is Screen.CameraAnalysis -> {
                CameraAnalysisScreen(
                    onBack = { currentScreen = Screen.MainChat() },
                    onAnalyzeImage = { prompt, uri ->
                        currentScreen = Screen.MainChat(initialPrompt = prompt)
                    }
                )
            }

            is Screen.Legal -> {
                TermsPrivacyScreen(
                    title = screen.title,
                    onBack = { currentScreen = Screen.MainChat() }
                )
            }
        }
    }
}
