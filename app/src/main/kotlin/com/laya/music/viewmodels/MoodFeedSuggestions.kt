/**
 * Laya Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.laya.music.viewmodels

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.laya.music.R
import com.laya.music.db.entities.Song
import com.laya.music.db.entities.SongAnalysisEntity
import com.laya.music.extensions.filterVideoSongs
import com.music.innertube.models.SongItem
import com.music.innertube.models.filterExplicit
import com.music.innertube.models.filterVideoSongs
import com.music.innertube.pages.MoodAndGenres
import kotlin.math.abs
import kotlin.random.Random

/** Listening moods used for refreshing Home feed song suggestions. */
enum class FeedMood(
    val id: String,
    @StringRes val labelRes: Int,
    val keywords: List<String>,
    val searchQueries: List<String>,
    val targetBpmRange: ClosedFloatingPointRange<Double>,
    val preferMinorKey: Boolean? = null,
    val targetEnergy: Double = 0.5,
) {
    ENERGIZE(
        id = "energize",
        labelRes = R.string.mood_energize,
        keywords = listOf("energize", "energy", "upbeat", "pump", "boost"),
        searchQueries = listOf(
            "upbeat energy songs",
            "high energy pop dance hits",
            "feel good upbeat tracks",
            "energetic indie pop hits",
        ),
        targetBpmRange = 116.0..180.0,
        preferMinorKey = false,
        targetEnergy = 0.78,
    ),
    RELAX(
        id = "relax",
        labelRes = R.string.mood_relax,
        keywords = listOf("relax", "chill", "calm", "mellow", "unwind"),
        searchQueries = listOf(
            "chill relaxing songs",
            "lofi chill vibes songs",
            "mellow acoustic chill tracks",
            "calm evening chill music",
        ),
        targetBpmRange = 60.0..102.0,
        preferMinorKey = null,
        targetEnergy = 0.34,
    ),
    FEEL_GOOD(
        id = "feel_good",
        labelRes = R.string.mood_feel_good,
        keywords = listOf("feel good", "feel-good", "happy", "good vibes", "sunny"),
        searchQueries = listOf(
            "feel good happy songs",
            "uplifting pop songs",
            "good vibes sunny hits",
            "happy mood booster songs",
        ),
        targetBpmRange = 100.0..136.0,
        preferMinorKey = false,
        targetEnergy = 0.68,
    ),
    WORKOUT(
        id = "workout",
        labelRes = R.string.mood_workout,
        keywords = listOf("workout", "gym", "fitness", "cardio", "run"),
        searchQueries = listOf(
            "workout gym motivation songs",
            "high tempo running workout hits",
            "gym pump up beats",
            "cardio dance fitness tracks",
        ),
        targetBpmRange = 122.0..185.0,
        preferMinorKey = null,
        targetEnergy = 0.88,
    ),
    FOCUS(
        id = "focus",
        labelRes = R.string.mood_focus,
        keywords = listOf("focus", "study", "concentrate", "instrumental"),
        searchQueries = listOf(
            "deep focus instrumental music",
            "study concentration lofi beats",
            "ambient focus tracks",
            "calm instrumental study music",
        ),
        targetBpmRange = 65.0..112.0,
        preferMinorKey = null,
        targetEnergy = 0.30,
    ),
    PARTY(
        id = "party",
        labelRes = R.string.mood_party,
        keywords = listOf("party", "dance", "club", "weekend"),
        searchQueries = listOf(
            "party dance club hits",
            "weekend party music songs",
            "upbeat dance floor tracks",
            "night party pop hits",
        ),
        targetBpmRange = 114.0..145.0,
        preferMinorKey = false,
        targetEnergy = 0.85,
    ),
    ROMANCE(
        id = "romance",
        labelRes = R.string.mood_romance,
        keywords = listOf("romance", "romantic", "love", "date"),
        searchQueries = listOf(
            "romantic love songs",
            "soft romantic acoustic hits",
            "late night r&b love songs",
            "soulful romantic tracks",
        ),
        targetBpmRange = 65.0..110.0,
        preferMinorKey = null,
        targetEnergy = 0.44,
    ),
    SAD(
        id = "sad",
        labelRes = R.string.mood_sad,
        keywords = listOf("sad", "heartbreak", "melancholy", "rainy"),
        searchQueries = listOf(
            "sad emotional heartbreak songs",
            "melancholy acoustic ballads",
            "moody late night sad songs",
            "emotional indie slow songs",
        ),
        targetBpmRange = 55.0..98.0,
        preferMinorKey = true,
        targetEnergy = 0.28,
    ),
    SLEEP(
        id = "sleep",
        labelRes = R.string.mood_sleep,
        keywords = listOf("sleep", "night", "ambient", "soothing"),
        searchQueries = listOf(
            "calm sleep ambient music",
            "peaceful night piano songs",
            "soft soothing sleep tracks",
            "deep sleep relaxing acoustic",
        ),
        targetBpmRange = 50.0..85.0,
        preferMinorKey = null,
        targetEnergy = 0.18,
    ),
}

@Immutable
data class MoodSuggestionsState(
    val activeMood: FeedMood,
    val onlineSongs: List<SongItem> = emptyList(),
    val offlineSongs: List<Song> = emptyList(),
    val isRefreshing: Boolean = false,
    val selectedMoodLocked: Boolean = false,
) {
    val hasSongs: Boolean get() = onlineSongs.isNotEmpty() || offlineSongs.isNotEmpty()
}

internal object MoodSuggestionPolicy {

