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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    viewModel: AppViewModel,
    onSuccessTransition: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf("Repair Ticket") } // "Repair Ticket" or "Buyback Valuation"
    val scrollState = rememberScrollState()

    // Service request fields
    var customerName by remember { mutableStateOf(viewModel.userSessionName.value ?: "") }
    var customerPhone by remember { mutableStateOf(viewModel.userSessionPhone.value ?: "") }
    var customerEmail by remember { mutableStateOf(viewModel.userSessionEmail.value ?: "") }
    var deviceBrand by remember { mutableStateOf("") }
    var deviceModel by remember { mutableStateOf("") }
    var issueDescription by remember { mutableStateOf("") }
    var pickupRequired by remember { mutableStateOf(false) }
    var pickupAddress by remember { mutableStateOf(viewModel.address.value) }

    // Buyback fields
    var deviceType by remember { mutableStateOf("Laptop") } // "Laptop", "Desktop"
    var buybackBrand by remember { mutableStateOf("Dell") }
    var buybackModel by remember { mutableStateOf("") }
    var deviceCondition by remember { mutableStateOf("Good") } // "Excellent", "Good", "Fair", "Faulty"
    var buybackName by remember { mutableStateOf(viewModel.userSessionName.value ?: "") }
    var buybackPhone by remember { mutableStateOf(viewModel.userSessionPhone.value ?: "") }

    // Dynamic Buyback price metrics
    val baseValue = when (deviceType) {
        "Laptop" -> when (buybackBrand) {
            "Apple" -> 40000.0
            "Dell" -> 25000.0
            "HP" -> 22000.0
            "Lenovo" -> 20000.0
            else -> 15000.0
        }
        else -> 30000.0 // desktop base
    }
    val conditionMultiplier = when (deviceCondition) {
        "Excellent" -> 1.0
        "Good" -> 0.8
        "Fair" -> 0.5
        else -> 0.2 // Faulty
    }
    val calculatedQuote = baseValue * conditionMultiplier

    var showSuccessBanner by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Toggle header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(modifier = Modifier.padding(6.dp)) {
                Button(
                    onClick = { activeSubTab = "Repair Ticket" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == "Repair Ticket") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (activeSubTab == "Repair Ticket") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f).testTag("tab_repair_ticket")
                ) {
                    Text("Book Repair", fontSize = 13.sp)
                }
                Button(
                    onClick = { activeSubTab = "Buyback Valuation" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == "Buyback Valuation") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (activeSubTab == "Buyback Valuation") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f).testTag("tab_buyback_valuation")
                ) {
                    Text("Device Buyback", fontSize = 13.sp)
                }
            }
        }

        if (showSuccessBanner) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF25D366).copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF25D366)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = successMessage,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            if (activeSubTab == "Repair Ticket") {
                // BOOK REPAIR TICKET VIEW
                Text(
                    text = "Request Laptop / Desktop Support Service",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Provide model specifications and the issues you're experiencing. Our engineers will diagnose your device within 24 hours.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Input fields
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
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Customer Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth().testTag("repair_customer_name")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = customerPhone,
                                onValueChange = { customerPhone = it },
                                label = { Text("Contact Phone") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                modifier = Modifier.weight(1f).testTag("repair_customer_phone")
                            )
                            OutlinedTextField(
                                value = customerEmail,
                                onValueChange = { customerEmail = it },
                                label = { Text("Email Inbox") },
                                modifier = Modifier.weight(1f).testTag("repair_customer_email")
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = deviceBrand,
                                onValueChange = { deviceBrand = it },
                                label = { Text("Device Brand") },
                                placeholder = { Text("e.g. Dell, HP, Apple") },
                                modifier = Modifier.weight(1f).testTag("repair_brand")
                            )
                            OutlinedTextField(
                                value = deviceModel,
                                onValueChange = { deviceModel = it },
                                label = { Text("Model Name") },
                                placeholder = { Text("e.g. Inspiron 15") },
                                modifier = Modifier.weight(1f).testTag("repair_model")
                            )
                        }

                        OutlinedTextField(
                            value = issueDescription,
                            onValueChange = { issueDescription = it },
                            label = { Text("Describe Fault / Defect Symptoms") },
                            placeholder = { Text("e.g. Screeching laptop fan, won't show display but LED blinks...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("repair_issue"),
                            maxLines = 4
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { pickupRequired = !pickupRequired }
                        ) {
                            Checkbox(
                                checked = pickupRequired,
                                onCheckedChange = { pickupRequired = it },
                                modifier = Modifier.testTag("repair_pickup_check")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Request Doorstep Courier Pickup (+₹150)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (pickupRequired) {
                            OutlinedTextField(
                                value = pickupAddress,
                                onValueChange = { pickupAddress = it },
                                label = { Text("Pickup House Address") },
                                modifier = Modifier.fillMaxWidth().testTag("repair_pickup_addr")
                            )
                        }

                        Button(
                            onClick = {
                                if (customerName.isNotBlank() && deviceBrand.isNotBlank() && issueDescription.isNotBlank()) {
                                    viewModel.createRepairTicket(
                                        customerName = customerName,
                                        phone = customerPhone,
                                        email = customerEmail,
                                        brand = deviceBrand,
                                        model = deviceModel,
                                        issue = issueDescription,
                                        pickupRequired = pickupRequired,
                                        pickupAddress = if (pickupRequired) pickupAddress else ""
                                    )
                                    // clear fields
                                    deviceBrand = ""
                                    deviceModel = ""
                                    issueDescription = ""
                                    successMessage = "Repair Ticket Registered Successfully! Check status in 'My Requests'."
                                    showSuccessBanner = true
                                    onSuccessTransition()
                                }
                            },
                            enabled = customerName.isNotBlank() && deviceBrand.isNotBlank() && issueDescription.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("repair_submit_btn")
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit Repair Ticket Support")
                        }
                    }
                }
            } else {
                // INSTANT DEVICE BUYBACK VALVE
                Text(
                    text = "Instant Device Trade-in & Buyback",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Get real-time computer hardware values and trade in older laptops or desktops for instantaneous CASH disbursements.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Type chooser
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Laptop", "Desktop").forEach { type ->
                                OutlinedButton(
                                    onClick = { deviceType = type },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (deviceType == type) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
                                        contentColor = if (deviceType == type) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f).testTag("buyback_type_${type.lowercase()}")
                                ) {
                                    Text(type)
                                }
                            }
                        }

                        // Brand chooser
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Dell", "HP", "Apple", "Lenovo", "ASUS").forEach { br ->
                                FilterChip(
                                    selected = buybackBrand == br,
                                    onClick = { buybackBrand = br },
                                    label = { Text(br, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("buyback_chip_$br")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = buybackModel,
                            onValueChange = { buybackModel = it },
                            label = { Text("Model Name / Specs") },
                            placeholder = { Text("e.g. Core i5 8GB / MacBook Pro 2020") },
                            modifier = Modifier.fillMaxWidth().testTag("buyback_model_input")
                        )

                        // Condition selector
                        Text(
                            text = "Hardware Integrity Level Condition:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Excellent", "Good", "Fair", "Faulty").forEach { cond ->
                                val acts = deviceCondition == cond
                                Button(
                                    onClick = { deviceCondition = cond },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (acts) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (acts) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.weight(1f).height(36.dp).testTag("buyback_cond_$cond")
                                ) {
                                    Text(cond, fontSize = 10.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        // VALUATION DISPATCH GAUGE
                        Text(
                            text = "INSTANT VALUE APPRAISAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "₹${calculatedQuote.toInt()}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().testTag("buyback_quote_value")
                        )

                        Text(
                            text = "*Disclaimer: Quote estimated instantly based on components depletion. Final handover inspection executes diagnostic tests.",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4e-1f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Registration fields
                        OutlinedTextField(
                            value = buybackName,
                            onValueChange = { buybackName = it },
                            label = { Text("Your Contact Name") },
                            modifier = Modifier.fillMaxWidth().testTag("buyback_name_input")
                        )
                        OutlinedTextField(
                            value = buybackPhone,
                            onValueChange = { buybackPhone = it },
                            label = { Text("Your Mobile Number") },
                            modifier = Modifier.fillMaxWidth().testTag("buyback_phone_input")
                        )

                        Button(
                            onClick = {
                                if (buybackModel.isNotBlank() && buybackName.isNotBlank() && buybackPhone.isNotBlank()) {
                                    viewModel.submitBuyback(
                                        deviceType = deviceType,
                                        brand = buybackBrand,
                                        model = buybackModel,
                                        condition = deviceCondition,
                                        estimatedValue = calculatedQuote,
                                        customerName = buybackName,
                                        customerPhone = buybackPhone
                                    )
                                    buybackModel = ""
                                    successMessage = "Buyback Request Registered! Value allocated: ₹${calculatedQuote.toInt()}."
                                    showSuccessBanner = true
                                    onSuccessTransition()
                                }
                            },
                            enabled = buybackModel.isNotBlank() && buybackName.isNotBlank() && buybackPhone.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("buyback_submit_btn")
                        ) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lock Quote & Schedule Pickup")
                        }
                    }
                }
            }
        }
    }
}
