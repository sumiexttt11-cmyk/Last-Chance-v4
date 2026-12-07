package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppSettings
import com.example.data.model.Contest
import com.example.data.model.ContestEntry
import com.example.data.model.ContestStatus
import com.example.data.model.DepositRequest
import com.example.data.model.GameMode
import com.example.data.model.RequestStatus
import com.example.data.model.WithdrawalRequest
import com.example.data.util.AdminLockState
import com.example.data.util.UiState
import com.example.data.util.decodeBase64ToImageBitmap
import com.example.data.util.encodeQrUriToBase64
import com.example.data.util.formatRupees
import com.example.data.util.formatTimestamp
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
import com.example.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.delay

@Composable
fun AdminConsoleScreen(
    isAdmin: Boolean,
    contests: List<Contest>,
    appSettings: AppSettings,
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack)
                .systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Security, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(44.dp))
                Text("ACCESS RESTRICTED", style = MaterialTheme.typography.headlineSmall, color = CrimsonBright)
                Text("This console is restricted to the designated admin account.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    val lockState by adminViewModel.adminLockState.collectAsStateWithLifecycle()
    val isUnlocked by adminViewModel.isUnlocked.collectAsStateWithLifecycle()
    val passcodeError by adminViewModel.passcodeError.collectAsStateWithLifecycle()
    val adminBanner by adminViewModel.adminBanner.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
    val depositsState by adminViewModel.allDepositRequests.collectAsStateWithLifecycle()
    val withdrawalsState by adminViewModel.allWithdrawalRequests.collectAsStateWithLifecycle()
    val selectedEntriesState by adminViewModel.selectedContestEntries.collectAsStateWithLifecycle()

    LaunchedEffect(adminBanner) {
        if (adminBanner != null) {
            delay(3500L)
            adminViewModel.clearBanner()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .systemBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text("ADMIN CONSOLE", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        Text("Last Chance Operations", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                if (isUnlocked) {
                    IconButton(
                        onClick = { adminViewModel.lockConsole() },
                        modifier = Modifier.testTag("admin_lock_button")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock Console", tint = CrimsonBright)
                    }
                }
            }
        }

        if (adminBanner != null) {
            Surface(
                color = if (adminBanner!!.isSuccess) EmeraldContainer else CrimsonContainer,
                border = BorderStroke(1.dp, if (adminBanner!!.isSuccess) EmeraldLive else CrimsonPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = adminBanner!!.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (adminBanner!!.isSuccess) EmeraldBright else CrimsonBright,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (!isUnlocked) {
            AdminPasscodeGate(
                lockState = lockState,
                errorMessage = passcodeError,
                onCreatePasscode = { p, c -> adminViewModel.createPasscode(p, c) },
                onUnlock = { p -> adminViewModel.unlockWithPasscode(p) }
            )
        } else {
            var activeTab by remember { mutableIntStateOf(0) }
            val tabs = listOf("Contests", "Deposits", "Withdrawals", "Settings")

            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = ObsidianSurface,
                contentColor = GoldBright,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = GoldAccent,
                        height = 3.dp
                    )
                }
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        modifier = Modifier.testTag("admin_tab_${label.lowercase()}"),
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeTab == idx) GoldBright else TextSecondary
                            )
                        }
                    )
                }
            }

            when (activeTab) {
                0 -> AdminContestsTab(
                    contests = contests,
                    entriesState = selectedEntriesState,
                    isBusy = isBusy,
                    onPublishStarters = { adminViewModel.publishStarterContests() },
                    onUpsertContest = { c, done -> adminViewModel.upsertContest(c, done) },
                    onDeleteContest = { id -> adminViewModel.deleteContest(id) },
                    onReleaseRoom = { c, id, pass, live, done ->
                        adminViewModel.releaseRoomCredentials(c, id, pass, live, done)
                    },
                    onSelectContestForEntries = { adminViewModel.selectContestForEntries(it) },
                    onAwardResults = { c, e, kills, prize, done ->
                        adminViewModel.awardMatchResults(c, e, kills, prize, done)
                    }
                )
                1 -> AdminDepositsTab(
                    depositsState = depositsState,
                    isBusy = isBusy,
                    onProcess = { req, approve, note -> adminViewModel.processDepositRequest(req, approve, note) }
                )
                2 -> AdminWithdrawalsTab(
                    withdrawalsState = withdrawalsState,
                    isBusy = isBusy,
                    onProcess = { req, approve, note -> adminViewModel.processWithdrawalRequest(req, approve, note) }
                )
                3 -> AdminSettingsTab(
                    currentSettings = appSettings,
                    isBusy = isBusy,
                    onSave = { adminViewModel.updateAppSettings(it) }
                )
            }
        }
    }
}

