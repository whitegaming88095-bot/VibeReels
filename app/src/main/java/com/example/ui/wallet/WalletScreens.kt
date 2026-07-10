package com.example.ui.wallet

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.WalletTransaction
import com.example.utils.AntiCheat
import com.example.utils.Cryptography
import com.example.viewmodel.ReelViewModel
import kotlinx.coroutines.launch

@Composable
fun WalletView(
    viewModel: ReelViewModel,
    modifier: Modifier = Modifier
) {
    val coinBalance by viewModel.coinBalance.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var withdrawalCoins by remember { mutableStateOf("") }
    var bankAccountDetails by remember { mutableStateOf("") }
    var accountName by remember { mutableStateOf("") }
    var withdrawError by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF09090B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Header
            Text(
                text = "ShortPlay Wallet",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Earn coins by watching shorts, and withdraw real cash.",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main Balance Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFF0050), Color(0xFF00F2EA))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COIN BALANCE",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = "Coin Icon",
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = coinBalance.toString(),
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Estimated cash value (10 coins = 1 INR)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ESTIMATED VALUE (INR)",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${String.format("%.2f", coinBalance / 10.0)} INR",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            withdrawError = ""
                            withdrawalCoins = ""
                            bankAccountDetails = ""
                            accountName = ""
                            showWithdrawDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("withdraw_trigger_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Withdraw Cash Out", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Scrollable Content: Tasks + Shop + Ledger
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Task 1: Daily earning tasks
                item {
                    Text(
                        text = "Daily Earning Quests",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuestItem(
                            title = "Daily Check-In",
                            rewardText = "+10 Coins",
                            icon = Icons.Filled.CardGiftcard,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (!AntiCheat.verifyClickSpeed()) {
                                    android.widget.Toast.makeText(context, "Anti-Cheat: Please wait a moment!", android.widget.Toast.LENGTH_SHORT).show()
                                    return@QuestItem
                                }
                                viewModel.earnDailyCoins("Daily Check-In", 10)
                                android.widget.Toast.makeText(context, "Daily sign-in reward claimed! 🎉", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                        QuestItem(
                            title = "Watch Ad Loop",
                            rewardText = "+5 Coins",
                            icon = Icons.Filled.Tv,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (!AntiCheat.verifyClickSpeed()) return@QuestItem
                                viewModel.earnDailyCoins("Watch Video Reward", 5)
                                android.widget.Toast.makeText(context, "Video loop reward credited! 🎬", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                // Shop purchase packages
                item {
                    Text(
                        text = "Coin Shop",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShopPackageRow(
                            title = "Starter Bag",
                            coins = 100,
                            price = "$0.99",
                            onBuy = {
                                viewModel.buyCoinsPackage("Starter Bag", 100, 0.99)
                                android.widget.Toast.makeText(context, "Starter Bag purchased! (+100 Coins)", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                        ShopPackageRow(
                            title = "Vibe Pack",
                            coins = 500,
                            price = "$4.99",
                            onBuy = {
                                viewModel.buyCoinsPackage("Vibe Pack", 500, 4.99)
                                android.widget.Toast.makeText(context, "Vibe Pack purchased! (+500 Coins)", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                        ShopPackageRow(
                            title = "Shorts Master Vault",
                            coins = 1200,
                            price = "$9.99",
                            onBuy = {
                                viewModel.buyCoinsPackage("Master Vault", 1200, 9.99)
                                android.widget.Toast.makeText(context, "Master Vault purchased! (+1200 Coins)", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                // Historical ledger
                item {
                    Text(
                        text = "Wallet Ledger History",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (transactions.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No transaction records found.",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(transactions) { tx ->
                        LedgerItem(tx = tx)
                    }
                }
            }
        }

        // Cash withdrawal dialog
        if (showWithdrawDialog) {
            AlertDialog(
                onDismissRequest = { showWithdrawDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Payments, contentDescription = null, tint = Color(0xFFFF0050))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Withdraw Coins to INR Cash", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Conversion Rate: 10 Coins = ₹1.00 INR\nMinimum Cash Out is 50 Coins (₹5.00 INR).",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )

                        OutlinedTextField(
                            value = withdrawalCoins,
                            onValueChange = { withdrawalCoins = it.filter { char -> char.isDigit() } },
                            placeholder = { Text("Coins count (e.g. 150)", color = Color.White.copy(alpha = 0.3f)) },
                            modifier = Modifier.fillMaxWidth().testTag("withdrawal_coins_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00F2EA),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedContainerColor = Color(0xFF09090B),
                                unfocusedContainerColor = Color(0xFF09090B)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Real-time INR preview
                        val enteredCoins = withdrawalCoins.toIntOrNull() ?: 0
                        val inrVal = enteredCoins / 10.0
                        Text(
                            text = "You will receive: ₹${String.format("%.2f", inrVal)} INR",
                            color = if (enteredCoins >= 50 && enteredCoins <= coinBalance) Color(0xFF00F2EA) else Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = accountName,
                            onValueChange = { accountName = it },
                            placeholder = { Text("Account Holder Name", color = Color.White.copy(alpha = 0.3f)) },
                            modifier = Modifier.fillMaxWidth().testTag("withdrawal_holder_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00F2EA),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedContainerColor = Color(0xFF09090B),
                                unfocusedContainerColor = Color(0xFF09090B)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = bankAccountDetails,
                            onValueChange = { bankAccountDetails = it },
                            placeholder = { Text("UPI ID or Bank Account Details", color = Color.White.copy(alpha = 0.3f)) },
                            modifier = Modifier.fillMaxWidth().testTag("withdrawal_details_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00F2EA),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedContainerColor = Color(0xFF09090B),
                                unfocusedContainerColor = Color(0xFF09090B)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        if (withdrawError.isNotEmpty()) {
                            Text(
                                text = withdrawError,
                                color = Color(0xFFFF0050),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val coins = withdrawalCoins.toIntOrNull() ?: 0
                            if (coins < 50) {
                                withdrawError = "Minimum withdrawal is 50 Coins (₹5.00 INR)."
                                return@Button
                            }
                            if (coins > coinBalance) {
                                withdrawError = "Insufficient coins balance."
                                return@Button
                            }
                            if (accountName.isBlank() || bankAccountDetails.isBlank()) {
                                withdrawError = "All fields are required."
                                return@Button
                            }
                            
                            // Anti cheat click validation
                            if (!AntiCheat.verifyClickSpeed()) {
                                withdrawError = "Spam detected. Try again later."
                                return@Button
                            }

                            val hash = Cryptography.generateTransactionHash(accountName, coins, System.currentTimeMillis())
                            val success = viewModel.requestWithdrawal(coins, "$accountName ($bankAccountDetails)", hash)
                            if (success) {
                                showWithdrawDialog = false
                                android.widget.Toast.makeText(context, "Withdrawal filed successfully! Hash: $hash", android.widget.Toast.LENGTH_LONG).show()
                            } else {
                                withdrawError = "Withdrawal request failed."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0050)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("submit_withdrawal_button")
                    ) {
                        Text("Submit Request")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWithdrawDialog = false }) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.5f))
                    }
                },
                containerColor = Color(0xFF18181B)
            )
        }
    }
}

@Composable
fun QuestItem(
    title: String,
    rewardText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFFF0050).copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFFF0050), modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text(rewardText, color = Color(0xFF00F2EA), fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun ShopPackageRow(
    title: String,
    coins: Int,
    price: String,
    onBuy: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFFFD700).copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Filled.MonetizationOn, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("$coins Coins", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            }

            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F2EA), contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(price, fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun LedgerItem(tx: WalletTransaction) {
    val isDeduction = tx.amount < 0
    val formattedAmount = if (isDeduction) "${tx.amount} coins" else "+${tx.amount} coins"
    val colorAccent = if (isDeduction) Color(0xFFFF0050) else Color(0xFF00F2EA)

    val statusColor = when (tx.status) {
        "APPROVED", "SUCCESS" -> Color(0xFF00F2EA)
        "PENDING" -> Color(0xFFFFD700)
        else -> Color(0xFFFF0050)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121214)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.description, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tx.type,
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(Color.White.copy(alpha = 0.3f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hash: ${tx.transactionHash}",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 10.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formattedAmount,
                    color = colorAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "≈ ₹${String.format("%.2f", Math.abs(tx.amount) / 10.0)} INR",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tx.status,
                        color = statusColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
