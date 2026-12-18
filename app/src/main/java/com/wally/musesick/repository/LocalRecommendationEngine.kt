package com.wally.musesick.repository

import com.wally.musesick.model.Album
import com.wally.musesick.model.Artist
import com.wally.musesick.model.Track
import java.util.Calendar
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure-Kotlin on-device recommendation engine combining:
 * - Exponential time-decay affinity & early-skip penalties
 * - Time-of-day contextual weights (Morning / Afternoon / Evening / Night)
 * - Session artist-to-artist transition probabilities
 * - Thompson Sampling (Beta bandit) for genre exploration vs exploitation
 * - Maximal Marginal Relevance (MMR) diversity re-ranking
 */
class LocalRecommendationEngine {

    enum class TimeBucket {
        MORNING,
        AFTERNOON,
        EVENING,
        NIGHT;

        companion object {
            fun fromTimestamp(timestampMs: Long): TimeBucket {
                val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
                return when (cal.get(Calendar.HOUR_OF_DAY)) {
                    in 5..11 -> MORNING
                    in 12..16 -> AFTERNOON
                    in 17..21 -> EVENING
                    else -> NIGHT
                }
            }
        }
    }

    data class BanditStats(
        val alpha: Double = 1.5,
        val beta: Double = 1.0
    )

    data class TasteProfile(
        val artistScores: Map<String, Double>,
        val genreBandits: Map<String, BanditStats>,
        val genreScores: Map<String, Double>,
        val trackPenalties: Map<String, Double>,
        val recentTrackPenalties: Map<String, Double>,
        val timeBucketArtistBoost: Map<String, Double>,
        val nextArtistBoost: Map<String, Double>,
        val lastPlayedArtist: String?
    )

