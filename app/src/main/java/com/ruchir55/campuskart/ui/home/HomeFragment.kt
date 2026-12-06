package com.ruchir55.campuskart.ui.home

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.Category
import com.ruchir55.campuskart.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ListingViewModel by viewModels { ListingViewModelFactory() }
    private lateinit var adapter: ListingAdapter

    private var currentUserUid: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        setupRecyclerView()
        setupCategoryChips()
        setupSearch()
        setupFilterButtons()
        setupFragmentResultListener()
        observeViewModel()

        binding.createListingFab.setOnClickListener {
            findNavController().navigate(R.id.listingFormFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadListings()
        if (currentUserUid.isNotEmpty()) {
            viewModel.loadWishlistedIds(currentUserUid)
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
                    viewModel.toggleWishlist(currentUserUid, listing.id)
                }
            }
        )
        binding.listings.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.listings.adapter = adapter
    }

    private fun setupCategoryChips() {
        binding.categoryChips.removeAllViews()
        Category.entries.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = category.displayName
                isCheckable = true
                isClickable = true
                isChecked = (category == viewModel.currentCategory)
                setOnClickListener {
                    viewModel.selectCategory(category)
                }
            }
            binding.categoryChips.addView(chip)
        }
    }

    private fun setupSearch() {
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.search(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilterButtons() {
        binding.filterButton.setOnClickListener {
            val minStr = viewModel.minPriceFilter?.toString().orEmpty()
            val maxStr = viewModel.maxPriceFilter?.toString().orEmpty()
            findNavController().navigate(
                R.id.filterDialogFragment,
                bundleOf(
                    FilterDialogFragment.MIN_PRICE_KEY to minStr,
                    FilterDialogFragment.MAX_PRICE_KEY to maxStr
                )
            )
        }

        binding.clearFiltersButton.setOnClickListener {
            binding.searchInput.setText("")
            viewModel.clearFilters()
            setupCategoryChips()
        }
    }

    private fun setupFragmentResultListener() {
        setFragmentResultListener(FilterDialogFragment.FILTER_RESULT_KEY) { _, bundle ->
            val minStr = bundle.getString(FilterDialogFragment.MIN_PRICE_KEY).orEmpty()
            val maxStr = bundle.getString(FilterDialogFragment.MAX_PRICE_KEY).orEmpty()

            val minVal = minStr.toDoubleOrNull()
            val maxVal = maxStr.toDoubleOrNull()

            viewModel.setPriceRange(minVal, maxVal)
        }
    }

    private fun observeViewModel() {
        viewModel.listings.observe(viewLifecycleOwner) { list ->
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
                binding.messageBody.text = getString(R.string.empty_listings)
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
