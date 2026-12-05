package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.HarshgamerUiState
import com.example.ui.HarshgamerViewModel
import com.example.ui.components.CommunityLinksCard
import com.example.ui.components.StatMetricTile
import com.example.ui.theme.HgRed

enum class ProfileSubRoute {
    NONE, SQUAD, SETTINGS, HELP, REDEEM_USER, REDEEM_CREATOR
}

@Composable
fun ProfileTab(
    uiState: HarshgamerUiState,
    viewModel: HarshgamerViewModel,
    activeSubRoute: ProfileSubRoute,
    onSubRouteChange: (ProfileSubRoute) -> Unit,
    onOpenTournamentsTab: () -> Unit,
    onCopyCode: (String) -> Unit,
    onFeedback: (String) -> Unit,
    onLogout: () -> Unit
) {
    when (activeSubRoute) {
        ProfileSubRoute.REDEEM_USER, ProfileSubRoute.REDEEM_CREATOR -> {
            RedeemCodeScreen(
                uiState = uiState,
                initialCreatorMode = activeSubRoute == ProfileSubRoute.REDEEM_CREATOR,
                onToggleAdminMode = viewModel::toggleAdminMode,
                onCheckYouTubeLink = viewModel::checkYouTubeVideoForRedeem,
                onSubmitRequest = viewModel::submitRedeemRequest,
                onIssueRedeemCode = viewModel::issueRedeemCode,
                onRejectRequest = viewModel::rejectRedeemRequest,
                onDeleteRequest = viewModel::deleteRedeemRequest,
                onCreateGiveaway = viewModel::createGiveaway,
                onClaimGiveaway = viewModel::claimGiveaway,
                onDeleteGiveaway = viewModel::deleteGiveaway,
                onGenerateCode = viewModel::generateSampleRedeemCode,
                onCopyCode = onCopyCode,
                onFeedback = onFeedback,
                onBack = { onSubRouteChange(ProfileSubRoute.NONE) },
                showBackButton = true
            )
            return
        }

        ProfileSubRoute.HELP -> {
            HelpScreen(
                myQuestions = uiState.helpQuestions,
                onAskQuestion = { question ->
                    viewModel.askHelpQuestion(question)
                    onFeedback("Question submitted to Squad 113 Support")
                },
                onBack = { onSubRouteChange(ProfileSubRoute.NONE) },
                onOpenTournaments = onOpenTournamentsTab
            )
            return
        }

        ProfileSubRoute.SETTINGS -> {
            SettingsScreen(
                uiState = uiState,
                onToggleDarkTheme = { dark ->
                    viewModel.setDarkTheme(dark)
                    onFeedback(if (dark) "App color changed to Black" else "App color changed to White")
                },
                onToggleRememberLogin = { enabled ->
                    viewModel.setRememberLogin(enabled)
                    onFeedback(if (enabled) "Remember Login enabled" else "Session will not persist on restart")
                },
                onChangePassword = viewModel::changePassword,
                onLogout = onLogout,
                onBack = { onSubRouteChange(ProfileSubRoute.NONE) }
            )
            return
        }

        ProfileSubRoute.SQUAD -> {
            BackHandler { onSubRouteChange(ProfileSubRoute.NONE) }
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSubRouteChange(ProfileSubRoute.NONE) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("squad_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to profile"
                        )
                    }
                    Text(
                        text = "Back to Profile",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                SquadScreen(
                    uiState = uiState,
                    onSelectNoteCategory = viewModel::setNoteCategoryFilter,
                    onAddNote = { title, category, content ->
                        viewModel.addSquadNote(title, category, content)
                        onFeedback("Strategy note pinned to board")
                    },
                    onTogglePinNote = viewModel::togglePinNote,
                    onDeleteNote = { id ->
                        viewModel.deleteSquadNote(id)
                        onFeedback("Note deleted")
                    },
                    onUpdatePhoto = { uri, isCover ->
                        viewModel.updateProfilePhoto(uri, isCover) { res ->
                            res.onSuccess {
                                onFeedback(if (isCover) "Cover photo updated" else "Profile picture updated")
                            }.onFailure {
                                onFeedback(it.localizedMessage ?: "Failed to update photo")
                            }
                        }
                    },
                    onUpdateProfile = { username, fullName, tag, game, role, device, targetKd, bio ->
                        viewModel.updateProfile(username, fullName, tag, game, role, device, targetKd, bio) { res ->
                            res.onSuccess { onFeedback("Player profile updated") }
                                .onFailure { onFeedback(it.localizedMessage ?: "Profile update failed") }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            return
        }

        ProfileSubRoute.NONE -> Unit
    }

    val user = uiState.currentUser
    val profile = uiState.playerProfile
    val displayFullName = profile?.fullName?.ifBlank { user?.displayName ?: "Gamer" } ?: user?.displayName ?: "Gamer"
    val handle = profile?.username?.ifBlank { user?.username ?: "player113" } ?: user?.username ?: "player113"
    var showEditDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateProfilePhoto(uri, isCover = false) { res ->
                res.onSuccess { onFeedback("Profile photo updated") }
                    .onFailure { onFeedback(it.localizedMessage ?: "Failed to update photo") }
            }
        }
    }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateProfilePhoto(uri, isCover = true) { res ->
                res.onSuccess { onFeedback("Cover banner updated") }
                    .onFailure { onFeedback(it.localizedMessage ?: "Failed to update cover") }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("profile_tab"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) {
                    if (!profile?.coverUri.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.coverUri,
                            contentDescription = "Profile cover photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_arena),
                            contentDescription = "Default profile banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, MaterialTheme.colorScheme.surface)
                                )
                            )
                    )
                    OutlinedButton(
                        onClick = {
                            coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .height(48.dp)
                            .testTag("profile_cover_photo_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cover Photo", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (!profile?.avatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = profile?.avatarUri,
                                contentDescription = stringResource(R.string.cd_creator_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, HgRed, CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_harsh_avatar),
                                contentDescription = stringResource(R.string.cd_creator_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, HgRed, CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayFullName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "@$handle • ${profile?.gamerTag ?: displayFullName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = user?.email ?: "squad113@harshgamer.app",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!profile?.bio.isNullOrBlank()) {
                        Text(
                            text = profile?.bio.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricTile(
                            label = "GAME & ROLE",
                            value = "${profile?.mainGame ?: "BGMI"} • ${profile?.role ?: "Assaulter"}",
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "DEVICE • K/D",
                            value = "${profile?.deviceName ?: "120FPS"} • ${profile?.targetKd ?: "5.0"}",
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_change_photo_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Change Photo", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        Button(
                            onClick = { showEditDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_details_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { onSubRouteChange(ProfileSubRoute.SQUAD) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_squad_hq_button"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("SQUAD HQ & STRATEGY NOTES", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = { onSubRouteChange(ProfileSubRoute.REDEEM_USER) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_redeem_center_button"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f))
        ) {
            Icon(
                imageVector = Icons.Filled.CardGiftcard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "REDEEM CODE (1K+ YT VIEWS)",
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = { onSubRouteChange(ProfileSubRoute.REDEEM_CREATOR) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_creator_redeem_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            val pendingBadge = if (uiState.isAdmin && uiState.pendingRedeemCount > 0) {
                " (${uiState.pendingRedeemCount} PENDING)"
            } else {
                ""
            }
            Text(
                text = "GIVE REDEEM CODE (CREATOR PANEL)$pendingBadge",
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = { onSubRouteChange(ProfileSubRoute.SETTINGS) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_settings_button"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Filled.Settings, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            val themeModeTag = if (uiState.isDarkTheme) "BLACK" else "WHITE"
            Text("APP SETTINGS ($themeModeTag)", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = { onSubRouteChange(ProfileSubRoute.HELP) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_help_center_button"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Icon(Icons.Filled.HelpOutline, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("HELP CENTER", style = MaterialTheme.typography.labelLarge)
        }

        CommunityLinksCard(onFeedback = onFeedback)

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = HgRed,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("LOGOUT", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            current = uiState.playerProfile,
            fallbackName = user?.displayName ?: "Squad113_Striker",
            fallbackUsername = user?.username ?: "player113",
            onDismiss = { showEditDialog = false },
            onSave = { username, fullName, tag, game, role, device, targetKd, bio ->
                viewModel.updateProfile(username, fullName, tag, game, role, device, targetKd, bio) { res ->
                    res.onSuccess {
                        showEditDialog = false
                        onFeedback("Profile updated!")
                    }.onFailure {
                        onFeedback(it.localizedMessage ?: "Profile update failed")
                    }
                }
            }
        )
    }
}
