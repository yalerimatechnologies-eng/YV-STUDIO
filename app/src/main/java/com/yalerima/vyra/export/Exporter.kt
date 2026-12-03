package com.yalerima.vyra.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.yalerima.vyra.data.Clip
import java.io.File

@OptIn(UnstableApi::class)
class Exporter(private val context: Context) {
    private var transformer: Transformer? = null
    private val holder = ProgressHolder()

    fun start(clips: List<Clip>, targetHeight: Int?, out: File, onComplete: () -> Unit, onFailure: (String) -> Unit) {
        val videoEffects: List<Effect> =
            if (targetHeight != null) listOf(Presentation.createForHeight(targetHeight)) else emptyList()
        val items = clips.map { c ->
            val mediaItem = MediaItem.Builder()
                .setUri(c.uri)
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(c.startMs)
                        .setEndPositionMs(c.endMs)
                        .build()
                )
                .build()
            EditedMediaItem.Builder(mediaItem).setEffects(Effects(emptyList(), videoEffects)).build()
        }
        val composition = Composition.Builder(EditedMediaItemSequence(items)).build()
        val t = Transformer.Builder(context)
            .setVideoMimeType(MimeTypes.VIDEO_H264)
            .setAudioMimeType(MimeTypes.AUDIO_AAC)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    transformer = null
                    onComplete()
                }
                override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                    transformer = null
                    out.delete()
                    onFailure(exportException.message ?: "unknown error")
                }
            })
            .build()
        transformer = t
        t.start(composition, out.absolutePath)
    }

    fun progress(): Int? {
        val t = transformer ?: return null
        return if (t.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE) holder.progress else null
    }

    fun cancel() {
        transformer?.cancel()
        transformer = null
    }

    companion object {
        fun saveToGallery(context: Context, file: File, displayName: String): Uri? {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "$displayName.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/YVStudio")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            return try {
                resolver.openOutputStream(uri)!!.use { o -> file.inputStream().use { it.copyTo(o) } }
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                file.delete()
                uri
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                null
            }
        }
    }
}
