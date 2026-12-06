package com.ruchir55.campuskart.data.repository

import com.ruchir55.campuskart.data.model.Inquiry
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InquiryRepository {

    companion object {
        private val sampleInquiries = mutableListOf(
            Inquiry(
                id = 1L,
                listingId = 1L,
                listingTitle = "TI-84 Plus CE Graphing Calculator",
                buyerId = "sample_buyer_1",
                buyerName = "Jordan Miller",
                sellerId = "sample_seller_1",
                sellerName = "Alex Rivera",
                message = "Hi, is this calculator still available? Can we meet at the Student Center tomorrow?",
                dateCreated = "May 20, 2026",
                isRentalInterest = true,
                requestedDurationDays = 30
            ),
            Inquiry(
                id = 2L,
                listingId = 2L,
                listingTitle = "Organic Chemistry 8th Ed",
                buyerId = "sample_buyer_2",
                buyerName = "Taylor Smith",
                sellerId = "sample_seller_1",
                sellerName = "Alex Rivera",
                message = "Would you accept $40 for the textbook? I can pick it up today at the library.",
                dateCreated = "May 21, 2026",
                isRentalInterest = false
            )
        )
    }

    suspend fun getSentInquiries(buyerId: String): List<Inquiry> {
        delay(150)
        if (buyerId.isEmpty()) return emptyList()
        return sampleInquiries.filter { it.buyerId == buyerId }
    }

    suspend fun getReceivedInquiries(sellerId: String): List<Inquiry> {
        delay(150)
        if (sellerId.isEmpty()) return emptyList()
        sampleInquiries.forEachIndexed { index, inquiry ->
            if (inquiry.sellerId == "sample_seller_1" && sellerId.isNotEmpty()) {
                sampleInquiries[index] = inquiry.copy(sellerId = sellerId)
            }
        }
        return sampleInquiries.filter { it.sellerId == sellerId }
    }

    suspend fun addInquiry(
        listingId: Long,
        listingTitle: String,
        buyerId: String,
        buyerName: String,
        sellerId: String,
        sellerName: String,
        message: String,
        isRentalInterest: Boolean,
        requestedDurationDays: Int?
    ): Inquiry {
        delay(200)
        val newId = (sampleInquiries.maxOfOrNull { it.id } ?: 0L) + 1L
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val todayStr = dateFormat.format(Date())

        val inquiry = Inquiry(
            id = newId,
            listingId = listingId,
            listingTitle = listingTitle,
            buyerId = buyerId,
            buyerName = buyerName,
            sellerId = sellerId,
            sellerName = sellerName,
            message = message,
            dateCreated = todayStr,
            isRentalInterest = isRentalInterest,
            requestedDurationDays = requestedDurationDays
        )
        sampleInquiries.add(0, inquiry)
        return inquiry
    }
}
