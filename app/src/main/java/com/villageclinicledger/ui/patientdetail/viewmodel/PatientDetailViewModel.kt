package com.villageclinicledger.ui.patientdetail.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.viewModelScope
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository
import kotlinx.coroutines.launch

/** ViewModel for the Patient Detail screen. Maintains a single patient ID
 * and uses switchMap to reactively load the patient record, their aliases,
 * and their transaction history whenever the ID changes. */
class PatientDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PatientRepository(getApplication())

    /** The currently viewed patient's ID. Setting this triggers all three
     * switchMap transforms below. */
    private val _patientId = MutableLiveData<Long>()

    /** The full Patient object, or null if the ID is invalid. */
    val patient: LiveData<Patient?> = Transformations.switchMap(_patientId) { id ->
        if (id != null && id > 0) repository.getPatientById(id) else MutableLiveData(null)
    }

    /** All villages (used by the Fragment to resolve the village name). */
    val villages: LiveData<List<Village>> = repository.getAllVillages()

    /** Alias list for the current patient, reactively reloaded on patient ID change. */
    val aliases: LiveData<List<Alias>> = Transformations.switchMap(_patientId) { id ->
        if (id != null && id > 0) repository.getAliasesByPatient(id) else MutableLiveData(emptyList())
    }

    /** Transaction list for the current patient, sorted by date (via Room query). */
    val transactions: LiveData<List<Transaction>> = Transformations.switchMap(_patientId) { id ->
        if (id != null && id > 0) repository.getTransactionsByPatient(id) else MutableLiveData(emptyList())
    }

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    /** Loads data for the given patient ID. Called once from the Fragment's
     * onViewCreated. Subsequent calls will replace the existing data. */
    fun loadPatient(patientId: Long) {
        _patientId.value = patientId
    }

    fun updatePatient(patient: Patient) {
        viewModelScope.launch {
            repository.updatePatient(patient)
        }
    }

    /** Inserts a new alias for the current patient on a background coroutine. */
    fun addAlias(alias: Alias) {
        viewModelScope.launch {
            repository.insertAlias(alias)
        }
    }

    fun deleteAlias(alias: Alias) {
        viewModelScope.launch {
            repository.deleteAlias(alias)
        }
    }

    /** Inserts a new transaction (medicine charge, payment, or adjustment)
     * for the current patient. The Room DAO automatically recalculates
     * the patient's balance via a trigger or app-level logic. */
    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
