package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClubRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun todayLabel(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ---------- BOOTSTRAP USER & DEFAULT CLUB STRUCTURE ----------
    suspend fun ensureMemberBootstrapped(): Result<MemberProfile> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "members/$uid"
        return try {
            val docRef = db.collection("members").document(uid)
            val snap = docRef.get().await()
            val isBootAdmin = user.email.equals(ClubConstants.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified

            val profile = if (snap.exists()) {
                snap.toObject(MemberProfile::class.java, est) ?: MemberProfile(uid = uid)
            } else {
                val safeName = (user.displayName?.trim()?.takeIf { it.length >= 2 }
                    ?: user.email?.substringBefore("@")?.take(40)?.takeIf { it.length >= 2 }
                    ?: "SPI Member").take(100)
                val shortCode = uid.take(4).uppercase(Locale.US)
                val payload = mapOf(
                    "memberId" to if (isBootAdmin) "SPI-2026-001" else "SPI-2026-$shortCode",
                    "name" to safeName,
                    "nameBn" to if (isBootAdmin) ClubConstants.DEVELOPER_NAME_BN else "",
                    "role" to if (isBootAdmin) "super_admin" else "member",
                    "position" to if (isBootAdmin) "Vice President" else "General Member",
                    "session" to "2026-27",
                    "department" to "CST",
                    "semester" to "6th",
                    "bio" to if (isBootAdmin) "Vice President (2026–27) & Lead Developer — SPI IT Club." else "",
                    "courses" to if (isBootAdmin) ClubConstants.COURSES else emptyList<String>(),
                    "status" to if (isBootAdmin) "active" else "pending",
                    "photoUrl" to (user.photoUrl?.toString()?.take(500) ?: ""),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                docRef.collection("private").document("info").set(
                    mapOf(
                        "email" to (user.email ?: "").take(160),
                        "phone" to "",
                        "boardRoll" to "",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                docRef.get().await().toObject(MemberProfile::class.java, est)
                    ?: MemberProfile(
                        uid = uid,
                        memberId = payload["memberId"] as String,
                        name = safeName,
                        role = payload["role"] as String,
                        position = payload["position"] as String,
                        status = payload["status"] as String,
                    )
            }

            if (isBootAdmin || profile.superAdmin) {
                seedDefaultsIfNeeded(uid, profile.name)
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedDefaultsIfNeeded(actorUid: String, actorName: String) {
        try {
            // Default club settings
            val settingsRef = db.collection("settings").document("app")
            if (!settingsRef.get().await().exists()) {
                settingsRef.set(
                    mapOf(
                        "clubName" to ClubConstants.CLUB_NAME,
                        "institute" to ClubConstants.INSTITUTE,
                        "department" to ClubConstants.DEPARTMENT,
                        "currentSession" to "2026-27",
                        "attendanceThreshold" to 90L,
                        "chatEnabled" to true,
                        "signupsOpen" to true,
                        "fundPublic" to true,
                        "announcementBanner" to "Welcome to SPI IT Club — Session 2026–27!",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Default chat rooms
            val defaultRooms = listOf(
                Triple("room_announcements", "announcements", Triple("Announcements", "campaign", true)),
                Triple("room_general", "general", Triple("General Club", "chat", false)),
                Triple("room_exec", "exec", Triple("Executive Committee", "shield", false)),
                Triple("room_hw", "course", Triple("Basic Hardware", "memory", false)),
                Triple("room_py", "course", Triple("Python", "code", false)),
                Triple("room_web", "course", Triple("Web Design & Development", "language", false)),
            )
            for ((id, scope, meta) in defaultRooms) {
                val rRef = db.collection("conversations").document(id)
                if (!rRef.get().await().exists()) {
                    rRef.set(
                        mapOf(
                            "type" to "group",
                            "roomScope" to scope,
                            "name" to meta.first,
                            "iconKey" to meta.second,
                            "adminsOnly" to meta.third,
                            "participants" to emptyList<String>(),
                            "lastMessage" to "Channel created",
                            "lastSenderName" to actorName,
                            "lastMessageAt" to FieldValue.serverTimestamp(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }

            // Welcome message in General if empty
            val genMsgs = db.collection("conversations").document("room_general").collection("messages")
            if (genMsgs.limit(1).get().await().isEmpty) {
                genMsgs.document("welcome_msg").set(
                    mapOf(
                        "senderId" to actorUid,
                        "senderName" to actorName,
                        "senderPosition" to "Vice President",
                        "roomScope" to "general",
                        "participants" to emptyList<String>(),
                        "text" to "Assalamu Alaikum sobaike! Welcome to the upgraded SPI IT Club real-time chat.",
                        "code" to "club = { name: \"SPI IT Club\", est: 2025, status: \"Live\" }",
                        "reactions" to emptyMap<String, List<String>>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Initial notice if empty
            val noticeRef = db.collection("notices").document("notice_attendance_rule")
            if (!noticeRef.get().await().exists()) {
                noticeRef.set(
                    mapOf(
                        "title" to "90% Attendance Requirement Active",
                        "category" to "Policy",
                        "pinned" to true,
                        "body" to "Club certificate and executive eligibility require at least 90% class attendance across enrolled courses.",
                        "authorUid" to actorUid,
                        "authorName" to actorName,
                        "dateLabel" to todayLabel(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            // Initial public verify snapshot for owner
            val mySnap = db.collection("members").document(actorUid).get().await().toObject(MemberProfile::class.java, est)
            if (mySnap != null && mySnap.memberId.isNotBlank()) {
                syncPublicVerify(mySnap)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "defaults")
        }
    }

    // ---------- REAL-TIME OBSERVERS ----------
    fun observeMyProfile(uid: String): Flow<MemberProfile?> =
        db.collection("members").document(uid)
            .snapshots()
            .map { snap -> if (snap.exists()) snap.toObject(MemberProfile::class.java, est) else null }
            .logFirestoreErrors(OperationType.GET, "members/$uid", uid)

    fun observeMyPrivateInfo(uid: String): Flow<MemberPrivateInfo?> =
        db.collection("members").document(uid).collection("private").document("info")
            .snapshots()
            .map { snap -> if (snap.exists()) snap.toObject(MemberPrivateInfo::class.java, est) else null }
            .logFirestoreErrors(OperationType.GET, "members/$uid/private/info", uid)

    fun observeMembers(uid: String): Flow<List<MemberProfile>> =
        db.collection("members")
            .snapshots()
            .map { snap -> snap.toObjects(MemberProfile::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "members", uid)

    fun observeSettings(uid: String): Flow<ClubSettings> =
        db.collection("settings").document("app")
            .snapshots()
            .map { snap -> snap.toObject(ClubSettings::class.java, est) ?: ClubSettings() }
            .logFirestoreErrors(OperationType.GET, "settings/app", uid)

    fun observeNotices(uid: String): Flow<List<NoticeItem>> =
        db.collection("notices")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(NoticeItem::class.java, est)
                    .sortedWith(compareByDescending<NoticeItem> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }
            .logFirestoreErrors(OperationType.LIST, "notices", uid)

    fun observeResources(uid: String): Flow<List<ResourceItem>> =
        db.collection("resources")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(ResourceItem::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "resources", uid)

    fun observeAttendance(uid: String): Flow<List<AttendanceSession>> =
        db.collection("attendance")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(AttendanceSession::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "attendance", uid)

    fun observeFinance(uid: String): Flow<List<FundTransaction>> =
        db.collection("finance")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(FundTransaction::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "finance", uid)

    fun observeSlides(uid: String): Flow<List<HeroSlide>> =
        db.collection("slides")
            .orderBy("sortOrder", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(HeroSlide::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "slides", uid)

    fun observeReports(uid: String): Flow<List<ModerationReport>> =
        db.collection("reports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(ModerationReport::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "reports", uid)

    fun observeAuditLogs(uid: String): Flow<List<AuditLogEntry>> =
        db.collection("auditLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(80)
            .snapshots()
            .map { snap -> snap.toObjects(AuditLogEntry::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "auditLogs", uid)

    fun observeConversations(uid: String, adminAccess: Boolean): Flow<List<ChatRoom>> {
        val publicFlow = db.collection("conversations")
            .whereIn("roomScope", listOf("announcements", "general", "course"))
            .snapshots()
            .map { it.toObjects(ChatRoom::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "conversations(public)", uid)

        val dmFlow = db.collection("conversations")
            .whereArrayContains("participants", uid)
            .snapshots()
            .map { it.toObjects(ChatRoom::class.java, est) }
            .logFirestoreErrors(OperationType.LIST, "conversations(dm)", uid)

        return if (adminAccess) {
            val execFlow = db.collection("conversations")
                .whereEqualTo("roomScope", "exec")
                .snapshots()
                .map { it.toObjects(ChatRoom::class.java, est) }
                .logFirestoreErrors(OperationType.LIST, "conversations(exec)", uid)
            combine(publicFlow, dmFlow, execFlow) { pub, dm, ex ->
                (pub + ex + dm).distinctBy { it.id }
                    .sortedWith(
                        compareBy<ChatRoom> {
                            when (it.roomScope) {
                                "announcements" -> 0
                                "general" -> 1
                                "exec" -> 2
                                "course" -> 3
                                else -> 4
                            }
                        }.thenByDescending { it.lastMessageAt?.seconds ?: 0L }
                    )
            }
        } else {
            combine(publicFlow, dmFlow) { pub, dm ->
                (pub + dm).distinctBy { it.id }
                    .sortedWith(
                        compareBy<ChatRoom> {
                            when (it.roomScope) {
                                "announcements" -> 0
                                "general" -> 1
                                "course" -> 2
                                else -> 3
                            }
                        }.thenByDescending { it.lastMessageAt?.seconds ?: 0L }
                    )
            }
        }
    }

    fun observeMessages(room: ChatRoom, uid: String): Flow<List<ChatMessage>> {
        val col = db.collection("conversations").document(room.id).collection("messages")
        val query = when (room.roomScope) {
            "dm" -> col.whereArrayContains("participants", uid)
            "exec" -> col.whereEqualTo("roomScope", "exec")
            else -> col.whereIn("roomScope", listOf("announcements", "general", "course"))
        }
        return query
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatMessage::class.java, est)
                    .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
            }
            .logFirestoreErrors(OperationType.LIST, "conversations/${room.id}/messages", uid)
    }

    // ---------- CHAT MUTATIONS ----------
    suspend fun openOrCreateDm(currentMember: MemberProfile, target: MemberProfile): Result<ChatRoom> {
        val uid = requireUserId()
        val participants = listOf(uid, target.uid).sorted()
        val roomId = "dm_${participants[0]}_${participants[1]}"
        val ref = db.collection("conversations").document(roomId)
        return try {
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "type" to "dm",
                    "roomScope" to "dm",
                    "name" to target.name.take(80),
                    "iconKey" to "person",
                    "adminsOnly" to false,
                    "participants" to participants,
                    "lastMessage" to "Direct chat started",
                    "lastSenderName" to currentMember.name.take(100),
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                ref.set(payload).await()
            }
            val room = ref.get().await().toObject(ChatRoom::class.java, est)
                ?: ChatRoom(id = roomId, type = "dm", roomScope = "dm", name = target.name, participants = participants)
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "conversations/$roomId")
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        room: ChatRoom,
        sender: MemberProfile,
        text: String,
        code: String,
        replySender: String,
        replyText: String,
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanText = text.trim().take(4000)
        val cleanCode = code.trim().take(2000)
        if (cleanText.isEmpty() && cleanCode.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        val msgRef = db.collection("conversations").document(room.id).collection("messages").document()
        val payload = buildMap<String, Any> {
            put("senderId", uid)
            put("senderName", sender.name.ifBlank { "Member" }.take(100))
            put("senderPosition", sender.position.ifBlank { "General Member" }.take(60))
            put("roomScope", room.roomScope)
            put("participants", if (room.roomScope == "dm") room.participants else emptyList<String>())
            put("text", cleanText)
            if (cleanCode.isNotEmpty()) put("code", cleanCode)
            if (replySender.isNotBlank()) put("replySender", replySender.take(100))
            if (replyText.isNotBlank()) put("replyText", replyText.take(200))
            put("reactions", emptyMap<String, List<String>>())
            put("createdAt", FieldValue.serverTimestamp())
        }
        return try {
            msgRef.set(payload).await()
            val preview = cleanText.ifEmpty { "Code snippet" }.take(160)
            db.collection("conversations").document(room.id).update(
                mapOf(
                    "lastMessage" to preview,
                    "lastSenderName" to sender.name.take(100),
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleReaction(room: ChatRoom, msg: ChatMessage, emoji: String): Result<Unit> {
        val uid = requireUserId()
        val path = "conversations/${room.id}/messages/${msg.id}"
        return try {
            val updated = msg.reactions.mapValues { it.value.toMutableList() }.toMutableMap()
            val list = updated.getOrPut(emoji) { mutableListOf() }
            if (uid in list) list.remove(uid) else list.add(uid)
            val cleaned = updated.filterValues { it.isNotEmpty() }
            db.document(path).update(mapOf("reactions" to cleaned)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(roomId: String, msgId: String): Result<Unit> {
        requireUserId()
        val path = "conversations/$roomId/messages/$msgId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reportMessage(roomName: String, roomId: String, msg: ChatMessage, reporter: MemberProfile): Result<Unit> {
        val uid = requireUserId()
        val ref = db.collection("reports").document()
        return try {
            ref.set(
                mapOf(
                    "chatId" to roomId,
                    "msgId" to msg.id,
                    "roomName" to roomName.take(80),
                    "excerpt" to msg.text.ifBlank { msg.code }.take(280),
                    "reportedByUid" to uid,
                    "reportedByName" to reporter.name.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // ---------- MEMBER & PROFILE MUTATIONS ----------
    suspend fun updateOwnProfile(
        name: String,
        nameBn: String,
        semester: String,
        bio: String,
        phone: String,
        boardRoll: String,
        email: String,
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanName = name.trim()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Name must be at least 2 characters"))
        return try {
            db.collection("members").document(uid).update(
                mapOf(
                    "name" to cleanName.take(100),
                    "nameBn" to nameBn.trim().take(100),
                    "semester" to semester.trim().ifBlank { "6th" }.take(24),
                    "bio" to bio.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("members").document(uid).collection("private").document("info").set(
                mapOf(
                    "email" to email.trim().take(160),
                    "phone" to phone.trim().take(30),
                    "boardRoll" to boardRoll.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "members/$uid")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateMember(
        actor: MemberProfile,
        target: MemberProfile,
        name: String,
        position: String,
        role: String,
        status: String,
        session: String,
        courses: List<String>,
    ): Result<Unit> {
        requireUserId()
        val cleanName = name.trim().take(100)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Invalid name"))
        return try {
            db.collection("members").document(target.uid).update(
                mapOf(
                    "name" to cleanName,
                    "position" to position,
                    "role" to role,
                    "status" to status,
                    "session" to session,
                    "courses" to courses.take(6),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val updated = target.copy(name = cleanName, position = position, role = role, status = status, session = session)
            syncPublicVerify(updated)
            writeAudit(actor, "MEMBER_UPDATED", "${target.name}: ${target.position}/${target.status} -> $position/$status ($role)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "members/${target.uid}")
            Result.failure(e)
        }
    }

    suspend fun approveMember(actor: MemberProfile, target: MemberProfile): Result<Unit> =
        adminUpdateMember(actor, target, target.name, target.position, target.role, "active", target.session, target.courses)

    suspend fun rejectPendingMember(actor: MemberProfile, target: MemberProfile): Result<Unit> {
        requireUserId()
        return try {
            db.collection("members").document(target.uid).delete().await()
            writeAudit(actor, "MEMBER_REJECTED", "Removed pending request: ${target.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "members/${target.uid}")
            Result.failure(e)
        }
    }

    private suspend fun syncPublicVerify(member: MemberProfile) {
        if (member.memberId.isBlank()) return
        try {
            db.collection("public_verify").document(member.memberId).set(
                mapOf(
                    "memberId" to member.memberId,
                    "name" to member.name.take(100),
                    "position" to member.position.take(60),
                    "session" to member.session.take(20),
                    "department" to member.department.take(40),
                    "status" to member.status,
                    "photoUrl" to member.photoUrl.take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "public_verify/${member.memberId}")
        }
    }

    // ---------- NOTICES, RESOURCES, ATTENDANCE, FUND, SLIDES ----------
    suspend fun addNotice(actor: MemberProfile, title: String, category: String, pinned: Boolean, body: String): Result<Unit> {
        val uid = requireUserId()
        if (title.trim().length < 2 || body.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Title and details are required"))
        }
        val ref = db.collection("notices").document()
        return try {
            ref.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "category" to category.take(30),
                    "pinned" to pinned,
                    "body" to body.trim().take(2000),
                    "authorUid" to uid,
                    "authorName" to actor.name.take(100),
                    "dateLabel" to todayLabel(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAudit(actor, "NOTICE_PUBLISHED", title.trim().take(100))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(actor: MemberProfile, notice: NoticeItem): Result<Unit> {
        requireUserId()
        return try {
            db.collection("notices").document(notice.id).delete().await()
            writeAudit(actor, "NOTICE_DELETED", notice.title.take(100))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "notices/${notice.id}")
            Result.failure(e)
        }
    }

    suspend fun addResource(actor: MemberProfile, course: String, title: String, type: String, url: String): Result<Unit> {
        val uid = requireUserId()
        val cleanUrl = url.trim()
        if (title.trim().length < 2 || !cleanUrl.matches(Regex("^https?://.*"))) {
            return Result.failure(IllegalArgumentException("Enter a valid title and https:// URL"))
        }
        val ref = db.collection("resources").document()
        return try {
            ref.set(
                mapOf(
                    "course" to course.take(60),
                    "title" to title.trim().take(140),
                    "resourceType" to type.take(30),
                    "url" to cleanUrl.take(500),
                    "addedByUid" to uid,
                    "addedByName" to actor.name.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAudit(actor, "RESOURCE_ADDED", "${course}: ${title.trim().take(80)}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteResource(id: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("resources").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "resources/$id")
            Result.failure(e)
        }
    }

    suspend fun saveAttendance(actor: MemberProfile, course: String, dateLabel: String, records: Map<String, String>): Result<Unit> {
        val uid = requireUserId()
        val ref = db.collection("attendance").document()
        return try {
            ref.set(
                mapOf(
                    "dateLabel" to dateLabel.ifBlank { todayLabel() }.take(20),
                    "course" to course.take(60),
                    "records" to records,
                    "takenByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val pCount = records.values.count { it == "P" }
            writeAudit(actor, "ATTENDANCE_SAVED", "$course ($dateLabel): $pCount/${records.size} present")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun addFundTransaction(actor: MemberProfile, txType: String, category: String, amount: Long, note: String): Result<Unit> {
        val uid = requireUserId()
        if (amount <= 0L || category.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Enter a valid category and positive amount"))
        }
        val ref = db.collection("finance").document()
        return try {
            ref.set(
                mapOf(
                    "dateLabel" to todayLabel(),
                    "txType" to txType,
                    "category" to category.trim().take(80),
                    "amount" to amount,
                    "note" to note.trim().take(300),
                    "addedByUid" to uid,
                    "addedByName" to actor.name.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAudit(actor, "FUND_ENTRY", "${txType.uppercase(Locale.US)} ৳$amount — ${category.trim()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteFundTransaction(actor: MemberProfile, tx: FundTransaction): Result<Unit> {
        requireUserId()
        return try {
            db.collection("finance").document(tx.id).delete().await()
            writeAudit(actor, "FUND_DELETED", "${tx.txType} ৳${tx.amount} (${tx.category})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "finance/${tx.id}")
            Result.failure(e)
        }
    }

    suspend fun addHeroSlide(actor: MemberProfile, tag: String, themeKey: String, title: String, body: String, cta: String, actionKey: String): Result<Unit> {
        requireUserId()
        if (title.trim().length < 2 || body.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("Headline and subtitle required"))
        }
        val ref = db.collection("slides").document()
        return try {
            ref.set(
                mapOf(
                    "tag" to tag.trim().ifBlank { "Update" }.take(40),
                    "themeKey" to themeKey.ifBlank { "navy" },
                    "title" to title.trim().take(100),
                    "body" to body.trim().take(280),
                    "cta" to cta.trim().take(40),
                    "actionKey" to actionKey.ifBlank { "notices" },
                    "sortOrder" to 0L,
                    "visible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAudit(actor, "SLIDE_ADDED", title.trim().take(80))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun toggleSlideVisibility(slide: HeroSlide): Result<Unit> {
        requireUserId()
        return try {
            db.collection("slides").document(slide.id).update(
                mapOf("visible" to !slide.visible, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "slides/${slide.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteSlide(id: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("slides").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "slides/$id")
            Result.failure(e)
        }
    }

    suspend fun resolveReport(actor: MemberProfile, report: ModerationReport, deleteReportedMessage: Boolean): Result<Unit> {
        requireUserId()
        return try {
            if (deleteReportedMessage) {
                db.collection("conversations").document(report.chatId)
                    .collection("messages").document(report.msgId).delete().await()
            }
            db.collection("reports").document(report.id).delete().await()
            writeAudit(actor, "REPORT_RESOLVED", "${if (deleteReportedMessage) "Deleted" else "Dismissed"} report in ${report.roomName}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "reports/${report.id}")
            Result.failure(e)
        }
    }

    suspend fun updateClubSettings(actor: MemberProfile, settings: ClubSettings): Result<Unit> {
        requireUserId()
        return try {
            db.collection("settings").document("app").set(
                mapOf(
                    "clubName" to settings.clubName.trim().ifBlank { ClubConstants.CLUB_NAME }.take(80),
                    "institute" to settings.institute.trim().ifBlank { ClubConstants.INSTITUTE }.take(120),
                    "department" to settings.department.trim().ifBlank { ClubConstants.DEPARTMENT }.take(60),
                    "currentSession" to settings.currentSession.trim().ifBlank { "2026-27" }.take(20),
                    "attendanceThreshold" to settings.attendanceThreshold.coerceIn(50L, 100L),
                    "chatEnabled" to settings.chatEnabled,
                    "signupsOpen" to settings.signupsOpen,
                    "fundPublic" to settings.fundPublic,
                    "announcementBanner" to settings.announcementBanner.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAudit(actor, "SETTINGS_UPDATED", "Updated app settings & feature flags")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "settings/app")
            Result.failure(e)
        }
    }

    private suspend fun writeAudit(actor: MemberProfile, action: String, detail: String) {
        try {
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to actor.uid,
                    "actorName" to actor.name.take(100),
                    "action" to action.take(60),
                    "detail" to detail.take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "auditLogs")
        }
    }
}