    fun buildTasteProfile(
        sessions: List<PlaySessionRecord>,
        records: List<PlayRecord>,
        favoriteArtists: List<Artist>,
        lovedTracks: List<Track>,
        artistGenreMap: Map<String, String>,
        nowMs: Long = System.currentTimeMillis()
    ): TasteProfile {
        val artistScores = mutableMapOf<String, Double>()
        val genreWins = mutableMapOf<String, Double>()
        val genreLosses = mutableMapOf<String, Double>()
        val genreScores = mutableMapOf<String, Double>()
        val trackPenalties = mutableMapOf<String, Double>()
        val recentTrackPenalties = mutableMapOf<String, Double>()
        val timeBucketArtistBoost = mutableMapOf<String, Double>()
        val transitionCounts = mutableMapOf<String, MutableMap<String, Double>>()

        val currentBucket = TimeBucket.fromTimestamp(nowMs)
        val halfLifeDays = 14.0
        val decayLambda = ln(2.0) / halfLifeDays

        fun normalize(raw: String): String = raw.trim().lowercase()

        fun resolvedGenresForArtist(artistName: String): List<String> {
            val raw = artistGenreMap[artistName]
                ?: artistGenreMap.entries.firstOrNull { it.key.equals(artistName, ignoreCase = true) }?.value
                ?: return emptyList()
            return raw.split("/", "&", ",")
                .mapNotNull { ITunesGenreRepository.sanitizeGenreLabel(it) }
                .map { normalize(it) }
                .filter { it.length >= 3 }
        }

        // 1. Score PlaySessionRecords with time decay, completion ratio, time-of-day, & transitions
        val sortedSessions = sessions.sortedBy { it.timestampMs }
        var prevArtist: String? = null
        var prevTimestamp = 0L

        for (s in sortedSessions) {
            val artistKey = normalize(s.artist)
            if (artistKey.isBlank() || artistKey == "unknown artist" || artistKey == "song") continue

            val daysAgo = ((nowMs - s.timestampMs).coerceAtLeast(0L)) / 86_400_000.0
            val decay = exp(-decayLambda * daysAgo)

            val dur = s.durationMs.coerceAtLeast(15_000L).toDouble()
            val completion = (s.listenedMs.toDouble() / dur).coerceIn(0.0, 1.5)

            val delta = when {
                s.durationMs >= 30_000L && s.playCount > 0 && completion < 0.20 -> -1.40 * decay
                completion >= 0.70 || s.listenedMs >= 60_000L -> 1.20 * decay
                completion >= 0.25 -> 0.45 * decay
                else -> 0.15 * decay
            }

            artistScores[artistKey] = (artistScores[artistKey] ?: 0.0) + delta

            if (delta < 0.0) {
                trackPenalties[s.trackId] = (trackPenalties[s.trackId] ?: 0.0) + (-delta)
            } else if (daysAgo <= 2.0) {
                recentTrackPenalties[s.trackId] = (recentTrackPenalties[s.trackId] ?: 0.0) + 0.55
            }

            if (delta > 0.0 && TimeBucket.fromTimestamp(s.timestampMs) == currentBucket) {
                timeBucketArtistBoost[artistKey] = (timeBucketArtistBoost[artistKey] ?: 0.0) + (delta * 0.45)
            }

            for (g in resolvedGenresForArtist(s.artist)) {
                if (delta >= 0.0) {
                    genreWins[g] = (genreWins[g] ?: 0.0) + delta
                    genreScores[g] = (genreScores[g] ?: 0.0) + delta
                } else {
                    genreLosses[g] = (genreLosses[g] ?: 0.0) + (-delta)
                    genreScores[g] = (genreScores[g] ?: 0.0) + delta
                }
            }

            if (prevArtist != null && prevArtist != artistKey && (s.timestampMs - prevTimestamp) in 1L..2_700_000L) {
                val map = transitionCounts.getOrPut(prevArtist) { mutableMapOf() }
                map[artistKey] = (map[artistKey] ?: 0.0) + decay
            }
            if (delta > 0.0) {
                prevArtist = artistKey
                prevTimestamp = s.timestampMs
            }
        }

        // 2. Fold aggregate PlayRecords in case sessions were trimmed
        for (r in records) {
            val artistKey = normalize(r.artist)
            if (artistKey.isBlank() || artistKey == "unknown artist" || artistKey == "song") continue
            val daysAgo = ((nowMs - r.lastPlayedAt).coerceAtLeast(0L)) / 86_400_000.0
            val decay = exp(-decayLambda * daysAgo)
            val baseBoost = (ln((r.playCount + 1).toDouble()) * 0.35) * decay
            artistScores[artistKey] = (artistScores[artistKey] ?: 0.0) + baseBoost
        }

        // 3. Explicit Loved Songs (+2.80)
        for (t in lovedTracks) {
            val artistKey = normalize(t.artist)
            if (artistKey.isNotBlank() && artistKey != "unknown artist") {
                artistScores[artistKey] = (artistScores[artistKey] ?: 0.0) + 2.80
                for (g in resolvedGenresForArtist(t.artist)) {
                    genreWins[g] = (genreWins[g] ?: 0.0) + 2.0
                    genreScores[g] = (genreScores[g] ?: 0.0) + 2.0
                }
            }
        }

        // 4. Explicit Favorite Artists (+1.80 baseline)
        for (fav in favoriteArtists) {
            val artistKey = normalize(fav.name)
            if (artistKey.isNotBlank()) {
                artistScores[artistKey] = (artistScores[artistKey] ?: 0.0) + 1.80
                val genres = (resolvedGenresForArtist(fav.name) +
                    listOfNotNull(fav.subtitle).flatMap { it.split("/", "&", ",") }
                        .mapNotNull { ITunesGenreRepository.sanitizeGenreLabel(it)?.lowercase() })
                    .distinct()
                for (g in genres) {
                    genreWins[g] = (genreWins[g] ?: 0.0) + 1.5
                    genreScores[g] = (genreScores[g] ?: 0.0) + 1.5
                }
            }
        }

        // 5. Build Thompson Sampling Bandit parameters per genre
        val allGenres = (genreWins.keys + genreLosses.keys + genreScores.keys).toSet()
        val genreBandits = allGenres.associateWith { g ->
            BanditStats(
                alpha = 1.5 + (genreWins[g] ?: 0.0).coerceAtLeast(0.0),
                beta = 1.0 + (genreLosses[g] ?: 0.0).coerceAtLeast(0.0)
            )
        }

        // 6. Compute normalized transition boosts from the most recently played artist
        val lastArtist = sortedSessions.lastOrNull {
            val k = normalize(it.artist)
            k.isNotBlank() && k != "unknown artist" && k != "song"
        }?.let { normalize(it.artist) }

        val rawNext = lastArtist?.let { transitionCounts[it] }.orEmpty()
        val maxNext = rawNext.values.maxOrNull()?.coerceAtLeast(0.001) ?: 1.0
        val nextArtistBoost = rawNext.mapValues { (_, v) -> (v / maxNext) * 1.4 }

        return TasteProfile(
            artistScores = artistScores,
            genreBandits = genreBandits,
            genreScores = genreScores,
            trackPenalties = trackPenalties,
            recentTrackPenalties = recentTrackPenalties,
            timeBucketArtistBoost = timeBucketArtistBoost,
            nextArtistBoost = nextArtistBoost,
            lastPlayedArtist = lastArtist
        )
    }

