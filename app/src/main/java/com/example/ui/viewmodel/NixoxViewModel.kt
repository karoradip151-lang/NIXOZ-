package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ContactEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NixoxRepository
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    AUTH,
    MAIN,
    CHAT_DETAIL
}

class NixoxViewModel(private val repository: NixoxRepository) : ViewModel() {

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Chats, 1: Search, 2: Stories, 3: Profile
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = repository.loggedInUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val contacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StoryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Chat
    private val _activeContact = MutableStateFlow<ContactEntity?>(null)
    val activeContact: StateFlow<ContactEntity?> = _activeContact.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMessages: StateFlow<List<MessageEntity>> = _activeContact
        .flatMapLatest { contact ->
            if (contact != null) {
                repository.getMessages(contact.username)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<ContactEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.allContacts else repository.searchContacts(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Story viewer dialog
    private val _viewingStory = MutableStateFlow<StoryEntity?>(null)
    val viewingStory: StateFlow<StoryEntity?> = _viewingStory.asStateFlow()

    // Call sheet
    private val _activeCall = MutableStateFlow<Pair<ContactEntity, Boolean>?>(null) // contact, isVideo
    val activeCall: StateFlow<Pair<ContactEntity, Boolean>?> = _activeCall.asStateFlow()

    // Contact typing status simulation
    private val _isContactTyping = MutableStateFlow(false)
    val isContactTyping: StateFlow<Boolean> = _isContactTyping.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val user = repository.getLoggedInUserSync()
            if (user != null && user.isLoggedIn) {
                repository.seedInitialDataIfEmpty()
                _currentScreen.value = AppScreen.MAIN
            } else {
                _currentScreen.value = AppScreen.SPLASH
            }
        }
    }

    fun completeSplash() {
        viewModelScope.launch {
            val user = repository.getLoggedInUserSync()
            if (user != null && user.isLoggedIn) {
                _currentScreen.value = AppScreen.MAIN
            } else {
                _currentScreen.value = AppScreen.AUTH
            }
        }
    }

    fun loginOrRegister(username: String, displayName: String, bio: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.loginOrRegister(username, displayName, bio, avatarIndex)
            _currentScreen.value = AppScreen.MAIN
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _activeContact.value = null
            _currentScreen.value = AppScreen.AUTH
        }
    }

    fun updateProfile(displayName: String, bio: String, avatarIndex: Int, avatarUri: String?) {
        viewModelScope.launch {
            repository.updateProfile(displayName, bio, avatarIndex, avatarUri)
        }
    }

    fun saveProfilePhoto(context: android.content.Context, bitmap: android.graphics.Bitmap) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val user = currentUser.value ?: return@launch
                val filename = "avatar_${user.username}_${System.currentTimeMillis()}.jpg"
                val file = java.io.File(context.filesDir, filename)
                java.io.FileOutputStream(file).use { out ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                }
                val fileUri = file.absolutePath
                repository.updateProfile(
                    displayName = user.displayName,
                    bio = user.bio,
                    avatarIndex = user.avatarIndex,
                    avatarUri = fileUri
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun saveProfilePhotoFromUri(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val user = currentUser.value ?: return@launch
                val filename = "avatar_gallery_${user.username}_${System.currentTimeMillis()}.jpg"
                val file = java.io.File(context.filesDir, filename)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    java.io.FileOutputStream(file).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                val fileUri = file.absolutePath
                repository.updateProfile(
                    displayName = user.displayName,
                    bio = user.bio,
                    avatarIndex = user.avatarIndex,
                    avatarUri = fileUri
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openChatWithContact(contact: ContactEntity) {
        viewModelScope.launch {
            _activeContact.value = contact
            repository.clearUnread(contact.username)
            _currentScreen.value = AppScreen.CHAT_DETAIL
        }
    }

    fun openDirectChatByUsername(username: String) {
        viewModelScope.launch {
            val clean = username.trim().removePrefix("@")
            val contact = repository.getOrCreateContactByUsername(clean)
            _activeContact.value = contact
            repository.clearUnread(contact.username)
            _currentScreen.value = AppScreen.CHAT_DETAIL
        }
    }

    fun closeChat() {
        _activeContact.value = null
        _currentScreen.value = AppScreen.MAIN
    }

    fun sendMessage(
        text: String,
        replyTo: String? = null,
        messageType: String = "text",
        mediaUrl: String? = null,
        audioDuration: Int = 0
    ) {
        val contact = _activeContact.value ?: return
        val user = currentUser.value
        val myUsername = user?.username ?: "me"

        viewModelScope.launch {
            repository.sendMessage(
                conversationUsername = contact.username,
                senderUsername = myUsername,
                text = text,
                isFromMe = true,
                messageType = messageType,
                mediaUrl = mediaUrl,
                replyToText = replyTo,
                audioDurationSeconds = audioDuration,
                triggerAutoReply = true
            )

            // Simulate temporary typing indicator for contact response
            _isContactTyping.value = true
            kotlinx.coroutines.delay(1800)
            _isContactTyping.value = false
        }
    }

    fun sendVoiceNote() {
        val seconds = (4..22).random()
        sendMessage(
            text = "Voice message ($seconds sec)",
            messageType = "audio",
            audioDuration = seconds
        )
    }

    fun addReaction(messageId: Long, emoji: String) {
        viewModelScope.launch {
            repository.addReaction(messageId, emoji)
        }
    }

    fun deleteMessage(messageId: Long) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun clearActiveChat() {
        val contact = _activeContact.value ?: return
        viewModelScope.launch {
            repository.clearConversation(contact.username)
        }
    }

    fun openStory(story: StoryEntity) {
        _viewingStory.value = story
        viewModelScope.launch {
            repository.markStoryViewed(story.id)
        }
    }

    fun closeStory() {
        _viewingStory.value = null
    }

    fun replyToStory(text: String) {
        val story = _viewingStory.value ?: return
        viewModelScope.launch {
            val contact = repository.getOrCreateContactByUsername(story.username, story.displayName)
            val myUsername = currentUser.value?.username ?: "me"
            repository.sendMessage(
                conversationUsername = contact.username,
                senderUsername = myUsername,
                text = "Replied to story: $text",
                isFromMe = true,
                replyToText = story.textContent
            )
        }
    }

    fun postStory(textContent: String, bgIndex: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.createStory(
                username = user.username,
                displayName = user.displayName,
                avatarIndex = user.avatarIndex,
                text = textContent,
                bgIndex = bgIndex
            )
        }
    }

    fun startCall(contact: ContactEntity, isVideo: Boolean) {
        _activeCall.value = Pair(contact, isVideo)
    }

    fun endCall() {
        _activeCall.value = null
    }
}
