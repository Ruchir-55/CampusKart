package com.ruchir55.campuskart.data.repository

import com.ruchir55.campuskart.data.model.Listing
import kotlinx.coroutines.delay

class WishlistRepository(
    private val listingRepository: ListingRepository = ListingRepository()
) {
    companion object {
        private val userWishlists = mutableMapOf<String, MutableSet<Long>>()
    }

    suspend fun isWishlisted(userUid: String, listingId: Long): Boolean {
        if (userUid.isEmpty()) return false
        return userWishlists[userUid]?.contains(listingId) == true
    }

    suspend fun toggleWishlist(userUid: String, listingId: Long): Boolean {
        if (userUid.isEmpty()) return false
        val set = userWishlists.getOrPut(userUid) { mutableSetOf() }
        val isWishlisted = if (set.contains(listingId)) {
            set.remove(listingId)
            false
        } else {
            set.add(listingId)
            true
        }
        return isWishlisted
    }

    suspend fun getWishlistListings(userUid: String): List<Listing> {
        delay(150)
        if (userUid.isEmpty()) return emptyList()
        val wishlistedIds = userWishlists[userUid] ?: return emptyList()
        val allListings = listingRepository.getListings()
        return allListings.filter { wishlistedIds.contains(it.id) }
    }

    suspend fun getWishlistedIds(userUid: String): Set<Long> {
        if (userUid.isEmpty()) return emptySet()
        return userWishlists[userUid]?.toSet() ?: emptySet()
    }
}
