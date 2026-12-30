package com.example.ui.screens.social

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MusicTrack
import com.example.data.model.UiState
import com.example.data.repository.ChatMessageItem
import com.example.data.repository.ChatRoomState
import com.example.data.repository.FriendListItem
import com.example.data.repository.FriendRequestItem
import com.example.data.repository.KorakaUserProfile
import com.example.data.repository.MessageTickStatus
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.FriendStreakBadgePill
import com.example.ui.components.KorakaFullBleedHeroHeader
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.viewmodel.AccountUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val OnlineGreen = Color(0xFF22C55E)
private val ReadBlueTick = Color(0xFF34B7F1)

@Composable
fun FriendsHubScreen(
    accountState: AccountUiState,
    friends: List<FriendListItem>,
    onOpenAddFriend: () -> Unit,
    onOpenChat: (FriendListItem) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onCopyIdFeedback: (String) -> Unit,
    ownPhotoUrl: String = "",
    onRetryKorakaId: () -> Unit = {},
    incomingRequests: List<FriendRequestItem> = emptyList(),
    onAcceptRequest: (FriendRequestItem) -> Unit = {},
    onDeclineRequest: (String) -> Unit = {},
    stories: List<KorakaStoryItem> = emptyList(),
    onAddStory: () -> Unit = {},
    onOpenAuthorStories: (String) -> Unit = {},
    friendStreaks: Map<String, Int> = emptyMap(),
    onOpenFriendStreakGuide: (FriendListItem, Int) -> Unit = { _, _ -> },
    pendingStoryUploads: List<PendingStoryUpload> = emptyList(),
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val clipboard = LocalClipboardManager.current
    var pendingDeleteFriend by remember { mutableStateOf<FriendListItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(bottom = 176.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Full-bleed edge-to-edge Hero Header (compact height to eliminate empty space above title)
        item {
            KorakaFullBleedHeroHeader(
                imageRes = R.drawable.img_header_friends,
                eyebrow = "SOCIAL",
                title = strings.friendsTitle,
                subtitle = strings.friendsSubtitle,
                height = 148.dp,
                trailingContent = {
                    IconButton(
                        onClick = onOpenAddFriend,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                            .testTag("friends_add_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = strings.friendsAddBtn,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )
        }

        // Spacious Current User Koraka ID Card
        item {
            val user = accountState.user
            val hasId = accountState.korakaId.isNotBlank()
            Surface(
                color = cs.surfaceVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(0.85.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarWithStatus(
                            photoUrl = ownPhotoUrl.ifBlank { user?.photoUrl?.toString().orEmpty() },
                            name = user?.displayName ?: "K",
                            isOnline = user != null,
                            sizeDp = 48
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.friendsYourIdLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = user?.displayName ?: "Koraka Listener",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (hasId) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(accountState.korakaId))
                                    onCopyIdFeedback("${strings.friendsCopiedId}: ${accountState.korakaId}")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(cs.primaryContainer)
                                    .testTag("copy_koraka_id_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = strings.friendsCopiedId,
                                    tint = cs.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else if (accountState.isKorakaIdLoading) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = cs.primary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onRetryKorakaId,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(cs.surface)
                                    .border(0.8.dp, cs.outlineVariant, CircleShape)
                                    .testTag("retry_koraka_id_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Muat ulang Koraka ID",
                                    tint = cs.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (hasId) {
                            KorakaIdBadge(
                                korakaId = accountState.korakaId,
                                isOwner = accountState.isOwner
                            )
                            Text(
                                text = strings.friendsIdShareHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                        } else if (accountState.isKorakaIdLoading) {
                            Text(
                                text = strings.friendsIdLoading,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = accountState.korakaIdError
                                    ?: strings.friendsIdLoading,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.error,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Instagram / TikTok-style 24h Stories Strip (single self ring + upload progress)
        item {
            KorakaStoriesStrip(
                currentUid = accountState.user?.uid.orEmpty(),
                ownPhotoUrl = ownPhotoUrl.ifBlank { accountState.user?.photoUrl?.toString().orEmpty() },
                ownName = accountState.user?.displayName.orEmpty().ifBlank { "Kamu" },
                stories = stories,
                onAddStory = onAddStory,
                onOpenAuthorStories = onOpenAuthorStories,
                pendingUploads = pendingStoryUploads
            )
        }

        // Incoming Friend Requests (Accept / Decline)
        if (incomingRequests.isNotEmpty()) {
            item {
                Surface(
                    color = cs.primaryContainer.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(0.9.dp, cs.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.friendsRequestsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = cs.primary,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "${incomingRequests.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = cs.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        incomingRequests.forEach { req ->
                            Surface(
                                color = cs.surface.copy(alpha = 0.86f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.7.dp, cs.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatarWithStatus(
                                        photoUrl = req.fromPhotoUrl,
                                        name = req.fromName,
                                        isOnline = false,
                                        sizeDp = 42
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = req.fromName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cs.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (req.fromKorakaId.isNotBlank()) {
                                            KorakaIdBadge(korakaId = req.fromKorakaId, isOwner = false)
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeclineRequest(req.fromUid) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("decline_req_${req.fromKorakaId}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(cs.surfaceVariant)
                                                .border(0.7.dp, cs.outlineVariant, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = strings.friendsDecline,
                                                tint = cs.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onAcceptRequest(req) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("accept_req_${req.fromKorakaId}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(cs.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = strings.friendsAccept,
                                                tint = cs.onPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section Label for Conversations
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (friends.isEmpty()) strings.friendsChatsTitle else "${strings.friendsChatsTitle} (${friends.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Friends & Conversations List (spacious, uncrowded layout)
        if (friends.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(cs.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = strings.friendsEmptyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strings.friendsEmptySub,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            itemsIndexed(friends, key = { i, f -> "fr_${i}_${f.friendUid}" }) { _, friend ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(friend) }
                            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp)
                            .testTag("friend_row_${friend.friendKorakaId}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarWithStatus(
                            photoUrl = friend.friendPhotoUrl,
                            name = friend.friendName,
                            isOnline = friend.isOnline,
                            sizeDp = 52
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = friend.friendName.ifBlank { friend.friendKorakaId },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (friend.friendKorakaId.isNotBlank()) {
                                        KorakaIdBadge(korakaId = friend.friendKorakaId, isOwner = false)
                                    }
                                    val streakDays = friendStreaks[friend.friendUid] ?: 0
                                    FriendStreakBadgePill(
                                        days = streakDays,
                                        showStarterProgress = false,
                                        onClick = { onOpenFriendStreakGuide(friend, streakDays) }
                                    )
                                }
                                if (friend.lastMessageAtMs > 0L) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatTimeHhMm(friend.lastMessageAtMs),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                            val previewText = when {
                                friend.isTypingToMe -> strings.friendsTyping
                                friend.lastMessage.isNotBlank() -> friend.lastMessage
                                friend.isOnline -> strings.friendsOnline
                                else -> strings.friendsOffline
                            }
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (friend.isTypingToMe) cs.primary else cs.onSurfaceVariant,
                                fontWeight = if (friend.isTypingToMe) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (friend.isAddedFriend) {
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { pendingDeleteFriend = friend },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("remove_friend_${friend.friendKorakaId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.friendsRemove,
                                    tint = cs.onSurfaceVariant.copy(alpha = 0.72f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        color = cs.outlineVariant.copy(alpha = 0.45f),
                        thickness = 0.6.dp,
                        modifier = Modifier.padding(start = 84.dp, end = 18.dp)
                    )
                }
            }
        }
    }

    pendingDeleteFriend?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteFriend = null },
            containerColor = cs.surface,
            title = { Text(strings.friendsRemoveTitle, fontWeight = FontWeight.SemiBold) },
            text = {
                Text("${strings.friendsRemoveConfirm} (${target.friendName} · ${target.friendKorakaId})")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveFriend(target.friendUid)
                        pendingDeleteFriend = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = cs.error, contentColor = cs.onError)
                ) {
                    Text(strings.friendsRemove)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteFriend = null }) {
                    Text(strings.actionCancel)
                }
            }
        )
    }
}

@Composable
fun AddFriendScreen(
    currentKorakaId: String,
    searchResults: UiState<List<KorakaUserProfile>>,
    existingFriendUids: Set<String>,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onAddAndChat: (KorakaUserProfile) -> Unit,
    suggestedUsers: List<KorakaUserProfile> = emptyList(),
    onSendFriendRequest: (KorakaUserProfile) -> Unit = onAddAndChat,
    onCopyIdFeedback: (String) -> Unit = {},
    onRefreshSuggestions: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val clipboard = LocalClipboardManager.current
    var query by remember { mutableStateOf("") }
    var sentRequestUids by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(Unit) {
        onRefreshSuggestions()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Modern Floating Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("add_friend_back_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceVariant)
                        .border(0.75.dp, cs.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.actionBack,
                        tint = cs.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.friendsAddTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.friendsFindSub,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        // Shareable Your Koraka ID Highlight Card
        if (currentKorakaId.isNotBlank()) {
            Surface(
                color = cs.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.9.dp, cs.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.friendsYourIdLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            text = currentKorakaId,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                            color = cs.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(currentKorakaId))
                            onCopyIdFeedback("${strings.friendsCopiedId}: $currentKorakaId")
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("add_friend_copy_my_id_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(cs.surface)
                                .border(0.75.dp, cs.outlineVariant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = strings.friendsCopiedId,
                                tint = cs.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Pill Search Field
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    onSearch(it)
                },
                placeholder = {
                    Text(
                        strings.friendsSearchHint,
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.primary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
                            onSearch("")
                        }) {
                            Icon(Icons.Rounded.Clear, contentDescription = strings.actionClear, tint = cs.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cs.surfaceVariant.copy(alpha = 0.85f),
                    unfocusedContainerColor = cs.surfaceVariant.copy(alpha = 0.65f),
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_friend_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Search Prefix Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("KR-DEMO", "KR-1", "KR-").forEach { chip ->
                    Surface(
                        color = cs.surfaceVariant.copy(alpha = 0.7f),
                        shape = CircleShape,
                        border = BorderStroke(0.75.dp, cs.outlineVariant),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                query = chip
                                onSearch(chip)
                            }
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = cs.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Scrollable Results & Discovery Section
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (query.isBlank()) {
                if (suggestedUsers.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.friendsSuggestedTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    itemsIndexed(suggestedUsers, key = { i, p -> "sug_${i}_${p.userId}" }) { _, profile ->
                        RedesignedUserResultCard(
                            profile = profile,
                            alreadyAdded = profile.userId in existingFriendUids,
                            requestSent = profile.userId in sentRequestUids,
                            onPrimaryAction = {
                                if (profile.userId in existingFriendUids) {
                                    onAddAndChat(profile)
                                } else {
                                    sentRequestUids = sentRequestUids + profile.userId
                                    onSendFriendRequest(profile)
                                }
                            },
                            onChatNow = { onAddAndChat(profile) }
                        )
                    }
                } else {
                    item {
                        Surface(
                            color = cs.surfaceVariant.copy(alpha = 0.52f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(0.75.dp, cs.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(cs.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = cs.primary
                                    )
                                }
                                Text(
                                    text = strings.friendsSearchPrompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                when (searchResults) {
                    is UiState.Loading -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = cs.primary, strokeWidth = 2.dp)
                        }
                    }
                    is UiState.Error -> item {
                        ErrorStateBanner(message = searchResults.message, onRetry = { onSearch(query) })
                    }
                    is UiState.Success -> {
                        if (searchResults.data.isEmpty()) {
                            item {
                                Surface(
                                    color = cs.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(0.75.dp, cs.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = strings.friendsSearchEmpty,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurfaceVariant,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(searchResults.data, key = { i, p -> "usr_${i}_${p.userId}" }) { _, profile ->
                                RedesignedUserResultCard(
                                    profile = profile,
                                    alreadyAdded = profile.userId in existingFriendUids,
                                    requestSent = profile.userId in sentRequestUids,
                                    onPrimaryAction = {
                                        if (profile.userId in existingFriendUids) {
                                            onAddAndChat(profile)
                                        } else {
                                            sentRequestUids = sentRequestUids + profile.userId
                                            onSendFriendRequest(profile)
                                        }
                                    },
                                    onChatNow = { onAddAndChat(profile) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RedesignedUserResultCard(
    profile: KorakaUserProfile,
    alreadyAdded: Boolean,
    requestSent: Boolean,
    onPrimaryAction: () -> Unit,
    onChatNow: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = cs.surfaceVariant.copy(alpha = 0.72f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (profile.isOnline) 1.dp else 0.75.dp,
            color = if (profile.isOnline) OnlineGreen.copy(alpha = 0.55f) else cs.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onChatNow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatarWithStatus(
                photoUrl = profile.photoUrl,
                name = profile.displayName,
                isOnline = profile.isOnline,
                sizeDp = 50
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (profile.isOwner) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Owner",
                            tint = cs.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KorakaIdBadge(korakaId = profile.korakaId, isOwner = profile.isOwner)
                    Text(
                        text = if (profile.isOnline) "Online" else "Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (profile.isOnline) OnlineGreen else cs.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onPrimaryAction,
                enabled = !requestSent || alreadyAdded,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        alreadyAdded -> cs.primaryContainer
                        requestSent -> cs.surface
                        else -> cs.primary
                    },
                    contentColor = when {
                        alreadyAdded -> cs.primary
                        requestSent -> cs.onSurfaceVariant
                        else -> cs.onPrimary
                    }
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_user_${profile.korakaId}")
            ) {
                Icon(
                    imageVector = when {
                        alreadyAdded -> Icons.Rounded.ChatBubbleOutline
                        requestSent -> Icons.Rounded.Check
                        else -> Icons.Rounded.PersonAdd
                    },
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        alreadyAdded -> LocalKorakaStrings.current.friendsChatNow
                        requestSent -> LocalKorakaStrings.current.friendsRequested
                        else -> LocalKorakaStrings.current.friendsAddBtn
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ChatConversationScreen(
    currentUid: String,
    friend: FriendListItem,
    room: ChatRoomState?,
    messages: List<ChatMessageItem>,
    currentlyPlayingTrack: MusicTrack?,
    onBack: () -> Unit,
    onSendMessage: (text: String, sharedTrack: MusicTrack?) -> Unit,
    onTypingChange: (Boolean) -> Unit,
    onPlaySharedTrack: (MusicTrack) -> Unit,
    friendStreakDays: Int = 0,
    onOpenFriendStreakGuide: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val listState = rememberLazyListState()
    var messageDraft by remember(friend.friendUid) { mutableStateOf("") }

    val peerIsTyping = room?.typingByUid?.get(friend.friendUid) == true
    val statusText = when {
        peerIsTyping -> strings.friendsTyping
        friend.isOnline -> strings.friendsOnline
        friend.lastActiveAtMs > 0L -> "${strings.friendsLastSeen} ${formatTimeHhMm(friend.lastActiveAtMs)}"
        else -> strings.friendsOffline
    }
    val statusColor = when {
        peerIsTyping -> cs.primary
        friend.isOnline -> OnlineGreen
        else -> cs.onSurfaceVariant
    }

    LaunchedEffect(messageDraft) {
        if (messageDraft.isNotBlank()) {
            onTypingChange(true)
            delay(2200)
            onTypingChange(false)
        } else {
            onTypingChange(false)
        }
    }

    DisposableEffect(friend.chatId) {
        onDispose {
            onTypingChange(false)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Clean iPhone-style top chat bar
        Surface(
            color = cs.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.actionBack, tint = cs.primary)
                }
                UserAvatarWithStatus(
                    photoUrl = friend.friendPhotoUrl,
                    name = friend.friendName,
                    isOnline = friend.isOnline,
                    sizeDp = 40
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = friend.friendName.ifBlank { friend.friendKorakaId },
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (friend.friendKorakaId.isNotBlank()) {
                            KorakaIdBadge(korakaId = friend.friendKorakaId, isOwner = false)
                        }
                        FriendStreakBadgePill(
                            days = friendStreakDays,
                            showStarterProgress = true,
                            onClick = onOpenFriendStreakGuide
                        )
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = if (peerIsTyping || friend.isOnline) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
                if (currentlyPlayingTrack != null) {
                    IconButton(
                        onClick = {
                            val caption = messageDraft.trim().ifBlank { currentlyPlayingTrack.title }
                            onSendMessage(caption, currentlyPlayingTrack)
                            messageDraft = ""
                        },
                        modifier = Modifier.testTag("chat_share_playing_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = strings.friendsSharePlaying,
                            tint = cs.primary
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = cs.outlineVariant, thickness = 0.75.dp)

        // Real-time Messages Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.friendsStartChatHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(messages, key = { i, m -> "msg_${i}_${m.id}" }) { _, msg ->
                    val isMine = msg.senderUid == currentUid
                    ChatMessageBubble(
                        message = msg,
                        isMine = isMine,
                        tapToPlayLabel = strings.friendsTapToPlay,
                        onPlayTrack = {
                            val title = msg.sharedTrackTitle ?: return@ChatMessageBubble
                            onPlaySharedTrack(
                                MusicTrack(
                                    id = msg.sharedTrackId ?: "shared_${msg.id}",
                                    title = title,
                                    artist = msg.sharedTrackArtist.orEmpty(),
                                    artworkUrl = msg.sharedTrackArtworkUrl.orEmpty(),
                                    durationMs = 210_000L
                                )
                            )
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = cs.outlineVariant, thickness = 0.75.dp)

        // Pinned iMessage-inspired Bottom Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cs.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = messageDraft,
                onValueChange = { messageDraft = it },
                placeholder = { Text(strings.friendsMsgPlaceholder, color = cs.onSurfaceVariant) },
                maxLines = 4,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cs.surfaceVariant,
                    unfocusedContainerColor = cs.surfaceVariant,
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_message_input")
            )
            Surface(
                color = if (messageDraft.isNotBlank()) cs.primary else cs.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = messageDraft.isNotBlank()) {
                        val toSend = messageDraft.trim()
                        if (toSend.isNotBlank()) {
                            onSendMessage(toSend, null)
                            messageDraft = ""
                            onTypingChange(false)
                        }
                    }
                    .testTag("chat_send_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = strings.actionShare,
                        tint = if (messageDraft.isNotBlank()) cs.onPrimary else cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessageItem,
    isMine: Boolean,
    tapToPlayLabel: String,
    onPlayTrack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
    }
    val bubbleBg = if (isMine) cs.primary else cs.surfaceVariant
    val textColor = if (isMine) cs.onPrimary else cs.onSurface
    val metaColor = if (isMine) cs.onPrimary.copy(alpha = 0.78f) else cs.onSurfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = bubbleBg,
            shape = bubbleShape,
            border = if (isMine) null else BorderStroke(0.75.dp, cs.outlineVariant),
            modifier = Modifier.widthIn(min = 84.dp, max = 296.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!message.sharedTrackTitle.isNullOrBlank()) {
                    Surface(
                        color = if (isMine) cs.onPrimary.copy(alpha = 0.14f) else cs.background,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onPlayTrack)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = message.sharedTrackArtworkUrl,
                                contentDescription = message.sharedTrackTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(cs.surfaceVariant)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.sharedTrackTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = textColor,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = message.sharedTrackArtist.orEmpty().ifBlank { tapToPlayLabel },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = metaColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = tapToPlayLabel,
                                tint = textColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatTimeHhMm(message.createdAtMs),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp
                        ),
                        color = metaColor
                    )
                    if (isMine) {
                        val tick = message.tickStatus()
                        val (icon, tint) = when (tick) {
                            MessageTickStatus.SENT_OFFLINE -> Icons.Rounded.Done to metaColor
                            MessageTickStatus.DELIVERED_ONLINE -> Icons.Rounded.DoneAll to metaColor
                            MessageTickStatus.READ_BLUE -> Icons.Rounded.DoneAll to ReadBlueTick
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = tick.name,
                            tint = tint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KorakaIdBadge(
    korakaId: String,
    isOwner: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = if (isOwner) cs.primaryContainer else cs.background,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            0.7.dp,
            if (isOwner) cs.primary.copy(alpha = 0.55f) else cs.outlineVariant
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (isOwner) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = korakaId,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = if (isOwner) cs.primary else cs.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun UserAvatarWithStatus(
    photoUrl: String,
    name: String,
    isOnline: Boolean,
    sizeDp: Int
) {
    val cs = MaterialTheme.colorScheme
    Box(modifier = Modifier.size(sizeDp.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(cs.primaryContainer)
                .border(0.8.dp, cs.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (photoUrl.isNotBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = name.take(1).uppercase().ifBlank { "K" },
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
                    .border(2.dp, cs.background, CircleShape)
            )
        }
    }
}

private fun formatTimeHhMm(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMs))
}
