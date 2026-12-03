package com.yalerima.vyra.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.Composition
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.yalerima.vyra.data.Clip
import com.yalerima.vyra.export.Exporter
import com.yalerima.vyra.media.MediaUtil
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
fun EditorScreen(
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val exo = remember(ctx) { ExoPlayer.Builder(ctx).build() }
    val exporter = remember(ctx) { Exporter(ctx) }

    var clips by remember { mutableStateOf<List<Clip>>(emptyList()) }
    var selected by remember { mutableIntStateOf(0) }
    var exportProgress by remember { mutableIntStateOf(-1) }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(OpenMultipleDocuments()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val imported = uris.mapNotNull { uri ->
                runCatching {
                    ctx.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    MediaUtil.getClip(ctx, uri)
                }.getOrNull()
            }
            if (imported.isNotEmpty()) {
                clips = clips + imported
                selected = clips.size - 1
            }
        }
    }

    fun commit(updated: List<Clip>) {
        clips = updated
        selected = selected.coerceIn(0, (updated.size - 1).coerceAtLeast(0))
    }

    LaunchedEffect(clips) {
        exo.stop()
        exo.clearMediaItems()
        clips.forEach { clip ->
            val item = MediaItem.Builder()
                .setUri(clip.uri)
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(clip.startMs)
                        .setEndPositionMs(clip.endMs)
                        .build()
                )
                .build()
            exo.addMediaItem(item)
        }
        exo.prepare()
        if (clips.isNotEmpty()) exo.seekTo(selected.coerceIn(0, clips.lastIndex), 0L)
    }

    DisposableEffect(exo) {
        onDispose {
            exo.release()
        }
    }

    LaunchedEffect(exportProgress) {
        while (exportProgress >= 0) {
            delay(250)
            // Export progress is updated by the export listener.
        }
    }

    fun startExport() {
        if (clips.isEmpty() || exportProgress >= 0) return

        exportProgress = 0
        exportMessage = null

        exporter.start(
            clips = clips,
            onProgress = { progress ->
                exportProgress = progress
            },
            onComplete = { uri ->
                exportProgress = -1
                exportMessage = "Export completed: $uri"
            },
            onFailure = { error ->
                exportProgress = -1
                exportMessage = error.message ?: "Export failed"
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("YV Studio Editor") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { picker.launch(arrayOf("video/*", "audio/*", "image/*")) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add media")
                    }
                    IconButton(
                        onClick = { startExport() },
                        enabled = clips.isNotEmpty() && exportProgress < 0
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = "Export")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (clips.isEmpty()) {
                    Text("Import videos or images to begin editing")
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Movie,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Preview")
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            IconButton(onClick = {
                                if (exo.isPlaying) {
                                    exo.pause()
                                    isPlaying = false
                                } else {
                                    exo.play()
                                    isPlaying = true
                                }
                            }) {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or pause"
                                )
                            }
                            IconButton(onClick = {
                                exo.seekTo(0L)
                                exo.pause()
                                isPlaying = false
                            }) {
                                Icon(Icons.Rounded.Replay, contentDescription = "Restart")
                            }
                        }
                    }
                }
            }

            Text("Timeline", style = MaterialTheme.typography.titleMedium)

            if (clips.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No clips yet")
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(clips) { index, clip ->
                        Card(
                            onClick = {
                                selected = index
                                exo.seekTo(index, 0L)
                            },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected == index)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.width(116.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Movie,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    clip.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                                Text(
                                    "${clip.durationMs / 1000}s",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Row {
                                    IconButton(
                                        onClick = {
                                            if (index > 0) {
                                                val updated = clips.toMutableList()
                                                val item = updated.removeAt(index)
                                                updated.add(index - 1, item)
                                                commit(updated)
                                                selected = index - 1
                                            }
                                        },
                                        enabled = index > 0
                                    ) {
                                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Move left")
                                    }
                                    IconButton(
                                        onClick = {
                                            if (index < clips.lastIndex) {
                                                val updated = clips.toMutableList()
                                                val item = updated.removeAt(index)
                                                updated.add(index + 1, item)
                                                commit(updated)
                                                selected = index + 1
                                            }
                                        },
                                        enabled = index < clips.lastIndex
                                    ) {
                                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Move right")
                                    }
                                }
                            }
                        }
                    }
                }

                val sel = clips.getOrNull(selected)
                if (sel != null) {
                    Text("Trim selected clip", style = MaterialTheme.typography.titleSmall)

                    var trim by remember(sel) {
                        mutableStateOf(sel.startMs.toFloat()..sel.endMs.toFloat())
                    }

                    RangeSlider(
                        value = trim,
                        onValueChange = { trim = it },
                        valueRange = 0f..sel.durationMs.toFloat(),
                        onValueChangeFinished = {
                            val minLength = minOf(300L, sel.durationMs)
                            if (minLength > 0L) {
                                val s = trim.start.toLong()
                                    .coerceIn(0L, sel.durationMs - minLength)
                                val e = trim.endInclusive.toLong()
                                    .coerceIn(s + minLength, sel.durationMs)

                                if (e - s >= minLength) {
                                    commit(
                                        clips.toMutableList().also {
                                            it[selected] = sel.copy(startMs = s, endMs = e)
                                        }
                                    )
                                } else {
                                    trim = sel.startMs.toFloat()..sel.endMs.toFloat()
                                }
                            } else {
                                trim = sel.startMs.toFloat()..sel.endMs.toFloat()
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${trim.start.toLong() / 1000}s")
                        Text("${trim.endInclusive.toLong() / 1000}s")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val position = exo.currentPosition
                                val clip = clips.getOrNull(selected) ?: return@OutlinedButton
                                val splitAt = (clip.startMs + position)
                                    .coerceIn(clip.startMs + 1, clip.endMs - 1)

                                if (clip.endMs - clip.startMs > 2) {
                                    val updated = clips.toMutableList()
                                    updated.removeAt(selected)
                                    updated.add(
                                        selected,
                                        clip.copy(startMs = splitAt)
                                    )
                                    updated.add(
                                        selected,
                                        clip.copy(endMs = splitAt)
                                    )
                                    commit(updated)
                                }
                            },
                            enabled = sel.endMs - sel.startMs > 2
                        ) {
                            Icon(Icons.Rounded.ContentCut, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Split")
                        }

                        OutlinedButton(
                            onClick = {
                                val updated = clips.toMutableList()
                                updated.removeAt(selected)
                                commit(updated)
                            }
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }

            if (exportProgress >= 0) {
                LinearProgressIndicator(
                    progress = { (exportProgress / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Exporting: $exportProgress%")
            }

            exportMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = { picker.launch(arrayOf("video/*", "audio/*", "image/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Import Media")
            }

            Button(
                onClick = { startExport() },
                modifier = Modifier.fillMaxWidth(),
                enabled = clips.isNotEmpty() && exportProgress < 0
            ) {
                Icon(Icons.Rounded.FileDownload, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Export Video")
            }
        }
    }
}
