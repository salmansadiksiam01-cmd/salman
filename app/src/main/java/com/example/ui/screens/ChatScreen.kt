package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.ChatRoom
import com.example.data.ClubConstants
import com.example.data.ClubSettings
import com.example.data.MemberProfile
import com.example.data.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTime
import com.example.ui.theme.MonoFont
import com.example.ui.theme.SpiGold
import com.example.ui.theme.SpiMintDeep
import com.example.ui.theme.SpiNavy
import com.example.ui.theme.SpiNavyDeep
import com.example.ui.theme.StatusWarnBg
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    me: MemberProfile,
    settings: ClubSettings,
    members: List<MemberProfile>,
    rooms: List<ChatRoom>,
    selectedRoom: ChatRoom?,
    messagesState: UiState<List<ChatMessage>>,
    onSelectRoom: (ChatRoom?) -> Unit,
    onOpenDm: (MemberProfile) -> Unit,
    onSendMessage: (text: String, code: String, replySender: String, replyText: String) -> Unit,
    onToggleReaction: (ChatMessage, String) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onReportMessage: (ChatMessage) -> Unit,
) {
    val activeRoom = remember(selectedRoom, rooms) {
        if (selectedRoom == null) null
        else rooms.firstOrNull { it.id == selectedRoom.id } ?: selectedRoom
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                RoomListPane(
                    me = me,
                    members = members,
                    rooms = rooms,
                    selectedRoomId = activeRoom?.id,
                    onSelectRoom = onSelectRoom,
                    onOpenDm = onOpenDm,
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight(),
                )
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (activeRoom != null) {
                        ChatThreadPane(
                            me = me,
                            settings = settings,
                            room = activeRoom,
                            messagesState = messagesState,
                            showBackButton = false,
                            onBack = { onSelectRoom(null) },
                            onSendMessage = onSendMessage,
                            onToggleReaction = onToggleReaction,
                            onDeleteMessage = onDeleteMessage,
                            onReportMessage = onReportMessage,
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                        ) {
                            EmptyStateCard(
                                icon = Icons.Rounded.Forum,
                                title = "Select a channel or DM",
                                subtitle = "Pick any club channel on the left or tap a member to start a real-time conversation.",
                            )
                        }
                    }
                }
            }
        } else {
            if (activeRoom != null) {
                BackHandler { onSelectRoom(null) }
                ChatThreadPane(
                    me = me,
                    settings = settings,
                    room = activeRoom,
                    messagesState = messagesState,
                    showBackButton = true,
                    onBack = { onSelectRoom(null) },
                    onSendMessage = onSendMessage,
                    onToggleReaction = onToggleReaction,
                    onDeleteMessage = onDeleteMessage,
                    onReportMessage = onReportMessage,
                )
            } else {
                RoomListPane(
                    me = me,
                    members = members,
                    rooms = rooms,
                    selectedRoomId = null,
                    onSelectRoom = onSelectRoom,
                    onOpenDm = onOpenDm,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun RoomListPane(
    me: MemberProfile,
    members: List<MemberProfile>,
    rooms: List<ChatRoom>,
    selectedRoomId: String?,
    onSelectRoom: (ChatRoom) -> Unit,
    onOpenDm: (MemberProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePeers = remember(members, me.uid) {
        members.filter { it.activeMember && it.uid != me.uid }
    }
    val channelRooms = remember(rooms) {
        rooms.filter { it.type != "dm" }.sortedBy {
            when (it.roomScope) {
                "announcements" -> 0
                "general" -> 1
                "exec" -> 2
                "course" -> 3
                else -> 4
            }
        }
    }
    val dmRooms = remember(rooms) {
        rooms.filter { it.type == "dm" }
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 12.dp),
        modifier = modifier.background(MaterialTheme.colorScheme.background),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Real-Time Chat", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Channels & direct messages synced live",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (activePeers.isNotEmpty()) {
            item {
                Text(
                    text = "START A DIRECT MESSAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    activePeers.take(20).forEach { peer ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenDm(peer) }
                                .padding(vertical = 4.dp)
                                .testTag("chat_peer_${peer.memberId}"),
                        ) {
                            Box {
                                MemberAvatar(
                                    name = peer.name,
                                    photoUrl = peer.photoUrl,
                                    size = 48.dp,
                                    ringColor = if (peer.superAdmin) SpiGold else null,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = peer.name.substringBefore(" "),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
        }

        item {
            Text(
                text = "CLUB CHANNELS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        if (channelRooms.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    EmptyStateCard(
                        icon = Icons.Rounded.ChatBubbleOutline,
                        title = "Channels syncing",
                        subtitle = "Club rooms will appear here momentarily.",
                    )
                }
            }
        } else {
            items(channelRooms, key = { it.id }) { room ->
                RoomRowItem(
                    room = room,
                    isSelected = room.id == selectedRoomId,
                    onClick = { onSelectRoom(room) },
                )
            }
        }

        if (dmRooms.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "DIRECT MESSAGES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            items(dmRooms, key = { it.id }) { room ->
                RoomRowItem(
                    room = room,
                    isSelected = room.id == selectedRoomId,
                    onClick = { onSelectRoom(room) },
                )
            }
        }
    }
}

@Composable
private fun RoomRowItem(
    room: ChatRoom,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val (icon, tint) = when (room.roomScope) {
        "announcements" -> Icons.Rounded.Campaign to Color(0xFFD97706)
        "exec" -> Icons.Rounded.AdminPanelSettings to SpiMintDeep
        "course" -> Icons.Rounded.School to Color(0xFF2563EB)
        "dm" -> Icons.Rounded.ChatBubbleOutline to SpiNavy
        else -> Icons.Rounded.Forum to SpiNavy
    }
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        Color.Transparent
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .testTag("chat_room_${room.id}"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = room.name.ifBlank { "Channel" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (room.adminsOnly) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Admins only post",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
                val timeLabel = formatTime(room.lastMessageAt)
                if (timeLabel.isNotBlank()) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (room.lastMessage.isNotBlank()) {
                    val prefix = if (room.lastSenderName.isNotBlank()) "${room.lastSenderName.substringBefore(" ")}: " else ""
                    prefix + room.lastMessage
                } else {
                    "No messages yet. Say hello!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatThreadPane(
    me: MemberProfile,
    settings: ClubSettings,
    room: ChatRoom,
    messagesState: UiState<List<ChatMessage>>,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onSendMessage: (text: String, code: String, replySender: String, replyText: String) -> Unit,
    onToggleReaction: (ChatMessage, String) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onReportMessage: (ChatMessage) -> Unit,
) {
    var draft by remember(room.id) { mutableStateOf("") }
    var codeDraft by remember(room.id) { mutableStateOf("") }
    var showCodeInput by remember(room.id) { mutableStateOf(false) }
    var showSearch by remember(room.id) { mutableStateOf(false) }
    var searchQuery by remember(room.id) { mutableStateOf("") }
    var replyingTo by remember(room.id) { mutableStateOf<ChatMessage?>(null) }
    var selectedMessage by remember { mutableStateOf<ChatMessage?>(null) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val filteredMessages = remember(messages, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) messages
        else messages.filter {
            it.text.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.senderName.lowercase().contains(q)
        }
    }

    val isAtBottom by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total == 0 || lastVisible >= total - 2
        }
    }

    LaunchedEffect(messages.size, room.id) {
        if (messages.isNotEmpty() && searchQuery.isBlank()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val readOnly = (room.adminsOnly && !me.admin) || (!settings.chatEnabled && !me.admin)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding(),
    ) {
        // Thread Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to rooms")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.name.ifBlank { "Conversation" },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = when {
                                !settings.chatEnabled -> "Chat paused by admin"
                                room.adminsOnly -> "Announcements • Admins post, everyone reads"
                                room.type == "dm" -> "Direct message"
                                else -> "${messages.size} messages • Real-time sync"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) searchQuery = ""
                        },
                        modifier = Modifier.testTag("chat_search_toggle"),
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Rounded.Clear else Icons.Rounded.Search,
                            contentDescription = "Search messages",
                        )
                    }
                }
                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search messages or code...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                            .testTag("chat_search_input"),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        // Messages Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.ChatBubbleOutline,
                            title = "Could not load messages",
                            subtitle = messagesState.message,
                        )
                    }
                }
                is UiState.Success -> {
                    if (filteredMessages.isEmpty()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(20.dp)) {
                            EmptyStateCard(
                                icon = Icons.Rounded.Forum,
                                title = if (searchQuery.isNotBlank()) "No matching messages" else "Start the conversation",
                                subtitle = if (searchQuery.isNotBlank()) {
                                    "No messages matched \"$searchQuery\"."
                                } else {
                                    "Send a message or share a code snippet with everyone in ${room.name}."
                                },
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(filteredMessages, key = { it.id }) { msg ->
                                MessageBubbleRow(
                                    msg = msg,
                                    isMe = msg.senderId == me.uid,
                                    myUid = me.uid,
                                    onReact = { emoji -> onToggleReaction(msg, emoji) },
                                    onOpenActions = { selectedMessage = msg },
                                )
                            }
                        }
                    }
                }
            }

            if (!isAtBottom && filteredMessages.isNotEmpty()) {
                SmallFloatingActionButton(
                    onClick = {
                        scope.launch { listState.animateScrollToItem(filteredMessages.lastIndex) }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .testTag("chat_scroll_bottom_btn"),
                ) {
                    Icon(Icons.Rounded.VerticalAlignBottom, contentDescription = "Scroll to latest")
                }
            }
        }

        // Composer / Read-Only Notice
        if (readOnly) {
            Surface(
                color = StatusWarnBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color(0xFF92400E),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (!settings.chatEnabled) {
                            "Chat is currently paused by the Admin."
                        } else {
                            "Only Committee Admins can post in Announcements."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF92400E),
                    )
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    AnimatedVisibility(visible = replyingTo != null) {
                        replyingTo?.let { target ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Replying to ${target.senderName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = target.text.ifBlank { "[code snippet]" },
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { replyingTo = null }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Cancel reply", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showCodeInput) {
                        OutlinedTextField(
                            value = codeDraft,
                            onValueChange = { codeDraft = it },
                            placeholder = { Text("Paste optional code snippet...") },
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFont),
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, top = 8.dp)
                                .testTag("chat_code_input"),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                    ) {
                        IconButton(
                            onClick = { showCodeInput = !showCodeInput },
                            modifier = Modifier.testTag("chat_code_toggle"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = "Toggle code snippet",
                                tint = if (showCodeInput) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Type a message...") },
                            maxLines = 4,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input"),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val canSend = draft.isNotBlank() || codeDraft.isNotBlank()
                        IconButton(
                            onClick = {
                                val text = draft.trim()
                                val code = codeDraft.trim()
                                val reply = replyingTo
                                if (text.isNotEmpty() || code.isNotEmpty()) {
                                    onSendMessage(
                                        text,
                                        code,
                                        reply?.senderName.orEmpty(),
                                        reply?.text?.ifBlank { "[code]" }.orEmpty(),
                                    )
                                    draft = ""
                                    codeDraft = ""
                                    showCodeInput = false
                                    replyingTo = null
                                }
                            },
                            enabled = canSend,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend) SpiNavy else MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                .testTag("chat_send_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send message",
                                tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    selectedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { selectedMessage = null },
            title = { Text(msg.senderName.ifBlank { "Message" }, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (msg.text.isNotBlank()) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text("Quick Reaction", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClubConstants.REACTIONS.forEach { emoji ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        onToggleReaction(msg, emoji)
                                        selectedMessage = null
                                    },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Text(emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ActionRow(
                            icon = Icons.AutoMirrored.Rounded.Reply,
                            label = "Reply",
                            tint = MaterialTheme.colorScheme.onSurface,
                        ) {
                            replyingTo = msg
                            selectedMessage = null
                        }
                        if (msg.senderId != me.uid) {
                            ActionRow(
                                icon = Icons.Rounded.Flag,
                                label = "Report to Admin",
                                tint = Color(0xFFD97706),
                            ) {
                                onReportMessage(msg)
                                selectedMessage = null
                            }
                        }
                        if (msg.senderId == me.uid || me.superAdmin) {
                            ActionRow(
                                icon = Icons.Rounded.DeleteOutline,
                                label = "Delete message",
                                tint = MaterialTheme.colorScheme.error,
                            ) {
                                onDeleteMessage(msg)
                                selectedMessage = null
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMessage = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = tint)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MessageBubbleRow(
    msg: ChatMessage,
    isMe: Boolean,
    myUid: String,
    onReact: (String) -> Unit,
    onOpenActions: () -> Unit,
) {
    val bubbleShape = if (isMe) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    }
    val bubbleColor = if (isMe) SpiNavy else MaterialTheme.colorScheme.surface
    val textColor = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
    val metaColor = if (isMe) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (!isMe) {
                MemberAvatar(name = msg.senderName, photoUrl = "", size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                modifier = Modifier.widthIn(max = 310.dp),
            ) {
                if (!isMe) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 4.dp, bottom = 3.dp),
                    ) {
                        Text(
                            text = msg.senderName.ifBlank { "Member" },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (msg.senderPosition.isNotBlank() && msg.senderPosition != "General Member") {
                            StatusPill(
                                text = msg.senderPosition,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }

                Surface(
                    color = bubbleColor,
                    shape = bubbleShape,
                    shadowElevation = if (isMe) 1.dp else 0.5.dp,
                    modifier = Modifier
                        .then(
                            if (!isMe) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, bubbleShape)
                            else Modifier
                        )
                        .clip(bubbleShape)
                        .clickable(onClick = onOpenActions),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        if (msg.replyText.isNotBlank()) {
                            Surface(
                                color = if (isMe) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                    Text(
                                        text = msg.replySender.ifBlank { "Reply" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMe) SpiGold else MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = msg.replyText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = textColor.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (msg.text.isNotBlank()) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                            )
                        }
                        if (msg.code.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = SpiNavyDeep,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = msg.code,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFont),
                                    color = Color(0xFFE2F1F8),
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(
                                text = formatTime(msg.createdAt).ifBlank { "Sending..." },
                                style = MaterialTheme.typography.labelSmall,
                                color = metaColor,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Message actions",
                                tint = metaColor,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }

                if (msg.reactions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        msg.reactions.entries
                            .filter { it.value.isNotEmpty() }
                            .forEach { (emoji, uids) ->
                                val reactedByMe = uids.contains(myUid)
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (reactedByMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .border(
                                            1.dp,
                                            if (reactedByMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(99.dp),
                                        )
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { onReact(emoji) },
                                ) {
                                    Text(
                                        text = "$emoji ${uids.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                    }
                }
            }
        }
    }
}
