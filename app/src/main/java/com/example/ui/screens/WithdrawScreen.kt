package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkShell
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.StatusLive
import com.example.ui.theme.TextPrimary

@Composable
fun WithdrawScreen(
    profile: UserProfile?,
    minWithdraw: Long,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitWithdraw: (amount: Int, method: String, accountNumber: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedMethod by remember { mutableStateOf("bKash") }
    var mobileNumber by remember(profile?.mobileNumber) { mutableStateOf(profile?.mobileNumber.orEmpty()) }
    var amountText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val available = profile?.winningBalance ?: 0L
    val methodOptions = listOf(
        Triple("bKash", BkashPink, R.drawable.logo_bkash),
        Triple("Nagad", NagadOrange, R.drawable.logo_nagad),
        Triple("Rocket", RocketPurple, R.drawable.logo_rocket)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkShell)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("withdraw_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "Withdraw Money",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Available Balance Card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(EmeraldAction.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = EmeraldAction)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Available Balance", color = LightTextSecondary, fontSize = 12.sp)
                            Text(
                                text = "BDT $available",
                                color = LightTextPrimary,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Select Payment Method
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Select Payment Method", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            methodOptions.forEach { (name, accentColor, logoRes) ->
                                val active = selectedMethod == name
                                Surface(
                                    onClick = { selectedMethod = name },
                                    color = if (active) accentColor.copy(alpha = 0.08f) else Color.White,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        if (active) 2.dp else 1.dp,
                                        if (active) accentColor else LightBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .testTag("withdraw_method_${name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Image(
                                            painter = painterResource(logoRes),
                                            contentDescription = name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp)
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = name,
                                            color = if (active) accentColor else LightTextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Withdrawal Details
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Withdrawal Details", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it.filter { ch -> ch.isDigit() }.take(11); errorMsg = null },
                            label = { Text("Mobile Number ($selectedMethod)") },
                            placeholder = { Text("01XXXXXXXXX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = LightTextPrimary,
                                unfocusedTextColor = LightTextPrimary,
                                focusedBorderColor = EmeraldAction,
                                unfocusedBorderColor = LightBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_phone_input")
                        )
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(5); errorMsg = null },
                            label = { Text("Amount to Withdraw") },
                            placeholder = { Text("100") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = LightTextPrimary,
                                unfocusedTextColor = LightTextPrimary,
                                focusedBorderColor = EmeraldAction,
                                unfocusedBorderColor = LightBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_amount_input")
                        )

                        Surface(
                            color = AmberSoftBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "MINIMUM WITHDRAW $minWithdraw TK",
                                    color = Color(0xFF92400E),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (errorMsg != null) {
                            Text(errorMsg.orEmpty(), color = StatusLive, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val amount = amountText.toIntOrNull() ?: 0
                                when {
                                    mobileNumber.length < 11 -> errorMsg = "সঠিক ১১ সংখ্যার মোবাইল নম্বর দিন।"
                                    amount < minWithdraw -> errorMsg = "সর্বনিম্ন উইথড্র $minWithdraw টাকা।"
                                    amount > available -> errorMsg = "আপনার Winning ব্যালেন্স অপর্যাপ্ত।"
                                    else -> onSubmitWithdraw(amount, selectedMethod, mobileNumber)
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("withdraw_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Withdraw Money", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
