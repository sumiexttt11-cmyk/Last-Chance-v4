package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.LeaderboardEntry
import com.example.data.model.NotificationType
import com.example.data.model.ReferralRecord
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.util.copyToClipboard
import com.example.data.util.formatRupees
import com.example.data.util.formatTimestamp
import com.example.data.util.openExternalUrl
import com.example.data.util.shareText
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
import kotlinx.coroutines.delay

@Composable
fun EarnScreen(
    userProfile: UserProfile?,
    referrals: List<ReferralRecord>,
    appSettings: AppSettings
) {
    val context = LocalContext.current
    var copiedCode by remember { mutableStateOf(false) }

    LaunchedEffect(copiedCode) {
        if (copiedCode) {
            delay(2000L)
            copiedCode = false
        }
    }

    val referralCode = userProfile?.referralCode.orEmpty()
    val totalReferred = referrals.size
    val totalReferralBonus = referrals.sumOf { it.rewardAmount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(GoldContainer.copy(alpha = 0.55f), CharcoalCard)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("REFER & EARN", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                            Text(
                                "Invite squadmates to Last Chance and earn ${formatRupees(appSettings.referralBonus)} bonus!",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright
                            )
                        }
                    }

                    Surface(
                        color = PitchBlack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CharcoalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("YOUR PERSONAL REFERRAL CODE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = referralCode.ifBlank { "GENERATING..." },
                                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = EmeraldBright
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (referralCode.isNotBlank()) {
                                            copyToClipboard(context, "Referral Code", referralCode)
                                            copiedCode = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("earn_copy_code_button"),
                                    border = BorderStroke(1.dp, EmeraldLive)
                                ) {
                                    Icon(
                                        if (copiedCode) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (copiedCode) "Copied!" else "Copy Code", color = EmeraldBright)
                                }

                                Button(
                                    onClick = {
                                        if (referralCode.isNotBlank()) {
                                            shareText(
                                                context,
                                                "Join Last Chance Esports",
                                                "Join me on Last Chance Esports custom rooms! Use my referral code $referralCode during sign-up for a ₹${appSettings.referralBonus.toInt()} welcome bonus."
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("earn_share_code_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = PitchBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CharcoalBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("SQUAD REFERRED", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = "$totalReferred Players",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextPrimary
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = PitchBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CharcoalBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("REFERRAL VALUE", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = formatRupees(totalReferralBonus),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = GoldBright
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("HOW IT WORKS", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = CharcoalCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CharcoalBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("1. Share your unique referral code with friends.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("2. They enter your code during First-Time Player Registration.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("3. They receive an instant Deposit Bonus and appear in your Referral Roster below.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        item {
            Text("YOUR REFERRALS ($totalReferred)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        if (referrals.isEmpty()) {
            item {
                Surface(
                    color = CharcoalCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No referrals yet. Share your code above to start building your squad network!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(referrals, key = { it.id }) { rec ->
                Surface(
                    color = CharcoalCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(rec.referredUsername, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(formatTimestamp(rec.createdAt), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Text(
                            text = formatRupees(rec.rewardAmount),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = EmeraldBright
                        )
                    }
                }
            }
        }
    }
}

private enum class LeaderboardSort(val label: String) {
    EARNINGS("Earnings"),
    KILLS("Kills"),
    MATCHES("Matches")
}

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    currentUserId: String
) {
    var sortBy by remember { mutableStateOf(LeaderboardSort.EARNINGS) }

    val sorted = remember(entries, sortBy) {
        when (sortBy) {
            LeaderboardSort.EARNINGS -> entries.sortedWith(
                compareByDescending<LeaderboardEntry> { it.totalEarnings }.thenByDescending { it.totalKills }
            )
            LeaderboardSort.KILLS -> entries.sortedWith(
                compareByDescending<LeaderboardEntry> { it.totalKills }.thenByDescending { it.totalEarnings }
            )
            LeaderboardSort.MATCHES -> entries.sortedWith(
                compareByDescending<LeaderboardEntry> { it.matchesPlayed }.thenByDescending { it.totalEarnings }
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ARENA LEADERBOARD", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LeaderboardSort.entries.forEach { option ->
                        FilterChip(
                            selected = sortBy == option,
                            onClick = { sortBy = option },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = TextPrimary,
                                containerColor = CharcoalCard,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        if (sorted.isEmpty()) {
            item {
                Surface(
                    color = CharcoalCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(36.dp))
                        Text("Rankings Updating", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "Play matches and score eliminations to claim top spots on the Last Chance leaderboard.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sorted, key = { _, e -> e.userId }) { index, entry ->
                val rank = index + 1
                val isSelf = entry.userId == currentUserId
                val rankColor = when (rank) {
                    1 -> GoldBright
                    2 -> Color(0xFFE2E8F0)
                    3 -> Color(0xFFCD7F32)
                    else -> TextSecondary
                }

                Surface(
                    color = if (isSelf) CharcoalElevated else CharcoalCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            rank == 1 -> GoldAccent
                            isSelf -> EmeraldLive
                            else -> CharcoalBorder
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = PitchBlack,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, rankColor.copy(alpha = 0.7f)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "#$rank",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = rankColor
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isSelf) "${entry.ign} (You)" else entry.ign,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "@${entry.username} • ${entry.matchesPlayed} Matches • ${entry.totalKills} Kills",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Text(
                            text = formatRupees(entry.totalEarnings),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GoldBright
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<UserNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, CharcoalBorder.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text("NOTIFICATIONS", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }

                if (notifications.any { !it.read }) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("notifications_mark_all_read")
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark all read", color = EmeraldBright)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = TextMuted, modifier = Modifier.size(44.dp))
                    Text("All Caught Up", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Room releases, wallet credits, and match alerts appear here.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    val isRoom = notif.typeEnum == NotificationType.ROOM_RELEASE && notif.hasRoomCredentials
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isRoom -> EmeraldLive.copy(alpha = 0.7f)
                                !notif.read -> CrimsonPrimary
                                else -> CharcoalBorder
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (!notif.read && notif.id.isNotBlank()) onMarkRead(notif.id)
                            }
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
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (isRoom) Icons.Default.VpnKey else Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = if (isRoom) EmeraldBright else GoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                }
                                if (!notif.read) {
                                    Surface(color = CrimsonContainer, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "NEW",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrimsonBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(notif.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            if (isRoom) {
                                RoomCredentialsPanel(
                                    roomId = notif.roomId.orEmpty(),
                                    roomPassword = notif.roomPassword.orEmpty(),
                                    compact = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuProfileScreen(
    userProfile: UserProfile?,
    appSettings: AppSettings,
    isAdmin: Boolean,
    isBusy: Boolean,
    onUpdateProfile: (
        firstName: String,
        lastName: String,
        username: String,
        mobile: String,
        ign: String,
        inGameUid: String
    ) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenRecharge: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminConsole: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .widthIn(max = 840.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Player Profile Hero Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalCard),
            border = BorderStroke(1.dp, CharcoalBorder),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            color = CrimsonContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, CrimsonPrimary),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(30.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = userProfile?.ign ?: "Player",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${userProfile?.fullName.orEmpty()} (@${userProfile?.username.orEmpty()})",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "UID: ${userProfile?.inGameUid.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        border = BorderStroke(1.dp, CharcoalBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("profile_edit_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Edit", color = TextPrimary)
                    }
                }

                HorizontalDivider(color = CharcoalBorder)

                // Lifetime Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        label = "MATCHES",
                        value = (userProfile?.matchesPlayed ?: 0).toString(),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        label = "TOTAL KILLS",
                        value = (userProfile?.totalKills ?: 0).toString(),
                        color = CrimsonBright,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        label = "EARNINGS",
                        value = formatRupees(userProfile?.totalEarnings ?: 0.0),
                        color = GoldBright,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Navigation Links
        Text("QUICK ACCESS", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Surface(
            color = CharcoalCard,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CharcoalBorder)
        ) {
            Column {
                MenuActionRow(Icons.Default.AccountBalanceWallet, "My Wallet", "Balances & ledger", EmeraldBright, onOpenWallet, "menu_wallet_link")
                HorizontalDivider(color = CharcoalBorder)
                MenuActionRow(Icons.Default.AddCard, "Add Money / Recharge", "UPI & QR deposit", GoldBright, onOpenRecharge, "menu_recharge_link")
                HorizontalDivider(color = CharcoalBorder)
                MenuActionRow(Icons.Default.Notifications, "Notifications", "Room releases & alerts", CrimsonBright, onOpenNotifications, "menu_notifications_link")
                if (isAdmin) {
                    HorizontalDivider(color = CharcoalBorder)
                    MenuActionRow(Icons.Default.AdminPanelSettings, "Admin Console", "Manage matches, rooms & payouts", GoldBright, onOpenAdminConsole, "menu_admin_console_link")
                }
            }
        }

        // Support Links
        Text("PLAYER SUPPORT", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { openExternalUrl(context, appSettings.whatsappUrl) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("support_whatsapp_button"),
                border = BorderStroke(1.dp, EmeraldLive),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("WhatsApp", color = EmeraldBright)
            }
            OutlinedButton(
                onClick = { openExternalUrl(context, appSettings.telegramUrl) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("support_telegram_button"),
                border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Telegram", color = Color(0xFF38BDF8))
            }
        }

        // Sign Out
        Button(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("profile_signout_button"),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer, contentColor = CrimsonBright),
            border = BorderStroke(1.dp, CrimsonPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("SIGN OUT", style = MaterialTheme.typography.labelLarge)
        }
    }

    if (showEditDialog && userProfile != null) {
        EditProfileDialog(
            profile = userProfile,
            isBusy = isBusy,
            onDismiss = { showEditDialog = false },
            onSave = { f, l, u, m, ign, uid ->
                onUpdateProfile(f, l, u, m, ign, uid)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PitchBlack,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CharcoalBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = tint.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(8.dp).size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var first by remember { mutableStateOf(profile.firstName) }
    var last by remember { mutableStateOf(profile.lastName) }
    var username by remember { mutableStateOf(profile.username) }
    var mobile by remember { mutableStateOf(profile.mobileNumber) }
    var ign by remember { mutableStateOf(profile.ign) }
    var inGameUid by remember { mutableStateOf(profile.inGameUid) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonPrimary,
        unfocusedBorderColor = CharcoalBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = CrimsonBright,
        unfocusedLabelColor = TextSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalCard,
        titleContentColor = TextPrimary,
        title = { Text("Edit Player Profile", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("First Name") }, colors = colors, singleLine = true)
                OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Last Name") }, colors = colors, singleLine = true)
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, colors = colors, singleLine = true)
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile") }, colors = colors, singleLine = true)
                OutlinedTextField(value = ign, onValueChange = { ign = it }, label = { Text("IGN") }, colors = colors, singleLine = true)
                OutlinedTextField(value = inGameUid, onValueChange = { inGameUid = it }, label = { Text("In-Game UID") }, colors = colors, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(first, last, username, mobile, ign, inGameUid) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
