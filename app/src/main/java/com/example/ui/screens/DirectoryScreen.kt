package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClubConstants
import com.example.data.MemberProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.SpiGold
import com.example.ui.theme.SpiMintDeep
import com.example.ui.theme.SpiNavy
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoBg
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusOkBg
import com.example.ui.theme.StatusWarnBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DirectoryScreen(
    me: MemberProfile,
    members: List<MemberProfile>,
    onOpenDm: (MemberProfile) -> Unit,
    onViewId: (MemberProfile) -> Unit,
    onAdminUpdateMember: (MemberProfile, String, String, String, String, String, List<String>, () -> Unit) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var sessionFilter by remember { mutableStateOf("All") }
    var courseFilter by remember { mutableStateOf("All") }
    var editingMember by remember { mutableStateOf<MemberProfile?>(null) }

    val sessionOptions = remember { listOf("All", "2026-27", "2025-26", "Alumni") }
    val courseOptions = remember { listOf("All") + ClubConstants.COURSES }

    val filteredMembers = remember(members, query, sessionFilter, courseFilter) {
        val q = query.trim().lowercase()
        members
            .filter { m ->
                val matchesSession = when (sessionFilter) {
                    "All" -> true
                    "Alumni" -> m.status == "alumni" || m.session.equals("Alumni", ignoreCase = true)
                    else -> m.session == sessionFilter && m.status != "alumni"
                }
                val matchesCourse = courseFilter == "All" || m.courses.contains(courseFilter)
                val matchesQuery = q.isEmpty() ||
                    m.name.lowercase().contains(q) ||
                    m.nameBn.lowercase().contains(q) ||
                    m.position.lowercase().contains(q) ||
                    m.memberId.lowercase().contains(q) ||
                    m.department.lowercase().contains(q)
                matchesSession && matchesCourse && matchesQuery
            }
            .sortedWith(
                compareBy<MemberProfile>(
                    {
                        when (it.status) {
                            "active" -> 0
                            "pending" -> 1
                            else -> 2
                        }
                    },
                    {
                        val idx = ClubConstants.POSITIONS.indexOf(it.position)
                        if (idx == -1) 999 else idx
                    },
                    { it.name.lowercase() },
                )
            )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Member Directory", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${filteredMembers.size} of ${members.size} members • Executive committee ranked first",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, ID, role, department...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("directory_search_input"),
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    sessionOptions.forEach { session ->
                        FilterChip(
                            selected = sessionFilter == session,
                            onClick = { sessionFilter = session },
                            label = { Text(session) },
                            modifier = Modifier.testTag("dir_session_${session.lowercase().replace("-", "_")}"),
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    courseOptions.forEach { course ->
                        FilterChip(
                            selected = courseFilter == course,
                            onClick = { courseFilter = course },
                            label = { Text(course) },
                            modifier = Modifier.testTag("dir_course_${course.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }
        }

        if (filteredMembers.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Groups,
                    title = "No matching members",
                    subtitle = "Try clearing your search or choosing a different session/course filter.",
                )
            }
        } else {
            items(filteredMembers, key = { it.uid }) { member ->
                MemberDirectoryCard(
                    member = member,
                    isMe = member.uid == me.uid,
                    canEdit = me.superAdmin,
                    onMessage = { onOpenDm(member) },
                    onViewId = { onViewId(member) },
                    onEdit = { editingMember = member },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberDirectoryCard(
    member: MemberProfile,
    isMe: Boolean,
    canEdit: Boolean,
    onMessage: () -> Unit,
    onViewId: () -> Unit,
    onEdit: () -> Unit,
) {
    val ringColor = when {
        member.superAdmin -> SpiGold
        member.admin -> SpiMintDeep
        else -> null
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .testTag("member_card_${member.memberId}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                MemberAvatar(
                    name = member.name,
                    photoUrl = member.photoUrl,
                    size = 52.dp,
                    ringColor = ringColor,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = member.name.ifBlank { "Club Member" },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (member.activeMember) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified member",
                                tint = if (member.superAdmin) SpiGold else StatusOk,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        if (isMe) {
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPill(
                                text = "You",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    if (member.nameBn.isNotBlank()) {
                        Text(
                            text = member.nameBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${member.position} • ${member.department} (${member.semester})",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusPill(
                    text = member.memberId.ifBlank { "PENDING" },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
                StatusPill(
                    text = member.session,
                    containerColor = StatusInfoBg,
                    contentColor = StatusInfo,
                )
                val (statusBg, statusFg) = when (member.status) {
                    "active" -> StatusOkBg to Color(0xFF065F46)
                    "alumni" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                    else -> StatusWarnBg to Color(0xFF92400E)
                }
                StatusPill(
                    text = member.status.replaceFirstChar { it.uppercase() },
                    containerColor = statusBg,
                    contentColor = statusFg,
                )
                if (member.role != "member") {
                    StatusPill(
                        text = if (member.role == "super_admin") "Super Admin" else "Committee",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                member.courses.forEach { course ->
                    StatusPill(
                        text = course,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }

            if (member.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = member.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (!isMe && member.activeMember) {
                    Button(
                        onClick = onMessage,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpiNavy,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("member_msg_btn_${member.memberId}"),
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Message", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onViewId,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("member_id_btn_${member.memberId}"),
                ) {
                    Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ID QR", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (canEdit) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                            .testTag("member_edit_btn_${member.memberId}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${member.name}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditMemberDialog(
    member: MemberProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, position: String, role: String, status: String, session: String, courses: List<String>) -> Unit,
) {
    var name by remember(member.uid) { mutableStateOf(member.name) }
    var position by remember(member.uid) { mutableStateOf(member.position) }
    var role by remember(member.uid) { mutableStateOf(member.role) }
    var status by remember(member.uid) { mutableStateOf(member.status) }
    var session by remember(member.uid) { mutableStateOf(member.session) }
    var selectedCourses by remember(member.uid) { mutableStateOf(member.courses.toSet()) }

    var posExpanded by remember { mutableStateOf(false) }
    var sessionExpanded by remember { mutableStateOf(false) }

    val roles = listOf("member", "committee_admin", "super_admin")
    val statuses = listOf("active", "pending", "alumni")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Member", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp),
                    ) {
                        MemberAvatar(name = member.name, photoUrl = member.photoUrl, size = 40.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(member.memberId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(member.department, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                ExposedDropdownMenuBox(
                    expanded = posExpanded,
                    onExpandedChange = { posExpanded = it },
                ) {
                    OutlinedTextField(
                        value = position,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Position") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = posExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = posExpanded, onDismissRequest = { posExpanded = false }) {
                        ClubConstants.POSITIONS.forEach { pos ->
                            DropdownMenuItem(
                                text = { Text(pos) },
                                onClick = {
                                    position = pos
                                    posExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = sessionExpanded,
                    onExpandedChange = { sessionExpanded = it },
                ) {
                    OutlinedTextField(
                        value = session,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Session") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sessionExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = sessionExpanded, onDismissRequest = { sessionExpanded = false }) {
                        ClubConstants.SESSIONS.forEach { ses ->
                            DropdownMenuItem(
                                text = { Text(ses) },
                                onClick = {
                                    session = ses
                                    sessionExpanded = false
                                },
                            )
                        }
                    }
                }

                Text("Access Role", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    roles.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = {
                                Text(
                                    when (r) {
                                        "super_admin" -> "Super Admin"
                                        "committee_admin" -> "Committee"
                                        else -> "Member"
                                    }
                                )
                            },
                        )
                    }
                }

                Text("Membership Status", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statuses.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }

                Text("Enrolled Courses", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ClubConstants.COURSES.forEach { course ->
                        val checked = selectedCourses.contains(course)
                        FilterChip(
                            selected = checked,
                            onClick = {
                                selectedCourses = if (checked) selectedCourses - course else selectedCourses + course
                            },
                            label = { Text(course) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.trim().ifBlank { member.name },
                        position,
                        role,
                        status,
                        session,
                        selectedCourses.toList(),
                    )
                },
                modifier = Modifier.testTag("edit_member_save_button"),
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
