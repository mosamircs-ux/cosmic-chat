package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class ChatRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val chatDao = db.chatDao()
    private val messageDao = db.messageDao()
    private val storyDao = db.storyDao()
    private val connectionRequestDao = db.connectionRequestDao()

    val currentUser: Flow<UserEntity?> = userDao.getCurrentUser()
    val connectedUsers: Flow<List<UserEntity>> = userDao.getConnectedUsers()
    val blockedUsers: Flow<List<UserEntity>> = userDao.getBlockedUsers()
    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChats()
    val activeStories: Flow<List<StoryEntity>> = storyDao.getActiveStories()
    val connectionRequests: Flow<List<ConnectionRequestEntity>> = connectionRequestDao.getAllRequests()

    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChat(chatId)
    }

    suspend fun getCurrentUserSuspended(): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getCurrentUserSuspended()
    }

    suspend fun getChatById(chatId: String): ChatEntity? = withContext(Dispatchers.IO) {
        chatDao.getChatByIdSuspended(chatId)
    }

    suspend fun createChat(name: String, isGroup: Boolean, avatarUrl: String): ChatEntity = withContext(Dispatchers.IO) {
        val chat = ChatEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            isGroup = isGroup,
            avatarUrl = avatarUrl,
            lastMessage = "Chat created",
            lastMessageTime = System.currentTimeMillis()
        )
        chatDao.insertChat(chat)
        chat
    }

    suspend fun sendMessage(
        chatId: String,
        sender: UserEntity,
        content: String,
        type: String = "TEXT",
        mediaUri: String? = null,
        replyToId: String? = null,
        replyToText: String? = null
    ): MessageEntity = withContext(Dispatchers.IO) {
        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = sender.id,
            senderName = sender.displayName,
            senderAvatarUrl = sender.avatarUrl,
            type = type,
            content = content,
            mediaUri = mediaUri,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            replyToId = replyToId,
            replyToText = replyToText
        )
        messageDao.insertMessage(message)

        // Update last message in the chat
        val chat = chatDao.getChatByIdSuspended(chatId)
        if (chat != null) {
            val previewText = when (type) {
                "IMAGE" -> "📷 Image"
                "VOICE" -> "🎤 Voice Note"
                "VIDEO" -> "🎥 Video"
                "DOCUMENT" -> "📄 Document"
                else -> content
            }
            chatDao.updateChat(
                chat.copy(
                    lastMessage = "${sender.displayName}: $previewText",
                    lastMessageTime = System.currentTimeMillis()
                )
            )
        }
        message
    }

    suspend fun addReaction(messageId: String, userId: String, emoji: String) = withContext(Dispatchers.IO) {
        val message = messageDao.getMessageById(messageId) ?: return@withContext
        val currentReactions = message.reactions
        val reactionList = if (currentReactions.isEmpty()) {
            mutableListOf()
        } else {
            currentReactions.split(",").toMutableList()
        }

        // Check if user already reacted
        val existingIndex = reactionList.indexOfFirst { it.startsWith("$userId:") }
        if (existingIndex >= 0) {
            val existingReaction = reactionList[existingIndex]
            val existingEmoji = existingReaction.split(":")[1]
            if (existingEmoji == emoji) {
                // Remove if same
                reactionList.removeAt(existingIndex)
            } else {
                // Update if different
                reactionList[existingIndex] = "$userId:$emoji"
            }
        } else {
            reactionList.add("$userId:$emoji")
        }

        messageDao.updateMessageReactions(messageId, reactionList.joinToString(","))
    }

    suspend fun deleteMessage(messageId: String) = withContext(Dispatchers.IO) {
        messageDao.deleteMessageById(messageId)
    }

    suspend fun markChatAsRead(chatId: String, currentUserId: String) = withContext(Dispatchers.IO) {
        messageDao.markChatAsRead(chatId, currentUserId)
    }

    suspend fun createStory(userId: String, userName: String, avatarUrl: String, type: String, content: String, mediaUri: String? = null) = withContext(Dispatchers.IO) {
        val story = StoryEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userName = userName,
            userAvatarUrl = avatarUrl,
            type = type,
            content = content,
            mediaUri = mediaUri,
            timestamp = System.currentTimeMillis()
        )
        storyDao.insertStory(story)
    }

    suspend fun deleteStory(storyId: String) = withContext(Dispatchers.IO) {
        storyDao.deleteStoryById(storyId)
    }

    suspend fun addConnection(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.insertUser(user.copy(isConnected = true, isBlocked = false))
    }

    suspend fun removeConnection(userId: String) = withContext(Dispatchers.IO) {
        val user = userDao.getUserByIdSuspended(userId)
        if (user != null) {
            userDao.insertUser(user.copy(isConnected = false))
            // Optionally delete associated private chat
            val chats = chatDao.getAllChats().firstOrNull() ?: emptyList()
            val chatToDelete = chats.find { !it.isGroup && it.id == userId } // Often we use companion's ID as private chat ID
            if (chatToDelete != null) {
                chatDao.deleteChatById(chatToDelete.id)
            }
        }
    }

    suspend fun blockUser(userId: String) = withContext(Dispatchers.IO) {
        val user = userDao.getUserByIdSuspended(userId)
        if (user != null) {
            userDao.insertUser(user.copy(isBlocked = true, isConnected = false))
        } else {
            // Create user as blocked
            userDao.insertUser(
                UserEntity(
                    id = userId,
                    username = "blocked_user_$userId",
                    displayName = "Blocked User",
                    avatarUrl = "#666666",
                    isBlocked = true,
                    isConnected = false
                )
            )
        }
    }

    suspend fun unblockUser(userId: String) = withContext(Dispatchers.IO) {
        val user = userDao.getUserByIdSuspended(userId)
        if (user != null) {
            userDao.insertUser(user.copy(isBlocked = false, isConnected = true))
        }
    }

    suspend fun approveConnectionRequest(requestId: String) = withContext(Dispatchers.IO) {
        val requests = connectionRequestDao.getAllRequests().firstOrNull() ?: emptyList()
        val request = requests.find { it.id == requestId } ?: return@withContext

        // Create user
        val newUser = UserEntity(
            id = request.senderId,
            username = request.senderName.lowercase().replace(" ", "_"),
            displayName = request.senderName,
            avatarUrl = request.senderAvatarUrl,
            status = "Hey there! I am using Cosmic Chat.",
            isCurrentUser = false,
            isConnected = true,
            isBlocked = false
        )
        userDao.insertUser(newUser)

        // Create Chat
        val chat = ChatEntity(
            id = request.senderId, // Private chat ID is the remote user's ID
            name = request.senderName,
            isGroup = false,
            avatarUrl = request.senderAvatarUrl,
            lastMessage = "Conversation started",
            lastMessageTime = System.currentTimeMillis()
        )
        chatDao.insertChat(chat)

        // Insert first message
        messageDao.insertMessage(
            MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chat.id,
                senderId = request.senderId,
                senderName = request.senderName,
                senderAvatarUrl = request.senderAvatarUrl,
                type = "TEXT",
                content = "Hey! Thanks for connecting. How are things?",
                timestamp = System.currentTimeMillis()
            )
        )

        // Delete request
        connectionRequestDao.deleteRequestById(requestId)
    }

    suspend fun rejectConnectionRequest(requestId: String) = withContext(Dispatchers.IO) {
        connectionRequestDao.deleteRequestById(requestId)
    }

    suspend fun switchCurrentUser(newUserId: String) = withContext(Dispatchers.IO) {
        val current = userDao.getCurrentUserSuspended()
        if (current != null) {
            userDao.insertUser(current.copy(isCurrentUser = false))
        }
        val nextUser = userDao.getUserByIdSuspended(newUserId)
        if (nextUser != null) {
            userDao.insertUser(nextUser.copy(isCurrentUser = true))
        }
    }

    suspend fun createNewUser(displayName: String, avatarUrl: String, isCurrent: Boolean = false): UserEntity = withContext(Dispatchers.IO) {
        val user = UserEntity(
            id = UUID.randomUUID().toString(),
            username = displayName.lowercase().replace(" ", "_"),
            displayName = displayName,
            avatarUrl = avatarUrl,
            isCurrentUser = isCurrent,
            isConnected = !isCurrent
        )
        userDao.insertUser(user)
        user
    }

    suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        val currentUsers = userDao.getCurrentUserSuspended()
        if (currentUsers != null) return@withContext // Already seeded

        // 1. Current User
        val me = UserEntity(
            id = "user_me",
            username = "cosmic_explorer",
            displayName = "Cosmic Explorer",
            avatarUrl = "#64B5F6", // Material Light Blue
            status = "Exploring Kepler-186f 🚀",
            isCurrentUser = true,
            isConnected = false
        )
        userDao.insertUser(me)

        // 2. Connected Contacts
        val luna = UserEntity(
            id = "user_luna",
            username = "luna_star",
            displayName = "Luna Star",
            avatarUrl = "#BA68C8", // Amethyst Purple
            status = "Sipping solar tea 🍵",
            isCurrentUser = false,
            isConnected = true
        )
        val astro = UserEntity(
            id = "user_astro",
            username = "astro_dave",
            displayName = "Astro Dave",
            avatarUrl = "#4DB6AC", // Turquoise Teal
            status = "Fixing the spaceship thruster 🛠️",
            isCurrentUser = false,
            isConnected = true
        )
        val nebula = UserEntity(
            id = "user_nebula",
            username = "nebula_ai",
            displayName = "Nebula AI",
            avatarUrl = "#3F51B5", // Deep indigo
            status = "Online • Synced to Cloud Artificial Intelligence",
            isCurrentUser = false,
            isConnected = true
        )
        val sol = UserEntity(
            id = "user_sol",
            username = "sol_commander",
            displayName = "Commander Sol",
            avatarUrl = "#FFB74D", // Gold Orange
            status = "In a meeting with Starfleet briefing ⚓",
            isCurrentUser = false,
            isConnected = true
        )

        userDao.insertUser(luna)
        userDao.insertUser(astro)
        userDao.insertUser(nebula)
        userDao.insertUser(sol)

        // 3. Message Requests
        val zorblax = ConnectionRequestEntity(
            id = "req_zorblax",
            senderId = "user_zorblax",
            senderName = "Zorblax Prime",
            senderAvatarUrl = "#81C784", // Xenon Green
            content = "Greetings traveler! Trade 40 units of iridium for a hyperdrive manual?",
            timestamp = System.currentTimeMillis() - 3600000
        )
        val traveler = ConnectionRequestEntity(
            id = "req_traveler",
            senderId = "user_traveler",
            senderName = "Kepler Traveler",
            senderAvatarUrl = "#F06292", // Cosmic Pink
            content = "Hello, did you receive my frequency ping from Sector 7?",
            timestamp = System.currentTimeMillis() - 7200000
        )
        connectionRequestDao.insertRequest(zorblax)
        connectionRequestDao.insertRequest(traveler)

        // 4. Initial Chats
        // Luna Chat
        val chatLuna = ChatEntity(
            id = "user_luna",
            name = "Luna Star",
            isGroup = false,
            avatarUrl = "#BA68C8",
            lastMessage = "Luna: Check out my new story!",
            lastMessageTime = System.currentTimeMillis() - 300000
        )
        // Nebula Chat
        val chatNebula = ChatEntity(
            id = "user_nebula",
            name = "Nebula AI",
            isGroup = false,
            avatarUrl = "#3F51B5",
            lastMessage = "Nebula AI: Ask me anything about the universe, or send a voice note!",
            lastMessageTime = System.currentTimeMillis() - 600000
        )
        // Group Chat (Starfleet Crew)
        val chatGroup = ChatEntity(
            id = "chat_starfleet",
            name = "🌌 Kepler Crew",
            isGroup = true,
            avatarUrl = "#FF1744", // Red Planet
            lastMessage = "Astro Dave: I've patched the coolant leak.",
            lastMessageTime = System.currentTimeMillis() - 120000
        )

        chatDao.insertChat(chatLuna)
        chatDao.insertChat(chatNebula)
        chatDao.insertChat(chatGroup)

        // 5. Initial Messages
        // Luna Messages
        messageDao.insertMessage(
            MessageEntity(
                id = "m1",
                chatId = "user_luna",
                senderId = "user_me",
                senderName = me.displayName,
                senderAvatarUrl = me.avatarUrl,
                type = "TEXT",
                content = "Hey Luna! Did you see the meteor shower?",
                timestamp = System.currentTimeMillis() - 1000000
            )
        )
        messageDao.insertMessage(
            MessageEntity(
                id = "m2",
                chatId = "user_luna",
                senderId = "user_luna",
                senderName = "Luna Star",
                senderAvatarUrl = luna.avatarUrl,
                type = "TEXT",
                content = "Oh yes, it was glowing purple! Totally cosmic! ✨",
                timestamp = System.currentTimeMillis() - 800000
            )
        )
        messageDao.insertMessage(
            MessageEntity(
                id = "m3",
                chatId = "user_luna",
                senderId = "user_luna",
                senderName = "Luna Star",
                senderAvatarUrl = luna.avatarUrl,
                type = "IMAGE",
                content = "Spacedust panorama",
                mediaUri = "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?q=80&w=600",
                timestamp = System.currentTimeMillis() - 300000
            )
        )

        // Nebula Messages
        messageDao.insertMessage(
            MessageEntity(
                id = "m4",
                chatId = "user_nebula",
                senderId = "user_nebula",
                senderName = "Nebula AI",
                senderAvatarUrl = nebula.avatarUrl,
                type = "TEXT",
                content = "Hello Explorer! I am Nebula, your cloud-linked cosmic companion. I can process documents, transcribe voice messages, translate space dialects, and answer queries. Talk to me!",
                timestamp = System.currentTimeMillis() - 600000
            )
        )

        // Group Messages
        messageDao.insertMessage(
            MessageEntity(
                id = "mg1",
                chatId = "chat_starfleet",
                senderId = "user_sol",
                senderName = "Commander Sol",
                senderAvatarUrl = sol.avatarUrl,
                type = "TEXT",
                content = "Crew, status report. Are we prepared for the lightspeed jump?",
                timestamp = System.currentTimeMillis() - 500000
            )
        )
        messageDao.insertMessage(
            MessageEntity(
                id = "mg2",
                chatId = "chat_starfleet",
                senderId = "user_me",
                senderName = me.displayName,
                senderAvatarUrl = me.avatarUrl,
                type = "TEXT",
                content = "Navigation vectors aligned to Kepler system.",
                timestamp = System.currentTimeMillis() - 400000
            )
        )
        messageDao.insertMessage(
            MessageEntity(
                id = "mg3",
                chatId = "chat_starfleet",
                senderId = "user_astro",
                senderName = "Astro Dave",
                senderAvatarUrl = astro.avatarUrl,
                type = "TEXT",
                content = "I've patched the coolant leak. Core temperatures are stable. We are green to go!",
                timestamp = System.currentTimeMillis() - 120000
            )
        )

        // 6. Initial Stories
        val storyLuna = StoryEntity(
            id = "story_luna",
            userId = "user_luna",
            userName = "Luna Star",
            userAvatarUrl = luna.avatarUrl,
            type = "IMAGE",
            content = "Floating in the starry pool today!",
            mediaUri = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?q=80&w=600",
            timestamp = System.currentTimeMillis() - 7200000
        )
        val storyDave = StoryEntity(
            id = "story_dave",
            userId = "user_astro",
            userName = "Astro Dave",
            userAvatarUrl = astro.avatarUrl,
            type = "TEXT",
            content = "Lightyears to go before I sleep...",
            timestamp = System.currentTimeMillis() - 14400000
        )
        storyDao.insertStory(storyLuna)
        storyDao.insertStory(storyDave)
    }
}
