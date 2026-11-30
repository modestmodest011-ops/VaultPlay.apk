package com.example.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

data class ScannedAudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String,
    val genre: String,
    val composer: String,
    val releaseYear: Int,
    val trackNumber: Int,
    val folder: String,
    val filePath: String,
    val durationMs: Long,
    val durationFormatted: String,
    val format: String,
    val mimeType: String,
    val bitrateKbps: Int,
    val sizeBytes: Long,
    val sizeFormatted: String,
    val contentUri: String,
    val streamUrl: String
)

object AudioLibraryScanner {

    private const val STREAM_BASE_URL = "https://moonlit-trifle-74edc5.netlify.app/__vaultplay_local__/track/"

    private val audioExtensions = setOf(
        "mp3", "m4a", "aac", "wav", "flac", "ogg", "oga", "opus", "wma",
        "amr", "awb", "3gp", "3ga", "m4b", "m4p", "m4r", "aiff", "aif", "aifc",
        "alac", "mid", "midi", "kar", "rmi", "mp2", "mp1", "mpa", "ra", "ram",
        "ac3", "eac3", "dts", "wv", "ape", "mpc", "mp+", "tta", "spx",
        "dsf", "dff", "caf", "au", "snd", "mka", "webm", "mod", "xm", "s3m", "it",
        "qcp", "act"
    )

    private val audioContainerMimeTypes = setOf(
        "application/ogg",
        "application/x-ogg",
        "application/x-flac",
        "application/flac",
        "application/x-matroska",
        "application/vnd.rn-realmedia"
    )

    fun isSupportedAudioFile(extension: String, mimeType: String = ""): Boolean {
        val mimeLower = mimeType.trim().lowercase(Locale.US)
        if (mimeLower.startsWith("audio/")) return true
        if (mimeLower in audioContainerMimeTypes) return true
        val cleanExt = extension.trim().removePrefix(".").lowercase(Locale.US)
        return cleanExt.isNotEmpty() && cleanExt in audioExtensions
    }

    fun requiredAudioPermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun hasAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            requiredAudioPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun scanDeviceAudio(context: Context): List<ScannedAudioTrack> {
        if (!hasAudioPermission(context)) return emptyList()

        val tracksByKey = LinkedHashMap<String, ScannedAudioTrack>(2048)
        queryMediaStoreAudio(context, tracksByKey)
        queryMediaStoreFilesAudio(context, tracksByKey)
        scanPublicAudioDirectories(tracksByKey)

        return tracksByKey.values.sortedBy { it.title.lowercase(Locale.US) }
    }

    fun toJsonPayload(
        tracks: List<ScannedAudioTrack>,
        hasPermission: Boolean,
        autoScanEnabled: Boolean,
        isScanning: Boolean
    ): String {
        val root = JSONObject()
        root.put("hasPermission", hasPermission)
        root.put("autoScanEnabled", autoScanEnabled)
        root.put("isScanning", isScanning)
        root.put("count", tracks.size)

        val arr = JSONArray()
        for (track in tracks) {
            val obj = JSONObject()
            obj.put("id", track.id)
            obj.put("title", track.title)
            obj.put("artist", track.artist)
            obj.put("album", track.album)
            obj.put("albumArtist", track.albumArtist)
            obj.put("genre", track.genre)
            obj.put("composer", track.composer)
            obj.put("releaseYear", track.releaseYear)
            obj.put("trackNumber", track.trackNumber)
            obj.put("folder", track.folder)
            obj.put("filePath", track.filePath)
            obj.put("durationMs", track.durationMs)
            obj.put("duration", track.durationFormatted)
            obj.put("format", track.format)
            obj.put("mimeType", track.mimeType)
            obj.put("bitrateKbps", track.bitrateKbps)
            obj.put("sizeBytes", track.sizeBytes)
            obj.put("size", track.sizeFormatted)
            obj.put("contentUri", track.contentUri)
            obj.put("streamUrl", track.streamUrl)
            arr.put(obj)
        }
        root.put("tracks", arr)
        return root.toString()
    }

    private fun isExcludedSystemPath(pathLower: String): Boolean {
        return pathLower.contains("/.thumbnails/") ||
            pathLower.contains("/android/data/") ||
            pathLower.contains("/android/obb/") ||
            pathLower.startsWith("/system/") ||
            pathLower.startsWith("/product/") ||
            pathLower.startsWith("/vendor/")
    }

