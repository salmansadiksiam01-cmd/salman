package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceSession
import com.example.data.ClubConstants
import com.example.data.ClubSettings
import com.example.data.FundTransaction
import com.example.data.HeroSlide
import com.example.data.MemberProfile
import com.example.data.NoticeItem
import com.example.ui.AdminSubTab
import com.example.ui.AppTab
import com.example.ui.ClubSubTab
import com.example.ui.components.AttendanceRing
import com.example.ui.components.ClubLogo
import com.example.ui.components.KpiCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpiGold
import com.example.ui.theme.SpiNavy
import com.example.ui.theme.SpiNavyDeep
import com.example.ui.theme.SpiNavySoft
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn
import kotlinx.coroutines.delay

private data class SlideUi(
    val tag: String,
    val title: String,
    val body: String,
    val cta: String,
    val themeKey: String,
    val action: () -> Unit,
    val isAttendance: Boolean = false,
    val isLogo: Boolean = false,
)

@Composable
fun DashboardScreen(
    me: MemberProfile,
    settings: ClubSettings,
    members: List<MemberProfile>,
    notices: List<NoticeItem>,
    attendance: List<AttendanceSession>,
    finance: List<FundTransaction>,
    customSlides: List<HeroSlide>,
    roomCount: Int,
    onNavigateTab: (AppTab) -> Unit,
    onOpenClubSub: (ClubSubTab) -> Unit,
    onOpenAdminSub: (AdminSubTab) -> Unit,
    onOpenAbout: () -> Unit,
) {
    val activeMembers = remember(members) { members.count { it.activeMember } }
    val pendingCount = remember(members) { members.count { it.status == "pending" } }
    val myAtt = remember(attendance, me.uid) {
        var total = 0
        var present = 0
        attendance.forEach { s ->
            val v = s.records[me.uid]
            if (v != null) {
                total++
                if (v == "P") present++
            }
        }
        Triple(present, total, if (total == 0) 100 else (present * 100) / total)
    }
    val fundBalance = remember(finance) {
        finance.sumOf { if (it.txType == "income") it.amount else -it.amount }
    }
    val threshold = settings.attendanceThreshold.toInt().coerceIn(50, 100)

    val slides = remember(customSlides, me.name, activeMembers, myAtt.third, fundBalance, notices.firstOrNull()?.id) {
        val adminSlides = customSlides.filter { it.visible }.map { s ->
            SlideUi(
                tag = s.tag,
                title = s.title,
                body = s.body,
                cta = s.cta.ifBlank { "Explore" },
                themeKey = s.themeKey,
                action = {
                    when (s.actionKey) {
                        "chat" -> onNavigateTab(AppTab.CHAT)
                        "directory" -> onNavigateTab(AppTab.DIRECTORY)
                        "id" -> onOpenClubSub(ClubSubTab.ID_CARD)
                        "resources" -> onOpenClubSub(ClubSubTab.RESOURCES)
                        else -> onOpenClubSub(ClubSubTab.NOTICES)
                    }
                },
            )
        }
        val builtIn = listOf(
            SlideUi(
                tag = "Session ${settings.currentSession}",
                title = "Welcome, ${me.name.substringBefore(" ")}!",
                body = "${me.position} • $activeMembers active members connected.",
                cta = "My Digital ID",
                themeKey = "navy",
                isLogo = true,
                action = { onOpenClubSub(ClubSubTab.ID_CARD) },
            ),
            SlideUi(
                tag = "${threshold}% Rule",
                title = "${myAtt.third}% Overall Attendance",
                body = if (myAtt.third >= threshold) "Eligible for certificates and committee review." else "Attend upcoming classes to pass the $threshold% mark.",
                cta = "View Attendance",
                themeKey = "mint",
                isAttendance = true,
                action = { onOpenClubSub(ClubSubTab.ATTENDANCE) },
            ),
            SlideUi(
                tag = "Skill Tracks",
                title = "Hardware • Python • Web",
                body = "Access curated guides, course discussions, and slides.",
                cta = "Open Resources",
                themeKey = "royal",
                action = { onOpenClubSub(ClubSubTab.RESOURCES) },
            ),
            SlideUi(
                tag = "Club Treasury",
                title = "Fund Balance: ৳$fundBalance",
                body = "Transparent, audited income and expense ledger.",
                cta = "View Ledger",
                themeKey = "gold",
                action = { onOpenClubSub(ClubSubTab.FUND) },
            ),
        )
        adminSlides + builtIn
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    var paused by remember { mutableStateOf(false) }

    LaunchedEffect(paused, slides.size) {
        while (!paused && slides.size > 1) {
            delay(5000L)
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Admin Announcement Banner
        if (settings.announcementBanner.isNotBlank()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = settings.announcementBanner,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        // Pending Requests Alert for Super Admins
        if (me.superAdmin && pendingCount > 0) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, StatusWarn, RoundedCornerShape(16.dp))
                        .clickable { onOpenAdminSub(AdminSubTab.OVERVIEW) },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = StatusWarn)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "$pendingCount Pending Approval${if (pendingCount > 1) "s" else ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    "Tap to review and approve new members",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        StatusPill("Review", StatusWarn.copy(alpha = 0.16f), StatusWarn)
                    }
                }
            }
        }

        // Hero Carousel
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    val s = slides[page]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .background(slideBrush(s.themeKey))
                            .padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 38.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = s.tag.uppercase(),
                                    containerColor = SpiGold.copy(alpha = 0.22f),
                                    contentColor = SpiGold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = s.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = s.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = s.action,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SpiGold, contentColor = SpiNavyDeep),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(34.dp),
                                ) {
                                    Text(s.cta, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            when {
                                s.isAttendance -> AttendanceRing(percent = myAtt.third, size = 76.dp)
                                s.isLogo && me.photoUrl.isNotBlank() -> MemberAvatar(me.name, me.photoUrl, size = 72.dp, ringColor = SpiGold)
                                s.isLogo -> ClubLogo(size = 72.dp, borderWidth = 3.dp)
                                else -> Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = SpiGold,
                                        modifier = Modifier.size(32.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                // Carousel Indicators + Pause Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(slides.size) { i ->
                            val selected = pagerState.currentPage == i
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (selected) 20.dp else 6.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (selected) SpiGold else Color.White.copy(alpha = 0.4f)),
                            )
                        }
                    }
                    IconButton(onClick = { paused = !paused }) {
                        Icon(
                            imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (paused) "Play carousel" else "Pause carousel",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Responsive KPI Grid (2 cols on phone, 4 cols on tablet)
        item {
            BoxWithConstraints {
                val wide = maxWidth >= 600.dp
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiCard("Active Members", "$activeMembers", "Session ${settings.currentSession}", Icons.Rounded.Groups, SpiNavy, Modifier.weight(1f))
                        KpiCard("My Attendance", "${myAtt.third}%", "${myAtt.first}/${myAtt.second} classes", Icons.Rounded.Verified, if (myAtt.third >= threshold) StatusOk else StatusWarn, Modifier.weight(1f))
                        KpiCard("Club Fund", if (settings.fundPublic || me.admin) "৳$fundBalance" else "Hidden", "Audited balance", Icons.Rounded.AccountBalanceWallet, SpiGold, Modifier.weight(1f))
                        KpiCard("Chat Channels", "$roomCount", "Real-time rooms", Icons.Rounded.ChatBubble, Color(0xFF0F766E), Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("Active Members", "$activeMembers", "Session ${settings.currentSession}", Icons.Rounded.Groups, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            KpiCard("My Attendance", "${myAtt.third}%", "${myAtt.first}/${myAtt.second} classes", Icons.Rounded.Verified, if (myAtt.third >= threshold) StatusOk else StatusWarn, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("Club Fund", if (settings.fundPublic || me.admin) "৳$fundBalance" else "Hidden", "Audited balance", Icons.Rounded.AccountBalanceWallet, Color(0xFFD99B10), Modifier.weight(1f))
                            KpiCard("Chat Channels", "$roomCount", "Real-time rooms", Icons.Rounded.ChatBubble, Color(0xFF0F766E), Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Text(
                text = "QUICK ACTIONS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionTile(Icons.Rounded.ChatBubble, "Live Chat", "qa_chat", Modifier.weight(1f)) { onNavigateTab(AppTab.CHAT) }
                QuickActionTile(Icons.Rounded.Badge, "ID QR", "qa_id", Modifier.weight(1f)) { onOpenClubSub(ClubSubTab.ID_CARD) }
                QuickActionTile(Icons.Rounded.MenuBook, "Resources", "qa_resources", Modifier.weight(1f)) { onOpenClubSub(ClubSubTab.RESOURCES) }
                QuickActionTile(Icons.Rounded.Groups, "Directory", "qa_directory", Modifier.weight(1f)) { onNavigateTab(AppTab.DIRECTORY) }
            }
        }

        // Latest Notices
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Latest Notices", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { onOpenClubSub(ClubSubTab.NOTICES) }) { Text("See All") }
                    }
                    if (notices.isEmpty()) {
                        Text(
                            "No notices published yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        notices.take(3).forEachIndexed { idx, n ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        if (n.pinned) {
                                            Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = SpiGold, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(n.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPill(n.category, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${n.authorName} • ${n.dateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Club Footer Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenAbout),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp),
                ) {
                    ClubLogo(size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${settings.clubName} v${ClubConstants.APP_VERSION}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Developed by ${ClubConstants.DEVELOPER_NAME} (${ClubConstants.DEVELOPER_NAME_BN})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    StatusPill("About", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun slideBrush(key: String): Brush = when (key) {
    "mint" -> Brush.linearGradient(listOf(Color(0xFF063B43), Color(0xFF0F766E)))
    "gold" -> Brush.linearGradient(listOf(Color(0xFF102A43), Color(0xFF7D5600)))
    "royal" -> Brush.linearGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0A4E82)))
    "amber" -> Brush.linearGradient(listOf(Color(0xFF78350F), Color(0xFFB45309)))
    "slate" -> Brush.linearGradient(listOf(Color(0xFF1E293B), SpiNavy))
    else -> Brush.linearGradient(listOf(SpiNavyDeep, SpiNavy, SpiNavySoft))
}
