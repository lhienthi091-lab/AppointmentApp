package com.uilover.appointment.Activity

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.core.view.GravityCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.navigation.NavigationView
import com.uilover.appointment.Adapter.CategoryAdapter
import com.uilover.appointment.Adapter.TopDoctorAdapter
import com.uilover.appointment.Domain.DoctorsModel
import com.uilover.appointment.R
import com.uilover.appointment.ViewModel.MainViewModel
import com.uilover.appointment.databinding.ActivityMainBinding
import android.text.Editable
import android.text.TextWatcher
import com.uilover.appointment.Domain.CategoryModel

class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {
    private lateinit var binding: ActivityMainBinding
    private val viewModel = MainViewModel()
    private var fullDoctorList = listOf<DoctorsModel>() // Lưu danh sách gốc từ Firebase
    private lateinit var topDoctorAdapter: TopDoctorAdapter

    private var allCategories = listOf<CategoryModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigationDrawer()
        initCategory()
        initTopDoctors()
        setupClickListeners()
        setupSearchBar()


    }

    private fun setupNavigationDrawer() {
        // Setup menu icon click listener
        binding.menuIcon.setOnClickListener {
            if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                binding.drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        // Setup navigation view
        binding.navigationView.setNavigationItemSelectedListener(this)
    }



    private fun setupClickListeners() {
        binding.doctorListTxt.setOnClickListener {
            startActivity(Intent(this@MainActivity, TopDoctorsActivity::class.java))
        }

        binding.bellIcon.setOnClickListener {
            // Handle notification click
            // TODO: Navigate to notifications activity
        }
    }

    private fun initTopDoctors() {
        binding.apply {
            progressBarTopDoctor.visibility = View.VISIBLE
            viewModel.doctors.observe(this@MainActivity, Observer { doctors ->
                fullDoctorList = doctors // Lưu dữ liệu gốc để tìm kiếm sau này
                topDoctorAdapter = TopDoctorAdapter(doctors)
                recyclerViewTopDoctor.layoutManager =
                    LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
                recyclerViewTopDoctor.adapter = topDoctorAdapter
                progressBarTopDoctor.visibility = View.GONE
            })
            viewModel.loadDoctors()
        }
    }

    private fun initCategory() {
        binding.progressBarCategory.visibility = View.VISIBLE
        viewModel.category.observe(this, Observer {
            allCategories = it // Lưu danh sách chuyên khoa gốc
            binding.viewCategory.layoutManager =
                LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            binding.viewCategory.adapter = CategoryAdapter(it)
            binding.progressBarCategory.visibility = View.GONE
        })
        viewModel.loadCategory()
    }



    private fun setupSearchBar() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""

                // Sử dụng .post để tránh xung đột với Span của bàn phím
                binding.root.post {
                    if (query.isEmpty()) {
                        hideSuggestions()
                        if (::topDoctorAdapter.isInitialized) {
                            topDoctorAdapter.updateList(fullDoctorList)
                        }
                    } else {
                        filterDoctors(query)
                        searchCategories(query)
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterDoctors(query: String) {
        // Lọc danh sách bác sĩ dựa trên tên
        val filteredList = fullDoctorList.filter { doctor ->
            doctor.Name.contains(query, ignoreCase = true)
        }

        if (::topDoctorAdapter.isInitialized) {
            topDoctorAdapter.updateList(filteredList) // Hiển thị kết quả trực tiếp
        }
    }

    private fun hideSuggestions() {
        binding.suggestionCard.visibility = View.GONE
    }

    private fun searchCategories(query: String) {
        // Hàm này xử lý ẩn/hiện gợi ý chuyên khoa khi gõ phím
        val filtered = allCategories.filter { it.Name.contains(query, ignoreCase = true) }
        binding.suggestionCard.visibility = if (filtered.isNotEmpty()) View.VISIBLE else View.GONE
    }



    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
//            R.id.nav_search -> {
//                // Handle search action - stay on current screen or scroll to search
//                binding.searchEditText.requestFocus()
//            }
            R.id.nav_wishlist -> {
                // Navigate to Wishlist/Favourite Activity
                startActivity(Intent(this, FavouriteActivity::class.java))
            }
            R.id.nav_settings -> {
                // Navigate to Settings Activity
                startActivity(Intent(this, SettingsActivity::class.java))
            }
            R.id.nav_account -> {
                // Navigate to Account Activity
                startActivity(Intent(this, AccountActivity::class.java))
            }
        }

        // Close drawer after item is selected
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onBackPressed() {
        // Close drawer if open when back button is pressed
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}