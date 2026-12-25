package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceSession
import com.example.data.ClubConstants
import com.example.data.ClubSettings
import com.example.data.FundTransaction
import com.example.data.MemberProfile
import com.example.data.NoticeItem
import com.example.data.ResourceItem
import com.example.ui.ClubSubTab
import com.example.ui.components.AttendanceRing
import com.example.ui.components.ClubLogo
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.QrCodeCanvas
import com.example.ui.components.StatusPill
import com.example.ui.theme.MonoFont
import com.example.ui.theme.SpiGold
import com.example.ui.theme.SpiMint
import com.example.ui.theme.SpiMintDeep
import com.example.ui.theme.SpiNavy
import com.example.ui.theme.SpiNavyDeep
import com.example.ui.theme.SpiNavySoft
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusOkBg
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.StatusWarnBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClubHubScreen(
    me: MemberProfile,
    settings: ClubSettings,
    members: List<MemberProfile>,
    subTab: ClubSubTab,
    viewIdMember: MemberProfile?,
    notices: List<NoticeItem>,
    resources: List<ResourceItem>,
    attendance: List<AttendanceSession>,
    finance: List<FundTransaction>,
    onSelectSubTab: (ClubSubTab) -> Unit,
    onSaveAttendance: (course: String, dateLabel: String, records: Map<String, String>) -> Unit,
    onAddNotice: (title: String, category: String, pinned: Boolean, body: String) -> Unit,
    onDeleteNotice: (NoticeItem) -> Unit,
    onAddResource: (course: String, title: String, type: String, url: String) -> Unit,
    onDeleteResource: (String) -> Unit,
    onAddFund: (txType: String, category: String, amount: Long, note: String) -> Unit,
    onDeleteFund: (FundTransaction) -> Unit,
    onToast: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            ClubSubTab.entries.forEach { tab ->
                FilterChip(
                    selected = subTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    label = { Text(tab.label) },
                    modifier = Modifier.testTag("club_tab_${tab.name.lowercase()}"),
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        when (subTab) {
            ClubSubTab.ATTENDANCE -> AttendanceSection(
                me = me,
                threshold = settings.attendanceThreshold.toInt().coerceIn(1, 100),
                members = members,
                sessions = attendance,
                onSaveAttendance = onSaveAttendance,
            )
            ClubSubTab.NOTICES -> NoticesSection(
                me = me,
                notices = notices,
                onAddNotice = onAddNotice,
                onDeleteNotice = onDeleteNotice,
            )
            ClubSubTab.RESOURCES -> ResourcesSection(
                me = me,
                resources = resources,
                onAddResource = onAddResource,
                onDeleteResource = onDeleteResource,
                onToast = onToast,
            )
            ClubSubTab.FUND -> FundSection(
                me = me,
                fundPublic = settings.fundPublic,
                transactions = finance,
                onAddFund = onAddFund,
                onDeleteFund = onDeleteFund,
            )
            ClubSubTab.ID_CARD -> IdCardSection(
                member = viewIdMember ?: me,
                members = members,
                settings = settings,
                onSelectMember = { /* switched locally inside section */ },
                onToast = onToast,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttendanceSection(
    me: MemberProfile,
    threshold: Int,
    members: List<MemberProfile>,
    sessions: List<AttendanceSession>,
    onSaveAttendance: (String, String, Map<String, String>) -> Unit,
) {
    val activeMembers = remember(members) { members.filter { it.activeMember } }
    val todayLabel = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var course by remember { mutableStateOf(ClubConstants.COURSES.first()) }
    var dateLabel by remember { mutableStateOf(todayLabel) }
    var courseMenuOpen by remember { mutableStateOf(false) }
    val marks = remember(activeMembers.size) {
        mutableStateMapOf<String, String>().apply {
            activeMembers.forEach { put(it.uid, "P") }
        }
    }

    val myStats = remember(sessions, me.uid) {
        var total = 0
        var present = 0
        val byCourse = mutableMapOf<String, Pair<Int, Int>>()
        sessions.forEach { s ->
            val v = s.records[me.uid]
            if (v != null) {
                total++
                val isP = v == "P"
                if (isP) present++
                val prev = byCourse[s.course] ?: (0 to 0)
                byCourse[s.course] = (prev.first + if (isP) 1 else 0) to (prev.second + 1)
            }
        }
        val pct = if (total > 0) (present * 100) / total else 0
        Triple(present, total, pct) to byCourse
    }
    val (present, total, pct) = myStats.first
    val byCourse = myStats.second

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(SpiNavyDeep, SpiNavy, SpiNavySoft)))
                    .padding(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AttendanceRing(
                        percent = pct,
                        size = 86.dp,
                        arcColor = if (pct >= threshold) SpiGold else StatusWarn,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Attendance",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (total == 0) "No sessions recorded yet" else "$present / $total sessions attended",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(
                            text = if (total > 0 && pct >= threshold) "MEETS $threshold% TARGET" else "TARGET: $threshold%",
                            containerColor = if (total > 0 && pct >= threshold) SpiMint else SpiGold.copy(alpha = 0.25f),
                            contentColor = if (total > 0 && pct >= threshold) SpiNavyDeep else SpiGold,
                        )
                    }
                }
            }
        }

        if (byCourse.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text("Course Breakdown", style = MaterialTheme.typography.titleMedium)
                        byCourse.forEach { (cName, pair) ->
                            val cPct = if (pair.second > 0) (pair.first * 100) / pair.second else 0
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(cName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                    Text("${pair.first}/${pair.second} ($cPct%)", style = MaterialTheme.typography.labelSmall)
                                }
                                LinearProgressIndicator(
                                    progress = { cPct / 100f },
                                    color = if (cPct >= threshold) StatusOk else StatusWarn,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(99.dp)),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (me.admin) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text("Mark Attendance (Admin)", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = courseMenuOpen,
                                onExpandedChange = { courseMenuOpen = it },
                                modifier = Modifier.weight(1f),
                            ) {
                                OutlinedTextField(
                                    value = course,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Course") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseMenuOpen) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                )
                                ExposedDropdownMenu(expanded = courseMenuOpen, onDismissRequest = { courseMenuOpen = false }) {
                                    ClubConstants.COURSES.forEach { c ->
                                        DropdownMenuItem(text = { Text(c) }, onClick = { course = c; courseMenuOpen = false })
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = dateLabel,
                                onValueChange = { dateLabel = it },
                                label = { Text("Date") },
                                singleLine = true,
                                modifier = Modifier.width(128.dp),
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        activeMembers.forEach { m ->
                            val current = marks[m.uid] ?: "P"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(m.memberId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = current == "P",
                                        onClick = { marks[m.uid] = "P" },
                                        label = { Text("P") },
                                    )
                                    FilterChip(
                                        selected = current == "A",
                                        onClick = { marks[m.uid] = "A" },
                                        label = { Text("A") },
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val snapshot = activeMembers.associate { it.uid to (marks[it.uid] ?: "P") }
                                onSaveAttendance(course, dateLabel.trim().ifBlank { todayLabel }, snapshot)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpiNavy, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("attendance_save_button"),
                        ) {
                            Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Session Attendance")
                        }
                    }
                }
            }
        }

        item {
            Text("Recent Sessions", style = MaterialTheme.typography.titleMedium)
        }
        if (sessions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.FactCheck,
                    title = "No attendance records",
                    subtitle = "Class attendance sessions recorded by admins appear here live.",
                )
            }
        } else {
            items(sessions.take(20), key = { it.id }) { s ->
                val pCount = s.records.values.count { it == "P" }
                val myMark = s.records[me.uid]
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.course, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${s.dateLabel} • $pCount/${s.records.size} present",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (myMark != null) {
                            StatusPill(
                                text = if (myMark == "P") "Present" else "Absent",
                                containerColor = if (myMark == "P") StatusOkBg else StatusDangerBg,
                                contentColor = if (myMark == "P") Color(0xFF065F46) else Color(0xFF991B1B),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoticesSection(
    me: MemberProfile,
    notices: List<NoticeItem>,
    onAddNotice: (String, String, Boolean, String) -> Unit,
    onDeleteNotice: (NoticeItem) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ClubConstants.NOTICE_CATEGORIES.first()) }
    var pinned by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }

    val sortedNotices = remember(notices) {
        notices.sortedByDescending { it.pinned }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (me.admin) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text("Publish Notice (Admin)", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Headline") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("notice_title_input"),
                        )
                        ExposedDropdownMenuBox(
                            expanded = catExpanded,
                            onExpandedChange = { catExpanded = it },
                        ) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            )
                            ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                ClubConstants.NOTICE_CATEGORIES.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catExpanded = false })
                                }
                            }
                        }
                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            label = { Text("Details") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("notice_body_input"),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { pinned = !pinned }
                                .padding(end = 8.dp),
                        ) {
                            Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                            Text("Pin to top", style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(
                            onClick = {
                                if (title.isNotBlank() && body.isNotBlank()) {
                                    onAddNotice(title.trim(), category, pinned, body.trim())
                                    title = ""
                                    body = ""
                                    pinned = false
                                }
                            },
                            enabled = title.isNotBlank() && body.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpiNavy, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("notice_publish_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish Notice")
                        }
                    }
                }
            }
        }

        if (sortedNotices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Campaign,
                    title = "No notices published",
                    subtitle = "Club announcements and event reminders will appear here.",
                )
            }
        } else {
            items(sortedNotices, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (item.pinned) SpiGold else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(18.dp),
                        ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (item.pinned) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "Pinned",
                                        tint = SpiGold,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                StatusPill(
                                    text = item.category,
                                    containerColor = if (item.category == "Urgent") StatusDangerBg else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (item.category == "Urgent") Color(0xFF991B1B) else MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            if (me.admin) {
                                IconButton(onClick = { onDeleteNotice(item) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete notice",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${item.authorName.ifBlank { "Admin" }} • ${item.dateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResourcesSection(
    me: MemberProfile,
    resources: List<ResourceItem>,
    onAddResource: (String, String, String, String) -> Unit,
    onDeleteResource: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    var course by remember { mutableStateOf(ClubConstants.COURSES.first()) }
    var resType by remember { mutableStateOf(ClubConstants.RESOURCE_TYPES.first()) }
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var courseOpen by remember { mutableStateOf(false) }
    var typeOpen by remember { mutableStateOf(false) }

    val grouped = remember(resources) {
        resources.groupBy { it.course }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (me.admin) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text("Add Learning Resource", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = courseOpen,
                                onExpandedChange = { courseOpen = it },
                                modifier = Modifier.weight(1.2f),
                            ) {
                                OutlinedTextField(
                                    value = course,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Course") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseOpen) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                )
                                ExposedDropdownMenu(expanded = courseOpen, onDismissRequest = { courseOpen = false }) {
                                    ClubConstants.COURSES.forEach { c ->
                                        DropdownMenuItem(text = { Text(c) }, onClick = { course = c; courseOpen = false })
                                    }
                                }
                            }
                            ExposedDropdownMenuBox(
                                expanded = typeOpen,
                                onExpandedChange = { typeOpen = it },
                                modifier = Modifier.weight(0.9f),
                            ) {
                                OutlinedTextField(
                                    value = resType,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Type") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeOpen) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                )
                                ExposedDropdownMenu(expanded = typeOpen, onDismissRequest = { typeOpen = false }) {
                                    ClubConstants.RESOURCE_TYPES.forEach { t ->
                                        DropdownMenuItem(text = { Text(t) }, onClick = { resType = t; typeOpen = false })
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Resource Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("resource_title_input"),
                        )
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it },
                            label = { Text("HTTPS URL") },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("resource_url_input"),
                        )
                        Button(
                            onClick = {
                                if (title.isNotBlank() && url.isNotBlank()) {
                                    onAddResource(course, title.trim(), resType, url.trim())
                                    title = ""
                                    url = ""
                                }
                            },
                            enabled = title.isNotBlank() && url.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpiNavy, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("resource_add_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Resource")
                        }
                    }
                }
            }
        }

        if (resources.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "No resources yet",
                    subtitle = "Slides, documentation, and practice links for club courses appear here.",
                )
            }
        } else {
            grouped.forEach { (courseName, itemsForCourse) ->
                item(key = "hdr_$courseName") {
                    Text(courseName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                items(itemsForCourse, key = { it.id }) { res ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = res.resourceType,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(res.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = res.url,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val clean = res.url.trim()
                                    if (clean.startsWith("https://") || clean.startsWith("http://")) {
                                        runCatching { uriHandler.openUri(clean) }
                                            .onFailure { onToast("Could not open link") }
                                    } else {
                                        onToast("Invalid resource URL")
                                    }
                                },
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open resource")
                            }
                            if (me.admin) {
                                IconButton(onClick = { onDeleteResource(res.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete resource",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FundSection(
    me: MemberProfile,
    fundPublic: Boolean,
    transactions: List<FundTransaction>,
    onAddFund: (String, String, Long, String) -> Unit,
    onDeleteFund: (FundTransaction) -> Unit,
) {
    if (!fundPublic && !me.admin) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
            EmptyStateCard(
                icon = Icons.Rounded.Lock,
                title = "Fund ledger is private",
                subtitle = "The Super Admin has restricted treasury visibility to committee admins.",
            )
        }
        return
    }

    val income = remember(transactions) { transactions.filter { it.txType == "income" }.sumOf { it.amount } }
    val expense = remember(transactions) { transactions.filter { it.txType != "income" }.sumOf { it.amount } }
    val balance = income - expense

    var txType by remember { mutableStateOf("income") }
    var category by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                KpiCard(
                    label = "Balance",
                    value = "৳$balance",
                    subtitle = "${transactions.size} entries",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accent = SpiNavy,
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    label = "Income",
                    value = "৳$income",
                    subtitle = "Total received",
                    icon = Icons.Rounded.TrendingUp,
                    accent = StatusOk,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            KpiCard(
                label = "Total Expense",
                value = "৳$expense",
                subtitle = "Equipment, events & supplies",
                icon = Icons.Rounded.TrendingDown,
                accent = StatusDanger,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (me.superAdmin) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text("Record Ledger Entry (Super Admin)", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = txType == "income",
                                onClick = { txType = "income" },
                                label = { Text("Income (+)") },
                            )
                            FilterChip(
                                selected = txType == "expense",
                                onClick = { txType = "expense" },
                                label = { Text("Expense (-)") },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = { category = it },
                                label = { Text("Category") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("fund_category_input"),
                            )
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Amount (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(124.dp).testTag("fund_amount_input"),
                            )
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Note (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                val amt = amountText.toLongOrNull() ?: 0L
                                if (category.isNotBlank() && amt > 0L) {
                                    onAddFund(txType, category.trim(), amt, note.trim())
                                    category = ""
                                    amountText = ""
                                    note = ""
                                }
                            },
                            enabled = category.isNotBlank() && (amountText.toLongOrNull() ?: 0L) > 0L,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpiNavy, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("fund_add_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Transaction")
                        }
                    }
                }
            }
        }

        item { Text("Transaction Ledger", style = MaterialTheme.typography.titleMedium) }
        if (transactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No fund transactions yet",
                    subtitle = "Treasury income and expenses will be transparently listed here.",
                )
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                val isIncome = tx.txType == "income"
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.category, style = MaterialTheme.typography.titleSmall)
                            if (tx.note.isNotBlank()) {
                                Text(tx.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "${tx.dateLabel} • ${tx.addedByName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${if (isIncome) "+" else "-"}৳${tx.amount}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFont),
                            color = if (isIncome) StatusOk else StatusDanger,
                        )
                        if (me.superAdmin) {
                            IconButton(onClick = { onDeleteFund(tx) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete transaction",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdCardSection(
    member: MemberProfile,
    members: List<MemberProfile>,
    settings: ClubSettings,
    onSelectMember: (MemberProfile) -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    var currentMember by remember(member.uid) { mutableStateOf(member) }
    val verifyUrl = remember(currentMember.memberId) {
        "https://spi-it-club.app/?verify=${currentMember.memberId}"
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("digital_id_card"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(SpiNavyDeep, SpiNavy, SpiNavySoft))),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Brush.horizontalGradient(listOf(SpiGold, SpiMint, SpiGold))),
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(22.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                ClubLogo(size = 44.dp, borderWidth = 2.dp, borderColor = SpiGold)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = settings.clubName.uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "${settings.department} • ${settings.institute}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SpiGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            MemberAvatar(
                                name = currentMember.name,
                                photoUrl = currentMember.photoUrl,
                                size = 84.dp,
                                ringColor = SpiGold,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = currentMember.name.ifBlank { "Club Member" },
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                            )
                            if (currentMember.nameBn.isNotBlank()) {
                                Text(
                                    text = currentMember.nameBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.8f),
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusPill(
                                text = currentMember.position.uppercase(),
                                containerColor = SpiGold,
                                contentColor = SpiNavyDeep,
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Surface(
                                color = Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    IdMetaChip("MEMBER ID", currentMember.memberId.ifBlank { "N/A" })
                                    IdMetaChip("SESSION", currentMember.session)
                                    IdMetaChip("DEPT", currentMember.department)
                                    IdMetaChip("SEMESTER", currentMember.semester)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            QrCodeCanvas(
                                content = verifyUrl,
                                size = 164.dp,
                                modifier = Modifier.testTag("id_card_qr"),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SpiMint,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Status: ${currentMember.status.uppercase()} • Scan to verify",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpiMint,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("SPI IT Club ID Verify Link", verifyUrl))
                    onToast("Verification link copied!")
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .height(48.dp)
                    .testTag("copy_verify_link_btn"),
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copy Verification Link")
            }
        }

        if (members.size > 1) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                ) {
                    Text(
                        text = "PREVIEW ANOTHER MEMBER ID",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        members.filter { it.activeMember }.take(12).forEach { m ->
                            FilterChip(
                                selected = currentMember.uid == m.uid,
                                onClick = {
                                    currentMember = m
                                    onSelectMember(m)
                                },
                                label = { Text(m.name.substringBefore(" ")) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IdMetaChip(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.68f))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFont),
            color = Color.White,
        )
    }
}
