package com.ruchir55.campuskart.ui.inquiries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.Inquiry
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.repository.InquiryRepository
import com.ruchir55.campuskart.data.repository.ListingRepository
import kotlinx.coroutines.launch

sealed class SendInquiryState {
    object Idle : SendInquiryState()
    object Loading : SendInquiryState()
    data class Success(val inquiry: Inquiry) : SendInquiryState()
    data class Error(val messageResId: Int) : SendInquiryState()
}

class SendInquiryViewModel(
    private val listingRepository: ListingRepository = ListingRepository(),
    private val inquiryRepository: InquiryRepository = InquiryRepository()
) : ViewModel() {

    private val _listing = MutableLiveData<Listing?>()
    val listing: LiveData<Listing?> = _listing

    private val _state = MutableLiveData<SendInquiryState>(SendInquiryState.Idle)
    val state: LiveData<SendInquiryState> = _state

    fun loadListing(id: Long) {
        viewModelScope.launch {
            _listing.value = listingRepository.getListingById(id)
        }
    }

    fun sendInquiry(
        buyerId: String,
        buyerName: String,
        message: String,
        isRentalInterest: Boolean,
        requestedDurationText: String
    ) {
        if (buyerId.isEmpty()) {
            _state.value = SendInquiryState.Error(R.string.unauthorized)
            return
        }

        val currentListing = _listing.value
        if (currentListing == null) {
            _state.value = SendInquiryState.Error(R.string.listing_not_found)
            return
        }

        if (currentListing.ownerUid == buyerId) {
            _state.value = SendInquiryState.Error(R.string.own_listing_inquiry)
            return
        }

        val trimmedMsg = message.trim()
        if (trimmedMsg.isEmpty()) {
            _state.value = SendInquiryState.Error(R.string.message_required)
            return
        }

        var requestedDuration: Int? = null
        if (isRentalInterest) {
            val parsedDuration = requestedDurationText.toIntOrNull()
            if (parsedDuration == null || parsedDuration < 1) {
                _state.value = SendInquiryState.Error(R.string.invalid_requested_duration)
                return
            }
            requestedDuration = parsedDuration
        }

        _state.value = SendInquiryState.Loading
        viewModelScope.launch {
            val created = inquiryRepository.addInquiry(
                listingId = currentListing.id,
                listingTitle = currentListing.title,
                buyerId = buyerId,
                buyerName = buyerName,
                sellerId = currentListing.ownerUid.ifEmpty { "sample_seller_1" },
                sellerName = currentListing.sellerName,
                message = trimmedMsg,
                isRentalInterest = isRentalInterest,
                requestedDurationDays = requestedDuration
            )
            _state.value = SendInquiryState.Success(created)
        }
    }

    fun resetState() {
        _state.value = SendInquiryState.Idle
    }
}
