package com.ruchir55.campuskart.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.databinding.FragmentFilterDialogBinding

class FilterDialogFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentFilterDialogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilterDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentMin = arguments?.getString("minPrice")
        val currentMax = arguments?.getString("maxPrice")

        if (!currentMin.isNullOrEmpty()) {
            binding.minPriceInput.setText(currentMin)
        }
        if (!currentMax.isNullOrEmpty()) {
            binding.maxPriceInput.setText(currentMax)
        }

        binding.applyButton.setOnClickListener {
            val minText = binding.minPriceInput.text?.toString().orEmpty().trim()
            val maxText = binding.maxPriceInput.text?.toString().orEmpty().trim()

            val minVal = minText.toDoubleOrNull()
            val maxVal = maxText.toDoubleOrNull()

            if (minVal != null && maxVal != null && minVal > maxVal) {
                binding.filterError.text = getString(R.string.price_range_error)
                binding.filterError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            setFragmentResult(
                FILTER_RESULT_KEY,
                bundleOf(
                    MIN_PRICE_KEY to minText,
                    MAX_PRICE_KEY to maxText
                )
            )
            dismiss()
        }

        binding.clearButton.setOnClickListener {
            setFragmentResult(
                FILTER_RESULT_KEY,
                bundleOf(
                    MIN_PRICE_KEY to "",
                    MAX_PRICE_KEY to ""
                )
            )
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val FILTER_RESULT_KEY = "filter_result"
        const val MIN_PRICE_KEY = "minPrice"
        const val MAX_PRICE_KEY = "maxPrice"
    }
}
