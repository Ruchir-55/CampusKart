package com.ruchir55.campuskart.ui.wishlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.databinding.FragmentWishlistBinding
import com.ruchir55.campuskart.ui.home.ListingAdapter

class WishlistFragment : Fragment() {

    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WishlistViewModel by viewModels { WishlistViewModelFactory() }
    private lateinit var adapter: ListingAdapter

    private var currentUserUid: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        setupRecyclerView()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        if (currentUserUid.isNotEmpty()) {
            viewModel.loadWishlist(currentUserUid)
        }
    }

    private fun setupRecyclerView() {
        adapter = ListingAdapter(
            onListingClick = { listing ->
                findNavController().navigate(
                    R.id.listingDetailFragment,
                    bundleOf("listingId" to listing.id)
                )
            },
            onWishlistClick = { listing ->
                if (currentUserUid.isNotEmpty()) {
                    viewModel.removeFromWishlist(currentUserUid, listing.id)
                }
            }
        )
        binding.listings.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.listings.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.wishlistItems.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        viewModel.wishlistedIds.observe(viewLifecycleOwner) { ids ->
            adapter.submitWishlistedIds(ids)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.isEmpty.observe(viewLifecycleOwner) { isEmpty ->
            if (isEmpty) {
                binding.messageState.visibility = View.VISIBLE
                binding.listings.visibility = View.GONE
            } else {
                binding.messageState.visibility = View.GONE
                binding.listings.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
