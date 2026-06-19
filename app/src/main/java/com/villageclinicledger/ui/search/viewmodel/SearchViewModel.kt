package com.villageclinicledger.ui.search.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PatientRepository(getApplication())

    private val _query = MutableLiveData<String>()

    val searchResults: LiveData<List<Patient>> = Transformations.switchMap(_query) { query ->
        if (query.isNullOrBlank()) {
            MutableLiveData(emptyList())
        } else {
            repository.searchPatients(query)
        }
    }

    val recentPatients: LiveData<List<Patient>> = repository.getRecentPatients(15)

    val isShowingRecent: LiveData<Boolean> = Transformations.map(_query) { it.isNullOrBlank() }

    val villages: LiveData<List<Village>> = repository.getAllVillages()

    val isLoading: LiveData<Boolean> = MutableLiveData(false)
    val error: LiveData<String> = MutableLiveData()

    fun searchPatients(query: String) {
        _query.value = query
    }

    fun clearError() {
        (error as MutableLiveData).value = null
    }
}
