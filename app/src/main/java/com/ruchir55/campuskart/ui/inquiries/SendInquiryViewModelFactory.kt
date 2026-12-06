package com.ruchir55.campuskart.ui.inquiries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ruchir55.campuskart.data.repository.InquiryRepository
import com.ruchir55.campuskart.data.repository.ListingRepository

class SendInquiryViewModelFactory(
    private val listingRepository: ListingRepository = ListingRepository(),
    private val inquiryRepository: InquiryRepository = InquiryRepository()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SendInquiryViewModel::class.java)) {
            return SendInquiryViewModel(listingRepository, inquiryRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
