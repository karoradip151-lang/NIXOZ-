package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ContactEntity
import com.example.ui.components.CallingSheet
import com.example.ui.components.StoryViewerDialog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NixoxCyan
import com.example.ui.theme.NixoxViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.NixoxViewModel

@Composable
fun MainScreen(
    viewModel: NixoxViewModel
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val activeContact by viewModel.activeContact.collectAsStateWithLifecycle()
    val currentMessages by viewModel.currentMessages.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val viewingStory by viewModel.viewingStory.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val isContactTyping by viewModel.isContactTyping.collectAsStateWithLifecycle()

    when (currentScreen) {
        AppScreen.SPLASH -> {
            SplashScreen(
                onAnimationFinish = { viewModel.completeSplash() }
            )
        }

        AppScreen.AUTH -> {
            AuthScreen(
                onLoginSuccess = { username, displayName, bio, avatarIndex ->
                    viewModel.loginOrRegister(username, displayName, bio, avatarIndex)
                }
            )
        }

        AppScreen.CHAT_DETAIL -> {
            activeContact?.let { contact ->
                ChatDetailScreen(
                    contact = contact,
                    messages = currentMessages,
                    isContactTyping = isContactTyping,
                    onBack = { viewModel.closeChat() },
                    onSendMessage = { text, replyTo, type, mediaUrl, duration ->
                        viewModel.sendMessage(text, replyTo, type, mediaUrl, duration)
                    },
                    onSendVoiceNote = { viewModel.sendVoiceNote() },
                    onAddReaction = { id, emoji -> viewModel.addReaction(id, emoji) },
                    onDeleteMessage = { id -> viewModel.deleteMessage(id) },
                    onClearChat = { viewModel.clearActiveChat() },
                    onStartCall = { c, isVideo -> viewModel.startCall(c, isVideo) }
                )
            }
        }

        AppScreen.MAIN -> {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBackground)
                    .statusBarsPadding(),
                bottomBar = {
                    NavigationBar(
                        containerColor = DarkSurface,
                        contentColor = TextPrimary,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("main_bottom_nav")
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { viewModel.selectTab(0) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 0) Icons.Filled.Chat else Icons.Outlined.Chat,
                                    contentDescription = "Chats"
                                )
                            },
                            label = { Text("Chats", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NixoxCyan,
                                selectedTextColor = NixoxCyan,
                                indicatorColor = DarkSurfaceElevated,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )

                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { viewModel.selectTab(1) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 1) Icons.Filled.Search else Icons.Outlined.Search,
                                    contentDescription = "Search"
                                )
                            },
                            label = { Text("Search", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NixoxViolet,
                                selectedTextColor = NixoxViolet,
                                indicatorColor = DarkSurfaceElevated,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )

                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { viewModel.selectTab(2) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 2) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = "Stories"
                                )
                            },
                            label = { Text("Stories", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NixoxCyan,
                                selectedTextColor = NixoxCyan,
                                indicatorColor = DarkSurfaceElevated,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )

                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { viewModel.selectTab(3) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == 3) Icons.Filled.Person else Icons.Outlined.Person,
                                    contentDescription = "Profile"
                                )
                            },
                            label = { Text("Profile", fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NixoxViolet,
                                selectedTextColor = NixoxViolet,
                                indicatorColor = DarkSurfaceElevated,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    when (selectedTab) {
                        0 -> ChatListScreen(
                            currentUser = currentUser,
                            contacts = contacts,
                            stories = stories,
                            onOpenChat = { contact -> viewModel.openChatWithContact(contact) },
                            onOpenSearch = { viewModel.selectTab(1) },
                            onOpenStory = { story -> viewModel.openStory(story) },
                            onAddStory = { viewModel.selectTab(2) }
                        )

                        1 -> SearchScreen(
                            searchQuery = searchQuery,
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            searchResults = searchResults,
                            onSelectContact = { contact -> viewModel.openChatWithContact(contact) },
                            onDirectChatByUsername = { username -> viewModel.openDirectChatByUsername(username) }
                        )

                        2 -> StoriesScreen(
                            currentUser = currentUser,
                            stories = stories,
                            onOpenStory = { story -> viewModel.openStory(story) },
                            onPostStory = { text, bgIndex -> viewModel.postStory(text, bgIndex) }
                        )

                        3 -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            ProfileScreen(
                                user = currentUser,
                                onSaveProfile = { displayName, bio, avatarIndex, avatarUri ->
                                    viewModel.updateProfile(displayName, bio, avatarIndex, avatarUri)
                                },
                                onSavePhotoBitmap = { bitmap ->
                                    viewModel.saveProfilePhoto(context, bitmap)
                                },
                                onSavePhotoUri = { uri ->
                                    viewModel.saveProfilePhotoFromUri(context, uri)
                                },
                                onLogout = { viewModel.logout() }
                            )
                        }
                    }
                }
            }
        }
    }

    // Story Viewer Modal Dialog
    viewingStory?.let { story ->
        StoryViewerDialog(
            story = story,
            onDismiss = { viewModel.closeStory() },
            onSendReply = { replyText -> viewModel.replyToStory(replyText) }
        )
    }

    // Calling Sheet Modal
    activeCall?.let { (contact, isVideo) ->
        CallingSheet(
            contact = contact,
            isVideo = isVideo,
            onDismiss = { viewModel.endCall() }
        )
    }
}