@Composable
private fun AdminPasscodeGate(
    lockState: AdminLockState,
    errorMessage: String?,
    onCreatePasscode: (String, String) -> Unit,
    onUnlock: (String) -> Unit
) {
    var passcode by remember { mutableStateOf("") }
    var confirmPasscode by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(lockState.lockoutUntilMillis) {
        while (lockState.lockoutUntilMillis > System.currentTimeMillis()) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
        nowMillis = System.currentTimeMillis()
    }

    val remainingSec = lockState.remainingLockoutSeconds(nowMillis)
    val isLockedOut = remainingSec > 0L

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldAccent,
        unfocusedBorderColor = CharcoalBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = TextSecondary
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalCard),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = GoldBright, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (lockState.hasPasscode) "UNLOCK ADMIN CONSOLE" else "CREATE ADMIN PASSCODE",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }

                Text(
                    text = if (lockState.hasPasscode) {
                        "Enter your device-local admin passcode to unlock match, room, and financial controls."
                    } else {
                        "First-time setup: Create a strong passcode (8+ chars with uppercase, lowercase, number, and symbol)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = passcode,
                    onValueChange = { passcode = it },
                    label = { Text("Admin Passcode") },
                    singleLine = true,
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle passcode visibility",
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_passcode_input")
                )

                if (!lockState.hasPasscode) {
                    OutlinedTextField(
                        value = confirmPasscode,
                        onValueChange = { confirmPasscode = it },
                        label = { Text("Confirm Passcode") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_passcode_confirm_input")
                    )
                }

                if (isLockedOut) {
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonPrimary)
                    ) {
                        Text(
                            text = "Lockout active. Retry in ${remainingSec}s.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = CrimsonBright)
                }

                Button(
                    onClick = {
                        if (lockState.hasPasscode) {
                            onUnlock(passcode)
                        } else {
                            onCreatePasscode(passcode, confirmPasscode)
                        }
                    },
                    enabled = !isLockedOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_passcode_submit"),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PitchBlack),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (lockState.hasPasscode) "UNLOCK CONSOLE" else "SAVE & UNLOCK",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminContestsTab(
    contests: List<Contest>,
    entriesState: UiState<List<ContestEntry>>,
    isBusy: Boolean,
    onPublishStarters: () -> Unit,
    onUpsertContest: (Contest, () -> Unit) -> Unit,
    onDeleteContest: (String) -> Unit,
    onReleaseRoom: (Contest, String, String, Boolean, () -> Unit) -> Unit,
    onSelectContestForEntries: (String?) -> Unit,
    onAwardResults: (Contest, ContestEntry, Int, Double, () -> Unit) -> Unit
) {
    var editingContest by remember { mutableStateOf<Contest?>(null) }
    var releaseTarget by remember { mutableStateOf<Contest?>(null) }
    var resultsTarget by remember { mutableStateOf<Contest?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { editingContest = Contest() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_create_contest_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CREATE MATCH")
                }

                OutlinedButton(
                    onClick = onPublishStarters,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_publish_starters_button"),
                    border = BorderStroke(1.dp, GoldAccent),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("STARTER PACK", color = GoldBright)
                }
            }
        }

        items(contests, key = { it.id }) { contest ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                border = BorderStroke(1.dp, CharcoalBorder),
                shape = RoundedCornerShape(14.dp)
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
                            Text("${contest.matchNumber} • ${contest.title}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                "${contest.modeEnum.title} • ${contest.mapName} • ${contest.joinedSpots}/${contest.maxSpots} Joined",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = PitchBlack,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CharcoalBorder)
                        ) {
                            Text(
                                text = contest.statusEnum.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { releaseTarget = contest },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = PitchBlack),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("admin_release_room_${contest.id}")
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (contest.roomReleased) "Update Room" else "Release Room", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                onSelectContestForEntries(contest.id)
                                resultsTarget = contest
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Award Prizes", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                        }

                        IconButton(
                            onClick = { editingContest = contest },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Contest", tint = TextPrimary, modifier = Modifier.size(18.dp))
                        }

                        IconButton(
                            onClick = { onDeleteContest(contest.id) },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Contest", tint = CrimsonBright, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (editingContest != null) {
        ContestEditorDialog(
            initial = editingContest!!,
            isBusy = isBusy,
            onDismiss = { editingContest = null },
            onSave = { updated ->
                onUpsertContest(updated) { editingContest = null }
            }
        )
    }

    if (releaseTarget != null) {
        ReleaseRoomDialog(
            contest = releaseTarget!!,
            isBusy = isBusy,
            onDismiss = { releaseTarget = null },
            onRelease = { roomId, pass, markLive ->
                onReleaseRoom(releaseTarget!!, roomId, pass, markLive) {
                    releaseTarget = null
                }
            }
        )
    }

    if (resultsTarget != null) {
        AwardResultsDialog(
            contest = resultsTarget!!,
            entriesState = entriesState,
            isBusy = isBusy,
            onDismiss = {
                onSelectContestForEntries(null)
                resultsTarget = null
            },
            onAward = { entry, kills, prize ->
                onAwardResults(resultsTarget!!, entry, kills, prize) {}
            }
        )
    }
}

@Composable
private fun ContestEditorDialog(
    initial: Contest,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (Contest) -> Unit
) {
    var matchNumber by remember { mutableStateOf(initial.matchNumber.ifBlank { "#LC-${(200..999).random()}" }) }
    var title by remember { mutableStateOf(initial.title) }
    var gameMode by remember { mutableStateOf(initial.modeEnum) }
    var mapName by remember { mutableStateOf(initial.mapName) }
    var teamType by remember { mutableStateOf(initial.teamType) }
    var schedule by remember { mutableStateOf(initial.scheduleLabel.ifBlank { "Tonight • 9:00 PM IST" }) }
    var entryFee by remember { mutableStateOf(initial.entryFee.toInt().toString()) }
    var prizePool by remember { mutableStateOf(initial.prizePool.toInt().toString()) }
    var perKill by remember { mutableStateOf(initial.perKill.toInt().toString()) }
    var maxSpots by remember { mutableStateOf(initial.maxSpots.toString()) }
    var status by remember { mutableStateOf(initial.statusEnum) }
    var minLevel by remember { mutableStateOf(initial.minLevel.toString()) }
    var bannedGuns by remember { mutableStateOf(initial.bannedGuns) }
    var bannedChars by remember { mutableStateOf(initial.bannedCharacters) }
    var recordingReq by remember { mutableStateOf(initial.recordingRequired) }
    var antiTeaming by remember { mutableStateOf(initial.antiTeamingRule) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldAccent,
        unfocusedBorderColor = CharcoalBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = TextSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalCard,
        titleContentColor = TextPrimary,
        title = { Text(if (initial.id.isBlank()) "Create Tournament" else "Edit Tournament") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Game Mode", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        FilterChip(
                            selected = gameMode == mode,
                            onClick = {
                                gameMode = mode
                                if (initial.id.isBlank()) {
                                    teamType = mode.defaultTeamType
                                    maxSpots = mode.defaultMaxSpots.toString()
                                }
                            },
                            label = { Text(mode.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                Text("Status", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContestStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label) }
                        )
                    }
                }

                OutlinedTextField(value = matchNumber, onValueChange = { matchNumber = it }, label = { Text("Match #") }, colors = colors, singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Match Title") }, colors = colors, singleLine = true)
                OutlinedTextField(value = mapName, onValueChange = { mapName = it }, label = { Text("Map") }, colors = colors, singleLine = true)
                OutlinedTextField(value = teamType, onValueChange = { teamType = it }, label = { Text("Team Type") }, colors = colors, singleLine = true)
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Date / Time") }, colors = colors, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Entry ₹") },
                        colors = colors,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Prize ₹") },
                        colors = colors,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = perKill,
                        onValueChange = { perKill = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Per Kill ₹") },
                        colors = colors,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = maxSpots,
                        onValueChange = { maxSpots = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Max Spots") },
                        colors = colors,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = minLevel,
                    onValueChange = { minLevel = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Min Level") },
                    colors = colors,
                    singleLine = true
                )
                OutlinedTextField(value = bannedGuns, onValueChange = { bannedGuns = it }, label = { Text("Banned Guns") }, colors = colors)
                OutlinedTextField(value = bannedChars, onValueChange = { bannedChars = it }, label = { Text("Banned Characters") }, colors = colors)
                OutlinedTextField(value = antiTeaming, onValueChange = { antiTeaming = it }, label = { Text("Anti-Teaming Rule") }, colors = colors)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = recordingReq,
                        onCheckedChange = { recordingReq = it },
                        colors = CheckboxDefaults.colors(checkedColor = CrimsonPrimary)
                    )
                    Text("Require Screen Recording", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            matchNumber = matchNumber,
                            title = title,
                            gameMode = gameMode.name,
                            mapName = mapName,
                            teamType = teamType,
                            scheduleLabel = schedule,
                            entryFee = entryFee.toDoubleOrNull() ?: 0.0,
                            prizePool = prizePool.toDoubleOrNull() ?: 0.0,
                            perKill = perKill.toDoubleOrNull() ?: 0.0,
                            maxSpots = (maxSpots.toIntOrNull() ?: 48).coerceIn(2, 100),
                            status = status.name,
                            minLevel = (minLevel.toIntOrNull() ?: 30).coerceIn(1, 200),
                            bannedGuns = bannedGuns,
                            bannedCharacters = bannedChars,
                            recordingRequired = recordingReq,
                            antiTeamingRule = antiTeaming
                        )
                    )
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("SAVE MATCH")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun ReleaseRoomDialog(
    contest: Contest,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onRelease: (roomId: String, password: String, markLive: Boolean) -> Unit
) {
    var roomId by remember { mutableStateOf(contest.roomId.orEmpty()) }
    var password by remember { mutableStateOf(contest.roomPassword.orEmpty()) }
    var markLive by remember { mutableStateOf(true) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldLive,
        unfocusedBorderColor = CharcoalBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = EmeraldBright,
        unfocusedLabelColor = TextSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalCard,
        titleContentColor = TextPrimary,
        title = { Text("Release Room Credentials") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Releases credentials to ${contest.joinedSpots} joined player(s) with instant notification.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Room ID") },
                    colors = colors,
                    singleLine = true,
                    modifier = Modifier.testTag("admin_room_id_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Room Password") },
                    colors = colors,
                    singleLine = true,
                    modifier = Modifier.testTag("admin_room_pass_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mark Match Status LIVE", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Switch(checked = markLive, onCheckedChange = { markLive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onRelease(roomId, password, markLive) },
                enabled = !isBusy && roomId.isNotBlank() && password.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = PitchBlack),
                modifier = Modifier.testTag("admin_confirm_release_room")
            ) {
                Text("RELEASE & NOTIFY", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AwardResultsDialog(
    contest: Contest,
    entriesState: UiState<List<ContestEntry>>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onAward: (ContestEntry, Int, Double) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalCard,
        titleContentColor = TextPrimary,
        title = { Text("Award Kills & Winnings") },
        text = {
            when (entriesState) {
                is UiState.Loading -> Text("Loading participants...", color = TextSecondary)
                is UiState.Error -> Text(entriesState.message, color = CrimsonBright)
                is UiState.Success -> {
                    val list = entriesState.data
                    if (list.isEmpty()) {
                        Text("No players have joined this contest yet.", color = TextSecondary)
                    } else {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            list.forEach { entry ->
                                var killsText by remember(entry.userId, entry.kills) { mutableStateOf(entry.kills.toString()) }
                                var prizeText by remember(entry.userId, entry.winningsAwarded) {
                                    mutableStateOf(entry.winningsAwarded.toInt().toString())
                                }
                                Surface(
                                    color = PitchBlack,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CharcoalBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("${entry.ign} (@${entry.username})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("UID: ${entry.inGameUid}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedTextField(
                                                value = killsText,
                                                onValueChange = { killsText = it.filter { c -> c.isDigit() } },
                                                label = { Text("Kills") },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true
                                            )
                                            OutlinedTextField(
                                                value = prizeText,
                                                onValueChange = { prizeText = it.filter { c -> c.isDigit() } },
                                                label = { Text("Prize ₹") },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                onAward(
                                                    entry,
                                                    killsText.toIntOrNull() ?: 0,
                                                    prizeText.toDoubleOrNull() ?: 0.0
                                                )
                                            },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PitchBlack),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("CREDIT PLAYER", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextPrimary) }
        }
    )
}

@Composable
private fun AdminDepositsTab(
    depositsState: UiState<List<DepositRequest>>,
    isBusy: Boolean,
    onProcess: (DepositRequest, Boolean, String) -> Unit
) {
    when (depositsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Loading deposits...", color = TextSecondary) }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(16.dp), Alignment.Center) { Text(depositsState.message, color = CrimsonBright) }
        is UiState.Success -> {
            val list = depositsState.data
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text("No deposit requests yet.", color = TextSecondary) }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.id }) { req ->
                        Surface(
                            color = CharcoalCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (req.statusEnum == RequestStatus.PENDING) GoldAccent else CharcoalBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("${req.ign} (@${req.username})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            "UTR: ${req.utrNumber}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = GoldBright
                                        )
                                        Text(formatTimestamp(req.createdAt), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            formatRupees(req.amount),
                                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = EmeraldBright
                                        )
                                        Text(
                                            req.statusEnum.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (req.statusEnum) {
                                                RequestStatus.PENDING -> GoldBright
                                                RequestStatus.APPROVED, RequestStatus.COMPLETED -> EmeraldBright
                                                RequestStatus.REJECTED -> CrimsonBright
                                            }
                                        )
                                    }
                                }

                                if (req.statusEnum == RequestStatus.PENDING) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onProcess(req, true, "Verified by Admin") },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = PitchBlack),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("APPROVE", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onProcess(req, false, "UTR not matched") },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, CrimsonPrimary),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("REJECT", color = CrimsonBright)
                                        }
                                    }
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
private fun AdminWithdrawalsTab(
    withdrawalsState: UiState<List<WithdrawalRequest>>,
    isBusy: Boolean,
    onProcess: (WithdrawalRequest, Boolean, String) -> Unit
) {
    when (withdrawalsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Loading withdrawals...", color = TextSecondary) }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(16.dp), Alignment.Center) { Text(withdrawalsState.message, color = CrimsonBright) }
        is UiState.Success -> {
            val list = withdrawalsState.data
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text("No withdrawal requests yet.", color = TextSecondary) }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.id }) { req ->
                        Surface(
                            color = CharcoalCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (req.statusEnum == RequestStatus.PENDING) GoldAccent else CharcoalBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("${req.ign} (@${req.username})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            "UPI: ${req.upiId}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = GoldBright
                                        )
                                        Text(formatTimestamp(req.createdAt), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            formatRupees(req.amount),
                                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = GoldBright
                                        )
                                        Text(
                                            req.statusEnum.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (req.statusEnum) {
                                                RequestStatus.PENDING -> GoldBright
                                                RequestStatus.APPROVED, RequestStatus.COMPLETED -> EmeraldBright
                                                RequestStatus.REJECTED -> CrimsonBright
                                            }
                                        )
                                    }
                                }

                                if (req.statusEnum == RequestStatus.PENDING) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onProcess(req, true, "UPI Payout Sent") },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = PitchBlack),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("MARK PAID", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onProcess(req, false, "Invalid UPI / Rejected") },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, CrimsonPrimary),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("REJECT & REFUND", color = CrimsonBright)
                                        }
                                    }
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
private fun AdminSettingsTab(
    currentSettings: AppSettings,
    isBusy: Boolean,
    onSave: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    var upiId by remember(currentSettings.upiId) { mutableStateOf(currentSettings.upiId) }
    var payeeName by remember(currentSettings.payeeName) { mutableStateOf(currentSettings.payeeName) }
    var qrBase64 by remember(currentSettings.qrCodeBase64) { mutableStateOf(currentSettings.qrCodeBase64) }
    var minDeposit by remember(currentSettings.minDeposit) { mutableStateOf(currentSettings.minDeposit.toInt().toString()) }
    var maxDeposit by remember(currentSettings.maxDeposit) { mutableStateOf(currentSettings.maxDeposit.toInt().toString()) }
    var minWithdraw by remember(currentSettings.minWithdraw) { mutableStateOf(currentSettings.minWithdraw.toInt().toString()) }
    var referralBonus by remember(currentSettings.referralBonus) { mutableStateOf(currentSettings.referralBonus.toInt().toString()) }
    var whatsappUrl by remember(currentSettings.whatsappUrl) { mutableStateOf(currentSettings.whatsappUrl) }
    var telegramUrl by remember(currentSettings.telegramUrl) { mutableStateOf(currentSettings.telegramUrl) }

    val qrBitmap = remember(qrBase64) { decodeBase64ToImageBitmap(qrBase64) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodeQrUriToBase64(context, uri)?.let { encoded ->
                qrBase64 = encoded
            }
        }
    }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldAccent,
        unfocusedBorderColor = CharcoalBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = TextSecondary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PAYMENT & QR SETTINGS", style = MaterialTheme.typography.headlineSmall, color = GoldBright)

        OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID") }, colors = colors, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = payeeName, onValueChange = { payeeName = it }, label = { Text("Payee Name") }, colors = colors, singleLine = true, modifier = Modifier.fillMaxWidth())

        // QR Code Upload using zero-permission Photo Picker
        Surface(
            color = CharcoalCard,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CharcoalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (qrBitmap != null) Color.White else PitchBlack)
                        .border(1.dp, CharcoalBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(bitmap = qrBitmap, contentDescription = "QR Preview", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } else {
                        Icon(Icons.Default.Image, contentDescription = null, tint = TextMuted)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("UPI QR Code Image", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            border = BorderStroke(1.dp, GoldAccent)
                        ) {
                            Text("Upload QR", color = GoldBright)
                        }
                        if (!qrBase64.isNullOrBlank()) {
                            TextButton(onClick = { qrBase64 = null }) {
                                Text("Clear", color = CrimsonBright)
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = minDeposit,
                onValueChange = { minDeposit = it.filter { c -> c.isDigit() } },
                label = { Text("Min Deposit ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = colors,
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = maxDeposit,
                onValueChange = { maxDeposit = it.filter { c -> c.isDigit() } },
                label = { Text("Max Deposit ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = colors,
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = minWithdraw,
                onValueChange = { minWithdraw = it.filter { c -> c.isDigit() } },
                label = { Text("Min Withdraw ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = colors,
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = referralBonus,
                onValueChange = { referralBonus = it.filter { c -> c.isDigit() } },
                label = { Text("Referral Bonus ₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = colors,
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Text("SUPPORT LINKS", style = MaterialTheme.typography.headlineSmall, color = GoldBright)
        OutlinedTextField(value = whatsappUrl, onValueChange = { whatsappUrl = it }, label = { Text("WhatsApp Support URL") }, colors = colors, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = telegramUrl, onValueChange = { telegramUrl = it }, label = { Text("Telegram Support URL") }, colors = colors, singleLine = true, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                onSave(
                    AppSettings(
                        upiId = upiId,
                        payeeName = payeeName,
                        qrCodeBase64 = qrBase64,
                        minDeposit = minDeposit.toDoubleOrNull() ?: 20.0,
                        maxDeposit = maxDeposit.toDoubleOrNull() ?: 10000.0,
                        minWithdraw = minWithdraw.toDoubleOrNull() ?: 50.0,
                        whatsappUrl = whatsappUrl,
                        telegramUrl = telegramUrl,
                        referralBonus = referralBonus.toDoubleOrNull() ?: 10.0
                    )
                )
            },
            enabled = !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("admin_save_settings_button"),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = PitchBlack),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE SETTINGS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}
