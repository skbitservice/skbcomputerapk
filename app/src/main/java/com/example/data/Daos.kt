package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()
}

@Dao
interface RepairTicketDao {
    @Query("SELECT * FROM repair_tickets ORDER BY timestamp DESC")
    fun getAllTickets(): Flow<List<RepairTicket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: RepairTicket)

    @Update
    suspend fun updateTicket(ticket: RepairTicket)

    @Query("DELETE FROM repair_tickets WHERE id = :id")
    suspend fun deleteTicketById(id: Int)
}

@Dao
interface BuybackDao {
    @Query("SELECT * FROM buyback_requests ORDER BY timestamp DESC")
    fun getAllBuybacks(): Flow<List<BuybackRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuyback(request: BuybackRequest)

    @Update
    suspend fun updateBuyback(request: BuybackRequest)
}

@Dao
interface BlogPostDao {
    @Query("SELECT * FROM blog_posts ORDER BY timestamp DESC")
    fun getAllBlogs(): Flow<List<BlogPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlog(post: BlogPost)

    @Delete
    suspend fun deleteBlog(post: BlogPost)

    @Query("DELETE FROM blog_posts")
    suspend fun deleteAllBlogs()
}
