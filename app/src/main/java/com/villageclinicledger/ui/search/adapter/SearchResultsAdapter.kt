package com.villageclinicledger.ui.search.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.villageclinicledger.R
import com.villageclinicledger.data.models.Patient

/** RecyclerView adapter for search results. Uses DiffUtil via ListAdapter
 * for efficient list updates. Each item shows the patient name, village
 * (resolved via the getVillageName lambda), phone, and current balance. */
class SearchResultsAdapter(
    private val onItemClick: (Patient) -> Unit,
    private val getVillageName: (Long) -> String = { "" }
) : ListAdapter<Patient, SearchResultsAdapter.PatientViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient_search, parent, false)
        return PatientViewHolder(view, onItemClick, getVillageName)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = getItem(position)
        holder.bind(patient)
    }

    /** Holds references to the patient search result item views and binds
     * Patient data to them. Hides the phone row entirely if no phone is set. */
    class PatientViewHolder(
        itemView: View,
        private val onItemClick: (Patient) -> Unit,
        private val getVillageName: (Long) -> String
    ) : RecyclerView.ViewHolder(itemView) {
        private val patientNameTextView: TextView = itemView.findViewById(R.id.patientNameTextView)
        private val villageTextView: TextView = itemView.findViewById(R.id.villageTextView)
        private val phoneTextView: TextView = itemView.findViewById(R.id.phoneTextView)
        private val phoneLayout: android.widget.LinearLayout = itemView.findViewById(R.id.phoneLayout)
        private val balanceAmountTextView: TextView = itemView.findViewById(R.id.balanceAmountTextView)
        private val arrowIcon: android.widget.ImageView = itemView.findViewById(R.id.arrowIcon)

        /** Binds patient data to the view. Village name is resolved via the
         * injected lambda, and the phone layout is conditionally hidden. */
        fun bind(patient: Patient) {
            patientNameTextView.text = patient.name
            villageTextView.text = getVillageName(patient.villageId)

            if (!patient.phone.isNullOrBlank()) {
                phoneTextView.text = patient.phone
                phoneLayout.visibility = View.VISIBLE
            } else {
                phoneLayout.visibility = View.GONE
            }

            balanceAmountTextView.text = patient.formattedBalance

            itemView.setOnClickListener {
                onItemClick(patient)
            }
        }
    }

    /** ListAdapter DiffCallback that compares patients by ID for identity
     * and by full data equality for content changes. */
    class DiffCallback : DiffUtil.ItemCallback<Patient>() {
        override fun areItemsTheSame(oldItem: Patient, newItem: Patient): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Patient, newItem: Patient): Boolean {
            return oldItem == newItem
        }
    }
}
