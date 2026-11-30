package com.example

import com.example.data.AudioLibraryScanner
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioLibraryScannerTest {

    @Test
    fun supportsAllRequestedAudioExtensions() {
        val requiredExtensions = listOf(
            "mp3", "m4a", "aac", "wav", "flac", "ogg", "oga", "opus", "wma",
            "amr", "awb", "3gp", "3ga", "m4b", "aiff", "aif", "alac", "mid", "midi",
            ".MP3", ".FLAC", ".OPUS", ".3GA", ".M4B", ".MIDI"
        )
        requiredExtensions.forEach { ext ->
            assertTrue("Expected extension $ext to be supported", AudioLibraryScanner.isSupportedAudioFile(ext))
        }
    }

    @Test
    fun supportsAudioAndContainerMimeTypes() {
        val mimes = listOf(
            "audio/mpeg",
            "audio/mp4",
            "audio/ogg",
            "audio/opus",
            "audio/x-ms-wma",
            "audio/amr",
            "audio/3gpp",
            "audio/midi",
            "application/ogg",
            "application/x-flac",
            "audio/vnd.custom"
        )
        mimes.forEach { mime ->
            assertTrue("Expected mime $mime to be supported", AudioLibraryScanner.isSupportedAudioFile("", mime))
        }
    }

    @Test
    fun rejectsNonAudioExtensionsWithoutAudioMime() {
        assertFalse(AudioLibraryScanner.isSupportedAudioFile("jpg", "image/jpeg"))
        assertFalse(AudioLibraryScanner.isSupportedAudioFile("txt", "text/plain"))
        assertFalse(AudioLibraryScanner.isSupportedAudioFile("pdf", "application/pdf"))
    }
}