    private fun queryMediaStoreAudio(
        context: Context,
        tracksByKey: MutableMap<String, ScannedAudioTrack>
    ) {
        val projection = buildList {
            add(MediaStore.Audio.Media._ID)
            add(MediaStore.Audio.Media.TITLE)
            add(MediaStore.Audio.Media.DISPLAY_NAME)
            add(MediaStore.Audio.Media.ARTIST)
            add(MediaStore.Audio.Media.ALBUM)
            add(MediaStore.Audio.Media.YEAR)
            add(MediaStore.Audio.Media.TRACK)
            add(MediaStore.Audio.Media.COMPOSER)
            add(MediaStore.Audio.Media.DURATION)
            add(MediaStore.Audio.Media.MIME_TYPE)
            add(MediaStore.Audio.Media.SIZE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                add(MediaStore.Audio.Media.BITRATE)
                add(MediaStore.Audio.Media.ALBUM_ARTIST)
                add(MediaStore.Audio.Media.GENRE)
            }
            @Suppress("DEPRECATION")
            add(MediaStore.Audio.Media.DATA)
        }.toTypedArray()

        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val yearCol = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)
                val trackCol = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
                val composerCol = cursor.getColumnIndex(MediaStore.Audio.Media.COMPOSER)
                val durationCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
                val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else -1
                val bitrateCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.BITRATE)
                } else -1
                val albumArtistCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST)
                } else -1
                val genreCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
                } else -1
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    val rawTitle = if (titleCol >= 0) cursor.getString(titleCol).orEmpty() else ""
                    @Suppress("DEPRECATION")
                    val legacyDataPath = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                    val relPath = if (relPathCol >= 0) cursor.getString(relPathCol).orEmpty() else ""
                    val mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                    var sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                    val durationMs = if (durationCol >= 0) cursor.getLong(durationCol).coerceAtLeast(0L) else 0L
                    val rawBitrate = if (bitrateCol >= 0) cursor.getInt(bitrateCol) else 0
                    val releaseYear = if (yearCol >= 0) cursor.getInt(yearCol).coerceAtLeast(0) else 0
                    val rawTrack = if (trackCol >= 0) cursor.getInt(trackCol) else 0
                    val trackNumber = if (rawTrack > 0) rawTrack % 1000 else 0

                    val ext = displayName.substringAfterLast('.', "")
                        .ifBlank { legacyDataPath.substringAfterLast('.', "") }
                        .lowercase(Locale.US)

                    if (!isSupportedAudioFile(ext, mimeType)) {
                        continue
                    }

                    val pathLower = (legacyDataPath + "/" + relPath).lowercase(Locale.US)
                    if (isExcludedSystemPath(pathLower)) {
                        continue
                    }

                    if (sizeBytes <= 0L && legacyDataPath.isNotBlank()) {
                        val fileLen = runCatching { File(legacyDataPath).length() }.getOrDefault(0L)
                        if (fileLen <= 0L) continue
                        sizeBytes = fileLen
                    } else if (sizeBytes <= 0L) {
                        continue
                    }

                    val folder = when {
                        relPath.isNotBlank() -> relPath.trimEnd('/')
                        legacyDataPath.isNotBlank() -> File(legacyDataPath).parentFile?.name.orEmpty().ifBlank { "Device Storage" }
                        else -> "Device Storage"
                    }
                    val cleanTitle = rawTitle.trim()
                        .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                        ?: displayName.substringBeforeLast('.').ifBlank {
                            legacyDataPath.substringAfterLast('/').substringBeforeLast('.').ifBlank { "Track $id" }
                        }

                    val rawArtist = if (artistCol >= 0) cursor.getString(artistCol).orEmpty().trim() else ""
                    val cleanArtist = rawArtist
                        .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                        ?: "Unknown Artist"

                    val rawAlbum = if (albumCol >= 0) cursor.getString(albumCol).orEmpty().trim() else ""
                    val cleanAlbum = rawAlbum
                        .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                        ?: folder.substringAfterLast('/').ifBlank { "Device Audio" }

                    val albumArtist = if (albumArtistCol >= 0) {
                        cursor.getString(albumArtistCol).orEmpty().trim()
                            .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                            .orEmpty()
                    } else ""

                    val genre = if (genreCol >= 0) {
                        cursor.getString(genreCol).orEmpty().trim()
                            .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                            .orEmpty()
                    } else ""

                    val composer = if (composerCol >= 0) {
                        cursor.getString(composerCol).orEmpty().trim()
                            .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                            .orEmpty()
                    } else ""

                    val filePath = when {
                        legacyDataPath.isNotBlank() -> legacyDataPath
                        relPath.isNotBlank() && displayName.isNotBlank() -> "$relPath$displayName"
                        displayName.isNotBlank() -> displayName
                        else -> folder
                    }

                    val bitrateKbps = when {
                        rawBitrate > 1000 -> rawBitrate / 1000
                        rawBitrate > 0 -> rawBitrate
                        durationMs > 0 && sizeBytes > 0 -> ((sizeBytes * 8) / durationMs).toInt()
                        else -> 0
                    }

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    ).toString()

                    val format = resolveFormatLabel(ext, mimeType)
                    val dedupeKey = filePath.lowercase(Locale.US).ifBlank { contentUri }

                    tracksByKey[dedupeKey] = ScannedAudioTrack(
                        id = id,
                        title = cleanTitle,
                        artist = cleanArtist,
                        album = cleanAlbum,
                        albumArtist = albumArtist,
                        genre = genre,
                        composer = composer,
                        releaseYear = releaseYear,
                        trackNumber = trackNumber,
                        folder = folder,
                        filePath = filePath,
                        durationMs = durationMs,
                        durationFormatted = formatDuration(durationMs),
                        format = format,
                        mimeType = mimeType.ifBlank { mimeForExtension(ext) },
                        bitrateKbps = bitrateKbps,
                        sizeBytes = sizeBytes,
                        sizeFormatted = formatSize(sizeBytes),
                        contentUri = contentUri,
                        streamUrl = "$STREAM_BASE_URL$id"
                    )
                }
            }
        }
    }

    private fun queryMediaStoreFilesAudio(
        context: Context,
        tracksByKey: MutableMap<String, ScannedAudioTrack>
    ) {
        val projection = buildList {
            add(MediaStore.Files.FileColumns._ID)
            add(MediaStore.Files.FileColumns.TITLE)
            add(MediaStore.Files.FileColumns.DISPLAY_NAME)
            add(MediaStore.Files.FileColumns.MIME_TYPE)
            add(MediaStore.Files.FileColumns.SIZE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Files.FileColumns.RELATIVE_PATH)
                add(MediaStore.Files.FileColumns.DURATION)
            }
            @Suppress("DEPRECATION")
            add(MediaStore.Files.FileColumns.DATA)
        }.toTypedArray()

        val filesUri = MediaStore.Files.getContentUri("external")

        runCatching {
            context.contentResolver.query(
                filesUri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.TITLE)
                val nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
                val sizeCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Files.FileColumns.RELATIVE_PATH)
                } else -1
                val durationCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Files.FileColumns.DURATION)
                } else -1
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    val rawTitle = if (titleCol >= 0) cursor.getString(titleCol).orEmpty() else ""
                    @Suppress("DEPRECATION")
                    val legacyDataPath = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                    val relPath = if (relPathCol >= 0) cursor.getString(relPathCol).orEmpty() else ""
                    val mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                    val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                    val durationMs = if (durationCol >= 0) cursor.getLong(durationCol).coerceAtLeast(0L) else 0L

                    val ext = displayName.substringAfterLast('.', "")
                        .ifBlank { legacyDataPath.substringAfterLast('.', "") }
                        .lowercase(Locale.US)

                    if (!isSupportedAudioFile(ext, mimeType)) continue
                    if (sizeBytes <= 0L) continue

                    val pathLower = (legacyDataPath + "/" + relPath).lowercase(Locale.US)
                    if (isExcludedSystemPath(pathLower)) continue

                    val folder = when {
                        relPath.isNotBlank() -> relPath.trimEnd('/')
                        legacyDataPath.isNotBlank() -> File(legacyDataPath).parentFile?.name.orEmpty().ifBlank { "Device Storage" }
                        else -> "Device Storage"
                    }
                    val filePath = when {
                        legacyDataPath.isNotBlank() -> legacyDataPath
                        relPath.isNotBlank() && displayName.isNotBlank() -> "$relPath$displayName"
                        displayName.isNotBlank() -> displayName
                        else -> folder
                    }
                    val contentUri = ContentUris.withAppendedId(filesUri, id).toString()
                    val dedupeKey = filePath.lowercase(Locale.US).ifBlank { contentUri }
                    if (tracksByKey.containsKey(dedupeKey)) continue

                    val cleanTitle = rawTitle.trim()
                        .takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
                        ?: displayName.substringBeforeLast('.').ifBlank {
                            legacyDataPath.substringAfterLast('/').substringBeforeLast('.').ifBlank { "Track $id" }
                        }

                    val bitrateKbps = if (durationMs > 0 && sizeBytes > 0) {
                        ((sizeBytes * 8) / durationMs).toInt()
                    } else 0

                    val syntheticFileId = id + 10_000_000_000_000L
                    tracksByKey[dedupeKey] = ScannedAudioTrack(
                        id = syntheticFileId,
                        title = cleanTitle,
                        artist = "Unknown Artist",
                        album = folder.substringAfterLast('/').ifBlank { "Device Audio" },
                        albumArtist = "",
                        genre = "",
                        composer = "",
                        releaseYear = 0,
                        trackNumber = 0,
                        folder = folder,
                        filePath = filePath,
                        durationMs = durationMs,
                        durationFormatted = formatDuration(durationMs),
                        format = resolveFormatLabel(ext, mimeType),
                        mimeType = mimeType.ifBlank { mimeForExtension(ext) },
                        bitrateKbps = bitrateKbps,
                        sizeBytes = sizeBytes,
                        sizeFormatted = formatSize(sizeBytes),
                        contentUri = contentUri,
                        streamUrl = "$STREAM_BASE_URL$syntheticFileId"
                    )
                }
            }
        }
    }

    private fun scanPublicAudioDirectories(tracksByKey: MutableMap<String, ScannedAudioTrack>) {
        @Suppress("DEPRECATION")
        val rootExt = runCatching { Environment.getExternalStorageDirectory() }.getOrNull()
        val candidateDirs = buildList {
            if (rootExt != null) {
                add(rootExt)
            }
            add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC))
            add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS))
            add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PODCASTS))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_AUDIOBOOKS))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_RECORDINGS))
            }
        }.filterNotNull()
            .distinctBy { runCatching { it.canonicalPath }.getOrDefault(it.absolutePath) }
            .filter { it.exists() && it.isDirectory && it.canRead() }

        var syntheticId = -1L
        var metadataReadsRemaining = 80
        val visitedDirs = HashSet<String>(256)

        for (dir in candidateDirs) {
            runCatching {
                dir.walkTopDown()
                    .maxDepth(10)
                    .onEnter { subDir ->
                        val name = subDir.name
                        if (name.startsWith(".") && name != ".vault" && !name.equals(".audio", ignoreCase = true)) {
                            return@onEnter false
                        }
                        val abs = subDir.absolutePath.lowercase(Locale.US)
                        if (abs.contains("/android/data") || abs.contains("/android/obb") || abs.contains("/.thumbnails")) {
                            return@onEnter false
                        }
                        val canon = runCatching { subDir.canonicalPath }.getOrDefault(subDir.absolutePath)
                        visitedDirs.add(canon)
                    }
                    .filter { it.isFile && it.canRead() && it.length() > 0L }
                    .forEach { file ->
                        val ext = file.extension.lowercase(Locale.US)
                        if (!isSupportedAudioFile(ext)) return@forEach

                        val dedupeKey = file.absolutePath.lowercase(Locale.US)
                        if (tracksByKey.containsKey(dedupeKey)) return@forEach

                        val id = syntheticId--
                        val folderName = file.parentFile?.name ?: dir.name
                        var title = file.nameWithoutExtension.ifBlank { file.name }
                        var artist = "Unknown Artist"
                        var album = folderName.ifBlank { "Device Audio" }
                        var albumArtist = ""
                        var genre = ""
                        var composer = ""
                        var releaseYear = 0
                        var trackNumber = 0
                        var durationMs = 0L
                        var bitrateKbps = 0

                        if (metadataReadsRemaining > 0) {
                            metadataReadsRemaining--
                            val retriever = MediaMetadataRetriever()
                            runCatching {
                                retriever.setDataSource(file.absolutePath)
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                                    ?.trim()?.takeIf { it.isNotBlank() }?.let { title = it }
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                                    ?.trim()?.takeIf { it.isNotBlank() }?.let { artist = it }
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                                    ?.trim()?.takeIf { it.isNotBlank() }?.let { album = it }
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                                    ?.trim()?.takeIf { it.isNotBlank() }?.let { albumArtist = it }
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                                    ?.trim()?.takeIf { it.isNotBlank() }?.let { genre = it }
                                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COMPOSER)
                                    ?.trim()?.takeIf { it.isNotBlank() }?.let { composer = it }
                                releaseYear = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
                                    ?.trim()?.take(4)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                                trackNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                                    ?.substringBefore('/')?.trim()?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                                    ?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                                val rawBitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                                    ?.toIntOrNull() ?: 0
                                bitrateKbps = if (rawBitrate > 1000) rawBitrate / 1000 else rawBitrate
                            }
                            runCatching { retriever.release() }
                        }

                        val sizeBytes = file.length()
                        if (bitrateKbps == 0 && durationMs > 0 && sizeBytes > 0) {
                            bitrateKbps = ((sizeBytes * 8) / durationMs).toInt()
                        }

                        val fileUri = Uri.fromFile(file).toString()
                        tracksByKey[dedupeKey] = ScannedAudioTrack(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            albumArtist = albumArtist,
                            genre = genre,
                            composer = composer,
                            releaseYear = releaseYear,
                            trackNumber = trackNumber,
                            folder = folderName,
                            filePath = file.absolutePath,
                            durationMs = durationMs,
                            durationFormatted = formatDuration(durationMs),
                            format = resolveFormatLabel(ext, ""),
                            mimeType = mimeForExtension(ext),
                            bitrateKbps = bitrateKbps,
                            sizeBytes = sizeBytes,
                            sizeFormatted = formatSize(sizeBytes),
                            contentUri = fileUri,
                            streamUrl = "$STREAM_BASE_URL$id"
                        )
                    }
            }
        }
    }

    private fun resolveFormatLabel(ext: String, mimeType: String): String {
        if (ext.isNotBlank()) return ext.uppercase(Locale.US)
        return when (mimeType.lowercase(Locale.US)) {
            "audio/mpeg", "audio/mp3" -> "MP3"
            "audio/mp4", "audio/m4a", "audio/x-m4a" -> "M4A"
            "audio/aac" -> "AAC"
            "audio/wav", "audio/x-wav", "audio/vnd.wave" -> "WAV"
            "audio/flac", "audio/x-flac" -> "FLAC"
            "audio/ogg", "application/ogg" -> "OGG"
            "audio/opus" -> "OPUS"
            "audio/x-ms-wma" -> "WMA"
            "audio/amr", "audio/amr-wb" -> "AMR"
            "audio/3gpp", "audio/3gpp2" -> "3GP"
            "audio/aiff", "audio/x-aiff" -> "AIFF"
            "audio/midi", "audio/x-midi" -> "MIDI"
            "audio/webm" -> "WEBM"
            else -> mimeType.substringAfter('/', "AUDIO").uppercase(Locale.US)
        }
    }

    private fun mimeForExtension(ext: String): String {
        return when (ext.lowercase(Locale.US)) {
            "mp3", "mp2", "mp1", "mpa" -> "audio/mpeg"
            "m4a", "m4b", "m4p", "m4r", "alac" -> "audio/mp4"
            "aac" -> "audio/aac"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            "ogg", "oga", "spx" -> "audio/ogg"
            "opus" -> "audio/opus"
            "wma" -> "audio/x-ms-wma"
            "amr" -> "audio/amr"
            "awb" -> "audio/amr-wb"
            "3gp", "3ga" -> "audio/3gpp"
            "aiff", "aif", "aifc" -> "audio/aiff"
            "mid", "midi", "kar", "rmi" -> "audio/midi"
            "mka" -> "audio/x-matroska"
            "ac3" -> "audio/ac3"
            "webm" -> "audio/webm"
            else -> "audio/*"
        }
    }

    private fun formatDuration(durationMs: Long): String {
        if (durationMs <= 0L) return ""
        val totalSecs = durationMs / 1000L
        val mins = totalSecs / 60L
        val secs = totalSecs % 60L
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    private fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        return when {
            bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }
}
