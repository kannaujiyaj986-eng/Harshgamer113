package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.RedeemRequestEntity
import com.example.data.repository.RedeemRepository
import com.example.data.repository.YouTubeVideoInfo
import com.example.ui.HarshgamerUiState
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.CyberStatusBadge
import com.example.ui.components.EmptyCyberState
import com.example.ui.components.StatMetricTile
import com.example.ui.theme.HgRed

@Composable
fun RedeemCodeScreen(
    uiState: HarshgamerUiState,
    initialCreatorMode: Boolean = false,
    onToggleAdminMode: () -> Unit,
    onCheckYouTubeLink: (String, (Result<YouTubeVideoInfo>) -> Unit) -> Unit,
    onSubmitRequest: (
        youtubeUrl: String,
        videoTitle: String,
        viewCount: Long,
        verifiedByFetch: Boolean,
        rewardNote: String,
        onResult: (Result<Long>) -> Unit
    ) -> Unit,
    onIssueRedeemCode: (
        requestId: Long,
        redeemCode: String,
        adminNote: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onRejectRequest: (
        requestId: Long,
        reason: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    onDeleteRequest: (Long, (Result<Unit>) -> Unit) -> Unit,
    onCreateGiveaway: (
        title: String,
        rewardType: String,
        code: String,
        maxClaims: Int,
        onResult: (Result<Long>) -> Unit
    ) -> Unit,
    onClaimGiveaway: (Long, (Result<String>) -> Unit) -> Unit,
    onDeleteGiveaway: (Long, (Result<Unit>) -> Unit) -> Unit,
    onGenerateCode: () -> String,
    onCopyCode: (String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit = {},
    showBackButton: Boolean = true
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }
    val context = LocalContext.current
    val currentUserEmail = uiState.currentUser?.email.orEmpty()

    var selectedMode by remember(initialCreatorMode) {
        mutableIntStateOf(if (initialCreatorMode) 1 else 0)
    }

    var youtubeUrl by remember { mutableStateOf("") }
    var videoTitle by remember { mutableStateOf("") }
    var viewsText by remember { mutableStateOf("") }
    var rewardNote by remember { mutableStateOf("") }
    var isCheckingLink by remember { mutableStateOf(false) }
    var checkMessage by remember { mutableStateOf<String?>(null) }
    var checkIsError by remember { mutableStateOf(false) }
    var verifiedByFetch by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }

    var issuingTarget by remember { mutableStateOf<RedeemRequestEntity?>(null) }
    var rejectingTarget by remember { mutableStateOf<RedeemRequestEntity?>(null) }
    var showCreateGiveawayDialog by remember { mutableStateOf(false) }

    fun openExternalUrl(url: String) {
        val safe = url.trim().ifBlank { "https://youtube.com/@harshgamer-113" }
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("redeem_code_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("redeem_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("REDEEM CODE CENTER", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Live Creator Giveaways & 1,000+ YT Views Reward",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("redeem_mode_switcher")
            ) {
                SegmentedButton(
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("redeem_tab_claim")
                ) {
                    Text("Claim & Giveaways", style = MaterialTheme.typography.labelLarge)
                }
                SegmentedButton(
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("redeem_tab_creator")
                ) {
                    Text("Give Code (Creator)", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (selectedMode == 0) {
            if (uiState.giveaways.isNotEmpty()) {
                item {
                    CyberSectionHeader(
                        title = "Live Creator Giveaways",
                        subtitle = "Public redeem code drops — claim while slots remain"
                    )
                }
                items(uiState.giveaways, key = { "gw_${it.id}" }) { giveaway ->
                    UserGiveawayDropCard(
                        giveaway = giveaway,
                        currentUserEmail = currentUserEmail,
                        onClaimAndCopy = {
                            onClaimGiveaway(giveaway.id) { res ->
                                res.onSuccess { code ->
                                    onCopyCode(code)
                                }.onFailure { err ->
                                    onFeedback(err.localizedMessage ?: "Unable to claim giveaway.")
                                }
                            }
                        }
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, HgRed.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CyberStatusBadge(
                            label = "FREE REDEEM CODE • 1,000+ VIEWS",
                            accentColor = HgRed,
                            icon = Icons.Filled.CardGiftcard
                        )
                        Text(
                            text = "Paste your YouTube video link with 1,000+ views. Once verified by Harshgamer113, your free Redeem Code appears directly below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = youtubeUrl,
                            onValueChange = {
                                youtubeUrl = it
                                verifiedByFetch = false
                                checkMessage = null
                                submitError = null
                            },
                            label = { Text("Paste YouTube Video Link") },
                            placeholder = { Text("https://youtube.com/watch?v=... or youtu.be/...") },
                            leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("redeem_youtube_url_input")
                        )

                        OutlinedButton(
                            onClick = {
                                isCheckingLink = true
                                checkMessage = null
                                submitError = null
                                onCheckYouTubeLink(youtubeUrl) { res ->
                                    isCheckingLink = false
                                    res.onSuccess { info ->
                                        if (info.title.isNotBlank()) videoTitle = info.title
                                        if (info.detectedViews != null) {
                                            viewsText = info.detectedViews.toString()
                                            verifiedByFetch = true
                                            if (info.detectedViews >= RedeemRepository.MIN_REQUIRED_VIEWS) {
                                                checkIsError = false
                                                checkMessage = "Verified: ${info.detectedViews} views detected — eligible for free Redeem Code!"
                                            } else {
                                                checkIsError = true
                                                checkMessage = "Detected ${info.detectedViews} views. Minimum 1,000 views required to qualify."
                                            }
                                        } else {
                                            checkIsError = false
                                            checkMessage = "YouTube link found (${info.title.ifBlank { info.videoId }}). Enter current views (1000+) below."
                                        }
                                    }.onFailure { err ->
                                        checkIsError = true
                                        checkMessage = err.localizedMessage ?: "Could not verify link."
                                    }
                                }
                            },
                            enabled = !isCheckingLink && youtubeUrl.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("redeem_verify_link_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            if (isCheckingLink) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("CHECKING YOUTUBE...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("CHECK YOUTUBE VIEWS", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        if (!checkMessage.isNullOrBlank()) {
                            Text(
                                text = checkMessage!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (checkIsError) HgRed else MaterialTheme.colorScheme.tertiary
                            )
                        }

                        OutlinedTextField(
                            value = videoTitle,
                            onValueChange = { videoTitle = it; submitError = null },
                            label = { Text("YouTube Video Title") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("redeem_video_title_input")
                        )

                        OutlinedTextField(
                            value = viewsText,
                            onValueChange = { raw ->
                                viewsText = raw.filter { it.isDigit() }
                                submitError = null
                            },
                            label = { Text("Video Views (Minimum 1000)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("redeem_views_input")
                        )

                        OutlinedTextField(
                            value = rewardNote,
                            onValueChange = { rewardNote = it },
                            label = { Text("Reward / Game ID Note (Optional)") },
                            placeholder = { Text("e.g. Google Play Code / BGMI UID") },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("redeem_reward_note_input")
                        )

                        if (!submitError.isNullOrBlank()) {
                            Text(
                                text = submitError!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = HgRed
                            )
                        }

                        val parsedViews = viewsText.toLongOrNull() ?: 0L
                        Button(
                            onClick = {
                                onSubmitRequest(
                                    youtubeUrl,
                                    videoTitle,
                                    parsedViews,
                                    verifiedByFetch,
                                    rewardNote
                                ) { res ->
                                    res.onSuccess {
                                        youtubeUrl = ""
                                        videoTitle = ""
                                        viewsText = ""
                                        rewardNote = ""
                                        verifiedByFetch = false
                                        checkMessage = null
                                        submitError = null
                                        onFeedback("Redeem code request submitted for creator review!")
                                    }.onFailure { err ->
                                        submitError = err.localizedMessage ?: "Failed to submit request."
                                    }
                                }
                            },
                            enabled = youtubeUrl.isNotBlank() && parsedViews >= RedeemRepository.MIN_REQUIRED_VIEWS,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("redeem_submit_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HgRed,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUBMIT FOR FREE REDEEM CODE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item {
                CyberSectionHeader(
                    title = "My Redeem Codes & Status",
                    subtitle = "Claimed rewards appear here once issued by Harshgamer113"
                )
            }

            if (uiState.myRedeemRequests.isEmpty()) {
                item {
                    EmptyCyberState(
                        icon = Icons.Filled.CardGiftcard,
                        title = "No Redeem Requests Yet",
                        hint = "Paste your 1,000+ view YouTube video link above to claim your first free redeem code."
                    )
                }
            } else {
                items(uiState.myRedeemRequests, key = { it.id }) { req ->
                    UserRedeemRequestCard(
                        request = req,
                        onOpenVideo = { openExternalUrl(req.youtubeUrl) },
                        onCopyCode = { onCopyCode(req.redeemCode) },
                        onDelete = {
                            onDeleteRequest(req.id) { res ->
                                res.onSuccess { onFeedback("Request removed") }
                                    .onFailure { onFeedback(it.localizedMessage ?: "Cannot delete") }
                            }
                        }
                    )
                }
            }
        } else {
            if (!uiState.isAdmin) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CyberStatusBadge(
                                label = "CREATOR / ADMIN PANEL",
                                accentColor = MaterialTheme.colorScheme.primary,
                                icon = Icons.Filled.AdminPanelSettings
                            )
                            Text(
                                text = "Enable Creator Mode to Give Redeem Codes & Host Giveaways",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Activate Creator Panel to post public Giveaway Drops, inspect 1,000+ view YouTube claims, and issue free Redeem Codes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    onToggleAdminMode()
                                    onFeedback("Creator Panel enabled")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("enable_creator_redeem_panel_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("OPEN CREATOR REDEEM PANEL", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                val pendingCount = uiState.adminRedeemRequests.count { it.status == RedeemRepository.STATUS_PENDING }
                val issuedCount = uiState.adminRedeemRequests.count { it.status == RedeemRepository.STATUS_ISSUED }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricTile(
                            label = "PENDING CLAIMS",
                            value = "$pendingCount",
                            accentColor = HgRed,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "CODES ISSUED",
                            value = "$issuedCount",
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "GIVEAWAYS",
                            value = "${uiState.giveaways.size}",
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Button(
                        onClick = { showCreateGiveawayDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("host_giveaway_drop_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HgRed,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("POST GIVEAWAY DROP", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (uiState.giveaways.isNotEmpty()) {
                    item {
                        CyberSectionHeader(
                            title = "Active Giveaway Drops",
                            subtitle = "Codes anyone in Squad 113 can claim & copy"
                        )
                    }
                    items(uiState.giveaways, key = { "cgw_${it.id}" }) { gw ->
                        CreatorGiveawayDropCard(
                            giveaway = gw,
                            onDelete = {
                                onDeleteGiveaway(gw.id) { res ->
                                    res.onSuccess { onFeedback("Giveaway removed") }
                                        .onFailure { onFeedback(it.localizedMessage ?: "Failed to delete") }
                                }
                            }
                        )
                    }
                }

                item {
                    CyberSectionHeader(
                        title = "Give Redeem Codes (1K+ Views)",
                        subtitle = "Review YouTube links and send free codes to users"
                    )
                }

                if (uiState.adminRedeemRequests.isEmpty()) {
                    item {
                        EmptyCyberState(
                            icon = Icons.Filled.CardGiftcard,
                            title = "No User Submissions Yet",
                            hint = "When users paste their 1,000+ view YouTube links, their requests appear here so you can give them a redeem code."
                        )
                    }
                } else {
                    items(uiState.adminRedeemRequests, key = { it.id }) { req ->
                        CreatorRedeemQueueCard(
                            request = req,
                            onOpenVideo = { openExternalUrl(req.youtubeUrl) },
                            onGiveCode = { issuingTarget = req },
                            onReject = { rejectingTarget = req }
                        )
                    }
                }
            }
        }
    }

    if (showCreateGiveawayDialog) {
        CreateGiveawayDialog(
            onGenerateCode = onGenerateCode,
            onDismiss = { showCreateGiveawayDialog = false },
            onConfirm = { title, rewardType, code, maxClaims ->
                onCreateGiveaway(title, rewardType, code, maxClaims) { res ->
                    res.onSuccess {
                        showCreateGiveawayDialog = false
                        onFeedback("Giveaway drop published!")
                    }.onFailure { err ->
                        onFeedback(err.localizedMessage ?: "Failed to create giveaway.")
                    }
                }
            }
        )
    }

    issuingTarget?.let { target ->
        GiveRedeemCodeDialog(
            request = target,
            onGenerateCode = onGenerateCode,
            onDismiss = { issuingTarget = null },
            onConfirm = { code, note ->
                onIssueRedeemCode(target.id, code, note) { res ->
                    res.onSuccess {
                        issuingTarget = null
                        onFeedback("Redeem code sent to ${target.requesterName}!")
                    }.onFailure { err ->
                        onFeedback(err.localizedMessage ?: "Failed to issue redeem code.")
                    }
                }
            }
        )
    }

    rejectingTarget?.let { target ->
        RejectRedeemDialog(
            request = target,
            onDismiss = { rejectingTarget = null },
            onConfirm = { reason ->
                onRejectRequest(target.id, reason) { res ->
                    res.onSuccess {
                        rejectingTarget = null
                        onFeedback("Request marked as rejected")
                    }.onFailure { err ->
                        onFeedback(err.localizedMessage ?: "Failed to reject request.")
                    }
                }
            }
        )
    }
}
