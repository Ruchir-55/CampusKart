package com.ruchir55.campuskart.data.model

enum class Category(val displayName: String) {
    ALL("All"),
    TEXTBOOKS("Textbooks"),
    CALCULATORS("Calculators"),
    LAB_EQUIPMENT("Lab equipment"),
    STATIONERY("Stationery"),
    ACCESSORIES("Accessories"),
    OTHER("Other");

    companion object {
        fun fromDisplayName(name: String): Category {
            return values().find { it.displayName.equals(name, ignoreCase = true) } ?: ALL
        }
    }
}

enum class Condition(val displayName: String) {
    NEW("New"),
    LIKE_NEW("Like new"),
    GOOD("Good"),
    FAIR("Fair")
}

enum class ListingType(val displayName: String) {
    SALE("Sale"),
    RENT("Rent"),
    BOTH("Sale and rent")
}

data class Listing(
    val id: Long,
    val title: String,
    val description: String,
    val price: Double,
    val category: Category,
    val condition: Condition,
    val listingType: ListingType,
    val imageUrl: String,
    val sellerName: String,
    val rentalPrice: Double? = null,
    val rentalDurationDays: Int? = null,
    val isAvailable: Boolean = true,
    val ownerUid: String = ""
)
