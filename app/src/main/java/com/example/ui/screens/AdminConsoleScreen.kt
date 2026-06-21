package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuybackRequest
import com.example.data.Product
import com.example.data.RepairTicket
import com.example.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val tickets by viewModel.tickets.collectAsState()
    val buybacks by viewModel.buybacks.collectAsState()
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()

    var activeAdminTab by remember { mutableStateOf("Analytics") } // "Analytics", "Routing", "Inventory", "BuybacksMod"

    // Dialog flags
    var showAddProductDialog by remember { mutableStateOf(false) }
    var selectedTicketForRouting by remember { mutableStateOf<RepairTicket?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Analytics", "Routing", "Inventory", "BuybacksMod").forEach { tab ->
                    FilterChip(
                        selected = activeAdminTab == tab,
                        onClick = { activeAdminTab = tab },
                        label = { Text(tab, fontSize = 11.sp) },
                        modifier = Modifier.testTag("admin_chip_$tab")
                    )
                }
            }
        }

        // Action view body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            when (activeAdminTab) {
                "Analytics" -> {
                    // 1. ANALYTICS METRICS DASHBOARD
                    Text(text = "Executive Performance Overview", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    
                    val totalRevenuesFromOrders = orders.sumOf { it.amount }
                    val totalRevenuesFromRepairs = tickets.filter { it.status == "REPAIRED" || it.status == "COMPLETED" }.sumOf { it.estimatedCost }
                    val grossRevenue = totalRevenuesFromOrders + totalRevenuesFromRepairs

                    // Summary Stats grid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Gross Revenue", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                Text("₹${grossRevenue.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Open Repairs", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                val openJobsCount = tickets.filter { it.status != "COMPLETED" }.size
                                Text("$openJobsCount Jobs", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }

                    // Canvas chart
                    Text(
                        text = "WEEKLY REVENUE FLOW TRENDS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            val width = size.width
                            val height = size.height

                            // Draw baseline grid parameters
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.2f),
                                start = Offset(0f, height),
                                end = Offset(width, height),
                                strokeWidth = 2f
                            )
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.2f),
                                start = Offset(0f, height / 2),
                                end = Offset(width, height / 2),
                                strokeWidth = 1f
                            )

                            // Point plots for 6 weeks revenue
                            val dataPoints = listOf(
                                Offset(0f, height * 0.85f),
                                Offset(width * 0.2f, height * 0.65f),
                                Offset(width * 0.4f, height * 0.70f),
                                Offset(width * 0.6f, height * 0.40f),
                                Offset(width * 0.8f, height * 0.25f),
                                Offset(width, height * 0.15f)
                            )

                            // Draw continuous trend vector lines
                            for (i in 0 until dataPoints.size - 1) {
                                drawLine(
                                    color = Color(0xFF00B4D8), // Cyan theme
                                    start = dataPoints[i],
                                    end = dataPoints[i + 1],
                                    strokeWidth = 6f
                                )
                            }

                            // Draw overlay point markers
                            dataPoints.forEach { pt ->
                                drawCircle(
                                    color = Color(0xFFFF9100), // Amber highlights
                                    radius = 8f,
                                    center = pt
                                )
                            }
                        }
                    }
                    Text(
                        text = "*Trend lines visualizes combined margins from retail components checkout & motherboard micro-soldering services.",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                "Routing" -> {
                    // 2. DISPATCH ROUTING FOR TICKETS
                    Text(text = "Bench Service Routing & Allocation", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    Text(
                        text = "Assign certified bench specialists to diagnose motherboards or screens, update parts estimate pricing and transition tickets states.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (tickets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No tickets to route.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    } else {
                        tickets.forEach { ticket ->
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
                                        Text(text = "ID: SKB-${1000 + ticket.id}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = ticket.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Customer: ${ticket.customerName} (${ticket.customerPhone})", fontSize = 13.sp)
                                    Text(text = "Device: ${ticket.deviceBrand} ${ticket.deviceModel}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = "Symptom: \"${ticket.issueDescription}\"", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                    
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(text = "Assignee: ${ticket.assignedEngineer}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "Est. cost: ₹${ticket.estimatedCost.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.deleteTicket(ticket.id) },
                                            colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Red)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete ticket")
                                        }

                                        Button(
                                            onClick = { selectedTicketForRouting = ticket },
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Icon(Icons.Default.BuildCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Calibrate Task", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Inventory" -> {
                    // 3. PRODUCT INVENTORY CONTROL
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Product Inventory Manager", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showAddProductDialog = true },
                            modifier = Modifier.testTag("btn_append_product")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("New SKU", fontSize = 11.sp)
                        }
                    }

                    products.forEach { p ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Inventory,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = p.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(text = "${p.category} | ₹${p.price.toInt()}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                                IconButton(
                                    onClick = { viewModel.removeProductFromDatabase(p) },
                                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Red)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete from database")
                                }
                            }
                        }
                    }
                }

                "BuybacksMod" -> {
                    // 4. BUYBACK MODERATION PANEL
                    Text(text = "Trade-In Escrow Allocations", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    Text(
                        text = "Track quotes produced for devices, scheduled pick-up pipelines and sign-off cash handovers to clients.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (buybacks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No buyback requests loaded.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    } else {
                        buybacks.forEach { bb ->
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
                                        Text(text = bId(bb.id), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(text = bb.status, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Client: ${bb.customerName} (${bb.customerPhone})", fontSize = 13.sp)
                                    Text(text = "${bb.brand} ${bb.model} [${bb.condition}]", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Appraised Val: ₹${bb.estimatedValue.toInt()}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        if (bb.status != "PAID") {
                                            OutlinedButton(
                                                onClick = { viewModel.updateBuybackRequestStatus(bb.id, "PICKUP_SCHEDULED") },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text("Dispatch Runner", fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = { viewModel.updateBuybackRequestStatus(bb.id, "PAID") },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text("Commit Cash payout", fontSize = 11.sp)
                                            }
                                        } else {
                                            Text("Payout Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF25D366))
                                        }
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

    // MODAL ADD PRODUCT DIALOG
    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onSave = { name, cat, brand, price, specs, desc, status ->
                viewModel.addProduct(name, cat, brand, price, specs, desc, status)
                showAddProductDialog = false
            }
        )
    }

    // MODAL CALIBRATE ROUTING DIALOG
    if (selectedTicketForRouting != null) {
        TicketCalibrationDialog(
            ticket = selectedTicketForRouting!!,
            onDismiss = { selectedTicketForRouting = null },
            onUpdate = { status, engineer, notes, cost ->
                viewModel.assignEngineer(selectedTicketForRouting!!.id, engineer)
                viewModel.updateTicketProgress(selectedTicketForRouting!!.id, status, notes, cost)
                selectedTicketForRouting = null
            }
        )
    }
}

private fun bId(id: Int) = "BUYBACK-#${5000 + id}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, brand: String, price: Double, specs: String, desc: String, status: String) -> Unit
) {
    var pName by remember { mutableStateOf("") }
    var pCategory by remember { mutableStateOf("Laptop") }
    var pBrand by remember { mutableStateOf("Dell") }
    var pPrice by remember { mutableStateOf("") }
    var pSpecs by remember { mutableStateOf("") }
    var pDesc by remember { mutableStateOf("") }
    var pStatus by remember { mutableStateOf("In Stock") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Catalog SKU Line Item") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth().testTag("add_p_name"))
                
                // Simple Text fields for category / brand
                OutlinedTextField(value = pCategory, onValueChange = { pCategory = it }, label = { Text("Category (Laptop, Desktop, Spare Part...)") }, modifier = Modifier.fillMaxWidth().testTag("add_p_cat"))
                OutlinedTextField(value = pBrand, onValueChange = { pBrand = it }, label = { Text("Brand Name (Apple, Dell...)") }, modifier = Modifier.fillMaxWidth().testTag("add_p_brand"))
                
                OutlinedTextField(value = pPrice, onValueChange = { pPrice = it }, label = { Text("Retail Price (₹)") }, modifier = Modifier.fillMaxWidth().testTag("add_p_price"))
                OutlinedTextField(value = pSpecs, onValueChange = { pSpecs = it }, label = { Text("Specs (separated by commas)") }, modifier = Modifier.fillMaxWidth().testTag("add_p_specs"))
                OutlinedTextField(value = pDesc, onValueChange = { pDesc = it }, label = { Text("Description text") }, modifier = Modifier.fillMaxWidth().testTag("add_p_desc"))
                OutlinedTextField(value = pStatus, onValueChange = { pStatus = it }, label = { Text("Stock Status (In Stock, Low Stock...)") }, modifier = Modifier.fillMaxWidth().testTag("add_p_status"))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceVal = pPrice.toDoubleOrNull() ?: 0.0
                    onSave(pName, pCategory, pBrand, priceVal, pSpecs, pDesc, pStatus)
                },
                enabled = pName.isNotBlank() && pPrice.isNotBlank()
            ) {
                Text("Insert Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketCalibrationDialog(
    ticket: RepairTicket,
    onDismiss: () -> Unit,
    onUpdate: (status: String, engineer: String, notes: String, cost: Double) -> Unit
) {
    var specStatus by remember { mutableStateOf(ticket.status) }
    var specEngineer by remember { mutableStateOf(ticket.assignedEngineer) }
    var specNotes by remember { mutableStateOf(ticket.engineerNotes) }
    var specCost by remember { mutableStateOf(ticket.estimatedCost.toString()) }

    val engineersList = listOf("Amit (Lead Diagnostician)", "Priya (Logic Board Micro-Solder)", "Rahul (MacBook Expert)", "Vikram (Desktop Guru)")
    val statuses = listOf("SUBMITTED", "IN_DIAGNOSTICS", "REPAIRED", "COMPLETED")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calibrate Job: #SKB-${1000 + ticket.id}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Current State: ${ticket.status}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                // Select Status chips
                Text(text = "Modify Diagnostics Stage:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    statuses.forEach { st ->
                        FilterChip(
                            selected = specStatus == st,
                            onClick = { specStatus = st },
                            label = { Text(st.replace("_", " "), fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Select Engineer chips
                Text(text = "Assign Bench Specialist:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Column {
                    engineersList.forEach { eng ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { specEngineer = eng }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = specEngineer == eng, onClick = { specEngineer = eng })
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = eng, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = specCost,
                    onValueChange = { specCost = it },
                    label = { Text("Estimated Cost (₹)") },
                    modifier = Modifier.fillMaxWidth().testTag("route_cost")
                )

                OutlinedTextField(
                    value = specNotes,
                    onValueChange = { specNotes = it },
                    label = { Text("Diagnostics Action Notes / Memo") },
                    placeholder = { Text("Write board findings...") },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("route_notes")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val costDouble = specCost.toDoubleOrNull() ?: 0.0
                    onUpdate(specStatus, specEngineer, specNotes, costDouble)
                }
            ) {
                Text("Propagate State Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    )
}
