package com.ruchir55.campuskart.ui.listing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.databinding.FragmentMyListingsBinding
import com.ruchir55.campuskart.ui.home.ListingAdapter

class MyListingsFragment : Fragment() {

    private var _binding: FragmentMyListingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MyListingsViewModel by viewModels { MyListingsViewModelFactory() }
    private lateinit var adapter: ListingAdapter

    private var currentUserUid: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyListingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        setupRecyclerView()
        observeViewModel()

        binding.createListingFab.setOnClickListener {
            findNavController().navigate(R.id.listingFormFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        if (currentUserUid.isNotEmpty()) {
            viewModel.loadMyListings(currentUserUid)
        }
    }

    private fun setupRecyclerView() {
        adapter = ListingAdapter(
            isMyListingsMode = true,
            onListingClick = { listing ->
                findNavController().navigate(
                    R.id.listingDetailFragment,
                    bundleOf("listingId" to listing.id)
                )
            },
            onEditClick = { listing ->
                findNavController().navigate(
                    R.id.listingFormFragment,
                    bundleOf("listingId" to listing.id)
                )
            },
            onSoldClick = { listing ->
                showSoldConfirmationDialog(listing.id)
            },
            onDeleteClick = { listing ->
                showDeleteConfirmationDialog(listing.id)
            }
        )
        binding.listings.layoutManager = LinearLayoutManager(requireContext())
        binding.listings.adapter = adapter
    }

    private fun showSoldConfirmationDialog(listingId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.sold_confirm_title)
            .setMessage(R.string.sold_confirm_message)
            .setPositiveButton(R.string.yes) { _, _ ->
                viewModel.markAsSold(listingId, currentUserUid)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun showDeleteConfirmationDialog(listingId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setPositiveButton(R.string.yes) { _, _ ->
                viewModel.deleteListing(listingId, currentUserUid)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.myListings.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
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
