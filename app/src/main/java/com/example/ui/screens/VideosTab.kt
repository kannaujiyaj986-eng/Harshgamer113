package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.Video
import com.example.ui.HarshgamerUiState
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.CyberStatusBadge
import com.example.ui.components.EmptyCyberState
import com.example.ui.theme.HgRed

private val VIDEO_CATEGORIES = listOf(
    "All",
    "Shorts",
    "My Videos",
    "Saved",
    "Montages",
    "Sensitivity Guides",
    "Live Streams"
)

@Composable
fun VideosTab(
    uiState: HarshgamerUiState,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSave: (Video) -> Unit,
    onToggleLike: (Video) -> Unit,
    onToggleAdminMode: () -> Unit,
    onWatchVideo: (Video) -> Unit,
    onShareVideo: (Video) -> Unit,
    onEditVideo: (
        videoId: String,
        title: String,
        desc: String,
        category: String,
        thumbUrl: String,
        onDone: (Result<Unit>) -> Unit
    ) -> Unit,
    onDeleteVideo: (String) -> Unit,
    onUploadVideo: (
        title: String,
        desc: String,
        category: String,
        isShort: Boolean,
        storageMode: String,
        videoUri: Uri?,
        thumbUri: Uri?,
        directVideoUrl: String,
        directThumbUrl: String,
        cloudName: String,
        uploadPreset: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onClearUploadError: () -> Unit,
    openUploadInitially: Boolean = false,
    onConsumeOpenUpload: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var feedMode by remember { mutableIntStateOf(0) } // 0 = Feed, 1 = Shorts
    var showUploadDialog by remember { mutableStateOf(false) }
    var playingVideoId by remember { mutableStateOf<String?>(null) }
    var editingVideo by remember { mutableStateOf<Video?>(null) }

    LaunchedEffect(openUploadInitially) {
        if (openUploadInitially) {
            onClearUploadError()
            showUploadDialog = true
            onConsumeOpenUpload()
        }
    }

    fun openVideoUrl(url: String) {
        val safeUrl = url.trim().ifBlank { "https://youtube.com/@harshgamer-113" }
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("videos_tab"),
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (uiState.currentUser != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        onClearUploadError()
                        showUploadDialog = true
                    },
                    icon = { Icon(Icons.Filled.CloudUpload, contentDescription = null) },
                    text = { Text("Upload Video", style = MaterialTheme.typography.labelLarge) },
                    containerColor = HgRed,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("upload_video_fab")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CyberSectionHeader(
                    title = "Harshgamer113 YouTube Hub",
                    subtitle = "Feed, Shorts, search & instant MP4 / Cloud uploads",
                    actionLabel = if (uiState.isAdmin) "Admin ON" else "Admin",
                    onActionClick = onToggleAdminMode
                )

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_feed_mode_switcher")
                ) {
                    SegmentedButton(
                        selected = feedMode == 0,
                        onClick = { feedMode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("videos_mode_feed")
                    ) {
                        Text("Video Feed", style = MaterialTheme.typography.labelLarge)
                    }
                    SegmentedButton(
                        selected = feedMode == 1,
                        onClick = { feedMode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("videos_mode_shorts")
                    ) {
                        Text("Shorts", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (feedMode == 1) {
                val query = uiState.videoSearchQuery.trim()
                val shortsList = uiState.videos.filter { video ->
                    (video.isShort || video.category.equals("Shorts", ignoreCase = true)) &&
                        (query.isBlank() ||
                            video.title.contains(query, ignoreCase = true) ||
                            video.uploadedBy.contains(query, ignoreCase = true))
                }
                ShortsFeed(
                    shorts = shortsList,
                    onWatchShort = onWatchVideo,
                    onToggleLike = onToggleLike,
                    onToggleSave = onToggleSave,
                    onShare = onShareVideo,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 92.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, HgRed.copy(alpha = 0.5f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_arena),
                                    contentDescription = "Harshgamer113 YouTube channel banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                                    MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CyberStatusBadge(
                                            label = "YOUTUBE • @HARSHGAMER-113",
                                            accentColor = HgRed,
                                            icon = Icons.Filled.PlayArrow
                                        )
                                        if (uiState.isAdmin) {
                                            CyberStatusBadge(
                                                label = "ADMIN",
                                                accentColor = MaterialTheme.colorScheme.tertiary,
                                                icon = Icons.Filled.AdminPanelSettings
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Upload instant App Vault MP4s, Cloudinary clips, or TeraBox 1TB links.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Button(
                                        onClick = { openVideoUrl("https://youtube.com/@harshgamer-113") },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("videos_open_channel_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = HgRed,
                                            contentColor = MaterialTheme.colorScheme.onSecondary
                                        )
                                    ) {
                                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("OPEN YOUTUBE CHANNEL", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = uiState.videoSearchQuery,
                            onValueChange = onSearchQueryChange,
                            label = { Text("Search videos, Shorts, creators or tags") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (uiState.videoSearchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("video_search_input")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(VIDEO_CATEGORIES) { cat ->
                                FilterChip(
                                    selected = uiState.selectedVideoCategory == cat,
                                    onClick = { onSelectCategory(cat) },
                                    label = { Text(cat) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("video_filter_${cat.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }

                    if (uiState.filteredVideos.isEmpty()) {
                        item {
                            EmptyCyberState(
                                icon = Icons.Filled.VideoLibrary,
                                title = "No Videos Found",
                                hint = "Clear your search, switch filters, or tap Upload Video to publish a clip."
                            )
                        }
                    } else {
                        items(uiState.filteredVideos, key = { it.id }) { video ->
                            val canManage = uiState.isAdmin ||
                                (uiState.currentUser != null &&
                                    video.ownerEmail.equals(uiState.currentUser.email, ignoreCase = true))
                            YouTubeVideoCard(
                                video = video,
                                canManage = canManage,
                                onWatchClick = {
                                    onWatchVideo(video)
                                    playingVideoId = video.id
                                },
                                onToggleLike = { onToggleLike(video) },
                                onToggleSave = { onToggleSave(video) },
                                onShareClick = { onShareVideo(video) },
                                onEditClick = { editingVideo = video },
                                onDeleteClick = { onDeleteVideo(video.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    val activeVideo = playingVideoId?.let { id -> uiState.videos.firstOrNull { it.id == id } }
    activeVideo?.let { active ->
        VideoPlayerDialog(
            video = active,
            upNextVideos = uiState.videos,
            onSelectVideo = { next ->
                onWatchVideo(next)
                playingVideoId = next.id
            },
            onToggleLike = onToggleLike,
            onToggleSave = onToggleSave,
            onDismiss = { playingVideoId = null },
            onShare = onShareVideo
        )
    }

    editingVideo?.let { target ->
        EditVideoDialog(
            video = target,
            onDismiss = { editingVideo = null },
            onSave = { title, desc, cat, thumbUrl ->
                onEditVideo(target.id, title, desc, cat, thumbUrl) { res ->
                    if (res.isSuccess) editingVideo = null
                }
            }
        )
    }

    if (showUploadDialog) {
        UploadVideoDialog(
            uploadState = uiState.videoUploadState,
            onDismiss = {
                if (!uiState.videoUploadState.isUploading) {
                    showUploadDialog = false
                }
            },
            onUpload = { title, desc, cat, isShort, storageMode, vUri, tUri, vUrl, tUrl, cloud, preset ->
                onUploadVideo(title, desc, cat, isShort, storageMode, vUri, tUri, vUrl, tUrl, cloud, preset) {
                    showUploadDialog = false
                }
            }
        )
    }
}

@Composable
private fun YouTubeVideoCard(
    video: Video,
    canManage: Boolean,
    onWatchClick: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onShareClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            // 16:9 YouTube Widescreen Thumbnail + Duration Pill + Storage Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
                    .clickable(onClick = onWatchClick)
            ) {
                if (video.thumbUrl.isNotBlank()) {
                    AsyncImage(
                        model = video.thumbUrl,
                        contentDescription = "Thumbnail for ${video.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_tournament_banner),
                        contentDescription = "Thumbnail for ${video.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircle,
                            contentDescription = "Play video",
                            tint = HgRed,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                // Top-left storage/category pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (video.isShort) {
                        CyberStatusBadge(label = "SHORTS", accentColor = HgRed)
                    } else {
                        CyberStatusBadge(label = video.category.uppercase(), accentColor = MaterialTheme.colorScheme.primary)
                    }
                    CyberStatusBadge(label = video.storageType, accentColor = MaterialTheme.colorScheme.tertiary)
                }

                // Bottom-right YouTube duration badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.82f)
                ) {
                    Text(
                        text = video.duration,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Metadata + Actions Row
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HgRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = video.uploadedBy.take(1).uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onWatchClick)
                    ) {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${video.uploadedBy} • ${video.viewsLabel} • ${formatUploadDate(video.createdAt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("like_video_${video.id}")
                        ) {
                            Icon(
                                imageVector = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like video",
                                tint = if (video.isLiked) HgRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${video.likesCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("save_video_${video.id}")
                        ) {
                            Icon(
                                imageVector = if (video.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Save video",
                                tint = if (video.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onShareClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("share_video_${video.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share video",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (canManage) {
                            IconButton(
                                onClick = onEditClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_video_${video.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit video",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onDeleteClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("delete_video_${video.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete video",
                                    tint = HgRed
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onWatchClick,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("watch_video_${video.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HgRed,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WATCH", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
