package com.villageclinicledger.ui.search.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository

/** ViewModel for the search screen. Manages the reactive query-to-results
 * pipeline: every change to the `_query` LiveData triggers a Room search via
 * `switchMap`. When the query is blank, the UI shows recent patients instead. */
class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PatientRepository(getApplication())

    /** The current search query string. Updated on every keystroke. */
    private val _query = MutableLiveData("")

    /** Filtered patient list based on the current query.
     * Uses switchMap so that each new query cancels the previous
     * Room query and starts a fresh one. */
    val searchResults: LiveData<List<Patient>> = Transformations.switchMap(_query) { query ->
        if (query.isNullOrBlank()) {
            MutableLiveData(emptyList())
        } else {
            repository.searchPatients(query)
        }
    }

    /** The 15 most recently created patients, shown when no query is active. */
    val recentPatients: LiveData<List<Patient>> = repository.getRecentPatients(15)

    /** True when the query is blank, meaning we should show recent patients. */
    val isShowingRecent: LiveData<Boolean> = Transformations.map(_query) { it.isNullOrBlank() }

    /** All villages, used by the fragment to resolve villageId → name. */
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
