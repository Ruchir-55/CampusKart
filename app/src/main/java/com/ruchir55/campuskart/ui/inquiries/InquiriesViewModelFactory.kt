package com.ruchir55.campuskart.ui.inquiries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ruchir55.campuskart.data.repository.InquiryRepository

class InquiriesViewModelFactory(
    private val repository: InquiryRepository = InquiryRepository()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InquiriesViewModel::class.java)) {
            return InquiriesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
