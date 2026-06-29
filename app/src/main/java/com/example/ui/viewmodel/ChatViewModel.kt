package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.ChatRepository
import com.example.ui.navigation.Screen
import kotlinx.coroutines.Delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    
    // UI Navigation State
    var currentScreen by mutableStateOf<Screen>(Screen.Home)
        private set

    // Active Chat states
    var activeChatId by mutableStateOf<String?>(null)
        private set

    // Call Simulation States
    var isCallActive by mutableStateOf(false)
        private set
    var isCallConnecting by mutableStateOf(false)
        private set
    var isIncomingCall by mutableStateOf(false)
        private set
    var callDuration by mutableStateOf(0)
        private set
    var isMicMuted by mutableStateOf(false)
    var isVideoMuted by mutableStateOf(false)
    var isSpeakerOn by mutableStateOf(true)
    var callingChatId by mutableStateOf<String?>(null)
        private set
    var callingUserEntity by mutableStateOf<UserEntity?>(null)
        private set
    var callIsVideo by mutableStateOf(false)
        private set

    // Typing Indicators Map (chatId to username who is typing)
    private val _typingIndicators = MutableStateFlow<Map<String, String>>(emptyMap())
    val typingIndicators: StateFlow<Map<String, String>> = _typingIndicators.asStateFlow()

    private var callTimerJob: Job? = null
    private var callSimulationJob: Job? = null

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ChatRepository(db)

        // Seed data in background
        viewModelScope.launch {
            repository.seedDatabase()
        }
    }

    // Exposed Flows from Repository
    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val connectedUsers: StateFlow<List<UserEntity>> = repository.connectedUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedUsers: StateFlow<List<UserEntity>> = repository.blockedUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChats: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeStories: StateFlow<List<StoryEntity>> = repository.activeStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val connectionRequests: StateFlow<List<ConnectionRequestEntity>> = repository.connectionRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Chat Messages State
    private val _activeChatMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChatMessages.asStateFlow()

    private var messageObserverJob: Job? = null

    fun navigateTo(screen: Screen) {
        currentScreen = screen
        if (screen is Screen.ChatRoom) {
            activeChatId = screen.chatId
            observeMessagesForChat(screen.chatId)
        } else if (screen != Screen.Home) {
            activeChatId = null
        }
    }

    private fun observeMessagesForChat(chatId: String) {
        messageObserverJob?.cancel()
        messageObserverJob = viewModelScope.launch {
            repository.getMessagesForChat(chatId).collect { msgs ->
                _activeChatMessages.value = msgs
                // Mark chat as read
                val me = currentUser.value
                if (me != null) {
                    repository.markChatAsRead(chatId, me.id)
                }
            }
        }
    }

    // Messaging Commands
    fun sendMessage(content: String, type: String = "TEXT", mediaUri: String? = null, replyToId: String? = null, replyToText: String? = null) {
        val me = currentUser.value ?: return
        val chatId = activeChatId ?: return

        viewModelScope.launch {
            // Send the user's message
            val sentMessage = repository.sendMessage(
                chatId = chatId,
                sender = me,
                content = content,
                type = type,
                mediaUri = mediaUri,
                replyToId = replyToId,
                replyToText = replyToText
            )

            // Auto AI response or contact response simulation
            if (chatId == "user_nebula" && type == "TEXT") {
                triggerNebulaAiResponse(content)
            } else if (!chatId.startsWith("chat_") && chatId != "user_nebula" && type == "TEXT") {
                // Regular user replies locally
                triggerContactResponseSimulation(chatId, content)
            }
        }
    }

    private fun triggerNebulaAiResponse(userPrompt: String) {
        viewModelScope.launch {
            // Show typing indicator
            _typingIndicators.update { it + ("user_nebula" to "Nebula AI") }
            delay(1500) // Realistic typing delay

            val history = _activeChatMessages.value
            val responseText = GeminiClient.generateNebulaResponse(userPrompt, history)

            // Remove typing indicator
            _typingIndicators.update { it - "user_nebula" }

            val nebula = UserEntity(
                id = "user_nebula",
                username = "nebula_ai",
                displayName = "Nebula AI",
                avatarUrl = "#3F51B5"
            )

            repository.sendMessage(
                chatId = "user_nebula",
                sender = nebula,
                content = responseText
            )
        }
    }

    private fun triggerContactResponseSimulation(chatId: String, userMessage: String) {
        viewModelScope.launch {
            val contact = repository.getChatById(chatId) ?: return@launch
            _typingIndicators.update { it + (chatId to contact.name) }
            delay(2000)
            _typingIndicators.update { it - chatId }

            val replies = listOf(
                "That sounds amazing! 🌟 Let's catch up more during the weekend flight.",
                "Copy that! Signals are slightly degraded out here, but I got the message.",
                "Haha, indeed! Cosmic orbits align perfectly.",
                "Wait, are you sure? Let's check our space map again.",
                "Acknowledged. Initiating stardust warp drive. See you soon!"
            )
            val randomReply = replies.random()

            val responder = UserEntity(
                id = chatId,
                username = contact.name.lowercase().replace(" ", "_"),
                displayName = contact.name,
                avatarUrl = contact.avatarUrl
            )

            repository.sendMessage(
                chatId = chatId,
                sender = responder,
                content = randomReply
            )
        }
    }

    // Story Management
    fun postStory(type: String, content: String, mediaUri: String? = null) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.createStory(
                userId = me.id,
                userName = me.displayName,
                avatarUrl = me.avatarUrl,
                type = type,
                content = content,
                mediaUri = mediaUri
            )
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteStory(storyId)
        }
    }

    // Reaction and Moderation
    fun addReaction(messageId: String, emoji: String) {
        val me = currentUser.value ?: return
        viewModelScope.launch {
            repository.addReaction(messageId, me.id, emoji)
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    // Connection Request Operations
    fun approveRequest(requestId: String) {
        viewModelScope.launch {
            repository.approveConnectionRequest(requestId)
        }
    }

    fun rejectRequest(requestId: String) {
        viewModelScope.launch {
            repository.rejectConnectionRequest(requestId)
        }
    }

    fun blockContact(userId: String) {
        viewModelScope.launch {
            repository.blockUser(userId)
            // Navigate back if we blocked the active chat user
            if (activeChatId == userId) {
                navigateTo(Screen.Home)
            }
        }
    }

    fun unblockContact(userId: String) {
        viewModelScope.launch {
            repository.unblockUser(userId)
        }
    }

    fun removeContact(userId: String) {
        viewModelScope.launch {
            repository.removeConnection(userId)
            if (activeChatId == userId) {
                navigateTo(Screen.Home)
            }
        }
    }

    // Authentication & Profile Switching Simulation
    fun registerNewUser(displayName: String, colorHex: String) {
        viewModelScope.launch {
            val user = repository.createNewUser(displayName, colorHex, isCurrent = true)
            // Refresh DB state
            repository.switchCurrentUser(user.id)
            navigateTo(Screen.Home)
        }
    }

    fun switchActiveProfile(userId: String) {
        viewModelScope.launch {
            repository.switchCurrentUser(userId)
            navigateTo(Screen.Home)
        }
    }

    // CALL SIMULATION LOGIC
    fun initiateCall(chatId: String, isVideo: Boolean) {
        viewModelScope.launch {
            val contact = repository.getChatById(chatId) ?: return@launch
            val contactUser = UserEntity(
                id = chatId,
                username = contact.name.lowercase().replace(" ", "_"),
                displayName = contact.name,
                avatarUrl = contact.avatarUrl
            )

            callingChatId = chatId
            callingUserEntity = contactUser
            callIsVideo = isVideo
            isCallConnecting = true
            isCallActive = false
            isIncomingCall = false
            callDuration = 0
            isMicMuted = false
            isVideoMuted = false

            navigateTo(Screen.CallRoom(chatId, isVideo, isIncoming = false))

            // Start answering simulation after 3 seconds
            callSimulationJob?.cancel()
            callSimulationJob = viewModelScope.launch {
                delay(3000)
                if (isCallConnecting) {
                    acceptCall()
                }
            }
        }
    }

    fun triggerIncomingCallSimulation(chatId: String, isVideo: Boolean) {
        viewModelScope.launch {
            val contact = repository.getChatById(chatId) ?: return@launch
            val contactUser = UserEntity(
                id = chatId,
                username = contact.name.lowercase().replace(" ", "_"),
                displayName = contact.name,
                avatarUrl = contact.avatarUrl
            )

            callingChatId = chatId
            callingUserEntity = contactUser
            callIsVideo = isVideo
            isCallConnecting = true
            isCallActive = false
            isIncomingCall = true
            callDuration = 0
            isMicMuted = false
            isVideoMuted = false

            navigateTo(Screen.CallRoom(chatId, isVideo, isIncoming = true))
        }
    }

    fun acceptCall() {
        isCallConnecting = false
        isCallActive = true
        isIncomingCall = false
        callDuration = 0

        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (isCallActive) {
                delay(1000)
                callDuration++
            }
        }
    }

    fun endCall() {
        val durationText = String.format("%02d:%02d", callDuration / 60, callDuration % 60)
        val typeLabel = if (callIsVideo) "Video Call" else "Voice Call"

        val me = currentUser.value
        val chatId = callingChatId

        callTimerJob?.cancel()
        callSimulationJob?.cancel()

        isCallActive = false
        isCallConnecting = false
        isIncomingCall = false
        callDuration = 0

        viewModelScope.launch {
            if (me != null && chatId != null) {
                // Write a call log message into chat!
                repository.sendMessage(
                    chatId = chatId,
                    sender = me,
                    content = "$typeLabel ended. Duration: $durationText",
                    type = "TEXT"
                )
            }
            
            // Navigate back to Chat Room or Home
            if (chatId != null) {
                navigateTo(Screen.ChatRoom(chatId))
            } else {
                navigateTo(Screen.Home)
            }
            
            callingChatId = null
            callingUserEntity = null
        }
    }

    fun toggleMic() {
        isMicMuted = !isMicMuted
    }

    fun toggleVideo() {
        isVideoMuted = !isVideoMuted
    }

    fun toggleSpeaker() {
        isSpeakerOn = !isSpeakerOn
    }

    override fun onCleared() {
        super.onCleared()
        callTimerJob?.cancel()
        callSimulationJob?.cancel()
        messageObserverJob?.cancel()
    }
}
