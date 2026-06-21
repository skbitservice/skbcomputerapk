package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuybackRequest
import com.example.data.RepairTicket
import com.example.ui.AppViewModel
import com.example.ui.SimulatedOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientPortalScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val tickets by viewModel.tickets.collectAsState()
    val buybacks by viewModel.buybacks.collectAsState()
    val orders by viewModel.orders.collectAsState()

    val userName by viewModel.userSessionName.collectAsState()
    val userEmail by viewModel.userSessionEmail.collectAsState()
    val userPhone by viewModel.userSessionPhone.collectAsState()
    val userAddress by viewModel.address.collectAsState()

    var activeTab by remember { mutableStateOf("Profile") } // "Profile", "Orders", "Repairs", "Buybacks"
    var showInvoiceOrder by remember { mutableStateOf<SimulatedOrder?>(null) }
    var showInvoiceTicket by remember { mutableStateOf<RepairTicket?>(null) }

    val userTickets = tickets // For prototype, user can see all and manage them
    val userBuybacks = buybacks

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Portal Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (userName ?: "G").take(1).uppercase(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = userName ?: "Guest User",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = userEmail ?: "guest@skbcomputer.com",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(8.dp))

                // Toggle Subsections tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Profile", "Orders", "Repairs", "Buybacks").forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab, fontSize = 11.sp) },
                            modifier = Modifier.testTag("portal_chip_$tab")
                        )
                    }
                }
            }
        }

        // Active Viewport
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                "Profile" -> {
                    // Profile management
                    Text(text = "Manage Profile Contacts", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = userName ?: "",
                                onValueChange = { viewModel.userSessionName.value = it },
                                label = { Text("Display Name") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("profile_name")
                            )
                            OutlinedTextField(
                                value = userEmail ?: "",
                                onValueChange = { viewModel.userSessionEmail.value = it },
                                label = { Text("Email Inbox") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("profile_email")
                            )
                            OutlinedTextField(
                                value = userPhone ?: "",
                                onValueChange = { viewModel.userSessionPhone.value = it },
                                label = { Text("Contact Phone") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("profile_phone")
                            )
                            OutlinedTextField(
                                value = userAddress,
                                onValueChange = { viewModel.address.value = it },
                                label = { Text("Deliveries / Spares Address") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("profile_addr")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "ACCOUNT LOGGING AUDIT INFOBAR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Device registered securely. Verified sessions bind localized cart checkout parameters instantly with automated order databases.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                "Orders" -> {
                    // Order tracking history
                    Text(text = "Previous Orders & Courier Tracking", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    if (orders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No store purchases made yet.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    } else {
                        orders.forEach { order ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = order.id, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                        Text(text = order.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = order.itemsSummary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(text = "Amount Paid: ₹${order.amount.toInt()}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Tracking timeline detail Row
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocalShipping,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "${order.carrier} Tracker: ${order.trackingNumber}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                            Text(
                                                text = "Logistics Milestone: ${order.status}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (order.status) {
                                                    "Delivered" -> Color(0xFF25D366)
                                                    "Shipped" -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.tertiary
                                                }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { showInvoiceOrder = order },
                                        modifier = Modifier.align(Alignment.End),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("GST Invoice Summary", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "Repairs" -> {
                    // Repair progress indicators
                    Text(text = "Active Repair Ticket Cycles", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    if (userTickets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No current repair tickets registered.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    } else {
                        userTickets.forEach { ticket ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = "TICKET #SKB-${1000 + ticket.id}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                                        Surface(
                                            color = when (ticket.status) {
                                                "COMPLETED" -> Color(0xFF25D366).copy(alpha = 0.15f)
                                                "REPAIRED" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                "IN_DIAGNOSTICS" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                                else -> Color.Gray.copy(alpha = 0.15f)
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = ticket.status.replace("_", " "),
                                                color = when (ticket.status) {
                                                    "COMPLETED" -> Color(0xFF25D366)
                                                    "REPAIRED" -> MaterialTheme.colorScheme.primary
                                                    "IN_DIAGNOSTICS" -> MaterialTheme.colorScheme.tertiary
                                                    else -> Color.DarkGray
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "${ticket.deviceBrand} - ${ticket.deviceModel}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(text = "Defect: ${ticket.issueDescription}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Render visual timeline dots!
                                    RepairTimelineDiagram(ticket.status)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = "Assigned Bench Engineer: ${ticket.assignedEngineer}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    if (ticket.engineerNotes.isNotBlank()) {
                                        Text(
                                            text = "Engineer Log Notes: \"${ticket.engineerNotes}\"",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                    if (ticket.estimatedCost > 0.0) {
                                        Text(text = "Diagnostic Quoted Cost: ₹${ticket.estimatedCost.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (ticket.status == "REPAIRED" || ticket.status == "COMPLETED") {
                                        OutlinedButton(
                                            onClick = { showInvoiceTicket = ticket },
                                            modifier = Modifier.align(Alignment.End),
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Download Service Report", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Buybacks" -> {
                    // Buybacks tracker panel
                    Text(text = "Trade-in Evaluator Quote Statuses", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    if (userBuybacks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No trade-in files initiated yet.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    } else {
                        userBuybacks.forEach { bb ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = "VALUATION REQ #${5000 + bb.id}", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                        Surface(
                                            color = when (bb.status) {
                                                "PAID" -> Color(0xFF25D366).copy(alpha = 0.15f)
                                                else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = bb.status.replace("_", " "),
                                                color = when (bb.status) {
                                                    "PAID" -> Color(0xFF25D366)
                                                    else -> MaterialTheme.colorScheme.tertiary
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "${bb.brand} ${bb.model}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = "Condition Assessed: ${bb.condition}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                    Text(
                                        text = "Value Estimation: ₹${bb.estimatedValue.toInt()}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (bb.status == "PAID") "Deal completed. Verified funds dispatched." else "Pickup agent scheduled within 48 business hours.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // SIMULATED INVOICES POPUPS
    if (showInvoiceOrder != null) {
        InvoiceDetailsDialog(
            title = "SKB RETAIL SPARES GST INVOICE",
            receiptId = showInvoiceOrder!!.id,
            total = showInvoiceOrder!!.amount,
            summary = showInvoiceOrder!!.itemsSummary,
            onDismiss = { showInvoiceOrder = null }
        )
    }

    if (showInvoiceTicket != null) {
        InvoiceDetailsDialog(
            title = "SKB SERVICES HARDWARE REPORT",
            receiptId = "TICKET-${1000 + showInvoiceTicket!!.id}",
            total = showInvoiceTicket!!.estimatedCost,
            summary = "${showInvoiceTicket!!.deviceBrand} ${showInvoiceTicket!!.deviceModel} Repair Job. Solder checks: ${showInvoiceTicket!!.engineerNotes}",
            onDismiss = { showInvoiceTicket = null }
        )
    }
}

@Composable
fun RepairTimelineDiagram(status: String) {
    val steps = listOf("SUBMITTED", "IN_DIAGNOSTICS", "REPAIRED", "COMPLETED")
    val currentIdx = steps.indexOf(status).coerceAtLeast(0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, stepName ->
            val isActive = idx <= currentIdx
            val isCurrent = idx == currentIdx

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                // Dot
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 18.dp else 12.dp)
                        .background(
                            color = if (isActive) MaterialTheme.colorScheme.primary else Color.LightGray,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                // Text label
                Text(
                    text = stepName.replace("_", "\n"),
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        }
    }
}

@Composable
fun InvoiceDetailsDialog(
    title: String,
    receiptId: String,
    total: Double,
    summary: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tax Invoice Receipt",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, Color.LightGray)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "SKB COMPUTER PVT LTD",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
                Text(
                    text = "Shop No 14, Plot C, Connaught Place, New Delhi 110001\nGSTIN: 07AAAAS3289K1Z4",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
                Divider(color = Color.LightGray)

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Receipt No:", fontSize = 11.sp, color = Color.Gray)
                    Text(text = receiptId, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                Divider(color = Color.LightGray)
                Text(text = "PARTICULARS DESCRIPTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(text = summary, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Medium)

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color.LightGray)

                val gstAmt = total * 0.18
                val baseAmt = total - gstAmt

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Taxable Value (Base):", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "₹${baseAmt.toInt()}", fontSize = 11.sp, color = Color.Black)
                }
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Integrated GST (IGST @18%):", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "₹${gstAmt.toInt()}", fontSize = 11.sp, color = Color.Black)
                }
                Divider(color = Color.Black)
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "TOTAL VALUE (INCL TAXES):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(text = "₹${total.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.Black)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "*This is an electronically generated valid receipt file. Thank you for choosing SKB Computer.",
                    fontSize = 8.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Print / Close Invoice")
            }
        }
    )
}
