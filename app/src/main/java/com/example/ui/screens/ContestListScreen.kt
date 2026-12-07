package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Contest
import com.example.data.model.ContestStatus
import com.example.data.model.GameMode
import com.example.data.model.JoinedContest
import com.example.data.model.UserProfile
import com.example.data.util.formatRupees
import com.example.ui.components.RoomCredentialsPanel
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ContestListScreen(
    gameMode: GameMode,
    contests: List<Contest>,
    joinedContests: List<JoinedContest>,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onJoinContest: (Contest) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val statusTabs = listOf(ContestStatus.UPCOMING, ContestStatus.LIVE, ContestStatus.COMPLETED)
    var contestToConfirm by remember { mutableStateOf<Contest?>(null) }

    val joinedMap = remember(joinedContests) { joinedContests.associateBy { it.contestId } }
    val filteredContests = remember(contests, gameMode, selectedTab) {
        val targetStatus = statusTabs[selectedTab]
        contests.filter { it.modeEnum == gameMode && it.statusEnum == targetStatus }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top App Bar
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, CharcoalBorder.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("contest_list_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = gameMode.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${gameMode.subtitle} • ${gameMode.badge}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldAccent
                        )
                    }
                }

                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable { onOpenWallet() }
                        .testTag("contest_list_wallet_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = formatRupees(userProfile?.totalBalance ?: 0.0),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = EmeraldBright
                        )
                    }
                }
            }
        }

        // Status Tabs: Upcoming / Live / Completed
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianSurface,
            contentColor = TextPrimary,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = CrimsonPrimary,
                    height = 3.dp
                )
            }
        ) {
            statusTabs.forEachIndexed { index, status ->
                val count = contests.count { it.modeEnum == gameMode && it.statusEnum == status }
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.testTag("contest_tab_${status.name.lowercase()}"),
                    text = {
                        Text(
                            text = "${status.label} ($count)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedTab == index) TextPrimary else TextSecondary
                        )
                    }
                )
            }
        }

        if (filteredContests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CharcoalCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.widthIn(max = 420.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No ${statusTabs[selectedTab].label.lowercase()} matches",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "New ${gameMode.title} custom rooms are posted regularly. Check back soon or browse other tabs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredContests, key = { it.id }) { contest ->
                    val joinedRecord = joinedMap[contest.id]
                    ContestMatchCard(
                        contest = contest,
                        joinedContest = joinedRecord,
                        isBusy = isBusy,
                        onJoinClick = { contestToConfirm = contest }
                    )
                }
            }
        }
    }

    // Join Match Confirmation Dialog
    val pendingJoin = contestToConfirm
    if (pendingJoin != null) {
        val totalBalance = userProfile?.totalBalance ?: 0.0
        val hasBalance = totalBalance + 0.0001 >= pendingJoin.entryFee

        AlertDialog(
            onDismissRequest = { contestToConfirm = null },
            containerColor = CharcoalCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = "Confirm Match Entry",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${pendingJoin.matchNumber} • ${pendingJoin.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Surface(
                        color = PitchBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Entry Fee", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    formatRupees(pendingJoin.entryFee),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = CrimsonBright
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Your Wallet Balance", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    formatRupees(totalBalance),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (hasBalance) EmeraldBright else CrimsonBright
                                )
                            }
                        }
                    }

                    if (!hasBalance) {
                        Text(
                            text = "Insufficient wallet balance. Recharge via UPI to join this lobby.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonBright
                        )
                    } else {
                        Text(
                            text = "Entry fee will be deducted atomically (Deposit Balance first). Your IGN (${userProfile?.ign}) will be locked into the roster.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                if (hasBalance) {
                    Button(
                        onClick = {
                            onJoinContest(pendingJoin)
                            contestToConfirm = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        modifier = Modifier.testTag("confirm_join_match_button")
                    ) {
                        Text("PAY & JOIN")
                    }
                } else {
                    Button(
                        onClick = {
                            contestToConfirm = null
                            onOpenWallet()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = PitchBlack)
                    ) {
                        Text("RECHARGE WALLET", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { contestToConfirm = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ContestMatchCard(
    contest: Contest,
    joinedContest: JoinedContest?,
    isBusy: Boolean,
    onJoinClick: () -> Unit
) {
    var rulesExpanded by remember { mutableStateOf(false) }
    val isJoined = joinedContest != null

    val effectiveRoomReleased = (joinedContest?.roomReleased == true) || (isJoined && contest.roomReleased)
    val effectiveRoomId = joinedContest?.roomId?.takeIf { it.isNotBlank() } ?: contest.roomId.orEmpty()
    val effectiveRoomPass = joinedContest?.roomPassword?.takeIf { it.isNotBlank() } ?: contest.roomPassword.orEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contest_card_${contest.id}"),
        colors = CardDefaults.cardColors(containerColor = CharcoalCard),
        border = BorderStroke(
            1.dp,
            when {
                isJoined -> EmeraldLive.copy(alpha = 0.7f)
                contest.statusEnum == ContestStatus.LIVE -> CrimsonPrimary
                else -> CharcoalBorder
            }
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = CrimsonContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = contest.matchNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonBright,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = CharcoalElevated,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = contest.teamType,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        if (isJoined) {
                            Surface(
                                color = EmeraldContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("JOINED", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = contest.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }

                Surface(
                    color = when (contest.statusEnum) {
                        ContestStatus.LIVE -> EmeraldContainer
                        ContestStatus.UPCOMING -> GoldContainer
                        ContestStatus.COMPLETED -> CharcoalElevated
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = contest.statusEnum.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = when (contest.statusEnum) {
                            ContestStatus.LIVE -> EmeraldBright
                            ContestStatus.UPCOMING -> GoldBright
                            ContestStatus.COMPLETED -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Map & Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(contest.mapName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(contest.scheduleLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            // Prize / Per Kill / Entry Fee Metric Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PitchBlack)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ContestMetric("PRIZE POOL", formatRupees(contest.prizePool), GoldBright)
                ContestMetric("PER KILL", formatRupees(contest.perKill), EmeraldBright)
                ContestMetric("ENTRY FEE", if (contest.entryFee == 0.0) "FREE" else formatRupees(contest.entryFee), CrimsonBright)
            }

            // Spots Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (contest.spotsLeft == 0) "Lobby Full" else "Only ${contest.spotsLeft} spots left",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (contest.spotsLeft <= 5) CrimsonBright else TextSecondary
                    )
                    Text(
                        text = "${contest.joinedSpots} / ${contest.maxSpots} Joined",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { contest.fillFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (contest.spotsLeft <= 5) CrimsonPrimary else GoldAccent,
                    trackColor = CharcoalElevated
                )
            }

            // Expandable Match Rules
            Surface(
                color = CharcoalElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { rulesExpanded = !rulesExpanded }
                    .testTag("match_rules_toggle_${contest.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Match Rules & Anti-Cheat", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                        Icon(
                            imageVector = if (rulesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle Rules",
                            tint = TextSecondary
                        )
                    }

                    AnimatedVisibility(visible = rulesExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HorizontalDivider(color = CharcoalBorder)
                            RuleItem("Minimum Account Level", "Level ${contest.minLevel}+")
                            RuleItem("Banned Guns", contest.bannedGuns.ifBlank { "None" })
                            RuleItem("Banned Characters", contest.bannedCharacters.ifBlank { "None" })
                            RuleItem(
                                "POV Screen Recording",
                                if (contest.recordingRequired) "Mandatory (submit on dispute)" else "Optional"
                            )
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Videocam, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = contest.antiTeamingRule,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Room Credentials Panel for joined contests
            if (isJoined) {
                if (effectiveRoomReleased && effectiveRoomId.isNotBlank() && effectiveRoomPass.isNotBlank()) {
                    RoomCredentialsPanel(
                        roomId = effectiveRoomId,
                        roomPassword = effectiveRoomPass
                    )
                } else {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "You're registered! Room ID & Password will unlock here when released by admin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            } else if (contest.statusEnum == ContestStatus.UPCOMING) {
                Button(
                    onClick = onJoinClick,
                    enabled = !isBusy && contest.spotsLeft > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("join_contest_button_${contest.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        disabledContainerColor = CharcoalElevated
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (contest.spotsLeft == 0) "SLOTS FULL" else "JOIN MATCH • ${formatRupees(contest.entryFee)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, CharcoalBorder)
                ) {
                    Text(
                        text = if (contest.statusEnum == ContestStatus.LIVE) "MATCH IN PROGRESS" else "MATCH COMPLETED",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ContestMetric(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor
        )
    }
}

@Composable
private fun RuleItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}
