package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String, // Can be a profile picture URL, a local asset identifier, or an avatar color
    val status: String = "Online",
    val isCurrentUser: Boolean = false,
    val isConnected: Boolean = true, // Whether they are in "Connected Users"
    val isBlocked: Boolean = false // Block feature
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isGroup: Boolean,
    val avatarUrl: String,
    val lastMessage: String = "",
    val lastMessageTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_members", primaryKeys = ["chatId", "userId"])
data class ChatMemberEntity(
    val chatId: String,
    val userId: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatarUrl: String,
    val type: String, // "TEXT", "IMAGE", "VOICE", "VIDEO", "DOCUMENT"
    val content: String,
    val mediaUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val replyToId: String? = null,
    val replyToText: String? = null,
    val reactions: String = "" // Formatted as "userId:emoji,userId2:emoji"
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userAvatarUrl: String,
    val type: String, // "TEXT", "IMAGE", "VIDEO"
    val content: String,
    val mediaUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val expiresAt: Long = timestamp + (24 * 60 * 60 * 1000) // 24-hour expiration
)

@Entity(tableName = "connection_requests")
data class ConnectionRequestEntity(
    @PrimaryKey val id: String,
    val senderId: String,
    val senderName: String,
    val senderAvatarUrl: String,
    val content: String = "wants to start a conversation with you",
    val timestamp: Long = System.currentTimeMillis()
)
