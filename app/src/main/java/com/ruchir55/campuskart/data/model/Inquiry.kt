package com.ruchir55.campuskart.data.model

data class Inquiry(
    val id: Long,
    val listingId: Long,
    val listingTitle: String,
    val buyerId: String,
    val buyerName: String,
    val sellerId: String,
    val sellerName: String,
    val message: String,
    val dateCreated: String,
    val isRentalInterest: Boolean = false,
    val requestedDurationDays: Int? = null
)
