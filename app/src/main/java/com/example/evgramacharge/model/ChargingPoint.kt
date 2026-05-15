package com.example.evgramacharge.model

import java.util.UUID

data class ChargingPoint(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val location: String,
    val socketType: String,
    val pricePerHour: Double,
    val batteriesAvailable: Int,
    val distance: String = "1.2 km",
    var isOnline: Boolean = true
)

data class Booking(
    val id: String = UUID.randomUUID().toString(),
    val chargingPointId: String,
    val chargingPointName: String,
    val date: String,
    val timeSlot: String,
    val totalPrice: Double
)