    /**
     * Rank genre names via Thompson Sampling (Beta bandit) so exploration and exploitation balance naturally.
     */
    fun rankGenresWithThompsonSampling(
        genres: List<String>,
        profile: TasteProfile,
        random: Random = Random.Default
    ): List<String> {
        if (genres.size <= 1) return genres
        return genres.sortedByDescending { raw ->
            val key = raw.trim().lowercase()
            val bandit = profile.genreBandits[key] ?: BanditStats()
            sampleBeta(bandit.alpha, bandit.beta, random)
        }
    }

    /**
     * Score candidate tracks against the local taste profile and greedily re-rank via MMR
     * so top tracks stay relevant without clustering back-to-back songs from the same artist.
     */
    fun rankTracksWithMmr(
        candidates: List<Track>,
        profile: TasteProfile,
        artistGenreMap: Map<String, String>,
        lovedTrackIds: Set<String> = emptySet(),
        limit: Int = candidates.size,
        lambda: Double = 0.75,
        random: Random = Random.Default
    ): List<Track> {
        if (candidates.size <= 1) return candidates.take(limit)

        val scored = candidates.map { track ->
            val artistKey = track.artist.trim().lowercase()
            val artistAffinity = profile.artistScores[artistKey] ?: 0.0
            val timeBoost = profile.timeBucketArtistBoost[artistKey] ?: 0.0
            val transitionBoost = profile.nextArtistBoost[artistKey] ?: 0.0
            val loveBoost = if (track.id in lovedTrackIds) 1.25 else 0.0
            val skipPenalty = profile.trackPenalties[track.id] ?: 0.0
            val recentPenalty = profile.recentTrackPenalties[track.id] ?: 0.0

            val genreKey = (artistGenreMap[track.artist]
                ?: artistGenreMap.entries.firstOrNull { it.key.equals(track.artist, ignoreCase = true) }?.value)
                ?.trim()?.lowercase()
            val banditBonus = genreKey?.let { g ->
                val b = profile.genreBandits[g] ?: BanditStats()
                sampleBeta(b.alpha, b.beta, random) * 1.4
            } ?: 0.0

            // Small exploration jitter keeps repeated refreshes fresh without breaking ranking order
            val jitter = random.nextDouble(0.0, 0.25)
            val totalScore = artistAffinity + timeBoost + transitionBoost + loveBoost + banditBonus + jitter -
                skipPenalty - recentPenalty
            track to totalScore
        }

        // Normalize relevance scores to [0, 1] for stable MMR tradeoff
        val maxScore = scored.maxOf { it.second }
        val minScore = scored.minOf { it.second }
        val span = (maxScore - minScore).coerceAtLeast(0.001)

        val remaining = scored.map { (track, raw) ->
            track to ((raw - minScore) / span)
        }.toMutableList()

        val selected = mutableListOf<Track>()
        val artistCounts = mutableMapOf<String, Int>()

        while (remaining.isNotEmpty() && selected.size < limit) {
            val lastArtist = selected.lastOrNull()?.artist?.trim()?.lowercase()
            var bestIdx = 0
            var bestMmr = Double.NEGATIVE_INFINITY

            for (i in remaining.indices) {
                val (cand, normRel) = remaining[i]
                val candArtist = cand.artist.trim().lowercase()
                val sameAsPrev = if (lastArtist != null && candArtist == lastArtist) 1.0 else 0.0
                val priorOccurrences = artistCounts[candArtist] ?: 0
                val redundancy = (sameAsPrev * 0.70 + (priorOccurrences.coerceAtMost(3) / 3.0) * 0.30).coerceIn(0.0, 1.0)
                val mmr = lambda * normRel - (1.0 - lambda) * redundancy - (if (sameAsPrev > 0.0) 0.45 else 0.0)
                if (mmr > bestMmr) {
                    bestMmr = mmr
                    bestIdx = i
                }
            }

            val chosen = remaining.removeAt(bestIdx).first
            selected.add(chosen)
            val key = chosen.artist.trim().lowercase()
            artistCounts[key] = (artistCounts[key] ?: 0) + 1
        }

        return selected
    }

