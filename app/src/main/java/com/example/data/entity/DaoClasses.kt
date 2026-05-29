package com.example.data.entity

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {
    @Query("SELECT * FROM cars ORDER BY isFeatured DESC, name ASC")
    fun getAllCars(): Flow<List<CarEntity>>

    @Query("SELECT * FROM cars WHERE id = :id LIMIT 1")
    suspend fun getCarById(id: String): CarEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCars(cars: List<CarEntity>)
}

@Dao
interface TestDriveDao {
    @Query("SELECT * FROM test_drives ORDER BY id DESC")
    fun getAllTestDrives(): Flow<List<TestDriveEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestDrive(testDrive: TestDriveEntity)

    @Query("UPDATE test_drives SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM test_drives WHERE id = :id")
    suspend fun deleteTestDrive(id: Long)
}

@Dao
interface CartItemDao {
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE carId = :carId")
    suspend fun updateQuantity(carId: String, quantity: Int)

    @Query("DELETE FROM cart_items WHERE carId = :carId")
    suspend fun removeCartItem(carId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Long, status: String)
}

@Dao
interface PayoutTransactionDao {
    @Query("SELECT * FROM payout_transactions ORDER BY timestamp DESC")
    fun getAllPayouts(): Flow<List<PayoutTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayout(payout: PayoutTransactionEntity): Long
}
