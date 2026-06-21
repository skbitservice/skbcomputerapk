package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = SkbRepository(
        database.productDao(),
        database.repairTicketDao(),
        database.buybackDao(),
        database.blogPostDao()
    )

    // Data streams from DB
    val products: StateFlow<List<Product>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tickets: StateFlow<List<RepairTicket>> = repository.tickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val buybacks: StateFlow<List<BuybackRequest>> = repository.buybacks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blogs: StateFlow<List<BlogPost>> = repository.blogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI & Active states
    val isInitialized = MutableStateFlow(false)
    val userSessionName = MutableStateFlow<String?>("skb_guest_user")
    val userSessionEmail = MutableStateFlow<String?>("guest@skbcomputer.com")
    val userSessionPhone = MutableStateFlow<String?>("+91 98765-43210")

    // Shopper states
    val cart = MutableStateFlow<Map<Product, Int>>(emptyMap())
    val orders = MutableStateFlow<List<SimulatedOrder>>(emptyList())
    val address = MutableStateFlow("SKB Tech Lab Area, Connaught Place, New Delhi 110001")

    // AI Chat Companion states
    private val _chatMessages = MutableStateFlow<List<Pair<String, Boolean>>>(listOf(
        "Hello! I am your SKB AI Hardware Specialist. 💻\nDescribe what is happening with your computer (e.g. laptop shut downs, 3 short beep codes, blue-screen crash), and I’ll diagnose the primary defect, explain fix solutions, and help you book a service ticket!" to false
    ))
    val chatMessages: StateFlow<List<Pair<String, Boolean>>> = _chatMessages.asStateFlow()
    val isChatLoading = MutableStateFlow(false)

    // Simulated Career Openings
    val careerOpenings = listOf(
        CareerOpening("Component Soldering Specialist", "Full-time", "New Delhi Lab", "Requires 3+ years experience with micro-soldering, SMD components, oscilloscope and motherboard schematics diagnostics."),
        CareerOpening("MacBook Restoration Technician", "Full-time", "Gurgaon On-site", "Expertise in Apple diagnostics, liquid cleaning, logic board troubleshooting, thermal replacement, and macOS recovery."),
        CareerOpening("Corporate SLA Support Engineer", "Part-time", "Noida Center", "Onsite support for partner corporate infrastructure, switches setup, network cabling, AMC checks, and remote teamviewer assistance.")
    )
    val submittedApplications = MutableStateFlow<List<CareerApplication>>(emptyList())

    init {
        viewModelScope.launch {
            // Seed database with mock products & repair blogs on first run
            repository.seedInitialData()
            
            // Seed 2 simulated historical orders so screens aren't bare
            setupInitialOrders()
            isInitialized.value = true
        }
    }

    private fun setupInitialOrders() {
        orders.value = listOf(
            SimulatedOrder(
                id = "SKB-ORD-89402",
                date = "June 12, 2026",
                itemsSummary = "Logitech MX Master 3S Mouse",
                amount = 9995.0,
                status = "Delivered",
                carrier = "Blue Dart",
                trackingNumber = "BD901238947",
                invoiceUrl = "#"
            ),
            SimulatedOrder(
                id = "SKB-ORD-86105",
                date = "June 18, 2026",
                itemsSummary = "Corsair Vengeance 16GB RAM + 1TB SSD Upgrade",
                amount = 12299.0,
                status = "Shipped",
                carrier = "Delhivery",
                trackingNumber = "DLV891726543",
                invoiceUrl = "#"
            )
        )
    }

    // --- CART ACTIONS ---
    fun addToCart(product: Product) {
        val current = cart.value.toMutableMap()
        current[product] = (current[product] ?: 0) + 1
        cart.value = current
    }

    fun removeFromCart(product: Product) {
        val current = cart.value.toMutableMap()
        val count = current[product] ?: 0
        if (count <= 1) {
            current.remove(product)
        } else {
            current[product] = count - 1
        }
        cart.value = current
    }

    fun clearCart() {
        cart.value = emptyMap()
    }

    fun checkoutCurrentCart() {
        val currentCart = cart.value
        if (currentCart.isEmpty()) return

        val totalAmount = currentCart.entries.sumOf { it.key.price * it.value }
        val names = currentCart.entries.joinToString(", ") { "${it.key.name} x${it.value}" }
        val orderId = "SKB-ORD-${Random.nextInt(50000, 99999)}"

        val newOrder = SimulatedOrder(
            id = orderId,
            date = "Today",
            itemsSummary = names,
            amount = totalAmount,
            status = "Processing",
            carrier = "Shiprocket (DTDC)",
            trackingNumber = "DTDC${Random.nextInt(1000000, 9999999)}",
            invoiceUrl = "#"
        )
        orders.value = listOf(newOrder) + orders.value
        clearCart()
    }

    // --- REPAIR ACTIONS ---
    fun createRepairTicket(
        customerName: String,
        phone: String,
        email: String,
        brand: String,
        model: String,
        issue: String,
        pickupRequired: Boolean,
        pickupAddress: String
    ) {
        viewModelScope.launch {
            val ticket = RepairTicket(
                customerName = customerName,
                customerPhone = phone,
                customerEmail = email,
                deviceBrand = brand,
                deviceModel = model,
                issueDescription = issue,
                pickupRequired = pickupRequired,
                pickupAddress = pickupAddress,
                status = "SUBMITTED"
            )
            repository.insertTicket(ticket)
        }
    }

    // --- BUYBACK ACTIONS ---
    fun submitBuyback(
        deviceType: String,
        brand: String,
        model: String,
        condition: String,
        estimatedValue: Double,
        customerName: String,
        customerPhone: String
    ) {
        viewModelScope.launch {
            val request = BuybackRequest(
                deviceType = deviceType,
                brand = brand,
                model = model,
                condition = condition,
                estimatedValue = estimatedValue,
                customerName = customerName,
                customerPhone = customerPhone,
                status = "QUOTE_GENERATED"
            )
            repository.insertBuyback(request)
        }
    }

    // --- ADMIN / ACTIONS ---
    fun assignEngineer(ticketId: Int, engineerName: String) {
        viewModelScope.launch {
            val all = repository.tickets.first()
            val target = all.firstOrNull { it.id == ticketId }
            if (target != null) {
                val updated = target.copy(assignedEngineer = engineerName, status = "IN_DIAGNOSTICS")
                repository.updateTicket(updated)
            }
        }
    }

    fun updateTicketProgress(ticketId: Int, status: String, notes: String, cost: Double) {
        viewModelScope.launch {
            val all = repository.tickets.first()
            val target = all.firstOrNull { it.id == ticketId }
            if (target != null) {
                val updated = target.copy(
                    status = status,
                    engineerNotes = notes,
                    estimatedCost = cost
                )
                repository.updateTicket(updated)
            }
        }
    }

    fun updateBuybackRequestStatus(buybackId: Int, newStatus: String) {
        viewModelScope.launch {
            val all = repository.buybacks.first()
            val target = all.firstOrNull { it.id == buybackId }
            if (target != null) {
                val updated = target.copy(status = newStatus)
                repository.updateBuyback(updated)
            }
        }
    }

    fun deleteTicket(id: Int) {
        viewModelScope.launch {
            repository.deleteTicketById(id)
        }
    }

    fun addProduct(
        name: String,
        category: String,
        brand: String,
        price: Double,
        specs: String,
        description: String,
        status: String
    ) {
        viewModelScope.launch {
            val p = Product(
                name = name,
                category = category,
                brand = brand,
                price = price,
                specs = specs,
                description = description,
                stockStatus = status
            )
            repository.insertProduct(p)
        }
    }

    fun removeProductFromDatabase(prod: Product) {
        viewModelScope.launch {
            repository.deleteProduct(prod)
        }
    }

    // --- GEMINI CONVERSATION ---
    fun sendAiChat(messageText: String) {
        if (messageText.isBlank()) return

        // Append user turn
        val currentHistory = _chatMessages.value
        val updatedHistory = currentHistory + (messageText to true)
        _chatMessages.value = updatedHistory
        isChatLoading.value = true

        viewModelScope.launch {
            try {
                // Call Gemini using the custom service helper
                val historyForModel = updatedHistory.drop(1) // exclude intro greeting
                val rawResponse = GeminiService.getTroubleshootResponse(messageText, historyForModel)
                
                _chatMessages.value = _chatMessages.value + (rawResponse to false)
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value + ("System Connection error: ${e.message}. Underneath security constraints restrict dynamic network lookup in restricted sandboxes. Check your API key." to false)
            } finally {
                isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            "Chat history cleared. 💻\nTell me what mechanical error or system flicker is occurring on your computer, and I will assist diagnosing." to false
        )
    }

    // --- SIMULATED CAREER SUBMISSION ---
    fun submitJobApplication(openingTitle: String, candidateName: String, experience: String, notes: String) {
        val app = CareerApplication(
            jobTitle = openingTitle,
            candidateName = candidateName,
            experience = experience,
            coverNotes = notes,
            status = "Reviewing"
        )
        submittedApplications.value = submittedApplications.value + app
    }
}

// --- DATA CLASSES FOR STATE SIMULATION ---

data class SimulatedOrder(
    val id: String,
    val date: String,
    val itemsSummary: String,
    val amount: Double,
    val status: String, // "Processing", "Shipped", "Delivered"
    val carrier: String, // "Delhivery", "Blue Dart", "DTDC"
    val trackingNumber: String,
    val invoiceUrl: String
)

data class CareerOpening(
    val title: String,
    val type: String, // "Full-time", "Part-time"
    val location: String,
    val requirements: String
)

data class CareerApplication(
    val jobTitle: String,
    val candidateName: String,
    val experience: String,
    val coverNotes: String,
    val status: String = "UNDER_REVIEW"
)
