package com.example.closetai.utils

object ColorUtils {

    /**
     * Backend now returns human-readable color names. We only need to format them consistently.
     * If the backend ever sends an empty string, we return "Unknown".
     */
    fun formatColorName(color: String?): String {
        if (color.isNullOrBlank()) return "Unknown"

        return color.trim()
            .split(" ", "-", "_")
            .filter { it.isNotBlank() }
            .joinToString(" ") { segment ->
                segment.lowercase().replaceFirstChar { ch -> ch.uppercase() }
            }
    }
    
    fun getCategoryGroup(category: String): String {
        return when (category.lowercase()) {
            "tshirt", "shirt", "hoodie", "sweatshirt", "jacket", "dress", "blouse", "sweater" -> "Tops"
            "jeans", "pants", "shorts", "trousers", "leggings", "skirt" -> "Bottoms"
            "sneakers", "boots", "heels", "sandals", "flats", "loafers" -> "Shoes"
            else -> "Other"
        }
    }
    
    fun getSubCategories(group: String): List<String> {
        return when (group) {
            "Tops" -> listOf("T-Shirt", "Shirt", "Hoodie", "Sweatshirt", "Jacket", "Dress", "Blouse", "Sweater")
            "Bottoms" -> listOf("Jeans", "Pants", "Shorts", "Trousers", "Leggings", "Skirt")
            "Shoes" -> listOf("Sneakers", "Boots", "Heels", "Sandals", "Flats", "Loafers")
            else -> emptyList()
        }
    }
}

