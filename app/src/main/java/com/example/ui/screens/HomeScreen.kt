package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Contest
import com.example.data.model.ContestStatus
import com.example.data.model.GameMode
import com.example.data.model.JoinedContest
import com.example.data.model.UserNotification
import com.example.data.util.formatRupees
import com.example.ui.components.RoomCredentialsPanel
import com.example.ui.components.TopMiddleNotificationCard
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
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    contests: List<Contest>,
    joinedContests: List<JoinedContest>,
    notifications: List<UserNotification>,
    onMarkNotificationRead: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onSelectGameMode: (GameMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMyMatchesSheet by remember { mutableStateOf(false) }

    val activeTopNotification = remember(notifications) {
        notifications.firstOrNull { !it.read && it.hasRoomCredentials }
            ?: notifications.firstOrNull { !it.read }
            ?: notifications.firstOrNull()
    }

    val liveMatchesCount = contests.count { it.statusEnum == ContestStatus.LIVE }
    val upcomingCount = contests.count { it.statusEnum == ContestStatus.UPCOMING }
    val featuredContest = contests.firstOrNull { it.statusEnum == ContestStatus.UPCOMING }
        ?: contests.firstOrNull()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PitchBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top-Middle Notification Card directly beneath header
            if (activeTopNotification != null) {
                TopMiddleNotificationCard(
                    notification = activeTopNotification,
                    onMarkRead = onMarkNotificationRead,
                    onOpenNotifications = onOpenNotifications
                )
            }

            // Featured Tournament Hero Banner + My Matches Quick Drawer Trigger
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_hero_banner"),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.55f)),
                colors = CardDefaults.cardColors(containerColor = CharcoalCard)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_tournament),
                        contentDescription = "Featured Esports Tournament",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        PitchBlack.copy(alpha = 0.35f),
                                        PitchBlack.copy(alpha = 0.78f),
                                        PitchBlack.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (liveMatchesCount > 0) EmeraldContainer else CrimsonContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    1.dp,
                                    if (liveMatchesCount > 0) EmeraldLive else CrimsonPrimary
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (liveMatchesCount > 0) EmeraldBright else CrimsonBright)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (liveMatchesCount > 0) {
                                            "$liveMatchesCount LIVE NOW • $upcomingCount UPCOMING"
                                        } else {
                                            "$upcomingCount UPCOMING MATCHES"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (liveMatchesCount > 0) EmeraldBright else CrimsonBright
                                    )
                                }
                            }

                            Surface(
                                color = CharcoalCard.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, GoldAccent),
                                modifier = Modifier
                                    .clickable { showMyMatchesSheet = true }
                                    .testTag("my_matches_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SportsEsports,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "MY MATCHES (${joinedContests.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = featuredContest?.title ?: "LAST CHANCE CHAMPIONSHIP",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (featuredContest != null) {
                                    "${featuredContest.matchNumber} • ${featuredContest.mapName} • Prize Pool ${formatRupees(featuredContest.prizePool)}"
                                } else {
                                    "Pick an arena mode below to join upcoming custom rooms"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoldBright
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onSelectGameMode(featuredContest?.modeEnum ?: GameMode.BR_FULL_MAP)
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .height(38.dp)
                                        .testTag("hero_enter_arena_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("ENTER ARENA", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SELECT GAME MODE",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "6 competitive custom-room formats",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = CharcoalElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CharcoalBorder)
                ) {
                    Text(
                        text = "${contests.size} TOTAL LOBBIES",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 6 Game Mode Cards Grid (2 columns)
            val modes = GameMode.entries
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (rowIdx in modes.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val first = modes[rowIdx]
                        val second = modes.getOrNull(rowIdx + 1)
                        GameModeCard(
                            mode = first,
                            activeCount = contests.count {
                                it.modeEnum == first && it.statusEnum != ContestStatus.COMPLETED
                            },
                            onClick = { onSelectGameMode(first) },
                            modifier = Modifier.weight(1f)
                        )
                        if (second != null) {
                            GameModeCard(
                                mode = second,
                                activeCount = contests.count {
                                    it.modeEnum == second && it.statusEnum != ContestStatus.COMPLETED
                                },
                                onClick = { onSelectGameMode(second) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showMyMatchesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMyMatchesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CharcoalCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MY JOINED MATCHES",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Room ID & Password appear here as soon as released",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = { showMyMatchesSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                if (joinedContests.isEmpty()) {
                    Surface(
                        color = PitchBlack,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CharcoalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No Joined Contests Yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Select any game mode on Home and join an upcoming lobby.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(joinedContests, key = { it.contestId }) { joined ->
                            JoinedContestDrawerCard(joined)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameModeCard(
    mode: GameMode,
    activeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, accent) = remember(mode) {
        when (mode) {
            GameMode.BR_FULL_MAP -> Icons.Default.Stadium to CrimsonBright
            GameMode.CS_1V1_2V2 -> Icons.Default.Shield to GoldBright
            GameMode.BR_SURVIVAL -> Icons.Default.LocalFireDepartment to CrimsonBright
            GameMode.LW_1V1_2V2 -> Icons.Default.Bolt to EmeraldBright
            GameMode.BR_SURVIVAL_2 -> Icons.Default.MilitaryTech to GoldBright
            GameMode.CS_ONETAP -> Icons.Default.GpsFixed to CrimsonBright
        }
    }

    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag("game_mode_card_${mode.name.lowercase()}"),
        colors = CardDefaults.cardColors(containerColor = CharcoalCard),
        border = BorderStroke(1.dp, CharcoalBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.12f), CharcoalCard)
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(22.dp)
                    )
                }

                Surface(
                    color = PitchBlack,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, CharcoalBorder)
                ) {
                    Text(
                        text = mode.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activeCount == 1) "1 Active Lobby" else "$activeCount Active Lobbies",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeCount > 0) EmeraldBright else TextMuted
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open ${mode.title}",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun JoinedContestDrawerCard(joined: JoinedContest) {
    Surface(
        color = PitchBlack,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (joined.roomReleased) EmeraldLive.copy(alpha = 0.7f) else CharcoalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${joined.matchNumber} • ${joined.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "${joined.mapName} • ${joined.scheduleLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = when (joined.statusEnum) {
                        ContestStatus.LIVE -> EmeraldContainer
                        ContestStatus.UPCOMING -> GoldContainer
                        ContestStatus.COMPLETED -> CharcoalElevated
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = joined.statusEnum.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = when (joined.statusEnum) {
                            ContestStatus.LIVE -> EmeraldBright
                            ContestStatus.UPCOMING -> GoldBright
                            ContestStatus.COMPLETED -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (joined.roomReleased && !joined.roomId.isNullOrBlank() && !joined.roomPassword.isNullOrBlank()) {
                RoomCredentialsPanel(
                    roomId = joined.roomId,
                    roomPassword = joined.roomPassword,
                    compact = true
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Room ID & Password will be released 10 mins before match start.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
