package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.OutlinedButton
import com.example.R
import com.example.data.RupantorPayClient
import com.example.data.TournamentCatalog
import com.example.ui.components.animatedTypingGlow
import kotlinx.coroutines.launch
import com.example.data.UserProfile
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.StatusLive
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.UpayBlue
import com.example.ui.theme.UpayYellow
import kotlin.random.Random

private data class PaymentMethodSpec(
    val id: String,
    val title: String,
    val tag: String?,
    val subtitle: String,
    val brandColor: Color,
    val textColor: Color = Color.White,
    val logoRes: Int? = null
)

@Composable
fun AddMoneyScreen(
    profile: UserProfile?,
    sendMoneyNumber: String,
    bkashNumber: String = sendMoneyNumber,
    nagadNumber: String = sendMoneyNumber,
    rocketNumber: String = sendMoneyNumber,
    upayNumber: String = sendMoneyNumber,
    bkashEnabled: Boolean = true,
    nagadEnabled: Boolean = true,
    rocketEnabled: Boolean = true,
    upayEnabled: Boolean = true,
    gatewayBaseUrl: String = "",
    isBusy: Boolean,
    onBack: () -> Unit,
    onHelpClick: () -> Unit,
    onSubmitDeposit: (amount: Int, method: String, invoiceId: String, senderNumber: String, trxId: String) -> Unit,
    onVerifyRupantorPay: (transactionId: String, invoiceId: String) -> Unit = { _, _ -> },
    onCopyMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(1) }
    var amountInput by remember { mutableStateOf("100") }
    var trxId by remember { mutableStateOf("") }
    var rupantorTxnId by remember { mutableStateOf("") }
    var rupantorPaymentUrl by remember { mutableStateOf<String?>(null) }
    var isCreatingCheckout by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val invoiceId = remember { "INV${Random.nextInt(100000, 999999)}" }
    val clipboard = LocalClipboardManager.current

    BackHandler {
        if (step > 1) step -= 1 else onBack()
    }

    val allMethods = remember {
        listOf(
            PaymentMethodSpec("bKash", "bKash", "Recommended", "Gateway · +2%", BkashPink, logoRes = R.drawable.logo_bkash),
            PaymentMethodSpec("Nagad", "Nagad", null, "Send Money", NagadOrange, logoRes = R.drawable.logo_nagad),
            PaymentMethodSpec("Rocket", "Rocket", null, "Send Money", RocketPurple, logoRes = R.drawable.logo_rocket),
            PaymentMethodSpec("Upay", "Upay", "Recommended", "Gateway · +2%", UpayYellow, UpayBlue)
        )
    }
    val enabledMap = remember(bkashEnabled, nagadEnabled, rocketEnabled, upayEnabled) {
        mapOf(
            "bKash" to bkashEnabled,
            "Nagad" to nagadEnabled,
            "Rocket" to rocketEnabled,
            "Upay" to upayEnabled
        )
    }
    val methods = remember(enabledMap) {
        allMethods.filter { enabledMap[it.id] == true }
    }
    var selectedMethod by remember(methods) {
        mutableStateOf(methods.firstOrNull()?.id ?: "bKash")
    }

    val parsedAmount = amountInput.toIntOrNull() ?: 0
    val selectedSpec = allMethods.firstOrNull { it.id == selectedMethod } ?: allMethods.first()
    val activeSendNumber = when (selectedMethod) {
        "bKash" -> bkashNumber.ifBlank { sendMoneyNumber }
        "Nagad" -> nagadNumber.ifBlank { sendMoneyNumber }
        "Rocket" -> rocketNumber.ifBlank { sendMoneyNumber }
        "Upay" -> upayNumber.ifBlank { sendMoneyNumber }
        else -> sendMoneyNumber
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .navigationBarsPadding()
    ) {
        // Light Header matching Add Money screenshots
        Surface(color = CardWhite, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (step > 1) step -= 1 else onBack() },
                    modifier = Modifier.testTag("add_money_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LightTextPrimary)
                }
                Text(
                    text = "Add Money",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = LightTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Help?",
                    color = SunsetOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onHelpClick() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // 3-step stepper bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepPill(label = "1. Amount", active = step == 1, completed = step > 1)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .background(if (step > 1) SunsetOrange else LightBorder)
            )
            StepPill(label = "2. Method", active = step == 2, completed = step > 2)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .background(if (step > 2) SunsetOrange else LightBorder)
            )
            StepPill(label = "3. Pay", active = step == 3, completed = false)
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (step) {
                1 -> {
                    item {
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "How much would you like to add?",
                                    color = LightTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFF9FAFC))
                                        .border(1.dp, LightBorder, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("৳", color = SunsetOrange, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedTextField(
                                            value = amountInput,
                                            onValueChange = {
                                                amountInput = it.filter { ch -> ch.isDigit() }.take(5)
                                                errorMsg = null
                                            },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.headlineLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = LightTextPrimary,
                                                textAlign = TextAlign.Start
                                            ),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color.Transparent,
                                                unfocusedBorderColor = Color.Transparent,
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedContainerColor = Color.Transparent
                                            ),
                                            modifier = Modifier
                                                .width(140.dp)
                                                .testTag("add_money_amount_input")
                                        )
                                    }
                                }
                                Text(
                                    text = "Allowed range: ৳10 – ৳5,000",
                                    color = EmeraldAction,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(100, 200, 500, 1000).forEach { preset ->
                                        val active = parsedAmount == preset
                                        Surface(
                                            onClick = {
                                                amountInput = preset.toString()
                                                errorMsg = null
                                            },
                                            color = if (active) Color(0xFFFFF1E6) else CardWhite,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (active) SunsetOrange else Color(0xFFE7C5A8)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .testTag("amount_chip_$preset")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = if (preset == 1000) "৳1,000" else "৳$preset",
                                                    color = SunsetOrange,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                if (errorMsg != null) {
                                    Text(errorMsg.orEmpty(), color = StatusLive, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = {
                                        if (parsedAmount < 10 || parsedAmount > 5000) {
                                            errorMsg = "অনুগ্রহ করে ৳10 থেকে ৳5,000 এর মধ্যে পরিমাণ লিখুন।"
                                        } else {
                                            errorMsg = null
                                            step = 2
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("add_money_continue_step1")
                                ) {
                                    Text("Continue", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // Instant Online Gateway Card (RupantorPay)
                    item {
                        Surface(
                            color = Color(0xFFECFDF5),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, EmeraldAction.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldAction),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "RupantorPay ইনস্ট্যান্ট অটো পেমেন্ট",
                                            color = LightTextPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "bKash / Nagad / Rocket • অটো ভেরিফাই (কোনো কম্পিউটার লাগবে না)",
                                            color = LightTextSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        val existingUrl = rupantorPaymentUrl
                                        if (!existingUrl.isNullOrBlank()) {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(existingUrl)))
                                            }.onFailure {
                                                onCopyMessage("ব্রাউজার খোলা যায়নি।")
                                            }
                                            return@Button
                                        }
                                        scope.launch {
                                            isCreatingCheckout = true
                                            errorMsg = null
                                            RupantorPayClient.createCheckout(
                                                fullname = profile?.displayName.orEmpty(),
                                                email = profile?.email.orEmpty(),
                                                amountBdt = parsedAmount,
                                                userId = profile?.userId.orEmpty(),
                                                invoiceId = invoiceId,
                                                backendBaseUrl = gatewayBaseUrl.takeIf { it.startsWith("https://") }
                                            ).onSuccess { session ->
                                                rupantorPaymentUrl = session.paymentUrl
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(session.paymentUrl)))
                                                }.onFailure {
                                                    onCopyMessage("পেমেন্ট পেজ খুলতে সমস্যা হয়েছে।")
                                                }
                                            }.onFailure { err ->
                                                errorMsg = err.message ?: "RupantorPay চেকআউট তৈরি হয়নি।"
                                                onCopyMessage(errorMsg.orEmpty())
                                            }
                                            isCreatingCheckout = false
                                        }
                                    },
                                    enabled = !isCreatingCheckout && !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldAction,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("rupantorpay_pay_now_btn")
                                ) {
                                    if (isCreatingCheckout) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("পেমেন্ট পেজ তৈরি হচ্ছে...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (rupantorPaymentUrl != null) "আবার পেমেন্ট পেজ খুলুন (৳$parsedAmount)"
                                            else "RupantorPay দিয়ে ৳$parsedAmount পে করুন",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }
                                }

                                if (rupantorPaymentUrl != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = rupantorTxnId,
                                            onValueChange = { rupantorTxnId = it.trim(); errorMsg = null },
                                            label = { Text("RupantorPay Transaction ID") },
                                            placeholder = { Text("যেমন: OVKPXW165414") },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = LightTextPrimary,
                                                unfocusedTextColor = LightTextPrimary,
                                                cursorColor = EmeraldAction,
                                                focusedBorderColor = EmeraldAction,
                                                unfocusedBorderColor = LightBorder,
                                                focusedContainerColor = CardWhite,
                                                unfocusedContainerColor = CardWhite
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .animatedTypingGlow(text = rupantorTxnId, accentColor = EmeraldAction, cornerRadius = 12.dp)
                                                .testTag("rupantorpay_txn_input")
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                val clip = clipboard.getText()?.text?.trim().orEmpty()
                                                if (clip.isNotBlank()) {
                                                    rupantorTxnId = clip
                                                    errorMsg = null
                                                } else {
                                                    onCopyMessage("ক্লিপবোর্ডে কোনো ID পাওয়া যায়নি।")
                                                }
                                            },
                                            border = BorderStroke(1.dp, EmeraldAction),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                            modifier = Modifier.height(52.dp).testTag("rupantorpay_paste_btn")
                                        ) {
                                            Text("পেস্ট", color = EmeraldAction, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            if (rupantorTxnId.length < 4) {
                                                errorMsg = "পেমেন্ট শেষে পাওয়া RupantorPay Transaction ID টি লিখুন।"
                                            } else {
                                                errorMsg = null
                                                onVerifyRupantorPay(rupantorTxnId, invoiceId)
                                            }
                                        },
                                        enabled = !isBusy,
                                        border = BorderStroke(1.5.dp, EmeraldAction),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("rupantorpay_verify_btn")
                                    ) {
                                        if (isBusy) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldAction, strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("ভেরিফাই করে ওয়ালেটে যোগ করুন", color = EmeraldAction, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                if (errorMsg != null) {
                                    Text(errorMsg.orEmpty(), color = StatusLive, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    // Summary Card
                    item {
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF1E6)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = SunsetOrange)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile?.displayName?.ifBlank { "Player" } ?: "Player",
                                        color = LightTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Invoice: $invoiceId",
                                        color = LightTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "৳$parsedAmount",
                                        color = SunsetOrange,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                    Text(
                                        text = "Edit",
                                        color = Color(0xFF1E88E5),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { step = 1 }
                                    )
                                }
                            }
                        }
                    }
                    // 2x2 Payment Method Grid (showing ON/OFF status from Admin)
                    item {
                        if (methods.isEmpty()) {
                            Surface(
                                color = Color(0xFFFFF3E0),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SunsetOrange.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "এই মুহূর্তে সব পেমেন্ট মাধ্যম সাময়িকভাবে বন্ধ আছে। অনুগ্রহ করে পরে আবার চেষ্টা করুন।",
                                    color = LightTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                allMethods.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEach { method ->
                                            val isEnabled = enabledMap[method.id] == true
                                            val isSelected = selectedMethod == method.id && isEnabled
                                            Surface(
                                                onClick = {
                                                    if (isEnabled) {
                                                        selectedMethod = method.id
                                                        step = 3
                                                    } else {
                                                        onCopyMessage("${method.title} পেমেন্ট বর্তমানে বন্ধ আছে।")
                                                    }
                                                },
                                                enabled = isEnabled,
                                                color = if (isEnabled) CardWhite else Color(0xFFF1F5F9),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(
                                                    if (isSelected) 2.dp else 1.dp,
                                                    if (isSelected) SunsetOrange else LightBorder
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(118.dp)
                                                    .testTag("method_card_${method.id.lowercase()}")
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(12.dp),
                                                    verticalArrangement = Arrangement.SpaceBetween,
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    if (!isEnabled) {
                                                        Surface(
                                                            color = Color(0xFFFEE2E2),
                                                            shape = RoundedCornerShape(8.dp)
                                                        ) {
                                                            Text(
                                                                text = "Unavailable",
                                                                color = Color(0xFFDC2626),
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    } else if (method.tag != null) {
                                                        Surface(
                                                            color = Color(0xFFE8F5E9),
                                                            shape = RoundedCornerShape(8.dp)
                                                        ) {
                                                            Text(
                                                                text = method.tag,
                                                                color = EmeraldAction,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    } else {
                                                        Spacer(Modifier.height(16.dp))
                                                    }
                                                    if (method.logoRes != null) {
                                                        Image(
                                                            painter = painterResource(method.logoRes),
                                                            contentDescription = method.title,
                                                            contentScale = ContentScale.Fit,
                                                            alpha = if (isEnabled) 1f else 0.4f,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(44.dp)
                                                                .padding(horizontal = 6.dp)
                                                        )
                                                    } else {
                                                        Surface(
                                                            color = if (isEnabled) method.brandColor else Color(0xFFCBD5E1),
                                                            shape = RoundedCornerShape(10.dp)
                                                        ) {
                                                            Text(
                                                                text = method.title,
                                                                color = if (isEnabled) method.textColor else Color(0xFF475569),
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = if (isEnabled) method.subtitle else "Temporarily OFF",
                                                        color = if (isEnabled) LightTextSecondary else Color(0xFF94A3B8),
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // Green verification note
                    item {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "অটো SMS ভেরিফিকেশন — Send Money করার পর সঠিক Transaction ID জমা দিলে অ্যাডমিনের মেসেজের সাথে মিলে গেলে সাথে সাথে ব্যালেন্স যোগ হবে।",
                                    color = Color(0xFF1B5E20),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                3 -> {
                    // Selected method card with Change
                    item {
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (selectedSpec.logoRes != null) {
                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, LightBorder)
                                    ) {
                                        Image(
                                            painter = painterResource(selectedSpec.logoRes),
                                            contentDescription = selectedSpec.title,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .width(72.dp)
                                                .height(40.dp)
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        color = selectedSpec.brandColor,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = selectedSpec.title,
                                            color = selectedSpec.textColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("৳$parsedAmount • $invoiceId", color = LightTextPrimary, fontWeight = FontWeight.Bold)
                                    Text("Send Money Verification", color = LightTextSecondary, fontSize = 12.sp)
                                }
                                Text(
                                    text = "Change",
                                    color = SunsetOrange,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier
                                        .clickable { step = 2 }
                                        .padding(6.dp)
                                )
                            }
                        }
                    }

                    // Transaction ID input + verify button
                    item {
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Enter Transaction ID",
                                    color = LightTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                OutlinedTextField(
                                    value = trxId,
                                    onValueChange = { trxId = it.trim().uppercase(); errorMsg = null },
                                    placeholder = { Text("e.g. BL74K92MPX") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = LightTextPrimary,
                                        unfocusedTextColor = LightTextPrimary,
                                        focusedBorderColor = SunsetOrange,
                                        unfocusedBorderColor = LightBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_money_trx_input")
                                )
                                if (errorMsg != null) {
                                    Text(errorMsg.orEmpty(), color = StatusLive, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = {
                                        if (trxId.length < 5) {
                                            errorMsg = "অনুগ্রহ করে সঠিক Transaction ID লিখুন (কমপক্ষে ৫ অক্ষর)।"
                                        } else {
                                            onSubmitDeposit(
                                                parsedAmount,
                                                selectedMethod,
                                                invoiceId,
                                                profile?.mobileNumber?.ifBlank { "01700000000" } ?: "01700000000",
                                                trxId
                                            )
                                        }
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("add_money_verify_button")
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("পেমেন্ট ভেরিফাই করুন", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Sample Send Money Number Card with copy button
                    item {
                        Surface(
                            color = Color(0xFFFFF8F3),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SunsetOrange.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = SunsetOrange)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    val label = if (activeSendNumber == TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER) {
                                        "${selectedSpec.title} সেন্ড মানি নম্বর (Sample)"
                                    } else {
                                        "${selectedSpec.title} সেন্ড মানি নম্বর (Send Money)"
                                    }
                                    Text(label, color = LightTextSecondary, fontSize = 11.sp)
                                    Text(
                                        text = activeSendNumber,
                                        color = LightTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Button(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(activeSendNumber))
                                        onCopyMessage("${selectedSpec.title} নম্বর কপি হয়েছে!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("copy_send_money_number")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("কপি", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Numbered 1-4 Bengali guide
                    item {
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("কিভাবে পেমেন্ট করবেন:", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                StepGuideText("১", "উপরের '${selectedSpec.title}' নম্বরটি কপি করুন।")
                                StepGuideText("২", "আপনার ${selectedSpec.title} অ্যাপ থেকে Send Money অপশনে যান।")
                                StepGuideText("৩", "সঠিক পরিমাণ ৳$parsedAmount পাঠিয়ে Transaction ID কপি করুন।")
                                StepGuideText("৪", "উপরের বক্সে Transaction ID লিখে 'পেমেন্ট ভেরিফাই করুন' বাটনে চাপ দিন।")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepPill(label: String, active: Boolean, completed: Boolean) {
    Surface(
        color = when {
            active -> SunsetOrange
            completed -> Color(0xFFFFE5D3)
            else -> Color(0xFFF0F2F7)
        },
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = label,
            color = when {
                active -> Color.White
                completed -> SunsetOrange
                else -> LightTextSecondary
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun StepGuideText(num: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(SunsetOrange.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = SunsetOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        Text(text, color = LightTextSecondary, fontSize = 13.sp)
    }
}
