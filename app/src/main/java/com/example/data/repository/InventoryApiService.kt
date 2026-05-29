package com.example.data.repository

import com.example.data.entity.CarEntity
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

// Retrofit interface representing real-time official agency/dealership specs inventory sync
interface MercedesInventoryApi {
    @GET
    suspend fun getOfficialInventory(@Url url: String): List<InventoryCarDto>
}

// Data Transfer Object matching Mercedes global catalog spec standard
data class InventoryCarDto(
    val id: String,
    val name: String,
    val year: Int,
    val price: Double,
    val condition: String,
    val commissionRate: Double,
    val engine: String,
    val horsepower: Int,
    val transmission: String,
    val externalLink: String,
    val isFeatured: Boolean,
    val accentColorHex: String
)

object InventoryClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://raw.githubusercontent.com/") // Base CDN URL for standard Mercedes feed endpoints
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val apiService: MercedesInventoryApi = retrofit.create(MercedesInventoryApi::class.java)
}
