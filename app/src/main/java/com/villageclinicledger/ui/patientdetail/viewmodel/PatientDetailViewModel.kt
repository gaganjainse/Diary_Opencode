package com.villageclinicledger.ui.patientdetail.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.villageclinicledger.data.models.Alias
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Transaction
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository
import kotlinx.coroutines.launch

class PatientDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PatientRepository(getApplication())

    private val _patient = MutableLiveData<Patient?>()
    val patient: LiveData<Patient?> = _patient

    private val _villages = MutableLiveData<List<Village>>()
    val villages: LiveData<List<Village>> = _villages

    private val _aliases = MutableLiveData<List<Alias>>()
    val aliases: LiveData<List<Alias>> = _aliases

    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val patientObserver = androidx.lifecycle.Observer<Patient?> { patient ->
        _patient.value = patient
    }

    private val villagesObserver = androidx.lifecycle.Observer<List<Village>> { list ->
        _villages.value = list
    }

    private val aliasesObserver = androidx.lifecycle.Observer<List<Alias>> { list ->
        _aliases.value = list
    }

    private val transactionsObserver = androidx.lifecycle.Observer<List<Transaction>> { list ->
        _transactions.value = list
    }

    fun loadPatient(patientId: Long) {
        repository.getPatientById(patientId).observeForever(patientObserver)
        repository.getAllVillages().observeForever(villagesObserver)
        repository.getAliasesByPatient(patientId).observeForever(aliasesObserver)
        repository.getTransactionsByPatient(patientId).observeForever(transactionsObserver)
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

    override fun onCleared() {
        super.onCleared()
        _patient.value?.let {
            repository.getPatientById(it.id).removeObserver(patientObserver)
        }
        repository.getAllVillages().removeObserver(villagesObserver)
    }
}
