package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CarEntity
import com.example.ui.theme.GoldBadge
import com.example.ui.viewmodel.AffiliateViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarCatalogScreen(
    viewModel: AffiliateViewModel,
    modifier: Modifier = Modifier
) {
    val cars by viewModel.cars.collectAsState()
    val context = LocalContext.current
    val format = NumberFormat.getCurrencyInstance(Locale.US)

    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "NEW", "USED", "VINTAGE"
    var selectedCarForDetails by remember { mutableStateOf<CarEntity?>(null) }
    var showTestDriveBookingDialog by remember { mutableStateOf<CarEntity?>(null) }

    // Filtered cars
    val filteredCars = remember(cars, selectedFilter) {
        if (selectedFilter == "ALL") cars
        else cars.filter { it.condition.equals(selectedFilter, ignoreCase = true) }
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // App Custom Title & Live Official Inventory Sync
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "MERCEDES-BENZ GLOBAL CATALOG",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Live Inventory",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            var isSyncing by remember { mutableStateOf(false) }

            Button(
                onClick = {
                    isSyncing = true
                    viewModel.syncInventory { result ->
                        isSyncing = false
                        Toast.makeText(context, result, Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.testTag("btn_sync_inventory"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                enabled = !isSyncing,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Sync",
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isSyncing) "Syncing..." else "Sync Feed",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Horizontal Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("ALL", "NEW", "USED", "VINTAGE").forEach { filter ->
                val isSelected = selectedFilter == filter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        )
                        .clickable { selectedFilter = filter }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (filter == "VINTAGE") "CLASSIC" else filter,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (filteredCars.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Garage,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No vehicles found in this class.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("car_grid"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(filteredCars) { car ->
                    CarGridItem(
                        car = car,
                        format = format,
                        onDetailsClick = { selectedCarForDetails = car },
                        onAddToCart = {
                            viewModel.addToCart(car)
                            Toast.makeText(context, "${car.name} added to referral lead cart!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Details Overlay Dialog
    selectedCarForDetails?.let { car ->
        AlertDialog(
            onDismissRequest = { selectedCarForDetails = null },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addToCart(car)
                        selectedCarForDetails = null
                        Toast.makeText(context, "${car.name} added to cart!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("dialog_add_to_cart")
                ) {
                    Text("Add to Cart")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showTestDriveBookingDialog = car
                        selectedCarForDetails = null
                    },
                    modifier = Modifier.testTag("dialog_test_drive")
                ) {
                    Text("Book Test Drive")
                }
            },
            title = {
                Text(car.name, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Badge row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(car.condition) }
                        )
                        Text(
                            text = car.year.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Divider()

                    // Specs list
                    DetailSpecRow(label = "Engine Spec", value = car.engine)
                    DetailSpecRow(label = "Transmission", value = car.transmission)
                    DetailSpecRow(label = "Horsepower", value = "${car.horsepower} HP")
                    DetailSpecRow(label = "Retail Price", value = format.format(car.price))

                    Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))

                    // Affiliate highlight
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "AFFILIATE COMMISSION (${(car.commissionRate * 100).toInt()}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = format.format(car.price * car.commissionRate),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = GoldBadge
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = null,
                                tint = GoldBadge
                            )
                        }
                    }
                }
            }
        )
    }

    // Book Test Drive App Dialog Form
    showTestDriveBookingDialog?.let { car ->
        var clientName by remember { mutableStateOf("") }
        var clientPhone by remember { mutableStateOf("") }
        var appointmentDate by remember { mutableStateOf("2026-06-05 14:00") }
        var appointmentNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showTestDriveBookingDialog = null },
            confirmButton = {
                Button(
                    onClick = {
                        if (clientName.isBlank() || clientPhone.isBlank()) {
                            Toast.makeText(context, "Please enter client credentials!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.scheduleTestDrive(
                            carId = car.id,
                            carName = car.name,
                            clientName = clientName,
                            clientPhone = clientPhone,
                            dateTime = appointmentDate,
                            notes = appointmentNotes
                        )
                        showTestDriveBookingDialog = null
                        Toast.makeText(context, "Test drive referral booked!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("submit_test_drive")
                ) {
                    Text("Confirm Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTestDriveBookingDialog = null }) {
                    Text("Cancel")
                }
            },
            title = {
                Text("Schedule Client Test Drive", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Booking for: ${car.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Client Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("client_name_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = { clientPhone = it },
                        label = { Text("Client Mobile Number") },
                        modifier = Modifier.fillMaxWidth().testTag("client_phone_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = appointmentDate,
                        onValueChange = { appointmentDate = it },
                        label = { Text("Appointment Date & Time") },
                        placeholder = { Text("YYYY-MM-DD HH:MM") },
                        modifier = Modifier.fillMaxWidth().testTag("appointment_date_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = appointmentNotes,
                        onValueChange = { appointmentNotes = it },
                        label = { Text("Special Requests / Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            }
        )
    }
}

@Composable
fun CarGridItem(
    car: CarEntity,
    format: NumberFormat,
    onDetailsClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailsClick() }
            .testTag("car_card_${car.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            // Elegant Visual Representation Header (Mercedes Dark Mesh Styling)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(0xFF1C1E22))
                    .padding(8.dp)
            ) {
                // Condition Tag Overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when (car.condition) {
                                "NEW" -> MaterialTheme.colorScheme.primary
                                "USED" -> Color(0xFF6C757D)
                                else -> GoldBadge
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = car.condition,
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                // Car Abstract Chassis Drawing (Minimalist Luxury UI style)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (car.condition == "VINTAGE") Icons.Default.HistoryEdu else Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = if (car.condition == "VINTAGE") GoldBadge else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${car.year} | ${car.horsepower} HP",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                }
            }

            // Info rows
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = car.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = format.format(car.price),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Commission Indicator Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COMMISSION",
                                style = androidx.compose.ui.text.TextStyle(fontSize = 7.sp, letterSpacing = 0.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = format.format(car.price * car.commissionRate),
                                style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Black, color = GoldBadge)
                            )
                        }
                        IconButton(
                            onClick = onAddToCart,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("btn_cart_${car.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = "Add to cart",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
