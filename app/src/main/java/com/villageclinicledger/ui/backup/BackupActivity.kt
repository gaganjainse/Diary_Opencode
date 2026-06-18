package com.villageclinicledger.ui.backup

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.villageclinicledger.data.local.VillageClinicLedgerDatabase
import com.villageclinicledger.databinding.ActivityBackupBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class BackupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBackupBinding
    private lateinit var database: VillageClinicLedgerDatabase
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    private val importLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { importData(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBackupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = VillageClinicLedgerDatabase.getDatabase(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnExport.setOnClickListener { exportData() }
        binding.btnImport.setOnClickListener { importLauncher.launch("application/json") }
    }

    private fun exportData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val villages = database.villageDao().getAllVillagesSync()
                val patients = database.patientDao().getAllPatientsSync()
                val aliases = database.aliasDao().getAllAliasesSync()
                val transactions = database.transactionDao().getAllTransactionsSync()

                val backupData = BackupData(
                    villages = villages,
                    patients = patients,
                    aliases = aliases,
                    transactions = transactions
                )

                val json = gson.toJson(backupData)
                val fileName = "village_clinic_backup_${System.currentTimeMillis()}.json"
                val file = File(filesDir, fileName)
                file.writeText(json)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Exported to: $fileName", Toast.LENGTH_LONG).show()
                    binding.statusText.text = "Saved: $fileName"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun importData(uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                val json = reader.readText()
                reader.close()

                val backupData = gson.fromJson(json, BackupData::class.java)

                for (village in backupData.villages) {
                    database.villageDao().insertVillage(village)
                }
                for (patient in backupData.patients) {
                    database.patientDao().insertPatient(patient)
                }
                for (alias in backupData.aliases) {
                    database.aliasDao().insertAlias(alias)
                }
                for (transaction in backupData.transactions) {
                    database.transactionDao().insertTransaction(transaction)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Import successful!", Toast.LENGTH_LONG).show()
                    binding.statusText.text = "Imported ${backupData.patients.size} patients, ${backupData.villages.size} villages, ${backupData.aliases.size} aliases, ${backupData.transactions.size} transactions"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BackupActivity, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
