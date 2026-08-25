package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val displayName: String,
    val bio: String = "Living the NIXOX life ⚡",
    val avatarIndex: Int = 0,
    val avatarUri: String? = null,
    val isCurrentUser: Boolean = false,
    val isLoggedIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val username: String,
    val displayName: String,
    val bio: String,
    val avatarIndex: Int,
    val isOnline: Boolean = true,
    val statusText: String = "Available",
    val isPinned: Boolean = false,
    val unreadCount: Int = 0,
    val lastMessage: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val isCustom: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationUsername: String,
    val senderUsername: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean,
    val isRead: Boolean = true,
    val messageType: String = "text", // "text", "image", "audio"
    val mediaUrl: String? = null,
    val reaction: String? = null,
    val replyToText: String? = null,
    val audioDurationSeconds: Int = 0
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val displayName: String,
    val avatarIndex: Int,
    val textContent: String,
    val bgGradientIndex: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val isViewed: Boolean = false,
    val isMine: Boolean = false
)
