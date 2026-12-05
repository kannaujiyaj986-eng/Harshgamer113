package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.RedeemGiveawayEntity
import com.example.data.local.RedeemRequestEntity
import com.example.data.repository.RedeemRepository
import com.example.ui.components.CyberStatusBadge
import com.example.ui.theme.HgRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatUploadDate(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Today"
    return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestampMs))
}

@Composable
fun UserGiveawayDropCard(
    giveaway: RedeemGiveawayEntity,
    currentUserEmail: String,
    onClaimAndCopy: () -> Unit
) {
    val alreadyClaimed = currentUserEmail.isNotBlank() &&
        giveaway.claimedByEmails.split(",")
            .any { it.trim().equals(currentUserEmail.trim(), ignoreCase = true) }
    val slotsLeft = (giveaway.maxClaims - giveaway.claimCount).coerceAtLeast(0)
    val accent = if (alreadyClaimed) MaterialTheme.colorScheme.tertiary else HgRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_giveaway_card_${giveaway.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberStatusBadge(
                    label = giveaway.rewardType.uppercase(),
                    accentColor = accent,
                    icon = Icons.Filled.CardGiftcard
                )
                Text(
                    text = "$slotsLeft/${giveaway.maxClaims} left",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = giveaway.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Hosted by ${giveaway.creatorName}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (alreadyClaimed) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CLAIMED GIVEAWAY CODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = giveaway.code,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        IconButton(
                            onClick = onClaimAndCopy,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("copy_giveaway_${giveaway.id}")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy giveaway code")
                        }
                    }
                }
            } else {
                Button(
                    onClick = onClaimAndCopy,
                    enabled = giveaway.isActive && slotsLeft > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_giveaway_button_${giveaway.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HgRed,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (slotsLeft > 0) "CLAIM & COPY CODE" else "GIVEAWAY ENDED",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun CreatorGiveawayDropCard(
    giveaway: RedeemGiveawayEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("creator_giveaway_card_${giveaway.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CyberStatusBadge(
                    label = "${giveaway.claimCount}/${giveaway.maxClaims} CLAIMED",
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = giveaway.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${giveaway.rewardType} • ${giveaway.code}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("delete_giveaway_${giveaway.id}")
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete giveaway", tint = HgRed)
            }
        }
    }
}

@Composable
fun CreateGiveawayDialog(
    onGenerateCode: () -> String,
    onDismiss: () -> Unit,
    onConfirm: (title: String, rewardType: String, code: String, maxClaims: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var rewardType by remember { mutableStateOf("Google Play / Game Redeem Code") }
    var code by remember { mutableStateOf(onGenerateCode()) }
    var maxClaimsText by remember { mutableStateOf("25") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("HOST REDEEM GIVEAWAY", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Giveaway Title") },
                    placeholder = { Text("e.g. Sunday BGMI UC & Redeem Drop") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("giveaway_title_input")
                )
                OutlinedTextField(
                    value = rewardType,
                    onValueChange = { rewardType = it },
                    label = { Text("Reward Type") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Redeem Code") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("giveaway_code_input")
                )
                OutlinedButton(
                    onClick = { code = onGenerateCode() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("GENERATE NEW CODE")
                }
                OutlinedTextField(
                    value = maxClaimsText,
                    onValueChange = { maxClaimsText = it.filter { c -> c.isDigit() } },
                    label = { Text("Max Claims") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title,
                        rewardType,
                        code,
                        (maxClaimsText.toIntOrNull() ?: 25).coerceIn(1, 500)
                    )
                },
                enabled = title.isNotBlank() && code.trim().length >= 4,
                modifier = Modifier.testTag("confirm_create_giveaway_button")
            ) {
                Text("PUBLISH GIVEAWAY")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun UserRedeemRequestCard(
    request: RedeemRequestEntity,
    onOpenVideo: () -> Unit,
    onCopyCode: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (request.status) {
        RedeemRepository.STATUS_ISSUED -> MaterialTheme.colorScheme.tertiary
        RedeemRepository.STATUS_REJECTED -> HgRed
        else -> MaterialTheme.colorScheme.primary
    }
    val statusLabel = when (request.status) {
        RedeemRepository.STATUS_ISSUED -> "REDEEM CODE READY"
        RedeemRepository.STATUS_REJECTED -> "REJECTED"
        else -> "PENDING CREATOR REVIEW"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_redeem_card_${request.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberStatusBadge(label = statusLabel, accentColor = statusColor)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenVideo,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = "Open YouTube video")
                    }
                    if (request.status != RedeemRepository.STATUS_ISSUED) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove request", tint = HgRed)
                        }
                    }
                }
            }

            Text(
                text = request.videoTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${request.viewCount} views • ${formatUploadDate(request.createdAt)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (request.status == RedeemRepository.STATUS_ISSUED && request.redeemCode.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YOUR FREE REDEEM CODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = request.redeemCode,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (request.adminNote.isNotBlank()) {
                                Text(
                                    text = request.adminNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onCopyCode,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("copy_redeem_code_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy redeem code",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            } else if (request.adminNote.isNotBlank()) {
                Text(
                    text = "Creator Note: ${request.adminNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HgRed
                )
            }
        }
    }
}

@Composable
fun CreatorRedeemQueueCard(
    request: RedeemRequestEntity,
    onOpenVideo: () -> Unit,
    onGiveCode: () -> Unit,
    onReject: () -> Unit
) {
    val isPending = request.status == RedeemRepository.STATUS_PENDING
    val isIssued = request.status == RedeemRepository.STATUS_ISSUED
    val accent = when {
        isIssued -> MaterialTheme.colorScheme.tertiary
        isPending -> MaterialTheme.colorScheme.primary
        else -> HgRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("creator_redeem_card_${request.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CyberStatusBadge(label = request.status, accentColor = accent)
                    if (request.verifiedByFetch) {
                        CyberStatusBadge(
                            label = "YT VERIFIED",
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            icon = Icons.Filled.Verified
                        )
                    }
                }
                Text(
                    text = "${request.viewCount} views",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(text = request.videoTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "User: ${request.requesterName} (${request.requesterEmail})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = request.youtubeUrl,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (request.rewardNote.isNotBlank()) {
                Text(
                    text = "Preference: ${request.rewardNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isIssued && request.redeemCode.isNotBlank()) {
                CyberStatusBadge(
                    label = "SENT CODE: ${request.redeemCode}",
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Filled.CheckCircle
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenVideo,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("creator_open_yt_${request.id}"),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("YouTube")
                }

                Button(
                    onClick = onGiveCode,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("give_redeem_code_button_${request.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.background
                    )
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isIssued) "UPDATE CODE" else "GIVE CODE",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (isPending) {
                    IconButton(
                        onClick = onReject,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reject_redeem_button_${request.id}")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Reject request", tint = HgRed)
                    }
                }
            }
        }
    }
}

@Composable
fun GiveRedeemCodeDialog(
    request: RedeemRequestEntity,
    onGenerateCode: () -> String,
    onDismiss: () -> Unit,
    onConfirm: (code: String, note: String) -> Unit
) {
    var code by remember { mutableStateOf(request.redeemCode.ifBlank { "" }) }
    var note by remember {
        mutableStateOf(
            request.adminNote.ifBlank { "Verified 1,000+ YouTube views! Enjoy your free reward." }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("GIVE FREE REDEEM CODE", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "To: ${request.requesterName} (${request.viewCount} views)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Enter Redeem Code") },
                    placeholder = { Text("e.g. ABCD-1234-EFGH or HG113-...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_redeem_code_input")
                )
                OutlinedButton(
                    onClick = { code = onGenerateCode() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auto_generate_redeem_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AUTO-GENERATE CODE")
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Creator Note (Optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(code, note) },
                enabled = code.trim().length >= 4,
                modifier = Modifier.testTag("confirm_give_redeem_button")
            ) {
                Text("SEND REDEEM CODE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RejectRedeemDialog(
    request: RedeemRequestEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("Video has fewer than 1,000 views or invalid link.") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("REJECT REQUEST", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Applicant: ${request.requesterName}", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = HgRed)
            ) {
                Text("REJECT")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
