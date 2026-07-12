package com.villageclinicledger.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.villageclinicledger.R
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.ui.patientdetail.adapter.AliasAdapter
import com.villageclinicledger.ui.patientdetail.adapter.TransactionAdapter
import com.villageclinicledger.ui.patientdetail.viewmodel.PatientDetailViewModel
import com.villageclinicledger.databinding.FragmentPatientDetailBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class PatientDetailFragment : Fragment() {

    private var _binding: FragmentPatientDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: PatientDetailViewModel
    private lateinit var aliasAdapter: AliasAdapter
    private lateinit var transactionAdapter: TransactionAdapter

    companion object {
        private const val ARG_PATIENT_ID = "patient_id"

        fun newInstance(patientId: Long): PatientDetailFragment {
            val fragment = PatientDetailFragment()
            val args = Bundle()
            args.putLong(ARG_PATIENT_ID, patientId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPatientDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[PatientDetailViewModel::class.java]

        setupToolbar()
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()

        val patientId = arguments?.getLong(ARG_PATIENT_ID) ?: 0
        if (patientId > 0) {
            viewModel.loadPatient(patientId)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressed()
        }
    }

    private fun setupRecyclerViews() {
        aliasAdapter = AliasAdapter { alias ->
            showDeleteAliasDialog(alias)
        }
        binding.aliasesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.aliasesRecyclerView.adapter = aliasAdapter

        transactionAdapter = TransactionAdapter()
        binding.transactionsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.transactionsRecyclerView.adapter = transactionAdapter
    }

    private fun setupClickListeners() {
        binding.btnMedicine.setOnClickListener { showTransactionDialog("medicine") }
        binding.btnPayment.setOnClickListener { showTransactionDialog("payment") }
        binding.btnAdjustment.setOnClickListener { showTransactionDialog("adjustment") }
        binding.btnAddAlias.setOnClickListener { showAddAliasDialog() }
    }

    private var villagesList: List<Village> = emptyList()

    private fun observeViewModel() {
        viewModel.patient.observe(viewLifecycleOwner) { patient ->
            patient?.let { updateUI(it) }
        }

        viewModel.villages.observe(viewLifecycleOwner) { villages ->
            villagesList = villages
            viewModel.patient.value?.let { updateUI(it) }
        }

        viewModel.aliases.observe(viewLifecycleOwner) { aliases ->
            aliasAdapter.submitList(aliases)
        }

        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            transactionAdapter.submitList(transactions)
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun updateUI(patient: Patient) {
        binding.patientName.text = patient.name
        val villageName = villagesList.find { it.id == patient.villageId }?.name ?: ""
        binding.patientVillage.text = villageName
        binding.patientPhone.text = patient.phone.ifBlank { "" }
        binding.currentBalance.text = patient.formattedBalance
    }

    private fun showTransactionDialog(type: String) {
        val inflater = LayoutInflater.from(requireContext())
        val dialogView = inflater.inflate(R.layout.dialog_transaction, null)
        val title = when (type) {
            "medicine" -> "Add Medicine"
            "payment" -> "Record Payment"
            "adjustment" -> "Add Adjustment"
            else -> "Transaction"
        }

        val amountInput = dialogView.findViewById<TextInputEditText>(R.id.transactionAmountInput)
        val notesInput = dialogView.findViewById<TextInputEditText>(R.id.transactionNotesInput)
        val reasonLabel = dialogView.findViewById<TextView>(R.id.reasonLabel)
        val reasonInput = dialogView.findViewById<TextInputEditText>(R.id.transactionReasonInput)

        if (type == "adjustment") {
            reasonLabel.visibility = View.VISIBLE
            reasonInput.visibility = View.VISIBLE
        } else {
            reasonLabel.visibility = View.GONE
            reasonInput.visibility = View.GONE
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val amount = amountInput.text.toString().toDoubleOrNull()
                val isValid = if (type == "adjustment") amount != null && amount != 0.0 else amount != null && amount > 0
                if (isValid) {
                    val patient = viewModel.patient.value ?: return@setPositiveButton
                    val notes = if (type == "adjustment") {
                        reasonInput.text.toString()
                    } else {
                        notesInput.text.toString()
                    }

                    viewModel.addTransaction(
                        Transaction(
                            patientId = patient.id,
                            type = type,
                            amount = amount!!,
                            notes = notes,
                            createdAt = Date()
                        )
                    )
                    Toast.makeText(requireContext(), "$title saved", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddAliasDialog() {
        val editText = TextInputEditText(requireContext())
        editText.hint = getString(R.string.alias_hint)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.add_alias_title))
            .setView(editText)
            .setPositiveButton(getString(R.string.add)) { _, _ ->
                val aliasText = editText.text.toString().trim()
                if (aliasText.isNotBlank()) {
                    val patient = viewModel.patient.value
                    if (patient != null) {
                        viewModel.addAlias(Alias(patientId = patient.id, alias = aliasText))
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showDeleteAliasDialog(alias: Alias) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_alias_title))
            .setMessage(getString(R.string.delete_alias_message))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                viewModel.deleteAlias(alias)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
