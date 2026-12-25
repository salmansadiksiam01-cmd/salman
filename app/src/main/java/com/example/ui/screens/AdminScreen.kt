package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AuditLogEntry
import com.example.data.ClubConstants
import com.example.data.ClubSettings
import com.example.data.HeroSlide
import com.example.data.MemberProfile
import com.example.data.ModerationReport
import com.example.ui.AdminSubTab
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDateTime
import com.example.ui.theme.SpiGold
import com.example.ui.theme.SpiNavy
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusOkBg
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.StatusWarnBg

@Composable
fun AdminScreen(
    me: MemberProfile,
    subTab: AdminSubTab,
    settings: ClubSettings,
    members: List<MemberProfile>,
    slides: List<HeroSlide>,
    reports: List<ModerationReport>,
    auditLogs: List<AuditLogEntry>,
    onSelectSubTab: (AdminSubTab) -> Unit,
    onApproveMember: (MemberProfile) -> Unit,
    onRejectMember: (MemberProfile) -> Unit,
    onAdminUpdateMember: (MemberProfile, String, String, String, String, String, List<String>, () -> Unit) -> Unit,
    onViewId: (MemberProfile) -> Unit,
    onAddSlide: (String, String, String, String, String, String) -> Unit,
    onToggleSlide: (HeroSlide) -> Unit,
    onDeleteSlide: (String) -> Unit,
    onResolveReport: (ModerationReport, Boolean) -> Unit,
    onSaveSettings: (ClubSettings) -> Unit,
) {
    if (!me.admin) {
        androidx.compose.foundation.layout.Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
            EmptyStateCard(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "Admin access required",
                subtitle = "This Control Center is restricted to verified Committee Admins and Super Admins.",
            )
        }
        return
    }

    var editingMember by remember { mutableStateOf<MemberProfile?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            AdminSubTab.entries.forEach { tab ->
                FilterChip(
                    selected = subTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    label = {
                        val badge = when (tab) {
                            AdminSubTab.OVERVIEW -> members.count { it.status == "pending" }
                            AdminSubTab.REPORTS -> reports.size
                            else -> 0
                        }
                        Text(if (badge > 0) "${tab.label} ($badge)" else tab.label)
                    },
                    modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        when (subTab) {
            AdminSubTab.OVERVIEW -> AdminOverviewSection(
                me = me,
                members = members,
                reports = reports,
                auditLogs = auditLogs,
                onApprove = onApproveMember,
                onReject = onRejectMember,
            )
            AdminSubTab.MEMBERS -> AdminMembersSection(
                me = me,
                members = members,
                onApprove = onApproveMember,
                onEdit = { editingMember = it },
                onViewId = onViewId,
            )
            AdminSubTab.SLIDES -> AdminSlidesSection(
                slides = slides,
                onAddSlide = onAddSlide,
                onToggleSlide = onToggleSlide,
                onDeleteSlide = onDeleteSlide,
            )
            AdminSubTab.REPORTS -> AdminReportsSection(
                reports = reports,
                onResolve = onResolveReport,
            )
            AdminSubTab.AUDIT -> AdminAuditSection(auditLogs = auditLogs)
            AdminSubTab.SETTINGS -> AdminSettingsSection(
                me = me,
                settings = settings,
                onSave = onSaveSettings,
            )
        }
    }

    editingMember?.let { target ->
        EditMemberDialog(
            member = target,
            onDismiss = { editingMember = null },
            onSave = { name, position, role, status, session, courses ->
                onAdminUpdateMember(target, name, position, role, status, session, courses) {
                    editingMember = null
                }
            },
        )
    }
}

@Composable
private fun AdminOverviewSection(
    me: MemberProfile,
    members: List<MemberProfile>,
    reports: List<ModerationReport>,
    auditLogs: List<AuditLogEntry>,
    onApprove: (MemberProfile) -> Unit,
    onReject: (MemberProfile) -> Unit,
) {
    val activeCount = remember(members) { members.count { it.activeMember } }
    val pending = remember(members) { members.filter { it.status == "pending" } }
    val alumniCount = remember(members) { members.count { it.status == "alumni" } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(
                    label = "Active",
                    value = "$activeCount",
                    subtitle = "Verified members",
                    icon = Icons.Rounded.Groups,
                    accent = StatusOk,
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    label = "Pending",
                    value = "${pending.size}",
                    subtitle = "Need approval",
                    icon = Icons.Rounded.HourglassTop,
                    accent = StatusWarn,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard(
                    label = "Alumni",
                    value = "$alumniCount",
                    subtitle = "Past batches",
                    icon = Icons.Rounded.Badge,
                    accent = SpiNavy,
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    label = "Reports",
                    value = "${reports.size}",
                    subtitle = "Moderation queue",
                    icon = Icons.Rounded.Flag,
                    accent = if (reports.isNotEmpty()) StatusDanger else StatusOk,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Text("Pending Approval Queue", style = MaterialTheme.typography.titleMedium)
        }
        if (pending.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.CheckCircle,
                    title = "All caught up!",
                    subtitle = "There are no pending membership requests awaiting review.",
                )
            }
        } else {
            items(pending, key = { it.uid }) { m ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SpiGold, RoundedCornerShape(18.dp)),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MemberAvatar(name = m.name, photoUrl = m.photoUrl, size = 46.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name.ifBlank { "New Applicant" }, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${m.memberId} • ${m.department} (${m.semester})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            StatusPill(
                                text = "Pending",
                                containerColor = StatusWarnBg,
                                contentColor = Color(0xFF92400E),
                            )
                        }
                        if (me.superAdmin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onApprove(m) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusOk, contentColor = Color.White),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("approve_btn_${m.memberId}"),
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { onReject(m) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("reject_btn_${m.memberId}"),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reject", color = StatusDanger)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (auditLogs.isNotEmpty()) {
            item { Text("Recent Admin Activity", style = MaterialTheme.typography.titleMedium) }
            items(auditLogs.take(5), key = { it.id }) { log ->
                AuditLogCard(log)
            }
        }
    }
}

@Composable
private fun AdminMembersSection(
    me: MemberProfile,
    members: List<MemberProfile>,
    onApprove: (MemberProfile) -> Unit,
    onEdit: (MemberProfile) -> Unit,
    onViewId: (MemberProfile) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(members, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) members
        else members.filter {
            it.name.lowercase().contains(q) ||
                it.memberId.lowercase().contains(q) ||
                it.position.lowercase().contains(q) ||
                it.status.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter members by name, ID, status...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_member_search"),
            )
        }
        items(filtered, key = { it.uid }) { m ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                ) {
                    MemberAvatar(name = m.name, photoUrl = m.photoUrl, size = 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.name.ifBlank { "Member" }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${m.memberId} • ${m.position}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = m.status.uppercase(),
                                containerColor = when (m.status) {
                                    "active" -> StatusOkBg
                                    "alumni" -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> StatusWarnBg
                                },
                                contentColor = when (m.status) {
                                    "active" -> Color(0xFF065F46)
                                    "alumni" -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> Color(0xFF92400E)
                                },
                            )
                            StatusPill(
                                text = m.role,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    if (me.superAdmin && m.status == "pending") {
                        IconButton(onClick = { onApprove(m) }) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Approve", tint = StatusOk)
                        }
                    }
                    IconButton(onClick = { onViewId(m) }) {
                        Icon(Icons.Rounded.Badge, contentDescription = "View ID")
                    }
                    if (me.superAdmin) {
                        IconButton(onClick = { onEdit(m) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit member", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSlidesSection(
    slides: List<HeroSlide>,
    onAddSlide: (String, String, String, String, String, String) -> Unit,
    onToggleSlide: (HeroSlide) -> Unit,
    onDeleteSlide: (String) -> Unit,
) {
    var tag by remember { mutableStateOf("Update") }
    var themeKey by remember { mutableStateOf(ClubConstants.SLIDE_THEMES.first()) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var cta by remember { mutableStateOf("Explore") }
    var actionKey by remember { mutableStateOf("notices") }
    var themeOpen by remember { mutableStateOf(false) }
    var actionOpen by remember { mutableStateOf(false) }
    val actions = listOf("notices", "chat", "members", "resources", "attendance", "fund", "id")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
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
                    Text("Create Hero Carousel Slide", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tag,
                            onValueChange = { tag = it },
                            label = { Text("Badge Tag") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        ExposedDropdownMenuBox(
                            expanded = themeOpen,
                            onExpandedChange = { themeOpen = it },
                            modifier = Modifier.weight(1f),
                        ) {
                            OutlinedTextField(
                                value = themeKey,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Theme") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = themeOpen) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            )
                            ExposedDropdownMenu(expanded = themeOpen, onDismissRequest = { themeOpen = false }) {
                                ClubConstants.SLIDE_THEMES.forEach { t ->
                                    DropdownMenuItem(text = { Text(t) }, onClick = { themeKey = t; themeOpen = false })
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Headline") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("slide_title_input"),
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Subtitle") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cta,
                            onValueChange = { cta = it },
                            label = { Text("Button Label") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        ExposedDropdownMenuBox(
                            expanded = actionOpen,
                            onExpandedChange = { actionOpen = it },
                            modifier = Modifier.weight(1f),
                        ) {
                            OutlinedTextField(
                                value = actionKey,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Target Screen") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = actionOpen) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            )
                            ExposedDropdownMenu(expanded = actionOpen, onDismissRequest = { actionOpen = false }) {
                                actions.forEach { act ->
                                    DropdownMenuItem(text = { Text(act) }, onClick = { actionKey = act; actionOpen = false })
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onAddSlide(tag.trim(), themeKey, title.trim(), body.trim(), cta.trim(), actionKey)
                                title = ""
                                body = ""
                            }
                        },
                        enabled = title.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SpiNavy, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("slide_add_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Slide")
                    }
                }
            }
        }

        if (slides.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ViewCarousel,
                    title = "Using default hero slides",
                    subtitle = "Add custom slides above to promote events, workshops, or club notices on Home.",
                )
            }
        } else {
            items(slides, key = { it.id }) { slide ->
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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    text = slide.tag,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                StatusPill(
                                    text = if (slide.visible) "Visible" else "Hidden",
                                    containerColor = if (slide.visible) StatusOkBg else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (slide.visible) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(slide.title, style = MaterialTheme.typography.titleSmall)
                            if (slide.body.isNotBlank()) {
                                Text(slide.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        }
                        IconButton(onClick = { onToggleSlide(slide) }) {
                            Icon(
                                imageVector = if (slide.visible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "Toggle visibility",
                            )
                        }
                        IconButton(onClick = { onDeleteSlide(slide.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete slide", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportsSection(
    reports: List<ModerationReport>,
    onResolve: (ModerationReport, Boolean) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (reports.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Flag,
                    title = "Moderation queue is clear",
                    subtitle = "No flagged chat messages require review right now.",
                )
            }
        } else {
            items(reports, key = { it.id }) { report ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StatusDanger.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            StatusPill(
                                text = report.roomName.ifBlank { "Chat Room" },
                                containerColor = StatusDangerBg,
                                contentColor = Color(0xFF991B1B),
                            )
                            Text(
                                formatDateTime(report.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "\"${report.excerpt}\"",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Reported by ${report.reportedByName.ifBlank { "Member" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onResolve(report, true) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("Delete & Close")
                            }
                            OutlinedButton(
                                onClick = { onResolve(report, false) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAuditSection(auditLogs: List<AuditLogEntry>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (auditLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.History,
                    title = "No audit entries yet",
                    subtitle = "All admin approvals, role changes, and settings updates are logged immutably.",
                )
            }
        } else {
            items(auditLogs, key = { it.id }) { log ->
                AuditLogCard(log)
            }
        }
    }
}

@Composable
private fun AuditLogCard(log: AuditLogEntry) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                StatusPill(
                    text = log.action.uppercase(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = formatDateTime(log.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(log.detail, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "By ${log.actorName.ifBlank { "Admin" }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdminSettingsSection(
    me: MemberProfile,
    settings: ClubSettings,
    onSave: (ClubSettings) -> Unit,
) {
    var clubName by remember(settings) { mutableStateOf(settings.clubName) }
    var institute by remember(settings) { mutableStateOf(settings.institute) }
    var department by remember(settings) { mutableStateOf(settings.department) }
    var currentSession by remember(settings) { mutableStateOf(settings.currentSession) }
    var threshold by remember(settings) { mutableStateOf(settings.attendanceThreshold.toString()) }
    var banner by remember(settings) { mutableStateOf(settings.announcementBanner) }
    var chatEnabled by remember(settings) { mutableStateOf(settings.chatEnabled) }
    var signupsOpen by remember(settings) { mutableStateOf(settings.signupsOpen) }
    var fundPublic by remember(settings) { mutableStateOf(settings.fundPublic) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text("Live Club Configuration", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Updates sync immediately across every member's app without code changes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = clubName,
                        onValueChange = { clubName = it },
                        enabled = me.superAdmin,
                        label = { Text("Club Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_club_name"),
                    )
                    OutlinedTextField(
                        value = institute,
                        onValueChange = { institute = it },
                        enabled = me.superAdmin,
                        label = { Text("Institute") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = { department = it },
                            enabled = me.superAdmin,
                            label = { Text("Department") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = currentSession,
                            onValueChange = { currentSession = it },
                            enabled = me.superAdmin,
                            label = { Text("Active Session") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = threshold,
                        onValueChange = { threshold = it.filter { ch -> ch.isDigit() } },
                        enabled = me.superAdmin,
                        label = { Text("Attendance Threshold (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = banner,
                        onValueChange = { banner = it },
                        enabled = me.superAdmin,
                        label = { Text("Home Announcement Banner (optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("settings_banner_input"),
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Feature Flags", style = MaterialTheme.typography.titleSmall)

                    SettingToggleRow(
                        title = "Real-Time Chat Enabled",
                        subtitle = "Allow members to post in public rooms & DMs",
                        checked = chatEnabled,
                        enabled = me.superAdmin,
                        onCheckedChange = { chatEnabled = it },
                    )
                    SettingToggleRow(
                        title = "New Signups Open",
                        subtitle = "Accept new Google Sign-In membership requests",
                        checked = signupsOpen,
                        enabled = me.superAdmin,
                        onCheckedChange = { signupsOpen = it },
                    )
                    SettingToggleRow(
                        title = "Public Fund Ledger",
                        subtitle = "Show club balance & transactions to all active members",
                        checked = fundPublic,
                        enabled = me.superAdmin,
                        onCheckedChange = { fundPublic = it },
                    )

                    if (me.superAdmin) {
                        Button(
                            onClick = {
                                onSave(
                                    settings.copy(
                                        clubName = clubName.trim().ifBlank { ClubConstants.CLUB_NAME },
                                        institute = institute.trim().ifBlank { ClubConstants.INSTITUTE },
                                        department = department.trim().ifBlank { ClubConstants.DEPARTMENT },
                                        currentSession = currentSession.trim().ifBlank { "2026-27" },
                                        attendanceThreshold = (threshold.toLongOrNull() ?: 90L).coerceIn(1L, 100L),
                                        announcementBanner = banner.trim(),
                                        chatEnabled = chatEnabled,
                                        signupsOpen = signupsOpen,
                                        fundPublic = fundPublic,
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SpiNavy, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_save_button"),
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Settings & Flags")
                        }
                    } else {
                        Text(
                            "Only Super Admins can modify live club settings and feature flags.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}
