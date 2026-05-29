package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditCalendar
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
import com.example.data.entity.LeadEntity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldBadge
import com.example.ui.viewmodel.AffiliateViewModel

@Composable
fun LeadManagementScreen(
    viewModel: AffiliateViewModel,
    onNavigateToCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leads by viewModel.leads.collectAsState()
    val cars by viewModel.cars.collectAsState()
    val context = LocalContext.current

    var showAddLeadDialog by remember { mutableStateOf(false) }
    var selectedLeadForEditNotes by remember { mutableStateOf<LeadEntity?>(null) }
    var leadFilter by remember { mutableStateOf("ALL") } // "ALL", "CONTACTED", "INTERESTED", "CLOSED"

    val filteredLeads = remember(leads, leadFilter) {
        if (leadFilter == "ALL") leads
        else leads.filter { it.status.equals(leadFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
    ) {
        // Upper Title Section with Geometric flair
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LEAD NURTURING ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Client Pipeline",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Button(
                    onClick = { showAddLeadDialog = true },
                    modifier = Modifier.testTag("btn_add_lead"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add Lead")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Lead")
                }
            }
        }

        // Horizontal filter chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "CONTACTED", "INTERESTED", "CLOSED").forEach { filter ->
                    val isSelected = leadFilter == filter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { leadFilter = filter }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (filter == "CONTACTED") "NEW" else filter,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // List elements
        if (filteredLeads.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AssignmentInd,
                            contentDescription = "",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No clients tracked in this pipeline status.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = onNavigateToCatalog,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Browse Mercedes Models")
                        }
                    }
                }
            }
        } else {
            items(filteredLeads) { lead ->
                LeadPipelineRow(
                    lead = lead,
                    onStatusChange = { newStatus ->
                        viewModel.updateLeadStatus(lead.id, newStatus)
                        Toast.makeText(context, "${lead.name} status updated to $newStatus!", Toast.LENGTH_SHORT).show()
                    },
                    onDelete = {
                        viewModel.deleteLead(lead.id)
                        Toast.makeText(context, "Lead profile dismissed.", Toast.LENGTH_SHORT).show()
                    },
                    onEditInteraction = { selectedLeadForEditNotes = lead }
                )
            }
        }
    }

    // Modal dialog to add a new lead
    if (showAddLeadDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var followUpDate by remember { mutableStateOf("2026-06-10") }
        var selectedCarId by remember { mutableStateOf("") }
        var selectedCarName by remember { mutableStateOf("") }
        var status by remember { mutableStateOf("CONTACTED") } // CONTACTED, INTERESTED, CLOSED

        AlertDialog(
            onDismissRequest = { showAddLeadDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank()) {
                            Toast.makeText(context, "Name and Phone are mandatory parameters!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.addLead(
                            name = name,
                            phone = phone,
                            email = email,
                            status = status,
                            carId = selectedCarId,
                            carName = selectedCarName,
                            notes = notes,
                            followUpDate = followUpDate
                        )
                        showAddLeadDialog = false
                        Toast.makeText(context, "Exclusive pipeline lead registered!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("submit_lead_button")
                ) {
                    Text("Register Lead")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLeadDialog = false }) {
                    Text("Cancel")
                }
            },
            title = {
                Text("Register Elite Client Lead", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Lead Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("add_lead_name"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Mobile Number") },
                        modifier = Modifier.fillMaxWidth().testTag("add_lead_phone"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth().testTag("add_lead_email"),
                        singleLine = true
                    )

                    // Interest car selection dropdown/list
                    Text("Mercedes Model of Interest", style = MaterialTheme.typography.labelSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        cars.take(4).forEach { car ->
                            val isSel = selectedCarId == car.id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        selectedCarId = car.id
                                        selectedCarName = car.name
                                    }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = car.id.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = followUpDate,
                        onValueChange = { followUpDate = it },
                        label = { Text("Follow Up Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Interaction Notes / Preferences") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    // Pick Status
                    Text("INITIATING STATUS", style = MaterialTheme.typography.labelSmall)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("CONTACTED", "INTERESTED", "CLOSED").forEach { st ->
                            val isSel = status == st
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                    .clickable { status = st }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (st == "CONTACTED") "NEW" else st,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
        )
    }

    // Modal dialog to update interaction notes and follow-up data
    selectedLeadForEditNotes?.let { lead ->
        var notes by remember { mutableStateOf(lead.lastInteractionNotes) }
        var followUp by remember { mutableStateOf(lead.followUpDate) }

        AlertDialog(
            onDismissRequest = { selectedLeadForEditNotes = null },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateLeadInteraction(lead, notes, followUp)
                        selectedLeadForEditNotes = null
                        Toast.makeText(context, "Lead nurture metrics updated!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("confirm_edit_notes_btn")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedLeadForEditNotes = null }) {
                    Text("Cancel")
                }
            },
            title = {
                Text("Update Client Nurturing Notes", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Refining relationship trace with ${lead.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = followUp,
                        onValueChange = { followUp = it },
                        label = { Text("Next Follow Up Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_followup_date"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Interaction logs & Nurturing remarks") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_interaction_notes"),
                        maxLines = 5
                    )
                }
            }
        )
    }
}

@Composable
fun LeadPipelineRow(
    lead: LeadEntity,
    onStatusChange: (String) -> Unit,
    onDelete: () -> Unit,
    onEditInteraction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lead_row_${lead.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Initials & status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Initials
                    val initials = if (lead.name.contains(" ")) {
                        val split = lead.name.split(" ")
                        "${split[0].first()}${split[1].first()}".uppercase()
                    } else if (lead.name.isNotEmpty()) {
                        lead.name.take(2).uppercase()
                    } else {
                        "CL"
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = lead.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Phone: ${lead.phone} | Email: ${lead.email.ifBlank { "N/A" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (lead.status) {
                                "CLOSED" -> Color(0xFF34C759).copy(alpha = 0.15f)
                                "INTERESTED" -> ElectricBlue.copy(alpha = 0.15f)
                                else -> Color(0xFFFFCC00).copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (lead.status == "CONTACTED") "NEW" else lead.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (lead.status) {
                            "CLOSED" -> Color(0xFF34C759)
                            "INTERESTED" -> ElectricBlue
                            else -> Color(0xFFE5B800)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub info block: Car interest & follow up details
            if (lead.interestCarName.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = lead.interestCarName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (lead.followUpDate.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditCalendar,
                                contentDescription = null,
                                tint = GoldBadge,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Followup: ${lead.followUpDate}",
                                style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = GoldBadge)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Interaction Remark Quote
            if (lead.lastInteractionNotes.isNotBlank()) {
                Text(
                    text = "“${lead.lastInteractionNotes}”",
                    style = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, bottom = 12.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant)

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Edit notes and delete trash icon
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onEditInteraction,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_edit_lead_notes_${lead.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Edit Interaction Notes",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_delete_lead_${lead.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Dismiss Lead",
                            tint = Color.Red.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Dropdowns status updates
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (lead.status != "CONTACTED") {
                        OutlinedButton(
                            onClick = { onStatusChange("CONTACTED") },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("New", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (lead.status != "INTERESTED") {
                        OutlinedButton(
                            onClick = { onStatusChange("INTERESTED") },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Interested", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (lead.status != "CLOSED") {
                        Button(
                            onClick = { onStatusChange("CLOSED") },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34C759))
                        ) {
                            Text("Close", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
