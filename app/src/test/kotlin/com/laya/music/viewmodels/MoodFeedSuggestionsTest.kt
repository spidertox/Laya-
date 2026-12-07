package com.laya.music.viewmodels

import com.laya.music.db.entities.Song
import com.laya.music.db.entities.SongAnalysisEntity
import com.laya.music.db.entities.SongEntity
import com.music.innertube.models.Artist
import com.music.innertube.models.SongItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MoodFeedSuggestionsTest {

    @Test
    fun `defaultMoodForHour maps time windows to fitting moods`() {
        assertEquals(FeedMood.ENERGIZE, MoodSuggestionPolicy.defaultMoodForHour(8))
        assertEquals(FeedMood.FOCUS, MoodSuggestionPolicy.defaultMoodForHour(13))
        assertEquals(FeedMood.FEEL_GOOD, MoodSuggestionPolicy.defaultMoodForHour(17))
        assertEquals(FeedMood.RELAX, MoodSuggestionPolicy.defaultMoodForHour(21))
        assertEquals(FeedMood.SLEEP, MoodSuggestionPolicy.defaultMoodForHour(2))
    }

    @Test
    fun `nextMoodOnRefresh rotates unlocked moods and preserves locked mood`() {
        val unlocked = MoodSuggestionPolicy.nextMoodOnRefresh(
            current = FeedMood.RELAX,
            locked = false,
            hourOfDay = 12,
            random = Random(1),
        )
        assertNotEquals(FeedMood.RELAX, unlocked)

        val locked = MoodSuggestionPolicy.nextMoodOnRefresh(
            current = FeedMood.WORKOUT,
            locked = true,
            hourOfDay = 12,
            random = Random(1),
        )
        assertEquals(FeedMood.WORKOUT, locked)
    }

    @Test
    fun `matchMoodFromTitle handles YouTube Music mood chip labels`() {
        assertEquals(FeedMood.RELAX, MoodSuggestionPolicy.matchMoodFromTitle("Chill"))
        assertEquals(FeedMood.RELAX, MoodSuggestionPolicy.matchMoodFromTitle("Relax"))
        assertEquals(FeedMood.ENERGIZE, MoodSuggestionPolicy.matchMoodFromTitle("Energize"))
        assertEquals(FeedMood.FEEL_GOOD, MoodSuggestionPolicy.matchMoodFromTitle("Feel good"))
        assertEquals(FeedMood.WORKOUT, MoodSuggestionPolicy.matchMoodFromTitle("Workout"))
        assertEquals(FeedMood.FOCUS, MoodSuggestionPolicy.matchMoodFromTitle("Focus"))
        assertNull(MoodSuggestionPolicy.matchMoodFromTitle("Podcasts"))
    }

    @Test
    fun `selectFreshSongs prioritizes unseen tracks and filters explicit and videos`() {
        val candidates = listOf(
            songItem("seen_1", explicit = false),
            songItem("explicit_1", explicit = true),
            songItem("video_1", videoType = "MUSIC_VIDEO_TYPE_OMV"),
            songItem("fresh_1"),
            songItem("fresh_2"),
            songItem("fresh_1"),
        )

        val selected = MoodSuggestionPolicy.selectFreshSongs(
            candidates = candidates,
            recentlyShownIds = setOf("seen_1"),
            hideExplicit = true,
            hideVideoSongs = true,
            limit = 2,
            random = Random(7),
        )

        assertEquals(setOf("fresh_1", "fresh_2"), selected.map { it.id }.toSet())
    }

    @Test
    fun `rankLocalSongsForMood favors tempo and energy matching active mood`() {
        val chillTrack = localSong("chill_1")
        val workoutTrack = localSong("workout_1")
        val analyses = mapOf(
            "chill_1" to SongAnalysisEntity(
                id = "chill_1",
                bpm = 78f,
                anchorBeatMs = 0f,
                bpmConfidence = 0.9f,
                energyProfile = ByteArray(10) { 60 },
            ),
            "workout_1" to SongAnalysisEntity(
                id = "workout_1",
                bpm = 138f,
                anchorBeatMs = 0f,
                bpmConfidence = 0.9f,
                energyProfile = ByteArray(10) { 225.toByte() },
            ),
        )

        val workoutOrder = MoodSuggestionPolicy.rankLocalSongsForMood(
            songs = listOf(chillTrack, workoutTrack),
            analyses = analyses,
            mood = FeedMood.WORKOUT,
            hideVideoSongs = false,
            recentlyShownIds = emptySet(),
            limit = 2,
            random = Random(3),
        )

        assertEquals("workout_1", workoutOrder.first().id)
    }

    @Test
    fun `recordShownIds caps tracked history size`() {
        val history = LinkedHashSet<String>()
        MoodSuggestionPolicy.recordShownIds(history, listOf("a", "b", "c", "d"), maxSize = 3)
        assertEquals(listOf("b", "c", "d"), history.toList())
        assertTrue("d" in history)
    }

    private fun songItem(
        id: String,
        explicit: Boolean = false,
        videoType: String? = null,
    ) = SongItem(
        id = id,
        title = "Title $id",
        artists = listOf(Artist(name = "Artist", id = null)),
        musicVideoType = videoType,
        thumbnail = "https://example.com/$id.jpg",
        explicit = explicit,
    )

    private fun localSong(id: String) = Song(
        song = SongEntity(id = id, title = "Song $id"),
        artists = emptyList(),
    )
}
