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

class PatientDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PatientRepository(getApplication())

    private val _patientId = MutableLiveData<Long>()

    val patient: LiveData<Patient?> = Transformations.switchMap(_patientId) { id ->
        if (id != null && id > 0) repository.getPatientById(id) else MutableLiveData(null)
    }

    val villages: LiveData<List<Village>> = repository.getAllVillages()

    val aliases: LiveData<List<Alias>> = Transformations.switchMap(_patientId) { id ->
        if (id != null && id > 0) repository.getAliasesByPatient(id) else MutableLiveData(emptyList())
    }

    val transactions: LiveData<List<Transaction>> = Transformations.switchMap(_patientId) { id ->
        if (id != null && id > 0) repository.getTransactionsByPatient(id) else MutableLiveData(emptyList())
    }

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadPatient(patientId: Long) {
        _patientId.value = patientId
    }

    fun updatePatient(patient: Patient) {
        viewModelScope.launch {
            repository.updatePatient(patient)
        }
    }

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

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
