/*
 * Kanade for Android
 * Licensed Under GPL-3.0
 */

package com.nikhil.yt.utils

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.net.toUri
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object AudioExportHelper {

    private const val KANADE_FOLDER = "Kanade"
    private val ILLEGAL_FILENAME_CHARS = Regex("[\\\\/:*?\"<>|]")

    /**
     * Sanitizes a filename by replacing illegal filesystem characters with underscores
     * and collapsing redundant whitespace.
     */
    fun sanitizeFileName(name: String): String {
        val cleaned = name
            .replace(ILLEGAL_FILENAME_CHARS, "_")
            .replace(Regex("\\s+"), " ")
            .trim()
            .trim('.')
        return cleaned.ifBlank { "Kanade_Track" }
    }

    /**
     * Resolves file extension and MediaStore-compatible MIME type from format metadata.
     */
    fun resolveExtensionAndMimeType(
        formatMimeType: String?,
        codecs: String? = null,
    ): Pair<String, String> {
        val mime = formatMimeType?.lowercase()?.substringBefore(';')?.trim().orEmpty()
        val codec = codecs?.lowercase().orEmpty()

        return when {
            mime == "audio/mpeg" || mime == "audio/mp3" || codec.contains("mp3") ->
                "mp3" to "audio/mpeg"

            mime == "audio/ogg" || mime == "audio/opus" ||
                (mime == "audio/webm" && codec.contains("opus")) ||
                codec.contains("opus") ->
                "opus" to "audio/ogg"

            mime == "audio/mp4" || mime == "audio/m4a" || codec.contains("mp4a") ->
                "m4a" to "audio/mp4"

            else ->
                "m4a" to "audio/mp4"
        }
    }

    /**
     * Exports an audio stream to shared device storage under Music/Kanade/ using MediaStore
     * (API 29+) or public Music directory fallback (API 28 and below).
     *
     * On any failure, deletes the incomplete MediaStore/file entry and returns null.
     */
    fun exportStreamToMediaStore(
        context: Context,
        title: String,
        artist: String?,
        album: String?,
        mimeType: String,
        extension: String,
        writeBytes: (OutputStream) -> Unit,
    ): Uri? {
        val safeTitle = sanitizeFileName(title)
        val safeArtist = artist?.takeIf { it.isNotBlank() }?.let(::sanitizeFileName)
        val baseName = if (safeArtist != null) "$safeArtist - $safeTitle" else safeTitle
        val displayName = "$baseName.$extension"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            exportViaMediaStoreQ(
                context = context,
                displayName = displayName,
                title = title,
                artist = artist,
                album = album,
                mimeType = mimeType,
                writeBytes = writeBytes,
            )
        } else {
            exportLegacyExternalStorage(
                context = context,
                displayName = displayName,
                mimeType = mimeType,
                writeBytes = writeBytes,
            )
        }
    }

    private fun exportViaMediaStoreQ(
        context: Context,
        displayName: String,
        title: String,
        artist: String?,
        album: String?,
        mimeType: String,
        writeBytes: (OutputStream) -> Unit,
    ): Uri? {
        val resolver = context.contentResolver
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val relativePath = "${Environment.DIRECTORY_MUSIC}/$KANADE_FOLDER"

        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Audio.Media.MIME_TYPE, mimeType)
            put(MediaStore.Audio.Media.TITLE, title)
            if (!artist.isNullOrBlank()) {
                put(MediaStore.Audio.Media.ARTIST, artist)
            }
            if (!album.isNullOrBlank()) {
                put(MediaStore.Audio.Media.ALBUM, album)
            }
            put(MediaStore.Audio.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Audio.Media.IS_MUSIC, 1)
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }

        val insertedUri = try {
            resolver.insert(collection, values)
        } catch (e: Exception) {
            Timber.e(e, "Failed to insert MediaStore audio entry for %s", displayName)
            return null
        } ?: run {
            Timber.e("MediaStore insert returned null for %s", displayName)
            return null
        }

        return try {
            val outputStream = resolver.openOutputStream(insertedUri)
                ?: throw IllegalStateException("openOutputStream returned null for $insertedUri")

            outputStream.use { stream ->
                writeBytes(stream)
                stream.flush()
            }

            val publishValues = ContentValues().apply {
                put(MediaStore.Audio.Media.IS_PENDING, 0)
            }
            resolver.update(insertedUri, publishValues, null, null)
            insertedUri
        } catch (e: Exception) {
            Timber.e(e, "Failed writing audio stream to MediaStore URI %s; deleting incomplete entry", insertedUri)
            runCatching { resolver.delete(insertedUri, null, null) }
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun exportLegacyExternalStorage(
        context: Context,
        displayName: String,
        mimeType: String,
        writeBytes: (OutputStream) -> Unit,
    ): Uri? {
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        val kanadeDir = File(musicDir, KANADE_FOLDER)
        if (!kanadeDir.exists() && !kanadeDir.mkdirs()) {
            Timber.e("Failed to create legacy Music/Kanade directory: %s", kanadeDir.absolutePath)
            return null
        }

        val targetFile = resolveUniqueFile(kanadeDir, displayName)
        return try {
            FileOutputStream(targetFile).use { stream ->
                writeBytes(stream)
                stream.flush()
            }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(targetFile.absolutePath),
                arrayOf(mimeType),
                null,
            )
            Uri.fromFile(targetFile)
        } catch (e: Exception) {
            Timber.e(e, "Failed writing legacy audio file %s; deleting partial file", targetFile.absolutePath)
            runCatching { targetFile.delete() }
            null
        }
    }

    private fun resolveUniqueFile(directory: File, displayName: String): File {
        var candidate = File(directory, displayName)
        if (!candidate.exists()) return candidate

        val dotIndex = displayName.lastIndexOf('.')
        val stem = if (dotIndex > 0) displayName.substring(0, dotIndex) else displayName
        val ext = if (dotIndex > 0) displayName.substring(dotIndex) else ""

        var counter = 1
        while (candidate.exists()) {
            candidate = File(directory, "$stem ($counter)$ext")
            counter++
        }
        return candidate
    }

    /**
     * Checks whether a stored content:// or file:// URI still exists and is readable.
     */
    fun isUriReadable(context: Context, uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return false
        return runCatching {
            val uri = uriString.toUri()
            when (uri.scheme?.lowercase()) {
                "file" -> uri.path?.let { File(it).let { f -> f.exists() && f.canRead() && f.length() > 0L } } ?: false
                "content" -> {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                        afd.length != 0L
                    } ?: false
                }
                else -> false
            }
        }.getOrDefault(false)
    }

    /**
     * Deletes a previously exported MediaStore or file URI, ignoring missing entries.
     */
    fun deleteExportedUri(context: Context, uriString: String?) {
        if (uriString.isNullOrBlank()) return
        runCatching {
            val uri = uriString.toUri()
            when (uri.scheme?.lowercase()) {
                "file" -> uri.path?.let { File(it).delete() }
                "content" -> context.contentResolver.delete(uri, null, null)
            }
        }.onFailure { e ->
            Timber.w(e, "Failed to delete exported URI: %s", uriString)
        }
    }
}
