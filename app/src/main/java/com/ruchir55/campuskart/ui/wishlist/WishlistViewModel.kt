package com.ruchir55.campuskart.ui.wishlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.repository.WishlistRepository
import kotlinx.coroutines.launch

class WishlistViewModel(
    private val wishlistRepository: WishlistRepository = WishlistRepository()
) : ViewModel() {

    private val _wishlistItems = MutableLiveData<List<Listing>>()
    val wishlistItems: LiveData<List<Listing>> = _wishlistItems

    private val _wishlistedIds = MutableLiveData<Set<Long>>()
    val wishlistedIds: LiveData<Set<Long>> = _wishlistedIds

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty

    fun loadWishlist(userUid: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val list = wishlistRepository.getWishlistListings(userUid)
            val ids = wishlistRepository.getWishlistedIds(userUid)
            _wishlistItems.value = list
            _wishlistedIds.value = ids
            _isLoading.value = false
            _isEmpty.value = list.isEmpty()
        }
    }

    fun removeFromWishlist(userUid: String, listingId: Long) {
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(userUid, listingId)
            loadWishlist(userUid)
        }
    }
}
