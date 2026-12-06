package com.ruchir55.campuskart.ui.listing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ruchir55.campuskart.data.repository.ListingRepository

class MyListingsViewModelFactory(
    private val repository: ListingRepository = ListingRepository()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyListingsViewModel::class.java)) {
            return MyListingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
