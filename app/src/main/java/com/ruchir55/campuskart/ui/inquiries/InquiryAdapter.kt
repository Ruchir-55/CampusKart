package com.ruchir55.campuskart.ui.inquiries

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.Inquiry
import com.ruchir55.campuskart.databinding.ItemInquiryBinding

class InquiryAdapter(
    private var inquiries: List<Inquiry> = emptyList(),
    private var isReceivedMode: Boolean = false,
    private val onInquiryClick: (Inquiry) -> Unit
) : RecyclerView.Adapter<InquiryAdapter.InquiryViewHolder>() {

    fun submitList(newList: List<Inquiry>, isReceived: Boolean = isReceivedMode) {
        inquiries = newList
        isReceivedMode = isReceived
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InquiryViewHolder {
        val binding = ItemInquiryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return InquiryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InquiryViewHolder, position: Int) {
        holder.bind(inquiries[position])
    }

    override fun getItemCount(): Int = inquiries.size

    inner class InquiryViewHolder(private val binding: ItemInquiryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(inquiry: Inquiry) {
            val context = binding.root.context
            binding.inquiryListingTitle.text = inquiry.listingTitle
            binding.inquiryDate.text = inquiry.dateCreated
            binding.inquiryMessage.text = inquiry.message

            if (isReceivedMode) {
                binding.inquiryPerson.text = context.getString(R.string.from_buyer, inquiry.buyerName)
            } else {
                binding.inquiryPerson.text = context.getString(R.string.to_seller, inquiry.sellerName)
            }

            if (inquiry.isRentalInterest && inquiry.requestedDurationDays != null) {
                binding.inquiryRentalBadge.visibility = View.VISIBLE
                binding.inquiryRentalBadge.text = context.getString(
                    R.string.inquiry_rental,
                    inquiry.requestedDurationDays
                )
            } else {
                binding.inquiryRentalBadge.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                onInquiryClick(inquiry)
            }
        }
    }
}
