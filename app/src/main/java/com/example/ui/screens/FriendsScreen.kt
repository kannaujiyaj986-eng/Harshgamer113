package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.DirectMessageEntity
import com.example.data.local.FriendRequestEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.repository.FriendRepository
import com.example.ui.HarshgamerUiState
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.CyberStatusBadge
import com.example.ui.components.EmptyCyberState
import com.example.ui.theme.HgRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FriendsScreen(
    uiState: HarshgamerUiState,
    onSearchQueryChange: (String) -> Unit,
    onSendFriendRequest: (PlayerProfileEntity) -> Unit,
    onAcceptRequest: (Long) -> Unit,
    onRejectRequest: (Long) -> Unit,
    onCancelOrRemoveFriend: (Long) -> Unit,
    onOpenDirectChat: (String) -> Unit,
    onCloseDirectChat: () -> Unit,
    onSendDirectMessage: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUserEmail = uiState.currentUser?.email.orEmpty().trim().lowercase()
    val activePeerEmail = uiState.activeDmPeerEmail

    if (!activePeerEmail.isNullOrBlank()) {
        val peerProfile = uiState.allPlayerProfiles.firstOrNull {
            it.ownerEmail.equals(activePeerEmail, ignoreCase = true)
        }
        val matchingRequest = uiState.friendRequests.firstOrNull {
            (it.senderEmail.equals(currentUserEmail, ignoreCase = true) && it.receiverEmail.equals(activePeerEmail, ignoreCase = true)) ||
                (it.receiverEmail.equals(currentUserEmail, ignoreCase = true) && it.senderEmail.equals(activePeerEmail, ignoreCase = true))
        }
        DirectMessageThreadView(
            currentUserEmail = currentUserEmail,
            peerEmail = activePeerEmail,
            peerProfile = peerProfile,
            relation = matchingRequest,
            messages = uiState.activeDmMessages,
            onBack = onCloseDirectChat,
            onSendFriendRequest = {
                val target = peerProfile ?: PlayerProfileEntity(
                    ownerEmail = activePeerEmail,
                    username = activePeerEmail.substringBefore("@"),
                    fullName = matchingRequest?.let {
                        if (it.senderEmail.equals(activePeerEmail, true)) it.senderName else it.receiverName
                    } ?: activePeerEmail.substringBefore("@"),
                    gamerTag = activePeerEmail.substringBefore("@"),
                    mainGame = "BGMI",
                    role = "Player",
                    deviceName = "",
                    targetKd = "",
                    bio = ""
                )
                onSendFriendRequest(target)
            },
            onAcceptRequest = onAcceptRequest,
            onSendMessage = { text -> onSendDirectMessage(activePeerEmail, text) },
            modifier = modifier
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val acceptedRequests = remember(uiState.friendRequests) {
        uiState.friendRequests.filter { it.status == FriendRepository.STATUS_ACCEPTED }
    }
    val incomingPending = remember(uiState.friendRequests, currentUserEmail) {
        uiState.friendRequests.filter {
            it.status == FriendRepository.STATUS_PENDING &&
                it.receiverEmail.equals(currentUserEmail, ignoreCase = true)
        }
    }
    val outgoingPending = remember(uiState.friendRequests, currentUserEmail) {
        uiState.friendRequests.filter {
            it.status == FriendRepository.STATUS_PENDING &&
                it.senderEmail.equals(currentUserEmail, ignoreCase = true)
        }
    }

    val relationByPeerEmail = remember(uiState.friendRequests, currentUserEmail) {
        buildMap<String, FriendRequestEntity> {
            uiState.friendRequests.forEach { req ->
                val peer = if (req.senderEmail.equals(currentUserEmail, ignoreCase = true)) {
                    req.receiverEmail.lowercase()
                } else {
                    req.senderEmail.lowercase()
                }
                putIfAbsent(peer, req)
            }
        }
    }

    val lastMessageByPeer = remember(uiState.recentDirectMessages, currentUserEmail) {
        buildMap<String, DirectMessageEntity> {
            uiState.recentDirectMessages.forEach { msg ->
                val peer = if (msg.senderEmail.equals(currentUserEmail, ignoreCase = true)) {
                    msg.receiverEmail.lowercase()
                } else {
                    msg.senderEmail.lowercase()
                }
                putIfAbsent(peer, msg)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("friends_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberSectionHeader(
                title = "Friends & Player Search",
                subtitle = "Search accounts, send friend requests & message players"
            )
        }

        item {
            OutlinedTextField(
                value = uiState.friendSearchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Search players by name, @username or game") },
                placeholder = { Text("e.g. aarav, bgmi, valorant, gta v...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.friendSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("friend_search_clear_button")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("friend_search_input")
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("friends_mode_switcher")
            ) {
                val tabLabels = listOf(
                    "Search (${uiState.filteredPlayerProfiles.size})",
                    "Friends (${acceptedRequests.size})",
                    "Requests (${incomingPending.size})"
                )
                tabLabels.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabLabels.size),
                        modifier = Modifier.testTag("friends_subtab_$idx")
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (incomingPending.isNotEmpty() && uiState.friendSearchQuery.isBlank()) {
                    item {
                        CyberSectionHeader(
                            title = "Incoming Friend Requests",
                            subtitle = "Accept to connect and chat quickly"
                        )
                    }
                    items(incomingPending, key = { "inc_top_${it.id}" }) { req ->
                        val senderProfile = uiState.allPlayerProfiles.firstOrNull {
                            it.ownerEmail.equals(req.senderEmail, ignoreCase = true)
                        }
                        IncomingRequestCard(
                            request = req,
                            avatarUri = senderProfile?.avatarUri.orEmpty(),
                            onAccept = { onAcceptRequest(req.id) },
                            onReject = { onRejectRequest(req.id) },
                            onMessage = { onOpenDirectChat(req.senderEmail) }
                        )
                    }
                }

                item {
                    CyberSectionHeader(
                        title = if (uiState.friendSearchQuery.isBlank()) "Discover Players" else "Search Results",
                        subtitle = "${uiState.filteredPlayerProfiles.size} player accounts found"
                    )
                }

                if (uiState.filteredPlayerProfiles.isEmpty()) {
                    item {
                        EmptyCyberState(
                            icon = Icons.Filled.Search,
                            title = "No Players Match",
                            hint = "Try searching another name, @username, or create another account to test multi-user friend requests."
                        )
                    }
                } else {
                    items(uiState.filteredPlayerProfiles, key = { it.ownerEmail }) { profile ->
                        val relation = relationByPeerEmail[profile.ownerEmail.lowercase()]
                        PlayerDirectoryCard(
                            profile = profile,
                            currentUserEmail = currentUserEmail,
                            relation = relation,
                            onSendRequest = { onSendFriendRequest(profile) },
                            onAcceptRequest = { relation?.let { onAcceptRequest(it.id) } },
                            onCancelOrRemove = { relation?.let { onCancelOrRemoveFriend(it.id) } },
                            onMessage = { onOpenDirectChat(profile.ownerEmail) }
                        )
                    }
                }
            }

            1 -> {
                val filteredFriends = acceptedRequests.filter { req ->
                    val peerEmail = if (req.senderEmail.equals(currentUserEmail, true)) req.receiverEmail else req.senderEmail
                    val peerName = if (req.senderEmail.equals(currentUserEmail, true)) req.receiverName else req.senderName
                    val peerUser = if (req.senderEmail.equals(currentUserEmail, true)) req.receiverUsername else req.senderUsername
                    val q = uiState.friendSearchQuery.trim()
                    q.isBlank() ||
                        peerName.contains(q, true) ||
                        peerUser.contains(q, true) ||
                        peerEmail.contains(q, true)
                }
                if (filteredFriends.isEmpty()) {
                    item {
                        EmptyCyberState(
                            icon = Icons.Filled.People,
                            title = "No Friends Added Yet",
                            hint = "Search accounts in the Search tab and send a Friend Request or accept incoming requests."
                        )
                    }
                } else {
                    items(filteredFriends, key = { "friend_${it.id}" }) { req ->
                        val peerEmail = if (req.senderEmail.equals(currentUserEmail, true)) {
                            req.receiverEmail.lowercase()
                        } else {
                            req.senderEmail.lowercase()
                        }
                        val profile = uiState.allPlayerProfiles.firstOrNull {
                            it.ownerEmail.equals(peerEmail, ignoreCase = true)
                        }
                        val displayName = profile?.fullName?.ifBlank { profile.gamerTag }
                            ?: if (req.senderEmail.equals(currentUserEmail, true)) req.receiverName else req.senderName
                        val username = profile?.username
                            ?: if (req.senderEmail.equals(currentUserEmail, true)) req.receiverUsername else req.senderUsername
                        val lastMsg = lastMessageByPeer[peerEmail]

                        FriendContactCard(
                            displayName = displayName,
                            username = username,
                            gameRole = listOfNotNull(
                                profile?.mainGame?.takeIf { it.isNotBlank() },
                                profile?.role?.takeIf { it.isNotBlank() }
                            ).joinToString(" • "),
                            avatarUri = profile?.avatarUri.orEmpty(),
                            lastMessage = lastMsg?.message,
                            onMessage = { onOpenDirectChat(peerEmail) },
                            onRemoveFriend = { onCancelOrRemoveFriend(req.id) },
                            tagKey = peerEmail
                        )
                    }
                }
            }

            2 -> {
                if (incomingPending.isEmpty() && outgoingPending.isEmpty()) {
                    item {
                        EmptyCyberState(
                            icon = Icons.Filled.PersonAdd,
                            title = "No Pending Friend Requests",
                            hint = "Search any player in the Search tab and tap Add Friend to connect."
                        )
                    }
                } else {
                    if (incomingPending.isNotEmpty()) {
                        item {
                            CyberSectionHeader(
                                title = "Received Requests",
                                subtitle = "Players who want to add you"
                            )
                        }
                        items(incomingPending, key = { "req_in_${it.id}" }) { req ->
                            val senderProfile = uiState.allPlayerProfiles.firstOrNull {
                                it.ownerEmail.equals(req.senderEmail, ignoreCase = true)
                            }
                            IncomingRequestCard(
                                request = req,
                                avatarUri = senderProfile?.avatarUri.orEmpty(),
                                onAccept = { onAcceptRequest(req.id) },
                                onReject = { onRejectRequest(req.id) },
                                onMessage = { onOpenDirectChat(req.senderEmail) }
                            )
                        }
                    }
                    if (outgoingPending.isNotEmpty()) {
                        item {
                            CyberSectionHeader(
                                title = "Sent Requests",
                                subtitle = "Waiting for player confirmation"
                            )
                        }
                        items(outgoingPending, key = { "req_out_${it.id}" }) { req ->
                            val receiverProfile = uiState.allPlayerProfiles.firstOrNull {
                                it.ownerEmail.equals(req.receiverEmail, ignoreCase = true)
                            }
                            OutgoingRequestCard(
                                request = req,
                                avatarUri = receiverProfile?.avatarUri.orEmpty(),
                                onCancel = { onCancelOrRemoveFriend(req.id) },
                                onMessage = { onOpenDirectChat(req.receiverEmail) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerAvatar(
    name: String,
    avatarUri: String,
    sizeDp: Int = 52
) {
    if (avatarUri.isNotBlank()) {
        AsyncImage(
            model = avatarUri,
            contentDescription = "$name avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
    } else {
        val initials = name.trim()
            .split(" ", "_")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(1).uppercase() }
            .ifBlank { "HG" }
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PlayerDirectoryCard(
    profile: PlayerProfileEntity,
    currentUserEmail: String,
    relation: FriendRequestEntity?,
    onSendRequest: () -> Unit,
    onAcceptRequest: () -> Unit,
    onCancelOrRemove: () -> Unit,
    onMessage: () -> Unit
) {
    val displayName = profile.fullName.ifBlank { profile.gamerTag }
    val status = relation?.status
    val isIncoming = relation != null && relation.receiverEmail.equals(currentUserEmail, ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("player_card_${profile.username}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerAvatar(name = displayName, avatarUri = profile.avatarUri)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        CyberStatusBadge(
                            label = profile.mainGame.ifBlank { "BGMI" },
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "@${profile.username} • ${profile.role}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (profile.bio.isNotBlank()) {
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when {
                    status == FriendRepository.STATUS_ACCEPTED -> {
                        OutlinedButton(
                            onClick = onCancelOrRemove,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Friends", color = MaterialTheme.colorScheme.tertiary)
                        }
                    }

                    status == FriendRepository.STATUS_PENDING && isIncoming -> {
                        Button(
                            onClick = onAcceptRequest,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("accept_friend_${profile.username}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Accept")
                        }
                    }

                    status == FriendRepository.STATUS_PENDING && !isIncoming -> {
                        OutlinedButton(
                            onClick = onCancelOrRemove,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("cancel_request_${profile.username}")
                        ) {
                            Text("Requested • Cancel", maxLines = 1)
                        }
                    }

                    else -> {
                        Button(
                            onClick = onSendRequest,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_friend_${profile.username}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Friend")
                        }
                    }
                }

                OutlinedButton(
                    onClick = onMessage,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("message_player_${profile.username}"),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Message")
                }
            }
        }
    }
}

@Composable
private fun IncomingRequestCard(
    request: FriendRequestEntity,
    avatarUri: String,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onMessage: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("incoming_request_${request.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerAvatar(name = request.senderName, avatarUri = avatarUri, sizeDp = 46)
                Column(modifier = Modifier.weight(1f)) {
                    Text(request.senderName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "@${request.senderUsername} sent you a friend request",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onMessage,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Message ${request.senderName}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("accept_request_btn_${request.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Accept")
                }
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reject_request_btn_${request.id}"),
                    border = BorderStroke(1.dp, HgRed.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = HgRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Decline", color = HgRed)
                }
            }
        }
    }
}

@Composable
private fun OutgoingRequestCard(
    request: FriendRequestEntity,
    avatarUri: String,
    onCancel: () -> Unit,
    onMessage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PlayerAvatar(name = request.receiverName, avatarUri = avatarUri, sizeDp = 44)
            Column(modifier = Modifier.weight(1f)) {
                Text(request.receiverName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "@${request.receiverUsername} • Pending",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel")
            }
            IconButton(
                onClick = onMessage,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.Email, contentDescription = "Message ${request.receiverName}")
            }
        }
    }
}

@Composable
private fun FriendContactCard(
    displayName: String,
    username: String,
    gameRole: String,
    avatarUri: String,
    lastMessage: String?,
    onMessage: () -> Unit,
    onRemoveFriend: () -> Unit,
    tagKey: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("friend_contact_$tagKey"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PlayerAvatar(name = displayName, avatarUri = avatarUri, sizeDp = 50)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (gameRole.isNotBlank()) "@$username • $gameRole" else "@$username",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!lastMessage.isNullOrBlank()) {
                    Text(
                        text = lastMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Button(
                onClick = onMessage,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_dm_button_$tagKey")
            ) {
                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Chat")
            }
            IconButton(
                onClick = onRemoveFriend,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonRemove,
                    contentDescription = "Remove friend $displayName",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DirectMessageThreadView(
    currentUserEmail: String,
    peerEmail: String,
    peerProfile: PlayerProfileEntity?,
    relation: FriendRequestEntity?,
    messages: List<DirectMessageEntity>,
    onBack: () -> Unit,
    onSendFriendRequest: () -> Unit,
    onAcceptRequest: (Long) -> Unit,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val peerName = peerProfile?.fullName?.ifBlank { peerProfile.gamerTag }
        ?: relation?.let { if (it.senderEmail.equals(peerEmail, true)) it.senderName else it.receiverName }
        ?: peerEmail.substringBefore("@")
    val peerHandle = peerProfile?.username
        ?: relation?.let { if (it.senderEmail.equals(peerEmail, true)) it.senderUsername else it.receiverUsername }
        ?: peerEmail.substringBefore("@")

    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .testTag("direct_message_screen")
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dm_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Friends"
                    )
                }
                PlayerAvatar(
                    name = peerName,
                    avatarUri = peerProfile?.avatarUri.orEmpty(),
                    sizeDp = 42
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = peerName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@$peerHandle",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                when {
                    relation == null || relation.status == FriendRepository.STATUS_REJECTED -> {
                        OutlinedButton(
                            onClick = onSendFriendRequest,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                    relation.status == FriendRepository.STATUS_PENDING &&
                        relation.receiverEmail.equals(currentUserEmail, true) -> {
                        Button(
                            onClick = { onAcceptRequest(relation.id) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Accept")
                        }
                    }
                    relation.status == FriendRepository.STATUS_ACCEPTED -> {
                        CyberStatusBadge(label = "FRIENDS", accentColor = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyCyberState(
                    icon = Icons.Filled.Email,
                    title = "Say Hello to $peerName",
                    hint = "Send a direct message to plan customs, squads, or scrims together."
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderEmail.equals(currentUserEmail, ignoreCase = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 300.dp),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMine) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isMine) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = msg.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = formatter.format(Date(msg.sentAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Message $peerName...") },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dm_message_input")
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dm_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send direct message",
                        tint = if (draft.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
