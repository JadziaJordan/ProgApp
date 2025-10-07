package com.example.prog7312part2ui.net

/**
 * Network model returned by the /api/products endpoint.
 */
data class ApiProduct(
    val id: String? = null,
    val name: String? = null,
    val description: String? = null,
    val location: String? = null,
    val category: String? = null,
    val price: Double? = null
)
