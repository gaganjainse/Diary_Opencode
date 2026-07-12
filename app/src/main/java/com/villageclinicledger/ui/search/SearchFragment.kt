package com.villageclinicledger.ui.search

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale

/** Primary search screen. Provides a search bar with voice input support,
 * displays recent patients by default, and switches to filtered results as
 * the user types. Includes a quick-entry FAB for recording a transaction
 * without navigating to the patient detail screen. */
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SearchViewModel
    private lateinit var adapter: SearchResultsAdapter
    private var allPatients: List<Patient> = emptyList()

    /** Maps village IDs to display names, refreshed whenever the villages
     * LiveData emits. Used by SearchResultsAdapter to resolve villageId. */
    private var villagesMap: Map<Long, String> = emptyMap()

    private var speechRecognizer: SpeechRecognizer? = null

    /** Launcher for the RECORD_AUDIO permission request. On grant, starts
     * voice recognition; on denial, shows a toast explaining why. */
    private val voicePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            Toast.makeText(requireContext(), "Voice search requires microphone permission", Toast.LENGTH_SHORT).show()
        }
    }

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
        setupVoiceSearch()
        setupFab()
        observeViewModel()
        // ViewModel uses switchMap on _query LiveData; each text change
        // triggers a Room query via the repository.
    }

    /** Configures the search input's end-icon to launch voice recognition.
     * Requests RECORD_AUDIO permission if not yet granted. */
    private fun setupVoiceSearch() {
        binding.searchInputLayout.setEndIconOnClickListener {
            if (SpeechRecognizer.isRecognitionAvailable(requireContext())) {
                val permission = Manifest.permission.RECORD_AUDIO
                if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(), permission)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    startVoiceRecognition()
                } else {
                    voicePermissionLauncher.launch(permission)
                }
            } else {
                Toast.makeText(requireContext(), "Voice search not available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Starts the Android SpeechRecognizer and populates the search field
     * with the top recognition result. Destroys any previous recognizer
     * instance to avoid leaks. */
    private fun startVoiceRecognition() {
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext())
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().language)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak patient name")
        }
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
                    else -> "Voice error: $error"
                }
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    binding.searchEditText.setText(matches[0])
                    binding.searchEditText.setSelection(matches[0].length)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer?.startListening(intent)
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

    /** Attaches a TextWatcher to the search EditText that forwards every
     * keystroke to the ViewModel for reactive filtering. */
    private fun setupSearchEditText() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchPatients(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    /** FAB opens the quick-entry dialog for recording a transaction against
     * any patient without leaving the search screen. */
    private fun setupFab() {
        binding.fabQuickEntry.setOnClickListener { showQuickEntryDialog() }
    }

    /** Observes all ViewModel LiveData streams.
     * isShowingRecent controls whether we display the recent patients list
     * (when query is blank) or the filtered search results (when query is
     * non-blank). The villages map is rebuilt on each emission so that
     * patient village IDs can be resolved to display names. */
    private fun observeViewModel() {
        viewModel.isShowingRecent.observe(viewLifecycleOwner) { isRecent ->
            if (isRecent) {
                adapter.submitList(allPatients)
            }
        }

        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            if (!(viewModel.isShowingRecent.value ?: true)) {
                adapter.submitList(results)
                updateEmptyState(results.isEmpty())
            }
        }

        viewModel.recentPatients.observe(viewLifecycleOwner) { recent ->
            allPatients = recent
            if (viewModel.isShowingRecent.value ?: true) {
                adapter.submitList(recent)
                updateEmptyState(recent.isEmpty())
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

    /** Navigates to PatientDetailFragment by replacing the current fragment
     * in the nav host container. Adds the transaction to the back stack so
     * the user can return to search results. */
    private fun openPatientDetail(patientId: Long) {
        val fragment = PatientDetailFragment.newInstance(patientId)
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .addToBackStack(null)
            .commit()
    }

    /** Shows a dialog for quickly recording a medicine, payment, or adjustment
     * transaction against any known patient without navigating away from search.
     * The patient is selected via an AutoCompleteTextView populated with all
     * loaded patient names. Adjustments show an additional reason field. */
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
            .setTitle(getString(R.string.quick_entry_title))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val patientName = patientInput.text.toString().trim()
                val amount = amountInput.text.toString().toDoubleOrNull()

                if (patientName.isBlank()) {
                    Toast.makeText(requireContext(), getString(R.string.select_patient), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val type = when (typeGroup.checkedRadioButtonId) {
                    R.id.quickTypePayment -> "payment"
                    R.id.quickTypeAdjustment -> "adjustment"
                    else -> "medicine"
                }
                val isValid = if (type == "adjustment") amount != null && amount != 0.0 else amount != null && amount > 0
                if (!isValid) {
                    Toast.makeText(requireContext(), getString(R.string.enter_valid_amount), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val patient = allPatients.find { it.name == patientName }
                if (patient == null) {
                    Toast.makeText(requireContext(), getString(R.string.patient_not_found), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val notes = if (type == "adjustment") notesInput.text.toString().trim() else ""

                val repository = PatientRepository(requireContext())
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        repository.insertTransaction(
                            Transaction(
                                patientId = patient.id,
                                type = type,
                                amount = amount!!,
                                notes = notes,
                                createdAt = Date()
                            )
                        )
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), getString(R.string.saved), Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        speechRecognizer?.destroy()
        speechRecognizer = null
        _binding = null
    }
}
