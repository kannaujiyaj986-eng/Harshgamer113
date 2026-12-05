package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.Video
import com.example.ui.components.CyberStatusBadge
import com.example.ui.components.EmptyCyberState
import com.example.ui.theme.HgRed
import kotlinx.coroutines.launch

@Composable
fun ShortsFeed(
    shorts: List<Video>,
    onWatchShort: (Video) -> Unit,
    onToggleLike: (Video) -> Unit,
    onToggleSave: (Video) -> Unit,
    onShare: (Video) -> Unit,
    modifier: Modifier = Modifier
) {
    if (shorts.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyCyberState(
                icon = Icons.Filled.PlayCircle,
                title = "No Shorts Yet",
                hint = "Tap Upload Video and select YouTube Short (#Shorts) to publish vertical highlights."
            )
        }
        return
    }

    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { shorts.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage, shorts.size) {
        shorts.getOrNull(pagerState.currentPage)?.let { current ->
            onWatchShort(current)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shorts_quick_jump_row"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(shorts, key = { _, item -> item.id }) { index, item ->
                val shortChipLabel = "${index + 1}. ${item.title.take(18)}${if (item.title.length > 18) "…" else ""}"
                FilterChip(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    label = { Text(shortChipLabel, maxLines = 1) },
                    modifier = Modifier.testTag("short_jump_chip_$index")
                )
            }
        }

        VerticalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("shorts_vertical_pager")
        ) { pageIndex ->
        val video = shorts[pageIndex]
        val isActivePage = pagerState.currentPage == pageIndex
        val isPlayableStream = remember(video.videoUrl) { !isExternalWebVideoLink(video.videoUrl) }
        var playbackError by remember(video.id) { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(MaterialTheme.shapes.large)
                .background(Color.Black)
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                .testTag("short_card_${video.id}")
        ) {
            if (isPlayableStream && isActivePage && !playbackError) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            setVideoURI(Uri.parse(video.videoUrl))
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                start()
                            }
                            setOnErrorListener { _, _, _ ->
                                playbackError = true
                                true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                if (video.thumbUrl.isNotBlank()) {
                    AsyncImage(
                        model = video.thumbUrl,
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_arena),
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.90f)
                            )
                        )
                    )
            )

            // Top badges + swipe hint
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CyberStatusBadge(
                        label = "SHORTS • ${video.duration}",
                        accentColor = HgRed,
                        icon = Icons.Filled.PlayArrow
                    )
                    CyberStatusBadge(
                        label = video.storageType,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${pageIndex + 1}/${shorts.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }

            // Center Play/Open trigger for web links or fallback
            if (!isPlayableStream || playbackError) {
                Button(
                    onClick = {
                        val safe = video.videoUrl.trim().ifBlank { "https://youtube.com/@harshgamer-113" }
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .height(48.dp)
                        .testTag("short_open_button_${video.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HgRed.copy(alpha = 0.92f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    val ctaLabel = if (video.storageType.equals("YOUTUBE", ignoreCase = true)) {
                        "WATCH ON @HARSHGAMER-113 SHORTS"
                    } else {
                        "WATCH SHORT"
                    }
                    Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
                }
            }

            // Right-side YouTube Shorts vertical action rail
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (pageIndex > 0) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        IconButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage(pageIndex - 1) } },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowUp,
                                contentDescription = "Previous Short",
                                tint = Color.White
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, if (video.isLiked) HgRed else Color.White.copy(alpha = 0.2f))
                    ) {
                        IconButton(
                            onClick = { onToggleLike(video) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("short_like_${video.id}")
                        ) {
                            Icon(
                                imageVector = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like Short",
                                tint = if (video.isLiked) HgRed else Color.White
                            )
                        }
                    }
                    Text(
                        text = "${video.likesCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        IconButton(
                            onClick = { onToggleSave(video) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("short_save_${video.id}")
                        ) {
                            Icon(
                                imageVector = if (video.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Save Short",
                                tint = if (video.isSaved) MaterialTheme.colorScheme.primary else Color.White
                            )
                        }
                    }
                    Text(
                        text = if (video.isSaved) "Saved" else "Save",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        IconButton(
                            onClick = { onShare(video) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("short_share_${video.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share Short",
                                tint = Color.White
                            )
                        }
                    }
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }

                if (pageIndex < shorts.lastIndex) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        IconButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage(pageIndex + 1) } },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Next Short",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom creator metadata
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.78f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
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
                    Text(
                        text = "@${video.uploadedBy} • ${video.viewsLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    }
}
