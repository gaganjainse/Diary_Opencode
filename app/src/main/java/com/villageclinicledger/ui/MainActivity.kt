package com.villageclinicledger.ui

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.villageclinicledger.R
import com.villageclinicledger.data.models.Patient
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository
import com.villageclinicledger.ui.villages.VillageManagementActivity
import com.villageclinicledger.ui.backup.BackupActivity
import com.villageclinicledger.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val repository by lazy { PatientRepository(this) }
    private var villages: List<Village> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        loadVillages()

        binding.fabAddPatient.setOnClickListener {
            showAddPatientDialog()
        }
    }

    private fun loadVillages() {
        repository.getAllVillages().observe(this) { list ->
            villages = list
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_villages -> {
                startActivity(android.content.Intent(this, VillageManagementActivity::class.java))
                true
            }
            R.id.menu_backup -> {
                startActivity(android.content.Intent(this, BackupActivity::class.java))
                true
            }
            R.id.menu_language -> {
                showLanguageDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showAddPatientDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_patient, null)
        val nameInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.patientNameInput)
        val phoneInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.patientPhoneInput)
        val villageInput = dialogView.findViewById<AutoCompleteTextView>(R.id.villageAutoComplete)

        val villageNames = villages.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, villageNames)
        villageInput.setAdapter(adapter)

        MaterialAlertDialogBuilder(this)
            .setTitle("Add Patient")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameInput.text.toString().trim()
                if (name.isNotBlank()) {
                    val selectedVillageName = villageInput.text.toString().trim()
                    val villageId = villages.find { it.name == selectedVillageName }?.id ?: 0
                    addPatient(name, phoneInput.text.toString().trim(), villageId)
                } else {
                    Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addPatient(name: String, phone: String, villageId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            repository.insertPatient(
                Patient(
                    name = name,
                    villageId = villageId,
                    phone = phone
                )
            )
        }
        Toast.makeText(this, "Patient added", Toast.LENGTH_SHORT).show()
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "Hindi")
        MaterialAlertDialogBuilder(this)
            .setTitle("Select Language")
            .setItems(languages) { _, which ->
                when (which) {
                    0 -> setLocale("en")
                    1 -> setLocale("hi")
                }
            }
            .show()
    }

    private fun setLocale(lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = android.content.res.Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        recreate()
    }
}
