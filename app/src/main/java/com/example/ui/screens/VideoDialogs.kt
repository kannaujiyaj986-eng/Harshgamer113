package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.repository.Video
import com.example.ui.VideoUploadState
import com.example.ui.components.CyberStatusBadge
import com.example.ui.theme.HgRed

val UPLOAD_VIDEO_CATEGORIES = listOf("Montages", "Sensitivity Guides", "Live Streams", "Shorts")

@Composable
fun EditVideoDialog(
    video: Video,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, category: String, thumbUrl: String) -> Unit
) {
    var title by remember { mutableStateOf(video.title) }
    var description by remember { mutableStateOf(video.description) }
    var selectedCategory by remember {
        mutableStateOf(video.category.ifBlank { UPLOAD_VIDEO_CATEGORIES.first() })
    }
    var thumbUrl by remember { mutableStateOf(video.thumbUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("EDIT VIDEO DETAILS", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .testTag("edit_video_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UPLOAD_VIDEO_CATEGORIES) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Video Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_video_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = thumbUrl,
                    onValueChange = { thumbUrl = it },
                    label = { Text("Thumbnail URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, description, selectedCategory, thumbUrl) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("confirm_edit_video_button")
            ) {
                Text("SAVE CHANGES")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UploadVideoDialog(
    uploadState: VideoUploadState,
    onDismiss: () -> Unit,
    onUpload: (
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
        uploadPreset: String
    ) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("hg113_cloudinary", Context.MODE_PRIVATE) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isShort by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(UPLOAD_VIDEO_CATEGORIES.first()) }
    // 0 = App Vault (Local MP4 Instant), 1 = Cloudinary Cloud, 2 = TeraBox 1TB / Web URL
    var storageIndex by remember { mutableIntStateOf(0) }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedThumbUri by remember { mutableStateOf<Uri?>(null) }
    var directVideoUrl by remember { mutableStateOf("") }
    var directThumbUrl by remember { mutableStateOf("") }
    var cloudName by remember { mutableStateOf(prefs.getString("cloud_name", "") ?: "") }
    var uploadPreset by remember { mutableStateOf(prefs.getString("upload_preset", "hg_videos") ?: "hg_videos") }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedVideoUri = uri
    }

    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedThumbUri = uri
    }

    val storageMode = when (storageIndex) {
        1 -> "CLOUDINARY"
        2 -> "LINK"
        else -> "LOCAL"
    }

    val hasMediaOrUrl = selectedVideoUri != null || directVideoUrl.isNotBlank()
    val canSubmit = !uploadState.isUploading && title.isNotBlank() && hasMediaOrUrl

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("UPLOAD / PUBLISH VIDEO", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Video Format",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isShort,
                        onClick = {
                            isShort = false
                            if (selectedCategory == "Shorts") selectedCategory = "Montages"
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Video (16:9)")
                    }
                    SegmentedButton(
                        selected = isShort,
                        onClick = {
                            isShort = true
                            selectedCategory = "Shorts"
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("upload_short_toggle")
                    ) {
                        Text("Short (#Shorts)")
                    }
                }

                if (!isShort) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(UPLOAD_VIDEO_CATEGORIES.filterNot { it == "Shorts" }) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                Text(
                    text = "Storage Destination",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("App Vault", "Cloudinary", "TeraBox 1TB").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = storageIndex == idx,
                            onClick = { storageIndex = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                            modifier = Modifier.testTag("storage_mode_$idx")
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isShort) "Short Title (#Shorts)" else "Video Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_video_title_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Tags") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                if (storageIndex != 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            enabled = !uploadState.isUploading,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_video_button")
                        ) {
                            Icon(Icons.Filled.VideoFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedVideoUri != null) "MP4 Ready" else "Pick Video")
                        }

                        OutlinedButton(
                            onClick = {
                                thumbPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            enabled = !uploadState.isUploading,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_thumb_button")
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedThumbUri != null) "Thumb Ready" else "Pick Thumb")
                        }
                    }
                }

                if (selectedThumbUri != null) {
                    AsyncImage(
                        model = selectedThumbUri,
                        contentDescription = "Selected thumbnail preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                }

                if (selectedVideoUri != null) {
                    val modeLabel = if (storageIndex == 1 && cloudName.isNotBlank()) "CLOUDINARY" else "INSTANT APP VAULT"
                    CyberStatusBadge(
                        label = "$modeLabel • ${selectedVideoUri?.lastPathSegment ?: "MP4 CLIP"}",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        icon = Icons.Filled.VideoFile
                    )
                }

                if (storageIndex == 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cloudName,
                            onValueChange = { cloudName = it },
                            label = { Text("Cloudinary Cloud") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = uploadPreset,
                            onValueChange = { uploadPreset = it },
                            label = { Text("Preset") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (storageIndex == 2) {
                    CyberStatusBadge(
                        label = "TERABOX 1 TB FREE CLOUD",
                        accentColor = MaterialTheme.colorScheme.primary,
                        icon = Icons.Filled.Cloud
                    )
                    Text(
                        text = "Upload large MP4 files up to TeraBox's 1 TB free storage plan on terabox.com, then paste the share link below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.terabox.com")))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_terabox_upload_button")
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("OPEN TERABOX 1 TB STORAGE", style = MaterialTheme.typography.labelLarge)
                    }
                }

                OutlinedTextField(
                    value = directVideoUrl,
                    onValueChange = { directVideoUrl = it },
                    label = {
                        Text(
                            if (storageIndex == 2) "Paste TeraBox / MP4 / YouTube Link"
                            else "Or Paste TeraBox / MP4 / YouTube URL"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_video_url_input")
                )

                OutlinedTextField(
                    value = directThumbUrl,
                    onValueChange = { directThumbUrl = it },
                    label = { Text("Thumbnail URL (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uploadState.isUploading) {
                    val label = if (storageIndex == 1 && cloudName.isNotBlank()) {
                        "Uploading to Cloudinary... ${uploadState.progressPercent}%"
                    } else {
                        "Saving video to App Vault... ${uploadState.progressPercent}%"
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { (uploadState.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (!uploadState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = uploadState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HgRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    prefs.edit()
                        .putString("cloud_name", cloudName.trim())
                        .putString("upload_preset", uploadPreset.trim())
                        .apply()
                    onUpload(
                        title,
                        description,
                        if (isShort) "Shorts" else selectedCategory,
                        isShort,
                        storageMode,
                        selectedVideoUri,
                        selectedThumbUri,
                        directVideoUrl,
                        directThumbUrl,
                        cloudName,
                        uploadPreset
                    )
                },
                enabled = canSubmit,
                modifier = Modifier.testTag("confirm_upload_video_button")
            ) {
                Text(if (selectedVideoUri != null) "UPLOAD & SAVE" else "PUBLISH")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !uploadState.isUploading
            ) {
                Text("Cancel")
            }
        }
    )
}
