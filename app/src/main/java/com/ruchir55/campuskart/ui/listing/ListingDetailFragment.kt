package com.ruchir55.campuskart.ui.listing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.ListingType
import com.ruchir55.campuskart.databinding.FragmentListingDetailBinding
import java.util.Locale

class ListingDetailFragment : Fragment() {

    private var _binding: FragmentListingDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ListingDetailViewModel by viewModels { ListingDetailViewModelFactory() }
    private var currentListingId: Long = 0L
    private var currentUserUid: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListingDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentListingId = arguments?.getLong("listingId") ?: 0L
        currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        setupWishlistButton()
        observeViewModel()

        if (currentListingId > 0L) {
            viewModel.loadListing(currentListingId)
            if (currentUserUid.isNotEmpty()) {
                viewModel.checkWishlistStatus(currentUserUid, currentListingId)
            }
        }
    }

    private fun setupWishlistButton() {
        binding.wishlistButton.setOnClickListener {
            if (currentUserUid.isNotEmpty() && currentListingId > 0L) {
                viewModel.toggleWishlist(currentUserUid, currentListingId)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isWishlisted.observe(viewLifecycleOwner) { isWishlisted ->
            val iconRes = if (isWishlisted) R.drawable.ic_heart_filled else R.drawable.ic_heart_outlined
            binding.wishlistButton.setIconResource(iconRes)
        }

        viewModel.listing.observe(viewLifecycleOwner) { listing ->
            if (listing != null) {
                binding.detailTitle.text = listing.title
                binding.detailPrice.text = String.format(Locale.US, "$%.2f", listing.price)
                binding.detailTypeBadge.text = listing.listingType.displayName
                binding.detailConditionBadge.text = listing.condition.displayName
                binding.detailCategoryBadge.text = listing.category.displayName
                binding.detailSeller.text = getString(R.string.seller_label, listing.sellerName)
                binding.detailDescription.text = listing.description

                Glide.with(this)
                    .load(listing.imageUrl)
                    .placeholder(R.drawable.ic_listing_placeholder)
                    .error(R.drawable.ic_listing_placeholder)
                    .into(binding.detailImage)

                if ((listing.listingType == ListingType.RENT || listing.listingType == ListingType.BOTH) &&
                    listing.rentalPrice != null && listing.rentalDurationDays != null
                ) {
                    binding.rentalCard.visibility = View.VISIBLE
                    val rentalPriceStr = String.format(Locale.US, "$%.2f", listing.rentalPrice)
                    binding.detailRentalText.text = getString(
                        R.string.rental_summary,
                        rentalPriceStr,
                        listing.rentalDurationDays
                    )
                } else {
                    binding.rentalCard.visibility = View.GONE
                }

                if (currentUserUid.isNotEmpty() && listing.ownerUid == currentUserUid) {
                    binding.ownerActionsContainer.visibility = View.VISIBLE
                    binding.contactButton.visibility = View.GONE
                    binding.soldButton.visibility = if (listing.isAvailable) View.VISIBLE else View.GONE

                    binding.editButton.setOnClickListener {
                        findNavController().navigate(
                            R.id.listingFormFragment,
                            bundleOf("listingId" to listing.id)
                        )
                    }

                    binding.soldButton.setOnClickListener {
                        showSoldConfirmationDialog(listing.id)
                    }

                    binding.deleteButton.setOnClickListener {
                        showDeleteConfirmationDialog(listing.id)
                    }
                } else {
                    binding.ownerActionsContainer.visibility = View.GONE
                    binding.contactButton.visibility = View.VISIBLE

                    binding.contactButton.setOnClickListener {
                        findNavController().navigate(
                            R.id.sendInquiryFragment,
                            bundleOf("listingId" to listing.id)
                        )
                    }
                }
            } else {
                Toast.makeText(requireContext(), R.string.listing_not_found, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun showSoldConfirmationDialog(id: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.sold_confirm_title)
            .setMessage(R.string.sold_confirm_message)
            .setPositiveButton(R.string.yes) { _, _ ->
                viewModel.markAsSold(id)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun showDeleteConfirmationDialog(id: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setPositiveButton(R.string.yes) { _, _ ->
                viewModel.deleteListing(id)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
