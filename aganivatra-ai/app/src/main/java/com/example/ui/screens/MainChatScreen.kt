package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ConversationEntity
import com.example.data.model.MessageEntity
import com.example.data.model.UserProfile
import com.example.ui.components.AganivatraHeader
import com.example.ui.components.AttachmentSheet
import com.example.ui.components.ChatComposer
import com.example.ui.components.GoogleAccountSheet
import com.example.ui.components.MessageItem
import com.example.ui.components.WelcomeSuggestionsView
import kotlinx.coroutines.launch

@Composable
fun MainChatScreen(
    currentConversation: ConversationEntity?,
    conversations: List<ConversationEntity>,
    messages: List<MessageEntity>,
    isGenerating: Boolean,
    onSendMessage: (prompt: String, bitmap: Bitmap?, uri: String?) -> Unit,
    onStopGenerating: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onNewChat: () -> Unit,
    onModelChange: (String) -> Unit,
    onReadAloud: (String) -> Unit,
    onRegenerate: () -> Unit,
    onRunCodeInVijra: (String, String?) -> Unit,
    onNavigateImages: () -> Unit,
    onNavigateLibrary: () -> Unit,
    onNavigateProjects: () -> Unit,
    onNavigateVijraCode: () -> Unit,
    onNavigateModels: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateLiveVoice: () -> Unit,
    onNavigateCamera: () -> Unit,
    onNavigateTerms: () -> Unit,
    onNavigatePrivacy: () -> Unit,
    onUpgradePlus: () -> Unit,
    onGoogleSignInSuccess: (String, String, String) -> Unit,
    isLoggedIn: Boolean,
    userProfile: UserProfile,
    isTemporaryChat: Boolean = false,
    onToggleTemporaryChat: () -> Unit = {},
    initialPrompt: String? = null,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var composerText by remember { mutableStateOf(initialPrompt ?: "") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedUri by remember { mutableStateOf<String?>(null) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showGoogleAccountSheet by remember { mutableStateOf(false) }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            composerText = initialPrompt
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawerContent(
                conversations = conversations,
                selectedConversationId = currentConversation?.id,
                onSelectConversation = {
                    onSelectConversation(it)
                    scope.launch { drawerState.close() }
                },
                onDeleteConversation = onDeleteConversation,
                onNewChat = {
                    onNewChat()
                    scope.launch { drawerState.close() }
                },
                onNavigateImages = {
                    scope.launch { drawerState.close() }
                    onNavigateImages()
                },
                onNavigateLibrary = {
                    scope.launch { drawerState.close() }
                    onNavigateLibrary()
                },
                onNavigateProjects = {
                    scope.launch { drawerState.close() }
                    onNavigateProjects()
                },
                onNavigateVijraCode = {
                    scope.launch { drawerState.close() }
                    onNavigateVijraCode()
                },
                onNavigateModels = {
                    scope.launch { drawerState.close() }
                    onNavigateModels()
                },
                onNavigateSettings = {
                    scope.launch { drawerState.close() }
                    onNavigateSettings()
                },
                onNavigateTerms = {
                    scope.launch { drawerState.close() }
                    onNavigateTerms()
                },
                onNavigatePrivacy = {
                    scope.launch { drawerState.close() }
                    onNavigatePrivacy()
                },
                onLoginClick = {
                    scope.launch { drawerState.close() }
                    showGoogleAccountSheet = true
                },
                isLoggedIn = isLoggedIn,
                userProfile = userProfile
            )
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .imePadding()
        ) {
            // Top Header
            AganivatraHeader(
                currentModel = currentConversation?.model ?: "Aganivatra 3.5 Flash",
                onModelSelected = onModelChange,
                onMenuClick = { scope.launch { drawerState.open() } },
                onNewChatClick = onNewChat,
                onProfileClick = {
                    if (isLoggedIn) onNavigateSettings() else showGoogleAccountSheet = true
                },
                onUpgradeClick = onUpgradePlus,
                isLoggedIn = isLoggedIn,
                isTemporaryChat = isTemporaryChat,
                onTemporaryChatClick = onToggleTemporaryChat,
                userProfile = userProfile
            )

            // Conversation Body or Welcome State
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty()) {
                    WelcomeSuggestionsView(
                        onSuggestionSelected = { suggestion ->
                            onSendMessage(suggestion, null, null)
                        }
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("chat_messages_list")
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            MessageItem(
                                message = msg,
                                onReadAloud = onReadAloud,
                                onRegenerate = onRegenerate,
                                onRunCodeInVijra = onRunCodeInVijra,
                                onEditPrompt = { edited -> composerText = edited }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }

            // Bottom Composer
            ChatComposer(
                text = composerText,
                onTextChange = { composerText = it },
                onSend = {
                    if (composerText.isNotBlank() || attachedBitmap != null) {
                        val promptToSend = composerText
                        val bmpToSend = attachedBitmap
                        val uriToSend = attachedUri
                        composerText = ""
                        attachedBitmap = null
                        attachedUri = null
                        onSendMessage(promptToSend, bmpToSend, uriToSend)
                    }
                },
                isGenerating = isGenerating,
                onStopGenerating = onStopGenerating,
                onAttachClick = { showAttachmentSheet = true },
                onCameraClick = onNavigateCamera,
                onMicClick = onNavigateLiveVoice,
                onLiveVoiceClick = onNavigateLiveVoice,
                attachedBitmap = attachedBitmap,
                onRemoveAttachment = {
                    attachedBitmap = null
                    attachedUri = null
                }
            )
        }
    }

    // Attachment Modal Sheet
    if (showAttachmentSheet) {
        AttachmentSheet(
            onDismiss = { showAttachmentSheet = false },
            onCameraSelect = onNavigateCamera,
            onImageSelect = {
                // Attach preset sample image
                attachedUri = "img_ganesha_art"
                showAttachmentSheet = false
                composerText = "Analyze this festive visual asset and provide creative styling recommendations."
            },
            onFileSelect = {
                showAttachmentSheet = false
                composerText = "Summarize the key architectural principles in Aganivatra Architecture Spec.pdf"
            },
            onCodeSelect = {
                showAttachmentSheet = false
                composerText = "Generate a high-performance VijraCode™ async worker template in Kotlin."
            }
        )
    }

    // Google Sign-In Sheet
    if (showGoogleAccountSheet) {
        GoogleAccountSheet(
            onDismiss = { showGoogleAccountSheet = false },
            onAccountSelected = { name, email, initials ->
                showGoogleAccountSheet = false
                onGoogleSignInSuccess(name, email, initials)
            }
        )
    }
}
