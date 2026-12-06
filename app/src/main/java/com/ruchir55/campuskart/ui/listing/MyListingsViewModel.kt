package com.ruchir55.campuskart.ui.listing

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.repository.ListingRepository
import kotlinx.coroutines.launch

class MyListingsViewModel(
    private val repository: ListingRepository = ListingRepository()
) : ViewModel() {

    private val _myListings = MutableLiveData<List<Listing>>()
    val myListings: LiveData<List<Listing>> = _myListings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty

    fun loadMyListings(userUid: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getMyListings(userUid)
            _myListings.value = list
            _isLoading.value = false
            _isEmpty.value = list.isEmpty()
        }
    }

    fun markAsSold(id: Long, userUid: String) {
        viewModelScope.launch {
            repository.markAsSold(id)
            loadMyListings(userUid)
        }
    }

    fun deleteListing(id: Long, userUid: String) {
        viewModelScope.launch {
            repository.deleteListing(id)
            loadMyListings(userUid)
        }
    }
}
