package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object ClubConstants {
    const val BOOTSTRAPPED_ADMIN_EMAIL = "salmansadiksiam01@gmail.com"
    const val CLUB_NAME = "SPI IT Club"
    const val INSTITUTE = "Shariatpur Polytechnic Institute"
    const val DEPARTMENT = "Dept. of CST"
    const val ESTABLISHED = "2025"
    const val DEVELOPER_NAME = "Salman Sadik Siam"
    const val DEVELOPER_NAME_BN = "সালমান সাদিক সিয়াম"
    const val DEVELOPER_ROLE = "Vice President (2026–27) & Lead Developer"
    const val APP_VERSION = "3.1.0"

    val COURSES = listOf("Basic Hardware", "Python", "Web Design & Development")
    val SESSIONS = listOf("2026-27", "2025-26", "Alumni")
    val SEMESTERS = listOf("1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "Completed")
    val DEPARTMENTS = listOf("CST", "Civil", "Electrical", "Electronics", "RAC", "Mechanical")
    val POSITIONS = listOf(
        "President",
        "Vice President",
        "General Secretary",
        "Assistant General Secretary",
        "CAO",
        "Female Convener",
        "Executive Member",
        "Acting Vice President",
        "Course Instructor",
        "General Member",
        "Alumni",
    )
    val REACTIONS = listOf("👍", "❤️", "😂", "🔥", "🎉")
    val NOTICE_CATEGORIES = listOf("General", "Urgent", "Class", "Policy", "Event", "Action")
    val RESOURCE_TYPES = listOf("Docs", "Slides", "Video", "GitHub", "Guide")
    val SLIDE_THEMES = listOf("navy", "mint", "gold", "royal", "amber", "slate")
}

@Keep
@IgnoreExtraProperties
data class MemberProfile(
    @DocumentId val uid: String = "",
    val memberId: String = "",
    val name: String = "",
    val nameBn: String = "",
    val role: String = "member",
    val position: String = "General Member",
    val session: String = "2026-27",
    val department: String = "CST",
    val semester: String = "6th",
    val bio: String = "",
    val courses: List<String> = emptyList(),
    val status: String = "pending",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val activeMember: Boolean get() = status == "active"
    val superAdmin: Boolean get() = status == "active" && role == "super_admin"
    val admin: Boolean get() = status == "active" && (role == "super_admin" || role == "committee_admin")
}

@Keep
@IgnoreExtraProperties
data class MemberPrivateInfo(
    val email: String = "",
    val phone: String = "",
    val boardRoll: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PublicVerifyRecord(
    @DocumentId val docId: String = "",
    val memberId: String = "",
    val name: String = "",
    val position: String = "",
    val session: String = "",
    val department: String = "CST",
    val status: String = "pending",
    val photoUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val type: String = "group",
    val roomScope: String = "general",
    val name: String = "",
    val iconKey: String = "chat",
    val adminsOnly: Boolean = false,
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderName: String = "",
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPosition: String = "General Member",
    val roomScope: String = "general",
    val participants: List<String> = emptyList(),
    val text: String = "",
    val code: String = "",
    val replySender: String = "",
    val replyText: String = "",
    val reactions: Map<String, List<String>> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "General",
    val pinned: Boolean = false,
    val body: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ResourceItem(
    @DocumentId val id: String = "",
    val course: String = "Basic Hardware",
    val title: String = "",
    val resourceType: String = "Docs",
    val url: String = "",
    val addedByUid: String = "",
    val addedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AttendanceSession(
    @DocumentId val id: String = "",
    val dateLabel: String = "",
    val course: String = "Basic Hardware",
    val records: Map<String, String> = emptyMap(),
    val takenByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FundTransaction(
    @DocumentId val id: String = "",
    val dateLabel: String = "",
    val txType: String = "income",
    val category: String = "",
    val amount: Long = 0L,
    val note: String = "",
    val addedByUid: String = "",
    val addedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class HeroSlide(
    @DocumentId val id: String = "",
    val tag: String = "Update",
    val themeKey: String = "navy",
    val title: String = "",
    val body: String = "",
    val cta: String = "",
    val actionKey: String = "notices",
    val sortOrder: Long = 0L,
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val msgId: String = "",
    val roomName: String = "",
    val excerpt: String = "",
    val reportedByUid: String = "",
    val reportedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val action: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ClubSettings(
    @DocumentId val id: String = "",
    val clubName: String = ClubConstants.CLUB_NAME,
    val institute: String = ClubConstants.INSTITUTE,
    val department: String = ClubConstants.DEPARTMENT,
    val currentSession: String = "2026-27",
    val attendanceThreshold: Long = 90L,
    val chatEnabled: Boolean = true,
    val signupsOpen: Boolean = true,
    val fundPublic: Boolean = true,
    val announcementBanner: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
