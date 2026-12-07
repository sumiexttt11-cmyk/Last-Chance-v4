package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.DepositRequest
import com.example.data.model.RequestStatus
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.util.copyToClipboard
import com.example.data.util.decodeBase64ToImageBitmap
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
import kotlinx.coroutines.delay

@Composable
fun WalletScreen(
    userProfile: UserProfile?,
    transactions: List<WalletTransaction>,
    depositRequests: List<DepositRequest>,
    withdrawalRequests: List<WithdrawalRequest>,
    appSettings: AppSettings,
    isBusy: Boolean,
    onBack: (() -> Unit)? = null,
    onOpenRecharge: () -> Unit,
    onSubmitWithdrawal: (Double, String) -> Unit
) {
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val pendingDeposits = depositRequests.filter { it.statusEnum == RequestStatus.PENDING }
    val pendingWithdrawals = withdrawalRequests.filter { it.statusEnum == RequestStatus.PENDING }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .let { if (onBack != null) it.systemBarsPadding() else it },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (onBack != null) {
            Surface(
                color = ObsidianSurface,
                border = BorderStroke(1.dp, CharcoalBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Text("WALLET & LEDGER", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Total Balance Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldContainer.copy(alpha = 0.85f), CharcoalCard)
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("TOTAL WALLET BALANCE", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatRupees(userProfile?.totalBalance ?: 0.0),
                                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextPrimary
                                )
                            }
                            Surface(
                                color = PitchBlack.copy(alpha = 0.6f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = EmeraldBright,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .size(28.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = PitchBlack.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CharcoalBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("DEPOSIT BALANCE", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = formatRupees(userProfile?.depositBalance ?: 0.0),
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextPrimary
                                    )
                                    Text("For match entries", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = PitchBlack.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("WINNING BALANCE", style = MaterialTheme.typography.bodySmall, color = GoldBright)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = formatRupees(userProfile?.winningBalance ?: 0.0),
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = GoldBright
                                    )
                                    Text("Withdrawable via UPI", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenRecharge,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wallet_add_money_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldLive,
                                    contentColor = PitchBlack
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ADD MONEY", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { showWithdrawDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wallet_withdraw_button"),
                                border = BorderStroke(1.2.dp, GoldAccent),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WITHDRAW", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                            }
                        }
                    }
                }
            }

            // Pending Requests Section
            if (pendingDeposits.isNotEmpty() || pendingWithdrawals.isNotEmpty()) {
                item {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("PENDING REQUESTS", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            pendingDeposits.forEach { dep ->
                                Text(
                                    text = "• Deposit ${formatRupees(dep.amount)} (UTR: ${dep.utrNumber}) — Pending verification",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                            pendingWithdrawals.forEach { wd ->
                                Text(
                                    text = "• Withdraw ${formatRupees(wd.amount)} to ${wd.upiId} — Pending payout",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("TRANSACTION LEDGER", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }

            if (transactions.isEmpty()) {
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
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(34.dp))
                            Text("No transactions yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Deposits, match entry fees, and prize payouts appear here in real time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TransactionRowCard(tx)
                }
            }
        }
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            winningBalance = userProfile?.winningBalance ?: 0.0,
            minWithdraw = appSettings.minWithdraw,
            isBusy = isBusy,
            onDismiss = { showWithdrawDialog = false },
            onConfirm = { amount, upiId ->
                onSubmitWithdrawal(amount, upiId)
                showWithdrawDialog = false
            }
        )
    }
}

@Composable
private fun TransactionRowCard(tx: WalletTransaction) {
    val amountColor = if (tx.credit) EmeraldBright else CrimsonBright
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = if (tx.credit) EmeraldContainer else CrimsonContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (tx.credit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = amountColor,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(tx.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(
                        "${tx.typeEnum.label} • ${tx.balanceType} • ${formatTimestamp(tx.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (tx.credit) "+" else "-"}${formatRupees(tx.amount)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = amountColor
                )
                Text(
                    text = tx.statusEnum.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (tx.statusEnum) {
                        RequestStatus.PENDING -> GoldBright
                        RequestStatus.APPROVED, RequestStatus.COMPLETED -> EmeraldBright
                        RequestStatus.REJECTED -> CrimsonBright
                    }
                )
            }
        }
    }
}

@Composable
fun RechargeScreen(
    appSettings: AppSettings,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitDeposit: (amount: Double, utr: String) -> Unit
) {
    val context = LocalContext.current
    var amountInput by remember { mutableStateOf("100") }
    var utrInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var copiedUpi by remember { mutableStateOf(false) }

    val qrBitmap = remember(appSettings.qrCodeBase64) {
        decodeBase64ToImageBitmap(appSettings.qrCodeBase64)
    }

    LaunchedEffect(copiedUpi) {
        if (copiedUpi) {
            delay(2000L)
            copiedUpi = false
        }
    }

    val quickAmounts = listOf(50, 100, 200, 500, 1000)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldLive,
        unfocusedBorderColor = CharcoalBorder,
        focusedLabelColor = EmeraldBright,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = PitchBlack,
        unfocusedContainerColor = PitchBlack
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .systemBarsPadding()
            .imePadding(),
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("recharge_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text("RECHARGE WALLET", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        "Min ${formatRupees(appSettings.minDeposit)} • Max ${formatRupees(appSettings.maxDeposit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldAccent
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // UPI & QR Code Payment Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                border = BorderStroke(1.dp, CharcoalBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("SCAN QR OR PAY VIA UPI", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                    Text(
                        text = "Payee: ${appSettings.payeeName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(2.dp, GoldAccent, RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = "Merchant UPI QR Code",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            FallbackUpiQrVisual(upiId = appSettings.upiId)
                        }
                    }

                    // UPI ID Copy Row
                    Surface(
                        color = PitchBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("OFFICIAL UPI ID", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = appSettings.upiId,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = EmeraldBright
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(context, "UPI ID", appSettings.upiId)
                                    copiedUpi = true
                                },
                                border = BorderStroke(1.dp, EmeraldLive),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("copy_upi_button")
                            ) {
                                Icon(
                                    if (copiedUpi) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(if (copiedUpi) "Copied" else "Copy", color = EmeraldBright)
                            }
                        }
                    }
                }
            }

            // Amount & UTR Submission Form
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                border = BorderStroke(1.dp, CharcoalBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("SUBMIT UTR / TRANSACTION ID", style = MaterialTheme.typography.labelLarge, color = TextPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickAmounts.forEach { amt ->
                            val selected = amountInput == amt.toString()
                            Surface(
                                color = if (selected) CrimsonContainer else PitchBlack,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (selected) CrimsonPrimary else CharcoalBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { amountInput = amt.toString() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "₹$amt",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) CrimsonBright else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Deposit Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recharge_amount_input")
                    )

                    OutlinedTextField(
                        value = utrInput,
                        onValueChange = { utrInput = it.uppercase() },
                        label = { Text("12-Digit UTR / UPI Ref Number") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recharge_utr_input")
                    )

                    if (!localError.isNullOrBlank()) {
                        Text(localError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonBright)
                    }

                    Button(
                        onClick = {
                            val amt = amountInput.toDoubleOrNull() ?: 0.0
                            localError = when {
                                amt < appSettings.minDeposit || amt > appSettings.maxDeposit ->
                                    "Amount must be between ₹${appSettings.minDeposit.toInt()} and ₹${appSettings.maxDeposit.toInt()}."
                                utrInput.trim().length < 6 ->
                                    "Enter a valid UTR / Transaction ID (min 6 characters)."
                                else -> null
                            }
                            if (localError == null) {
                                onSubmitDeposit(amt, utrInput.trim())
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_deposit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldLive,
                            contentColor = PitchBlack
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PitchBlack, strokeWidth = 2.dp)
                        } else {
                            Text("SUBMIT DEPOSIT REQUEST", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FallbackUpiQrVisual(upiId: String) {
    // Deterministic crisp QR-matrix visual keyed on UPI ID when no custom QR bitmap is uploaded
    val seed = upiId.hashCode()
    Canvas(modifier = Modifier.fillMaxSize()) {
        val grid = 15
        val cell = size.width / grid
        fun drawFinder(col: Int, row: Int) {
            drawRect(Color.Black, Offset(col * cell, row * cell), Size(cell * 5, cell * 5))
            drawRect(Color.White, Offset((col + 1) * cell, (row + 1) * cell), Size(cell * 3, cell * 3))
            drawRect(Color.Black, Offset((col + 2) * cell, (row + 2) * cell), Size(cell, cell))
        }
        drawFinder(0, 0)
        drawFinder(grid - 5, 0)
        drawFinder(0, grid - 5)
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inFinder = (r < 6 && c < 6) || (r < 6 && c >= grid - 6) || (r >= grid - 6 && c < 6)
                if (!inFinder && ((r * 31 + c * 17 + seed) and 3) == 0) {
                    drawRect(Color.Black, Offset(c * cell, r * cell), Size(cell * 0.92f, cell * 0.92f))
                }
            }
        }
    }
}

@Composable
private fun WithdrawDialog(
    winningBalance: Double,
    minWithdraw: Double,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var upiText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldAccent,
        unfocusedBorderColor = CharcoalBorder,
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalCard,
        titleContentColor = TextPrimary,
        title = { Text("Withdraw Winning Balance", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = PitchBlack,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Withdrawable", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            formatRupees(winningBalance),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = GoldBright
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount (Min ₹${minWithdraw.toInt()})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_amount_input")
                )

                OutlinedTextField(
                    value = upiText,
                    onValueChange = { upiText = it },
                    label = { Text("Your UPI ID (e.g. player@okaxis)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("withdraw_upi_input")
                )

                if (!error.isNullOrBlank()) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = CrimsonBright)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    error = when {
                        amt < minWithdraw -> "Minimum withdrawal is ₹${minWithdraw.toInt()}."
                        amt > winningBalance -> "Amount exceeds your Winning Balance."
                        !upiText.contains("@") || upiText.trim().length < 5 -> "Enter a valid UPI ID."
                        else -> null
                    }
                    if (error == null) {
                        onConfirm(amt, upiText.trim())
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = PitchBlack),
                modifier = Modifier.testTag("confirm_withdraw_button")
            ) {
                Text("REQUEST PAYOUT", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
