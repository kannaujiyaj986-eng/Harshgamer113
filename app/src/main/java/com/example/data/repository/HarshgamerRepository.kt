package com.example.data.repository

import com.example.data.local.AiPromptLogEntity
import com.example.data.local.HarshgamerDao
import com.example.data.local.LoadoutEntity
import com.example.data.local.MatchLogEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScrimEntity
import com.example.data.local.SquadNoteEntity
import com.example.data.local.VideoItemEntity
import kotlinx.coroutines.flow.Flow

class HarshgamerRepository(
    private val dao: HarshgamerDao,
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) {

    val loadouts: Flow<List<LoadoutEntity>> = dao.observeLoadouts()
    val scrims: Flow<List<ScrimEntity>> = dao.observeScrims()
    val matchLogs: Flow<List<MatchLogEntity>> = dao.observeMatchLogs()
    val squadNotes: Flow<List<SquadNoteEntity>> = dao.observeSquadNotes()
    val aiLogs: Flow<List<AiPromptLogEntity>> = dao.observeAiLogs()

    fun observePlayerProfile(email: String): Flow<PlayerProfileEntity?> =
        dao.observePlayerProfile(email.trim().lowercase())

    val isLiveGeminiEnabled: Boolean
        get() = aiRepository.isLiveGeminiEnabled

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (dao.getLoadoutCount() == 0) {
            dao.insertLoadouts(
                listOf(
                    LoadoutEntity(
                        title = "HG113 Laser M416 Spray",
                        game = "BGMI",
                        code = "7381-9940-1132-8854",
                        cameraSens = 118,
                        adsSens = 104,
                        gyroSens = 335,
                        clawStyle = "4-Finger + Full Gyro",
                        notes = "Zero vertical kick up to 150m with 3x/4x red-dot swap.",
                        isFavorite = true,
                        isDefault = true,
                        createdAt = now - 4000L
                    ),
                    LoadoutEntity(
                        title = "PUBG Mobile Zero-Kick AKM",
                        game = "PUBG Mobile",
                        code = "PUBGM-113-AKM-6820-GYRO",
                        cameraSens = 132,
                        adsSens = 114,
                        gyroSens = 310,
                        clawStyle = "4-Finger Full Gyro",
                        notes = "Crisp close-to-mid AKM spray with quick red-dot tracking.",
                        isFavorite = true,
                        isDefault = true,
                        createdAt = now - 3000L
                    ),
                    LoadoutEntity(
                        title = "Ranked Rush SMG Kinetic",
                        game = "CODM",
                        code = "CODM-HG113-7741-SLIDE",
                        cameraSens = 145,
                        adsSens = 128,
                        gyroSens = 260,
                        clawStyle = "4-Finger Claw",
                        notes = "Tuned for slide-cancel flicks and tight hipfire tracking.",
                        isFavorite = false,
                        isDefault = true,
                        createdAt = now - 2000L
                    ),
                    LoadoutEntity(
                        title = "Radiant Micro-Flick 1600",
                        game = "Valorant",
                        code = "VAL-0;P;c;5;h;0;0l;4;0o;1",
                        cameraSens = 38,
                        adsSens = 95,
                        gyroSens = 0,
                        clawStyle = "0.24 Sens • 1600 DPI",
                        notes = "Cyan 1-4-2-0 static crosshair with crisp head-level micro-control.",
                        isFavorite = false,
                        isDefault = true,
                        createdAt = now - 1500L
                    ),
                    LoadoutEntity(
                        title = "Fortnite Zero Build Lock-On",
                        game = "Fortnite",
                        code = "FN-113-ZB-8840-FLICK",
                        cameraSens = 140,
                        adsSens = 115,
                        gyroSens = 0,
                        clawStyle = "Turbo Edit + Rapid Track",
                        notes = "Balanced look/ADS speed for Zero Build mid-range tracking.",
                        isFavorite = false,
                        isDefault = true,
                        createdAt = now - 1000L
                    )
                )
            )
        }

        if (dao.getScrimCount() == 0) {
            dao.insertScrims(
                listOf(
                    ScrimEntity(
                        title = "PUBG Mobile Miramar Squad Clash",
                        game = "PUBG Mobile",
                        mode = "Classic Squad",
                        mapName = "Miramar",
                        scheduleLabel = "Tonight • 7:30 PM IST",
                        customTimeLabel = "Custom Room Opens 7:15 PM • Match 7:30 PM",
                        entryFee = "FREE",
                        prizeLabel = "Free Redeem Code + MVP Crown",
                        roomIdAndPass = "Room ID posted 15 min before match",
                        rulesDetails = "No Emulator • Fair Play • Winner send screenshot for Redeem Code",
                        organizerName = "Harshgamer113",
                        organizerEmail = "squad113@harshgamer.app",
                        maxSlots = 16,
                        filledSlots = 11
                    ),
                    ScrimEntity(
                        title = "Harshgamer113 Night Clash",
                        game = "BGMI",
                        mode = "Squad TPP",
                        mapName = "Erangel",
                        scheduleLabel = "Tonight • 9:00 PM IST",
                        customTimeLabel = "Room Opens 8:45 PM • Start 9:00 PM",
                        entryFee = "FREE",
                        prizeLabel = "MVP Crown + Showcase",
                        roomIdAndPass = "Check Lobby Chat 15 min prior",
                        rulesDetails = "Level 30+ accounts • No emulators • Top 3 squads qualify for Sunday Finals",
                        organizerName = "Harshgamer113",
                        organizerEmail = "squad113@harshgamer.app",
                        maxSlots = 25,
                        filledSlots = 19
                    ),
                    ScrimEntity(
                        title = "Cyber Arena SnD Gauntlet",
                        game = "CODM",
                        mode = "5v5 Search & Destroy",
                        mapName = "Standoff",
                        scheduleLabel = "Saturday • 8:00 PM IST",
                        customTimeLabel = "Lobby Open 7:50 PM IST",
                        entryFee = "FREE",
                        prizeLabel = "Top Fragger Badge",
                        rulesDetails = "Standard competitive ruleset • Best of 3 maps",
                        organizerName = "Harshgamer113",
                        organizerEmail = "squad113@harshgamer.app",
                        maxSlots = 12,
                        filledSlots = 8
                    ),
                    ScrimEntity(
                        title = "Valorant Ascent 5v5 Showdown",
                        game = "Valorant",
                        mode = "5v5 Custom",
                        mapName = "Ascent",
                        scheduleLabel = "Sunday • 6:00 PM IST",
                        customTimeLabel = "Party Lobby Opens 5:45 PM IST",
                        entryFee = "FREE",
                        prizeLabel = "MVP Spotlight + Redeem Drop",
                        rulesDetails = "Tournament mode enabled • Overtime ON • Fair play",
                        organizerName = "Harshgamer113",
                        organizerEmail = "squad113@harshgamer.app",
                        maxSlots = 10,
                        filledSlots = 6
                    )
                )
            )
        }

        if (dao.getMatchLogCount() == 0) {
            dao.insertMatchLogs(
                listOf(
                    MatchLogEntity(
                        game = "BGMI",
                        mode = "Squad Classic",
                        mapName = "Erangel",
                        kills = 14,
                        placement = 1,
                        damage = 2180,
                        notes = "Clutched final 1v3 at Pochinki ridge with 4x M416.",
                        playedAt = now - 86_400_000L
                    ),
                    MatchLogEntity(
                        game = "BGMI",
                        mode = "TDM Warehouse",
                        mapName = "Warehouse",
                        kills = 21,
                        placement = 1,
                        damage = 2850,
                        notes = "Warmup drill using 335 gyro sensitivity.",
                        playedAt = now - 43_200_000L
                    ),
                    MatchLogEntity(
                        game = "Valorant",
                        mode = "5v5 Competitive",
                        mapName = "Ascent",
                        kills = 24,
                        placement = 1,
                        damage = 3420,
                        notes = "Double Sheriff opening picks on round 4 clutch.",
                        playedAt = now - 14_400_000L
                    )
                )
            )
        }

        if (dao.getSquadNoteCount() == 0) {
            dao.insertSquadNotes(
                listOf(
                    SquadNoteEntity(
                        title = "Erangel Hot-Drop Split",
                        category = "Drop Spot",
                        content = "Pochinki East church compound: IGL takes roof for mid-street info while entry clears lower garage.",
                        isPinned = true,
                        createdAt = now - 5000L
                    ),
                    SquadNoteEntity(
                        title = "Gyro Recoil Warmup (10 min)",
                        category = "Recoil Tip",
                        content = "Practice 60m moving targets in training grounds with no compensator before ranked queue.",
                        isPinned = false,
                        createdAt = now - 2500L
                    ),
                    SquadNoteEntity(
                        title = "Season Goal: Conqueror Push",
                        category = "Goal",
                        content = "Maintain 4.5+ K/D across 40 squad matches with consistent top-5 rotations.",
                        isPinned = false,
                        createdAt = now - 1200L
                    )
                )
            )
        }

        val communityProfiles = listOf(
            PlayerProfileEntity(
                ownerEmail = "squad113@harshgamer.app",
                username = "harshgamer113",
                fullName = "Harshgamer113",
                gamerTag = "Harshgamer113",
                mainGame = "BGMI",
                role = "IGL • Assaulter",
                deviceName = "120FPS Pro OLED",
                targetKd = "5.0 K/D",
                bio = "Pro Esports Creator • 4-Finger Gyro • Squad 113 Official Hub."
            ),
            PlayerProfileEntity(
                ownerEmail = "aarav@harshgamer.app",
                username = "aarav_igl",
                fullName = "Aarav Sharma",
                gamerTag = "Aarav_IGL",
                mainGame = "BGMI",
                role = "Squad Lead • IGL",
                deviceName = "ROG Phone 8",
                targetKd = "5.4 K/D",
                bio = "Season 11 Conqueror IGL • Looking for 4-finger gyro assaulters."
            ),
            PlayerProfileEntity(
                ownerEmail = "rohan@harshgamer.app",
                username = "rohan_clutch",
                fullName = "Rohan Verma",
                gamerTag = "RohanClutch",
                mainGame = "PUBG Mobile",
                role = "Entry Rusher",
                deviceName = "iQOO 120FPS",
                targetKd = "4.8 K/D",
                bio = "PUBG Mobile & CODM close-range squad specialist."
            ),
            PlayerProfileEntity(
                ownerEmail = "vikram@harshgamer.app",
                username = "vikram_op",
                fullName = "Vikram Singh",
                gamerTag = "Vikram_OP",
                mainGame = "Valorant",
                role = "Duelist • Sniper",
                deviceName = "OnePlus 12R",
                targetKd = "4.6 K/D",
                bio = "Valorant & Apex Legends custom room host & Operator main."
            ),
            PlayerProfileEntity(
                ownerEmail = "priya@harshgamer.app",
                username = "priya_plays",
                fullName = "Priya Nair",
                gamerTag = "PriyaPlays",
                mainGame = "BGMI",
                role = "Entry Fragger",
                deviceName = "iPad Pro M2",
                targetKd = "6.1 K/D",
                bio = "120 FPS TDM daily grinder • Squad 113 regular."
            ),
            PlayerProfileEntity(
                ownerEmail = "kabir@harshgamer.app",
                username = "kabir_gtav",
                fullName = "Kabir Mehta",
                gamerTag = "KabirRP",
                mainGame = "GTA V",
                role = "Heist Lead • Driver",
                deviceName = "RTX Gaming Rig",
                targetKd = "4.2 K/D",
                bio = "GTA V Online, Fortnite & Rocket League daily squad events."
            )
        )
        communityProfiles.forEach { sample ->
            if (dao.getPlayerProfileOnce(sample.ownerEmail) == null) {
                dao.upsertPlayerProfile(sample)
            }
        }
        val defaultOwner = "squad113@harshgamer.app"

        val channelShortsUrl = "https://www.youtube.com/@harshgamer-113/shorts"
        val curatedVideos = listOf(
            VideoItemEntity(
                title = "1v4 Final Zone Clutch + Zero Recoil 4-Finger Gyro Code",
                category = "Montages",
                duration = "12:48",
                viewsLabel = "48K views",
                viewsCount = 48_000L,
                youtubeUrl = "https://youtube.com/@harshgamer-113",
                storageType = "YOUTUBE",
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Full Erangel ranked breakdown with live hand-cam and updated 335% red-dot gyro sensitivity.",
                isSaved = true,
                publishedAt = now - 10_000L
            ),
            VideoItemEntity(
                title = "BGMI & PUBG Mobile Sensitivity Masterclass (120 FPS Settings)",
                category = "Sensitivity Guides",
                duration = "15:20",
                viewsLabel = "72K views",
                viewsCount = 72_000L,
                youtubeUrl = "https://youtube.com/@harshgamer-113",
                storageType = "YOUTUBE",
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Step-by-step ADS, camera, and gyroscope tuning for close-range hipfire and mid-range sprays.",
                isSaved = false,
                publishedAt = now - 20_000L
            ),
            VideoItemEntity(
                title = "Harshgamer113 Night Clash Custom Rooms — Live Highlights",
                category = "Live Streams",
                duration = "44:15",
                viewsLabel = "31K views",
                viewsCount = 31_000L,
                youtubeUrl = "https://youtube.com/@harshgamer-113",
                storageType = "YOUTUBE",
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Community squad rotations, Pochinki hot-drops, and final circle callouts.",
                isSaved = false,
                publishedAt = now - 30_000L
            ),
            VideoItemEntity(
                title = "Top 5 TDM Drills to Win Every 1v1 Duel",
                category = "Sensitivity Guides",
                duration = "09:35",
                viewsLabel = "64K views",
                viewsCount = 64_000L,
                youtubeUrl = "https://youtube.com/@harshgamer-113",
                storageType = "YOUTUBE",
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Daily 10-minute crosshair placement, crouch-jiggle, and peek timing warmup routine.",
                isSaved = false,
                publishedAt = now - 40_000L
            ),
            VideoItemEntity(
                title = "1v4 Miramar Compound Wipe #Shorts",
                category = "Shorts",
                duration = "00:38",
                viewsLabel = "95K views",
                viewsCount = 95_000L,
                likesCount = 8_400L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "PUBG Mobile clean 4-headshot squad wipe in 18 seconds! #pubgmobile #shorts",
                isSaved = false,
                publishedAt = now - 5_000L
            ),
            VideoItemEntity(
                title = "Impossible 335% Gyro Red-Dot Spray #Shorts",
                category = "Shorts",
                duration = "00:44",
                viewsLabel = "112K views",
                viewsCount = 112_000L,
                likesCount = 10_200L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Zero recoil M416 spray from moving buggy — code inside Loadouts! #bgmi #shorts",
                isSaved = false,
                publishedAt = now - 4_500L
            ),
            VideoItemEntity(
                title = "Fastest Reflex Flicks in Valorant & CODM #Shorts",
                category = "Shorts",
                duration = "00:31",
                viewsLabel = "140K views",
                viewsCount = 140_000L,
                likesCount = 14_900L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "360-degree micro-flick combo for custom lobbies! #valorant #codm #shorts",
                isSaved = false,
                publishedAt = now - 4_000L
            ),
            VideoItemEntity(
                title = "M1887 Two-Shot Squad Wipe at Clock Tower #Shorts",
                category = "Shorts",
                duration = "00:29",
                viewsLabel = "88K views",
                viewsCount = 88_000L,
                likesCount = 7_650L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Insane close-range M1887 movement clutch in CS Ranked! #m1887 #shorts",
                isSaved = false,
                publishedAt = now - 3_500L
            ),
            VideoItemEntity(
                title = "AWM Quick-Scope Double Headshot Clutch #Shorts",
                category = "Shorts",
                duration = "00:26",
                viewsLabel = "126K views",
                viewsCount = 126_000L,
                likesCount = 11_300L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Clean no-scope + quick switch sniper wipe on @harshgamer-113! #sniper #shorts",
                isSaved = false,
                publishedAt = now - 3_000L
            ),
            VideoItemEntity(
                title = "2GB/4GB RAM Zero Lag Secret Settings 2026 #Shorts",
                category = "Shorts",
                duration = "00:49",
                viewsLabel = "165K views",
                viewsCount = 165_000L,
                likesCount = 16_400L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Smooth 60/90 FPS gameplay boost without frame drops! #harshgamer113 #shorts",
                isSaved = false,
                publishedAt = now - 2_500L
            ),
            VideoItemEntity(
                title = "1v3 Custom Room Comeback with 5 HP Left! #Shorts",
                category = "Shorts",
                duration = "00:35",
                viewsLabel = "79K views",
                viewsCount = 79_000L,
                likesCount = 6_900L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Heartbeat clutch in final zone tournament match! #customroom #shorts",
                isSaved = false,
                publishedAt = now - 2_000L
            ),
            VideoItemEntity(
                title = "Best Drag Headshot Sensitivity for Every Phone #Shorts",
                category = "Shorts",
                duration = "00:42",
                viewsLabel = "151K views",
                viewsCount = 151_000L,
                likesCount = 13_800L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "General 195 + Red Dot 182 settings for non-stop one-taps! #sensitivity #shorts",
                isSaved = false,
                publishedAt = now - 1_500L
            ),
            VideoItemEntity(
                title = "UMP + MP40 Headshot Combo Destruction #Shorts",
                category = "Shorts",
                duration = "00:33",
                viewsLabel = "92K views",
                viewsCount = 92_000L,
                likesCount = 8_100L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Ranked rush with UMP45 crouch-hipfire headshots! #codm #shorts",
                isSaved = false,
                publishedAt = now - 1_000L
            ),
            VideoItemEntity(
                title = "Harshgamer113 4-Finger HUD & Handcam Speed Test #Shorts",
                category = "Shorts",
                duration = "00:40",
                viewsLabel = "104K views",
                viewsCount = 104_000L,
                likesCount = 9_500L,
                isShort = true,
                storageType = "YOUTUBE",
                youtubeUrl = channelShortsUrl,
                uploadedBy = "Harshgamer113",
                ownerEmail = defaultOwner,
                description = "Check exact finger placement & fast switch controls! #handcam #shorts",
                isSaved = false,
                publishedAt = now - 500L
            )
        )

        val existingTitles = dao.getVideosOnce().map { it.title }.toSet()
        val missingVideos = curatedVideos.filter { it.title !in existingTitles }
        if (missingVideos.isNotEmpty()) {
            dao.insertVideos(missingVideos)
        }

        if (dao.getChatCount() == 0) {
            dao.insertChatMessages(
                listOf(
                    com.example.data.local.ChatMessageEntity(
                        roomId = "global",
                        senderId = "harshgamer113_official",
                        senderName = "Harshgamer113",
                        senderRole = "CREATOR",
                        message = "Welcome to Squad 113 Global Lounge! Drop your IGN or grab the latest M416 gyro code from Home.",
                        isFromCurrentUser = false,
                        sentAt = now - 600_000L
                    ),
                    com.example.data.local.ChatMessageEntity(
                        roomId = "global",
                        senderId = "aarav_igl_uid",
                        senderName = "Aarav_IGL",
                        senderRole = "SQUAD LEAD",
                        message = "Need 1 Assaulter for tonight's 9 PM Erangel Night Clash scrim. Who's ready?",
                        isFromCurrentUser = false,
                        sentAt = now - 300_000L
                    ),
                    com.example.data.local.ChatMessageEntity(
                        roomId = "scrims",
                        senderId = "rohan_clutch_uid",
                        senderName = "RohanClutch",
                        senderRole = "SNIPER",
                        message = "Room ID opens 15 minutes before start. Check Scrims tab to lock your slot!",
                        isFromCurrentUser = false,
                        sentAt = now - 180_000L
                    ),
                    com.example.data.local.ChatMessageEntity(
                        roomId = "bgmi",
                        senderId = "harshgamer113_official",
                        senderName = "Harshgamer113",
                        senderRole = "CREATOR",
                        message = "New 335% Red Dot Gyro spray code is live under Home -> Loadouts!",
                        isFromCurrentUser = false,
                        sentAt = now - 120_000L
                    ),
                    com.example.data.local.ChatMessageEntity(
                        roomId = "valorant",
                        senderId = "vikram_op_uid",
                        senderName = "Vikram_OP",
                        senderRole = "DUELIST",
                        message = "Anyone queueing Valorant 5v5 custom tonight? Using the Radiant 1600 DPI preset.",
                        isFromCurrentUser = false,
                        sentAt = now - 90_000L
                    )
                )
            )
        }
    }

    suspend fun toggleFavorite(loadout: LoadoutEntity) {
        dao.updateLoadout(loadout.copy(isFavorite = !loadout.isFavorite))
    }

    suspend fun addLoadout(
        title: String,
        game: String,
        code: String,
        cameraSens: Int,
        adsSens: Int,
        gyroSens: Int,
        clawStyle: String,
        notes: String
    ) {
        dao.insertLoadout(
            LoadoutEntity(
                title = title.trim(),
                game = game.trim(),
                code = code.trim(),
                cameraSens = cameraSens,
                adsSens = adsSens,
                gyroSens = gyroSens,
                clawStyle = clawStyle.trim(),
                notes = notes.trim(),
                isFavorite = false,
                isDefault = false
            )
        )
    }

    suspend fun deleteLoadout(id: Long) = dao.deleteLoadoutById(id)

    suspend fun registerForScrim(
        scrim: ScrimEntity,
        ign: String,
        squadName: String,
        role: String
    ) {
        val nextFilled = if (scrim.isRegistered) scrim.filledSlots else (scrim.filledSlots + 1).coerceAtMost(scrim.maxSlots)
        dao.updateScrim(
            scrim.copy(
                isRegistered = true,
                filledSlots = nextFilled,
                registeredIgn = ign.trim(),
                registeredSquad = squadName.trim(),
                registeredRole = role.trim()
            )
        )
    }

    suspend fun leaveScrim(scrim: ScrimEntity) {
        if (!scrim.isRegistered) return
        val nextFilled = (scrim.filledSlots - 1).coerceAtLeast(0)
        dao.updateScrim(
            scrim.copy(
                isRegistered = false,
                filledSlots = nextFilled,
                registeredIgn = "",
                registeredSquad = "",
                registeredRole = ""
            )
        )
    }

    suspend fun createTournament(
        title: String,
        game: String,
        mode: String,
        mapName: String,
        scheduleLabel: String,
        customTimeLabel: String,
        entryFee: String,
        prizeLabel: String,
        roomIdAndPass: String,
        rulesDetails: String,
        maxSlots: Int,
        organizerName: String,
        organizerEmail: String
    ): Result<Long> {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            return Result.failure(IllegalArgumentException("Tournament title is required."))
        }
        val cleanSchedule = scheduleLabel.trim()
        val cleanCustomTime = customTimeLabel.trim().ifBlank { cleanSchedule }
        if (cleanCustomTime.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter custom room timing / schedule."))
        }
        val id = dao.insertScrim(
            ScrimEntity(
                title = cleanTitle.take(100),
                game = game.trim().ifBlank { "BGMI" },
                mode = mode.trim().ifBlank { "Squad TPP" },
                mapName = mapName.trim().ifBlank { "Erangel" },
                scheduleLabel = cleanSchedule.ifBlank { cleanCustomTime },
                customTimeLabel = cleanCustomTime.take(120),
                entryFee = entryFee.trim().ifBlank { "FREE" }.uppercase(),
                prizeLabel = prizeLabel.trim().ifBlank { "Free Redeem Code + Winner Crown" }.take(100),
                roomIdAndPass = roomIdAndPass.trim().take(120),
                rulesDetails = rulesDetails.trim().take(400),
                organizerName = organizerName.trim().ifBlank { "Squad 113 Host" },
                organizerEmail = organizerEmail.trim().lowercase(),
                maxSlots = maxSlots.coerceIn(2, 100),
                filledSlots = 0
            )
        )
        return Result.success(id)
    }

    suspend fun deleteTournament(
        id: Long,
        callerEmail: String,
        isAdmin: Boolean
    ): Result<Unit> {
        val existing = dao.getScrimById(id)
            ?: return Result.failure(IllegalStateException("Tournament not found."))
        val caller = callerEmail.trim().lowercase()
        if (!isAdmin && existing.organizerEmail.lowercase() != caller) {
            return Result.failure(SecurityException("Access denied: you can only delete tournaments you hosted."))
        }
        dao.deleteScrimById(id)
        return Result.success(Unit)
    }

    suspend fun addMatchLog(
        game: String,
        mode: String,
        mapName: String,
        kills: Int,
        placement: Int,
        damage: Int,
        notes: String
    ) {
        dao.insertMatchLog(
            MatchLogEntity(
                game = game.trim(),
                mode = mode.trim(),
                mapName = mapName.trim(),
                kills = kills.coerceAtLeast(0),
                placement = placement.coerceAtLeast(1),
                damage = damage.coerceAtLeast(0),
                notes = notes.trim()
            )
        )
    }

    suspend fun deleteMatchLog(id: Long) = dao.deleteMatchLogById(id)

    suspend fun addSquadNote(title: String, category: String, content: String) {
        dao.insertSquadNote(
            SquadNoteEntity(
                title = title.trim(),
                category = category.trim(),
                content = content.trim(),
                isPinned = false
            )
        )
    }

    suspend fun togglePinNote(note: SquadNoteEntity) {
        dao.updateSquadNote(note.copy(isPinned = !note.isPinned))
    }

    suspend fun deleteSquadNote(id: Long) = dao.deleteSquadNoteById(id)

    suspend fun updateProfile(
        ownerEmail: String,
        currentUserEmail: String,
        username: String,
        fullName: String,
        gamerTag: String,
        mainGame: String,
        role: String,
        deviceName: String,
        targetKd: String,
        bio: String,
        avatarUri: String,
        coverUri: String
    ): Result<Unit> {
        val cleanOwner = ownerEmail.trim().lowercase()
        val cleanCaller = currentUserEmail.trim().lowercase()
        if (cleanOwner.isBlank() || cleanOwner != cleanCaller) {
            return Result.failure(SecurityException("Access denied: cannot modify another user's private profile."))
        }
        val cleanFull = fullName.trim().ifBlank { gamerTag.trim() }
        val cleanUser = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
            .ifBlank { cleanFull.lowercase().replace(Regex("[^a-z0-9_]"), "").ifBlank { "gamer113" } }
        val existing = dao.getPlayerProfileOnce(cleanOwner)
        dao.upsertPlayerProfile(
            PlayerProfileEntity(
                ownerEmail = cleanOwner,
                username = cleanUser,
                fullName = cleanFull,
                gamerTag = gamerTag.trim().ifBlank { cleanFull },
                mainGame = mainGame.trim().ifBlank { "BGMI" },
                role = role.trim().ifBlank { "Assaulter" },
                deviceName = deviceName.trim().ifBlank { "120FPS Pro OLED" },
                targetKd = targetKd.trim().ifBlank { "5.0 K/D" },
                bio = bio.trim().take(300),
                avatarUri = avatarUri.ifBlank { existing?.avatarUri.orEmpty() },
                coverUri = coverUri.ifBlank { existing?.coverUri.orEmpty() },
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun generateAiStudioIdeas(prompt: String, category: String): Result<String> {
        val result = aiRepository.generateStudioIdeas(prompt, category)
        result.onSuccess { generated ->
            dao.insertAiLog(
                AiPromptLogEntity(
                    prompt = prompt.trim(),
                    response = generated,
                    category = category
                )
            )
        }
        return result
    }

    suspend fun deleteAiLog(id: Long) = dao.deleteAiLogById(id)
}
