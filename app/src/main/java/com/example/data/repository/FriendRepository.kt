package com.example.data.repository

import com.example.data.local.DirectMessageEntity
import com.example.data.local.FriendRequestEntity
import com.example.data.local.HarshgamerDao
import com.example.data.local.PlayerProfileEntity
import kotlinx.coroutines.flow.Flow

class FriendRepository(
    private val dao: HarshgamerDao
) {
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>> = dao.observeAllPlayerProfiles()

    fun observeFriendRequests(userEmail: String): Flow<List<FriendRequestEntity>> {
        val clean = userEmail.trim().lowercase()
        return dao.observeFriendRequestsForUser(clean)
    }

    fun observeDirectMessages(userEmail: String, peerEmail: String): Flow<List<DirectMessageEntity>> {
        return dao.observeDirectMessagesBetween(
            userA = userEmail.trim().lowercase(),
            userB = peerEmail.trim().lowercase()
        )
    }

    fun observeAllDirectMessages(userEmail: String): Flow<List<DirectMessageEntity>> {
        return dao.observeAllDirectMessagesForUser(userEmail.trim().lowercase())
    }

    fun searchProfiles(
        profiles: List<PlayerProfileEntity>,
        currentUserEmail: String,
        query: String
    ): List<PlayerProfileEntity> {
        val cleanMe = currentUserEmail.trim().lowercase()
        val q = query.trim().removePrefix("@").lowercase()
        return profiles
            .filter { !it.ownerEmail.equals(cleanMe, ignoreCase = true) }
            .filter { profile ->
                if (q.isBlank()) true
                else {
                    profile.fullName.contains(q, ignoreCase = true) ||
                        profile.username.contains(q, ignoreCase = true) ||
                        profile.gamerTag.contains(q, ignoreCase = true) ||
                        profile.mainGame.contains(q, ignoreCase = true) ||
                        profile.role.contains(q, ignoreCase = true) ||
                        profile.ownerEmail.contains(q, ignoreCase = true)
                }
            }
    }

    suspend fun sendFriendRequest(
        senderEmail: String,
        senderName: String,
        senderUsername: String,
        receiverProfile: PlayerProfileEntity
    ): Result<Long> {
        val cleanSender = senderEmail.trim().lowercase()
        val cleanReceiver = receiverProfile.ownerEmail.trim().lowercase()
        if (cleanSender.isBlank() || cleanReceiver.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid player account."))
        }
        if (cleanSender == cleanReceiver) {
            return Result.failure(IllegalArgumentException("You cannot send a friend request to yourself."))
        }
        val existing = dao.findFriendRequestBetween(cleanSender, cleanReceiver)
        if (existing != null) {
            return when (existing.status) {
                STATUS_ACCEPTED -> Result.failure(IllegalStateException("You are already friends with ${receiverProfile.fullName}."))
                STATUS_PENDING -> {
                    if (existing.receiverEmail.equals(cleanSender, ignoreCase = true)) {
                        // Mutual request automatically accepts
                        dao.updateFriendRequest(
                            existing.copy(
                                status = STATUS_ACCEPTED,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        Result.success(existing.id)
                    } else {
                        Result.failure(IllegalStateException("Friend request already sent to ${receiverProfile.fullName}."))
                    }
                }
                else -> {
                    val now = System.currentTimeMillis()
                    dao.updateFriendRequest(
                        existing.copy(
                            senderEmail = cleanSender,
                            senderName = senderName.trim().ifBlank { cleanSender },
                            senderUsername = senderUsername.trim().ifBlank { "player113" },
                            receiverEmail = cleanReceiver,
                            receiverName = receiverProfile.fullName.ifBlank { receiverProfile.gamerTag },
                            receiverUsername = receiverProfile.username,
                            status = STATUS_PENDING,
                            updatedAt = now
                        )
                    )
                    Result.success(existing.id)
                }
            }
        }
        val now = System.currentTimeMillis()
        val id = dao.insertFriendRequest(
            FriendRequestEntity(
                senderEmail = cleanSender,
                senderName = senderName.trim().ifBlank { cleanSender },
                senderUsername = senderUsername.trim().ifBlank { "player113" },
                receiverEmail = cleanReceiver,
                receiverName = receiverProfile.fullName.ifBlank { receiverProfile.gamerTag },
                receiverUsername = receiverProfile.username,
                status = STATUS_PENDING,
                createdAt = now,
                updatedAt = now
            )
        )
        return Result.success(id)
    }

    suspend fun acceptFriendRequest(requestId: Long, currentUserEmail: String): Result<String> {
        val cleanMe = currentUserEmail.trim().lowercase()
        val existing = dao.getFriendRequestById(requestId)
            ?: return Result.failure(IllegalStateException("Friend request not found."))
        if (!existing.receiverEmail.equals(cleanMe, ignoreCase = true)) {
            return Result.failure(SecurityException("Only the recipient can accept this friend request."))
        }
        val now = System.currentTimeMillis()
        dao.updateFriendRequest(
            existing.copy(
                status = STATUS_ACCEPTED,
                updatedAt = now
            )
        )
        if (existing.status != STATUS_ACCEPTED) {
            dao.insertDirectMessage(
                DirectMessageEntity(
                    senderEmail = cleanMe,
                    senderName = existing.receiverName.ifBlank { cleanMe },
                    receiverEmail = existing.senderEmail.trim().lowercase(),
                    message = "Friend request accepted! Now we can message and squad up.",
                    sentAt = now
                )
            )
        }
        return Result.success(existing.senderEmail.trim().lowercase())
    }

    suspend fun rejectFriendRequest(requestId: Long, currentUserEmail: String): Result<Unit> {
        val cleanMe = currentUserEmail.trim().lowercase()
        val existing = dao.getFriendRequestById(requestId)
            ?: return Result.failure(IllegalStateException("Friend request not found."))
        if (!existing.receiverEmail.equals(cleanMe, ignoreCase = true)) {
            return Result.failure(SecurityException("Only the recipient can decline this friend request."))
        }
        dao.updateFriendRequest(
            existing.copy(
                status = STATUS_REJECTED,
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun cancelOrRemoveFriend(requestId: Long, currentUserEmail: String): Result<Unit> {
        val cleanMe = currentUserEmail.trim().lowercase()
        val existing = dao.getFriendRequestById(requestId)
            ?: return Result.failure(IllegalStateException("Friend record not found."))
        if (!existing.senderEmail.equals(cleanMe, ignoreCase = true) &&
            !existing.receiverEmail.equals(cleanMe, ignoreCase = true)
        ) {
            return Result.failure(SecurityException("Access denied: not part of this friendship."))
        }
        dao.deleteFriendRequestById(requestId)
        return Result.success(Unit)
    }

    suspend fun sendDirectMessage(
        senderEmail: String,
        senderName: String,
        receiverEmail: String,
        rawText: String
    ): Result<Long> {
        val cleanSender = senderEmail.trim().lowercase()
        val cleanReceiver = receiverEmail.trim().lowercase()
        val cleanText = rawText.trim()
        if (cleanSender.isBlank() || cleanReceiver.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid chat participant."))
        }
        if (cleanSender == cleanReceiver) {
            return Result.failure(IllegalArgumentException("You cannot send a direct message to yourself."))
        }
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty."))
        }
        val id = dao.insertDirectMessage(
            DirectMessageEntity(
                senderEmail = cleanSender,
                senderName = senderName.trim().ifBlank { cleanSender },
                receiverEmail = cleanReceiver,
                message = cleanText.take(600),
                sentAt = System.currentTimeMillis()
            )
        )
        return Result.success(id)
    }

    suspend fun seedStarterFriendsForUser(
        userEmail: String,
        userName: String,
        username: String
    ) {
        val cleanMe = userEmail.trim().lowercase()
        if (cleanMe.isBlank()) return
        val existingRequests = dao.getFriendRequestsForUserOnce(cleanMe)
        if (existingRequests.isNotEmpty()) return

        val now = System.currentTimeMillis()
        if (cleanMe != "squad113@harshgamer.app") {
            dao.insertFriendRequest(
                FriendRequestEntity(
                    senderEmail = "squad113@harshgamer.app",
                    senderName = "Harshgamer113",
                    senderUsername = "harshgamer113",
                    receiverEmail = cleanMe,
                    receiverName = userName,
                    receiverUsername = username,
                    status = STATUS_ACCEPTED,
                    createdAt = now - 120_000L,
                    updatedAt = now - 120_000L
                )
            )
            dao.insertDirectMessage(
                DirectMessageEntity(
                    senderEmail = "squad113@harshgamer.app",
                    senderName = "Harshgamer113",
                    receiverEmail = cleanMe,
                    message = "Welcome to Harshgamer113! Search other players in the Friends tab to send friend requests or message anytime.",
                    sentAt = now - 60_000L
                )
            )
        }
        if (cleanMe != "aarav@harshgamer.app") {
            dao.insertFriendRequest(
                FriendRequestEntity(
                    senderEmail = "aarav@harshgamer.app",
                    senderName = "Aarav_IGL",
                    senderUsername = "aarav_igl",
                    receiverEmail = cleanMe,
                    receiverName = userName,
                    receiverUsername = username,
                    status = STATUS_PENDING,
                    createdAt = now - 30_000L,
                    updatedAt = now - 30_000L
                )
            )
        }
    }

    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_ACCEPTED = "ACCEPTED"
        const val STATUS_REJECTED = "REJECTED"
    }
}
