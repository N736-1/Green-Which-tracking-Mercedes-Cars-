package com.example.data.entity

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String,
    val status: String, // "CONTACTED", "INTERESTED", "CLOSED"
    val interestCarId: String = "",
    val interestCarName: String = "",
    val lastInteractionNotes: String = "",
    val followUpDate: String = "", // e.g. "YYYY-MM-DD"
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface LeadDao {
    @Query("SELECT * FROM leads ORDER BY timestamp DESC")
    fun getAllLeads(): Flow<List<LeadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity): Long

    @Query("UPDATE leads SET status = :status WHERE id = :id")
    suspend fun updateLeadStatus(id: Long, status: String)

    @Query("DELETE FROM leads WHERE id = :id")
    suspend fun deleteLead(id: Long)
}
