package com.ruchir55.campuskart.ui.inquiries

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.databinding.FragmentInquiriesBinding

class InquiriesFragment : Fragment() {

    private var _binding: FragmentInquiriesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InquiriesViewModel by viewModels { InquiriesViewModelFactory() }
    private lateinit var adapter: InquiryAdapter

    private var currentUserUid: String = ""
    private var isReceivedTab: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInquiriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentUserUid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        setupRecyclerView()
        setupToggleGroup()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        refreshInquiries()
    }

    private fun setupRecyclerView() {
        adapter = InquiryAdapter(isReceivedMode = isReceivedTab) { inquiry ->
            findNavController().navigate(
                R.id.listingDetailFragment,
                bundleOf("listingId" to inquiry.listingId)
            )
        }
        binding.inquiriesRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.inquiriesRecycler.adapter = adapter
    }

    private fun setupToggleGroup() {
        binding.inquiryToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                isReceivedTab = (checkedId == R.id.tab_received_btn)
                refreshInquiries()
            }
        }
    }

    private fun refreshInquiries() {
        if (currentUserUid.isEmpty()) return
        if (isReceivedTab) {
            viewModel.loadReceivedInquiries(currentUserUid)
        } else {
            viewModel.loadSentInquiries(currentUserUid)
        }
    }

    private fun observeViewModel() {
        viewModel.inquiries.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list, isReceivedTab)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.isEmpty.observe(viewLifecycleOwner) { isEmpty ->
            if (isEmpty) {
                binding.messageBody.text = getString(
                    if (isReceivedTab) R.string.empty_received_inquiries else R.string.empty_sent_inquiries
                )
                binding.messageState.visibility = View.VISIBLE
                binding.inquiriesRecycler.visibility = View.GONE
            } else {
                binding.messageState.visibility = View.GONE
                binding.inquiriesRecycler.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
