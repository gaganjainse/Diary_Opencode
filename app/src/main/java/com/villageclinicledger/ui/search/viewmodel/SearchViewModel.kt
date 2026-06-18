package com.villageclinicledger.ui.search.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.repository.PatientRepository
import kotlinx.coroutines.launch

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PatientRepository(getApplication())

    private val _searchResults = MutableLiveData<List<Patient>>()
    val searchResults: LiveData<List<Patient>> = _searchResults

    private val _query = MutableLiveData<String>()
    private val queryObserver = androidx.lifecycle.Observer<String> { query ->
        viewModelScope.launch {
            _isLoading.value = true
            if (query.isNullOrBlank()) {
                _searchResults.value = emptyList()
            } else {
                val results = repository.searchPatients(query)
                results.observeForever { patients ->
                    _searchResults.value = patients
                    _isLoading.value = false
                }
            }
            _isLoading.value = false
        }
    }

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init {
        _query.observeForever(queryObserver)
    }

    fun searchPatients(query: String) {
        _query.value = query
    }

    fun clearError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        _query.removeObserver(queryObserver)
    }
}
