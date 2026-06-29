package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Fully enable edge-to-edge transparent drawingsafe overlays
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentScreen = viewModel.currentScreen
                val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
                val connectedUsers by viewModel.connectedUsers.collectAsStateWithLifecycle()
                val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
                val chats by viewModel.allChats.collectAsStateWithLifecycle()
                val stories by viewModel.activeStories.collectAsStateWithLifecycle()
                val requests by viewModel.connectionRequests.collectAsStateWithLifecycle()
                val messages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
                val typingIndicators by viewModel.typingIndicators.collectAsStateWithLifecycle()

                // Trigger a simulated incoming call after 30 seconds for a highly interactive testing experience!
                LaunchedEffect(Unit) {
                    delay(30000)
                    if (viewModel.currentScreen == Screen.Home && chats.any { it.id == "user_luna" }) {
                        Toast.makeText(this@MainActivity, "Luna Star is calling via Kepler telemetry!", Toast.LENGTH_LONG).show()
                        viewModel.triggerIncomingCallSimulation("user_luna", isVideo = true)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                        when (screen) {
                            is Screen.Home -> {
                                if (currentUser == null) {
                                    // If no user is loaded yet, show the login/auth terminal
                                    LoginScreen(
                                        currentUser = null,
                                        allUsers = connectedUsers,
                                        onSwitchUser = { id -> viewModel.switchActiveProfile(id) },
                                        onRegisterUser = { name, color -> viewModel.registerNewUser(name, color) }
                                    )
                                } else {
                                    HomeScreen(
                                        currentUser = currentUser,
                                        chats = chats,
                                        stories = stories,
                                        requests = requests,
                                        blockedUsers = blockedUsers,
                                        typingIndicators = typingIndicators,
                                        onSelectChat = { id -> viewModel.navigateTo(Screen.ChatRoom(id)) },
                                        onCreateChat = { name, isGroup, avatar -> viewModel.registerNewUser(name, avatar) }, // Simple proxy
                                        onPostStory = { type, content, uri -> viewModel.postStory(type, content, uri) },
                                        onApproveRequest = { id -> viewModel.approveRequest(id) },
                                        onRejectRequest = { id -> viewModel.rejectRequest(id) },
                                        onUnblockUser = { id -> viewModel.unblockContact(id) },
                                        onBlockUser = { id -> viewModel.blockContact(id) },
                                        onRemoveContact = { id -> viewModel.removeContact(id) },
                                        onLogout = { viewModel.navigateTo(Screen.Login) },
                                        onStartCallSimulation = { chatId, isVideo -> viewModel.initiateCall(chatId, isVideo) }
                                    )
                                }
                            }

                            is Screen.Login -> {
                                LoginScreen(
                                    currentUser = currentUser,
                                    allUsers = connectedUsers,
                                    onSwitchUser = { id -> viewModel.switchActiveProfile(id) },
                                    onRegisterUser = { name, color -> viewModel.registerNewUser(name, color) }
                                )
                            }

                            is Screen.ChatRoom -> {
                                val activeChat = chats.find { it.id == screen.chatId }
                                if (activeChat != null) {
                                    ChatDetailScreen(
                                        chat = activeChat,
                                        messages = messages,
                                        currentUser = currentUser,
                                        isTyping = typingIndicators.containsKey(screen.chatId),
                                        onSendMessage = { content, type, uri, repId, repTxt ->
                                            viewModel.sendMessage(content, type, uri, repId, repTxt)
                                        },
                                        onDeleteMessage = { id -> viewModel.deleteMessage(id) },
                                        onAddReaction = { id, emoji -> viewModel.addReaction(id, emoji) },
                                        onBlockUser = { id -> viewModel.blockContact(id) },
                                        onRemoveContact = { id -> viewModel.removeContact(id) },
                                        onStartCall = { isVideo -> viewModel.initiateCall(screen.chatId, isVideo) },
                                        onBack = { viewModel.navigateTo(Screen.Home) }
                                    )
                                } else {
                                    viewModel.navigateTo(Screen.Home)
                                }
                            }

                            is Screen.CallRoom -> {
                                CallScreen(
                                    user = viewModel.callingUserEntity,
                                    isVideo = viewModel.callIsVideo,
                                    isIncoming = viewModel.isIncomingCall,
                                    isConnecting = viewModel.isCallConnecting,
                                    isCallActive = viewModel.isCallActive,
                                    duration = viewModel.callDuration,
                                    isMicMuted = viewModel.isMicMuted,
                                    isVideoMuted = viewModel.isVideoMuted,
                                    isSpeakerOn = viewModel.isSpeakerOn,
                                    onAcceptCall = { viewModel.acceptCall() },
                                    onEndCall = { viewModel.endCall() },
                                    onToggleMic = { viewModel.toggleMic() },
                                    onToggleVideo = { viewModel.toggleVideo() },
                                    onToggleSpeaker = { viewModel.toggleSpeaker() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
