package com.ruchir55.campuskart.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ruchir55.campuskart.R
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.databinding.ItemListingBinding
import java.util.Locale

class ListingAdapter(
    private var listings: List<Listing> = emptyList(),
    private val isMyListingsMode: Boolean = false,
    private var wishlistedIds: Set<Long> = emptySet(),
    private val onListingClick: (Listing) -> Unit = {},
    private val onWishlistClick: ((Listing) -> Unit)? = null,
    private val onEditClick: ((Listing) -> Unit)? = null,
    private val onSoldClick: ((Listing) -> Unit)? = null,
    private val onDeleteClick: ((Listing) -> Unit)? = null
) : RecyclerView.Adapter<ListingAdapter.ListingViewHolder>() {

    fun submitList(newList: List<Listing>) {
        listings = newList
        notifyDataSetChanged()
    }

    fun submitWishlistedIds(newIds: Set<Long>) {
        wishlistedIds = newIds
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListingViewHolder {
        val binding = ItemListingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ListingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListingViewHolder, position: Int) {
        holder.bind(listings[position])
    }

    override fun getItemCount(): Int = listings.size

    inner class ListingViewHolder(private val binding: ItemListingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(listing: Listing) {
            binding.itemTitle.text = listing.title
            binding.itemPrice.text = String.format(Locale.US, "$%.2f", listing.price)
            binding.itemCategoryBadge.text = listing.category.displayName
            binding.itemConditionBadge.text = listing.condition.displayName

            // Hide unneeded seller text
            binding.itemMeta.visibility = View.GONE
            binding.itemSeller.visibility = View.GONE

            // Wishlist Heart Icon setup
            val isWishlisted = wishlistedIds.contains(listing.id)
            val heartDrawable = if (isWishlisted) R.drawable.ic_heart_filled else R.drawable.ic_heart_outlined
            binding.wishlistButton.setImageResource(heartDrawable)

            if (onWishlistClick != null) {
                binding.wishlistButton.visibility = View.VISIBLE
                binding.wishlistButton.setOnClickListener {
                    onWishlistClick.invoke(listing)
                }
            } else {
                binding.wishlistButton.visibility = View.GONE
            }

            if (isMyListingsMode) {
                binding.wishlistButton.visibility = View.GONE

                // Status badge
                binding.itemStatus.visibility = View.VISIBLE
                val statusTextRes = if (listing.isAvailable) R.string.status_available else R.string.status_sold
                binding.itemStatus.text = binding.root.context.getString(statusTextRes)

                // Action buttons
                binding.actionRow.visibility = View.VISIBLE
                binding.editButton.visibility = View.VISIBLE
                binding.deleteButton.visibility = View.VISIBLE

                if (listing.isAvailable) {
                    binding.soldButton.visibility = View.VISIBLE
                } else {
                    binding.soldButton.visibility = View.GONE
                }

                binding.editButton.setOnClickListener { onEditClick?.invoke(listing) }
                binding.soldButton.setOnClickListener { onSoldClick?.invoke(listing) }
                binding.deleteButton.setOnClickListener { onDeleteClick?.invoke(listing) }
            } else {
                binding.itemStatus.visibility = View.GONE
                binding.actionRow.visibility = View.GONE
            }

            Glide.with(binding.itemImage.context)
                .load(listing.imageUrl)
                .placeholder(R.drawable.ic_listing_placeholder)
                .error(R.drawable.ic_listing_placeholder)
                .into(binding.itemImage)

            binding.root.setOnClickListener {
                onListingClick(listing)
            }
        }
    }
}
