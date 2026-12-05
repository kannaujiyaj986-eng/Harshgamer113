package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.Video
import com.example.ui.components.CyberStatusBadge
import com.example.ui.theme.HgRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatUploadDate(epochMillis: Long): String {
    if (epochMillis <= 0L) return "Recent"
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

fun isExternalWebVideoLink(url: String): Boolean {
    val lower = url.lowercase()
    return lower.contains("youtube.com") ||
        lower.contains("youtu.be") ||
        lower.contains("terabox") ||
        lower.contains("1024terabox") ||
        (!lower.contains(".mp4") && !lower.contains(".webm") && !lower.contains(".m3u8") &&
            !lower.startsWith("content://") && !lower.startsWith("file://") &&
            !lower.contains("res.cloudinary.com"))
}

@Composable
fun VideoPlayerDialog(
    video: Video,
    upNextVideos: List<Video> = emptyList(),
    onSelectVideo: (Video) -> Unit = {},
    onToggleLike: (Video) -> Unit = {},
    onToggleSave: (Video) -> Unit = {},
    onDismiss: () -> Unit,
    onShare: (Video) -> Unit
) {
    val context = LocalContext.current
    val isWebOnlyLink = remember(video.id, video.videoUrl) { isExternalWebVideoLink(video.videoUrl) }
    var isBuffering by remember(video.id) { mutableStateOf(!isWebOnlyLink) }
    var playbackError by remember(video.id) { mutableStateOf<String?>(null) }
    var expandDescription by remember(video.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("video_player_dialog"),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CyberStatusBadge(
                            label = video.category.uppercase(),
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                        CyberStatusBadge(
                            label = video.storageType,
                            accentColor = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_video_player_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close video player"
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isWebOnlyLink && playbackError == null) {
                        key(video.id) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val controller = MediaController(ctx)
                                        controller.setAnchorView(this)
                                        setMediaController(controller)
                                        setVideoURI(Uri.parse(video.videoUrl))
                                        setOnPreparedListener { mp ->
                                            isBuffering = false
                                            mp.isLooping = false
                                            start()
                                        }
                                        setOnErrorListener { _, what, extra ->
                                            isBuffering = false
                                            playbackError = "Unable to play stream natively (code $what/$extra). You can open externally."
                                            true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                        }
                        if (isBuffering) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        if (video.thumbUrl.isNotBlank()) {
                            AsyncImage(
                                model = video.thumbUrl,
                                contentDescription = video.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_arena),
                                contentDescription = video.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayCircle,
                                    contentDescription = null,
                                    tint = HgRed,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = playbackError ?: when (video.storageType) {
                                        "TERABOX" -> "TeraBox 1TB Cloud Video Link"
                                        "YOUTUBE" -> "YouTube Video / Channel Stream"
                                        else -> "External Web Video Stream"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Creator: ${video.uploadedBy}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${video.viewsLabel} • ${formatUploadDate(video.createdAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // YouTube-style Like, Save, Share bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onToggleLike(video) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("player_like_video_button"),
                        border = BorderStroke(
                            1.dp,
                            if (video.isLiked) HgRed else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Icon(
                            imageVector = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Like video",
                            tint = if (video.isLiked) HgRed else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${video.likesCount}", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { onToggleSave(video) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("player_save_video_button"),
                        border = BorderStroke(
                            1.dp,
                            if (video.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Icon(
                            imageVector = if (video.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Save video",
                            tint = if (video.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (video.isSaved) "Saved" else "Save", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { onShare(video) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("player_share_video_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", maxLines = 1)
                    }
                }

                if (video.description.isNotBlank()) {
                    Column {
                        Text(
                            text = video.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (expandDescription) 20 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (video.description.length > 75) {
                            TextButton(
                                onClick = { expandDescription = !expandDescription },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(if (expandDescription) "Show less" else "More...")
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val safeUrl = video.videoUrl.ifBlank { "https://youtube.com/@harshgamer-113" }
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("player_open_external_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HgRed,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("OPEN EXTERNAL LINK", style = MaterialTheme.typography.labelLarge)
                }

                val queue = upNextVideos.filter { it.id != video.id }.take(4)
                if (queue.isNotEmpty()) {
                    Text(
                        text = "UP NEXT",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    queue.forEach { nextItem ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectVideo(nextItem) }
                                .testTag("up_next_video_${nextItem.id}"),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(84.dp)
                                        .height(50.dp)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (nextItem.thumbUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = nextItem.thumbUrl,
                                            contentDescription = nextItem.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.PlayCircle,
                                            contentDescription = null,
                                            tint = HgRed
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nextItem.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${nextItem.uploadedBy} • ${nextItem.viewsLabel} • ${nextItem.duration}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
