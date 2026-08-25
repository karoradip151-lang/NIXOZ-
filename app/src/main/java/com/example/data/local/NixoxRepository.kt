package com.example.data.local

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class NixoxRepository(private val dao: NixoxDao) {

    val loggedInUser: Flow<UserEntity?> = dao.getLoggedInUser()
    val allContacts: Flow<List<ContactEntity>> = dao.getAllContacts()
    val allStories: Flow<List<StoryEntity>> = dao.getAllStories()

    suspend fun getLoggedInUserSync(): UserEntity? {
        return dao.getLoggedInUserSync()
    }

    suspend fun loginOrRegister(username: String, displayName: String, bio: String, avatarIndex: Int): UserEntity {
        val cleanUsername = username.trim().removePrefix("@").lowercase()
        val finalDisplayName = displayName.ifBlank { cleanUsername.replaceFirstChar { it.uppercase() } }
        
        // Log out any other session
        dao.logoutAllUsers()

        val existingUser = dao.getUserByUsername(cleanUsername)
        val user = if (existingUser != null) {
            existingUser.copy(
                displayName = finalDisplayName,
                bio = bio.ifBlank { existingUser.bio },
                avatarIndex = avatarIndex,
                isLoggedIn = true,
                isCurrentUser = true
            )
        } else {
            UserEntity(
                username = cleanUsername,
                displayName = finalDisplayName,
                bio = bio.ifBlank { "Living the NIXOX life ⚡" },
                avatarIndex = avatarIndex,
                isCurrentUser = true,
                isLoggedIn = true
            )
        }

        dao.insertUser(user)
        seedInitialDataIfEmpty()
        return user
    }

    suspend fun logout() {
        dao.logoutAllUsers()
    }

    suspend fun updateUserProfile(user: UserEntity) {
        dao.insertUser(user)
    }

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        avatarIndex: Int,
        avatarUri: String?
    ) {
        val current = dao.getLoggedInUserSync() ?: return
        val updated = current.copy(
            displayName = displayName.ifBlank { current.username },
            bio = bio,
            avatarIndex = avatarIndex,
            avatarUri = avatarUri
        )
        dao.insertUser(updated)
    }

    fun searchContacts(query: String): Flow<List<ContactEntity>> {
        val clean = query.trim().removePrefix("@")
        return dao.searchContacts(clean)
    }

    suspend fun getOrCreateContactByUsername(username: String, suggestedName: String? = null): ContactEntity {
        val cleanUsername = username.trim().removePrefix("@").lowercase()
        var contact = dao.getContact(cleanUsername)
        if (contact == null) {
            val displayName = suggestedName?.ifBlank { null } 
                ?: cleanUsername.replaceFirstChar { it.uppercase() }
            contact = ContactEntity(
                username = cleanUsername,
                displayName = displayName,
                bio = "NIXOX User @$cleanUsername",
                avatarIndex = (cleanUsername.hashCode() and 0x7FFFFFFF) % 8,
                isOnline = true,
                statusText = "Active on NIXOX",
                isPinned = false,
                unreadCount = 0,
                lastMessage = "Started a conversation",
                lastMessageTime = System.currentTimeMillis(),
                isCustom = true
            )
            dao.insertContact(contact)
        }
        return contact
    }

    fun getMessages(conversationUsername: String): Flow<List<MessageEntity>> {
        val clean = conversationUsername.trim().removePrefix("@").lowercase()
        return dao.getMessagesForConversation(clean)
    }

    suspend fun clearUnread(conversationUsername: String) {
        val clean = conversationUsername.trim().removePrefix("@").lowercase()
        dao.clearUnreadCount(clean)
    }

    suspend fun sendMessage(
        conversationUsername: String,
        senderUsername: String,
        text: String,
        isFromMe: Boolean = true,
        messageType: String = "text",
        mediaUrl: String? = null,
        replyToText: String? = null,
        audioDurationSeconds: Int = 0,
        triggerAutoReply: Boolean = true
    ): Long {
        val cleanConv = conversationUsername.trim().removePrefix("@").lowercase()
        val message = MessageEntity(
            conversationUsername = cleanConv,
            senderUsername = senderUsername,
            text = text,
            timestamp = System.currentTimeMillis(),
            isFromMe = isFromMe,
            isRead = isFromMe,
            messageType = messageType,
            mediaUrl = mediaUrl,
            replyToText = replyToText,
            audioDurationSeconds = audioDurationSeconds
        )

        val id = dao.insertMessage(message)
        val preview = if (messageType == "image") "📷 Photo" else if (messageType == "audio") "🎤 Voice Note" else text
        dao.updateContactLastMessage(cleanConv, preview, System.currentTimeMillis())

        if (isFromMe && triggerAutoReply) {
            scheduleSimulatedReply(cleanConv, text)
        }

        return id
    }

    suspend fun addReaction(messageId: Long, reaction: String?) {
        dao.updateReaction(messageId, reaction)
    }

    suspend fun deleteMessage(messageId: Long) {
        dao.deleteMessage(messageId)
    }

    suspend fun clearConversation(conversationUsername: String) {
        val clean = conversationUsername.trim().removePrefix("@").lowercase()
        dao.clearConversation(clean)
        dao.updateContactLastMessage(clean, "No messages yet", System.currentTimeMillis())
    }

    suspend fun createStory(username: String, displayName: String, avatarIndex: Int, text: String, bgIndex: Int) {
        val story = StoryEntity(
            username = username,
            displayName = displayName,
            avatarIndex = avatarIndex,
            textContent = text,
            bgGradientIndex = bgIndex,
            timestamp = System.currentTimeMillis(),
            isViewed = false,
            isMine = true
        )
        dao.insertStory(story)
    }

    suspend fun markStoryViewed(storyId: Long) {
        dao.markStoryViewed(storyId)
    }

    private fun scheduleSimulatedReply(contactUsername: String, userPrompt: String) {
        CoroutineScope(Dispatchers.IO).launch {
            delay(1200 + (Math.random() * 800).toLong())
            val replyText = generateContextualReply(contactUsername, userPrompt)
            val replyMessage = MessageEntity(
                conversationUsername = contactUsername,
                senderUsername = contactUsername,
                text = replyText,
                timestamp = System.currentTimeMillis(),
                isFromMe = false,
                isRead = false,
                messageType = "text"
            )
            dao.insertMessage(replyMessage)
            dao.updateContactLastMessage(contactUsername, replyText, System.currentTimeMillis())
        }
    }

    private fun generateContextualReply(username: String, prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") || lower.contains("kya haal") -> {
                listOf(
                    "Hey there! Great to connect with you on NIXOX! ⚡",
                    "Hey! How's your day going? ✨",
                    "Hello! Loved your NIXOX profile vibes! 🚀"
                ).random()
            }
            lower.contains("nixox") -> {
                "NIXOX is super fast and sleek! Loving this instant direct messaging vibe 🔥"
            }
            lower.contains("kaise ho") || lower.contains("how are you") -> {
                "I'm doing awesome! Exploring new chats on NIXOX. How about you? 😊"
            }
            lower.contains("bye") || lower.contains("good night") -> {
                "Catch you later! Have an amazing time on NIXOX! 🌙"
            }
            lower.contains("photo") || lower.contains("pic") || lower.contains("image") -> {
                "That looks incredible! Awesome vibes 📸✨"
            }
            username.contains("ai") || username.contains("nixox") -> {
                "NIXOX AI Assistant ready! I can help you test username search, direct chats, voice notes, and stories."
            }
            username.contains("cyber") || username.contains("dev") -> {
                "Code compiled, deployed, and running smooth on NIXOX! 💻⚡"
            }
            else -> {
                listOf(
                    "Got it! Thanks for reaching out on NIXOX! 💫",
                    "Sounds awesome! Let's stay connected here ✨",
                    "Super cool! Send more updates whenever you're free 🚀",
                    "Haha 100%! NIXOX direct messaging is so smooth 🔥",
                    "Nice! Let me know what you think of the new story update 🙌"
                ).random()
            }
        }
    }

    suspend fun seedInitialDataIfEmpty() {
        val sampleContacts = listOf(
            ContactEntity(
                username = "nixox_ai",
                displayName = "NIXOX Assistant 🤖",
                bio = "Official NIXOX intelligence & direct bot",
                avatarIndex = 0,
                isOnline = true,
                statusText = "Always Active",
                isPinned = true,
                unreadCount = 1,
                lastMessage = "Welcome to NIXOX! Search any @username to start chatting instantly ⚡",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 2,
                isCustom = false
            ),
            ContactEntity(
                username = "alex_cyber",
                displayName = "Alex Rivera",
                bio = "Cyberpunk developer & UI fanatic ⚡",
                avatarIndex = 1,
                isOnline = true,
                statusText = "Coding NIXOX widgets",
                isPinned = true,
                unreadCount = 0,
                lastMessage = "Bro check out the new dark neon animations in NIXOX!",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 15,
                isCustom = false
            ),
            ContactEntity(
                username = "maya_wave",
                displayName = "Maya Chen",
                bio = "Digital artist & sound designer 🎵",
                avatarIndex = 2,
                isOnline = true,
                statusText = "Listening to Lo-Fi",
                isPinned = false,
                unreadCount = 2,
                lastMessage = "Sent you the audio sample track, listen when you can!",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 45,
                isCustom = false
            ),
            ContactEntity(
                username = "rohit_tech",
                displayName = "Rohit Sharma",
                bio = "Android enthusiast & Tech explorer 🚀",
                avatarIndex = 3,
                isOnline = false,
                statusText = "Last seen 20m ago",
                isPinned = false,
                unreadCount = 0,
                lastMessage = "The username search feature is super handy!",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 120,
                isCustom = false
            ),
            ContactEntity(
                username = "zoya_glitch",
                displayName = "Zoya Knight",
                bio = "Vaporwave aesthetics & photography 📸",
                avatarIndex = 4,
                isOnline = true,
                statusText = "Online",
                isPinned = false,
                unreadCount = 0,
                lastMessage = "Let's post a story today ✨",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 240,
                isCustom = false
            ),
            ContactEntity(
                username = "sarah_sky",
                displayName = "Sarah Miller",
                bio = "Traveler & coffee enthusiast ☕",
                avatarIndex = 5,
                isOnline = false,
                statusText = "Last seen 1h ago",
                isPinned = false,
                unreadCount = 0,
                lastMessage = "Loved the photo from the mountains!",
                lastMessageTime = System.currentTimeMillis() - 1000 * 60 * 360,
                isCustom = false
            )
        )
        dao.insertContacts(sampleContacts)

        // Seed initial sample messages for nixox_ai
        val initialAiMsgs = listOf(
            MessageEntity(
                conversationUsername = "nixox_ai",
                senderUsername = "nixox_ai",
                text = "Welcome to NIXOX! 🚀 Your next-generation instant messaging platform.",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 10,
                isFromMe = false,
                isRead = true
            ),
            MessageEntity(
                conversationUsername = "nixox_ai",
                senderUsername = "nixox_ai",
                text = "⚡ Key features ready for you:\n• Search any username directly & start messaging\n• Persistent Auto-Login across app opens\n• Audio voice notes, media sharing & emoji reactions\n• Instagram-style status stories",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 2,
                isFromMe = false,
                isRead = false
            )
        )
        for (m in initialAiMsgs) {
            dao.insertMessage(m)
        }

        // Seed initial stories
        val sampleStories = listOf(
            StoryEntity(
                username = "alex_cyber",
                displayName = "Alex Rivera",
                avatarIndex = 1,
                textContent = "Night vibes at the cyber lab! Building futuristic UI 🌃⚡",
                bgGradientIndex = 0,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
                isViewed = false,
                isMine = false
            ),
            StoryEntity(
                username = "maya_wave",
                displayName = "Maya Chen",
                avatarIndex = 2,
                textContent = "New music drop coming soon! Synthwave & Chill ✨🎧",
                bgGradientIndex = 1,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
                isViewed = false,
                isMine = false
            ),
            StoryEntity(
                username = "zoya_glitch",
                displayName = "Zoya Knight",
                avatarIndex = 4,
                textContent = "Golden hour vibes 🌅 Captured on 35mm film",
                bgGradientIndex = 2,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 180,
                isViewed = false,
                isMine = false
            )
        )
        dao.insertStories(sampleStories)
    }
}
