package com.ruchir55.campuskart.ui.inquiries

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.ListingType
import com.ruchir55.campuskart.databinding.FragmentSendInquiryBinding

class SendInquiryFragment : Fragment() {

    private var _binding: FragmentSendInquiryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SendInquiryViewModel by viewModels { SendInquiryViewModelFactory() }
    private var listingId: Long = 0L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSendInquiryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        listingId = arguments?.getLong("listingId") ?: 0L

        setupRentalCheckbox()
        setupSubmitButton()
        observeViewModel()

        if (listingId > 0L) {
            viewModel.loadListing(listingId)
        }
    }

    private fun setupRentalCheckbox() {
        binding.rentalCheckbox.setOnCheckedChangeListener { _, isChecked ->
            binding.requestedDurationLayout.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
    }

    private fun setupSubmitButton() {
        binding.submitButton.setOnClickListener {
            binding.formError.visibility = View.GONE

            val currentUser = FirebaseAuth.getInstance().currentUser
            val buyerId = currentUser?.uid.orEmpty()
            val buyerName = currentUser?.displayName.takeIf { !it.isNullOrBlank() }
                ?: currentUser?.email?.substringBefore("@")
                ?: "Campus Buyer"

            val message = binding.messageInput.text?.toString().orEmpty()
            val isRental = binding.rentalCheckbox.isChecked
            val durationText = binding.requestedDurationInput.text?.toString().orEmpty()

            viewModel.sendInquiry(
                buyerId = buyerId,
                buyerName = buyerName,
                message = message,
                isRentalInterest = isRental,
                requestedDurationText = durationText
            )
        }
    }

    private fun observeViewModel() {
        viewModel.listing.observe(viewLifecycleOwner) { listing ->
            if (listing != null) {
                binding.listingTitle.text = listing.title
                binding.sellerName.text = getString(R.string.seller_label, listing.sellerName)

                val isRentalAvailable = listing.listingType == ListingType.RENT || listing.listingType == ListingType.BOTH
                binding.rentalSection.visibility = if (isRentalAvailable) View.VISIBLE else View.GONE
            }
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                is SendInquiryState.Idle -> showLoading(false)
                is SendInquiryState.Loading -> showLoading(true)
                is SendInquiryState.Success -> {
                    showLoading(false)
                    Toast.makeText(requireContext(), "Inquiry sent to seller!", Toast.LENGTH_SHORT).show()
                    viewModel.resetState()
                    findNavController().popBackStack()
                }
                is SendInquiryState.Error -> {
                    showLoading(false)
                    binding.formError.text = getString(state.messageResId)
                    binding.formError.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.submitButton.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
