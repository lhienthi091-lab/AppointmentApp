package com.uilover.appointment.Activity

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.uilover.appointment.Adapter.SymptomAdapter
import com.uilover.appointment.Adapter.TopDoctorAdapter2
import com.uilover.appointment.ViewModel.MainViewModel
import com.uilover.appointment.databinding.ActivitySearchBinding

class SearchActivity : BaseActivity() {
    private lateinit var binding: ActivitySearchBinding
    private val viewModel = MainViewModel()
    private lateinit var doctorAdapter: TopDoctorAdapter2

    private val commonSymptoms = listOf(
        "Headache", "Fever", "Cough", "Back Pain",
        "Chest Pain", "Skin Problem", "Dental Issue", "Eye Problem",
        "Stomach Pain", "Joint Pain", "Heart Problem", "Diabetes"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupSymptoms()
        observeDoctors()
    }

    private fun setupUI() {
        binding.backBtn.setOnClickListener { finish() }

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isNotEmpty()) {
                    searchDoctors(query)
                } else {
                    hideResults()
                }
            }
        })
    }

    private fun setupSymptoms() {
        val adapter = SymptomAdapter(commonSymptoms) { symptom ->
            binding.searchEditText.setText(symptom)
            searchDoctors(symptom)
        }
        binding.symptomsRecyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.symptomsRecyclerView.adapter = adapter
    }

    private fun observeDoctors() {
        binding.progressBar.visibility = View.VISIBLE
        viewModel.doctors.observe(this, Observer { doctors ->
            binding.progressBar.visibility = View.GONE
            doctorAdapter = TopDoctorAdapter2(doctors)
            binding.searchResultsRecyclerView.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            binding.searchResultsRecyclerView.adapter = doctorAdapter
        })
        viewModel.loadDoctors()
    }

    private fun searchDoctors(query: String) {
        viewModel.doctors.value?.let { allDoctors ->
            val filteredDoctors = allDoctors.filter { doctor ->
                doctor.Special.contains(query, ignoreCase = true) ||
                        doctor.Name.contains(query, ignoreCase = true) ||
                        matchSymptomToSpecialty(query, doctor.Special)
            }.toMutableList()

            if (filteredDoctors.isNotEmpty()) {
                showResults(filteredDoctors)
            } else {
                showNoResults()
            }
        }
    }

    private fun matchSymptomToSpecialty(symptom: String, specialty: String): Boolean {
        val symptomMap = mapOf(
            "headache" to listOf("neurologist", "general"),
            "fever" to listOf("general", "infectious"),
            "cough" to listOf("pulmonologist", "general"),
            "back pain" to listOf("orthopedic", "physiotherapist"),
            "chest pain" to listOf("cardiologist", "general"),
            "skin problem" to listOf("dermatologist"),
            "dental issue" to listOf("dentist"),
            "eye problem" to listOf("ophthalmologist"),
            "stomach pain" to listOf("gastroenterologist", "general"),
            "joint pain" to listOf("rheumatologist", "orthopedic"),
            "heart problem" to listOf("cardiologist"),
            "diabetes" to listOf("endocrinologist", "general")
        )

        val relatedSpecialties = symptomMap[symptom.lowercase()] ?: emptyList()
        return relatedSpecialties.any { specialty.contains(it, ignoreCase = true) }
    }

    private fun showResults(doctors: MutableList<com.uilover.appointment.Domain.DoctorsModel>) {
        binding.apply {
            symptomsRecyclerView.visibility = View.GONE
            suggestionsTitle.visibility = View.GONE
            resultsTitle.visibility = View.VISIBLE
            searchResultsRecyclerView.visibility = View.VISIBLE
            noResultsTxt.visibility = View.GONE

            doctorAdapter = TopDoctorAdapter2(doctors)
            searchResultsRecyclerView.adapter = doctorAdapter
        }
    }

    private fun showNoResults() {
        binding.apply {
            symptomsRecyclerView.visibility = View.GONE
            suggestionsTitle.visibility = View.GONE
            resultsTitle.visibility = View.GONE
            searchResultsRecyclerView.visibility = View.GONE
            noResultsTxt.visibility = View.VISIBLE
        }
    }

    private fun hideResults() {
        binding.apply {
            symptomsRecyclerView.visibility = View.VISIBLE
            suggestionsTitle.visibility = View.VISIBLE
            resultsTitle.visibility = View.GONE
            searchResultsRecyclerView.visibility = View.GONE
            noResultsTxt.visibility = View.GONE
        }
    }
}