package com.villageclinicledger.ui.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.villageclinicledger.R
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository
import com.villageclinicledger.ui.PatientDetailFragment
import com.villageclinicledger.ui.search.adapter.SearchResultsAdapter
import com.villageclinicledger.ui.search.viewmodel.SearchViewModel
import com.villageclinicledger.databinding.FragmentSearchBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SearchViewModel
    private lateinit var adapter: SearchResultsAdapter
    private var allPatients: List<Patient> = emptyList()

    private var villagesMap: Map<Long, String> = emptyMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SearchViewModel::class.java]

        setupToolbar()
        setupRecyclerView()
        setupSearchEditText()
        setupFab()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        adapter = SearchResultsAdapter(
            onItemClick = { patient -> openPatientDetail(patient.id) },
            getVillageName = { villageId -> villagesMap[villageId] ?: "" }
        )
        binding.searchResultsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.searchResultsRecyclerView.adapter = adapter
    }

    private fun setupSearchEditText() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchPatients(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFab() {
        binding.fabQuickEntry.setOnClickListener { showQuickEntryDialog() }
    }

    private fun observeViewModel() {
        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            if (!viewModel.isShowingRecent.value!!) {
                adapter.submitList(results)
                updateEmptyState(results.isEmpty())
            }
        }

        viewModel.recentPatients.observe(viewLifecycleOwner) { recent ->
            allPatients = recent
            if (viewModel.isShowingRecent.value!!) {
                adapter.submitList(recent)
                updateEmptyState(recent.isEmpty())
            }
        }

        viewModel.isShowingRecent.observe(viewLifecycleOwner) { isRecent ->
            if (isRecent) {
                adapter.submitList(allPatients)
            }
        }

        viewModel.villages.observe(viewLifecycleOwner) { villages ->
            villagesMap = villages.associate { it.id to it.name }
            adapter.notifyDataSetChanged()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun updateEmptyState(showEmpty: Boolean) {
        binding.emptyStateView.visibility = if (showEmpty) View.VISIBLE else View.GONE
    }

    private fun openPatientDetail(patientId: Long) {
        val fragment = PatientDetailFragment.newInstance(patientId)
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showQuickEntryDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_quick_entry, null)
        val patientInput = dialogView.findViewById<AutoCompleteTextView>(R.id.quickPatientInput)
        val amountInput = dialogView.findViewById<TextInputEditText>(R.id.quickAmountInput)
        val typeGroup = dialogView.findViewById<RadioGroup>(R.id.quickTypeGroup)
        val notesLayout = dialogView.findViewById<View>(R.id.quickNotesLayout)
        val notesInput = dialogView.findViewById<TextInputEditText>(R.id.quickNotesInput)

        val patientNames = allPatients.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, patientNames)
        patientInput.setAdapter(adapter)

        typeGroup.setOnCheckedChangeListener { _, checkedId ->
            notesLayout.visibility = if (checkedId == R.id.quickTypeAdjustment) View.VISIBLE else View.GONE
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Quick Entry")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val patientName = patientInput.text.toString().trim()
                val amount = amountInput.text.toString().toDoubleOrNull()

                if (patientName.isBlank()) {
                    Toast.makeText(requireContext(), "Select a patient", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val type = when (typeGroup.checkedRadioButtonId) {
                    R.id.quickTypePayment -> "payment"
                    R.id.quickTypeAdjustment -> "adjustment"
                    else -> "medicine"
                }
                val isValid = if (type == "adjustment") amount != null && amount != 0.0 else amount != null && amount > 0
                if (!isValid) {
                    Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val patient = allPatients.find { it.name == patientName }
                if (patient == null) {
                    Toast.makeText(requireContext(), "Patient not found. Add patient first.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val notes = if (type == "adjustment") notesInput.text.toString().trim() else ""

                val repository = PatientRepository(requireContext())
                CoroutineScope(Dispatchers.IO).launch {
                    repository.insertTransaction(
                        Transaction(
                            patientId = patient.id,
                            type = type,
                            amount = amount!!,
                            notes = notes,
                            createdAt = Date()
                        )
                    )
                }
                Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
