package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Laptop", "Desktop", "Spare Part", "Accessory"
    val brand: String, // "Dell", "HP", "Lenovo", "Acer", "ASUS", "Apple", "Generics"
    val price: Double,
    val specs: String, // Spec list separated by commas
    val description: String,
    val stockStatus: String, // "In Stock", "Low Stock", "Out of Stock"
    val imageRes: String = "ic_laptop", // fallback image marker
    val isFeatured: Boolean = false
)

@Entity(tableName = "repair_tickets")
data class RepairTicket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val deviceBrand: String,
    val deviceModel: String,
    val issueDescription: String,
    val status: String = "SUBMITTED", // "SUBMITTED", "IN_DIAGNOSTICS", "REPAIRED", "COMPLETED"
    val assignedEngineer: String = "Unassigned", // "Rahul (Apple Certified)", "Vikram (Desktop Guru)", "Priya (Motherboard Expert)"
    val engineerNotes: String = "",
    val estimatedCost: Double = 0.0,
    val pickupRequired: Boolean = false,
    val pickupAddress: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "buyback_requests")
data class BuybackRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val deviceType: String, // "Laptop", "Desktop"
    val brand: String,
    val model: String,
    val condition: String, // "Excellent", "Good", "Fair", "Faulty"
    val estimatedValue: Double,
    val customerName: String,
    val customerPhone: String,
    val status: String = "QUOTE_GENERATED", // "QUOTE_GENERATED", "PICKUP_SCHEDULED", "RECEIVED", "PAID"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "blog_posts")
data class BlogPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Repair Guides", "Buying Guides", "Tech News"
    val content: String,
    val author: String = "SKB Tech Lab",
    val readTime: String = "5 min read",
    val timestamp: Long = System.currentTimeMillis()
)
