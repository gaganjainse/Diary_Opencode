package com.villageclinicledger.ui.villages

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.villageclinicledger.R
import com.villageclinicledger.data.models.Village
import com.villageclinicledger.data.repository.PatientRepository
import com.villageclinicledger.databinding.ActivityVillageManagementBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class VillageManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVillageManagementBinding
    private lateinit var repository: PatientRepository
    private lateinit var adapter: VillageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVillageManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = PatientRepository(this)

        setupToolbar()
        setupRecyclerView()
        setupAddButton()
        loadVillages()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = VillageAdapter(
            onEdit = { village -> showEditDialog(village) },
            onDelete = { village -> showDeleteDialog(village) }
        )
        binding.villagesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.villagesRecyclerView.adapter = adapter
    }

    private fun setupAddButton() {
        binding.btnAddVillage.setOnClickListener {
            val name = binding.villageNameInput.text.toString().trim()
            if (name.isNotBlank()) {
                CoroutineScope(Dispatchers.IO).launch {
                    repository.insertVillage(Village(name = name))
                }
                binding.villageNameInput.text?.clear()
                Toast.makeText(this, "Village added", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadVillages() {
        repository.getAllVillages().observe(this) { villages ->
            adapter.submitList(villages)
        }
    }

    private fun showEditDialog(village: Village) {
        val editText = com.google.android.material.textfield.TextInputEditText(this)
        editText.setText(village.name)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Village")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        repository.updateVillage(village.copy(name = newName))
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteDialog(village: Village) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Village")
            .setMessage("Are you sure you want to delete ${village.name}?")
            .setPositiveButton("Delete") { _, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    repository.deleteVillage(village)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

class VillageAdapter(
    private val onEdit: (Village) -> Unit,
    private val onDelete: (Village) -> Unit
) : RecyclerView.Adapter<VillageAdapter.ViewHolder>() {

    private var items: List<Village> = emptyList()

    fun submitList(list: List<Village>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_village, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameView: TextView = itemView.findViewById(R.id.villageName)
        private val btnEdit: com.google.android.material.button.MaterialButton = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: com.google.android.material.button.MaterialButton = itemView.findViewById(R.id.btnDelete)

        fun bind(village: Village) {
            nameView.text = village.name
            btnEdit.setOnClickListener { onEdit(village) }
            btnDelete.setOnClickListener { onDelete(village) }
        }
    }
}
