package com.example.prog7312part2ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.prog7312part2ui.models.Product
import com.example.prog7312part2ui.ProductAdapter   // <-- Fixed import
import com.google.android.material.slider.Slider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Network layer
import com.example.prog7312part2ui.net.ApiClient
import com.example.prog7312part2ui.net.ProductApi
import com.example.prog7312part2ui.net.ApiProduct

class MarketPlaceActivity : AppCompatActivity() {

    private lateinit var adapter: ProductAdapter
    private val allProducts: MutableList<Product> = mutableListOf()

    private lateinit var etSearch: EditText
    private lateinit var spinnerLocation: Spinner
    private lateinit var spinnerCategory: Spinner
    private lateinit var priceSlider: Slider

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_market_place)

        etSearch = findViewById(R.id.etSearch)
        spinnerLocation = findViewById(R.id.spinnerLocation)
        spinnerCategory = findViewById(R.id.spinnerFilters)
        priceSlider = findViewById(R.id.priceSlider)

        // 1) Keep your preloaded items exactly as before
        val preloaded = listOf(
            Product("Java For Beginners", "Simple text that teaches coding basics", "Durban", 400, R.drawable.book1, "Java"),
            Product("Advanced Java", "Detailed guide on advanced topics", "Cape Town", 800, R.drawable.book2, "Java"),
            Product("Intro to Python", "Beginner-friendly Python workbook", "Durban", 3500, R.drawable.book3, "Other"),
            Product("Mobile Dev Notes", "University notes for Android", "Johannesburg", 200, R.drawable.book4, "Uni"),
            Product("Data Structures", "Handwritten study notes", "Cape Town", 120, R.drawable.book5, "Uni")
        )
        allProducts.clear()
        allProducts.addAll(preloaded)

        // 2) RecyclerView setup
        adapter = ProductAdapter(allProducts)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerProducts)
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter

        // 3) Navbar (unchanged behavior)
        setupNavbar()

        // 4) Filters (unchanged)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = filterProducts()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        spinnerLocation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) = filterProducts()
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) = filterProducts()
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        priceSlider.addOnChangeListener { _, _, _ -> filterProducts() }

        // 5) NEW: Also fetch from your hosted API and append (non-blocking)
        loadProductsFromApi()
    }

    private fun setupNavbar() {
        // Tasks/Notes
        findViewById<FrameLayout>(R.id.nav_tasks).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
        // Calendar/Dashboard
        findViewById<FrameLayout>(R.id.nav_calendar).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }
        // Marketplace (current page)
        findViewById<FrameLayout>(R.id.nav_marketplace).setOnClickListener {
            Toast.makeText(this, "You're already on the Marketplace!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterProducts() {
        val query = etSearch.text.toString().lowercase()
        val selectedLocation = spinnerLocation.selectedItem?.toString() ?: "All"
        val selectedCategory = spinnerCategory.selectedItem?.toString() ?: "All"
        val maxPrice = priceSlider.value.toInt()

        val filtered = allProducts.filter {
            it.name.lowercase().contains(query) &&
                    (selectedLocation == "All" || it.location == selectedLocation) &&
                    (selectedCategory == "All" || it.category == selectedCategory) &&
                    (it.price <= maxPrice)
        }

        adapter.updateList(filtered)
    }

    /** Fetch from API and append to the existing list without changing Firebase logic. */
    private fun loadProductsFromApi() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.retrofit(applicationContext).create(ProductApi::class.java)
                val resp = api.list()
                if (resp.isSuccessful && resp.body() != null) {
                    val mapped = resp.body()!!.map { it.toUiProduct() }
                    withContext(Dispatchers.Main) {
                        allProducts.addAll(mapped)
                        filterProducts()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MarketPlaceActivity,
                            "API products note: HTTP ${resp.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MarketPlaceActivity,
                        "Couldn’t load marketplace items (${e.message})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    /** Map network DTO -> existing UI model; pick a local drawable to avoid UI changes. */
    private fun ApiProduct.toUiProduct(): Product {
        val safeName = name ?: "Untitled"
        val safeDesc = description ?: ""
        val safeLocation = location ?: "Unknown"
        val safeCategory = (category ?: "Other").trim()

        val priceInt = when (val p = price) {
            is Int -> p
            is Long -> p.toInt()
            is Double -> p.toInt()
            is Float -> p.toInt()
            null -> 0
            else -> 0
        }

        val imageRes = when (safeCategory.lowercase()) {
            "java" -> R.drawable.book1
            "python" -> R.drawable.book3
            "uni", "university", "notes" -> R.drawable.book4
            "datastructures", "data structures", "dsa" -> R.drawable.book5
            else -> when {
                safeName.contains("java", ignoreCase = true) -> R.drawable.book2
                safeName.contains("python", ignoreCase = true) -> R.drawable.book3
                else -> R.drawable.book5
            }
        }

        return Product(
            name = safeName,
            description = safeDesc,
            location = safeLocation,
            price = priceInt,
            imageResId = imageRes,
            category = safeCategory.ifEmpty { "Other" }
        )
    }
}
