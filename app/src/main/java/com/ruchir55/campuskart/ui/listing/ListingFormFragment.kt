package com.ruchir55.campuskart.ui.listing

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.Category
import com.ruchir55.campuskart.data.model.Condition
import com.ruchir55.campuskart.data.model.ListingType
import com.ruchir55.campuskart.databinding.FragmentListingFormBinding
import java.util.Locale

class ListingFormFragment : Fragment() {

    private var _binding: FragmentListingFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ListingFormViewModel by viewModels { ListingFormViewModelFactory() }

    private var listingId: Long = 0L
    private var selectedImageUri: Uri? = null
    private var selectedCategory: Category? = null
    private var selectedCondition: Condition? = null
    private var currentListingType: ListingType = ListingType.SALE

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            if (uri != null) {
                selectedImageUri = uri
                Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.ic_listing_placeholder)
                    .into(binding.imagePreview)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListingFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        listingId = arguments?.getLong("listingId") ?: 0L

        if (listingId > 0L) {
            binding.submitButton.text = getString(R.string.save_listing)
        }

        setupImagePicker()
        setupDropdowns()
        setupListingTypeToggle()
        setupSubmitButton()
        observeViewModel()

        if (listingId > 0L) {
            viewModel.loadListingForEdit(listingId)
        }
    }

    private fun setupImagePicker() {
        binding.chooseImageButton.setOnClickListener {
            pickImageLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    private fun setupDropdowns() {
        val categories = Category.entries.filter { it != Category.ALL }
        val categoryNames = categories.map { it.displayName }
        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            categoryNames
        )
        binding.categoryDropdown.setAdapter(categoryAdapter)
        binding.categoryDropdown.setOnItemClickListener { _, _, position, _ ->
            selectedCategory = categories[position]
        }

        val conditions = Condition.entries
        val conditionNames = conditions.map { it.displayName }
        val conditionAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            conditionNames
        )
        binding.conditionDropdown.setAdapter(conditionAdapter)
        binding.conditionDropdown.setOnItemClickListener { _, _, position, _ ->
            selectedCondition = conditions[position]
        }
    }

    private fun setupListingTypeToggle() {
        updateFieldVisibilities(ListingType.SALE)

        binding.listingTypeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.type_sale_btn -> {
                        currentListingType = ListingType.SALE
                        updateFieldVisibilities(ListingType.SALE)
                    }
                    R.id.type_rent_btn -> {
                        currentListingType = ListingType.RENT
                        updateFieldVisibilities(ListingType.RENT)
                    }
                    R.id.type_both_btn -> {
                        currentListingType = ListingType.BOTH
                        updateFieldVisibilities(ListingType.BOTH)
                    }
                }
            }
        }
    }

    private fun updateFieldVisibilities(type: ListingType) {
        when (type) {
            ListingType.SALE -> {
                binding.priceLayout.visibility = View.VISIBLE
                binding.rentalPriceLayout.visibility = View.GONE
                binding.rentalDurationLayout.visibility = View.GONE
            }
            ListingType.RENT -> {
                binding.priceLayout.visibility = View.GONE
                binding.rentalPriceLayout.visibility = View.VISIBLE
                binding.rentalDurationLayout.visibility = View.VISIBLE
            }
            ListingType.BOTH -> {
                binding.priceLayout.visibility = View.VISIBLE
                binding.rentalPriceLayout.visibility = View.VISIBLE
                binding.rentalDurationLayout.visibility = View.VISIBLE
            }
        }
    }

    private fun setupSubmitButton() {
        binding.submitButton.setOnClickListener {
            binding.formError.visibility = View.GONE

            val title = binding.titleInput.text?.toString().orEmpty()
            val description = binding.descriptionInput.text?.toString().orEmpty()
            val priceStr = binding.priceInput.text?.toString().orEmpty()
            val rentalPriceStr = binding.rentalPriceInput.text?.toString().orEmpty()
            val rentalDurationStr = binding.rentalDurationInput.text?.toString().orEmpty()

            val currentUser = FirebaseAuth.getInstance().currentUser
            val sellerName = currentUser?.displayName.takeIf { !it.isNullOrBlank() }
                ?: currentUser?.email?.substringBefore("@")
                ?: "Campus Seller"

            viewModel.saveListing(
                existingId = listingId,
                title = title,
                description = description,
                category = selectedCategory,
                condition = selectedCondition,
                listingType = currentListingType,
                salePriceText = priceStr,
                rentalPriceText = rentalPriceStr,
                rentalDurationText = rentalDurationStr,
                imageUriString = selectedImageUri?.toString(),
                sellerName = sellerName
            )
        }
    }

    private fun observeViewModel() {
        viewModel.editingListing.observe(viewLifecycleOwner) { listing ->
            if (listing != null) {
                binding.titleInput.setText(listing.title)
                binding.descriptionInput.setText(listing.description)

                selectedCategory = listing.category
                binding.categoryDropdown.setText(listing.category.displayName, false)

                selectedCondition = listing.condition
                binding.conditionDropdown.setText(listing.condition.displayName, false)

                currentListingType = listing.listingType
                when (listing.listingType) {
                    ListingType.SALE -> binding.listingTypeToggle.check(R.id.type_sale_btn)
                    ListingType.RENT -> binding.listingTypeToggle.check(R.id.type_rent_btn)
                    ListingType.BOTH -> binding.listingTypeToggle.check(R.id.type_both_btn)
                }

                if (listing.price > 0) {
                    binding.priceInput.setText(String.format(Locale.US, "%.2f", listing.price))
                }
                if (listing.rentalPrice != null) {
                    binding.rentalPriceInput.setText(String.format(Locale.US, "%.2f", listing.rentalPrice))
                }
                if (listing.rentalDurationDays != null) {
                    binding.rentalDurationInput.setText(listing.rentalDurationDays.toString())
                }

                Glide.with(this)
                    .load(listing.imageUrl)
                    .placeholder(R.drawable.ic_listing_placeholder)
                    .into(binding.imagePreview)
            }
        }

        viewModel.formState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is FormState.Idle -> {
                    showLoading(false)
                }
                is FormState.Loading -> {
                    showLoading(true)
                }
                is FormState.Success -> {
                    showLoading(false)
                    val msg = if (listingId > 0L) "Listing updated successfully!" else "Listing created successfully!"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    viewModel.resetState()
                    findNavController().popBackStack()
                }
                is FormState.Error -> {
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
        binding.chooseImageButton.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
