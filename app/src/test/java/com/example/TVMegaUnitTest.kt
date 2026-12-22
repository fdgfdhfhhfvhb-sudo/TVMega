package com.example

import com.example.data.models.ContentType
import com.example.data.models.pickLocalized
import com.example.data.network.RowMapper.bool
import com.example.data.network.RowMapper.intVal
import com.example.data.network.RowMapper.str
import com.example.data.settings.PreferencesManager
import com.example.localization.stringsFor
import com.example.ui.screens.formatDurationMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TVMegaUnitTest {

    @Test
    fun pickLocalized_returnsRequestedLanguageAndFallsBack() {
        assertEquals("Hello", pickLocalized("en", "Hello", "Bonjour", "مرحبا"))
        assertEquals("Bonjour", pickLocalized("fr", "Hello", "Bonjour", "مرحبا"))
        assertEquals("مرحبا", pickLocalized("ar", "Hello", "Bonjour", "مرحبا"))
        // Falls back cleanly if translation missing
        assertEquals("Hello", pickLocalized("ar", "Hello", "", ""))
        assertEquals("Bonjour", pickLocalized("en", "", "Bonjour", ""))
    }

    @Test
    fun stringsFor_containsExactEmptyStateMessagesAndLanguages() {
        val en = stringsFor("en")
        val fr = stringsFor("fr")
        val ar = stringsFor("ar")

        assertEquals("My Watchlist is Empty", en.watchlistEmptyTitle)
        assertEquals("Your Watch History is Empty", en.historyEmptyTitle)
        assertEquals("fr", fr.code)
        assertEquals("ar", ar.code)
        assertNotEquals(en.navHome, fr.navHome)
        assertNotEquals(en.navHome, ar.navHome)
    }

    @Test
    fun rowMapper_handlesSchemaVariationsSafely() {
        val row: Map<String, Any?> = mapOf(
            "id" to 42.0,
            "title_en" to "Dune",
            "is_featured" to "true",
            "duration_minutes" to "155",
            "empty_field" to "null",
        )
        assertEquals("Dune", row.str("title_en"))
        assertEquals(null, row.str("empty_field"))
        assertTrue(row.bool("is_featured"))
        assertFalse(row.bool("is_missing"))
        assertEquals(155, row.intVal("duration_minutes"))
    }

    @Test
    fun contentType_mapsWireValues() {
        assertEquals(ContentType.MOVIE, ContentType.fromWire("movie"))
        assertEquals(ContentType.SERIES, ContentType.fromWire("series"))
        assertEquals(ContentType.LIVE_CHANNEL, ContentType.fromWire("live_channel"))
        assertEquals(ContentType.MUSIC, ContentType.fromWire("music"))
    }

    @Test
    fun sha256Hex_hashesOwnershipTokenDeterministically() {
        val h1 = PreferencesManager.sha256Hex("secret_token")
        val h2 = PreferencesManager.sha256Hex("secret_token")
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
        assertNotEquals(h1, PreferencesManager.sha256Hex("other_token"))
    }

    @Test
    fun formatDurationMs_formatsMinutesAndHours() {
        assertEquals("0:00", formatDurationMs(0))
        assertEquals("1:05", formatDurationMs(65_000))
        assertEquals("1:02:03", formatDurationMs(3_723_000))
    }
}
