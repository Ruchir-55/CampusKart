package com.ruchir55.campuskart.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.data.model.Category
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.repository.ListingRepository
import com.ruchir55.campuskart.data.repository.WishlistRepository
import kotlinx.coroutines.launch

class ListingViewModel(
    private val repository: ListingRepository = ListingRepository(),
    private val wishlistRepository: WishlistRepository = WishlistRepository()
) : ViewModel() {

    private val allListings = mutableListOf<Listing>()

    private val _listings = MutableLiveData<List<Listing>>()
    val listings: LiveData<List<Listing>> = _listings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty

    private val _wishlistedIds = MutableLiveData<Set<Long>>()
    val wishlistedIds: LiveData<Set<Long>> = _wishlistedIds

    var currentQuery: String = ""
        private set

    var currentCategory: Category = Category.ALL
        private set

    var minPriceFilter: Double? = null
        private set

    var maxPriceFilter: Double? = null
        private set

    fun loadListings() {
        _isLoading.value = true
        viewModelScope.launch {
            val fetched = repository.getListings()
            allListings.clear()
            allListings.addAll(fetched)
            _isLoading.value = false
            applyFilters()
        }
    }

    fun loadWishlistedIds(userUid: String) {
        viewModelScope.launch {
            val ids = wishlistRepository.getWishlistedIds(userUid)
            _wishlistedIds.value = ids
        }
    }

    fun toggleWishlist(userUid: String, listingId: Long) {
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(userUid, listingId)
            loadWishlistedIds(userUid)
        }
    }

    fun search(query: String) {
        currentQuery = query.trim()
        applyFilters()
    }

    fun selectCategory(category: Category) {
        currentCategory = category
        applyFilters()
    }

    fun setPriceRange(minPrice: Double?, maxPrice: Double?) {
        minPriceFilter = minPrice
        maxPriceFilter = maxPrice
        applyFilters()
    }

    fun clearFilters() {
        currentQuery = ""
        currentCategory = Category.ALL
        minPriceFilter = null
        maxPriceFilter = null
        applyFilters()
    }

    fun hasActiveFilters(): Boolean {
        return currentCategory != Category.ALL || minPriceFilter != null || maxPriceFilter != null
    }

    private fun applyFilters() {
        val filtered = allListings.filter { item ->
            val matchesQuery = currentQuery.isEmpty() ||
                    item.title.contains(currentQuery, ignoreCase = true) ||
                    item.description.contains(currentQuery, ignoreCase = true)
            val matchesCategory = currentCategory == Category.ALL || item.category == currentCategory
            val matchesMinPrice = minPriceFilter == null || item.price >= minPriceFilter!!
            val matchesMaxPrice = maxPriceFilter == null || item.price <= maxPriceFilter!!

            matchesQuery && matchesCategory && matchesMinPrice && matchesMaxPrice
        }
        _listings.value = filtered
        _isEmpty.value = filtered.isEmpty()
    }
}
