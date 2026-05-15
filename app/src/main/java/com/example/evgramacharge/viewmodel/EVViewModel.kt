package com.example.evgramacharge.viewmodel

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.evgramacharge.model.Booking
import com.example.evgramacharge.model.ChargingPoint

class EVViewModel : ViewModel() {
    // Master list of charging points using mutableStateListOf for reactivity
    private val _chargingPoints = mutableStateListOf(
        ChargingPoint(name = "Ravi's Kirana Store", location = "Hassan Road", socketType = "15A", pricePerHour = 40.0, batteriesAvailable = 3, distance = "0.8 km"),
        ChargingPoint(name = "Patel Auto Works", location = "Main Bazaar", socketType = "15A", pricePerHour = 50.0, batteriesAvailable = 5, distance = "1.5 km"),
        ChargingPoint(name = "Green Home Stay", location = "Village Outskirts", socketType = "5A", pricePerHour = 25.0, batteriesAvailable = 2, distance = "2.3 km"),
        ChargingPoint(name = "Farmer's Hub", location = "Mandya Highway", socketType = "15A", pricePerHour = 45.0, batteriesAvailable = 8, distance = "3.1 km")
    )
    val chargingPoints: List<ChargingPoint> get() = _chargingPoints

    // Reactive list of online points for the User Home Screen
    val onlineChargingPoints = derivedStateOf {
        _chargingPoints.filter { it.isOnline }
    }

    // Current Host (simulation for the dashboard)
    var currentHost = mutableStateOf<ChargingPoint?>(null)
        private set

    // User's booking history
    val userBookings = mutableStateListOf<Booking>()

    fun registerHost(name: String, location: String, socketType: String, price: Double, batteries: Int) {
        val newHost = ChargingPoint(
            name = name,
            location = location,
            socketType = socketType,
            pricePerHour = price,
            batteriesAvailable = batteries,
            distance = "0.0 km"
        )
        _chargingPoints.add(newHost)
        currentHost.value = newHost
    }

    fun toggleHostStatus(hostId: String) {
        val index = _chargingPoints.indexOfFirst { it.id == hostId }
        if (index != -1) {
            val host = _chargingPoints[index]
            // Update the item in the list to trigger reactivity
            _chargingPoints[index] = host.copy(isOnline = !host.isOnline)
            
            // Sync current host state if applicable
            if (currentHost.value?.id == hostId) {
                currentHost.value = _chargingPoints[index]
            }
        }
    }

    fun bookSlot(chargingPoint: ChargingPoint, date: String, timeSlot: String) {
        val booking = Booking(
            chargingPointId = chargingPoint.id,
            chargingPointName = chargingPoint.name,
            date = date,
            timeSlot = timeSlot,
            totalPrice = chargingPoint.pricePerHour
        )
        userBookings.add(booking)
    }
}