    /** Picks a sensible starting mood based on local time of day. */
    fun defaultMoodForHour(hourOfDay: Int): FeedMood = when (hourOfDay.mod(24)) {
        in 5..10 -> FeedMood.ENERGIZE
        in 11..15 -> FeedMood.FOCUS
        in 16..19 -> FeedMood.FEEL_GOOD
        in 20..22 -> FeedMood.RELAX
        else -> FeedMood.SLEEP
    }

    /** Returns the next mood on refresh; preserves [current] when the user locked a mood. */
    fun nextMoodOnRefresh(
        current: FeedMood?,
        locked: Boolean,
        hourOfDay: Int,
        random: Random = Random,
    ): FeedMood {
        if (locked && current != null) return current
        if (current == null) return defaultMoodForHour(hourOfDay)
        val candidates = FeedMood.entries.filter { it != current }
        return candidates[random.nextInt(candidates.size)]
    }

    /** Matches a YouTube chip or mood category title to the closest [FeedMood]. */
    fun matchMoodFromTitle(title: String?): FeedMood? {
        val normalized = title?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
        return FeedMood.entries.firstOrNull { mood ->
            mood.keywords.any { keyword -> normalized.contains(keyword) }
        }
    }

    /** Finds a matching YouTube Explore mood/genre entry for [mood], if available. */
    fun findMatchingExploreMood(
        items: List<MoodAndGenres.Item>,
        mood: FeedMood,
    ): MoodAndGenres.Item? = items.firstOrNull { item ->
        item.endpoint.browseId.isNotBlank() && matchMoodFromTitle(item.title) == mood
    }

    /** Rotates search queries cleanly across consecutive refreshes of the same mood. */
    fun pickSearchQuery(mood: FeedMood, attemptIndex: Int): String {
        val queries = mood.searchQueries
        return queries[attemptIndex.mod(queries.size)]
    }

    /**
     * Filters, deduplicates, and prioritizes unseen songs over [recentlyShownIds] so each
     * refresh surfaces fresh recommendations before repeating earlier suggestions.
     */
    fun selectFreshSongs(
        candidates: List<SongItem>,
        recentlyShownIds: Set<String>,
        hideExplicit: Boolean,
        hideVideoSongs: Boolean,
        limit: Int = 16,
        random: Random = Random,
    ): List<SongItem> {
        val uniqueFiltered = candidates
            .distinctBy { it.id }
            .filterExplicit(hideExplicit)
            .filterVideoSongs(hideVideoSongs)
        val fresh = uniqueFiltered.filterNot { it.id in recentlyShownIds }.shuffled(random)
        if (fresh.size >= limit) return fresh.take(limit)
        val seenFallback = uniqueFiltered.filter { it.id in recentlyShownIds }.shuffled(random)
        return (fresh + seenFallback).take(limit)
    }

    /**
     * Scores library songs against [mood] using cached tempo/energy/key analysis when present
     * so offline mood refreshes still surface matching local tracks.
     */
    fun rankLocalSongsForMood(
        songs: List<Song>,
        analyses: Map<String, SongAnalysisEntity>,
        mood: FeedMood,
        hideVideoSongs: Boolean,
        recentlyShownIds: Set<String>,
        limit: Int = 16,
        random: Random = Random,
    ): List<Song> {
        val filtered = songs
            .distinctBy { it.id }
            .filterVideoSongs(hideVideoSongs)
        if (filtered.isEmpty()) return emptyList()

        val targetMidBpm = (mood.targetBpmRange.start + mood.targetBpmRange.endInclusive) / 2.0
        val scored = filtered.map { song ->
            val analysis = analyses[song.id]
            val unseenBonus = if (song.id !in recentlyShownIds) 2.0 else 0.0
            val matchScore = if (analysis != null && analysis.bpm > 0f) {
                val bpm = analysis.bpm.toDouble()
                val inRange = bpm in mood.targetBpmRange
                val bpmScore = if (inRange) 1.5 else (1.0 - (abs(bpm - targetMidBpm) / 90.0)).coerceAtLeast(0.0)
                val meanEnergy = analysis.energyProfile
                    .takeIf { it.isNotEmpty() }
                    ?.let { bytes -> bytes.sumOf { it.toInt() and 0xFF }.toDouble() / (bytes.size * 255.0) }
                val energyScore = if (meanEnergy != null) {
                    (1.0 - abs(meanEnergy - mood.targetEnergy)).coerceAtLeast(0.0)
                } else 0.3
                val keyScore = when (mood.preferMinorKey) {
                    null -> 0.2
                    else -> if (analysis.keyIndex >= 0 && analysis.keyIsMinor == mood.preferMinorKey) 0.4 else 0.0
                }
                bpmScore + energyScore + keyScore
            } else {
                0.25
            }
            // Small jitter ensures consecutive refreshes shuffle similarly scored tracks.
            val jitter = random.nextDouble(0.0, 0.45)
            song to (unseenBonus + matchScore + jitter)
        }
        return scored.sortedByDescending { it.second }.take(limit).map { it.first }
    }

    /** Appends [newIds] while bounding memory to [maxSize] most recent IDs. */
    fun recordShownIds(
        history: LinkedHashSet<String>,
        newIds: Iterable<String>,
        maxSize: Int = 64,
    ) {
        newIds.forEach { id ->
            history.remove(id)
            history.add(id)
        }
        while (history.size > maxSize) {
            val oldest = history.iterator().next()
            history.remove(oldest)
        }
    }
}