    /**
     * Rank suggested albums against the local taste profile while enforcing artist diversity.
     */
    fun rankAlbums(
        candidates: List<Album>,
        profile: TasteProfile,
        random: Random = Random.Default
    ): List<Album> {
        if (candidates.size <= 1) return candidates

        val remaining = candidates.map { album ->
            val artistKey = album.artist.trim().lowercase()
            val rel = (profile.artistScores[artistKey] ?: 0.0) +
                (profile.timeBucketArtistBoost[artistKey] ?: 0.0) +
                (profile.nextArtistBoost[artistKey] ?: 0.0) +
                random.nextDouble(0.0, 0.20)
            album to rel
        }.toMutableList()

        val maxScore = remaining.maxOf { it.second }
        val minScore = remaining.minOf { it.second }
        val span = (maxScore - minScore).coerceAtLeast(0.001)
        val normList = remaining.map { it.first to ((it.second - minScore) / span) }.toMutableList()

        val selected = mutableListOf<Album>()
        val artistCounts = mutableMapOf<String, Int>()
        val lambda = 0.78

        while (normList.isNotEmpty()) {
            val lastArtist = selected.lastOrNull()?.artist?.trim()?.lowercase()
            var bestIdx = 0
            var bestMmr = Double.NEGATIVE_INFINITY
            for (i in normList.indices) {
                val (alb, normRel) = normList[i]
                val aKey = alb.artist.trim().lowercase()
                val sameAsPrev = if (lastArtist != null && aKey == lastArtist) 1.0 else 0.0
                val prior = artistCounts[aKey] ?: 0
                val redundancy = (sameAsPrev * 0.75 + (prior.coerceAtMost(3) / 3.0) * 0.25).coerceIn(0.0, 1.0)
                val mmr = lambda * normRel - (1.0 - lambda) * redundancy
                if (mmr > bestMmr) {
                    bestMmr = mmr
                    bestIdx = i
                }
            }
            val chosen = normList.removeAt(bestIdx).first
            selected.add(chosen)
            val key = chosen.artist.trim().lowercase()
            artistCounts[key] = (artistCounts[key] ?: 0) + 1
        }

        return selected
    }

    /**
     * Sample from Beta(alpha, beta) using Marsaglia-Tsang Gamma sampling.
     */
    private fun sampleBeta(alpha: Double, beta: Double, random: Random): Double {
        val x = sampleGamma(alpha.coerceAtLeast(0.1), random)
        val y = sampleGamma(beta.coerceAtLeast(0.1), random)
        val sum = x + y
        return if (sum <= 0.0) 0.5 else (x / sum).coerceIn(0.0, 1.0)
    }

    private fun sampleGamma(shape: Double, random: Random): Double {
        if (shape < 1.0) {
            val u = random.nextDouble().coerceIn(1e-9, 1.0 - 1e-9)
            return sampleGamma(shape + 1.0, random) * Math.pow(u, 1.0 / shape)
        }
        val d = shape - 1.0 / 3.0
        val c = 1.0 / sqrt(9.0 * d)
        while (true) {
            // Box-Muller standard normal
            val u1 = random.nextDouble().coerceIn(1e-9, 1.0 - 1e-9)
            val u2 = random.nextDouble()
            val z = sqrt(-2.0 * ln(u1)) * kotlin.math.cos(2.0 * Math.PI * u2)
            val v = 1.0 + c * z
            if (v <= 0.0) continue
            val v3 = v * v * v
            val u = random.nextDouble().coerceIn(1e-9, 1.0 - 1e-9)
            if (u < 1.0 - 0.0331 * (z * z) * (z * z)) return d * v3
            if (ln(u) < 0.5 * z * z + d * (1.0 - v3 + ln(v3))) return d * v3
        }
    }
}
