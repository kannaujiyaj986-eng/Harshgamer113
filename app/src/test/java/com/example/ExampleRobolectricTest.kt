package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HarshgamerDatabase
import com.example.data.repository.AuthRepository
import com.example.data.repository.ChatRepository
import com.example.data.repository.FriendRepository
import com.example.data.repository.HarshgamerRepository
import com.example.data.repository.LocalGamerUser
import com.example.data.repository.RedeemRepository
import com.example.data.repository.VideoRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: HarshgamerDatabase
    private lateinit var repository: HarshgamerRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var videoRepository: VideoRepository
    private lateinit var chatRepository: ChatRepository
    private lateinit var redeemRepository: RedeemRepository
    private lateinit var friendRepository: FriendRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, HarshgamerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = database.harshgamerDao()
        repository = HarshgamerRepository(dao)
        authRepository = AuthRepository(context, dao)
        videoRepository = VideoRepository(dao)
        redeemRepository = RedeemRepository(dao)
        friendRepository = FriendRepository(dao)
        chatRepository = ChatRepository(dao) {
            authRepository.currentUser.value ?: LocalGamerUser("Tester113", "tester@harshgamer.app", "tester113")
        }
        authRepository.logout()
    }

    @After
    fun tearDown() {
        authRepository.logout()
        database.close()
    }

    @Test
    fun appNameMatchesHarshgamer113() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Harshgamer113", appName)
        assertEquals("https://discord.com/invite/JHX5mh7WM", context.getString(R.string.community_discord_url))
        assertEquals("https://t.me/+sGwFQdTJIL4zN2Q1", context.getString(R.string.community_telegram_url))
        assertEquals("https://www.instagram.com/harshgamer113/", context.getString(R.string.community_instagram_url))
        assertEquals("https://www.whatsapp.com/channel/0029VbD6TLnKGGGJrPKb1a2R", context.getString(R.string.community_whatsapp_url))
        assertEquals("UID-9776197811", context.getString(R.string.creator_uid_value))
    }

    @Test
    fun repositorySeedsVideosChatsLoadoutsAndPlaceholderAi() = runTest {
        repository.ensureSeeded()
        assertTrue(repository.loadouts.first().isNotEmpty())
        assertTrue(videoRepository.getVideos().isNotEmpty())
        assertTrue(chatRepository.messages("global").first().isNotEmpty())

        chatRepository.send("Ready for Erangel scrim!", "scrims")
        assertTrue(chatRepository.messages("scrims").first().any { it.text == "Ready for Erangel scrim!" })

        val aiResult = repository.generateAiStudioIdeas("BGMI 4-finger clutch", "Video Titles")
        assertTrue(aiResult.isSuccess)
        assertTrue(aiResult.getOrNull().orEmpty().contains("Sample Placeholder Response"))
    }

    @Test
    fun chatRepositoryReportBlockUnblockAndAskQuestionWork() = runTest {
        repository.ensureSeeded()
        val globalMsg = chatRepository.messages("global").first().first { !it.isFromCurrentUser }

        chatRepository.reportMessage(globalMsg, "Spam or Ads")
        assertEquals(1, database.harshgamerDao().getReportCount())

        chatRepository.blockUser(globalMsg.senderId, globalMsg.senderName)
        assertTrue(chatRepository.blockedList().contains(globalMsg.senderId))

        chatRepository.unblockUser(globalMsg.senderId)
        assertFalse(chatRepository.blockedList().contains(globalMsg.senderId))

        chatRepository.askQuestion("How do I join Tonight's Night Clash?")
        val questions = chatRepository.myQuestions()
        assertEquals(1, questions.size)
        assertEquals("How do I join Tonight's Night Clash?", questions.first()["question"])
    }

    @Test
    fun videoRepositoryOwnerIsolationEditDeleteAndAdminCheckWork() = runTest {
        videoRepository.saveVideo(
            title = "120 FPS TDM Clutch",
            desc = "Handcam gameplay",
            category = "Montages",
            videoUrl = "https://res.cloudinary.com/demo/video/upload/sample.mp4",
            thumbUrl = "https://example.com/thumb.jpg",
            uploadedBy = "AlphaPlayer",
            ownerEmail = "alpha@harshgamer.app"
        )
        val saved = videoRepository.getVideos().first { it.title == "120 FPS TDM Clutch" }
        videoRepository.incrementViews(saved.id)
        val afterView = videoRepository.getVideos().first { it.id == saved.id }
        assertEquals(1L, afterView.views)

        assertTrue(videoRepository.isAdmin("squad113@harshgamer.app", false))
        assertFalse(videoRepository.isAdmin("player@example.com", false))

        // Cross-user edit/delete must be rejected with SecurityException
        val foreignEdit = videoRepository.updateVideoDetails(
            videoId = saved.id,
            currentUserEmail = "intruder@example.com",
            isAdmin = false,
            title = "Hacked Title",
            desc = "",
            category = "Montages",
            thumbUrl = ""
        )
        assertTrue(foreignEdit.isFailure)
        assertTrue(foreignEdit.exceptionOrNull() is SecurityException)

        val foreignDelete = videoRepository.deleteVideo(
            id = saved.id,
            currentUserEmail = "intruder@example.com",
            isAdmin = false
        )
        assertTrue(foreignDelete.isFailure)
        assertTrue(foreignDelete.exceptionOrNull() is SecurityException)

        // Owner edit and delete succeed
        val ownerEdit = videoRepository.updateVideoDetails(
            videoId = saved.id,
            currentUserEmail = "alpha@harshgamer.app",
            isAdmin = false,
            title = "120 FPS Erangel Clutch",
            desc = "Updated desc",
            category = "Montages",
            thumbUrl = "https://example.com/thumb2.jpg"
        )
        assertTrue(ownerEdit.isSuccess)
        assertEquals("120 FPS Erangel Clutch", videoRepository.getVideos().first { it.id == saved.id }.title)

        val ownerDelete = videoRepository.deleteVideo(
            id = saved.id,
            currentUserEmail = "alpha@harshgamer.app",
            isAdmin = false
        )
        assertTrue(ownerDelete.isSuccess)
        assertFalse(videoRepository.getVideos().any { it.id == saved.id })
    }

    @Test
    fun localAuthSignupLoginResetChangePasswordAndRememberMeWork() = runTest {
        authRepository.ensureSeedCreatorAccount()
        assertFalse(authRepository.isLoggedIn)

        val signupRes = authRepository.signup(
            displayName = "HarshFan",
            email = "fan@harshgamer.app",
            password = "secret123",
            username = "harsh_fan_113",
            rememberMe = false
        )
        assertTrue(signupRes.isSuccess)
        assertTrue(authRepository.isLoggedIn)
        assertFalse(authRepository.rememberLogin.value)

        // New instance should NOT auto-login when rememberMe was false
        val reloadedAuth = AuthRepository(context, database.harshgamerDao())
        assertFalse(reloadedAuth.isLoggedIn)

        authRepository.logout()
        assertFalse(authRepository.isLoggedIn)

        val resetRes = authRepository.resetPassword("fan@harshgamer.app", "newpass456")
        assertTrue(resetRes.isSuccess)

        val loginRes = authRepository.login("fan@harshgamer.app", "newpass456", rememberMe = true)
        assertTrue(loginRes.isSuccess)
        assertEquals("HarshFan", authRepository.currentUser.value?.displayName)
        assertEquals("harsh_fan_113", authRepository.currentUser.value?.username)

        val changeRes = authRepository.changePassword("newpass456", "finalpass789")
        assertTrue(changeRes.isSuccess)
        authRepository.logout()
        assertTrue(authRepository.login("fan@harshgamer.app", "finalpass789").isSuccess)
    }

    @Test
    fun profileUpdateEnforcesOwnerIsolation() = runTest {
        authRepository.signup("Bravo", "bravo@harshgamer.app", "pass1234", "bravo113")
        val denied = repository.updateProfile(
            ownerEmail = "bravo@harshgamer.app",
            currentUserEmail = "attacker@harshgamer.app",
            username = "hacked",
            fullName = "Hacked",
            gamerTag = "Hacked",
            mainGame = "BGMI",
            role = "Sniper",
            deviceName = "PC",
            targetKd = "9.9",
            bio = "Unauthorized"
            ,
            avatarUri = "",
            coverUri = ""
        )
        assertTrue(denied.isFailure)
        assertTrue(denied.exceptionOrNull() is SecurityException)

        val allowed = repository.updateProfile(
            ownerEmail = "bravo@harshgamer.app",
            currentUserEmail = "bravo@harshgamer.app",
            username = "bravo_pro",
            fullName = "Bravo Gaming",
            gamerTag = "HG_Bravo",
            mainGame = "BGMI",
            role = "IGL",
            deviceName = "120FPS Tablet",
            targetKd = "6.2 K/D",
            bio = "Squad 113 Sniper",
            avatarUri = "file:///avatars/bravo.jpg",
            coverUri = "file:///covers/bravo_bg.jpg"
        )
        assertTrue(allowed.isSuccess)
        val stored = repository.observePlayerProfile("bravo@harshgamer.app").first()
        assertEquals("Bravo Gaming", stored?.fullName)
        assertEquals("bravo_pro", stored?.username)
        assertEquals("file:///avatars/bravo.jpg", stored?.avatarUri)
        assertEquals("file:///covers/bravo_bg.jpg", stored?.coverUri)
    }

    @Test
    fun redeemCodeEnforces1000ViewsYouTubeLinkAndCreatorIssuanceSecurity() = runTest {
        // Invalid URL rejected
        val badUrl = redeemRepository.submitRedeemRequest(
            requesterEmail = "player@harshgamer.app",
            requesterName = "PlayerOne",
            youtubeUrl = "https://example.com/not-youtube",
            videoTitle = "Test",
            viewCount = 5000L,
            verifiedByFetch = false,
            rewardNote = "Google Play"
        )
        assertTrue(badUrl.isFailure)

        // Under 1000 views rejected
        val lowViews = redeemRepository.submitRedeemRequest(
            requesterEmail = "player@harshgamer.app",
            requesterName = "PlayerOne",
            youtubeUrl = "https://youtu.be/dQw4w9WgXcQ",
            videoTitle = "My Gameplay",
            viewCount = 999L,
            verifiedByFetch = true,
            rewardNote = "Google Play"
        )
        assertTrue(lowViews.isFailure)

        // Valid 1000+ views YouTube link succeeds
        val submitted = redeemRepository.submitRedeemRequest(
            requesterEmail = "player@harshgamer.app",
            requesterName = "PlayerOne",
            youtubeUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=5s",
            videoTitle = "Squad 113 1v4 Clutch",
            viewCount = 1520L,
            verifiedByFetch = true,
            rewardNote = "BGMI UC"
        )
        assertTrue(submitted.isSuccess)
        val reqId = submitted.getOrThrow()

        // Duplicate submission for the same video blocked
        val duplicate = redeemRepository.submitRedeemRequest(
            requesterEmail = "player@harshgamer.app",
            requesterName = "PlayerOne",
            youtubeUrl = "https://youtu.be/dQw4w9WgXcQ",
            videoTitle = "Duplicate",
            viewCount = 1600L,
            verifiedByFetch = false,
            rewardNote = ""
        )
        assertTrue(duplicate.isFailure)

        // Non-admin cannot issue redeem code
        val unauthorizedIssue = redeemRepository.issueRedeemCode(
            requestId = reqId,
            isAdmin = false,
            redeemCode = "HG113-FREE-9999",
            adminNote = "Self approved"
        )
        assertTrue(unauthorizedIssue.isFailure)
        assertTrue(unauthorizedIssue.exceptionOrNull() is SecurityException)

        // Admin/Creator issues redeem code successfully
        val sampleCode = redeemRepository.generateFormattedRedeemCode()
        assertTrue(sampleCode.startsWith("HG113-"))
        val authorizedIssue = redeemRepository.issueRedeemCode(
            requestId = reqId,
            isAdmin = true,
            redeemCode = sampleCode,
            adminNote = "Verified 1.5K views!"
        )
        assertTrue(authorizedIssue.isSuccess)

        val userList = redeemRepository.observeUserRequests("player@harshgamer.app").first()
        assertEquals(1, userList.size)
        assertEquals(RedeemRepository.STATUS_ISSUED, userList.first().status)
        assertEquals(sampleCode, userList.first().redeemCode)
    }

    @Test
    fun videoShortsLikesAndStorageDetectionWork() = runTest {
        assertEquals("TERABOX", videoRepository.detectStorageType("https://www.terabox.com/s/1abcXYZ"))
        assertEquals("LOCAL", videoRepository.detectStorageType("file:///data/user/0/app/files/videos/clip.mp4"))
        assertEquals("YOUTUBE", videoRepository.detectStorageType("https://youtu.be/dQw4w9WgXcQ"))

        videoRepository.saveVideo(
            title = "BGMI Headshot #Shorts",
            desc = "M416 1v4",
            category = "Shorts",
            videoUrl = "file:///videos/bgmi_short.mp4",
            thumbUrl = "",
            uploadedBy = "Harshgamer113",
            ownerEmail = "squad113@harshgamer.app",
            duration = "00:29",
            isShort = true,
            storageType = "LOCAL"
        )
        val savedShort = videoRepository.getVideos().first { it.title == "BGMI Headshot #Shorts" }
        assertTrue(savedShort.isShort)
        assertEquals("LOCAL", savedShort.storageType)
        assertFalse(savedShort.isLiked)
        assertEquals(0L, savedShort.likesCount)

        videoRepository.toggleLiked(savedShort)
        val liked = videoRepository.getVideos().first { it.id == savedShort.id }
        assertTrue(liked.isLiked)
        assertEquals(1L, liked.likesCount)
    }

    @Test
    fun redeemGiveawaysEnforceAdminAndClaimLimits() = runTest {
        val nonAdminRes = redeemRepository.createGiveaway(
            isAdmin = false,
            title = "Fake Drop",
            rewardType = "Diamonds",
            code = "FAKE-1234",
            creatorName = "User",
            creatorEmail = "user@example.com"
        )
        assertTrue(nonAdminRes.isFailure)
        assertTrue(nonAdminRes.exceptionOrNull() is SecurityException)

        val dropId = redeemRepository.createGiveaway(
            isAdmin = true,
            title = "Sunday BGMI Code Drop",
            rewardType = "BGMI UC Code",
            code = "BGMI113-SUNDAY-777",
            creatorName = "Harshgamer113",
            creatorEmail = "squad113@harshgamer.app",
            maxClaims = 1
        ).getOrThrow()

        val firstClaim = redeemRepository.claimGiveaway(dropId, "winner1@harshgamer.app")
        assertTrue(firstClaim.isSuccess)
        assertEquals("BGMI113-SUNDAY-777", firstClaim.getOrNull())

        // Second user rejected because maxClaims = 1 reached
        val secondClaim = redeemRepository.claimGiveaway(dropId, "winner2@harshgamer.app")
        assertTrue(secondClaim.isFailure)
    }

    @Test
    fun tournamentHostingAndOwnerIsolationWork() = runTest {
        val res = repository.createTournament(
            title = "Valorant Ascent Free Custom",
            game = "Valorant",
            mode = "5v5 Custom",
            mapName = "Ascent",
            scheduleLabel = "Tonight • 8:00 PM IST",
            customTimeLabel = "Room opens 7:45 PM • Match 8:00 PM",
            entryFee = "FREE",
            prizeLabel = "Free Redeem Code",
            roomIdAndPass = "ID 998811 • Pass 113",
            rulesDetails = "No cheats • Fair play",
            maxSlots = 16,
            organizerName = "HostPlayer",
            organizerEmail = "host@harshgamer.app"
        )
        assertTrue(res.isSuccess)
        val createdId = res.getOrThrow()

        val stored = repository.scrims.first().first { it.id == createdId }
        assertEquals("FREE", stored.entryFee)
        assertEquals("Valorant", stored.game)
        assertEquals("Room opens 7:45 PM • Match 8:00 PM", stored.customTimeLabel)

        val intruderDelete = repository.deleteTournament(createdId, "intruder@harshgamer.app", isAdmin = false)
        assertTrue(intruderDelete.isFailure)
        assertTrue(intruderDelete.exceptionOrNull() is SecurityException)

        val ownerDelete = repository.deleteTournament(createdId, "host@harshgamer.app", isAdmin = false)
        assertTrue(ownerDelete.isSuccess)
        assertFalse(repository.scrims.first().any { it.id == createdId })
    }

    @Test
    fun shortsSeedIdempotentlyAiAskAnythingAndAuthStringsWork() = runTest {
        repository.ensureSeeded()
        repository.ensureSeeded()
        val videos = videoRepository.getVideos()
        val seededShorts = videos.filter { it.isShort }
        assertTrue(seededShorts.size >= 10)
        assertTrue(seededShorts.all { it.storageType == "YOUTUBE" })

        val askAnyRes = repository.generateAiStudioIdeas("How to grow BGMI YouTube channel", "Ask Anything")
        assertTrue(askAnyRes.isSuccess)
        assertTrue(askAnyRes.getOrNull().orEmpty().contains("Sample Placeholder Response"))

        val scriptRes = repository.generateAiStudioIdeas("1v4 Erangel Rush", "Video Script")
        assertTrue(scriptRes.isSuccess)
        assertTrue(scriptRes.getOrNull().orEmpty().contains("Sample Placeholder Response"))

        val hostTournamentRes = repository.createTournament(
            title = "Custom Clash Room",
            game = "PUBG Mobile",
            mode = "Classic Squad",
            mapName = "Miramar",
            scheduleLabel = "9:00 PM IST",
            customTimeLabel = "Room 8:45 PM",
            entryFee = "FREE",
            prizeLabel = "Crown",
            roomIdAndPass = "ID 113 • Pass 113",
            rulesDetails = "Fair play",
            maxSlots = 12,
            organizerName = "CustomName113",
            organizerEmail = "player@harshgamer.app"
        )
        assertTrue(hostTournamentRes.isSuccess)
        val created = repository.scrims.first().first { it.id == hostTournamentRes.getOrThrow() }
        assertEquals("CustomName113", created.organizerName)

        assertEquals("Welcome Back", context.getString(R.string.auth_welcome_back))
        assertEquals("Create New Account", context.getString(R.string.auth_create_new_account))
        assertTrue(context.getString(R.string.app_slogan).isNotBlank())

        val supported = com.example.data.SupportedGames.ALL
        assertTrue(supported.containsAll(listOf("BGMI", "PUBG Mobile", "CODM", "Valorant", "Fortnite", "GTA V", "Roblox")))
        assertFalse(supported.any { it.equals("Free Fire", ignoreCase = true) })
        assertFalse(supported.any { it.equals("Minecraft", ignoreCase = true) })
        assertFalse(supported.any { it.equals("Indie Dev Tycoon", ignoreCase = true) })
    }

    @Test
    fun whiteAndBlackThemePreferencePersistsInAuthRepository() {
        assertTrue(authRepository.isDarkTheme.value)

        authRepository.setDarkTheme(false)
        assertFalse(authRepository.isDarkTheme.value)

        val reloadedWhite = AuthRepository(context, database.harshgamerDao())
        assertFalse(reloadedWhite.isDarkTheme.value)

        reloadedWhite.setDarkTheme(true)
        assertTrue(reloadedWhite.isDarkTheme.value)

        val reloadedBlack = AuthRepository(context, database.harshgamerDao())
        assertTrue(reloadedBlack.isDarkTheme.value)
    }

    @Test
    fun friendSearchRequestsAcceptDeclineAndDirectMessagingWork() = runTest {
        repository.ensureSeeded()
        authRepository.signup("Alice", "alice@harshgamer.app", "pass1234", "alice_113").getOrThrow()
        authRepository.signup("Bob", "bob@harshgamer.app", "pass1234", "bob_113").getOrThrow()

        val allProfiles = friendRepository.observeAllProfiles().first()
        val searchBob = friendRepository.searchProfiles(allProfiles, "alice@harshgamer.app", "@bob_113")
        assertEquals(1, searchBob.size)
        assertEquals("bob@harshgamer.app", searchBob.first().ownerEmail)

        val searchPubg = friendRepository.searchProfiles(allProfiles, "alice@harshgamer.app", "PUBG Mobile")
        assertTrue(searchPubg.any { it.username == "rohan_clutch" })
        assertFalse(searchPubg.any { it.ownerEmail == "alice@harshgamer.app" })

        val reqId = friendRepository.sendFriendRequest(
            senderEmail = "alice@harshgamer.app",
            senderName = "Alice",
            senderUsername = "alice_113",
            receiverProfile = searchBob.first()
        ).getOrThrow()

        // Sender cannot accept their own sent request
        val illegalAccept = friendRepository.acceptFriendRequest(reqId, "alice@harshgamer.app")
        assertTrue(illegalAccept.isFailure)
        assertTrue(illegalAccept.exceptionOrNull() is SecurityException)

        // Recipient accepts friend request
        val acceptRes = friendRepository.acceptFriendRequest(reqId, "bob@harshgamer.app")
        assertTrue(acceptRes.isSuccess)
        assertEquals("alice@harshgamer.app", acceptRes.getOrNull())
        val aliceRequests = friendRepository.observeFriendRequests("alice@harshgamer.app").first()
        assertEquals(FriendRepository.STATUS_ACCEPTED, aliceRequests.first { it.id == reqId }.status)

        // 1-on-1 Direct Messaging
        assertTrue(
            friendRepository.sendDirectMessage(
                "alice@harshgamer.app",
                "Alice",
                "bob@harshgamer.app",
                "   "
            ).isFailure
        )
        assertTrue(
            friendRepository.sendDirectMessage(
                "alice@harshgamer.app",
                "Alice",
                "bob@harshgamer.app",
                "Join tonight BGMI custom?"
            ).isSuccess
        )
        assertTrue(
            friendRepository.sendDirectMessage(
                "bob@harshgamer.app",
                "Bob",
                "alice@harshgamer.app",
                "Yes, sending room ID now!"
            ).isSuccess
        )

        val dmThread = friendRepository.observeDirectMessages("alice@harshgamer.app", "bob@harshgamer.app").first()
        assertEquals(3, dmThread.size)
        assertTrue(dmThread[0].message.contains("Friend request accepted"))
        assertEquals("Join tonight BGMI custom?", dmThread[1].message)
        assertEquals("Yes, sending room ID now!", dmThread[2].message)
    }
}
