package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CartItemEntity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldBadge
import com.example.ui.viewmodel.AffiliateViewModel
import java.text.NumberFormat
import java.util.*

@Composable
fun CartScreen(
    viewModel: AffiliateViewModel,
    onNavigateToTrace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val context = LocalContext.current
    val format = NumberFormat.getCurrencyInstance(Locale.US)

    // Inputs for booking referral
    var customerName by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var selectedGateway by remember { mutableStateOf("Debit_Card") } // Gateway categories

    // Specific gateway input form variables
    var phoneInput by remember { mutableStateOf("") } // JazzCash/EasyPaisa
    var pinInput by remember { mutableStateOf("") } // JazzCash/EasyPaisa PIN

    var cardNumber by remember { mutableStateOf("") } // Card
    var cardExpiry by remember { mutableStateOf("") } // Card
    var cardCvv by remember { mutableStateOf("") } // Card

    var accountIban by remember { mutableStateOf("") } // Bank Account
    var accountBankName by remember { mutableStateOf("") } // Bank Account

    var paypalEmail by remember { mutableStateOf("") } // PayPal/Payoneer

    // Calculations
    val totalOrderSum = cartItems.sumOf { it.carPrice * it.quantity }
    val depositRatio = 0.02 // 2% booking deposit required
    val preBookingDeposit = totalOrderSum * depositRatio
    val totalPotentialCommission = cartItems.sumOf { it.commissionAmount * it.quantity }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
    ) {
        item {
            Text(
                text = "REFERRAL BASKET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Lead Reservation Cart",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (cartItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillParentMaxHeight(0.7f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Customer Basket is Empty",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Browse our seeded luxury class vehicles, evaluate their estimated commissions, and add models to begin checkout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Cart Items List
            items(cartItems) { item ->
                CartItemRow(
                    item = item,
                    format = format,
                    onIncrease = { viewModel.updateCartQty(item.carId, item.quantity + 1) },
                    onDecrease = { viewModel.updateCartQty(item.carId, item.quantity - 1) },
                    onRemove = { viewModel.removeFromCart(item.carId) }
                )
            }

            // Price Breakdown Ledger
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "DEPOSIT BREAKDOWN",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Divider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Fleet Value", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(format.format(totalOrderSum), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Verification Deposit (2.0%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(format.format(preBookingDeposit), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ElectricBlue)
                        }

                        Divider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Est. Ambassador Pay", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(format.format(totalPotentialCommission), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = GoldBadge)
                        }
                    }
                }
            }

            // Lead customer metadata details form
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "CLIENT REGISTRATION FOR DEPOSIT",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Divider()

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Client Full Name") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
                            singleLine = true,
                            leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) }
                        )

                        OutlinedTextField(
                            value = customerEmail,
                            onValueChange = { customerEmail = it },
                            label = { Text("Client Email Address") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_email_input"),
                            singleLine = true,
                            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                    }
                }
            }

            // Dynamic Payments Selector Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SELECT BOOKING PAYMENT PORTAL",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Horizontally scrolling list of checkout channels
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Debit_Card", "Debit Card", Icons.Default.CreditCard),
                            Triple("JazzCash", "JazzCash", Icons.Default.MobileFriendly),
                            Triple("EasyPaisa", "EasyPaisa", Icons.Default.PhoneAndroid)
                        ).forEach { (code, name, icon) ->
                            val isSelected = selectedGateway == code
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { selectedGateway = code }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(imageVector = icon, contentDescription = null, tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    Text(text = name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("IBAN_Transfer", "IBAN Wire", Icons.Default.AccountBalance),
                            Triple("PayPal", "PayPal / Payoneer", Icons.Default.Payments),
                            Triple("Crypto", "USDT Crypto", Icons.Default.CurrencyExchange)
                        ).forEach { (code, name, icon) ->
                            val isSelected = selectedGateway == code
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { selectedGateway = code }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(imageVector = icon, contentDescription = null, tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    Text(text = name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            // Specific Gate Credentials
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("gateway_input_panel")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        when (selectedGateway) {
                            "Debit_Card" -> {
                                Text("DEBIT / CREDIT CARD SECURE PORTAL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ElectricBlue)
                                OutlinedTextField(
                                    value = cardNumber,
                                    onValueChange = { cardNumber = it },
                                    label = { Text("16-Digit Card Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = cardExpiry,
                                        onValueChange = { cardExpiry = it },
                                        placeholder = { Text("MM/YY") },
                                        label = { Text("Expiry") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = cardCvv,
                                        onValueChange = { cardCvv = it },
                                        label = { Text("CVV") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            "JazzCash", "EasyPaisa" -> {
                                Text("$selectedGateway MOBILE WALLET DEPOSIT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFE57F00))
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it },
                                    label = { Text("Mobile Account Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = pinInput,
                                    onValueChange = { pinInput = it },
                                    label = { Text("4-Digit Security PIN") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            "IBAN_Transfer" -> {
                                Text("LOCAL BANK WIRE TRANSFER RECIPIENT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                OutlinedTextField(
                                    value = accountIban,
                                    onValueChange = { accountIban = it },
                                    label = { Text("PKIBAN Registration Number") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = accountBankName,
                                    onValueChange = { accountBankName = it },
                                    label = { Text("Clearing Bank Name (e.g. Faysal Bank / UBL)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            "PayPal" -> {
                                Text("PAYPAL / PAYONEER REGISTERED GATE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ElectricBlue)
                                OutlinedTextField(
                                    value = paypalEmail,
                                    onValueChange = { paypalEmail = it },
                                    label = { Text("Registered Paypal / Payoneer Email ID") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            "Crypto" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("DIGITAL CRYPTO WALLET GATEWAY (USDT ERC-20)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = GoldBadge)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, GoldBadge.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.background)
                                            .padding(12.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.QrCodeScanner,
                                                contentDescription = null,
                                                tint = GoldBadge,
                                                modifier = Modifier.size(54.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "bc1q9m7rcvdf2px4n2k706sl78a1q0ep2p8g00sh3g",
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Copy address to settle exact booking deposit fee in BTC/USDT digital exchange currency.",
                                                style = androidx.compose.ui.text.TextStyle(fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Checkout trigger action
            item {
                Button(
                    onClick = {
                        if (customerName.isBlank() || customerEmail.isBlank()) {
                            Toast.makeText(context, "Please configure customer identity creds!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        // Settle verification conditions
                        when (selectedGateway) {
                            "Debit_Card" -> {
                                if (cardNumber.length < 12) {
                                    Toast.makeText(context, "Please enter valid Debit Card credentials!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                            }
                            "JazzCash", "EasyPaisa" -> {
                                if (phoneInput.length < 10) {
                                    Toast.makeText(context, "Provide complete 10-digit wallet number!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                            }
                        }

                        viewModel.placeReferralOrder(
                            name = customerName,
                            email = customerEmail,
                            gateway = selectedGateway.replace("_", " "),
                            onComplete = { success ->
                                if (success) {
                                    Toast.makeText(context, "Mercedes Reservation Ordered Successfully!", Toast.LENGTH_LONG).show()
                                    onNavigateToTrace()
                                } else {
                                    Toast.makeText(context, "Referral Order settlement failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("place_referral_order_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Place Reservation Deposit: ${format.format(preBookingDeposit)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItemEntity,
    format: NumberFormat,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("cart_row_${item.carId}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.carName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${format.format(item.carPrice)} (Est. Pay: ${format.format(item.commissionAmount)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            // Quantity adjusters
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onDecrease, modifier = Modifier.size(28.dp).testTag("btn_dec_${item.carId}")) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrement", modifier = Modifier.size(16.dp))
                }
                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp).testTag("qty_label_${item.carId}")
                )
                IconButton(onClick = onIncrease, modifier = Modifier.size(28.dp).testTag("btn_inc_${item.carId}")) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Increment", modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp).testTag("btn_remove_${item.carId}")) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
