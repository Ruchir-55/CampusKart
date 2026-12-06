package com.ruchir55.campuskart.ui.inquiries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ruchir55.campuskart.data.model.Inquiry
import com.ruchir55.campuskart.data.repository.InquiryRepository
import kotlinx.coroutines.launch

class InquiriesViewModel(
    private val repository: InquiryRepository = InquiryRepository()
) : ViewModel() {

    private val _inquiries = MutableLiveData<List<Inquiry>>()
    val inquiries: LiveData<List<Inquiry>> = _inquiries

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty

    fun loadSentInquiries(userUid: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getSentInquiries(userUid)
            _inquiries.value = list
            _isLoading.value = false
            _isEmpty.value = list.isEmpty()
        }
    }

    fun loadReceivedInquiries(userUid: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getReceivedInquiries(userUid)
            _inquiries.value = list
            _isLoading.value = false
            _isEmpty.value = list.isEmpty()
        }
    }
}
