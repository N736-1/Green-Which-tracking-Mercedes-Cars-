package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.entity.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AffiliateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    val cars: StateFlow<List<CarEntity>>
    val cartItems: StateFlow<List<CartItemEntity>>
    val testDrives: StateFlow<List<TestDriveEntity>>
    val orders: StateFlow<List<OrderEntity>>
    val payouts: StateFlow<List<PayoutTransactionEntity>>
    val leads: StateFlow<List<LeadEntity>>

    // Dynamic stats derived from streams
    val walletStats: StateFlow<WalletStats>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)

        // Seed on startup
        viewModelScope.launch {
            repository.seedCarsIfEmpty()
        }

        cars = repository.allCars
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        cartItems = repository.cartItems
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        testDrives = repository.allTestDrives
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        orders = repository.allOrders
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        payouts = repository.allPayouts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        leads = repository.allLeads
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Calculate wallet statistics combine flows
        walletStats = combine(orders, payouts) { currentOrders, currentPayouts ->
            var lifetimePotential = 0.0
            var confirmedApproved = 0.0
            var activeUnderReview = 0.0

            for (order in currentOrders) {
                lifetimePotential += order.totalCommissionEarned
                if (order.status == "COMPLETED") {
                    confirmedApproved += order.totalCommissionEarned
                } else if (order.status == "UNDER_REVIEW") {
                    activeUnderReview += order.totalCommissionEarned
                }
            }

            var totalWithdrawn = 0.0
            for (payout in currentPayouts) {
                // If is completed or pending, subtract it from available balance
                if (payout.status == "COMPLETED" || payout.status == "PENDING") {
                    totalWithdrawn += payout.amount
                }
            }

            val available = (confirmedApproved - totalWithdrawn).coerceAtLeast(0.0)

            WalletStats(
                lifetimePotential = lifetimePotential,
                confirmedApproved = confirmedApproved,
                activeUnderReview = activeUnderReview,
                totalWithdrawn = totalWithdrawn,
                availableBalance = available
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WalletStats())
    }

    // Interactive actions
    fun addToCart(car: CarEntity) {
        viewModelScope.launch {
            repository.addToCart(car)
        }
    }

    fun updateCartQty(carId: String, q: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(carId, q)
        }
    }

    fun removeFromCart(carId: String) {
        viewModelScope.launch {
            repository.removeFromCart(carId)
        }
    }

    fun placeReferralOrder(
        name: String,
        email: String,
        gateway: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.placeOrder(name, email, gateway)
            onComplete(result)
        }
    }

    fun scheduleTestDrive(
        carId: String,
        carName: String,
        clientName: String,
        clientPhone: String,
        dateTime: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.scheduleTestDrive(carId, carName, clientName, clientPhone, dateTime, notes)
        }
    }

    fun cancelTestDrive(id: Long) {
        viewModelScope.launch {
            repository.updateTestDriveStatus(id, "CANCELLED")
        }
    }

    fun deleteTestDrive(id: Long) {
        viewModelScope.launch {
            repository.deleteTestDrive(id)
        }
    }

    fun completeTestDrive(id: Long) {
        viewModelScope.launch {
            repository.updateTestDriveStatus(id, "COMPLETED")
        }
    }

    fun withdrawCommission(
        amount: Double,
        gateway: String,
        targetAccount: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            if (amount <= 0 || amount > walletStats.value.availableBalance) {
                onComplete(false)
                return@launch
            }
            repository.requestPayout(amount, gateway, targetAccount)
            onComplete(true)
        }
    }

    // Lead operations
    fun addLead(
        name: String,
        phone: String,
        email: String,
        status: String,
        carId: String = "",
        carName: String = "",
        notes: String = "",
        followUpDate: String = ""
    ) {
        viewModelScope.launch {
            val lead = LeadEntity(
                name = name,
                phone = phone,
                email = email,
                status = status,
                interestCarId = carId,
                interestCarName = carName,
                lastInteractionNotes = notes,
                followUpDate = followUpDate
            )
            repository.insertLead(lead)
        }
    }

    fun updateLeadStatus(id: Long, status: String) {
        viewModelScope.launch {
            repository.updateLeadStatus(id, status)
        }
    }

    fun updateLeadInteraction(lead: LeadEntity, notes: String, followUpDate: String) {
        viewModelScope.launch {
            val updated = lead.copy(
                lastInteractionNotes = notes,
                followUpDate = followUpDate
            )
            repository.insertLead(updated)
        }
    }

    fun deleteLead(id: Long) {
        viewModelScope.launch {
            repository.deleteLead(id)
        }
    }

    // Real-time synchronization trigger
    fun syncInventory(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.syncLiveInventory()
            onResult(result)
        }
    }
}

data class WalletStats(
    val lifetimePotential: Double = 0.0,
    val confirmedApproved: Double = 0.0,
    val activeUnderReview: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val availableBalance: Double = 0.0
)
