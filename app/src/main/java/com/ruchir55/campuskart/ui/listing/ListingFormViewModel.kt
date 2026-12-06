package com.ruchir55.campuskart.ui.listing

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.Category
import com.ruchir55.campuskart.data.model.Condition
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.model.ListingType
import com.ruchir55.campuskart.data.repository.ListingRepository
import kotlinx.coroutines.launch

sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    data class Success(val listing: Listing) : FormState()
    data class Error(val messageResId: Int) : FormState()
}

class ListingFormViewModel(
    private val repository: ListingRepository = ListingRepository()
) : ViewModel() {

    private val _formState = MutableLiveData<FormState>(FormState.Idle)
    val formState: LiveData<FormState> = _formState

    private val _editingListing = MutableLiveData<Listing?>()
    val editingListing: LiveData<Listing?> = _editingListing

    fun loadListingForEdit(id: Long) {
        if (id <= 0L) return
        _formState.value = FormState.Loading
        viewModelScope.launch {
            val existing = repository.getListingById(id)
            if (existing != null) {
                _editingListing.value = existing
                _formState.value = FormState.Idle
            } else {
                _formState.value = FormState.Error(R.string.listing_not_found)
            }
        }
    }

    fun saveListing(
        existingId: Long,
        title: String,
        description: String,
        category: Category?,
        condition: Condition?,
        listingType: ListingType,
        salePriceText: String,
        rentalPriceText: String,
        rentalDurationText: String,
        imageUriString: String?,
        sellerName: String
    ) {
        val trimmedTitle = title.trim()
        val trimmedDesc = description.trim()

        if (trimmedTitle.isEmpty()) {
            _formState.value = FormState.Error(R.string.required_title)
            return
        }

        if (trimmedDesc.isEmpty()) {
            _formState.value = FormState.Error(R.string.required_description)
            return
        }

        if (category == null || category == Category.ALL) {
            _formState.value = FormState.Error(R.string.required_category)
            return
        }

        if (condition == null) {
            _formState.value = FormState.Error(R.string.required_condition)
            return
        }

        var salePrice = 0.0
        if (listingType == ListingType.SALE || listingType == ListingType.BOTH) {
            val parsed = salePriceText.toDoubleOrNull()
            if (parsed == null || parsed < 0.0) {
                _formState.value = FormState.Error(R.string.invalid_price)
                return
            }
            salePrice = parsed
        }

        var rentalPrice: Double? = null
        var rentalDuration: Int? = null
        if (listingType == ListingType.RENT || listingType == ListingType.BOTH) {
            val parsedRentalPrice = rentalPriceText.toDoubleOrNull()
            if (parsedRentalPrice == null || parsedRentalPrice < 0.0) {
                _formState.value = FormState.Error(R.string.invalid_rental_price)
                return
            }
            rentalPrice = parsedRentalPrice

            val parsedDuration = rentalDurationText.toIntOrNull()
            if (parsedDuration == null || parsedDuration < 1) {
                _formState.value = FormState.Error(R.string.invalid_rental_duration)
                return
            }
            rentalDuration = parsedDuration
        }

        val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        _formState.value = FormState.Loading
        viewModelScope.launch {
            if (existingId > 0L) {
                val current = _editingListing.value
                val updatedUrl = if (!imageUriString.isNullOrEmpty()) imageUriString else (current?.imageUrl ?: "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600&auto=format&fit=crop")
                val updatedListing = Listing(
                    id = existingId,
                    title = trimmedTitle,
                    description = trimmedDesc,
                    price = salePrice,
                    category = category,
                    condition = condition,
                    listingType = listingType,
                    imageUrl = updatedUrl,
                    sellerName = sellerName,
                    rentalPrice = rentalPrice,
                    rentalDurationDays = rentalDuration,
                    isAvailable = current?.isAvailable ?: true,
                    ownerUid = current?.ownerUid.takeIf { !it.isNullOrEmpty() } ?: currentUserUid
                )
                repository.updateListing(updatedListing)
                _formState.value = FormState.Success(updatedListing)
            } else {
                val imageUrl = if (!imageUriString.isNullOrEmpty()) {
                    imageUriString
                } else {
                    "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600&auto=format&fit=crop"
                }
                val newListing = Listing(
                    id = 0L,
                    title = trimmedTitle,
                    description = trimmedDesc,
                    price = salePrice,
                    category = category,
                    condition = condition,
                    listingType = listingType,
                    imageUrl = imageUrl,
                    sellerName = sellerName,
                    rentalPrice = rentalPrice,
                    rentalDurationDays = rentalDuration,
                    isAvailable = true,
                    ownerUid = currentUserUid
                )
                val created = repository.addListing(newListing)
                _formState.value = FormState.Success(created)
            }
        }
    }

    fun resetState() {
        _formState.value = FormState.Idle
    }
}
