package com.example.data.repository

import com.example.data.local.HarshgamerDao
import com.example.data.local.RedeemGiveawayEntity
import com.example.data.local.RedeemRequestEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.security.SecureRandom

data class YouTubeVideoInfo(
    val videoId: String,
    val normalizedUrl: String,
    val title: String,
    val authorName: String,
    val detectedViews: Long?
)

class RedeemRepository(
    private val dao: HarshgamerDao,
    private val client: OkHttpClient = OkHttpClient()
) {
    companion object {
        const val MIN_REQUIRED_VIEWS = 1000L
        const val STATUS_PENDING = "PENDING"
        const val STATUS_ISSUED = "ISSUED"
        const val STATUS_REJECTED = "REJECTED"

        private val YOUTUBE_ID_REGEXES = listOf(
            Regex("""(?:youtube\.com/watch\?(?:.*&)?v=)([A-Za-z0-9_-]{11})"""),
            Regex("""(?:youtu\.be/)([A-Za-z0-9_-]{11})"""),
            Regex("""(?:youtube\.com/shorts/)([A-Za-z0-9_-]{11})"""),
            Regex("""(?:youtube\.com/live/)([A-Za-z0-9_-]{11})"""),
            Regex("""(?:youtube\.com/embed/)([A-Za-z0-9_-]{11})""")
        )
        private val VIEW_COUNT_JSON_REGEX = Regex(""""viewCount"\s*:\s*"(\d+)"""")
        private val INTERACTION_COUNT_REGEX = Regex("""itemprop="interactionCount"\s+content="(\d+)"""")
        private val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }

    fun observeAllRequests(): Flow<List<RedeemRequestEntity>> = dao.observeAllRedeemRequests()

    fun observeUserRequests(email: String): Flow<List<RedeemRequestEntity>> =
        dao.observeUserRedeemRequests(email.trim().lowercase())

    fun extractYouTubeVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return null
        val lower = trimmed.lowercase()
        if (!lower.contains("youtube.com") && !lower.contains("youtu.be")) return null
        for (regex in YOUTUBE_ID_REGEXES) {
            val match = regex.find(trimmed)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun normalizeYouTubeUrl(rawUrl: String): String? {
        val id = extractYouTubeVideoId(rawUrl) ?: return null
        return "https://www.youtube.com/watch?v=$id"
    }

    fun generateFormattedRedeemCode(): String {
        val random = SecureRandom()
        fun block(len: Int): String = buildString {
            repeat(len) { append(CODE_CHARS[random.nextInt(CODE_CHARS.length)]) }
        }
        return "HG113-${block(4)}-${block(4)}"
    }

    suspend fun fetchYouTubeVideoInfo(rawUrl: String): Result<YouTubeVideoInfo> = withContext(Dispatchers.IO) {
        val videoId = extractYouTubeVideoId(rawUrl)
            ?: return@withContext Result.failure(
                IllegalArgumentException("Please enter a valid YouTube video link (youtube.com/watch?v=... or youtu.be/...).")
            )
        val normalized = "https://www.youtube.com/watch?v=$videoId"
        try {
            var title = ""
            var author = ""

            val encoded = URLEncoder.encode(normalized, "UTF-8")
            val oembedReq = Request.Builder()
                .url("https://www.youtube.com/oembed?url=$encoded&format=json")
                .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Harshgamer113/1.0")
                .build()

            client.newCall(oembedReq).execute().use { res ->
                if (res.isSuccessful) {
                    val body = res.body?.string().orEmpty()
                    if (body.isNotBlank()) {
                        val json = JSONObject(body)
                        title = json.optString("title", "")
                        author = json.optString("author_name", "")
                    }
                }
            }

            var detectedViews: Long? = null
            val watchReq = Request.Builder()
                .url(normalized)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()

            client.newCall(watchReq).execute().use { res ->
                if (res.isSuccessful) {
                    val html = res.body?.string().orEmpty()
                    val jsonMatch = VIEW_COUNT_JSON_REGEX.find(html)?.groupValues?.getOrNull(1)?.toLongOrNull()
                    val metaMatch = INTERACTION_COUNT_REGEX.find(html)?.groupValues?.getOrNull(1)?.toLongOrNull()
                    detectedViews = jsonMatch ?: metaMatch
                }
            }

            if (title.isBlank() && detectedViews == null) {
                return@withContext Result.failure(
                    IllegalStateException("Could not auto-fetch video stats right now. You can still enter your views (1000+) and submit for creator review.")
                )
            }

            Result.success(
                YouTubeVideoInfo(
                    videoId = videoId,
                    normalizedUrl = normalized,
                    title = title,
                    authorName = author,
                    detectedViews = detectedViews
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    "Unable to check YouTube online (${e.localizedMessage ?: "network unavailable"}). Enter views (1000+) manually to submit."
                )
            )
        }
    }

    suspend fun submitRedeemRequest(
        requesterEmail: String,
        requesterName: String,
        youtubeUrl: String,
        videoTitle: String,
        viewCount: Long,
        verifiedByFetch: Boolean,
        rewardNote: String
    ): Result<Long> {
        val cleanEmail = requesterEmail.trim().lowercase()
        if (cleanEmail.isBlank()) {
            return Result.failure(IllegalStateException("Please log in to request a redeem code."))
        }
        val videoId = extractYouTubeVideoId(youtubeUrl)
            ?: return Result.failure(
                IllegalArgumentException("Paste a valid YouTube video link (youtube.com/watch?v=..., youtu.be/..., or /shorts/...).")
            )
        val normalizedUrl = "https://www.youtube.com/watch?v=$videoId"
        if (viewCount < MIN_REQUIRED_VIEWS) {
            return Result.failure(
                IllegalArgumentException("Your YouTube video must have at least 1,000 views to claim a free redeem code.")
            )
        }
        val duplicate = dao.findActiveRedeemByVideo(cleanEmail, videoId)
        if (duplicate != null) {
            return Result.failure(
                IllegalStateException("You already submitted this YouTube video (${duplicate.status}).")
            )
        }

        val cleanTitle = videoTitle.trim().ifBlank { "YouTube Video ($videoId)" }.take(140)
        val id = dao.insertRedeemRequest(
            RedeemRequestEntity(
                requesterEmail = cleanEmail,
                requesterName = requesterName.trim().ifBlank { cleanEmail.substringBefore("@") },
                youtubeUrl = normalizedUrl,
                videoId = videoId,
                videoTitle = cleanTitle,
                viewCount = viewCount,
                verifiedByFetch = verifiedByFetch,
                rewardNote = rewardNote.trim().take(240),
                status = STATUS_PENDING
            )
        )
        return Result.success(id)
    }

    suspend fun issueRedeemCode(
        requestId: Long,
        isAdmin: Boolean,
        redeemCode: String,
        adminNote: String
    ): Result<Unit> {
        if (!isAdmin) {
            return Result.failure(SecurityException("Access denied: only the Creator/Admin panel can issue redeem codes."))
        }
        val cleanCode = redeemCode.trim()
        if (cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid redeem code (minimum 4 characters)."))
        }
        val existing = dao.getRedeemRequestById(requestId)
            ?: return Result.failure(IllegalStateException("Redeem request not found."))
        if (existing.viewCount < MIN_REQUIRED_VIEWS) {
            return Result.failure(IllegalStateException("Request does not meet the 1,000+ views requirement."))
        }
        dao.updateRedeemRequest(
            existing.copy(
                status = STATUS_ISSUED,
                redeemCode = cleanCode.take(64),
                adminNote = adminNote.trim().take(240),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun rejectRedeemRequest(
        requestId: Long,
        isAdmin: Boolean,
        reason: String
    ): Result<Unit> {
        if (!isAdmin) {
            return Result.failure(SecurityException("Access denied: only the Creator/Admin panel can reject requests."))
        }
        val existing = dao.getRedeemRequestById(requestId)
            ?: return Result.failure(IllegalStateException("Redeem request not found."))
        dao.updateRedeemRequest(
            existing.copy(
                status = STATUS_REJECTED,
                redeemCode = "",
                adminNote = reason.trim().ifBlank { "Video did not qualify for 1,000+ views reward." }.take(240),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteRedeemRequest(
        requestId: Long,
        callerEmail: String,
        isAdmin: Boolean
    ): Result<Unit> {
        val existing = dao.getRedeemRequestById(requestId)
            ?: return Result.failure(IllegalStateException("Request not found."))
        val caller = callerEmail.trim().lowercase()
        if (!isAdmin && existing.requesterEmail.lowercase() != caller) {
            return Result.failure(SecurityException("Access denied: you can only remove your own request."))
        }
        dao.deleteRedeemRequestById(requestId)
        return Result.success(Unit)
    }

    // --- Creator Redeem Code Giveaways ---

    fun observeGiveaways(): Flow<List<RedeemGiveawayEntity>> = dao.observeGiveaways()

    suspend fun createGiveaway(
        isAdmin: Boolean,
        title: String,
        rewardType: String,
        code: String,
        creatorName: String,
        creatorEmail: String,
        maxClaims: Int = 25
    ): Result<Long> {
        if (!isAdmin) {
            return Result.failure(SecurityException("Access denied: enable Creator/Admin Panel to host a giveaway."))
        }
        val cleanTitle = title.trim()
        val cleanCode = code.trim()
        if (cleanTitle.isBlank()) {
            return Result.failure(IllegalArgumentException("Giveaway title is required."))
        }
        if (cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid redeem code (minimum 4 characters)."))
        }
        val id = dao.insertGiveaway(
            RedeemGiveawayEntity(
                title = cleanTitle.take(100),
                rewardType = rewardType.trim().ifBlank { "Google Play / Game Code" }.take(60),
                code = cleanCode.take(64),
                creatorName = creatorName.trim().ifBlank { "Harshgamer113" },
                creatorEmail = creatorEmail.trim().lowercase(),
                maxClaims = maxClaims.coerceIn(1, 500),
                claimCount = 0,
                isActive = true
            )
        )
        return Result.success(id)
    }

    suspend fun claimGiveaway(
        giveawayId: Long,
        userEmail: String
    ): Result<String> {
        val cleanEmail = userEmail.trim().lowercase()
        if (cleanEmail.isBlank()) {
            return Result.failure(IllegalStateException("Please log in to claim giveaway codes."))
        }
        val existing = dao.getGiveawayById(giveawayId)
            ?: return Result.failure(IllegalStateException("Giveaway not found."))
        if (!existing.isActive || existing.claimCount >= existing.maxClaims) {
            return Result.failure(IllegalStateException("This giveaway has ended or reached max claims."))
        }
        val claimedEmails = existing.claimedByEmails
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
        if (cleanEmail in claimedEmails) {
            return Result.success(existing.code)
        }
        val updatedEmails = (claimedEmails + cleanEmail).joinToString(",")
        val nextCount = existing.claimCount + 1
        dao.updateGiveaway(
            existing.copy(
                claimedByEmails = updatedEmails,
                claimCount = nextCount,
                isActive = nextCount < existing.maxClaims
            )
        )
        return Result.success(existing.code)
    }

    suspend fun deleteGiveaway(
        giveawayId: Long,
        isAdmin: Boolean
    ): Result<Unit> {
        if (!isAdmin) {
            return Result.failure(SecurityException("Only Creator/Admin can remove a giveaway."))
        }
        dao.deleteGiveawayById(giveawayId)
        return Result.success(Unit)
    }
}
