package com.ruchir55.campuskart.data.repository

import com.ruchir55.campuskart.data.model.Category
import com.ruchir55.campuskart.data.model.Condition
import com.ruchir55.campuskart.data.model.Listing
import com.ruchir55.campuskart.data.model.ListingType
import kotlinx.coroutines.delay

class ListingRepository {

    companion object {
        private val sampleListings = mutableListOf(
            Listing(
                id = 1L,
                title = "TI-84 Plus CE Graphing Calculator",
                description = "Lightly used graphing calculator, essential for calculus and engineering courses. Includes original charging cable and slip cover. Fully functional, immaculate screen.",
                price = 75.00,
                category = Category.CALCULATORS,
                condition = Condition.LIKE_NEW,
                listingType = ListingType.BOTH,
                imageUrl = "https://images.unsplash.com/photo-1594980596870-8aa52a78d8cd?w=600&auto=format&fit=crop",
                sellerName = "Alex Rivera",
                rentalPrice = 15.00,
                rentalDurationDays = 30
            ),
            Listing(
                id = 2L,
                title = "Organic Chemistry 8th Ed (Wade & Simek)",
                description = "Standard textbook for Organic Chemistry I & II. Minimal highlighting in chapter 3, no torn pages. Binding is tight and sturdy.",
                price = 45.00,
                category = Category.TEXTBOOKS,
                condition = Condition.GOOD,
                listingType = ListingType.SALE,
                imageUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=600&auto=format&fit=crop",
                sellerName = "Sarah Chen"
            ),
            Listing(
                id = 3L,
                title = "White Lab Coat (Size M) + Safety Goggles",
                description = "Required lab coat for Chemistry and Bio labs. Worn for one semester only, freshly washed. Includes anti-fog safety goggles.",
                price = 20.00,
                category = Category.LAB_EQUIPMENT,
                condition = Condition.GOOD,
                listingType = ListingType.BOTH,
                imageUrl = "https://images.unsplash.com/photo-1584036561566-baf8f5f1b144?w=600&auto=format&fit=crop",
                sellerName = "David Kim",
                rentalPrice = 5.00,
                rentalDurationDays = 14
            ),
            Listing(
                id = 4L,
                title = "iPad Pencil 2nd Generation",
                description = "Apple Pencil 2nd gen for iPad Pro and iPad Air. Works perfectly for note taking in lectures and digital sketching. Comes with box.",
                price = 85.00,
                category = Category.ACCESSORIES,
                condition = Condition.LIKE_NEW,
                listingType = ListingType.SALE,
                imageUrl = "https://images.unsplash.com/photo-1544816155-12df9643f363?w=600&auto=format&fit=crop",
                sellerName = "Maya Patel"
            ),
            Listing(
                id = 5L,
                title = "Engineering Drafting Kit & T-Square",
                description = "Complete drafting set including 24-inch T-square, triangles, compass set, and mechanical pencils for CAD and manual drafting.",
                price = 30.00,
                category = Category.STATIONERY,
                condition = Condition.GOOD,
                listingType = ListingType.BOTH,
                imageUrl = "https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?w=600&auto=format&fit=crop",
                sellerName = "Marcus Johnson",
                rentalPrice = 8.00,
                rentalDurationDays = 15
            ),
            Listing(
                id = 6L,
                title = "Campbell Biology 12th Edition",
                description = "Hardcover textbook for General Biology series. Clean pages, no markings or writing. Essential for bio majors.",
                price = 60.00,
                category = Category.TEXTBOOKS,
                condition = Condition.LIKE_NEW,
                listingType = ListingType.BOTH,
                imageUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=600&auto=format&fit=crop",
                sellerName = "Emily Zhang",
                rentalPrice = 12.00,
                rentalDurationDays = 30
            ),
            Listing(
                id = 7L,
                title = "Digital Microscope 1000x Zoom USB",
                description = "USB digital microscope for biology homework and viewing slides on laptop screen. Compatible with Mac and PC.",
                price = 35.00,
                category = Category.LAB_EQUIPMENT,
                condition = Condition.NEW,
                listingType = ListingType.SALE,
                imageUrl = "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=600&auto=format&fit=crop",
                sellerName = "Jordan Taylor"
            ),
            Listing(
                id = 8L,
                title = "Ergonomic Desk Lamp for Dorm",
                description = "LED desk lamp with adjustable brightness, color warmth levels, and USB charging port on the base. Great for late-night studying.",
                price = 18.00,
                category = Category.OTHER,
                condition = Condition.LIKE_NEW,
                listingType = ListingType.SALE,
                imageUrl = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=600&auto=format&fit=crop",
                sellerName = "Priya Sharma"
            ),
            Listing(
                id = 9L,
                title = "CASIO FX-991EX Scientific Calculator",
                description = "High-resolution solar scientific calculator with matrix/vector calculations and spreadsheet function.",
                price = 22.00,
                category = Category.CALCULATORS,
                condition = Condition.GOOD,
                listingType = ListingType.SALE,
                imageUrl = "https://images.unsplash.com/photo-1611125832047-1d7ad1e8e48b?w=600&auto=format&fit=crop",
                sellerName = "Lucas Garcia"
            ),
            Listing(
                id = 10L,
                title = "Heavy Duty College Backpack",
                description = "Water-resistant student backpack with padded laptop sleeve (up to 15.6 inch) and multiple organization pockets.",
                price = 28.00,
                category = Category.ACCESSORIES,
                condition = Condition.FAIR,
                listingType = ListingType.RENT,
                imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&auto=format&fit=crop",
                sellerName = "Chloe Bennett",
                rentalPrice = 6.00,
                rentalDurationDays = 7
            )
        )
    }

    suspend fun getListings(): List<Listing> {
        delay(200)
        return sampleListings.filter { it.isAvailable }
    }

    suspend fun getMyListings(userUid: String): List<Listing> {
        delay(150)
        if (userUid.isNotEmpty()) {
            sampleListings.forEachIndexed { index, listing ->
                if (listing.ownerUid.isEmpty() && index < 3) {
                    sampleListings[index] = listing.copy(ownerUid = userUid)
                }
            }
        }
        return sampleListings.filter { it.ownerUid == userUid }
    }

    suspend fun getListingById(id: Long): Listing? {
        delay(100)
        return sampleListings.find { it.id == id }
    }

    suspend fun addListing(listing: Listing): Listing {
        delay(200)
        val newId = (sampleListings.maxOfOrNull { it.id } ?: 0L) + 1L
        val created = listing.copy(id = newId)
        sampleListings.add(0, created)
        return created
    }

    suspend fun updateListing(updated: Listing): Boolean {
        delay(200)
        val index = sampleListings.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            sampleListings[index] = updated
            return true
        }
        return false
    }

    suspend fun markAsSold(id: Long): Boolean {
        delay(150)
        val index = sampleListings.indexOfFirst { it.id == id }
        if (index != -1) {
            sampleListings[index] = sampleListings[index].copy(isAvailable = false)
            return true
        }
        return false
    }

    suspend fun deleteListing(id: Long): Boolean {
        delay(150)
        val removed = sampleListings.removeAll { it.id == id }
        return removed
    }
}
