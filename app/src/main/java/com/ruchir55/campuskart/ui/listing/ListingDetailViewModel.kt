package com.ruchir55.campuskart.ui.listing

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.repository.ListingRepository
import com.ruchir55.campuskart.data.repository.WishlistRepository
import kotlinx.coroutines.launch

class ListingDetailViewModel(
    private val repository: ListingRepository = ListingRepository(),
    private val wishlistRepository: WishlistRepository = WishlistRepository()
) : ViewModel() {

    private val _listing = MutableLiveData<Listing?>()
    val listing: LiveData<Listing?> = _listing

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isWishlisted = MutableLiveData<Boolean>()
    val isWishlisted: LiveData<Boolean> = _isWishlisted

    fun loadListing(id: Long) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getListingById(id)
            _listing.value = result
            _isLoading.value = false
        }
    }

    fun checkWishlistStatus(userUid: String, listingId: Long) {
        viewModelScope.launch {
            _isWishlisted.value = wishlistRepository.isWishlisted(userUid, listingId)
        }
    }

    fun toggleWishlist(userUid: String, listingId: Long) {
        viewModelScope.launch {
            val status = wishlistRepository.toggleWishlist(userUid, listingId)
            _isWishlisted.value = status
        }
    }

    fun markAsSold(id: Long) {
        viewModelScope.launch {
            repository.markAsSold(id)
            loadListing(id)
        }
    }

    fun deleteListing(id: Long) {
        viewModelScope.launch {
            repository.deleteListing(id)
            _listing.value = null
        }
    }
}
