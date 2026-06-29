package com.example.ui.navigation

sealed class Screen {
    object Login : Screen()
    object Home : Screen()
    data class ChatRoom(val chatId: String) : Screen()
    data class CallRoom(val chatId: String, val isVideo: Boolean, val isIncoming: Boolean = false) : Screen()
}
